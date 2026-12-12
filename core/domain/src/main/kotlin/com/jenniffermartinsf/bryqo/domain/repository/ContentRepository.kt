package com.jenniffermartinsf.bryqo.domain.repository

import com.jenniffermartinsf.bryqo.domain.model.LearningUnit
import com.jenniffermartinsf.bryqo.domain.model.Lesson
import kotlinx.coroutines.flow.Flow

/**
 * As lições, offline-first: o app abre com o último catálogo salvo (ou o que vem dentro do APK)
 * e atualiza em segundo plano.
 */
interface ContentRepository {
    val units: Flow<List<LearningUnit>>

    /** Busca o catálogo remoto. Nunca troca o conteúdo por uma versão mais antiga ou vazia. */
    suspend fun refresh(): ContentRefreshResult
}

enum class ContentRefreshResult { UPDATED, UNCHANGED, FAILED }

fun List<LearningUnit>.findLesson(id: String): Lesson? = asSequence().flatMap { it.lessons }.firstOrNull { it.id == id }
