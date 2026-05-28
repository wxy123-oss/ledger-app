package com.example.ledger.data.notification

object NotificationClassifier {
    fun shouldProcess(packageName: String, enabledPackages: Set<String>): Boolean {
        if (enabledPackages.isEmpty()) return false
        if ("" in enabledPackages) return true
        return packageName in enabledPackages
    }

    fun extractText(title: CharSequence?, text: CharSequence?): String {
        val parts = listOfNotNull(title, text).filter { it.isNotBlank() }
        return parts.joinToString(" ")
    }
}
