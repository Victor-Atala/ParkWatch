package com.parkwatch.app.viewmodel;

import com.parkwatch.app.domain.usecase.CreateReportUseCase;
import com.parkwatch.app.domain.usecase.DeleteReportUseCase;
import com.parkwatch.app.domain.usecase.GetReportByIdUseCase;
import com.parkwatch.app.domain.usecase.ObserveReportsUseCase;
import com.parkwatch.app.domain.usecase.RefreshReportsUseCase;
import com.parkwatch.app.domain.usecase.UpdateReportUseCase;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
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
public final class ReportViewModel_Factory implements Factory<ReportViewModel> {
  private final Provider<ObserveReportsUseCase> observeReportsProvider;

  private final Provider<RefreshReportsUseCase> refreshReportsProvider;

  private final Provider<GetReportByIdUseCase> getReportByIdProvider;

  private final Provider<CreateReportUseCase> createReportProvider;

  private final Provider<UpdateReportUseCase> updateReportProvider;

  private final Provider<DeleteReportUseCase> deleteReportProvider;

  public ReportViewModel_Factory(Provider<ObserveReportsUseCase> observeReportsProvider,
      Provider<RefreshReportsUseCase> refreshReportsProvider,
      Provider<GetReportByIdUseCase> getReportByIdProvider,
      Provider<CreateReportUseCase> createReportProvider,
      Provider<UpdateReportUseCase> updateReportProvider,
      Provider<DeleteReportUseCase> deleteReportProvider) {
    this.observeReportsProvider = observeReportsProvider;
    this.refreshReportsProvider = refreshReportsProvider;
    this.getReportByIdProvider = getReportByIdProvider;
    this.createReportProvider = createReportProvider;
    this.updateReportProvider = updateReportProvider;
    this.deleteReportProvider = deleteReportProvider;
  }

  @Override
  public ReportViewModel get() {
    return newInstance(observeReportsProvider.get(), refreshReportsProvider.get(), getReportByIdProvider.get(), createReportProvider.get(), updateReportProvider.get(), deleteReportProvider.get());
  }

  public static ReportViewModel_Factory create(
      Provider<ObserveReportsUseCase> observeReportsProvider,
      Provider<RefreshReportsUseCase> refreshReportsProvider,
      Provider<GetReportByIdUseCase> getReportByIdProvider,
      Provider<CreateReportUseCase> createReportProvider,
      Provider<UpdateReportUseCase> updateReportProvider,
      Provider<DeleteReportUseCase> deleteReportProvider) {
    return new ReportViewModel_Factory(observeReportsProvider, refreshReportsProvider, getReportByIdProvider, createReportProvider, updateReportProvider, deleteReportProvider);
  }

  public static ReportViewModel newInstance(ObserveReportsUseCase observeReports,
      RefreshReportsUseCase refreshReports, GetReportByIdUseCase getReportById,
      CreateReportUseCase createReport, UpdateReportUseCase updateReport,
      DeleteReportUseCase deleteReport) {
    return new ReportViewModel(observeReports, refreshReports, getReportById, createReport, updateReport, deleteReport);
  }
}
