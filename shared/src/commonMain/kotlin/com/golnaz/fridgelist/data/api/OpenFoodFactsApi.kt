package com.golnaz.fridgelist.data.api

import com.golnaz.fridgelist.domain.model.ProductInfo
import com.golnaz.fridgelist.domain.model.SearchResultItem
import io.ktor.client.*
import io.ktor.client.call.*
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.plugins.contentnegotiation.*
import io.ktor.client.request.*
import io.ktor.serialization.kotlinx.json.*
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

class OpenFoodFactsApi(httpClient: HttpClient? = null) {
    private val client = httpClient ?: HttpClient {
        install(ContentNegotiation) {
            json(Json { ignoreUnknownKeys = true })
        }
        install(HttpTimeout) {
            requestTimeoutMillis = 10_000
            connectTimeoutMillis = 10_000
        }
    }

    suspend fun fetchProduct(barcode: String): ProductInfo? {
        return try {
            val response: OFFResponse = client
                .get("https://world.openfoodfacts.org/api/v2/product/$barcode")
                .body()
            if (response.status == 1 && response.product != null) {
                val p = response.product
                ProductInfo(
                    name = p.productName?.takeIf { it.isNotBlank() },
                    caloriesPer100g = p.nutriments?.caloriesPer100g,
                    proteinPer100g = p.nutriments?.proteinPer100g,
                    carbsPer100g = p.nutriments?.carbsPer100g,
                    fatPer100g = p.nutriments?.fatPer100g,
                    categoryTags = p.categoryTags,
                )
            } else null
        } catch (_: Exception) {
            null
        }
    }

    suspend fun searchProducts(query: String, pageSize: Int = 10): List<SearchResultItem> {
        return try {
            val response: OFFSearchResponse = client
                .get("https://world.openfoodfacts.org/cgi/search.pl") {
                    parameter("search_terms", query)
                    parameter("json", "1")
                    parameter("page_size", pageSize)
                    parameter("fields", "code,product_name,categories_tags")
                }
                .body()
            response.products
                .filter { !it.code.isNullOrBlank() && !it.productName.isNullOrBlank() }
                .map { p ->
                    SearchResultItem(
                        barcode = p.code!!,
                        name = p.productName!!,
                        categoryLabel = p.categoryTags
                            .firstOrNull { it.startsWith("en:") }
                            ?.removePrefix("en:")
                            ?.replace("-", " ")
                            ?.replaceFirstChar { it.uppercase() },
                    )
                }
        } catch (_: Exception) {
            emptyList()
        }
    }
}

@Serializable
internal data class OFFSearchResponse(
    val products: List<OFFSearchProduct> = emptyList(),
)

@Serializable
internal data class OFFSearchProduct(
    val code: String? = null,
    @SerialName("product_name") val productName: String? = null,
    @SerialName("categories_tags") val categoryTags: List<String> = emptyList(),
)

@Serializable
internal data class OFFResponse(
    val status: Int = 0,
    val product: OFFProduct? = null,
)

@Serializable
internal data class OFFProduct(
    @SerialName("product_name") val productName: String? = null,
    val nutriments: OFFNutriments? = null,
    @SerialName("categories_tags") val categoryTags: List<String> = emptyList(),
)

@Serializable
internal data class OFFNutriments(
    @SerialName("energy-kcal_100g") val caloriesPer100g: Double? = null,
    @SerialName("proteins_100g") val proteinPer100g: Double? = null,
    @SerialName("carbohydrates_100g") val carbsPer100g: Double? = null,
    @SerialName("fat_100g") val fatPer100g: Double? = null,
)