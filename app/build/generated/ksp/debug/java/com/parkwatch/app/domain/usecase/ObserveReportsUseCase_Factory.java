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
public final class ObserveReportsUseCase_Factory implements Factory<ObserveReportsUseCase> {
  private final Provider<IReportRepository> repositoryProvider;

  public ObserveReportsUseCase_Factory(Provider<IReportRepository> repositoryProvider) {
    this.repositoryProvider = repositoryProvider;
  }

  @Override
  public ObserveReportsUseCase get() {
    return newInstance(repositoryProvider.get());
  }

  public static ObserveReportsUseCase_Factory create(
      Provider<IReportRepository> repositoryProvider) {
    return new ObserveReportsUseCase_Factory(repositoryProvider);
  }

  public static ObserveReportsUseCase newInstance(IReportRepository repository) {
    return new ObserveReportsUseCase(repository);
  }
}
