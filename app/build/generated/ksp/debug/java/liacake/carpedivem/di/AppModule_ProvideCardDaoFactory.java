package liacake.carpedivem.di;

import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.Preconditions;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import javax.annotation.processing.Generated;
import javax.inject.Provider;
import liacake.carpedivem.data.db.CardDao;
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
public final class AppModule_ProvideCardDaoFactory implements Factory<CardDao> {
  private final Provider<YgoDatabase> dbProvider;

  public AppModule_ProvideCardDaoFactory(Provider<YgoDatabase> dbProvider) {
    this.dbProvider = dbProvider;
  }

  @Override
  public CardDao get() {
    return provideCardDao(dbProvider.get());
  }

  public static AppModule_ProvideCardDaoFactory create(Provider<YgoDatabase> dbProvider) {
    return new AppModule_ProvideCardDaoFactory(dbProvider);
  }

  public static CardDao provideCardDao(YgoDatabase db) {
    return Preconditions.checkNotNullFromProvides(AppModule.INSTANCE.provideCardDao(db));
  }
}
