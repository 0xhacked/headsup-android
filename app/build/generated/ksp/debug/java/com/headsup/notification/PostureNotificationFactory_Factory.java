package com.headsup.notification;

import android.content.Context;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.Provider;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import javax.annotation.processing.Generated;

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
    "cast",
    "deprecation",
    "nullness:initialization.field.uninitialized"
})
public final class PostureNotificationFactory_Factory implements Factory<PostureNotificationFactory> {
  private final Provider<Context> contextProvider;

  public PostureNotificationFactory_Factory(Provider<Context> contextProvider) {
    this.contextProvider = contextProvider;
  }

  @Override
  public PostureNotificationFactory get() {
    return newInstance(contextProvider.get());
  }

  public static PostureNotificationFactory_Factory create(Provider<Context> contextProvider) {
    return new PostureNotificationFactory_Factory(contextProvider);
  }

  public static PostureNotificationFactory newInstance(Context context) {
    return new PostureNotificationFactory(context);
  }
}
