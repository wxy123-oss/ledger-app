package com.example.ledger.data.notification;

import com.example.ledger.domain.repository.NotificationRuleRepository;
import dagger.MembersInjector;
import dagger.internal.DaggerGenerated;
import dagger.internal.InjectedFieldSignature;
import dagger.internal.QualifierMetadata;
import javax.annotation.processing.Generated;
import javax.inject.Provider;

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
public final class LedgerNotificationService_MembersInjector implements MembersInjector<LedgerNotificationService> {
  private final Provider<NotificationRuleRepository> ruleRepoProvider;

  private final Provider<TransactionCreator> transactionCreatorProvider;

  public LedgerNotificationService_MembersInjector(
      Provider<NotificationRuleRepository> ruleRepoProvider,
      Provider<TransactionCreator> transactionCreatorProvider) {
    this.ruleRepoProvider = ruleRepoProvider;
    this.transactionCreatorProvider = transactionCreatorProvider;
  }

  public static MembersInjector<LedgerNotificationService> create(
      Provider<NotificationRuleRepository> ruleRepoProvider,
      Provider<TransactionCreator> transactionCreatorProvider) {
    return new LedgerNotificationService_MembersInjector(ruleRepoProvider, transactionCreatorProvider);
  }

  @Override
  public void injectMembers(LedgerNotificationService instance) {
    injectRuleRepo(instance, ruleRepoProvider.get());
    injectTransactionCreator(instance, transactionCreatorProvider.get());
  }

  @InjectedFieldSignature("com.example.ledger.data.notification.LedgerNotificationService.ruleRepo")
  public static void injectRuleRepo(LedgerNotificationService instance,
      NotificationRuleRepository ruleRepo) {
    instance.ruleRepo = ruleRepo;
  }

  @InjectedFieldSignature("com.example.ledger.data.notification.LedgerNotificationService.transactionCreator")
  public static void injectTransactionCreator(LedgerNotificationService instance,
      TransactionCreator transactionCreator) {
    instance.transactionCreator = transactionCreator;
  }
}
