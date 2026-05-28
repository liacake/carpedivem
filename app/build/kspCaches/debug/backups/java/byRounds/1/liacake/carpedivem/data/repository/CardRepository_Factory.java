package liacake.carpedivem.data.repository;

import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import javax.annotation.processing.Generated;
import javax.inject.Provider;
import liacake.carpedivem.data.api.YgoApiService;
import liacake.carpedivem.data.db.CardDao;

@ScopeMetadata("javax.inject.Singleton")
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
public final class CardRepository_Factory implements Factory<CardRepository> {
  private final Provider<YgoApiService> apiProvider;

  private final Provider<CardDao> daoProvider;

  public CardRepository_Factory(Provider<YgoApiService> apiProvider,
      Provider<CardDao> daoProvider) {
    this.apiProvider = apiProvider;
    this.daoProvider = daoProvider;
  }

  @Override
  public CardRepository get() {
    return newInstance(apiProvider.get(), daoProvider.get());
  }

  public static CardRepository_Factory create(Provider<YgoApiService> apiProvider,
      Provider<CardDao> daoProvider) {
    return new CardRepository_Factory(apiProvider, daoProvider);
  }

  public static CardRepository newInstance(YgoApiService api, CardDao dao) {
    return new CardRepository(api, dao);
  }
}
