package com.headsup.workers;

import android.content.Context;
import androidx.work.WorkerParameters;
import dagger.internal.DaggerGenerated;
import dagger.internal.InstanceFactory;
import javax.annotation.processing.Generated;
import javax.inject.Provider;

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
public final class PostureKeepaliveWorker_AssistedFactory_Impl implements PostureKeepaliveWorker_AssistedFactory {
  private final PostureKeepaliveWorker_Factory delegateFactory;

  PostureKeepaliveWorker_AssistedFactory_Impl(PostureKeepaliveWorker_Factory delegateFactory) {
    this.delegateFactory = delegateFactory;
  }

  @Override
  public PostureKeepaliveWorker create(Context p0, WorkerParameters p1) {
    return delegateFactory.get(p0, p1);
  }

  public static Provider<PostureKeepaliveWorker_AssistedFactory> create(
      PostureKeepaliveWorker_Factory delegateFactory) {
    return InstanceFactory.create(new PostureKeepaliveWorker_AssistedFactory_Impl(delegateFactory));
  }

  public static dagger.internal.Provider<PostureKeepaliveWorker_AssistedFactory> createFactoryProvider(
      PostureKeepaliveWorker_Factory delegateFactory) {
    return InstanceFactory.create(new PostureKeepaliveWorker_AssistedFactory_Impl(delegateFactory));
  }
}
