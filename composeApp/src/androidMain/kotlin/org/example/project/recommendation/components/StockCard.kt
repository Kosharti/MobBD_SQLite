package org.example.project.recommendation.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.example.project.R
import org.example.project.Stock
import org.example.project.portfolio.components.CustomClickable
import org.example.project.stocks
import org.example.project.trade.StockModalSheet
import org.example.project.viewmodel.PortfolioViewModel

@Composable
fun StocksList(
    portfolio: Map<String, Int>,
    viewModel: PortfolioViewModel
) {
    var showModal by remember { mutableStateOf(false) }
    var selectedStock by remember { mutableStateOf<Stock?>(null) }
    var refreshTrigger by remember { mutableStateOf(0) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(32.dp),
    ) {
        items(stocks) { stock ->
            StockCard(
                stock = stock,
                portfolio = portfolio,
                onClick = {
                    selectedStock = stock
                    showModal = true
                }
            )
        }
    }

    selectedStock?.let { stock ->
        if (showModal) {
            StockModalSheet(
                currentStock = stock,
                stocks = stocks,
                onDismiss = {
                    showModal = false
                    refreshTrigger++
                },
                onStockChange = { newStock ->
                    selectedStock = newStock
                },
                portfolio = portfolio,
                onTradeCompleted = {
                    refreshTrigger++
                },
                viewModel = viewModel
            )
        }
    }
}

@Composable
fun StockCard(
    stock: Stock,
    portfolio: Map<String, Int>,
    onClick: () -> Unit
) {
    val isPositiveGrowth = stock.growthPercentage >= 0
    val growthColor = if (isPositiveGrowth) Color(0xFF008000) else Color(0xFFff0000)
    val growthPercentText = if (isPositiveGrowth) "+${stock.growthPercentage}%" else "${stock.growthPercentage}%"
    val growthIcon = if (isPositiveGrowth) painterResource(R.drawable.arrow_up) else painterResource(R.drawable.arrow_down)
    val growthText = if (isPositiveGrowth) {
        "+${"%.2f".format(stock.price * (stock.growthPercentage / 100))}"
    } else {
        "%.2f".format(stock.price * (stock.growthPercentage / 100))
    }

    val quantityInPortfolio = portfolio[stock.stockName] ?: 0

    CustomClickable(
        onClick = onClick,
        backgroundColor = Color.Transparent,
        pressedColor = Color.LightGray.copy(alpha = 0.3f),
        animationDuration = 500
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Image(
                    painter = painterResource(stock.iconRes),
                    contentDescription = stock.name,
                    modifier = Modifier
                        .size(56.dp)
                        .clip(RoundedCornerShape(8.dp))
                )
                Column {
                    Text(
                        text = stock.name,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.W500
                    )
                    Text(
                        text = stock.stockName,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.W400,
                        color = Color(0xFF6D6D6D)
                    )
                    if (quantityInPortfolio > 0) {
                        Text(
                            text = "В портфеле: $quantityInPortfolio шт",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.W400,
                            color = Color(0xFF744B93)
                        )
                    }
                }
            }

            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = "${stock.price} ₽",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.W500
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = "$growthText ₽ ($growthPercentText)",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.W400,
                        color = growthColor
                    )
                    Icon(
                        painter = growthIcon,
                        contentDescription = if (isPositiveGrowth) "Growth" else "Decline",
                        tint = growthColor,
                        modifier = Modifier.size(14.dp)
                    )
                }
            }
        }
    }
}