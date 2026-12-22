package com.jenniffermartinsf.bryqo.domain.challenge

import com.jenniffermartinsf.bryqo.domain.challenge.CodeValue.Items
import com.jenniffermartinsf.bryqo.domain.challenge.CodeValue.Text
import com.jenniffermartinsf.bryqo.domain.challenge.CodeValue.Whole
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class InterpreterTest {
    private fun lines(code: String) = code.trimIndent().lines().map { line ->
        ProgramLine(line.trim(), indent = line.takeWhile { it == ' ' }.length / 4)
    }

    /** Executa o corpo da função `f(x)` e devolve o resultado como a pessoa o veria. */
    private fun run(code: String, x: CodeValue = Whole(0)): String =
        Interpreter(FunctionSignature("f", listOf("x")), ProgramParser(lines(code)).parse()).run(listOf(x)).format()

    private fun problem(code: String, x: CodeValue = Whole(0)): Pair<CodeProblem, Int> = try {
        error("terminou com ${run(code, x)}")
    } catch (e: CodeProblemException) {
        e.problem to e.line
    }

    private fun items(vararg values: Long) = Items(values.mapTo(mutableListOf()) { Whole(it) })

    @Test
    fun `math follows precedence and keeps whole numbers whole`() {
        assertEquals("14", run("devolva 2 + 3 * 4"))
        assertEquals("20", run("devolva (2 + 3) * 4"))
        assertEquals("5", run("devolva 10 - 3 - 2"))
        assertEquals("5", run("devolva 10 / 2"))
        assertEquals("3.5", run("devolva 7 / 2"))
        assertEquals("3", run("devolva inteiro(7 / 2)"))
        assertEquals("1", run("devolva 7 % 3"))
        assertEquals("2", run("devolva -7 % 3"))
        assertEquals("-4", run("devolva -(1 + 3)"))
        assertEquals("verdadeiro", run("devolva 2 / 4 == 0.5"))
    }

    @Test
    fun `logic reads the right side only when it matters`() {
        assertEquals("falso", run("devolva falso e 1 / 0 == 1"))
        assertEquals("verdadeiro", run("devolva verdadeiro ou 1 / 0 == 1"))
        assertEquals("verdadeiro", run("devolva não 1 == 2 e 3 != 4"))
        assertEquals("verdadeiro", run("devolva falso e falso ou verdadeiro"))
    }

    @Test
    fun `conditions take the first branch that is true`() {
        val code = """
            se x >= 7:
                devolva "aprovado"
            senão se x >= 5:
                devolva "recuperação"
            senão:
                devolva "reprovado"
        """
        assertEquals("\"aprovado\"", run(code, Whole(9)))
        assertEquals("\"recuperação\"", run(code, Whole(5)))
        assertEquals("\"reprovado\"", run(code, Whole(1)))
    }

    @Test
    fun `loops walk through lists texts and keys`() {
        assertEquals(
            "6",
            run(
                """
                total = 0
                para cada n em x:
                    total = total + n
                devolva total
                """,
                items(1, 2, 3),
            ),
        )
        assertEquals(
            "\"oleb\"",
            run(
                """
                fim = ""
                para cada letra em x:
                    fim = letra + fim
                devolva fim
                """,
                Text("belo"),
            ),
        )
        assertEquals(
            "{\"a\": 2, \"n\": 1}",
            run(
                """
                vezes = {}
                para cada letra em "ana":
                    se letra em vezes:
                        vezes[letra] = vezes[letra] + 1
                    senão:
                        vezes[letra] = 1
                devolva vezes
                """,
            ),
        )
    }

    @Test
    fun `lists are shared grow and shrink`() {
        assertEquals(
            "[9, 2, 3]",
            run(
                """
                outra = x
                adicione 3 em outra
                x[0] = 9
                devolva outra
                """,
                items(1, 2),
            ),
        )
        assertEquals("[3, 1, [2]]", run("devolva [retire_último(x), retire_primeiro(x), x]", items(1, 2, 3)))
        assertEquals("[1, 2]", run("devolva [1] + [2]"))
        assertEquals("verdadeiro", run("devolva [1, [2]] == [1, [2]] e 2 em x", items(1, 2)))
    }

    @Test
    fun `a function can call itself`() {
        val factorial = """
            se x <= 1:
                devolva 1
            devolva x * f(x - 1)
        """
        assertEquals("120", run(factorial, Whole(5)))
        assertEquals(CodeProblem.TooManyCalls to 0, problem("devolva f(x + 1)"))
    }

    @Test
    fun `running does not change the arguments of the case`() {
        val list = items(1)
        assertEquals("[1, 2]", run("adicione 2 em x\ndevolva x", list))
        assertEquals("[1]", list.format())
    }

    @Test
    fun `a program without devolva returns nothing`() {
        assertEquals("nada", run("a = 1"))
    }

    @Test
    fun `code that never ends stops with an error`() {
        assertEquals(CodeProblem.NotFinished, problem("i = 0\nenquanto i < 5:\n    i = 0").first)
        assertEquals(CodeProblem.TooBig, problem("para cada n em x:\n    adicione n em x", items(1)).first)
        assertEquals(CodeProblem.TooBig to 2, problem("t = \"ab\"\nenquanto verdadeiro:\n    t = t + t"))
        assertEquals(CodeProblem.TooBig, problem("n = 2\nenquanto verdadeiro:\n    n = n * n").first)
    }

    @Test
    fun `a list inside itself never hangs or overflows`() {
        assertEquals(CodeProblem.TooBig, problem("adicione x em x\ndevolva x", items()).first)
        assertEquals(CodeProblem.TooBig, problem("adicione x em x\ndevolva x == x", items()).first)
        val doubling = "para cada i em \"aaaaaaaaaaaaaaaaaa\":\n    x = [x, x]\ndevolva x"
        assertEquals(CodeProblem.NotFinished, problem(doubling).first)
    }

    @Test
    fun `errors say what happened and where`() {
        assertEquals(CodeProblem.OutOfRange(3, 4, isText = false) to 1, problem("a = 4\ndevolva x[a]", items(1, 2, 3)))
        assertEquals(CodeProblem.OutOfRange(2, -1, isText = true) to 0, problem("devolva x[-1]", Text("oi")))
        assertEquals(CodeProblem.OutOfRange(0, 0, isText = false) to 0, problem("retire_último(x)", items()))
        assertEquals(CodeProblem.UnknownName("total") to 0, problem("total = total + 1"))
        assertEquals(CodeProblem.MissingKey("\"b\"") to 0, problem("devolva {\"a\": 1}[\"b\"]"))
        assertEquals(CodeProblem.DivisionByZero to 0, problem("devolva 1 / x"))
        assertEquals(CodeProblem.DivisionByZero to 0, problem("devolva 1 % x"))
        assertEquals(CodeProblem.TypeMismatch to 0, problem("devolva 1 + \"a\""))
        assertEquals(CodeProblem.TypeMismatch to 0, problem("se 1:\n    devolva 1"))
        assertEquals(CodeProblem.TypeMismatch to 0, problem("devolva x[0.5]", items(1)))
        // O erro numa condição aponta para ela, não para o começo do `se`.
        assertEquals(
            CodeProblem.UnknownName("y") to 2,
            problem("se x == 1:\n    devolva 1\nsenão se y == 1:\n    devolva 2"),
        )
    }

    @Test
    fun `assembly problems show up before running`() {
        assertEquals(CodeProblem.EmptyGap to 1, problem("a = 1\nse a ___ 2:\n    devolva 1"))
        assertEquals(CodeProblem.EmptyBody to 0, problem("se x == 1:\ndevolva 1"))
        assertEquals(CodeProblem.EmptyBody to 1, problem("a = 1\nenquanto a < 3:"))
        assertEquals(CodeProblem.UnexpectedIndent to 1, problem("a = 1\n    devolva a"))
        assertEquals(CodeProblem.UnexpectedIndent to 1, problem("se x == 1:\n        devolva 1"))
        assertEquals(CodeProblem.ElseWithoutIf to 0, problem("senão:\n    devolva 1"))
        val twoElses = "se x == 1:\n    a = 1\nsenão:\n    a = 2\nsenão:\n    a = 3"
        assertEquals(CodeProblem.ElseWithoutIf to 4, problem(twoElses))
        listOf("devolva", "a = ", "1 = a", "se = 2", "a b", "devolva 1 $ 2", "devolva (1", "para n em x:").forEach {
            assertEquals(it, CodeProblem.Unreadable to 0, problem(it))
        }
        assertTrue(runCatching { ProgramParser(emptyList()).parse() }.exceptionOrNull() is CodeProblemException)
    }
}
