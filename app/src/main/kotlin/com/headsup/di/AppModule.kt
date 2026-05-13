package com.headsup.di

import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
object AppModule {
    // Repositories, factories, and notification factory are already @Singleton @Inject —
    // no manual @Provides needed. Module reserved for future bindings.
}
