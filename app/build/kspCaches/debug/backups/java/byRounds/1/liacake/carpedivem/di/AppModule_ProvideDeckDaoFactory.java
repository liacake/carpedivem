package liacake.carpedivem.di;

import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.Preconditions;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import javax.annotation.processing.Generated;
import javax.inject.Provider;
import liacake.carpedivem.data.db.DeckDao;
import liacake.carpedivem.data.db.YgoDatabase;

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
public final class AppModule_ProvideDeckDaoFactory implements Factory<DeckDao> {
  private final Provider<YgoDatabase> dbProvider;

  public AppModule_ProvideDeckDaoFactory(Provider<YgoDatabase> dbProvider) {
    this.dbProvider = dbProvider;
  }

  @Override
  public DeckDao get() {
    return provideDeckDao(dbProvider.get());
  }

  public static AppModule_ProvideDeckDaoFactory create(Provider<YgoDatabase> dbProvider) {
    return new AppModule_ProvideDeckDaoFactory(dbProvider);
  }

  public static DeckDao provideDeckDao(YgoDatabase db) {
    return Preconditions.checkNotNullFromProvides(AppModule.INSTANCE.provideDeckDao(db));
  }
}
