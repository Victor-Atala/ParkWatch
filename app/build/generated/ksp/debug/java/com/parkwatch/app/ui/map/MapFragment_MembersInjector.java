package com.parkwatch.app.ui.map;

import com.parkwatch.app.hardware.HardwareManager;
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
public final class MapFragment_MembersInjector implements MembersInjector<MapFragment> {
  private final Provider<HardwareManager> hardwareManagerProvider;

  public MapFragment_MembersInjector(Provider<HardwareManager> hardwareManagerProvider) {
    this.hardwareManagerProvider = hardwareManagerProvider;
  }

  public static MembersInjector<MapFragment> create(
      Provider<HardwareManager> hardwareManagerProvider) {
    return new MapFragment_MembersInjector(hardwareManagerProvider);
  }

  @Override
  public void injectMembers(MapFragment instance) {
    injectHardwareManager(instance, hardwareManagerProvider.get());
  }

  @InjectedFieldSignature("com.parkwatch.app.ui.map.MapFragment.hardwareManager")
  public static void injectHardwareManager(MapFragment instance, HardwareManager hardwareManager) {
    instance.hardwareManager = hardwareManager;
  }
}
