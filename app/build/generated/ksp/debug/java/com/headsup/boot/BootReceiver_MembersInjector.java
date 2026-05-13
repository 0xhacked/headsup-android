package com.headsup.boot;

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
public final class BootReceiver_MembersInjector implements MembersInjector<BootReceiver> {
  private final Provider<PostureSettingsRepository> settingsProvider;

  public BootReceiver_MembersInjector(Provider<PostureSettingsRepository> settingsProvider) {
    this.settingsProvider = settingsProvider;
  }

  public static MembersInjector<BootReceiver> create(
      Provider<PostureSettingsRepository> settingsProvider) {
    return new BootReceiver_MembersInjector(settingsProvider);
  }

  @Override
  public void injectMembers(BootReceiver instance) {
    injectSettings(instance, settingsProvider.get());
  }

  @InjectedFieldSignature("com.headsup.boot.BootReceiver.settings")
  public static void injectSettings(BootReceiver instance, PostureSettingsRepository settings) {
    instance.settings = settings;
  }
}
