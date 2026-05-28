package com.example.ledger.data.notification;

import com.example.ledger.data.local.dao.TransactionDao;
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
public final class TransactionCreator_Factory implements Factory<TransactionCreator> {
  private final Provider<TransactionDao> transactionDaoProvider;

  public TransactionCreator_Factory(Provider<TransactionDao> transactionDaoProvider) {
    this.transactionDaoProvider = transactionDaoProvider;
  }

  @Override
  public TransactionCreator get() {
    return newInstance(transactionDaoProvider.get());
  }

  public static TransactionCreator_Factory create(Provider<TransactionDao> transactionDaoProvider) {
    return new TransactionCreator_Factory(transactionDaoProvider);
  }

  public static TransactionCreator newInstance(TransactionDao transactionDao) {
    return new TransactionCreator(transactionDao);
  }
}
