package com.jenniffermartinsf.bryqo.widget

import android.content.Context
import androidx.glance.appwidget.updateAll
import com.jenniffermartinsf.bryqo.domain.repository.ProgressRepository
import com.jenniffermartinsf.bryqo.domain.repository.ReviewRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import java.time.Clock
import java.time.LocalDate
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.launch

/**
 * Redesenha o widget quando algo que ele mostra muda: concluir uma lição na tela já aparece na
 * tela inicial. Só conta o que muda o desenho, então XP de outro dia ou um coração não acordam o widget.
 */
@Singleton
class WidgetUpdater @Inject constructor(
    @param:ApplicationContext private val context: Context,
    private val progressRepository: ProgressRepository,
    private val reviewRepository: ReviewRepository,
    private val clock: Clock,
) {
    fun start(scope: CoroutineScope) {
        scope.launch {
            combine(progressRepository.userState, reviewRepository.observeDueCount(clock.instant())) { user, due ->
                widgetState(user, due, LocalDate.now(clock))
            }
                .distinctUntilChanged()
                // O primeiro valor é o que o widget já mostra.
                .drop(1)
                .collect { BryqoWidget().updateAll(context) }
        }
    }
}
