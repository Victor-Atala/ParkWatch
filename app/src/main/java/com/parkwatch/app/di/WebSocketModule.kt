package com.parkwatch.app.di

import com.parkwatch.app.domain.repository.IReportRepository
import com.parkwatch.app.websocket.WebSocketManager
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import okhttp3.OkHttpClient
import javax.inject.Singleton
import android.content.Context
import dagger.hilt.android.qualifiers.ApplicationContext

@Module
@InstallIn(SingletonComponent::class)
object WebSocketModule {

    @Provides
    @Singleton
    fun provideWebSocketManager(
        @ApplicationContext context: Context,
        okHttpClient: OkHttpClient,
        reportRepository: IReportRepository
    ): WebSocketManager = WebSocketManager(context, okHttpClient, reportRepository)
}
