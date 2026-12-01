package com.golnaz.fridgelist.domain.service

import com.golnaz.fridgelist.domain.model.FridgeItem
import kotlinx.datetime.Instant
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.daysUntil
import kotlinx.datetime.toLocalDateTime

class ExpiryNotificationService(
    private val clock: kotlin.time.Clock = kotlin.time.Clock.System,
    private val timeZone: TimeZone = TimeZone.currentSystemDefault(),
) {
    fun findExpiringItems(items: List<FridgeItem>, daysThreshold: Int = 3): List<Pair<FridgeItem, Int>> {
        val today = Instant.fromEpochMilliseconds(clock.now().toEpochMilliseconds())
            .toLocalDateTime(timeZone).date
        return items.mapNotNull { item ->
            val expiryStr = item.expiryDate ?: return@mapNotNull null
            val expiry = try {
                LocalDate.parse(expiryStr)
            } catch (_: Exception) {
                return@mapNotNull null
            }
            val daysRemaining = today.daysUntil(expiry)
            if (daysRemaining < 0 || daysRemaining > daysThreshold) return@mapNotNull null
            Pair(item, daysRemaining)
        }
    }
}
