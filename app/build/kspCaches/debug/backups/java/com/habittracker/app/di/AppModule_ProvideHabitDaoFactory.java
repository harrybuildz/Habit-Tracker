package com.habittracker.app.di;

import com.habittracker.app.data.local.HabitDao;
import com.habittracker.app.data.local.HabitDatabase;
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
public final class AppModule_ProvideHabitDaoFactory implements Factory<HabitDao> {
  private final Provider<HabitDatabase> databaseProvider;

  private AppModule_ProvideHabitDaoFactory(Provider<HabitDatabase> databaseProvider) {
    this.databaseProvider = databaseProvider;
  }

  @Override
  public HabitDao get() {
    return provideHabitDao(databaseProvider.get());
  }

  public static AppModule_ProvideHabitDaoFactory create(Provider<HabitDatabase> databaseProvider) {
    return new AppModule_ProvideHabitDaoFactory(databaseProvider);
  }

  public static HabitDao provideHabitDao(HabitDatabase database) {
    return Preconditions.checkNotNullFromProvides(AppModule.INSTANCE.provideHabitDao(database));
  }
}
