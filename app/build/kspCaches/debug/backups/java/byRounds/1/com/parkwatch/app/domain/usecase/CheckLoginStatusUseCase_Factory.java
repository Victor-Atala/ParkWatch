package com.parkwatch.app.domain.usecase;

import com.parkwatch.app.domain.repository.IAuthRepository;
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
public final class CheckLoginStatusUseCase_Factory implements Factory<CheckLoginStatusUseCase> {
  private final Provider<IAuthRepository> repositoryProvider;

  public CheckLoginStatusUseCase_Factory(Provider<IAuthRepository> repositoryProvider) {
    this.repositoryProvider = repositoryProvider;
  }

  @Override
  public CheckLoginStatusUseCase get() {
    return newInstance(repositoryProvider.get());
  }

  public static CheckLoginStatusUseCase_Factory create(
      Provider<IAuthRepository> repositoryProvider) {
    return new CheckLoginStatusUseCase_Factory(repositoryProvider);
  }

  public static CheckLoginStatusUseCase newInstance(IAuthRepository repository) {
    return new CheckLoginStatusUseCase(repository);
  }
}
