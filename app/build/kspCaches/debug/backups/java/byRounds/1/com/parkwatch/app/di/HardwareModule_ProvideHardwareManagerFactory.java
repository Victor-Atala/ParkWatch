package com.parkwatch.app.di;

import android.content.Context;
import com.parkwatch.app.hardware.HardwareManager;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.Preconditions;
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
public final class HardwareModule_ProvideHardwareManagerFactory implements Factory<HardwareManager> {
  private final Provider<Context> contextProvider;

  public HardwareModule_ProvideHardwareManagerFactory(Provider<Context> contextProvider) {
    this.contextProvider = contextProvider;
  }

  @Override
  public HardwareManager get() {
    return provideHardwareManager(contextProvider.get());
  }

  public static HardwareModule_ProvideHardwareManagerFactory create(
      Provider<Context> contextProvider) {
    return new HardwareModule_ProvideHardwareManagerFactory(contextProvider);
  }

  public static HardwareManager provideHardwareManager(Context context) {
    return Preconditions.checkNotNullFromProvides(HardwareModule.INSTANCE.provideHardwareManager(context));
  }
}
