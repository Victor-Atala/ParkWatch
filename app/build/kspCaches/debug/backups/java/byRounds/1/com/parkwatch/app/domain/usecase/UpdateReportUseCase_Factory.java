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
public final class UpdateReportUseCase_Factory implements Factory<UpdateReportUseCase> {
  private final Provider<IReportRepository> repositoryProvider;

  public UpdateReportUseCase_Factory(Provider<IReportRepository> repositoryProvider) {
    this.repositoryProvider = repositoryProvider;
  }

  @Override
  public UpdateReportUseCase get() {
    return newInstance(repositoryProvider.get());
  }

  public static UpdateReportUseCase_Factory create(Provider<IReportRepository> repositoryProvider) {
    return new UpdateReportUseCase_Factory(repositoryProvider);
  }

  public static UpdateReportUseCase newInstance(IReportRepository repository) {
    return new UpdateReportUseCase(repository);
  }
}
