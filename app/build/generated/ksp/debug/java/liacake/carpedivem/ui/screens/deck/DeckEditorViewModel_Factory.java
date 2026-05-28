package liacake.carpedivem.ui.screens.deck;

import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import javax.annotation.processing.Generated;
import javax.inject.Provider;
import liacake.carpedivem.data.repository.CardRepository;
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
public final class DeckEditorViewModel_Factory implements Factory<DeckEditorViewModel> {
  private final Provider<DeckRepository> deckRepositoryProvider;

  private final Provider<CardRepository> cardRepositoryProvider;

  public DeckEditorViewModel_Factory(Provider<DeckRepository> deckRepositoryProvider,
      Provider<CardRepository> cardRepositoryProvider) {
    this.deckRepositoryProvider = deckRepositoryProvider;
    this.cardRepositoryProvider = cardRepositoryProvider;
  }

  @Override
  public DeckEditorViewModel get() {
    return newInstance(deckRepositoryProvider.get(), cardRepositoryProvider.get());
  }

  public static DeckEditorViewModel_Factory create(Provider<DeckRepository> deckRepositoryProvider,
      Provider<CardRepository> cardRepositoryProvider) {
    return new DeckEditorViewModel_Factory(deckRepositoryProvider, cardRepositoryProvider);
  }

  public static DeckEditorViewModel newInstance(DeckRepository deckRepository,
      CardRepository cardRepository) {
    return new DeckEditorViewModel(deckRepository, cardRepository);
  }
}
