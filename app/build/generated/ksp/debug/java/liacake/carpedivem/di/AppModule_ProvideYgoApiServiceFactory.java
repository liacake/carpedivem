package liacake.carpedivem.di;

import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.Preconditions;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import javax.annotation.processing.Generated;
import javax.inject.Provider;
import liacake.carpedivem.data.api.YgoApiService;
import retrofit2.Retrofit;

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
public final class AppModule_ProvideYgoApiServiceFactory implements Factory<YgoApiService> {
  private final Provider<Retrofit> retrofitProvider;

  public AppModule_ProvideYgoApiServiceFactory(Provider<Retrofit> retrofitProvider) {
    this.retrofitProvider = retrofitProvider;
  }

  @Override
  public YgoApiService get() {
    return provideYgoApiService(retrofitProvider.get());
  }

  public static AppModule_ProvideYgoApiServiceFactory create(Provider<Retrofit> retrofitProvider) {
    return new AppModule_ProvideYgoApiServiceFactory(retrofitProvider);
  }

  public static YgoApiService provideYgoApiService(Retrofit retrofit) {
    return Preconditions.checkNotNullFromProvides(AppModule.INSTANCE.provideYgoApiService(retrofit));
  }
}
