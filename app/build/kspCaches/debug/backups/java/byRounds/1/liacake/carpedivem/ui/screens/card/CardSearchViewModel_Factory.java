package liacake.carpedivem.ui.screens.card;

import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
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
public final class CardSearchViewModel_Factory implements Factory<CardSearchViewModel> {
  private final Provider<CardRepository> cardRepositoryProvider;

  public CardSearchViewModel_Factory(Provider<CardRepository> cardRepositoryProvider) {
    this.cardRepositoryProvider = cardRepositoryProvider;
  }

  @Override
  public CardSearchViewModel get() {
    return newInstance(cardRepositoryProvider.get());
  }

  public static CardSearchViewModel_Factory create(
      Provider<CardRepository> cardRepositoryProvider) {
    return new CardSearchViewModel_Factory(cardRepositoryProvider);
  }

  public static CardSearchViewModel newInstance(CardRepository cardRepository) {
    return new CardSearchViewModel(cardRepository);
  }
}
