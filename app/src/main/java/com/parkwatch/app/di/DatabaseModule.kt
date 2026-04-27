package com.parkwatch.app.di

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.parkwatch.app.data.local.ReportDao
import com.parkwatch.app.data.local.ReportEntity
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Database(entities = [ReportEntity::class], version = 3, exportSchema = false)
abstract class ParkWatchDatabase : RoomDatabase() {
    abstract fun reportDao(): ReportDao
}

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): ParkWatchDatabase =
        Room.databaseBuilder(
            context,
            ParkWatchDatabase::class.java,
            "parkwatch_db"
        ).fallbackToDestructiveMigration().build()

    @Provides
    @Singleton
    fun provideReportDao(db: ParkWatchDatabase): ReportDao = db.reportDao()
}
