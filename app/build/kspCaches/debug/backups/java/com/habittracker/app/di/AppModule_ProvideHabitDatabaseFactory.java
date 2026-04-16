package com.habittracker.app.di;

import android.content.Context;
import com.habittracker.app.data.local.HabitDatabase;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.Preconditions;
import dagger.internal.Provider;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import javax.annotation.processing.Generated;

@ScopeMetadata("javax.inject.Singleton")
@QualifierMetadata("dagger.hilt.android.qualifiers.ApplicationContext")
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
public final class AppModule_ProvideHabitDatabaseFactory implements Factory<HabitDatabase> {
  private final Provider<Context> contextProvider;

  private AppModule_ProvideHabitDatabaseFactory(Provider<Context> contextProvider) {
    this.contextProvider = contextProvider;
  }

  @Override
  public HabitDatabase get() {
    return provideHabitDatabase(contextProvider.get());
  }

  public static AppModule_ProvideHabitDatabaseFactory create(Provider<Context> contextProvider) {
    return new AppModule_ProvideHabitDatabaseFactory(contextProvider);
  }

  public static HabitDatabase provideHabitDatabase(Context context) {
    return Preconditions.checkNotNullFromProvides(AppModule.INSTANCE.provideHabitDatabase(context));
  }
}
