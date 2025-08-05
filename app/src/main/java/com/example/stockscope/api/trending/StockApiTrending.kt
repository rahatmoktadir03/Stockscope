package com.example.stockscope.api.trending // Updated package name

import com.google.gson.annotations.SerializedName
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Query


/**
 * Data class to hold the stock quote response from Finnhub API.
 * Uses @SerializedName to map JSON keys to Kotlin property names.
 */
data class FinnhubQuote(
    @SerializedName("c") val currentPrice: Double,      // Current price
    @SerializedName("h") val highPrice: Double,         // High price of the day
    @SerializedName("l") val lowPrice: Double,          // Low price of the day
    @SerializedName("o") val openPrice: Double,         // Open price of the day
    @SerializedName("pc") val previousClose: Double,    // Previous close price
    @SerializedName("t") val timestamp: Long            // Timestamp
)


/**
 * Retrofit interface for Finnhub API calls.
 * Defines the endpoint for fetching stock quotes.
 */
interface FinnhubApiService {
    @GET("quote")
    suspend fun getStockQuote(
        @Query("symbol") symbol: String,
        @Query("token") apiKey: String
    ): Response<FinnhubQuote>
}

// Stock API Manager
object StockApiTrending {

    // Base URL for the Finnhub API
    private const val BASE_URL = "https://finnhub.io/api/v1/"

    private val finnhubApiService: FinnhubApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(FinnhubApiService::class.java)
    }

    private const val FINNHUB_API_KEY = "INPUT_API_KEY_HERE"

    /**
     * Fetches real-time stock quotes for the specified trending stocks (NVIDIA, Apple, Tesla).
     *
     * @return A list of [TrendingStock] objects with processed data, or an empty list if an error occurs.
     */
    suspend fun getTrendingStocksData(): List<TrendingStock> {
        val trendingStocksList = mutableListOf<TrendingStock>()
        val stockSymbols = listOf("NVDA" to "NVIDIA Corp", "AAPL" to "Apple Inc.", "TSLA" to "Tesla Inc.")

        for ((symbol, companyName) in stockSymbols) {
            try {
                val response = finnhubApiService.getStockQuote(symbol, FINNHUB_API_KEY)
                if (response.isSuccessful && response.body() != null) {
                    val quote = response.body()!!
                    val priceChange = quote.currentPrice - quote.previousClose
                    val percentageChange = if (quote.previousClose != 0.0) (priceChange / quote.previousClose) * 100 else 0.0

                    trendingStocksList.add(
                        TrendingStock(symbol, companyName, quote.currentPrice, priceChange, percentageChange)
                    )
                } else {
                    // Log the error but don't stop the process for other stocks
                    println("Failed to get quote for $symbol: ${response.errorBody()?.string()}")
                }
            } catch (e: Exception) {
                // Log the exception but don't stop the process for other stocks
                println("Error fetching quote for $symbol: ${e.message}")
            }
        }
        return trendingStocksList
    }
}
