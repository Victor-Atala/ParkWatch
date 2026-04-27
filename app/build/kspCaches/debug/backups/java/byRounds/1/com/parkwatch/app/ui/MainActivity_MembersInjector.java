package com.parkwatch.app.ui;

import com.parkwatch.app.websocket.WebSocketManager;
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
public final class MainActivity_MembersInjector implements MembersInjector<MainActivity> {
  private final Provider<WebSocketManager> webSocketManagerProvider;

  public MainActivity_MembersInjector(Provider<WebSocketManager> webSocketManagerProvider) {
    this.webSocketManagerProvider = webSocketManagerProvider;
  }

  public static MembersInjector<MainActivity> create(
      Provider<WebSocketManager> webSocketManagerProvider) {
    return new MainActivity_MembersInjector(webSocketManagerProvider);
  }

  @Override
  public void injectMembers(MainActivity instance) {
    injectWebSocketManager(instance, webSocketManagerProvider.get());
  }

  @InjectedFieldSignature("com.parkwatch.app.ui.MainActivity.webSocketManager")
  public static void injectWebSocketManager(MainActivity instance,
      WebSocketManager webSocketManager) {
    instance.webSocketManager = webSocketManager;
  }
}
