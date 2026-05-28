package com.example.ledger.ui.add;

import com.example.ledger.domain.repository.CategoryRepository;
import com.example.ledger.domain.repository.TransactionRepository;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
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
public final class AddTransactionViewModel_Factory implements Factory<AddTransactionViewModel> {
  private final Provider<TransactionRepository> transactionRepoProvider;

  private final Provider<CategoryRepository> categoryRepoProvider;

  public AddTransactionViewModel_Factory(Provider<TransactionRepository> transactionRepoProvider,
      Provider<CategoryRepository> categoryRepoProvider) {
    this.transactionRepoProvider = transactionRepoProvider;
    this.categoryRepoProvider = categoryRepoProvider;
  }

  @Override
  public AddTransactionViewModel get() {
    return newInstance(transactionRepoProvider.get(), categoryRepoProvider.get());
  }

  public static AddTransactionViewModel_Factory create(
      Provider<TransactionRepository> transactionRepoProvider,
      Provider<CategoryRepository> categoryRepoProvider) {
    return new AddTransactionViewModel_Factory(transactionRepoProvider, categoryRepoProvider);
  }

  public static AddTransactionViewModel newInstance(TransactionRepository transactionRepo,
      CategoryRepository categoryRepo) {
    return new AddTransactionViewModel(transactionRepo, categoryRepo);
  }
}
