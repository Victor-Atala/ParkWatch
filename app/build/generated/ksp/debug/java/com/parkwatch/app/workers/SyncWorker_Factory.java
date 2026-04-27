package com.parkwatch.app.workers;

import android.content.Context;
import androidx.work.WorkerParameters;
import com.parkwatch.app.domain.repository.IReportRepository;
import dagger.internal.DaggerGenerated;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import javax.annotation.processing.Generated;
import javax.inject.Provider;

@ScopeMetadata
@QualifierMetadata
@DaggerGenerated
@Generated(
    value = "dagger.internal.codegen.ComponentProcessor",
    comments = "https://dagger.dev"
)
@SuppressWarnings({
    "unchecked",
    "rawtypes",
    "KotlinInternal",
    "KotlinInternalInJava",
    "cast"
})
public final class SyncWorker_Factory {
  private final Provider<IReportRepository> reportRepositoryProvider;

  public SyncWorker_Factory(Provider<IReportRepository> reportRepositoryProvider) {
    this.reportRepositoryProvider = reportRepositoryProvider;
  }

  public SyncWorker get(Context context, WorkerParameters params) {
    return newInstance(context, params, reportRepositoryProvider.get());
  }

  public static SyncWorker_Factory create(Provider<IReportRepository> reportRepositoryProvider) {
    return new SyncWorker_Factory(reportRepositoryProvider);
  }

  public static SyncWorker newInstance(Context context, WorkerParameters params,
      IReportRepository reportRepository) {
    return new SyncWorker(context, params, reportRepository);
  }
}
