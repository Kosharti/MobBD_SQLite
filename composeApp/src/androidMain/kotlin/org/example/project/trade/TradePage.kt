package org.example.project.trade

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.example.project.R
import org.example.project.Stock
import org.example.project.portfolio.components.CustomClickable
import org.example.project.trade.components.InfoBox
import org.example.project.trade.components.InfoBoxData
import org.example.project.trade.components.StockInfo
import org.example.project.trade.components.TradeModalSheet
import org.example.project.trade.components.TradeType
import org.example.project.viewmodel.PortfolioViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StockModalSheet(
    currentStock: Stock,
    stocks: List<Stock>,
    onDismiss: () -> Unit,
    onStockChange: (Stock) -> Unit,
    portfolio: Map<String, Int> = emptyMap(),
    onTradeCompleted: (() -> Unit)? = null,
    viewModel: PortfolioViewModel? = null
) {
    val currentIndex = stocks.indexOf(currentStock)
    val hasPrevious = currentIndex > 0
    val hasNext = currentIndex < stocks.size - 1

    var showTradeModal by remember { mutableStateOf(false) }
    var tradeType by remember { mutableStateOf<TradeType?>(null) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = Color(0xFFF4CCFC)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            StockTopBar(
                name = currentStock.name,
                stockName = currentStock.stockName,
                onPrevious = {
                    if (hasPrevious) onStockChange(stocks[currentIndex - 1])
                },
                onNext = {
                    if (hasNext) onStockChange(stocks[currentIndex + 1])
                },
                hasPrevious = hasPrevious,
                hasNext = hasNext
            )

            Spacer(modifier = Modifier.height(32.dp))

            StockInfo(
                stockIcon = painterResource(currentStock.iconRes),
                stockPrice = currentStock.price,
                growthPercent = currentStock.growthPercentage
            )

            Spacer(modifier = Modifier.height(32.dp))

            InfoBox(
                firstBox = InfoBoxData(
                    percentage = currentStock.infoData.buyPercentage,
                    textPrice = currentStock.infoData.buyPrice
                ),
                secondBox = InfoBoxData(
                    percentage = currentStock.infoData.sellPercentage,
                    textPrice = currentStock.infoData.sellPrice
                ),
                thirdBox = InfoBoxData(
                    percentage = currentStock.infoData.spotPercentage,
                    textPrice = currentStock.infoData.spotPrice
                ),
                fourthBox = InfoBoxData(
                    percentage = currentStock.infoData.holdPercentage,
                    textPrice = currentStock.infoData.holdPrice
                )
            )

            Spacer(modifier = Modifier.height(32.dp))

            val currentQuantity = portfolio[currentStock.stockName] ?: 0
            if (currentQuantity > 0) {
                Text(
                    text = "В вашем портфеле: $currentQuantity акций",
                    fontFamily = FontFamily(Font(R.font.montserrat_medium)),
                    fontSize = 14.sp,
                    color = Color(0xFF744B93),
                    modifier = Modifier.padding(bottom = 16.dp)
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ){
                CustomClickable(
                    onClick = {
                        tradeType = TradeType.SELL
                        showTradeModal = true
                    },
                    shape = RoundedCornerShape(15.dp),
                    backgroundColor = Color(0xFFFF3737),
                    pressedColor = Color(0xFFD32F2F)
                ) {
                    Box(
                        modifier = Modifier
                            .background(Color(0xFFFF3737), RoundedCornerShape(15.dp))
                            .padding(vertical = 15.dp, horizontal = 50.dp)
                    ){
                        Text(
                            text = "Продать",
                            fontFamily = FontFamily(Font(R.font.montserrat_semibold)),
                            fontSize = 14.sp,
                            color = Color.White
                        )
                    }
                }

                Spacer(Modifier.width(16.dp))

                CustomClickable(
                    onClick = {
                        tradeType = TradeType.BUY
                        showTradeModal = true
                    },
                    shape = RoundedCornerShape(15.dp),
                    backgroundColor = Color(0xFF44AE3E),
                    pressedColor = Color(0xFF388E3C)
                ) {
                    Box(
                        modifier = Modifier
                            .background(Color(0xFF44AE3E), RoundedCornerShape(15.dp))
                            .padding(vertical = 15.dp, horizontal = 50.dp)
                    ){
                        Text(
                            text = "Купить",
                            fontFamily = FontFamily(Font(R.font.montserrat_semibold)),
                            fontSize = 14.sp,
                            color = Color.White
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(32.dp))
        }
    }

    if (showTradeModal && tradeType != null) {
        TradeModalSheet(
            stock = currentStock,
            tradeType = tradeType!!,
            onDismiss = {
                showTradeModal = false
                tradeType = null
            },
            onConfirm = { quantity ->
                viewModel?.executeTrade(
                    currentStock.stockName,
                    quantity,
                    currentStock.price,
                    tradeType!!
                )
                onTradeCompleted?.invoke()
            },
            currentPortfolio = portfolio
        )
    }
}

@Composable
fun StockTopBar(
    name: String,
    stockName: String,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    hasPrevious: Boolean,
    hasNext: Boolean
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = Modifier.fillMaxWidth()
    ) {
        Box(
            modifier = Modifier
                .border(
                    width = 2.dp,
                    color = if (hasPrevious) Color(0xFFD197C3) else Color(0xFFD197C3).copy(alpha = 0.3f),
                    shape = RoundedCornerShape(100)
                )
                .clickable(enabled = hasPrevious) { onPrevious() }
                .padding(vertical = 18.dp, horizontal = 15.dp)
        ) {
            Icon(
                painter = painterResource(R.drawable.arrow_back),
                contentDescription = "prev",
                tint = if (hasPrevious) Color(0xFFD197C3) else Color(0xFFD197C3).copy(alpha = 0.3f)
            )
        }

        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = name,
                fontFamily = FontFamily(Font(R.font.montserrat_semibold)),
                fontSize = 18.sp,
                color = Color(0xFF000000)
            )
            Text(
                text = stockName,
                fontFamily = FontFamily(Font(R.font.montserrat_medium)),
                fontSize = 12.sp,
                color = Color(0xFF777777)
            )
        }

        Box(
            modifier = Modifier
                .border(
                    width = 2.dp,
                    color = if (hasNext) Color(0xFFD197C3) else Color(0xFFD197C3).copy(alpha = 0.3f),
                    shape = RoundedCornerShape(100)
                )
                .clickable(enabled = hasNext) { onNext() }
                .padding(vertical = 18.dp, horizontal = 15.dp)
        ) {
            Icon(
                painter = painterResource(R.drawable.arrow_next),
                contentDescription = "next",
                tint = if (hasNext) Color(0xFFD197C3) else Color(0xFFD197C3).copy(alpha = 0.3f)
            )
        }
    }
}