package com.golnaz.fridgelist

import com.golnaz.fridgelist.domain.service.ShelfLifeService
import kotlinx.datetime.Clock
import kotlinx.datetime.Instant
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class ShelfLifeSuggestionTest {

    private val fixedClock = object : Clock {
        override fun now(): Instant = Instant.parse("2026-11-27T12:00:00Z")
    }
    private val service = ShelfLifeService(clock = fixedClock)

    @Test
    fun `dairy products get 7 days`() {
        assertEquals(7, service.suggestShelfLifeDays(listOf("en:dairy", "en:milch")))
    }

    @Test
    fun `meat gets 3 days`() {
        assertEquals(3, service.suggestShelfLifeDays(listOf("en:meat", "de:fleisch")))
    }

    @Test
    fun `frozen items get 180 days`() {
        assertEquals(180, service.suggestShelfLifeDays(listOf("en:frozen-foods", "de:tiefkühlkost")))
    }

    @Test
    fun `canned items get 365 days`() {
        assertEquals(365, service.suggestShelfLifeDays(listOf("en:canned-goods")))
    }

    @Test
    fun `vegetables get 5 days`() {
        assertEquals(5, service.suggestShelfLifeDays(listOf("en:vegetables")))
    }

    @Test
    fun `snacks get 90 days`() {
        assertEquals(90, service.suggestShelfLifeDays(listOf("en:snacks", "en:chips")))
    }

    @Test
    fun `unknown category defaults to 7 days`() {
        assertEquals(7, service.suggestShelfLifeDays(emptyList()))
    }

    @Test
    fun `frozen takes priority over dairy`() {
        assertEquals(180, service.suggestShelfLifeDays(listOf("en:frozen-foods", "en:dairy")))
    }

    @Test
    fun `suggestExpiryDate returns fixed date plus 7 days for dairy`() {
        assertEquals("2026-12-04", service.suggestExpiryDate(listOf("en:dairy")))
    }

    @Test
    fun `suggestExpiryDate returns YYYY-MM-DD format`() {
        val date = service.suggestExpiryDate(listOf("en:snacks"))
        assertTrue(date.matches(Regex("""\d{4}-\d{2}-\d{2}""")), "Expected YYYY-MM-DD, got $date")
    }
}