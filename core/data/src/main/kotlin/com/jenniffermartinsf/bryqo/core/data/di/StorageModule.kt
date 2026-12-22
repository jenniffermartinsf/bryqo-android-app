package com.jenniffermartinsf.bryqo.core.data.di

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.preferencesDataStoreFile
import androidx.room.Room
import com.jenniffermartinsf.bryqo.core.data.database.BryqoDatabase
import com.jenniffermartinsf.bryqo.core.data.database.Migrations
import com.jenniffermartinsf.bryqo.core.data.database.dao.LessonReviewDao
import com.jenniffermartinsf.bryqo.core.data.database.dao.PracticeDao
import com.jenniffermartinsf.bryqo.core.data.database.dao.UserStateDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton
import kotlinx.coroutines.CoroutineScope

@Module
@InstallIn(SingletonComponent::class)
object StorageModule {
    @Provides
    @Singleton
    fun providesDatabase(@ApplicationContext context: Context): BryqoDatabase =
        Room.databaseBuilder(context, BryqoDatabase::class.java, BryqoDatabase.NAME)
            .addMigrations(*Migrations.ALL)
            .build()

    @Provides
    fun providesUserStateDao(database: BryqoDatabase): UserStateDao = database.userStateDao()

    @Provides
    fun providesLessonReviewDao(database: BryqoDatabase): LessonReviewDao = database.lessonReviewDao()

    @Provides
    fun providesPracticeDao(database: BryqoDatabase): PracticeDao = database.practiceDao()

    @Provides
    @Singleton
    fun providesPreferencesDataStore(
        @ApplicationContext context: Context,
        @ApplicationScope scope: CoroutineScope,
    ): DataStore<Preferences> = PreferenceDataStoreFactory.create(scope = scope) {
        context.preferencesDataStoreFile("bryqo_preferences")
    }
}
