package com.jenniffermartinsf.bryqo.core.data.di

import android.annotation.SuppressLint
import android.content.Context
import com.google.firebase.analytics.FirebaseAnalytics
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.crashlytics.FirebaseCrashlytics
import com.google.firebase.firestore.FirebaseFirestore
import com.jenniffermartinsf.bryqo.core.data.analytics.CrashReporter
import com.jenniffermartinsf.bryqo.core.data.analytics.FirebaseCrashReporter
import com.jenniffermartinsf.bryqo.core.data.analytics.FirebaseUsageAnalytics
import com.jenniffermartinsf.bryqo.core.data.cloud.FirebaseAuthRepository
import com.jenniffermartinsf.bryqo.core.data.cloud.FirestoreCloudBackup
import com.jenniffermartinsf.bryqo.core.data.profile.FileProfilePhotoRepository
import com.jenniffermartinsf.bryqo.core.data.profile.JsonPersonalDataExporter
import com.jenniffermartinsf.bryqo.core.data.reminder.WorkManagerReminderScheduler
import com.jenniffermartinsf.bryqo.core.data.repository.DataStorePreferencesRepository
import com.jenniffermartinsf.bryqo.core.data.repository.OfflineFirstChallengeRepository
import com.jenniffermartinsf.bryqo.core.data.repository.OfflineFirstContentRepository
import com.jenniffermartinsf.bryqo.core.data.repository.OfflineFirstQuestionRepository
import com.jenniffermartinsf.bryqo.core.data.repository.RoomPracticeRepository
import com.jenniffermartinsf.bryqo.core.data.repository.RoomProgressRepository
import com.jenniffermartinsf.bryqo.core.data.repository.RoomReviewRepository
import com.jenniffermartinsf.bryqo.domain.analytics.UsageAnalytics
import com.jenniffermartinsf.bryqo.domain.auth.AuthRepository
import com.jenniffermartinsf.bryqo.domain.profile.PersonalDataExporter
import com.jenniffermartinsf.bryqo.domain.profile.ProfilePhotoRepository
import com.jenniffermartinsf.bryqo.domain.reminder.ReminderScheduler
import com.jenniffermartinsf.bryqo.domain.repository.ChallengeRepository
import com.jenniffermartinsf.bryqo.domain.repository.CloudBackup
import com.jenniffermartinsf.bryqo.domain.repository.ContentRepository
import com.jenniffermartinsf.bryqo.domain.repository.PracticeRepository
import com.jenniffermartinsf.bryqo.domain.repository.PreferencesRepository
import com.jenniffermartinsf.bryqo.domain.repository.ProgressRepository
import com.jenniffermartinsf.bryqo.domain.repository.QuestionRepository
import com.jenniffermartinsf.bryqo.domain.repository.ReviewRepository
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import java.time.Clock

/** Liga cada interface do domínio à implementação desta camada. */
@Module
@InstallIn(SingletonComponent::class)
abstract class DataModule {
    @Binds
    abstract fun bindsContentRepository(impl: OfflineFirstContentRepository): ContentRepository

    @Binds
    abstract fun bindsProgressRepository(impl: RoomProgressRepository): ProgressRepository

    @Binds
    abstract fun bindsReviewRepository(impl: RoomReviewRepository): ReviewRepository

    @Binds
    abstract fun bindsQuestionRepository(impl: OfflineFirstQuestionRepository): QuestionRepository

    @Binds
    abstract fun bindsChallengeRepository(impl: OfflineFirstChallengeRepository): ChallengeRepository

    @Binds
    abstract fun bindsPracticeRepository(impl: RoomPracticeRepository): PracticeRepository

    @Binds
    abstract fun bindsPreferencesRepository(impl: DataStorePreferencesRepository): PreferencesRepository

    @Binds
    abstract fun bindsCloudBackup(impl: FirestoreCloudBackup): CloudBackup

    @Binds
    abstract fun bindsAuthRepository(impl: FirebaseAuthRepository): AuthRepository

    @Binds
    abstract fun bindsProfilePhotoRepository(impl: FileProfilePhotoRepository): ProfilePhotoRepository

    @Binds
    abstract fun bindsPersonalDataExporter(impl: JsonPersonalDataExporter): PersonalDataExporter

    @Binds
    abstract fun bindsReminderScheduler(impl: WorkManagerReminderScheduler): ReminderScheduler

    @Binds
    abstract fun bindsUsageAnalytics(impl: FirebaseUsageAnalytics): UsageAnalytics

    @Binds
    abstract fun bindsCrashReporter(impl: FirebaseCrashReporter): CrashReporter

    companion object {
        /** O relógio do sistema, no fuso do aparelho. Os testes passam um relógio próprio. */
        @Provides
        fun providesClock(): Clock = Clock.systemDefaultZone()

        @Provides
        fun providesFirebaseAuth(): FirebaseAuth = FirebaseAuth.getInstance().apply {
            // Os e-mails de confirmação e de senha saem no idioma do app, não em inglês.
            setLanguageCode("pt-BR")
        }

        @Provides
        fun providesFirestore(): FirebaseFirestore = FirebaseFirestore.getInstance()

        // As permissões de rede vêm do manifesto da própria biblioteca, que o lint do módulo não vê.
        @SuppressLint("MissingPermission")
        @Provides
        fun providesFirebaseAnalytics(@ApplicationContext context: Context): FirebaseAnalytics =
            FirebaseAnalytics.getInstance(context)

        @Provides
        fun providesCrashlytics(): FirebaseCrashlytics = FirebaseCrashlytics.getInstance()
    }
}
