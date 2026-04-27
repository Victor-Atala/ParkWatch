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
public final class GetUserInfoUseCase_Factory implements Factory<GetUserInfoUseCase> {
  private final Provider<IAuthRepository> repositoryProvider;

  public GetUserInfoUseCase_Factory(Provider<IAuthRepository> repositoryProvider) {
    this.repositoryProvider = repositoryProvider;
  }

  @Override
  public GetUserInfoUseCase get() {
    return newInstance(repositoryProvider.get());
  }

  public static GetUserInfoUseCase_Factory create(Provider<IAuthRepository> repositoryProvider) {
    return new GetUserInfoUseCase_Factory(repositoryProvider);
  }

  public static GetUserInfoUseCase newInstance(IAuthRepository repository) {
    return new GetUserInfoUseCase(repository);
  }
}
