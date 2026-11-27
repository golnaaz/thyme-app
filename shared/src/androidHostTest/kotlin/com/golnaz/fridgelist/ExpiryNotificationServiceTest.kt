package com.golnaz.fridgelist

import com.golnaz.fridgelist.domain.model.FridgeItem
import com.golnaz.fridgelist.domain.service.ExpiryNotificationService
import kotlinx.datetime.Clock
import kotlinx.datetime.Instant
import kotlinx.datetime.TimeZone
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class ExpiryNotificationServiceTest {

    private val fixedClock = object : Clock {
        override fun now(): Instant = Instant.parse("2026-11-27T12:00:00Z")
    }
    private val service = ExpiryNotificationService(clock = fixedClock, timeZone = TimeZone.UTC)

    private fun item(id: Long, expiryDate: String?) = FridgeItem(
        id = id, name = "Item$id", quantityValue = 1.0, quantityUnit = "Stück",
        expiryDate = expiryDate, calories = null, protein = null, carbs = null, fat = null, barcode = null,
    )

    @Test
    fun `includes item expiring today with 0 days remaining`() {
        val result = service.findExpiringItems(listOf(item(1, "2026-11-27")))
        assertEquals(1, result.size)
        assertEquals(0, result[0].second)
    }

    @Test
    fun `includes item expiring tomorrow with 1 day remaining`() {
        val result = service.findExpiringItems(listOf(item(1, "2026-11-28")))
        assertEquals(1, result.size)
        assertEquals(1, result[0].second)
    }

    @Test
    fun `includes item expiring on threshold day`() {
        val result = service.findExpiringItems(listOf(item(1, "2026-11-30")))
        assertEquals(1, result.size)
        assertEquals(3, result[0].second)
    }

    @Test
    fun `excludes item expiring one day beyond threshold`() {
        val result = service.findExpiringItems(listOf(item(1, "2026-12-01")))
        assertTrue(result.isEmpty())
    }

    @Test
    fun `excludes already expired item`() {
        val result = service.findExpiringItems(listOf(item(1, "2026-11-26")))
        assertTrue(result.isEmpty())
    }

    @Test
    fun `excludes item without expiry date`() {
        val result = service.findExpiringItems(listOf(item(1, null)))
        assertTrue(result.isEmpty())
    }

    @Test
    fun `returns all items within threshold, excludes outside`() {
        val items = listOf(
            item(1, "2026-11-27"), // today, 0 days
            item(2, "2026-11-28"), // 1 day
            item(3, "2026-11-30"), // 3 days
            item(4, "2026-12-01"), // 4 days — excluded
            item(5, null),         // no date — excluded
        )
        val result = service.findExpiringItems(items)
        assertEquals(3, result.size)
        assertEquals(listOf(0, 1, 3), result.map { it.second })
    }

    @Test
    fun `custom daysThreshold of 1 excludes item expiring in 2 days`() {
        val result = service.findExpiringItems(listOf(item(1, "2026-11-29")), daysThreshold = 1)
        assertTrue(result.isEmpty())
    }

    @Test
    fun `returns correct item in pair`() {
        val fridgeItem = item(42, "2026-11-27")
        val result = service.findExpiringItems(listOf(fridgeItem))
        assertEquals(fridgeItem, result[0].first)
    }
}
