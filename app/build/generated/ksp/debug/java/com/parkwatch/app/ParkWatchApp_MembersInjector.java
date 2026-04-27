package com.parkwatch.app;

import androidx.hilt.work.HiltWorkerFactory;
import dagger.MembersInjector;
import dagger.internal.DaggerGenerated;
import dagger.internal.InjectedFieldSignature;
import dagger.internal.QualifierMetadata;
import javax.annotation.processing.Generated;
import javax.inject.Provider;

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
public final class ParkWatchApp_MembersInjector implements MembersInjector<ParkWatchApp> {
  private final Provider<HiltWorkerFactory> workerFactoryProvider;

  public ParkWatchApp_MembersInjector(Provider<HiltWorkerFactory> workerFactoryProvider) {
    this.workerFactoryProvider = workerFactoryProvider;
  }

  public static MembersInjector<ParkWatchApp> create(
      Provider<HiltWorkerFactory> workerFactoryProvider) {
    return new ParkWatchApp_MembersInjector(workerFactoryProvider);
  }

  @Override
  public void injectMembers(ParkWatchApp instance) {
    injectWorkerFactory(instance, workerFactoryProvider.get());
  }

  @InjectedFieldSignature("com.parkwatch.app.ParkWatchApp.workerFactory")
  public static void injectWorkerFactory(ParkWatchApp instance, HiltWorkerFactory workerFactory) {
    instance.workerFactory = workerFactory;
  }
}
