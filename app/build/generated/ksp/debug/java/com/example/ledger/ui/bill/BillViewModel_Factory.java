package com.example.ledger.ui.bill;

import com.example.ledger.domain.repository.BudgetRepository;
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
public final class BillViewModel_Factory implements Factory<BillViewModel> {
  private final Provider<TransactionRepository> transactionRepoProvider;

  private final Provider<BudgetRepository> budgetRepoProvider;

  private final Provider<CategoryRepository> categoryRepoProvider;

  public BillViewModel_Factory(Provider<TransactionRepository> transactionRepoProvider,
      Provider<BudgetRepository> budgetRepoProvider,
      Provider<CategoryRepository> categoryRepoProvider) {
    this.transactionRepoProvider = transactionRepoProvider;
    this.budgetRepoProvider = budgetRepoProvider;
    this.categoryRepoProvider = categoryRepoProvider;
  }

  @Override
  public BillViewModel get() {
    return newInstance(transactionRepoProvider.get(), budgetRepoProvider.get(), categoryRepoProvider.get());
  }

  public static BillViewModel_Factory create(
      Provider<TransactionRepository> transactionRepoProvider,
      Provider<BudgetRepository> budgetRepoProvider,
      Provider<CategoryRepository> categoryRepoProvider) {
    return new BillViewModel_Factory(transactionRepoProvider, budgetRepoProvider, categoryRepoProvider);
  }

  public static BillViewModel newInstance(TransactionRepository transactionRepo,
      BudgetRepository budgetRepo, CategoryRepository categoryRepo) {
    return new BillViewModel(transactionRepo, budgetRepo, categoryRepo);
  }
}
