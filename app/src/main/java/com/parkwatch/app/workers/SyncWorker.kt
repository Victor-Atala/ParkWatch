package com.parkwatch.app.workers

import android.content.Context
import android.util.Log
import androidx.hilt.work.HiltWorker
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import androidx.work.*
import com.parkwatch.app.domain.repository.IReportRepository

/**
 * SyncWorker — WorkManager para sincronización periódica.
 *
 * Cambio Clean Architecture:
 * - Depende de IReportRepository (interfaz del dominio), no de ReportRepository (impl)
 * - Si mañana cambia la fuente de datos, este Worker no necesita modificarse
 */
@HiltWorker
class SyncWorker @AssistedInject constructor(
    @Assisted context: Context,
    @Assisted params: WorkerParameters,
    private val reportRepository: IReportRepository      // ← interfaz, no impl
) : CoroutineWorker(context, params) {

    companion object {
        const val WORK_NAME = "parkwatch_sync_worker"
        private const val TAG = "SyncWorker"


        fun startImmediateSync(context: Context) {
            val constraints = Constraints.Builder()
                .setRequiredNetworkType(NetworkType.CONNECTED)
                .build()

            val request = OneTimeWorkRequestBuilder<SyncWorker>()
                .setConstraints(constraints)
                .build()

            WorkManager.getInstance(context).enqueueUniqueWork(
                "one_time_sync_${System.currentTimeMillis()}",
                ExistingWorkPolicy.REPLACE,
                request
            )
        }
    }

    override suspend fun doWork(): Result {
        Log.d(TAG, "⚙️ Sincronizando reportes en background...")
        return reportRepository.refreshReports()
            .fold(
                onSuccess = {
                    Log.d(TAG, "✅ Sincronización exitosa")
                    Result.success()
                },
                onFailure = { e ->
                    Log.w(TAG, "⚠️ Error: ${e.message}, reintentando...")
                    Result.retry()
                }
            )
    }
}
