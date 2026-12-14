package com.jenniffermartinsf.bryqo.di

import android.content.Context
import com.jenniffermartinsf.bryqo.R
import com.jenniffermartinsf.bryqo.core.data.cloud.GoogleWebClientId
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent

/** O que só o módulo `app` conhece: o `google-services.json` vira recursos dele. */
@Module
@InstallIn(SingletonComponent::class)
object FirebaseModule {
    @Provides
    @GoogleWebClientId
    fun providesGoogleWebClientId(@ApplicationContext context: Context): String =
        context.getString(R.string.default_web_client_id)
}
