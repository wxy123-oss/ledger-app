package com.example.ledger.data.notification

import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import com.example.ledger.domain.repository.NotificationRuleRepository
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.*
import javax.inject.Inject

@AndroidEntryPoint
class LedgerNotificationService : NotificationListenerService() {

    @Inject lateinit var ruleRepo: NotificationRuleRepository
    @Inject lateinit var transactionCreator: TransactionCreator

    private val scope = CoroutineScope(Dispatchers.IO + SupervisorJob())
    private val ruleEngine = RuleEngine()

    override fun onCreate() {
        super.onCreate()
        scope.launch { ruleRepo.seedDefaults() }
    }

    override fun onNotificationPosted(sbn: StatusBarNotification) {
        val pkg = sbn.packageName
        val title = sbn.notification.extras.getCharSequence("android.title") ?: ""
        val text = sbn.notification.extras.getCharSequence("android.text") ?: ""

        scope.launch {
            val rules = ruleRepo.getEnabled()
            val enabledPackages = rules.map { it.appPackage }.toSet()

            if (!NotificationClassifier.shouldProcess(pkg, enabledPackages)) return@launch

            val notificationText = NotificationClassifier.extractText(title, text)
            if (notificationText.isBlank()) return@launch

            val parsed = ruleEngine.parse(rules, notificationText, pkg, rules.firstOrNull { it.appPackage == pkg }?.appName ?: "")
                ?: return@launch

            val rule = rules.firstOrNull { it.appPackage == pkg }
            transactionCreator.create(parsed, rule?.categoryId)
        }
    }

    override fun onNotificationRemoved(sbn: StatusBarNotification?) {}
    override fun onDestroy() { scope.cancel(); super.onDestroy() }
}
