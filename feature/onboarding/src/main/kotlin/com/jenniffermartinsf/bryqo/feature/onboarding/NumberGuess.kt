package com.jenniffermartinsf.bryqo.feature.onboarding

import com.jenniffermartinsf.bryqo.domain.algorithms.BinarySearchChoice
import com.jenniffermartinsf.bryqo.domain.algorithms.BinarySearchEngine
import com.jenniffermartinsf.bryqo.domain.algorithms.BinarySearchState

/**
 * A demonstração do onboarding: o Brix procura o número que a pessoa pensou com a mesma busca
 * binária das lições. As [answers] bastam para refazer a partida inteira.
 */
data class NumberGuess(val answers: List<BinarySearchChoice> = emptyList()) {
    // O alvo está só na cabeça da pessoa: quem compara é ela, e o motor nunca o consulta.
    private val searches = answers.runningFold(BinarySearchState(array = NUMBERS, target = 0)) { search, answer ->
        BinarySearchEngine.apply(answer, search)
    }
    private val search = searches.last()

    val guess: Int? get() = search.midValue
    val range: IntRange get() = if (search.exhausted) IntRange.EMPTY else NUMBERS[search.low]..NUMBERS[search.high]
    val attempts: Int get() = search.stepsTaken
    val isFound: Boolean get() = search.found

    /** As respostas se contradisseram: não sobrou número possível. */
    val isContradictory: Boolean get() = search.exhausted

    /** Quantos números ainda eram possíveis em cada palpite: 100, 50, 25... */
    val optionsPerGuess: List<Int> get() = searches.take(attempts).map { it.high - it.low + 1 }

    fun answer(choice: BinarySearchChoice): NumberGuess = if (search.isFinished) this else NumberGuess(answers + choice)

    companion object {
        private val NUMBERS = (1..100).toList()

        /** A partida mais longa possível, para explicar a ideia a quem acertou cedo demais. */
        val LONGEST = NumberGuess(List(6) { BinarySearchChoice.HIGHER } + BinarySearchChoice.EQUAL)
    }
}
