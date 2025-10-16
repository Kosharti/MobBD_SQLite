package org.example.project.portfolio

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import kotlinx.coroutines.flow.collectLatest
import org.example.project.R
import org.example.project.Stock
import org.example.project.portfolio.components.CustomClickable
import org.example.project.portfolio.components.TopBar
import org.example.project.stocks
import org.example.project.trade.StockModalSheet
import org.example.project.viewmodel.PortfolioViewModel

@Composable
fun ProfilePage(
    navController: NavController,
    viewModel: PortfolioViewModel
) {
    var showStockModal by remember { mutableStateOf(false) }
    var selectedStock by remember { mutableStateOf<Stock?>(null) }
    var portfolio by remember { mutableStateOf<Map<String, Int>>(emptyMap()) }
    var totalPortfolioValue by remember { mutableStateOf(0.0) }
    var portfolioChange by remember { mutableStateOf(0.0) }
    var refreshCounter by remember { mutableStateOf(0) }

    // Слушаем изменения портфеля
    LaunchedEffect(key1 = refreshCounter) {
        viewModel.getPortfolioMap().collectLatest { portfolioMap ->
            portfolio = portfolioMap
        }
    }

    // Слушаем общую стоимость портфеля
    LaunchedEffect(key1 = refreshCounter) {
        viewModel.totalPortfolioValue.collectLatest { totalValue ->
            totalPortfolioValue = totalValue
        }
    }

    // Слушаем результаты торгов и обновляем данные
    LaunchedEffect(key1 = viewModel.tradeResult) {
        viewModel.tradeResult.collectLatest { result ->
            if (result != null) {
                // При любом результате торгов обновляем данные
                refreshCounter++
                // Очищаем результат после обработки
                viewModel.clearTradeResult()
            }
        }
    }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .background(Color(0xFFF4CCFC))
            .fillMaxSize()
            .padding(vertical = 45.dp, horizontal = 24.dp)
    ) {
        TopBar(navController)

        Spacer(modifier = Modifier.height(32.dp))

        PortfolioValueCard(
            totalValue = totalPortfolioValue,
            portfolioChange = portfolioChange
        )

        Spacer(modifier = Modifier.height(24.dp))

        PortfolioStocksList(
            portfolio = portfolio,
            onStockClick = { stock ->
                selectedStock = stock
                showStockModal = true
            }
        )
    }

    if (showStockModal && selectedStock != null) {
        StockModalSheet(
            currentStock = selectedStock!!,
            stocks = stocks.filter { portfolio.containsKey(it.stockName) },
            onDismiss = {
                showStockModal = false
                selectedStock = null
            },
            onStockChange = { newStock ->
                selectedStock = newStock
            },
            portfolio = portfolio,
            viewModel = viewModel
        )
    }
}

@Composable
fun PortfolioValueCard(
    totalValue: Double,
    portfolioChange: Double
) {
    val isPositive = portfolioChange >= 0

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.White, RoundedCornerShape(20.dp))
            .border(2.dp, Color(0xFFD197C3), RoundedCornerShape(20.dp))
            .padding(24.dp)
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = "Общая стоимость портфеля",
                fontFamily = FontFamily(Font(R.font.montserrat_medium)),
                fontSize = 16.sp,
                color = Color(0xFF777777)
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "${"%.2f".format(totalValue)} ₽",
                fontFamily = FontFamily(Font(R.font.montserrat_bold)),
                fontSize = 28.sp,
                color = Color(0xFF744B93)
            )

        }
    }
}

@Composable
fun PortfolioStocksList(
    portfolio: Map<String, Int>,
    onStockClick: (Stock) -> Unit
) {
    val portfolioStocks = stocks.filter { portfolio.containsKey(it.stockName) }

    if (portfolioStocks.isEmpty()) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier
                .fillMaxSize()
                .padding(32.dp)
        ) {
            Image(
                painter = painterResource(R.drawable.portfolio_empty),
                contentDescription = "Empty portfolio",
                modifier = Modifier.size(140.dp)
            )

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "Портфель пуст",
                fontFamily = FontFamily(Font(R.font.montserrat_bold)),
                fontSize = 18.sp,
                color = Color(0xFF744B93),
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Купите акции чтобы увидеть их здесь",
                fontFamily = FontFamily(Font(R.font.montserrat_medium)),
                fontSize = 14.sp,
                color = Color(0xFF777777),
                textAlign = TextAlign.Center
            )
        }
    } else {
        LazyColumn(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            items(portfolioStocks) { stock ->
                val quantity = portfolio[stock.stockName] ?: 0
                PortfolioStockCard(
                    stock = stock,
                    quantity = quantity,
                    onClick = { onStockClick(stock) }
                )
            }
        }
    }
}

@Composable
fun PortfolioStockCard(
    stock: Stock,
    quantity: Int,
    onClick: () -> Unit
) {
    val totalValue = stock.price * quantity
    val isPositiveGrowth = stock.growthPercentage >= 0
    val growthColor = if (isPositiveGrowth) Color(0xFF008000) else Color(0xFFFF0000)
    val growthPercentText = if (isPositiveGrowth) "+${stock.growthPercentage}%" else "${stock.growthPercentage}%"

    CustomClickable(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        backgroundColor = Color.White,
        pressedColor = Color.LightGray.copy(alpha = 0.3f)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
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
                        .clip(RoundedCornerShape(12.dp))
                )

                Column {
                    Text(
                        text = stock.name,
                        fontFamily = FontFamily(Font(R.font.montserrat_semibold)),
                        fontSize = 18.sp,
                        color = Color.Black
                    )

                    Text(
                        text = stock.stockName,
                        fontFamily = FontFamily(Font(R.font.montserrat_medium)),
                        fontSize = 14.sp,
                        color = Color(0xFF777777)
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = "Количество: $quantity",
                        fontFamily = FontFamily(Font(R.font.montserrat_medium)),
                        fontSize = 12.sp,
                        color = Color(0xFF744B93)
                    )
                }
            }

            Column(
                horizontalAlignment = Alignment.End
            ) {
                Text(
                    text = "${"%.2f".format(totalValue)} ₽",
                    fontFamily = FontFamily(Font(R.font.montserrat_bold)),
                    fontSize = 16.sp,
                    color = Color(0xFF744B93)
                )

                Spacer(modifier = Modifier.height(4.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = growthPercentText,
                        fontFamily = FontFamily(Font(R.font.montserrat_medium)),
                        fontSize = 12.sp,
                        color = growthColor
                    )

                    Spacer(modifier = Modifier.width(2.dp))

                    Icon(
                        painter = if (isPositiveGrowth) painterResource(R.drawable.arrow_up) else painterResource(R.drawable.arrow_down),
                        contentDescription = if (isPositiveGrowth) "Growth" else "Decline",
                        tint = growthColor,
                        modifier = Modifier.size(12.dp)
                    )
                }

                Text(
                    text = "${"%.2f".format(stock.price)} ₽/акция",
                    fontFamily = FontFamily(Font(R.font.montserrat_medium)),
                    fontSize = 10.sp,
                    color = Color(0xFF777777),
                    modifier = Modifier.padding(top = 2.dp)
                )
            }
        }
    }
}