package com.jenniffermartinsf.bryqo.core.scene

import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.jenniffermartinsf.bryqo.domain.model.LearningUnit

/**
 * Cada unidade da trilha é uma obra no vale, e as lições são as peças: as concluídas aparecem prontas e a
 * próxima, em construção.
 */
data class ValleyProject(
    val unitId: String,
    val unitTitle: String,
    val completedLessons: Int,
    val totalLessons: Int,
    /** A próxima lição da obra; nula quando ela está pronta. */
    val nextLesson: NextLesson?,
) {
    val percent: Int get() = if (totalLessons > 0) completedLessons * 100 / totalLessons else 0

    companion object {
        fun of(unit: LearningUnit, completed: Set<String>) = ValleyProject(
            unitId = unit.id,
            unitTitle = unit.title,
            completedLessons = unit.lessons.count { it.id in completed },
            totalLessons = unit.lessons.size,
            nextLesson = unit.lessons.firstOrNull { it.id !in completed }?.let { NextLesson(it.id, it.title) },
        )

        /** A obra de que uma lição é peça, mesmo que a obra da vez seja outra. */
        fun containing(lessonId: String, units: List<LearningUnit>, completed: Set<String>): ValleyProject? =
            units.firstOrNull { unit -> unit.lessons.any { it.id == lessonId } }?.let { of(it, completed) }
    }
}

data class NextLesson(val id: String, val title: String)

/** O nome da obra. Uma unidade nova no catálogo usa o próprio título. */
@Composable
fun projectName(unitId: String, unitTitle: String): String =
    projectNameRes(unitId)?.let { stringResource(it) } ?: unitTitle

/** "à Grande Barragem", "ao Farol"; uma obra sem nome próprio é só mais uma parte do vale. */
@Composable
fun projectNameWithTo(unitId: String): String =
    withPreposition(projectNameRes(unitId)?.let { stringResource(it) } ?: stringResource(R.string.core_scene_valley))

/** Junta o "a" de "adicionado a" com o artigo do nome. */
internal fun withPreposition(name: String): String = when {
    name.startsWith("A ") -> "à ${name.drop(2)}"
    name.startsWith("O ") -> "ao ${name.drop(2)}"
    else -> "a $name"
}

@StringRes
private fun projectNameRes(unitId: String): Int? = when (unitId) {
    "logica-programacao" -> R.string.core_scene_project_logic
    "algoritmos" -> R.string.core_scene_project_algorithms
    "big-o-notation" -> R.string.core_scene_project_big_o
    "recursao" -> R.string.core_scene_project_recursion
    "estrutura-de-dados" -> R.string.core_scene_project_data_structures
    "matematica-discreta" -> R.string.core_scene_project_discrete_math
    "arquitetura-computadores" -> R.string.core_scene_project_architecture
    "sistemas-operacionais" -> R.string.core_scene_project_operating_systems
    "internet-page-delivery" -> R.string.core_scene_project_internet
    "redes-internet" -> R.string.core_scene_project_networks
    "bancos-de-dados" -> R.string.core_scene_project_databases
    "engenharia-software" -> R.string.core_scene_project_software_engineering
    else -> null
}
