package com.example.ledger.ui.profile;

import com.example.ledger.domain.repository.BudgetRepository;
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
public final class ProfileViewModel_Factory implements Factory<ProfileViewModel> {
  private final Provider<BudgetRepository> budgetRepoProvider;

  public ProfileViewModel_Factory(Provider<BudgetRepository> budgetRepoProvider) {
    this.budgetRepoProvider = budgetRepoProvider;
  }

  @Override
  public ProfileViewModel get() {
    return newInstance(budgetRepoProvider.get());
  }

  public static ProfileViewModel_Factory create(Provider<BudgetRepository> budgetRepoProvider) {
    return new ProfileViewModel_Factory(budgetRepoProvider);
  }

  public static ProfileViewModel newInstance(BudgetRepository budgetRepo) {
    return new ProfileViewModel(budgetRepo);
  }
}
