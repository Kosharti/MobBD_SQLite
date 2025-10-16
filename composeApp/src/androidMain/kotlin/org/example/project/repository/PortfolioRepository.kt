package org.example.project.repository

import android.content.Context
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flow
import org.example.project.database.DatabaseHelper
import org.example.project.entities.PortfolioItem
import org.example.project.trade.components.TradeType
import java.math.BigDecimal
import java.math.RoundingMode

class PortfolioRepository(
    private val context: Context
) {

    private val refreshTrigger = MutableStateFlow(0)

    private val _totalPortfolioValue = MutableStateFlow(loadInitialPortfolioValue())

    private fun getDatabase(): DatabaseHelper = DatabaseHelper(context)

    private fun loadInitialPortfolioValue(): Double {
        val db = getDatabase()
        val totalValue = db.getTotalPortfolioValue()
        db.close()

        android.util.Log.d("PORTFOLIO_INIT", "Initial portfolio value loaded: $totalValue")

        return totalValue
    }

    fun getAllPortfolioItems(): Flow<List<PortfolioItem>> = flow {
        val db = getDatabase()
        val items = db.getAllPortfolioItems()
        db.close()
        emit(items)
    }.combineWithRefresh()

    fun getTotalPortfolioValue(): Flow<Double> = flow {
        val db = getDatabase()
        val total = db.getTotalPortfolioValue()
        db.close()
        emit(total)
        _totalPortfolioValue.value = total
    }.combineWithRefresh()

    fun getPortfolioMap(): Flow<Map<String, Int>> = flow {
        val db = getDatabase()
        val items = db.getAllPortfolioItems()
        val portfolioMap = items.associate { it.stockName to it.quantity }
        db.close()
        emit(portfolioMap)
    }.combineWithRefresh()

    suspend fun getPortfolioItem(stockName: String): PortfolioItem? {
        val db = getDatabase()
        val item = db.getPortfolioItem(stockName)
        db.close()
        return item
    }

    suspend fun getStockQuantity(stockName: String): Int {
        val db = getDatabase()
        val quantity = db.getStockQuantity(stockName)
        db.close()
        return quantity
    }

    private fun roundMoney(value: Double): Double {
        return BigDecimal.valueOf(value).setScale(2, RoundingMode.HALF_UP).toDouble()
    }

    suspend fun executeTrade(
        stockName: String,
        quantity: Int,
        price: Double,
        type: TradeType
    ) {
        when (type) {
            TradeType.BUY -> executeBuy(stockName, quantity, price)
            TradeType.SELL -> executeSell(stockName, quantity, price)
        }

        val db = getDatabase()
        val newTotal = db.getTotalPortfolioValue()
        db.close()
        _totalPortfolioValue.value = newTotal

        refreshTrigger.value++
    }

    private suspend fun executeBuy(
        stockName: String,
        quantity: Int,
        price: Double
    ) {
        val db = getDatabase()
        val totalAmount = roundMoney(quantity * price)
        val currentItem = db.getPortfolioItem(stockName)

        if (currentItem != null) {
            val newQuantity = currentItem.quantity + quantity
            val newTotalInvested = roundMoney(currentItem.totalInvested + totalAmount)
            val newAveragePrice = roundMoney(newTotalInvested / newQuantity)

            db.insertOrUpdatePortfolioItem(
                currentItem.copy(
                    quantity = newQuantity,
                    averagePrice = newAveragePrice,
                    totalInvested = newTotalInvested
                )
            )
        } else {
            db.insertOrUpdatePortfolioItem(
                PortfolioItem(
                    stockName = stockName,
                    quantity = quantity,
                    averagePrice = roundMoney(price),
                    totalInvested = totalAmount
                )
            )
        }
        db.close()
    }

    private suspend fun executeSell(
        stockName: String,
        quantity: Int,
        price: Double
    ) {
        val db = getDatabase()
        val currentItem = db.getPortfolioItem(stockName)

        if (currentItem != null && currentItem.quantity >= quantity) {
            val newQuantity = currentItem.quantity - quantity

            if (newQuantity > 0) {
                val soldProportion = quantity.toDouble() / currentItem.quantity.toDouble()
                val soldAmount = roundMoney(currentItem.totalInvested * soldProportion)
                val newTotalInvested = roundMoney(currentItem.totalInvested - soldAmount)

                db.insertOrUpdatePortfolioItem(
                    currentItem.copy(
                        quantity = newQuantity,
                        totalInvested = newTotalInvested
                    )
                )
            } else {
                db.deletePortfolioItem(stockName)
            }
        }
        db.close()
    }

    fun getTotalPortfolioValueState(): StateFlow<Double> = _totalPortfolioValue

    fun triggerRefresh() {
        refreshTrigger.value++
    }

    private fun <T> Flow<T>.combineWithRefresh(): Flow<T> {
        return combine(this, refreshTrigger) { data, _ -> data }
    }
}