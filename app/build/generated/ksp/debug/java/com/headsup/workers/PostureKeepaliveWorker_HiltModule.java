package com.headsup.workers;

import androidx.hilt.work.WorkerAssistedFactory;
import androidx.work.ListenableWorker;
import dagger.Binds;
import dagger.Module;
import dagger.hilt.InstallIn;
import dagger.hilt.codegen.OriginatingElement;
import dagger.hilt.components.SingletonComponent;
import dagger.multibindings.IntoMap;
import dagger.multibindings.StringKey;
import javax.annotation.processing.Generated;

@Generated("androidx.hilt.AndroidXHiltProcessor")
@Module
@InstallIn(SingletonComponent.class)
@OriginatingElement(
    topLevelClass = PostureKeepaliveWorker.class
)
public interface PostureKeepaliveWorker_HiltModule {
  @Binds
  @IntoMap
  @StringKey("com.headsup.workers.PostureKeepaliveWorker")
  WorkerAssistedFactory<? extends ListenableWorker> bind(
      PostureKeepaliveWorker_AssistedFactory factory);
}
