package com.kipon.app.data.engine

import com.kipon.app.data.model.AlertLevel
import com.kipon.app.data.model.BudgetAlertLog
import com.kipon.app.data.model.BudgetCycle
import com.kipon.app.data.model.BudgetStrategyId
import com.kipon.app.data.model.ExpenseEntry
import com.kipon.app.data.model.NotificationChannelId
import com.kipon.app.data.model.ObserverId
import java.time.DayOfWeek
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.util.Locale
import java.util.UUID
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

enum class BudgetStatusTone {
    MINT,
    AMBER,
    ROSE
}

data class DailyBudgetBreakdown(
    val netAllowance: Double,
    val totalSpentCycle: Double,
    val spentToday: Double,
    val spentBeforeToday: Double,
    val remainingCycleNet: Double,
    val remainingDays: Int,
    val dailyTarget: Double,
    val safeToSpendToday: Double,
    val rolloverReserve: Double,
    val usageRatio: Double,
    val statusLabel: String,
    val statusTone: BudgetStatusTone
)

private data class CycleSummary(
    val netAllowance: Double,
    val safeDays: Int,
    val currentDay: Int,
    val remainingDays: Int,
    val spentToday: Double,
    val spentBeforeToday: Double,
    val totalSpentCycle: Double,
    val remainingCycleNet: Double
)

object BudgetEngine {

    fun toLocalDate(timestampMillis: Long): LocalDate =
        Instant.ofEpochMilli(timestampMillis).atZone(ZoneId.systemDefault()).toLocalDate()

    private fun summarizeSpend(
        cycle: BudgetCycle,
        expenses: List<ExpenseEntry>,
        today: LocalDate
    ): CycleSummary {
        val netAllowance = max(0.0, cycle.totalAllowance - cycle.fixedBills - cycle.savingsTarget)
        val safeDays = max(1, cycle.cycleDays)
        val currentDay = min(safeDays, max(1, cycle.currentDayIndex))
        val remainingDays = max(1, safeDays - currentDay + 1)
        val cycleStart = today.minusDays((currentDay - 1).toLong())

        var spentToday = 0.0
        var spentBeforeToday = 0.0

        for (item in expenses) {
            val d = toLocalDate(item.timestampMillis)
            if (d.isBefore(cycleStart)) continue
            if (d == today) {
                spentToday += item.amount
            } else {
                spentBeforeToday += item.amount
            }
        }

        val totalSpentCycle = spentToday + spentBeforeToday
        val remainingCycleNet = netAllowance - totalSpentCycle

        return CycleSummary(
            netAllowance = netAllowance,
            safeDays = safeDays,
            currentDay = currentDay,
            remainingDays = remainingDays,
            spentToday = spentToday,
            spentBeforeToday = spentBeforeToday,
            totalSpentCycle = totalSpentCycle,
            remainingCycleNet = remainingCycleNet
        )
    }

    private fun deriveStatus(spentToday: Double, dailyTarget: Double): Triple<Double, String, BudgetStatusTone> {
        if (dailyTarget <= 0.0) {
            return if (spentToday > 0.0) {
                Triple(1.25, "Over Cap", BudgetStatusTone.ROSE)
            } else {
                Triple(0.0, "Careful", BudgetStatusTone.AMBER)
            }
        }
        val ratio = spentToday / dailyTarget
        return when {
            ratio > 1.0 -> Triple(ratio, "Over Cap", BudgetStatusTone.ROSE)
            ratio >= 0.8 -> Triple(ratio, "Careful", BudgetStatusTone.AMBER)
            else -> Triple(ratio, "On Track", BudgetStatusTone.MINT)
        }
    }

    fun compute(
        cycle: BudgetCycle,
        expenses: List<ExpenseEntry>,
        strategyOverride: BudgetStrategyId = cycle.strategyId,
        today: LocalDate = LocalDate.now()
    ): DailyBudgetBreakdown {
        val s = summarizeSpend(cycle, expenses, today)

        return when (strategyOverride) {
            BudgetStrategyId.BALANCED -> {
                val availableStart = s.netAllowance - s.spentBeforeToday
                val dailyTarget = max(0.0, availableStart / s.remainingDays)
                val safeToday = dailyTarget - s.spentToday
                val (ratio, label, tone) = deriveStatus(s.spentToday, dailyTarget)
                DailyBudgetBreakdown(
                    netAllowance = s.netAllowance,
                    totalSpentCycle = s.totalSpentCycle,
                    spentToday = s.spentToday,
                    spentBeforeToday = s.spentBeforeToday,
                    remainingCycleNet = s.remainingCycleNet,
                    remainingDays = s.remainingDays,
                    dailyTarget = dailyTarget,
                    safeToSpendToday = safeToday,
                    rolloverReserve = max(0.0, availableStart - (s.netAllowance / s.safeDays) * s.remainingDays),
                    usageRatio = ratio,
                    statusLabel = label,
                    statusTone = tone
                )
            }

            BudgetStrategyId.STRICT -> {
                val fixedCap = s.netAllowance / s.safeDays
                val expectedBefore = fixedCap * (s.currentDay - 1)
                val rollover = max(0.0, expectedBefore - s.spentBeforeToday)
                val safeToday = fixedCap - s.spentToday
                val (ratio, label, tone) = deriveStatus(s.spentToday, fixedCap)
                DailyBudgetBreakdown(
                    netAllowance = s.netAllowance,
                    totalSpentCycle = s.totalSpentCycle,
                    spentToday = s.spentToday,
                    spentBeforeToday = s.spentBeforeToday,
                    remainingCycleNet = s.remainingCycleNet,
                    remainingDays = s.remainingDays,
                    dailyTarget = fixedCap,
                    safeToSpendToday = safeToday,
                    rolloverReserve = rollover,
                    usageRatio = ratio,
                    statusLabel = label,
                    statusTone = tone
                )
            }

            BudgetStrategyId.WEEKEND_BUFFER -> {
                val isWeekend = today.dayOfWeek == DayOfWeek.SATURDAY || today.dayOfWeek == DayOfWeek.SUNDAY
                var remainingWeight = 0.0
                for (offset in 0 until s.remainingDays) {
                    val d = today.plusDays(offset.toLong())
                    val wknd = d.dayOfWeek == DayOfWeek.SATURDAY || d.dayOfWeek == DayOfWeek.SUNDAY
                    remainingWeight += if (wknd) 1.25 else 0.88
                }
                val todayWeight = if (isWeekend) 1.25 else 0.88
                val availableStart = max(0.0, s.netAllowance - s.spentBeforeToday)
                val dailyTarget = if (remainingWeight > 0.0) availableStart * (todayWeight / remainingWeight) else 0.0
                val safeToday = dailyTarget - s.spentToday
                val (ratio, label, tone) = deriveStatus(s.spentToday, dailyTarget)
                DailyBudgetBreakdown(
                    netAllowance = s.netAllowance,
                    totalSpentCycle = s.totalSpentCycle,
                    spentToday = s.spentToday,
                    spentBeforeToday = s.spentBeforeToday,
                    remainingCycleNet = s.remainingCycleNet,
                    remainingDays = s.remainingDays,
                    dailyTarget = dailyTarget,
                    safeToSpendToday = safeToday,
                    rolloverReserve = max(0.0, availableStart - dailyTarget * s.remainingDays),
                    usageRatio = ratio,
                    statusLabel = label,
                    statusTone = tone
                )
            }
        }
    }

    fun evaluateExpenseAlerts(
        cycle: BudgetCycle,
        expense: ExpenseEntry,
        breakdown: DailyBudgetBreakdown
    ): List<BudgetAlertLog> {
        val sym = cycle.currencySymbol
        val channel = cycle.notificationChannel
        val prefix = if (channel == NotificationChannelId.SMS) "[SMS] Kipon: " else ""
        val logs = mutableListOf<BudgetAlertLog>()

        if (ObserverId.CAP_GUARD in cycle.subscribedObservers) {
            if (breakdown.usageRatio > 1.0) {
                val over = String.format(Locale.US, "%.2f", abs(breakdown.safeToSpendToday))
                logs += BudgetAlertLog(
                    id = "alert-${UUID.randomUUID()}",
                    timestampMillis = System.currentTimeMillis(),
                    level = AlertLevel.EXCEEDED,
                    channelName = channel.displayName,
                    observerName = ObserverId.CAP_GUARD.displayName,
                    message = "${prefix}${expense.title} put you $sym$over over today's limit."
                )
            } else if (breakdown.usageRatio >= 0.8) {
                val left = String.format(Locale.US, "%.2f", max(0.0, breakdown.safeToSpendToday))
                val pct = (breakdown.usageRatio * 100.0).roundToInt()
                logs += BudgetAlertLog(
                    id = "alert-${UUID.randomUUID()}",
                    timestampMillis = System.currentTimeMillis(),
                    level = AlertLevel.WARNING,
                    channelName = channel.displayName,
                    observerName = ObserverId.CAP_GUARD.displayName,
                    message = "${prefix}You've used $pct% of today's budget ($sym$left left)."
                )
            }
        }

        if (ObserverId.SAVINGS_MILESTONE in cycle.subscribedObservers && breakdown.usageRatio < 0.8) {
            val amt = String.format(Locale.US, "%.2f", expense.amount)
            val left = String.format(Locale.US, "%.2f", max(0.0, breakdown.safeToSpendToday))
            logs += BudgetAlertLog(
                id = "alert-${UUID.randomUUID()}",
                timestampMillis = System.currentTimeMillis(),
                level = AlertLevel.INFO,
                channelName = channel.displayName,
                observerName = ObserverId.SAVINGS_MILESTONE.displayName,
                message = "${prefix}Logged ${expense.title} ($sym$amt). $sym$left left today."
            )
        }

        return logs
    }

    fun evaluateSplitAlert(
        cycle: BudgetCycle,
        title: String,
        action: String,
        amount: Double
    ): List<BudgetAlertLog> {
        if (ObserverId.SPLIT_ACTIVITY !in cycle.subscribedObservers) return emptyList()
        val sym = cycle.currencySymbol
        val channel = cycle.notificationChannel
        val prefix = if (channel == NotificationChannelId.SMS) "[SMS] Kipon: " else ""
        val amt = String.format(Locale.US, "%.2f", amount)
        val body = if (action == "created") {
            "New group split \"$title\" ($sym$amt) added."
        } else {
            "Payment settled on \"$title\" ($sym$amt)."
        }
        return listOf(
            BudgetAlertLog(
                id = "alert-${UUID.randomUUID()}",
                timestampMillis = System.currentTimeMillis(),
                level = AlertLevel.INFO,
                channelName = channel.displayName,
                observerName = ObserverId.SPLIT_ACTIVITY.displayName,
                message = "$prefix$body"
            )
        )
    }
}
