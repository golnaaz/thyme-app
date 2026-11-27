package com.golnaz.fridgelist

import com.golnaz.fridgelist.data.api.OpenFoodFactsApi
import io.ktor.client.*
import io.ktor.client.engine.mock.*
import io.ktor.client.plugins.contentnegotiation.*
import io.ktor.http.*
import io.ktor.serialization.kotlinx.json.*
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.Json
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull

class OpenFoodFactsApiTest {

    private fun buildApi(responseBody: String, status: HttpStatusCode = HttpStatusCode.OK): OpenFoodFactsApi {
        val engine = MockEngine {
            respond(
                content = responseBody,
                status = status,
                headers = headersOf(HttpHeaders.ContentType, ContentType.Application.Json.toString()),
            )
        }
        val client = HttpClient(engine) {
            install(ContentNegotiation) { json(Json { ignoreUnknownKeys = true }) }
        }
        return OpenFoodFactsApi(client)
    }

    @Test
    fun `returns product info when status is 1`() = runTest {
        val api = buildApi(
            """
            {
              "status": 1,
              "product": {
                "product_name": "Bio-Vollmilch",
                "nutriments": {
                  "energy-kcal_100g": 64.0,
                  "proteins_100g": 3.3,
                  "carbohydrates_100g": 4.8,
                  "fat_100g": 3.5
                },
                "categories_tags": ["en:dairy", "en:milks"]
              }
            }
            """.trimIndent()
        )
        val product = api.fetchProduct("4099200014951")
        assertNotNull(product)
        assertEquals("Bio-Vollmilch", product.name)
        assertEquals(64.0, product.caloriesPer100g)
        assertEquals(3.3, product.proteinPer100g)
        assertEquals(4.8, product.carbsPer100g)
        assertEquals(3.5, product.fatPer100g)
        assertEquals(listOf("en:dairy", "en:milks"), product.categoryTags)
    }

    @Test
    fun `returns null when status is 0 (not found)`() = runTest {
        val api = buildApi("""{"status": 0}""")
        assertNull(api.fetchProduct("0000000000000"))
    }

    @Test
    fun `returns null when product_name is blank`() = runTest {
        val api = buildApi(
            """{"status": 1, "product": {"product_name": "", "categories_tags": []}}"""
        )
        val product = api.fetchProduct("1234567890123")
        assertNotNull(product)
        assertNull(product.name)
    }

    @Test
    fun `handles missing nutriments gracefully`() = runTest {
        val api = buildApi(
            """{"status": 1, "product": {"product_name": "Wasser", "categories_tags": ["en:beverages"]}}"""
        )
        val product = api.fetchProduct("5000112637939")
        assertNotNull(product)
        assertEquals("Wasser", product.name)
        assertNull(product.caloriesPer100g)
    }

    @Test
    fun `returns null on network error`() = runTest {
        val engine = MockEngine { throw Exception("Network error") }
        val client = HttpClient(engine) {
            install(ContentNegotiation) { json(Json { ignoreUnknownKeys = true }) }
        }
        assertNull(OpenFoodFactsApi(client).fetchProduct("1234567890123"))
    }

    // ── searchProducts ──────────────────────────────────────────────────────

    @Test
    fun `searchProducts returns mapped results`() = runTest {
        val api = buildApi(
            """
            {
              "products": [
                {
                  "code": "4099200014951",
                  "product_name": "Bio-Vollmilch",
                  "categories_tags": ["en:dairy-products", "en:milks"]
                },
                {
                  "code": "4000400116805",
                  "product_name": "Fettarme Milch",
                  "categories_tags": ["en:dairy-products"]
                }
              ]
            }
            """.trimIndent()
        )
        val results = api.searchProducts("Milch")
        assertEquals(2, results.size)
        assertEquals("Bio-Vollmilch", results[0].name)
        assertEquals("4099200014951", results[0].barcode)
        assertEquals("Dairy products", results[0].categoryLabel)
    }

    @Test
    fun `searchProducts filters out entries without barcode or name`() = runTest {
        val api = buildApi(
            """
            {
              "products": [
                { "code": "", "product_name": "No barcode", "categories_tags": [] },
                { "code": "1234", "product_name": "", "categories_tags": [] },
                { "code": "9999", "product_name": "Valid", "categories_tags": [] }
              ]
            }
            """.trimIndent()
        )
        val results = api.searchProducts("test")
        assertEquals(1, results.size)
        assertEquals("Valid", results[0].name)
    }

    @Test
    fun `searchProducts returns empty list on network error`() = runTest {
        val engine = MockEngine { throw Exception("Network error") }
        val client = HttpClient(engine) {
            install(ContentNegotiation) { json(Json { ignoreUnknownKeys = true }) }
        }
        assertEquals(emptyList(), OpenFoodFactsApi(client).searchProducts("Milch"))
    }

    @Test
    fun `searchProducts categoryLabel strips language prefix and formats`() = runTest {
        val api = buildApi(
            """
            {
              "products": [
                {
                  "code": "123",
                  "product_name": "Joghurt",
                  "categories_tags": ["de:milchprodukte", "en:fermented-milk-products"]
                }
              ]
            }
            """.trimIndent()
        )
        val results = api.searchProducts("joghurt")
        assertEquals("Fermented milk products", results[0].categoryLabel)
    }
}