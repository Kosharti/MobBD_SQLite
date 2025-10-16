package org.example.project.entities

data class PortfolioItem(
    val stockName: String,
    val quantity: Int,
    val averagePrice: Double,
    val totalInvested: Double
)