package liacake.carpedivem.data.repository;

import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import javax.annotation.processing.Generated;
import javax.inject.Provider;
import liacake.carpedivem.data.db.DeckDao;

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
public final class DeckRepository_Factory implements Factory<DeckRepository> {
  private final Provider<DeckDao> daoProvider;

  public DeckRepository_Factory(Provider<DeckDao> daoProvider) {
    this.daoProvider = daoProvider;
  }

  @Override
  public DeckRepository get() {
    return newInstance(daoProvider.get());
  }

  public static DeckRepository_Factory create(Provider<DeckDao> daoProvider) {
    return new DeckRepository_Factory(daoProvider);
  }

  public static DeckRepository newInstance(DeckDao dao) {
    return new DeckRepository(dao);
  }
}
