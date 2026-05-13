package com.headsup.ui.home;

import android.content.Context;
import com.headsup.data.PostureSettingsRepository;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.Provider;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import javax.annotation.processing.Generated;

@ScopeMetadata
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
public final class HomeViewModel_Factory implements Factory<HomeViewModel> {
  private final Provider<Context> contextProvider;

  private final Provider<PostureSettingsRepository> repoProvider;

  public HomeViewModel_Factory(Provider<Context> contextProvider,
      Provider<PostureSettingsRepository> repoProvider) {
    this.contextProvider = contextProvider;
    this.repoProvider = repoProvider;
  }

  @Override
  public HomeViewModel get() {
    return newInstance(contextProvider.get(), repoProvider.get());
  }

  public static HomeViewModel_Factory create(Provider<Context> contextProvider,
      Provider<PostureSettingsRepository> repoProvider) {
    return new HomeViewModel_Factory(contextProvider, repoProvider);
  }

  public static HomeViewModel newInstance(Context context, PostureSettingsRepository repo) {
    return new HomeViewModel(context, repo);
  }
}
