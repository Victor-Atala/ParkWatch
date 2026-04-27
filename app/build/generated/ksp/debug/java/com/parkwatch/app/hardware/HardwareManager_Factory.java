package com.parkwatch.app.hardware;

import android.content.Context;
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
public final class HardwareManager_Factory implements Factory<HardwareManager> {
  private final Provider<Context> contextProvider;

  public HardwareManager_Factory(Provider<Context> contextProvider) {
    this.contextProvider = contextProvider;
  }

  @Override
  public HardwareManager get() {
    return newInstance(contextProvider.get());
  }

  public static HardwareManager_Factory create(Provider<Context> contextProvider) {
    return new HardwareManager_Factory(contextProvider);
  }

  public static HardwareManager newInstance(Context context) {
    return new HardwareManager(context);
  }
}
