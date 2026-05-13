package com.headsup.workers;

import android.content.Context;
import androidx.work.WorkerParameters;
import com.headsup.data.PostureSettingsRepository;
import dagger.internal.DaggerGenerated;
import dagger.internal.Provider;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import javax.annotation.processing.Generated;

@ScopeMetadata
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
public final class PostureKeepaliveWorker_Factory {
  private final Provider<PostureSettingsRepository> settingsProvider;

  public PostureKeepaliveWorker_Factory(Provider<PostureSettingsRepository> settingsProvider) {
    this.settingsProvider = settingsProvider;
  }

  public PostureKeepaliveWorker get(Context appContext, WorkerParameters params) {
    return newInstance(appContext, params, settingsProvider.get());
  }

  public static PostureKeepaliveWorker_Factory create(
      Provider<PostureSettingsRepository> settingsProvider) {
    return new PostureKeepaliveWorker_Factory(settingsProvider);
  }

  public static PostureKeepaliveWorker newInstance(Context appContext, WorkerParameters params,
      PostureSettingsRepository settings) {
    return new PostureKeepaliveWorker(appContext, params, settings);
  }
}
