package liacake.carpedivem.worker;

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
    "deprecation"
})
public final class CardSyncWorker_AssistedFactory_Impl implements CardSyncWorker_AssistedFactory {
  private final CardSyncWorker_Factory delegateFactory;

  CardSyncWorker_AssistedFactory_Impl(CardSyncWorker_Factory delegateFactory) {
    this.delegateFactory = delegateFactory;
  }

  @Override
  public CardSyncWorker create(Context p0, WorkerParameters p1) {
    return delegateFactory.get(p0, p1);
  }

  public static Provider<CardSyncWorker_AssistedFactory> create(
      CardSyncWorker_Factory delegateFactory) {
    return InstanceFactory.create(new CardSyncWorker_AssistedFactory_Impl(delegateFactory));
  }

  public static dagger.internal.Provider<CardSyncWorker_AssistedFactory> createFactoryProvider(
      CardSyncWorker_Factory delegateFactory) {
    return InstanceFactory.create(new CardSyncWorker_AssistedFactory_Impl(delegateFactory));
  }
}
