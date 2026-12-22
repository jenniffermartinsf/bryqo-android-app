package com.jenniffermartinsf.bryqo.domain.challenge

/** Lê as linhas montadas e devolve o programa, ou lança o primeiro [CodeProblem.Assembly] encontrado. */
internal class ProgramParser(private val lines: List<ProgramLine>) {
    private var index = 0

    fun parse(): List<Statement> {
        if (lines.isEmpty()) throw CodeProblemException(CodeProblem.EmptyProgram, line = 0)
        lines.forEachIndexed { line, it -> if (CodeBlock.GAP in it.text) fail(CodeProblem.EmptyGap, line) }
        return block(indent = 0)
    }

    private fun block(indent: Int): List<Statement> {
        val statements = mutableListOf<Statement>()
        while (index < lines.size && lines[index].indent >= indent) {
            if (lines[index].indent > indent) fail(CodeProblem.UnexpectedIndent, index)
            statements += statement(indent)
        }
        return statements
    }

    private fun statement(indent: Int): Statement {
        val line = index
        val reader = LineReader(lines[line].text, line)
        return when {
            reader.take("se") -> conditional(reader, line, indent)
            reader.take("senão") -> fail(CodeProblem.ElseWithoutIf, line)
            reader.take("para") -> {
                reader.expect("cada")
                val name = reader.name()
                reader.expect("em")
                val source = reader.expression()
                Statement.ForEach(line, name, source, body(reader, indent))
            }
            reader.take("enquanto") -> {
                val condition = reader.expression()
                Statement.While(line, condition, body(reader, indent))
            }
            else -> simple(reader, line).also {
                reader.end()
                index++
            }
        }
    }

    private fun simple(reader: LineReader, line: Int): Statement = when {
        reader.take("devolva") -> Statement.Return(line, reader.expression())
        reader.take("adicione") -> {
            // Abaixo das comparações: aqui o `em` separa o item da lista, não pergunta se ele está nela.
            val item = reader.sum()
            reader.expect("em")
            Statement.Append(line, item, reader.expression())
        }
        else -> {
            val left = reader.expression()
            when {
                !reader.take("=") -> Statement.Evaluate(line, left)
                left is Expression.Name -> Statement.Assign(line, left.name, reader.expression())
                left is Expression.Index -> Statement.SetItem(line, left, reader.expression())
                else -> fail(CodeProblem.Unreadable, line)
            }
        }
    }

    private fun conditional(first: LineReader, start: Int, indent: Int): Statement {
        val branches = mutableListOf<Branch>()
        val condition = first.expression()
        branches += Branch(start, condition, body(first, indent))
        while (index < lines.size && lines[index].indent == indent) {
            val line = index
            val reader = LineReader(lines[line].text, line)
            if (!reader.take("senão")) break
            if (!reader.take("se")) return Statement.If(start, branches, body(reader, indent))
            val next = reader.expression()
            branches += Branch(line, next, body(reader, indent))
        }
        return Statement.If(start, branches, otherwise = emptyList())
    }

    /** O fim de um cabeçalho (`:`) e as linhas recuadas abaixo dele. */
    private fun body(header: LineReader, indent: Int): List<Statement> {
        header.expect(":")
        header.end()
        val line = index++
        if (index >= lines.size || lines[index].indent <= indent) fail(CodeProblem.EmptyBody, line)
        return block(indent + 1)
    }

    private fun fail(problem: CodeProblem, line: Int): kotlin.Nothing = throw CodeProblemException(problem, line)
}

/** Lê uma linha da esquerda para a direita. Cada nível de precedência é uma função. */
private class LineReader(text: String, private val line: Int) {
    private val tokens = tokenize(text)
    private var position = 0

    fun take(token: String): Boolean = (tokens.getOrNull(position) == token).also { if (it) position++ }

    fun expect(token: String) {
        if (!take(token)) fail()
    }

    fun end() {
        if (position != tokens.size) fail()
    }

    fun name(): String = next().takeIf { it.isName() } ?: fail()

    fun expression(): Expression = leftToRight(::conjunction, "ou")

    private fun conjunction(): Expression = leftToRight(::negation, "e")

    private fun negation(): Expression = if (take("não")) Expression.Not(negation()) else comparison()

    private fun comparison(): Expression {
        val left = sum()
        val operator = COMPARISONS.firstOrNull(::take) ?: return left
        return Expression.Binary(operator, left, sum())
    }

    fun sum(): Expression = leftToRight(::product, "+", "-")

    private fun product(): Expression = leftToRight(::unary, "*", "/", "%")

    private fun unary(): Expression = if (take("-")) Expression.Negative(unary()) else indexed()

    private fun indexed(): Expression {
        var value = atom()
        while (take("[")) {
            value = Expression.Index(value, expression())
            expect("]")
        }
        return value
    }

    private fun atom(): Expression {
        val token = next()
        return when {
            token == "(" -> expression().also { expect(")") }
            token == "[" -> Expression.ItemsOf(separated("]", ::expression))
            token == "{" -> Expression.TableOf(
                separated("}") {
                    val key = expression()
                    expect(":")
                    key to expression()
                },
            )
            token == "verdadeiro" -> Expression.Literal(CodeValue.Bool(true))
            token == "falso" -> Expression.Literal(CodeValue.Bool(false))
            token.startsWith('"') -> Expression.Literal(CodeValue.Text(token.removeSurrounding("\"")))
            token.first().isDigit() -> Expression.Literal(number(token))
            !token.isName() -> fail()
            take("(") -> Expression.Call(token, separated(")", ::expression))
            else -> Expression.Name(token)
        }
    }

    private fun number(token: String): CodeValue =
        token.toLongOrNull()?.let(CodeValue::Whole) ?: CodeValue.decimal(token.toDouble())

    private fun <T> separated(end: String, item: () -> T): List<T> {
        if (take(end)) return emptyList()
        return buildList {
            do add(item()) while (take(","))
            expect(end)
        }
    }

    private fun leftToRight(operand: () -> Expression, vararg operators: String): Expression {
        var left = operand()
        while (true) {
            val operator = operators.firstOrNull(::take) ?: return left
            left = Expression.Binary(operator, left, operand())
        }
    }

    private fun next(): String = tokens.getOrNull(position++) ?: fail()

    private fun String.isName() = (first().isLetter() || first() == '_') && this !in KEYWORDS

    private fun tokenize(text: String): List<String> = buildList {
        var start = 0
        while (start < text.length) {
            if (text[start] == ' ') {
                start++
                continue
            }
            val token = TOKEN.matchAt(text, start)?.value ?: fail()
            add(token)
            start += token.length
        }
    }

    private fun fail(): kotlin.Nothing = throw CodeProblemException(CodeProblem.Unreadable, line)

    private companion object {
        val TOKEN = Regex("""\d+(\.\d+)?|"[^"]*"|[\p{L}_][\p{L}\d_]*|==|!=|<=|>=|[-+*/%<>=()\[\]{}:,]""")
        val COMPARISONS = listOf("==", "!=", "<=", ">=", "<", ">", "em")
        val KEYWORDS = setOf(
            "se", "senão", "para", "cada", "em", "enquanto", "devolva", "adicione",
            "e", "ou", "não", "verdadeiro", "falso",
        )
    }
}
