package com.headsup.posture;

import com.headsup.data.PostureSettingsRepository;
import com.headsup.notification.PostureNotificationFactory;
import dagger.MembersInjector;
import dagger.internal.DaggerGenerated;
import dagger.internal.InjectedFieldSignature;
import dagger.internal.Provider;
import dagger.internal.QualifierMetadata;
import javax.annotation.processing.Generated;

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
    "cast",
    "deprecation",
    "nullness:initialization.field.uninitialized"
})
public final class PostureMonitorService_MembersInjector implements MembersInjector<PostureMonitorService> {
  private final Provider<PostureSettingsRepository> settingsRepoProvider;

  private final Provider<PostureNotificationFactory> notificationFactoryProvider;

  public PostureMonitorService_MembersInjector(
      Provider<PostureSettingsRepository> settingsRepoProvider,
      Provider<PostureNotificationFactory> notificationFactoryProvider) {
    this.settingsRepoProvider = settingsRepoProvider;
    this.notificationFactoryProvider = notificationFactoryProvider;
  }

  public static MembersInjector<PostureMonitorService> create(
      Provider<PostureSettingsRepository> settingsRepoProvider,
      Provider<PostureNotificationFactory> notificationFactoryProvider) {
    return new PostureMonitorService_MembersInjector(settingsRepoProvider, notificationFactoryProvider);
  }

  @Override
  public void injectMembers(PostureMonitorService instance) {
    injectSettingsRepo(instance, settingsRepoProvider.get());
    injectNotificationFactory(instance, notificationFactoryProvider.get());
  }

  @InjectedFieldSignature("com.headsup.posture.PostureMonitorService.settingsRepo")
  public static void injectSettingsRepo(PostureMonitorService instance,
      PostureSettingsRepository settingsRepo) {
    instance.settingsRepo = settingsRepo;
  }

  @InjectedFieldSignature("com.headsup.posture.PostureMonitorService.notificationFactory")
  public static void injectNotificationFactory(PostureMonitorService instance,
      PostureNotificationFactory notificationFactory) {
    instance.notificationFactory = notificationFactory;
  }
}
