package com.jenniffermartinsf.bryqo.core.testing

import com.jenniffermartinsf.bryqo.domain.model.Exercise
import com.jenniffermartinsf.bryqo.domain.model.ExerciseOption
import com.jenniffermartinsf.bryqo.domain.model.LearningUnit
import com.jenniffermartinsf.bryqo.domain.model.Lesson
import com.jenniffermartinsf.bryqo.domain.model.LessonStep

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

    val units = listOf(
        LearningUnit("u1", "Unidade 1", "Primeira", listOf(lesson("l1"), lesson("l2"))),
        LearningUnit("u2", "Unidade 2", "Segunda", listOf(lesson("l3"))),
    )
}
