package com.headsup;

import androidx.hilt.work.HiltWorkerFactory;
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
public final class HeadsUpApp_MembersInjector implements MembersInjector<HeadsUpApp> {
  private final Provider<HiltWorkerFactory> workerFactoryProvider;

  public HeadsUpApp_MembersInjector(Provider<HiltWorkerFactory> workerFactoryProvider) {
    this.workerFactoryProvider = workerFactoryProvider;
  }

  public static MembersInjector<HeadsUpApp> create(
      Provider<HiltWorkerFactory> workerFactoryProvider) {
    return new HeadsUpApp_MembersInjector(workerFactoryProvider);
  }

  @Override
  public void injectMembers(HeadsUpApp instance) {
    injectWorkerFactory(instance, workerFactoryProvider.get());
  }

  @InjectedFieldSignature("com.headsup.HeadsUpApp.workerFactory")
  public static void injectWorkerFactory(HeadsUpApp instance, HiltWorkerFactory workerFactory) {
    instance.workerFactory = workerFactory;
  }
}
