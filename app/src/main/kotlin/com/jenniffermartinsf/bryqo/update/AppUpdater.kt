package com.jenniffermartinsf.bryqo.update

import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.IntentSenderRequest

enum class UpdateStatus {
    /** Está em dia, ou não deu para saber: sem internet, ou o app não veio da Play Store. */
    NONE,
    AVAILABLE,

    /** A pessoa começou a atualizar e saiu antes do fim. */
    INTERRUPTED,
}

/** As versões novas do app na loja. */
interface AppUpdater {
    suspend fun check(): UpdateStatus

    /** Abre a tela de atualização da loja por cima do app. Devolve falso quando a loja não a oferece. */
    suspend fun start(launcher: ActivityResultLauncher<IntentSenderRequest>): Boolean
}
