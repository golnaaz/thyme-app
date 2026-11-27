package com.golnaz.fridgelist

import app.cash.sqldelight.driver.jdbc.sqlite.JdbcSqliteDriver
import com.golnaz.fridgelist.data.FridgeItemRepositoryImpl
import com.golnaz.fridgelist.db.ThymeDatabase
import com.golnaz.fridgelist.domain.model.NewFridgeItem
import com.golnaz.fridgelist.domain.repository.FridgeItemRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

class FridgeItemRepositoryTest {

    private lateinit var repository: FridgeItemRepository

    @BeforeTest
    fun setup() {
        val driver = JdbcSqliteDriver(JdbcSqliteDriver.IN_MEMORY)
        ThymeDatabase.Schema.create(driver)
        repository = FridgeItemRepositoryImpl(ThymeDatabase(driver))
    }

    @Test
    fun `save then observeAll returns the item`() = runTest {
        repository.save(NewFridgeItem(
            name = "Milch", quantityValue = 1.0, quantityUnit = "L",
            expiryDate = "2026-12-01", calories = 64.0, protein = 3.3, carbs = 4.8, fat = 3.5,
        ))

        val items = repository.observeAll().first()
        assertEquals(1, items.size)
        assertEquals("Milch", items[0].name)
        assertEquals("2026-12-01", items[0].expiryDate)
    }

    @Test
    fun `findById returns correct item`() = runTest {
        repository.save(NewFridgeItem(name = "Butter", quantityValue = 250.0, quantityUnit = "g"))
        repository.save(NewFridgeItem(name = "Käse", quantityValue = 200.0, quantityUnit = "g", expiryDate = "2026-11-30"))

        val cheese = repository.observeAll().first().first { it.name == "Käse" }
        val found = repository.findById(cheese.id)

        assertEquals("Käse", found?.name)
        assertEquals("2026-11-30", found?.expiryDate)
    }

    @Test
    fun `update changes item fields`() = runTest {
        repository.save(NewFridgeItem(name = "Joghurt", expiryDate = "2026-12-05"))
        val item = repository.observeAll().first().first()

        repository.update(item.id, NewFridgeItem(
            name = "Joghurt", quantityValue = 2.0, expiryDate = "2026-12-10",
            calories = 59.0, protein = 10.0, carbs = 3.6, fat = 0.1,
        ))

        val updated = repository.findById(item.id)
        assertEquals(2.0, updated?.quantityValue)
        assertEquals("2026-12-10", updated?.expiryDate)
        assertEquals(59.0, updated?.calories)
    }

    @Test
    fun `delete removes the item`() = runTest {
        repository.save(NewFridgeItem(name = "Eier", quantityValue = 6.0, quantityUnit = "Stück"))
        val item = repository.observeAll().first().first()

        repository.delete(item.id)

        assertTrue(repository.observeAll().first().isEmpty())
    }

    @Test
    fun `observeAll orders items with expiry date before null`() = runTest {
        repository.save(NewFridgeItem(name = "Ohne Datum"))
        repository.save(NewFridgeItem(name = "Früh ablaufend", expiryDate = "2026-11-28"))
        repository.save(NewFridgeItem(name = "Spät ablaufend", expiryDate = "2026-12-31"))

        val items = repository.observeAll().first()
        assertEquals("Früh ablaufend", items[0].name)
        assertEquals("Spät ablaufend", items[1].name)
        assertEquals("Ohne Datum", items[2].name)
    }

    @Test
    fun `findById returns null for unknown id`() = runTest {
        assertNull(repository.findById(999L))
    }
}