package com.sphereshift.game.di

import android.content.Context
import com.sphereshift.game.services.GameService
import com.sphereshift.game.services.ScoreService
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun provideGameService(@ApplicationContext context: Context): GameService {
        return GameService(context)
    }

    @Provides
    @Singleton
    fun provideScoreService(@ApplicationContext context: Context): ScoreService {
        return ScoreService(context)
    }
}
