package liacake.carpedivem;

import androidx.hilt.work.HiltWorkerFactory;
import dagger.MembersInjector;
import dagger.internal.DaggerGenerated;
import dagger.internal.InjectedFieldSignature;
import dagger.internal.QualifierMetadata;
import javax.annotation.processing.Generated;
import javax.inject.Provider;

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
public final class YgoApplication_MembersInjector implements MembersInjector<YgoApplication> {
  private final Provider<HiltWorkerFactory> workerFactoryProvider;

  public YgoApplication_MembersInjector(Provider<HiltWorkerFactory> workerFactoryProvider) {
    this.workerFactoryProvider = workerFactoryProvider;
  }

  public static MembersInjector<YgoApplication> create(
      Provider<HiltWorkerFactory> workerFactoryProvider) {
    return new YgoApplication_MembersInjector(workerFactoryProvider);
  }

  @Override
  public void injectMembers(YgoApplication instance) {
    injectWorkerFactory(instance, workerFactoryProvider.get());
  }

  @InjectedFieldSignature("liacake.carpedivem.YgoApplication.workerFactory")
  public static void injectWorkerFactory(YgoApplication instance, HiltWorkerFactory workerFactory) {
    instance.workerFactory = workerFactory;
  }
}
