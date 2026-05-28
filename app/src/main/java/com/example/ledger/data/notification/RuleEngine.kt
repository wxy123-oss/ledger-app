package com.example.ledger.data.notification

import com.example.ledger.domain.model.NotificationRule
import java.math.BigDecimal

data class ParsedTransaction(
    val amount: BigDecimal,
    val description: String,
    val appPackage: String,
    val appName: String
)

class RuleEngine {
    fun parse(rules: List<NotificationRule>, notificationText: String, packageName: String, appName: String): ParsedTransaction? {
        for (rule in rules.sortedByDescending { it.priority }) {
            if (rule.appPackage.isNotEmpty() && rule.appPackage != packageName) continue

            val regex = try {
                Regex(rule.matchPattern)
            } catch (_: Exception) {
                continue
            }

            val match = regex.find(notificationText) ?: continue
            val amountStr = match.groupValues.getOrNull(rule.amountGroup)
                ?.replace(",", "") ?: continue

            val amount = try {
                BigDecimal(amountStr)
            } catch (_: NumberFormatException) {
                continue
            }

            if (amount <= BigDecimal.ZERO) continue

            return ParsedTransaction(
                amount = amount,
                description = notificationText.take(50),
                appPackage = packageName,
                appName = rule.appName.ifEmpty { appName }
            )
        }
        return null
    }
}
