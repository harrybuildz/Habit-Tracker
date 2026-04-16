package com.habittracker.app.di;

import com.habittracker.app.data.local.HabitDao;
import com.habittracker.app.data.repository.HabitRepository;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.Preconditions;
import dagger.internal.Provider;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import javax.annotation.processing.Generated;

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
    "deprecation",
    "nullness:initialization.field.uninitialized"
})
public final class AppModule_ProvideHabitRepositoryFactory implements Factory<HabitRepository> {
  private final Provider<HabitDao> daoProvider;

  private AppModule_ProvideHabitRepositoryFactory(Provider<HabitDao> daoProvider) {
    this.daoProvider = daoProvider;
  }

  @Override
  public HabitRepository get() {
    return provideHabitRepository(daoProvider.get());
  }

  public static AppModule_ProvideHabitRepositoryFactory create(Provider<HabitDao> daoProvider) {
    return new AppModule_ProvideHabitRepositoryFactory(daoProvider);
  }

  public static HabitRepository provideHabitRepository(HabitDao dao) {
    return Preconditions.checkNotNullFromProvides(AppModule.INSTANCE.provideHabitRepository(dao));
  }
}
