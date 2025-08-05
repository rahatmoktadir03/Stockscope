package com.example.stockscope.api.trending

data class TrendingStock(
    val ticker: String,
    val companyName: String,
    val currentPrice: Double,
    val priceChange: Double,
    val percentageChange: Double
)