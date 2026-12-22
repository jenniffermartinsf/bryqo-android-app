package com.jenniffermartinsf.bryqo.core.data.subscription

import com.jenniffermartinsf.bryqo.domain.subscription.SubscriptionRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Provider

@Module
@InstallIn(SingletonComponent::class)
object SubscriptionModule {
    /** Sem a chave, a versão de loja abre, mas não vende nem libera o app. */
    @Provides
    fun providesSubscriptionRepository(
        @SuperwallPublicKey publicKey: String,
        superwall: Provider<SuperwallSubscriptionRepository>,
        unavailable: Provider<UnavailableSubscriptionRepository>,
    ): SubscriptionRepository = if (publicKey.isBlank()) unavailable.get() else superwall.get()
}
