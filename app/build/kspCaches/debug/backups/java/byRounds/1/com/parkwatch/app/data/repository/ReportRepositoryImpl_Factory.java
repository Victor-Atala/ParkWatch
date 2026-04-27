package com.parkwatch.app.data.repository;

import android.content.Context;
import com.google.gson.Gson;
import com.parkwatch.app.data.local.ReportDao;
import com.parkwatch.app.data.network.ReportApiService;
import com.parkwatch.app.utils.NotificationHelper;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import javax.annotation.processing.Generated;
import javax.inject.Provider;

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
public final class ReportRepositoryImpl_Factory implements Factory<ReportRepositoryImpl> {
  private final Provider<ReportDao> daoProvider;

  private final Provider<ReportApiService> apiProvider;

  private final Provider<Gson> gsonProvider;

  private final Provider<NotificationHelper> notificationHelperProvider;

  private final Provider<Context> contextProvider;

  public ReportRepositoryImpl_Factory(Provider<ReportDao> daoProvider,
      Provider<ReportApiService> apiProvider, Provider<Gson> gsonProvider,
      Provider<NotificationHelper> notificationHelperProvider, Provider<Context> contextProvider) {
    this.daoProvider = daoProvider;
    this.apiProvider = apiProvider;
    this.gsonProvider = gsonProvider;
    this.notificationHelperProvider = notificationHelperProvider;
    this.contextProvider = contextProvider;
  }

  @Override
  public ReportRepositoryImpl get() {
    return newInstance(daoProvider.get(), apiProvider.get(), gsonProvider.get(), notificationHelperProvider.get(), contextProvider.get());
  }

  public static ReportRepositoryImpl_Factory create(Provider<ReportDao> daoProvider,
      Provider<ReportApiService> apiProvider, Provider<Gson> gsonProvider,
      Provider<NotificationHelper> notificationHelperProvider, Provider<Context> contextProvider) {
    return new ReportRepositoryImpl_Factory(daoProvider, apiProvider, gsonProvider, notificationHelperProvider, contextProvider);
  }

  public static ReportRepositoryImpl newInstance(ReportDao dao, ReportApiService api, Gson gson,
      NotificationHelper notificationHelper, Context context) {
    return new ReportRepositoryImpl(dao, api, gson, notificationHelper, context);
  }
}
