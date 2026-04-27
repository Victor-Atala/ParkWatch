package com.parkwatch.app.domain.usecase;

import com.parkwatch.app.domain.repository.IReportRepository;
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
public final class RefreshReportsUseCase_Factory implements Factory<RefreshReportsUseCase> {
  private final Provider<IReportRepository> repositoryProvider;

  public RefreshReportsUseCase_Factory(Provider<IReportRepository> repositoryProvider) {
    this.repositoryProvider = repositoryProvider;
  }

  @Override
  public RefreshReportsUseCase get() {
    return newInstance(repositoryProvider.get());
  }

  public static RefreshReportsUseCase_Factory create(
      Provider<IReportRepository> repositoryProvider) {
    return new RefreshReportsUseCase_Factory(repositoryProvider);
  }

  public static RefreshReportsUseCase newInstance(IReportRepository repository) {
    return new RefreshReportsUseCase(repository);
  }
}
