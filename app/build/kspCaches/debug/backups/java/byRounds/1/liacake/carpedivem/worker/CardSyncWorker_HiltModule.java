package liacake.carpedivem.worker;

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
    topLevelClass = CardSyncWorker.class
)
public interface CardSyncWorker_HiltModule {
  @Binds
  @IntoMap
  @StringKey("liacake.carpedivem.worker.CardSyncWorker")
  WorkerAssistedFactory<? extends ListenableWorker> bind(CardSyncWorker_AssistedFactory factory);
}
