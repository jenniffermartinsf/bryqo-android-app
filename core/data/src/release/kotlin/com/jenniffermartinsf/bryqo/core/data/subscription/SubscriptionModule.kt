package com.jenniffermartinsf.bryqo.core.data.subscription

import com.jenniffermartinsf.bryqo.domain.subscription.SubscriptionRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
abstract class SubscriptionModule {
    @Binds
    abstract fun bindsSubscriptionRepository(impl: UnavailableSubscriptionRepository): SubscriptionRepository
}
