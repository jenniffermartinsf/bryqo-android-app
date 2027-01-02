package com.jenniffermartinsf.bryqo

import android.app.Application
import com.jenniffermartinsf.bryqo.core.data.analytics.DataCollection
import com.jenniffermartinsf.bryqo.core.data.cloud.CloudSync
import com.jenniffermartinsf.bryqo.core.data.cloud.ForegroundActivity
import com.jenniffermartinsf.bryqo.core.data.cloud.installAppCheck
import com.jenniffermartinsf.bryqo.widget.WidgetUpdater
import dagger.hilt.android.HiltAndroidApp
import javax.inject.Inject
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob

@HiltAndroidApp
class BryqoApplication : Application() {
    /** Injetado aqui só para começar a acompanhar as telas antes da primeira abrir. */
    @Inject
    lateinit var foregroundActivity: ForegroundActivity

    @Inject
    lateinit var widgetUpdater: WidgetUpdater

    @Inject
    lateinit var cloudSync: CloudSync

    @Inject
    lateinit var dataCollection: DataCollection

    /** Vive enquanto o processo vive: é o tempo em que o progresso pode mudar. */
    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    override fun onCreate() {
        // Antes do Hilt, que já cria as partes do app que usam o Firebase.
        if (!BuildConfig.DEBUG) installAppCheck()
        super.onCreate()
        dataCollection.start(appScope)
        widgetUpdater.start(appScope)
        cloudSync.start(appScope)
    }
}
