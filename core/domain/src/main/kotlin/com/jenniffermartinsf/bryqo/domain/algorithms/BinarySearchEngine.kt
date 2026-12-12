package com.jenniffermartinsf.bryqo.domain.algorithms

/** A decisão da pessoa num passo: o alvo é menor, igual ou maior que o valor do meio? */
enum class BinarySearchChoice { LOWER, EQUAL, HIGHER }

/** Uma busca binária em andamento. [array] precisa estar em ordem crescente. */
data class BinarySearchState(
    val array: List<Int>,
    val target: Int,
    val low: Int = 0,
    val high: Int = array.size - 1,
    val stepsTaken: Int = 0,
    val found: Boolean = false,
    val exhausted: Boolean = array.isEmpty(),
) {
    val mid: Int? get() = if (low <= high && array.isNotEmpty()) (low + high) / 2 else null
    val midValue: Int? get() = mid?.let(array::get)
    val isFinished: Boolean get() = found || exhausted
}

/** A pessoa conduz a busca escolhendo a comparação; o motor confere e estreita a janela. */
object BinarySearchEngine {
    /** O que a máquina concluiria no meio atual, ou `null` se a busca acabou. */
    fun correctChoice(state: BinarySearchState): BinarySearchChoice? {
        val midValue = state.midValue ?: return null
        return when {
            state.target == midValue -> BinarySearchChoice.EQUAL
            state.target < midValue -> BinarySearchChoice.LOWER
            else -> BinarySearchChoice.HIGHER
        }
    }

    fun apply(choice: BinarySearchChoice, state: BinarySearchState): BinarySearchState {
        val mid = state.mid ?: return state
        val next = when (choice) {
            BinarySearchChoice.EQUAL -> state.copy(found = true)
            BinarySearchChoice.LOWER -> state.copy(high = mid - 1)
            BinarySearchChoice.HIGHER -> state.copy(low = mid + 1)
        }.copy(stepsTaken = state.stepsTaken + 1)
        return if (!next.found && next.low > next.high) next.copy(exhausted = true) else next
    }
}
