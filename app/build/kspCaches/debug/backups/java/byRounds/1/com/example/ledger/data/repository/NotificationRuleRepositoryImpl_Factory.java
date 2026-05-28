package com.example.ledger.data.repository;

import com.example.ledger.data.local.dao.NotificationRuleDao;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import javax.annotation.processing.Generated;
import javax.inject.Provider;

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
public final class NotificationRuleRepositoryImpl_Factory implements Factory<NotificationRuleRepositoryImpl> {
  private final Provider<NotificationRuleDao> daoProvider;

  public NotificationRuleRepositoryImpl_Factory(Provider<NotificationRuleDao> daoProvider) {
    this.daoProvider = daoProvider;
  }

  @Override
  public NotificationRuleRepositoryImpl get() {
    return newInstance(daoProvider.get());
  }

  public static NotificationRuleRepositoryImpl_Factory create(
      Provider<NotificationRuleDao> daoProvider) {
    return new NotificationRuleRepositoryImpl_Factory(daoProvider);
  }

  public static NotificationRuleRepositoryImpl newInstance(NotificationRuleDao dao) {
    return new NotificationRuleRepositoryImpl(dao);
  }
}
