package com.parkwatch.app.di;

import android.content.Context;
import com.parkwatch.app.domain.repository.IReportRepository;
import com.parkwatch.app.websocket.WebSocketManager;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.Preconditions;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import javax.annotation.processing.Generated;
import javax.inject.Provider;
import okhttp3.OkHttpClient;

@ScopeMetadata("javax.inject.Singleton")
@QualifierMetadata("dagger.hilt.android.qualifiers.ApplicationContext")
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
public final class WebSocketModule_ProvideWebSocketManagerFactory implements Factory<WebSocketManager> {
  private final Provider<Context> contextProvider;

  private final Provider<OkHttpClient> okHttpClientProvider;

  private final Provider<IReportRepository> reportRepositoryProvider;

  public WebSocketModule_ProvideWebSocketManagerFactory(Provider<Context> contextProvider,
      Provider<OkHttpClient> okHttpClientProvider,
      Provider<IReportRepository> reportRepositoryProvider) {
    this.contextProvider = contextProvider;
    this.okHttpClientProvider = okHttpClientProvider;
    this.reportRepositoryProvider = reportRepositoryProvider;
  }

  @Override
  public WebSocketManager get() {
    return provideWebSocketManager(contextProvider.get(), okHttpClientProvider.get(), reportRepositoryProvider.get());
  }

  public static WebSocketModule_ProvideWebSocketManagerFactory create(
      Provider<Context> contextProvider, Provider<OkHttpClient> okHttpClientProvider,
      Provider<IReportRepository> reportRepositoryProvider) {
    return new WebSocketModule_ProvideWebSocketManagerFactory(contextProvider, okHttpClientProvider, reportRepositoryProvider);
  }

  public static WebSocketManager provideWebSocketManager(Context context, OkHttpClient okHttpClient,
      IReportRepository reportRepository) {
    return Preconditions.checkNotNullFromProvides(WebSocketModule.INSTANCE.provideWebSocketManager(context, okHttpClient, reportRepository));
  }
}
