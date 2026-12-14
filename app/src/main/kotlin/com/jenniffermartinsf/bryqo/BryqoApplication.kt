package com.jenniffermartinsf.bryqo

import android.app.Application
import com.jenniffermartinsf.bryqo.core.data.cloud.ForegroundActivity
import dagger.hilt.android.HiltAndroidApp
import javax.inject.Inject

@HiltAndroidApp
class BryqoApplication : Application() {
    /** Injetado aqui só para começar a acompanhar as telas antes da primeira abrir. */
    @Inject
    lateinit var foregroundActivity: ForegroundActivity
}
