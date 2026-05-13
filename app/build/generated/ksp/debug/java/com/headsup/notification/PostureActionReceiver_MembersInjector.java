package com.headsup.notification;

import com.headsup.data.PostureSettingsRepository;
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
public final class PostureActionReceiver_MembersInjector implements MembersInjector<PostureActionReceiver> {
  private final Provider<PostureSettingsRepository> settingsProvider;

  public PostureActionReceiver_MembersInjector(
      Provider<PostureSettingsRepository> settingsProvider) {
    this.settingsProvider = settingsProvider;
  }

  public static MembersInjector<PostureActionReceiver> create(
      Provider<PostureSettingsRepository> settingsProvider) {
    return new PostureActionReceiver_MembersInjector(settingsProvider);
  }

  @Override
  public void injectMembers(PostureActionReceiver instance) {
    injectSettings(instance, settingsProvider.get());
  }

  @InjectedFieldSignature("com.headsup.notification.PostureActionReceiver.settings")
  public static void injectSettings(PostureActionReceiver instance,
      PostureSettingsRepository settings) {
    instance.settings = settings;
  }
}
