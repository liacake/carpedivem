package liacake.carpedivem.ui.screens.deck;

import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import javax.annotation.processing.Generated;
import javax.inject.Provider;
import liacake.carpedivem.data.repository.DeckRepository;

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
public final class DeckListViewModel_Factory implements Factory<DeckListViewModel> {
  private final Provider<DeckRepository> deckRepositoryProvider;

  public DeckListViewModel_Factory(Provider<DeckRepository> deckRepositoryProvider) {
    this.deckRepositoryProvider = deckRepositoryProvider;
  }

  @Override
  public DeckListViewModel get() {
    return newInstance(deckRepositoryProvider.get());
  }

  public static DeckListViewModel_Factory create(Provider<DeckRepository> deckRepositoryProvider) {
    return new DeckListViewModel_Factory(deckRepositoryProvider);
  }

  public static DeckListViewModel newInstance(DeckRepository deckRepository) {
    return new DeckListViewModel(deckRepository);
  }
}
