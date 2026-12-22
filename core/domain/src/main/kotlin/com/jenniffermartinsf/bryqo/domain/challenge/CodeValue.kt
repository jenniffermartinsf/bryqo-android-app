package com.jenniffermartinsf.bryqo.domain.challenge

/**
 * Um valor do pseudocódigo. Listas e dicionários são mutáveis e compartilhados entre variáveis, como
 * em Python; por isso não têm `equals`, e quem compara é o [Interpreter], com limite de trabalho.
 */
sealed interface CodeValue {
    data class Whole(val value: Long) : CodeValue

    /** Só com parte decimal de verdade: 5.0 vira [Whole]. Crie por [decimal]. */
    data class Decimal(val value: Double) : CodeValue

    data class Text(val value: String) : CodeValue

    data class Bool(val value: Boolean) : CodeValue

    class Items(val items: MutableList<CodeValue>) : CodeValue

    /** Chaves são só números, textos e verdadeiro/falso. */
    class Table(val entries: MutableMap<CodeValue, CodeValue>) : CodeValue

    /** O que uma função devolve quando termina sem `devolva`. */
    data object Nothing : CodeValue

    /** Como a pessoa escreveria o valor. Só para valores sem ciclos: os do conteúdo e os resultados. */
    fun format(): String = when (this) {
        is Whole -> value.toString()
        is Decimal -> value.toString()
        is Text -> "\"$value\""
        is Bool -> if (value) "verdadeiro" else "falso"
        is Items -> items.joinToString(prefix = "[", postfix = "]") { it.format() }
        is Table -> entries.entries.joinToString(prefix = "{", postfix = "}") { (key, value) ->
            "${key.format()}: ${value.format()}"
        }
        Nothing -> "nada"
    }

    companion object {
        private const val EXACT_LIMIT = 9_007_199_254_740_992.0

        fun decimal(value: Double): CodeValue =
            if (value % 1.0 == 0.0 && value in -EXACT_LIMIT..EXACT_LIMIT) Whole(value.toLong()) else Decimal(value)
    }
}
