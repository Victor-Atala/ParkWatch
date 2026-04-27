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
public final class CreateReportUseCase_Factory implements Factory<CreateReportUseCase> {
  private final Provider<IReportRepository> repositoryProvider;

  public CreateReportUseCase_Factory(Provider<IReportRepository> repositoryProvider) {
    this.repositoryProvider = repositoryProvider;
  }

  @Override
  public CreateReportUseCase get() {
    return newInstance(repositoryProvider.get());
  }

  public static CreateReportUseCase_Factory create(Provider<IReportRepository> repositoryProvider) {
    return new CreateReportUseCase_Factory(repositoryProvider);
  }

  public static CreateReportUseCase newInstance(IReportRepository repository) {
    return new CreateReportUseCase(repository);
  }
}
