package liacake.carpedivem.worker;

import android.content.Context;
import androidx.datastore.core.DataStore;
import androidx.datastore.preferences.core.Preferences;
import androidx.work.WorkerParameters;
import dagger.internal.DaggerGenerated;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import javax.annotation.processing.Generated;
import javax.inject.Provider;
import liacake.carpedivem.data.repository.CardRepository;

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
    "deprecation"
})
public final class CardSyncWorker_Factory {
  private final Provider<CardRepository> cardRepositoryProvider;

  private final Provider<DataStore<Preferences>> dataStoreProvider;

  public CardSyncWorker_Factory(Provider<CardRepository> cardRepositoryProvider,
      Provider<DataStore<Preferences>> dataStoreProvider) {
    this.cardRepositoryProvider = cardRepositoryProvider;
    this.dataStoreProvider = dataStoreProvider;
  }

  public CardSyncWorker get(Context appContext, WorkerParameters workerParams) {
    return newInstance(appContext, workerParams, cardRepositoryProvider.get(), dataStoreProvider.get());
  }

  public static CardSyncWorker_Factory create(Provider<CardRepository> cardRepositoryProvider,
      Provider<DataStore<Preferences>> dataStoreProvider) {
    return new CardSyncWorker_Factory(cardRepositoryProvider, dataStoreProvider);
  }

  public static CardSyncWorker newInstance(Context appContext, WorkerParameters workerParams,
      CardRepository cardRepository, DataStore<Preferences> dataStore) {
    return new CardSyncWorker(appContext, workerParams, cardRepository, dataStore);
  }
}
