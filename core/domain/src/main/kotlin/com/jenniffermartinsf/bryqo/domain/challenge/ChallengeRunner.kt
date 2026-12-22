package com.jenniffermartinsf.bryqo.domain.challenge

/** Executa o código montado contra os casos do desafio e para no primeiro que falhar. */
object ChallengeRunner {
    fun run(challenge: Challenge, placed: List<PlacedBlock>): RunResult {
        val program = try {
            ProgramParser(challenge.program(placed)).parse()
        } catch (e: CodeProblemException) {
            return RunResult.NotReady(e.problem, e.line)
        }
        for (case in challenge.cases) {
            val interpreter = Interpreter(challenge.function, program)
            try {
                val actual = interpreter.run(case.arguments)
                if (!interpreter.areEqual(actual, case.expected)) return RunResult.Wrong(case, actual)
            } catch (e: CodeProblemException) {
                return RunResult.Crashed(case, e.problem, e.line)
            }
        }
        return RunResult.Passed(challenge.cases.size)
    }
}

sealed interface RunResult {
    data class Passed(val caseCount: Int) : RunResult

    /** O código ainda não dá para executar. Não conta como tentativa. */
    data class NotReady(val problem: CodeProblem, val line: Int) : RunResult

    data class Wrong(val case: TestCase, val actual: CodeValue) : RunResult

    /** Parou no meio de um caso, na [line]. */
    data class Crashed(val case: TestCase, val problem: CodeProblem, val line: Int) : RunResult
}
