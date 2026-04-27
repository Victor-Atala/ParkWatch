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
public final class GetReportByIdUseCase_Factory implements Factory<GetReportByIdUseCase> {
  private final Provider<IReportRepository> repositoryProvider;

  public GetReportByIdUseCase_Factory(Provider<IReportRepository> repositoryProvider) {
    this.repositoryProvider = repositoryProvider;
  }

  @Override
  public GetReportByIdUseCase get() {
    return newInstance(repositoryProvider.get());
  }

  public static GetReportByIdUseCase_Factory create(
      Provider<IReportRepository> repositoryProvider) {
    return new GetReportByIdUseCase_Factory(repositoryProvider);
  }

  public static GetReportByIdUseCase newInstance(IReportRepository repository) {
    return new GetReportByIdUseCase(repository);
  }
}
