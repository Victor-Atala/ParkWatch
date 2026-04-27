package com.parkwatch.app.di

import com.parkwatch.app.data.repository.ReportRepositoryImpl
import com.parkwatch.app.data.repository.AuthRepositoryImpl
import com.parkwatch.app.domain.repository.IAuthRepository
import com.parkwatch.app.domain.repository.IReportRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/**
 * RepositoryModule — Vincula interfaces de dominio con implementaciones de datos.
 *
 * Clean Architecture: Hilt sabe que cuando alguien pide IReportRepository
 * debe dar ReportRepositoryImpl. Los UseCases reciben la interfaz, nunca
 * la implementación concreta.
 *
 * @Binds es más eficiente que @Provides para vincular interfaces: no genera
 * código extra, solo una anotación de binding.
 */
@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindReportRepository(
        impl: ReportRepositoryImpl
    ): IReportRepository

    @Binds
    @Singleton
    abstract fun bindAuthRepository(
        impl: AuthRepositoryImpl
    ): IAuthRepository
}
