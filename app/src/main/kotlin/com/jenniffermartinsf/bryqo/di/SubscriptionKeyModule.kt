package com.jenniffermartinsf.bryqo.di

import com.jenniffermartinsf.bryqo.BuildConfig
import com.jenniffermartinsf.bryqo.core.data.subscription.SuperwallPublicKey
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
object SubscriptionKeyModule {
    @Provides
    @SuperwallPublicKey
    fun providesSuperwallPublicKey(): String = BuildConfig.SUPERWALL_PUBLIC_KEY
}
