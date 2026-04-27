package com.parkwatch.app.di

import android.content.Context
import com.parkwatch.app.hardware.HardwareManager
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object HardwareModule {

    @Provides
    @Singleton
    fun provideHardwareManager(@ApplicationContext context: Context): HardwareManager =
        HardwareManager(context)
}
