package com.habittracker.app.data.repository;

import com.habittracker.app.data.local.HabitDao;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.Provider;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import javax.annotation.processing.Generated;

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
    "deprecation",
    "nullness:initialization.field.uninitialized"
})
public final class LocalHabitRepository_Factory implements Factory<LocalHabitRepository> {
  private final Provider<HabitDao> daoProvider;

  private LocalHabitRepository_Factory(Provider<HabitDao> daoProvider) {
    this.daoProvider = daoProvider;
  }

  @Override
  public LocalHabitRepository get() {
    return newInstance(daoProvider.get());
  }

  public static LocalHabitRepository_Factory create(Provider<HabitDao> daoProvider) {
    return new LocalHabitRepository_Factory(daoProvider);
  }

  public static LocalHabitRepository newInstance(HabitDao dao) {
    return new LocalHabitRepository(dao);
  }
}
