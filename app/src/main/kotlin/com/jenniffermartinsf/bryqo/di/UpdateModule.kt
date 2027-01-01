package com.jenniffermartinsf.bryqo.di

import android.content.Context
import com.google.android.play.core.appupdate.AppUpdateManager
import com.google.android.play.core.appupdate.AppUpdateManagerFactory
import com.jenniffermartinsf.bryqo.update.AppUpdater
import com.jenniffermartinsf.bryqo.update.PlayAppUpdater
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class UpdateModule {
    @Binds
    abstract fun bindsAppUpdater(updater: PlayAppUpdater): AppUpdater

    companion object {
        @Provides
        @Singleton
        fun providesAppUpdateManager(@ApplicationContext context: Context): AppUpdateManager =
            AppUpdateManagerFactory.create(context)
    }
}
