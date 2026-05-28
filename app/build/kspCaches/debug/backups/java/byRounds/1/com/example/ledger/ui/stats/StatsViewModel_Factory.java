package com.example.ledger.ui.stats;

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
public final class StatsViewModel_Factory implements Factory<StatsViewModel> {
  private final Provider<TransactionRepository> transactionRepoProvider;

  private final Provider<CategoryRepository> categoryRepoProvider;

  public StatsViewModel_Factory(Provider<TransactionRepository> transactionRepoProvider,
      Provider<CategoryRepository> categoryRepoProvider) {
    this.transactionRepoProvider = transactionRepoProvider;
    this.categoryRepoProvider = categoryRepoProvider;
  }

  @Override
  public StatsViewModel get() {
    return newInstance(transactionRepoProvider.get(), categoryRepoProvider.get());
  }

  public static StatsViewModel_Factory create(
      Provider<TransactionRepository> transactionRepoProvider,
      Provider<CategoryRepository> categoryRepoProvider) {
    return new StatsViewModel_Factory(transactionRepoProvider, categoryRepoProvider);
  }

  public static StatsViewModel newInstance(TransactionRepository transactionRepo,
      CategoryRepository categoryRepo) {
    return new StatsViewModel(transactionRepo, categoryRepo);
  }
}
