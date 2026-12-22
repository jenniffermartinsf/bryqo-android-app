package com.jenniffermartinsf.bryqo.domain.challenge

import com.jenniffermartinsf.bryqo.domain.challenge.CodeValue.Bool
import com.jenniffermartinsf.bryqo.domain.challenge.CodeValue.Decimal
import com.jenniffermartinsf.bryqo.domain.challenge.CodeValue.Items
import com.jenniffermartinsf.bryqo.domain.challenge.CodeValue.Table
import com.jenniffermartinsf.bryqo.domain.challenge.CodeValue.Text
import com.jenniffermartinsf.bryqo.domain.challenge.CodeValue.Whole
import kotlin.math.floor
import kotlin.math.truncate

/**
 * Executa uma função de pseudocódigo. Nada aqui toca o aparelho, e tudo tem limite: passos, chamadas
 * aninhadas e tamanho dos valores. Um código que não termina vira um erro, nunca um app travado.
 *
 * Cada execução usa uma instância nova.
 */
internal class Interpreter(private val function: FunctionSignature, private val program: List<Statement>) {
    private var steps = 0
    private var calls = 0
    private var line = 0

    /** Devolve uma cópia do resultado: quem recebe pode mostrar e comparar sem medo de ciclos. */
    fun run(arguments: List<CodeValue>): CodeValue = copy(call(arguments.map(::copy)))

    /** Igualdade de valores já copiados por [run], ou do conteúdo. */
    fun areEqual(left: CodeValue, right: CodeValue): Boolean = same(left, right, depth = 0)

    private fun call(arguments: List<CodeValue>): CodeValue {
        if (arguments.size != function.parameters.size) fail(CodeProblem.TypeMismatch)
        if (++calls > MAX_CALLS) fail(CodeProblem.TooManyCalls)
        val callLine = line
        val variables = function.parameters.zip(arguments).toMap(mutableMapOf())
        val result = execute(program, variables) ?: CodeValue.Nothing
        line = callLine
        calls--
        return result
    }

    /** O valor devolvido, ou `null` se o bloco terminou sem `devolva`. */
    private fun execute(statements: List<Statement>, variables: MutableMap<String, CodeValue>): CodeValue? {
        for (statement in statements) {
            step(statement.line)
            when (statement) {
                is Statement.Assign -> variables[statement.name] = evaluate(statement.value, variables)
                is Statement.SetItem -> setItem(statement, variables)
                is Statement.Append -> {
                    val item = evaluate(statement.item, variables)
                    val target = evaluate(statement.target, variables) as? Items ?: fail(CodeProblem.TypeMismatch)
                    if (target.items.size >= MAX_SIZE) fail(CodeProblem.TooBig)
                    target.items += item
                }
                is Statement.Return -> return evaluate(statement.value, variables)
                is Statement.Evaluate -> evaluate(statement.value, variables)
                is Statement.If -> {
                    val branch = statement.branches.firstOrNull {
                        line = it.line
                        isTrue(it.condition, variables)
                    }
                    execute(branch?.body ?: statement.otherwise, variables)?.let { return it }
                }
                is Statement.ForEach -> forEach(statement, variables)?.let { return it }
                is Statement.While -> while (isTrue(statement.condition, variables)) {
                    execute(statement.body, variables)?.let { return it }
                    step(statement.line)
                }
            }
        }
        return null
    }

    private fun forEach(statement: Statement.ForEach, variables: MutableMap<String, CodeValue>): CodeValue? {
        val items = when (val source = evaluate(statement.source, variables)) {
            // A própria lista, e não uma cópia: adicionar durante o laço aumenta o laço, como em Python.
            is Items -> source.items
            is Text -> source.value.map { Text(it.toString()) }
            is Table -> source.entries.keys.toList()
            else -> fail(CodeProblem.TypeMismatch)
        }
        var index = 0
        while (index < items.size) {
            step(statement.line)
            variables[statement.name] = items[index++]
            execute(statement.body, variables)?.let { return it }
        }
        return null
    }

    private fun setItem(statement: Statement.SetItem, variables: MutableMap<String, CodeValue>) {
        val value = evaluate(statement.value, variables)
        val target = evaluate(statement.place.target, variables)
        val position = evaluate(statement.place.position, variables)
        when (target) {
            is Items -> target.items[indexIn(target.items.size, position, isText = false)] = value
            is Table -> {
                target.entries[key(position)] = value
                if (target.entries.size > MAX_SIZE) fail(CodeProblem.TooBig)
            }
            else -> fail(CodeProblem.TypeMismatch)
        }
    }

    private fun evaluate(expression: Expression, variables: Map<String, CodeValue>): CodeValue = when (expression) {
        is Expression.Literal -> expression.value
        is Expression.ItemsOf -> Items(expression.items.mapTo(mutableListOf()) { evaluate(it, variables) })
        is Expression.TableOf -> Table(
            expression.entries.associateTo(mutableMapOf()) { (key, value) ->
                key(evaluate(key, variables)) to evaluate(value, variables)
            },
        )
        is Expression.Name -> variables[expression.name] ?: fail(CodeProblem.UnknownName(expression.name))
        is Expression.Index -> item(evaluate(expression.target, variables), evaluate(expression.position, variables))
        is Expression.Call -> invoke(expression.function, expression.arguments.map { evaluate(it, variables) })
        is Expression.Not -> Bool(!isTrue(expression.value, variables))
        is Expression.Negative -> calculate("-", Whole(0), evaluate(expression.value, variables))
        is Expression.Binary -> when (expression.operator) {
            // O lado direito só é lido quando faz diferença.
            "e" -> Bool(isTrue(expression.left, variables) && isTrue(expression.right, variables))
            "ou" -> Bool(isTrue(expression.left, variables) || isTrue(expression.right, variables))
            else -> binary(
                expression.operator,
                evaluate(expression.left, variables),
                evaluate(expression.right, variables),
            )
        }
    }

    private fun isTrue(condition: Expression, variables: Map<String, CodeValue>): Boolean =
        (evaluate(condition, variables) as? Bool ?: fail(CodeProblem.TypeMismatch)).value

    private fun invoke(name: String, arguments: List<CodeValue>): CodeValue {
        if (name == function.name) return call(arguments)
        val argument = arguments.singleOrNull() ?: fail(CodeProblem.TypeMismatch)
        return when (name) {
            "tamanho" -> when (argument) {
                is Items -> Whole(argument.items.size.toLong())
                is Text -> Whole(argument.value.length.toLong())
                is Table -> Whole(argument.entries.size.toLong())
                else -> fail(CodeProblem.TypeMismatch)
            }
            "inteiro" -> when (argument) {
                is Whole -> argument
                is Decimal -> CodeValue.decimal(truncate(argument.value))
                else -> fail(CodeProblem.TypeMismatch)
            }
            "retire_primeiro" -> removable(argument).removeAt(0)
            "retire_último" -> removable(argument).let { it.removeAt(it.lastIndex) }
            else -> fail(CodeProblem.UnknownName(name))
        }
    }

    private fun removable(value: CodeValue): MutableList<CodeValue> {
        val items = (value as? Items ?: fail(CodeProblem.TypeMismatch)).items
        if (items.isEmpty()) fail(CodeProblem.OutOfRange(size = 0, position = 0, isText = false))
        return items
    }

    private fun item(target: CodeValue, position: CodeValue): CodeValue = when (target) {
        is Items -> target.items[indexIn(target.items.size, position, isText = false)]
        is Text -> Text(target.value[indexIn(target.value.length, position, isText = true)].toString())
        is Table -> target.entries[key(position)] ?: fail(CodeProblem.MissingKey(position.format()))
        else -> fail(CodeProblem.TypeMismatch)
    }

    private fun indexIn(size: Int, position: CodeValue, isText: Boolean): Int {
        val index = (position as? Whole ?: fail(CodeProblem.TypeMismatch)).value
        if (index !in 0 until size) fail(CodeProblem.OutOfRange(size, index, isText))
        return index.toInt()
    }

    private fun key(value: CodeValue): CodeValue = when (value) {
        is Items, is Table, CodeValue.Nothing -> fail(CodeProblem.TypeMismatch)
        else -> value
    }

    private fun binary(operator: String, left: CodeValue, right: CodeValue): CodeValue = when (operator) {
        "==" -> Bool(same(left, right, depth = 0))
        "!=" -> Bool(!same(left, right, depth = 0))
        "em" -> Bool(contains(right, left))
        "<" -> Bool(compare(left, right) < 0)
        "<=" -> Bool(compare(left, right) <= 0)
        ">" -> Bool(compare(left, right) > 0)
        ">=" -> Bool(compare(left, right) >= 0)
        else -> calculate(operator, left, right)
    }

    private fun contains(container: CodeValue, item: CodeValue): Boolean = when (container) {
        is Items -> container.items.any { same(it, item, depth = 0) }
        is Table -> key(item) in container.entries
        is Text -> (item as? Text ?: fail(CodeProblem.TypeMismatch)).value in container.value
        else -> fail(CodeProblem.TypeMismatch)
    }

    private fun compare(left: CodeValue, right: CodeValue): Int = when {
        left is Whole && right is Whole -> left.value.compareTo(right.value)
        left is Text && right is Text -> left.value.compareTo(right.value)
        else -> number(left).compareTo(number(right))
    }

    private fun calculate(operator: String, left: CodeValue, right: CodeValue): CodeValue = when {
        left is Whole && right is Whole -> calculate(operator, left.value, right.value)
        operator == "+" && left is Text && right is Text -> {
            if (left.value.length + right.value.length > MAX_SIZE) fail(CodeProblem.TooBig)
            Text(left.value + right.value)
        }
        operator == "+" && left is Items && right is Items -> {
            if (left.items.size + right.items.size > MAX_SIZE) fail(CodeProblem.TooBig)
            Items((left.items + right.items).toMutableList())
        }
        else -> calculate(operator, number(left), number(right))
    }

    private fun calculate(operator: String, left: Long, right: Long): CodeValue = try {
        when (operator) {
            "+" -> Whole(Math.addExact(left, right))
            "-" -> Whole(Math.subtractExact(left, right))
            "*" -> Whole(Math.multiplyExact(left, right))
            "%" -> if (right == 0L) fail(CodeProblem.DivisionByZero) else Whole(Math.floorMod(left, right))
            else -> if (right != 0L && right != -1L && left % right == 0L) {
                Whole(left / right)
            } else {
                calculate(operator, left.toDouble(), right.toDouble())
            }
        }
    } catch (_: ArithmeticException) {
        fail(CodeProblem.TooBig)
    }

    private fun calculate(operator: String, left: Double, right: Double): CodeValue {
        if (right == 0.0 && operator in "/%") fail(CodeProblem.DivisionByZero)
        val result = when (operator) {
            "+" -> left + right
            "-" -> left - right
            "*" -> left * right
            "/" -> left / right
            // O resto segue o sinal do divisor, como em Python.
            else -> left - floor(left / right) * right
        }
        if (!result.isFinite()) fail(CodeProblem.TooBig)
        return CodeValue.decimal(result)
    }

    private fun number(value: CodeValue): Double = when (value) {
        is Whole -> value.value.toDouble()
        is Decimal -> value.value
        else -> fail(CodeProblem.TypeMismatch)
    }

    private fun same(left: CodeValue, right: CodeValue, depth: Int): Boolean {
        guard(depth)
        return when {
            left is Items && right is Items ->
                left.items.size == right.items.size &&
                    left.items.indices.all { same(left.items[it], right.items[it], depth + 1) }
            left is Table && right is Table ->
                left.entries.size == right.entries.size &&
                    left.entries.all { (key, value) ->
                        right.entries[key]?.let { same(value, it, depth + 1) } == true
                    }
            else -> left == right
        }
    }

    private fun copy(value: CodeValue, depth: Int = 0): CodeValue {
        guard(depth)
        return when (value) {
            is Items -> Items(value.items.mapTo(mutableListOf()) { copy(it, depth + 1) })
            is Table -> Table(value.entries.mapValuesTo(mutableMapOf()) { (_, item) -> copy(item, depth + 1) })
            else -> value
        }
    }

    /** Uma lista pode conter a si mesma: percorrer valores também gasta passos e tem fundo. */
    private fun guard(depth: Int) {
        if (depth > MAX_DEPTH) fail(CodeProblem.TooBig)
        if (depth > 0) step(line)
    }

    private fun step(at: Int) {
        line = at
        if (++steps > MAX_STEPS) fail(CodeProblem.NotFinished)
    }

    private fun fail(problem: CodeProblem): kotlin.Nothing = throw CodeProblemException(problem, line)

    companion object {
        const val MAX_STEPS = 10_000
        const val MAX_CALLS = 100
        const val MAX_SIZE = 1_000
        const val MAX_DEPTH = 20
    }
}
