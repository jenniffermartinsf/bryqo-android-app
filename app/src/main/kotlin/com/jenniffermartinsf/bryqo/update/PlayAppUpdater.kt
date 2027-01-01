package com.jenniffermartinsf.bryqo.update

import android.util.Log
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.IntentSenderRequest
import com.google.android.play.core.appupdate.AppUpdateInfo
import com.google.android.play.core.appupdate.AppUpdateManager
import com.google.android.play.core.appupdate.AppUpdateOptions
import com.google.android.play.core.install.InstallException
import com.google.android.play.core.install.model.AppUpdateType
import com.google.android.play.core.install.model.UpdateAvailability
import javax.inject.Inject
import kotlinx.coroutines.tasks.await

/** Pergunta à Google Play. A atualização é a "imediata": a loja baixa, instala e reabre o app. */
class PlayAppUpdater @Inject constructor(private val manager: AppUpdateManager) : AppUpdater {
    override suspend fun check(): UpdateStatus = when (updateInfo()?.updateAvailability()) {
        UpdateAvailability.UPDATE_AVAILABLE -> UpdateStatus.AVAILABLE
        UpdateAvailability.DEVELOPER_TRIGGERED_UPDATE_IN_PROGRESS -> UpdateStatus.INTERRUPTED
        else -> UpdateStatus.NONE
    }

    override suspend fun start(launcher: ActivityResultLauncher<IntentSenderRequest>): Boolean {
        // Cada resposta da loja só serve para abrir a atualização uma vez: aqui ela é sempre nova.
        val info = updateInfo() ?: return false
        if (!info.isUpdateTypeAllowed(AppUpdateType.IMMEDIATE)) return false
        return manager.startUpdateFlowForResult(
            info,
            launcher,
            AppUpdateOptions.newBuilder(AppUpdateType.IMMEDIATE).build(),
        )
    }

    private suspend fun updateInfo(): AppUpdateInfo? = try {
        manager.appUpdateInfo.await()
    } catch (e: InstallException) {
        Log.i(TAG, "A loja não respondeu sobre versões novas (${e.errorCode})")
        null
    }
}

private const val TAG = "PlayAppUpdater"
