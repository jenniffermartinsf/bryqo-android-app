package com.jenniffermartinsf.bryqo.domain.challenge

/** Por que o código não chegou ao fim. A tela traduz cada caso para a língua da pessoa. */
sealed interface CodeProblem {
    /** Problemas de montagem, vistos antes de executar: não contam como tentativa. */
    sealed interface Assembly : CodeProblem

    data object EmptyProgram : Assembly

    data object EmptyGap : Assembly

    /** Um `se`, `senão` ou laço sem nenhuma linha dentro. */
    data object EmptyBody : Assembly

    data object UnexpectedIndent : Assembly

    data object ElseWithoutIf : Assembly

    /** Uma linha fora da linguagem. Os testes do conteúdo garantem que nenhum bloco chega aqui. */
    data object Unreadable : Assembly

    data object NotFinished : CodeProblem

    data object TooManyCalls : CodeProblem

    data class UnknownName(val name: String) : CodeProblem

    /** [position] conta do zero, como no código. */
    data class OutOfRange(val size: Int, val position: Long, val isText: Boolean) : CodeProblem

    data class MissingKey(val key: String) : CodeProblem

    data object DivisionByZero : CodeProblem

    /** Uma conta ou comparação entre tipos que não combinam, como texto com número. */
    data object TypeMismatch : CodeProblem

    data object TooBig : CodeProblem
}

internal class CodeProblemException(val problem: CodeProblem, val line: Int) : Exception()
