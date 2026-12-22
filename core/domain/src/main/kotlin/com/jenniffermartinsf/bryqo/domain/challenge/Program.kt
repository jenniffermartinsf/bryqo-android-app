package com.jenniffermartinsf.bryqo.domain.challenge

/** Uma linha de pseudocódigo já com as lacunas preenchidas. [indent] é o nível de recuo, a partir de 0. */
data class ProgramLine(val text: String, val indent: Int)

internal sealed interface Expression {
    data class Literal(val value: CodeValue) : Expression

    data class ItemsOf(val items: List<Expression>) : Expression

    data class TableOf(val entries: List<Pair<Expression, Expression>>) : Expression

    data class Name(val name: String) : Expression

    data class Index(val target: Expression, val position: Expression) : Expression

    data class Call(val function: String, val arguments: List<Expression>) : Expression

    data class Not(val value: Expression) : Expression

    data class Negative(val value: Expression) : Expression

    data class Binary(val operator: String, val left: Expression, val right: Expression) : Expression
}

/** [line] é a posição da linha no programa, para apontar onde um erro aconteceu. */
internal sealed interface Statement {
    val line: Int

    data class Assign(override val line: Int, val name: String, val value: Expression) : Statement

    data class SetItem(override val line: Int, val place: Expression.Index, val value: Expression) : Statement

    data class Append(override val line: Int, val item: Expression, val target: Expression) : Statement

    data class Return(override val line: Int, val value: Expression) : Statement

    data class Evaluate(override val line: Int, val value: Expression) : Statement

    data class If(override val line: Int, val branches: List<Branch>, val otherwise: List<Statement>) : Statement

    data class ForEach(override val line: Int, val name: String, val source: Expression, val body: List<Statement>) :
        Statement

    data class While(override val line: Int, val condition: Expression, val body: List<Statement>) : Statement
}

internal data class Branch(val line: Int, val condition: Expression, val body: List<Statement>)
