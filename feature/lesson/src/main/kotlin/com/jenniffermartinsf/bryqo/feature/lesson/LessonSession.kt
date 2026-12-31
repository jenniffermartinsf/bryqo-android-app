package com.jenniffermartinsf.bryqo.feature.lesson

import com.jenniffermartinsf.bryqo.domain.algorithms.BinarySearchChoice
import com.jenniffermartinsf.bryqo.domain.algorithms.BinarySearchEngine
import com.jenniffermartinsf.bryqo.domain.algorithms.BinarySearchState
import com.jenniffermartinsf.bryqo.domain.model.Exercise
import com.jenniffermartinsf.bryqo.domain.model.ExerciseOption
import com.jenniffermartinsf.bryqo.domain.model.Lesson
import com.jenniffermartinsf.bryqo.domain.model.LessonStep
import com.jenniffermartinsf.bryqo.domain.model.VariableTraceStep
import kotlin.random.Random

/**
 * O andamento de uma lição, sem Android: em que passo a pessoa está, o que escolheu e quantos
 * erros e acertos somou. Cada ação devolve a nova sessão e quantos corações custou, e o
 * ViewModel cobra esses corações. As regras são as do `LessonViewModel` do app iOS.
 */
data class LessonSession(
    val stepIndex: Int = 0,
    val selectedOptionIds: List<String> = emptyList(),
    val hasAnswered: Boolean = false,
    val mistakeCount: Int = 0,
    val correctCount: Int = 0,
    val isComplete: Boolean = false,
    /** Muda a cada erro: a tela treme o exercício. */
    val shakeTrigger: Int = 0,
    val trace: TraceSession? = null,
    val search: SearchSession? = null,
) {
    /** Os acertos do passo em andamento também contam: é a cada um deles que o Brix comemora. */
    val totalCorrect: Int
        get() = correctCount + (trace?.correctCount ?: 0) + (if (search?.state?.isFinished == true) 1 else 0)
}

/** O resultado de uma ação: a sessão seguinte e os corações perdidos nela. */
data class SessionUpdate(val session: LessonSession, val heartsLost: Int = 0)

/** "Pense como a máquina": uma previsão por linha, com a tabela de valores já revelados. */
data class TraceSession(
    val stepIndex: Int = 0,
    val selectedAnswer: String? = null,
    val hasAnswered: Boolean = false,
    val mistakeCount: Int = 0,
    val correctCount: Int = 0,
    /** Sempre o valor certo de cada linha, mesmo quando a pessoa errou: ensina o modelo mental. */
    val revealed: List<Pair<String, String>> = emptyList(),
)

/** Playground de busca binária: a pessoa compara o alvo com o meio e vê metade sumir. */
data class SearchSession(
    val state: BinarySearchState,
    val mistakeCount: Int = 0,
    val lastWasWrong: Boolean = false,
    /** Posições já descartadas, que a tela apaga. */
    val discarded: Set<Int> = emptySet(),
)

val LessonStep.exercise: Exercise?
    get() = when (this) {
        is LessonStep.SingleChoice -> exercise
        is LessonStep.TrueFalse -> exercise
        is LessonStep.Ordering -> exercise
        is LessonStep.CodeCompletion -> exercise
        else -> null
    }

/** História, conceito e resumo são só leitura. */
val LessonStep.isQuestion: Boolean
    get() = this !is LessonStep.Story && this !is LessonStep.Concept && this !is LessonStep.Summary

object LessonFlow {
    fun start(lesson: Lesson): LessonSession = prepare(lesson, LessonSession())

    fun step(lesson: Lesson, session: LessonSession): LessonStep = lesson.steps[session.stepIndex]

    /**
     * As opções como aparecem na tela. Na ordenação saem embaralhadas, nunca já na ordem certa; a ordem
     * depende só do passo, para não mudar enquanto a pessoa responde nem quando a tela gira.
     */
    fun displayedOptions(step: LessonStep): List<ExerciseOption> {
        val exercise = step.exercise ?: return emptyList()
        if (step !is LessonStep.Ordering || exercise.options.size < 2) return exercise.options
        val shuffled = exercise.options.shuffled(Random(step.id.hashCode()))
        val alreadySolved = shuffled.map { it.id } == exercise.correctOptionIds
        return if (alreadySolved) shuffled.drop(1) + shuffled.first() else shuffled
    }

    fun isLastStep(lesson: Lesson, session: LessonSession): Boolean = session.stepIndex == lesson.steps.lastIndex

    /** Quanto da lição já ficou para trás: o passo atual ainda não conta. */
    fun progress(lesson: Lesson, session: LessonSession): Float =
        if (lesson.steps.isEmpty()) 0f else session.stepIndex.toFloat() / lesson.steps.size

    /** Quantas opções faltam escolher antes de verificar: uma ou, na ordenação, a sequência inteira. */
    fun missingOptions(lesson: Lesson, session: LessonSession): Int {
        val step = step(lesson, session)
        val exercise = step.exercise ?: return 0
        val needed = if (step is LessonStep.Ordering) exercise.options.size else 1
        return (needed - session.selectedOptionIds.size).coerceAtLeast(0)
    }

    fun canVerify(lesson: Lesson, session: LessonSession): Boolean = missingOptions(lesson, session) == 0

    /** Na ordenação, só a ordem exata vale; nos outros, a opção marcada. */
    fun isAnswerCorrect(lesson: Lesson, session: LessonSession): Boolean {
        val exercise = step(lesson, session).exercise ?: return true
        return session.selectedOptionIds == exercise.correctOptionIds
    }

    /** Na ordenação, tocar de novo tira a opção da sequência; nos outros, troca a escolha. */
    fun select(lesson: Lesson, session: LessonSession, optionId: String): LessonSession {
        if (session.hasAnswered || step(lesson, session).exercise == null) return session
        val selected = if (step(lesson, session) is LessonStep.Ordering) {
            if (optionId in session.selectedOptionIds) {
                session.selectedOptionIds - optionId
            } else {
                session.selectedOptionIds + optionId
            }
        } else {
            listOf(optionId)
        }
        return session.copy(selectedOptionIds = selected)
    }

    /** Um erro custa um coração na hora. */
    fun verify(lesson: Lesson, session: LessonSession): SessionUpdate {
        if (step(lesson, session).exercise == null || session.hasAnswered || !canVerify(lesson, session)) {
            return SessionUpdate(session)
        }
        val answered = session.copy(hasAnswered = true)
        return if (isAnswerCorrect(lesson, session)) {
            SessionUpdate(answered.copy(correctCount = session.correctCount + 1))
        } else {
            SessionUpdate(
                answered.copy(mistakeCount = session.mistakeCount + 1, shakeTrigger = session.shakeTrigger + 1),
                heartsLost = 1,
            )
        }
    }

    fun advance(lesson: Lesson, session: LessonSession): LessonSession {
        if (isLastStep(lesson, session)) return session.copy(isComplete = true)
        return prepare(
            lesson,
            LessonSession(
                stepIndex = session.stepIndex + 1,
                mistakeCount = session.mistakeCount,
                correctCount = session.correctCount,
                shakeTrigger = session.shakeTrigger,
            ),
        )
    }

    // "Pense como a máquina"

    fun traceStep(lesson: Lesson, session: LessonSession): VariableTraceStep? {
        val trace = session.trace ?: return null
        val step = step(lesson, session) as? LessonStep.VariableTrace ?: return null
        return step.trace.steps[trace.stepIndex]
    }

    fun isTraceCorrect(lesson: Lesson, session: LessonSession): Boolean =
        session.trace?.selectedAnswer == traceStep(lesson, session)?.correctAnswer

    fun isLastTraceStep(lesson: Lesson, session: LessonSession): Boolean {
        val step = step(lesson, session) as? LessonStep.VariableTrace ?: return false
        return session.trace?.stepIndex == step.trace.steps.lastIndex
    }

    fun traceSelect(session: LessonSession, answer: String): LessonSession {
        val trace = session.trace ?: return session
        if (trace.hasAnswered) return session
        return session.copy(trace = trace.copy(selectedAnswer = answer))
    }

    fun traceVerify(lesson: Lesson, session: LessonSession): LessonSession {
        val trace = session.trace ?: return session
        val current = traceStep(lesson, session) ?: return session
        if (trace.hasAnswered || trace.selectedAnswer == null) return session
        val correct = trace.selectedAnswer == current.correctAnswer
        return session.copy(
            shakeTrigger = if (correct) session.shakeTrigger else session.shakeTrigger + 1,
            trace = trace.copy(
                hasAnswered = true,
                mistakeCount = trace.mistakeCount + if (correct) 0 else 1,
                correctCount = trace.correctCount + if (correct) 1 else 0,
                revealed = trace.revealed + (current.variable to current.correctAnswer),
            ),
        )
    }

    /** Na última linha, os erros do rastreio viram corações, todos de uma vez, e a lição segue. */
    fun traceAdvance(lesson: Lesson, session: LessonSession): SessionUpdate {
        val trace = session.trace ?: return SessionUpdate(session)
        val step = step(lesson, session) as? LessonStep.VariableTrace ?: return SessionUpdate(session)
        if (!trace.hasAnswered) return SessionUpdate(session)
        if (trace.stepIndex < step.trace.steps.lastIndex) {
            return SessionUpdate(
                session.copy(
                    trace = trace.copy(stepIndex = trace.stepIndex + 1, selectedAnswer = null, hasAnswered = false),
                ),
            )
        }
        return finishInteractive(lesson, session, mistakes = trace.mistakeCount, correct = trace.correctCount)
    }

    // Busca binária

    /** Uma comparação certa estreita a janela; uma errada conta erro e deixa tentar de novo. */
    fun searchChoose(session: LessonSession, choice: BinarySearchChoice): LessonSession {
        val search = session.search ?: return session
        val state = search.state
        if (state.isFinished) return session
        val mid = state.mid
        if (mid == null || choice != BinarySearchEngine.correctChoice(state)) {
            return session.copy(
                shakeTrigger = session.shakeTrigger + 1,
                search = search.copy(mistakeCount = search.mistakeCount + 1, lastWasWrong = true),
            )
        }
        val discarded = when (choice) {
            BinarySearchChoice.LOWER -> (mid..state.high).toSet()
            BinarySearchChoice.HIGHER -> (state.low..mid).toSet()
            BinarySearchChoice.EQUAL -> emptySet()
        }
        return session.copy(
            search = search.copy(
                state = BinarySearchEngine.apply(choice, state),
                lastWasWrong = false,
                discarded = search.discarded + discarded,
            ),
        )
    }

    fun searchFinish(lesson: Lesson, session: LessonSession): SessionUpdate {
        val search = session.search ?: return SessionUpdate(session)
        if (!search.state.isFinished) return SessionUpdate(session)
        return finishInteractive(lesson, session, mistakes = search.mistakeCount, correct = 1)
    }

    private fun finishInteractive(lesson: Lesson, session: LessonSession, mistakes: Int, correct: Int): SessionUpdate {
        val totals = session.copy(
            mistakeCount = session.mistakeCount + mistakes,
            correctCount = session.correctCount + correct,
        )
        return SessionUpdate(advance(lesson, totals), heartsLost = mistakes)
    }

    /** Os passos interativos começam com o estado próprio já montado. */
    private fun prepare(lesson: Lesson, session: LessonSession): LessonSession {
        if (lesson.steps.isEmpty()) return session.copy(isComplete = true)
        return when (val step = step(lesson, session)) {
            is LessonStep.VariableTrace -> session.copy(trace = TraceSession())
            is LessonStep.BinarySearch ->
                session.copy(search = SearchSession(BinarySearchState(step.search.array, step.search.target)))
            else -> session
        }
    }
}
