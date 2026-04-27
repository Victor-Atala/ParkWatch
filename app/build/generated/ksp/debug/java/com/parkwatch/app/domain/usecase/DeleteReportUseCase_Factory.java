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
public final class DeleteReportUseCase_Factory implements Factory<DeleteReportUseCase> {
  private final Provider<IReportRepository> repositoryProvider;

  public DeleteReportUseCase_Factory(Provider<IReportRepository> repositoryProvider) {
    this.repositoryProvider = repositoryProvider;
  }

  @Override
  public DeleteReportUseCase get() {
    return newInstance(repositoryProvider.get());
  }

  public static DeleteReportUseCase_Factory create(Provider<IReportRepository> repositoryProvider) {
    return new DeleteReportUseCase_Factory(repositoryProvider);
  }

  public static DeleteReportUseCase newInstance(IReportRepository repository) {
    return new DeleteReportUseCase(repository);
  }
}
