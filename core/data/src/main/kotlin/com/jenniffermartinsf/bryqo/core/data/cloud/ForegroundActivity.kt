package com.jenniffermartinsf.bryqo.core.data.cloud

import android.app.Activity
import android.app.Application
import android.content.Context
import android.os.Bundle
import dagger.hilt.android.qualifiers.ApplicationContext
import java.lang.ref.WeakReference
import javax.inject.Inject
import javax.inject.Singleton

/**
 * A tela aberta no momento. O Credential Manager precisa de uma Activity para mostrar a escolha da
 * conta Google, e o repositório de conta vive mais que qualquer tela: guardar só uma referência
 * fraca evita segurar uma Activity já destruída. Precisa ser criado antes da primeira tela, por
 * isso a `Application` o injeta.
 */
@Singleton
class ForegroundActivity @Inject constructor(@ApplicationContext context: Context) {
    private var current: WeakReference<Activity>? = null

    val activity: Activity? get() = current?.get()?.takeUnless { it.isFinishing || it.isDestroyed }

    init {
        (context as Application).registerActivityLifecycleCallbacks(
            object : Application.ActivityLifecycleCallbacks {
                override fun onActivityCreated(activity: Activity, savedInstanceState: Bundle?) = Unit

                override fun onActivityStarted(activity: Activity) = Unit

                override fun onActivityResumed(activity: Activity) {
                    current = WeakReference(activity)
                }

                override fun onActivityPaused(activity: Activity) = Unit

                override fun onActivityStopped(activity: Activity) = Unit

                override fun onActivitySaveInstanceState(activity: Activity, outState: Bundle) = Unit

                override fun onActivityDestroyed(activity: Activity) {
                    if (current?.get() === activity) current = null
                }
            },
        )
    }
}
