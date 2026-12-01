package com.golnaz.fridgelist.data.api

import io.ktor.client.*
import io.ktor.client.call.*
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.plugins.contentnegotiation.*
import io.ktor.client.request.*
import io.ktor.serialization.kotlinx.json.*
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

class SpoonacularApi(
    internal val apiKey: String,
    httpClient: HttpClient? = null,
) {
    private val client = httpClient ?: HttpClient {
        install(ContentNegotiation) { json(Json { ignoreUnknownKeys = true }) }
        install(HttpTimeout) {
            requestTimeoutMillis = 10_000
            connectTimeoutMillis = 10_000
        }
    }

    internal suspend fun findByIngredients(
        ingredients: List<String>,
        maxMissing: Int = 2,
        number: Int = 20,
    ): List<SpoonacularRecipeBasic> {
        if (ingredients.isEmpty()) return emptyList()
        if (apiKey.isBlank()) throw IllegalStateException("Spoonacular API key not configured. Add SPOONACULAR_API_KEY=your_key to local.properties.")
        return try {
            client.get("https://api.spoonacular.com/recipes/findByIngredients") {
                parameter("ingredients", ingredients.joinToString(","))
                parameter("number", number)
                parameter("ranking", 1)
                parameter("ignorePantry", true)
                parameter("apiKey", apiKey)
            }.body()
        } catch (_: Exception) {
            emptyList()
        }
    }

    internal suspend fun getRecipeInfoBulk(ids: List<Long>): List<SpoonacularRecipeInfo> {
        if (apiKey.isBlank() || ids.isEmpty()) return emptyList()
        return try {
            client.get("https://api.spoonacular.com/recipes/informationBulk") {
                parameter("ids", ids.joinToString(","))
                parameter("includeNutrition", true)
                parameter("apiKey", apiKey)
            }.body()
        } catch (_: Exception) {
            emptyList()
        }
    }
}

@Serializable
internal data class SpoonacularRecipeBasic(
    val id: Long,
    val title: String,
    val image: String = "",
    @SerialName("usedIngredients") val usedIngredients: List<SpoonacularIngredientRef> = emptyList(),
    @SerialName("missedIngredients") val missedIngredients: List<SpoonacularIngredientRef> = emptyList(),
)

@Serializable
internal data class SpoonacularIngredientRef(
    val name: String = "",
)

@Serializable
internal data class SpoonacularRecipeInfo(
    val id: Long,
    val diets: List<String> = emptyList(),
    val nutrition: SpoonacularNutritionInfo? = null,
    @SerialName("sourceUrl") val sourceUrl: String? = null,
)

@Serializable
internal data class SpoonacularNutritionInfo(
    val nutrients: List<SpoonacularNutrient> = emptyList(),
)

@Serializable
internal data class SpoonacularNutrient(
    val name: String = "",
    val amount: Double = 0.0,
)
