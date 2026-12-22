package com.jenniffermartinsf.bryqo.core.testing

import com.jenniffermartinsf.bryqo.domain.model.Exercise
import com.jenniffermartinsf.bryqo.domain.model.ExerciseOption
import com.jenniffermartinsf.bryqo.domain.model.LearningUnit
import com.jenniffermartinsf.bryqo.domain.model.Lesson
import com.jenniffermartinsf.bryqo.domain.model.LessonStep
import com.jenniffermartinsf.bryqo.domain.practice.MasteryLevel
import com.jenniffermartinsf.bryqo.domain.practice.PracticeQuestion

/** Conteúdo pequeno e previsível: duas unidades, com duas e uma lição. */
object TestContent {
    fun lesson(id: String, xp: Int = 20, material: String = "Material $id", minutes: Int = 4) = Lesson(
        id = id,
        title = "Lição $id",
        subtitle = "Subtítulo $id",
        estimatedMinutes = minutes,
        xpReward = xp,
        materialReward = material,
        steps = listOf(
            LessonStep.Story("$id-s", "História", "Era uma vez…"),
            LessonStep.SingleChoice(
                id = "$id-q",
                title = "Pergunta",
                body = "",
                exercise = Exercise(
                    prompt = "Qual é a certa?",
                    options = listOf(ExerciseOption("a", "Esta"), ExerciseOption("b", "Aquela")),
                    correctOptionIds = listOf("a"),
                    explanation = "Porque sim.",
                ),
            ),
        ),
    )

    fun question(id: String, lessonId: String, level: MasteryLevel = MasteryLevel.UNDERSTAND) = PracticeQuestion(
        id = id,
        lessonId = lessonId,
        level = level,
        kind = PracticeQuestion.Kind.SINGLE_CHOICE,
        exercise = Exercise(
            prompt = "Pergunta $id",
            options = listOf(ExerciseOption("a", "Certa"), ExerciseOption("b", "Errada")),
            correctOptionIds = listOf("a"),
            explanation = "Porque sim.",
        ),
    )

    /** Cinco perguntas de um conceito, na divisão do conteúdo real: 2 + 2 + 1. */
    fun questionsFor(lessonId: String) = listOf(
        question("$lessonId-1", lessonId, MasteryLevel.UNDERSTAND),
        question("$lessonId-2", lessonId, MasteryLevel.UNDERSTAND),
        question("$lessonId-3", lessonId, MasteryLevel.APPLY),
        question("$lessonId-4", lessonId, MasteryLevel.APPLY),
        question("$lessonId-5", lessonId, MasteryLevel.INTERVIEW),
    )

    val questions = listOf("l1", "l2", "l3").flatMap(::questionsFor)

    val units = listOf(
        LearningUnit("u1", "Unidade 1", "Primeira", listOf(lesson("l1"), lesson("l2"))),
        LearningUnit("u2", "Unidade 2", "Segunda", listOf(lesson("l3"))),
    )
}
