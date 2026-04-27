package com.parkwatch.app.viewmodel;

import com.parkwatch.app.domain.usecase.CheckLoginStatusUseCase;
import com.parkwatch.app.domain.usecase.GetUserInfoUseCase;
import com.parkwatch.app.domain.usecase.LoginUseCase;
import com.parkwatch.app.domain.usecase.LogoutUseCase;
import com.parkwatch.app.domain.usecase.RegisterUseCase;
import com.parkwatch.app.websocket.WebSocketManager;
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
public final class AuthViewModel_Factory implements Factory<AuthViewModel> {
  private final Provider<LoginUseCase> loginUseCaseProvider;

  private final Provider<RegisterUseCase> registerUseCaseProvider;

  private final Provider<LogoutUseCase> logoutUseCaseProvider;

  private final Provider<CheckLoginStatusUseCase> checkLoginStatusProvider;

  private final Provider<GetUserInfoUseCase> getUserInfoProvider;

  private final Provider<WebSocketManager> webSocketManagerProvider;

  public AuthViewModel_Factory(Provider<LoginUseCase> loginUseCaseProvider,
      Provider<RegisterUseCase> registerUseCaseProvider,
      Provider<LogoutUseCase> logoutUseCaseProvider,
      Provider<CheckLoginStatusUseCase> checkLoginStatusProvider,
      Provider<GetUserInfoUseCase> getUserInfoProvider,
      Provider<WebSocketManager> webSocketManagerProvider) {
    this.loginUseCaseProvider = loginUseCaseProvider;
    this.registerUseCaseProvider = registerUseCaseProvider;
    this.logoutUseCaseProvider = logoutUseCaseProvider;
    this.checkLoginStatusProvider = checkLoginStatusProvider;
    this.getUserInfoProvider = getUserInfoProvider;
    this.webSocketManagerProvider = webSocketManagerProvider;
  }

  @Override
  public AuthViewModel get() {
    return newInstance(loginUseCaseProvider.get(), registerUseCaseProvider.get(), logoutUseCaseProvider.get(), checkLoginStatusProvider.get(), getUserInfoProvider.get(), webSocketManagerProvider.get());
  }

  public static AuthViewModel_Factory create(Provider<LoginUseCase> loginUseCaseProvider,
      Provider<RegisterUseCase> registerUseCaseProvider,
      Provider<LogoutUseCase> logoutUseCaseProvider,
      Provider<CheckLoginStatusUseCase> checkLoginStatusProvider,
      Provider<GetUserInfoUseCase> getUserInfoProvider,
      Provider<WebSocketManager> webSocketManagerProvider) {
    return new AuthViewModel_Factory(loginUseCaseProvider, registerUseCaseProvider, logoutUseCaseProvider, checkLoginStatusProvider, getUserInfoProvider, webSocketManagerProvider);
  }

  public static AuthViewModel newInstance(LoginUseCase loginUseCase,
      RegisterUseCase registerUseCase, LogoutUseCase logoutUseCase,
      CheckLoginStatusUseCase checkLoginStatus, GetUserInfoUseCase getUserInfo,
      WebSocketManager webSocketManager) {
    return new AuthViewModel(loginUseCase, registerUseCase, logoutUseCase, checkLoginStatus, getUserInfo, webSocketManager);
  }
}
