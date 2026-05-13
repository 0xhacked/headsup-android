package com.headsup.data;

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
public final class PostureSettingsRepository_Factory implements Factory<PostureSettingsRepository> {
  private final Provider<Context> contextProvider;

  public PostureSettingsRepository_Factory(Provider<Context> contextProvider) {
    this.contextProvider = contextProvider;
  }

  @Override
  public PostureSettingsRepository get() {
    return newInstance(contextProvider.get());
  }

  public static PostureSettingsRepository_Factory create(Provider<Context> contextProvider) {
    return new PostureSettingsRepository_Factory(contextProvider);
  }

  public static PostureSettingsRepository newInstance(Context context) {
    return new PostureSettingsRepository(context);
  }
}
