package com.jenniffermartinsf.bryqo.core.data.analytics

import android.content.Context
import android.content.pm.ApplicationInfo
import com.google.firebase.analytics.FirebaseAnalytics
import com.google.firebase.analytics.FirebaseAnalytics.ConsentStatus
import com.google.firebase.analytics.FirebaseAnalytics.ConsentType
import com.google.firebase.crashlytics.FirebaseCrashlytics
import com.jenniffermartinsf.bryqo.domain.age.AgeCheck
import com.jenniffermartinsf.bryqo.domain.auth.AuthRepository
import com.jenniffermartinsf.bryqo.domain.repository.PreferencesRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

/**
 * Liga a medição de uso e os relatórios de erro. No manifesto os dois nascem desligados: só começam
 * depois de a pessoa dizer que é maior de idade, e nunca na versão de desenvolvimento.
 */
@Singleton
class DataCollection @Inject constructor(
    @param:ApplicationContext private val context: Context,
    private val analytics: FirebaseAnalytics,
    private val crashlytics: FirebaseCrashlytics,
    private val preferencesRepository: PreferencesRepository,
    private val authRepository: AuthRepository,
) {
    fun start(scope: CoroutineScope) {
        if (context.applicationInfo.flags and ApplicationInfo.FLAG_DEBUGGABLE != 0) return
        scope.launch {
            preferencesRepository.ageCheck.first { it == AgeCheck.ADULT }
            enable()
            followAccount()
        }
    }

    private fun enable() {
        analytics.setConsent(
            mapOf(
                ConsentType.ANALYTICS_STORAGE to ConsentStatus.GRANTED,
                // O Bryqo não tem anúncios.
                ConsentType.AD_STORAGE to ConsentStatus.DENIED,
                ConsentType.AD_USER_DATA to ConsentStatus.DENIED,
                ConsentType.AD_PERSONALIZATION to ConsentStatus.DENIED,
            ),
        )
        analytics.setAnalyticsCollectionEnabled(true)
        crashlytics.setCrashlyticsCollectionEnabled(true)
    }

    /**
     * O código da conta vai só nos relatórios de erro, para achar o problema de quem pedir ajuda. Quem
     * sai ou exclui a conta deixa de ser a mesma pessoa também para a medição de uso.
     */
    private suspend fun followAccount() {
        var previous: String? = null
        authRepository.account.map { it?.uid }.distinctUntilChanged().collect { uid ->
            crashlytics.setUserId(uid.orEmpty())
            if (previous != null && uid != previous) analytics.resetAnalyticsData()
            previous = uid
        }
    }
}
