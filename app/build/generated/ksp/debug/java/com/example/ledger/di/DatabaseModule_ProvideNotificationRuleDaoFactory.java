package com.example.ledger.di;

import com.example.ledger.data.local.AppDatabase;
import com.example.ledger.data.local.dao.NotificationRuleDao;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.Preconditions;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import javax.annotation.processing.Generated;
import javax.inject.Provider;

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
public final class DatabaseModule_ProvideNotificationRuleDaoFactory implements Factory<NotificationRuleDao> {
  private final Provider<AppDatabase> dbProvider;

  public DatabaseModule_ProvideNotificationRuleDaoFactory(Provider<AppDatabase> dbProvider) {
    this.dbProvider = dbProvider;
  }

  @Override
  public NotificationRuleDao get() {
    return provideNotificationRuleDao(dbProvider.get());
  }

  public static DatabaseModule_ProvideNotificationRuleDaoFactory create(
      Provider<AppDatabase> dbProvider) {
    return new DatabaseModule_ProvideNotificationRuleDaoFactory(dbProvider);
  }

  public static NotificationRuleDao provideNotificationRuleDao(AppDatabase db) {
    return Preconditions.checkNotNullFromProvides(DatabaseModule.INSTANCE.provideNotificationRuleDao(db));
  }
}
