package com.kipon.app.data.model

import kotlinx.serialization.Serializable

enum class ExpenseCategory(val label: String) {
    FOOD("Food"),
    COMMUTE("Commute"),
    BILLS("Bills"),
    SCHOOL("School"),
    LEISURE("Leisure");

    companion object {
        fun fromString(value: String): ExpenseCategory =
            entries.firstOrNull { it.label.equals(value.trim(), ignoreCase = true) || it.name.equals(value.trim(), ignoreCase = true) }
                ?: FOOD
    }
}

enum class BudgetStrategyId(val key: String, val displayName: String, val tagline: String) {
    BALANCED(
        key = "balanced",
        displayName = "Auto-Balance Daily",
        tagline = "Automatically adjusts your daily limit based on what you have left."
    ),
    STRICT(
        key = "strict",
        displayName = "Fixed Daily Limit",
        tagline = "Keeps the same daily limit each day and saves any leftover cash."
    ),
    WEEKEND_BUFFER(
        key = "weekend-buffer",
        displayName = "Save for Weekends",
        tagline = "Keeps weekdays slightly tighter so you have extra cash on Sat & Sun."
    );

    companion object {
        fun fromKey(key: String): BudgetStrategyId =
            entries.firstOrNull { it.key == key } ?: BALANCED
    }
}

enum class NotificationChannelId(val key: String, val displayName: String, val description: String) {
    IN_APP("in-app", "In-App Banner", "Shows an immediate frosted toast inside Kipon."),
    AUDIO("audio", "Audio Chime", "Plays a subtle chime plus an in-app alert."),
    SMS("sms", "SMS Digest", "Formats a concise SMS-ready alert message in your alert log.");

    companion object {
        fun fromKey(key: String): NotificationChannelId =
            entries.firstOrNull { it.key == key } ?: IN_APP
    }
}

enum class ObserverId(val key: String, val displayName: String, val description: String) {
    CAP_GUARD(
        "cap-guard",
        "Daily Limit Warning",
        "Warns you when you reach 80% or go over today's spending limit."
    ),
    SAVINGS_MILESTONE(
        "savings-milestone",
        "Daily Spend Confirmation",
        "Confirms each logged spend and shows how much is still safe today."
    ),
    SPLIT_ACTIVITY(
        "split-activity",
        "Group Split Reminder",
        "Notifies you whenever a shared bill is added or marked paid."
    );

    companion object {
        fun fromKey(key: String): ObserverId? = entries.firstOrNull { it.key == key }
    }
}

enum class AlertLevel(val key: String) {
    INFO("info"),
    WARNING("warning"),
    EXCEEDED("exceeded");

    companion object {
        fun fromKey(key: String): AlertLevel = entries.firstOrNull { it.key == key } ?: INFO
    }
}

data class BudgetCycle(
    val currencySymbol: String = "₱",
    val totalAllowance: Double = 3500.0,
    val fixedBills: Double = 600.0,
    val savingsTarget: Double = 500.0,
    val cycleDays: Int = 7,
    val currentDayIndex: Int = 5,
    val strategyId: BudgetStrategyId = BudgetStrategyId.BALANCED,
    val notificationChannel: NotificationChannelId = NotificationChannelId.IN_APP,
    val subscribedObservers: Set<ObserverId> = setOf(
        ObserverId.CAP_GUARD,
        ObserverId.SAVINGS_MILESTONE,
        ObserverId.SPLIT_ACTIVITY
    )
)

data class ExpenseEntry(
    val id: String,
    val title: String,
    val amount: Double,
    val category: ExpenseCategory,
    val timestampMillis: Long,
    val note: String? = null
)

data class QuickPreset(
    val id: String,
    val label: String,
    val amount: Double,
    val category: ExpenseCategory
)

@Serializable
data class SplitParticipant(
    val id: String,
    val name: String,
    val share: Double,
    val settled: Boolean
)

data class SplitBill(
    val id: String,
    val title: String,
    val totalAmount: Double,
    val paidByMe: Boolean,
    val createdAtMillis: Long,
    val participants: List<SplitParticipant>
)

data class BudgetAlertLog(
    val id: String,
    val timestampMillis: Long,
    val level: AlertLevel,
    val channelName: String,
    val observerName: String,
    val message: String
)

data class UserLocation(
    val countryCode: String,
    val countryName: String,
    val stateName: String,
    val cityName: String,
    val latitude: Double,
    val longitude: Double
) {
    fun formatFull(): String = listOf(cityName, stateName, countryName)
        .map { it.trim() }
        .filter { it.isNotEmpty() }
        .distinct()
        .joinToString(", ")

    fun formatCompact(): String = listOf(cityName.ifBlank { stateName }, countryName)
        .map { it.trim() }
        .filter { it.isNotEmpty() }
        .distinct()
        .joinToString(", ")
}

data class CurrencyOption(
    val code: String,
    val symbol: String,
    val label: String
)

data class ChatMessage(
    val id: String,
    val isUser: Boolean,
    val text: String,
    val timestampMillis: Long,
    val isDemoModeResponse: Boolean = false,
    val retryQuestion: String? = null
)

@Serializable
data class ReceiptScanResult(
    val merchantOrTitle: String,
    val amount: Double,
    val category: String,
    val note: String = "",
    val budgetAdvice: String = "",
    val confidence: String = "Medium"
)

data class ReceiptScanRecord(
    val id: String,
    val merchantOrTitle: String,
    val amount: Double,
    val category: ExpenseCategory,
    val note: String,
    val budgetAdvice: String,
    val confidence: String,
    val isDemoMode: Boolean,
    val timestampMillis: Long,
    val imageUri: String? = null
)

@Serializable
data class SmartCycleBrief(
    val headline: String,
    val riskLevel: String,
    val dailyTip: String,
    val savingsOpportunity: String,
    val actionSteps: List<String> = emptyList(),
    val isDemoMode: Boolean = false
)

enum class SpotCategory(val label: String) {
    FOOD("Food"),
    COMMUTE("Commute"),
    GROCERIES("Groceries"),
    SCHOOL("School"),
    BILLS("Bills"),
    LEISURE("Leisure"),
    OTHER("Other");

    companion object {
        fun fromString(value: String): SpotCategory =
            entries.firstOrNull {
                it.label.equals(value.trim(), ignoreCase = true) ||
                    it.name.equals(value.trim(), ignoreCase = true)
            } ?: FOOD
    }
}

data class UserAccount(
    val id: String,
    val fullName: String,
    val email: String,
    val securityQuestion: String,
    val createdAtMillis: Long,
    val isAdmin: Boolean = false,
    val bio: String = "",
    val schoolOrCity: String = "",
    val avatarPhotoPath: String? = null
)

data class SpotComment(
    val id: String,
    val spotId: String,
    val authorUserId: String,
    val authorName: String,
    val authorIsAdmin: Boolean = false,
    val text: String,
    val createdAtMillis: Long = System.currentTimeMillis()
)

data class RecoveryAccountInfo(
    val userId: String,
    val fullName: String,
    val email: String,
    val securityQuestion: String
)

data class SaverSpot(
    val id: String,
    val title: String,
    val category: SpotCategory,
    val locationLabel: String,
    val latitude: Double,
    val longitude: Double,
    val usualPrice: Double,
    val spotPrice: Double,
    val tips: String,
    val authorName: String,
    val authorUserId: String? = null,
    val photoUri: String? = null,
    val isVerifiedDeal: Boolean = false,
    val helpfulCount: Int = 0,
    val isHelpfulByMe: Boolean = false,
    val createdAtMillis: Long = System.currentTimeMillis()
) {
    val savingsAmount: Double
        get() = (usualPrice - spotPrice).coerceAtLeast(0.0)

    val savingsPercent: Int
        get() = if (usualPrice > 0.0 && spotPrice < usualPrice) {
            (((usualPrice - spotPrice) / usualPrice) * 100.0).toInt().coerceIn(0, 100)
        } else 0
}
