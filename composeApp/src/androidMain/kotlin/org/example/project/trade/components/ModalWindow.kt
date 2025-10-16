package org.example.project.trade.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material3.Text
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.example.project.R
import org.example.project.Stock
import org.example.project.portfolio.components.CustomClickable

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TradeModalSheet(
    stock: Stock,
    tradeType: TradeType,
    onDismiss: () -> Unit,
    onConfirm: (Int) -> Unit,
    currentPortfolio: Map<String, Int> = emptyMap()
) {
    val currentQuantity = remember { mutableIntStateOf(1) }
    val quantityText = remember { mutableStateOf(currentQuantity.intValue.toString()) }

    val hasStockInPortfolio = (currentPortfolio[stock.stockName] ?: 0) > 0
    val maxSellQuantity = currentPortfolio[stock.stockName] ?: 0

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
            Text(
                text = if (tradeType == TradeType.BUY) "Покупка акций" else "Продажа акций",
                fontFamily = FontFamily(Font(R.font.montserrat_bold)),
                fontSize = 20.sp,
                color = Color(0xFF744B93),
                modifier = Modifier.padding(bottom = 8.dp)
            )

            Text(
                text = "${stock.name} (${stock.stockName})",
                fontFamily = FontFamily(Font(R.font.montserrat_medium)),
                fontSize = 16.sp,
                color = Color(0xFF777777),
                modifier = Modifier.padding(bottom = 24.dp)
            )

            if (tradeType == TradeType.SELL && !hasStockInPortfolio) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xFFFFE6E6), RoundedCornerShape(12.dp))
                        .padding(16.dp)
                ) {
                    Text(
                        text = "У вас нет акций ${stock.stockName} в портфеле",
                        fontFamily = FontFamily(Font(R.font.montserrat_medium)),
                        fontSize = 14.sp,
                        color = Color(0xFFD32F2F),
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                Spacer(modifier = Modifier.height(16.dp))
            }

            Text(
                text = "Количество акций",
                fontFamily = FontFamily(Font(R.font.montserrat_semibold)),
                fontSize = 16.sp,
                color = Color(0xFF744B93),
                modifier = Modifier.padding(bottom = 16.dp)
            )

            QuantitySelector(
                quantity = currentQuantity.intValue,
                quantityText = quantityText.value,
                onQuantityChange = { newQuantity ->
                    if (tradeType == TradeType.SELL && hasStockInPortfolio) {
                        currentQuantity.intValue = newQuantity.coerceIn(1, maxSellQuantity)
                    } else {
                        currentQuantity.intValue = newQuantity.coerceAtLeast(1)
                    }
                    quantityText.value = currentQuantity.intValue.toString()
                },
                onTextChange = { text ->
                    quantityText.value = text
                    val newQuantity = text.toIntOrNull() ?: 1
                    if (tradeType == TradeType.SELL && hasStockInPortfolio) {
                        currentQuantity.intValue = newQuantity.coerceIn(1, maxSellQuantity)
                    } else {
                        currentQuantity.intValue = newQuantity.coerceAtLeast(1)
                    }
                },
                maxQuantity = if (tradeType == TradeType.SELL && hasStockInPortfolio) maxSellQuantity else null
            )

            Spacer(modifier = Modifier.height(24.dp))

            val totalAmount = currentQuantity.intValue * stock.price
            Text(
                text = "Общая сумма: ${"%.2f".format(totalAmount)} ₽",
                fontFamily = FontFamily(Font(R.font.montserrat_bold)),
                fontSize = 18.sp,
                color = Color(0xFF744B93),
                modifier = Modifier.padding(bottom = 24.dp)
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                CustomClickable(
                    onClick = onDismiss,
                    shape = RoundedCornerShape(15.dp),
                    backgroundColor = Color(0xFFE0E0E0),
                    pressedColor = Color(0xFFBDBDBD)
                ) {
                    Box(
                        modifier = Modifier
                            .background(Color(0xFFE0E0E0), RoundedCornerShape(15.dp))
                            .padding(vertical = 15.dp, horizontal = 40.dp)
                    ) {
                        Text(
                            text = "Отмена",
                            fontFamily = FontFamily(Font(R.font.montserrat_semibold)),
                            fontSize = 14.sp,
                            color = Color(0xFF666666)
                        )
                    }
                }

                val isConfirmEnabled = tradeType == TradeType.BUY || hasStockInPortfolio
                CustomClickable(
                    onClick = {
                        if (isConfirmEnabled) {
                            onConfirm(currentQuantity.intValue)
                            onDismiss()
                        }
                    },
                    shape = RoundedCornerShape(15.dp),
                    backgroundColor = if (isConfirmEnabled)
                        (if (tradeType == TradeType.BUY) Color(0xFF44AE3E) else Color(0xFFFF3737))
                    else Color(0xFFCCCCCC),
                    pressedColor = if (isConfirmEnabled)
                        (if (tradeType == TradeType.BUY) Color(0xFF388E3C) else Color(0xFFD32F2F))
                    else Color(0xFFCCCCCC)
                ) {
                    Box(
                        modifier = Modifier
                            .background(
                                if (isConfirmEnabled)
                                    (if (tradeType == TradeType.BUY) Color(0xFF44AE3E) else Color(0xFFFF3737))
                                else Color(0xFFCCCCCC),
                                RoundedCornerShape(15.dp)
                            )
                            .padding(vertical = 15.dp, horizontal = 40.dp)
                    ) {
                        Text(
                            text = "Подтвердить",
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
}

@Composable
fun QuantitySelector(
    quantity: Int,
    quantityText: String,
    onQuantityChange: (Int) -> Unit,
    onTextChange: (String) -> Unit,
    maxQuantity: Int? = null
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        CustomClickable(
            onClick = {
                val newQuantity = quantity - 1
                if (newQuantity >= 1 && (maxQuantity == null || newQuantity <= maxQuantity)) {
                    onQuantityChange(newQuantity)
                }
            },
            shape = CircleShape,
            backgroundColor = Color(0xFFD197C3),
            pressedColor = Color(0xFFB799BD)
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .background(Color(0xFFD197C3), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "-",
                    fontFamily = FontFamily(Font(R.font.montserrat_bold)),
                    fontSize = 20.sp,
                    color = Color.White
                )
            }
        }

        Spacer(modifier = Modifier.width(16.dp))

        Box(
            modifier = Modifier
                .width(100.dp)
                .background(Color.White, RoundedCornerShape(12.dp))
                .border(2.dp, Color(0xFFD197C3), RoundedCornerShape(12.dp))
        ) {
            BasicTextField(
                value = quantityText,
                onValueChange = { newText ->
                    if (newText.all { it.isDigit() } || newText.isEmpty()) {
                        onTextChange(newText)
                    }
                },
                textStyle = TextStyle(
                    fontFamily = FontFamily(Font(R.font.montserrat_bold)),
                    fontSize = 18.sp,
                    color = Color(0xFF744B93),
                    textAlign = TextAlign.Center
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp)
            )
        }

        Spacer(modifier = Modifier.width(16.dp))

        CustomClickable(
            onClick = {
                val newQuantity = quantity + 1
                if (maxQuantity == null || newQuantity <= maxQuantity) {
                    onQuantityChange(newQuantity)
                }
            },
            shape = CircleShape,
            backgroundColor = Color(0xFFD197C3),
            pressedColor = Color(0xFFB799BD)
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .background(Color(0xFFD197C3), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "+",
                    fontFamily = FontFamily(Font(R.font.montserrat_bold)),
                    fontSize = 20.sp,
                    color = Color.White
                )
            }
        }
    }

    maxQuantity?.let { max ->
        Text(
            text = "Максимум: $max акций",
            fontFamily = FontFamily(Font(R.font.montserrat_medium)),
            fontSize = 12.sp,
            color = Color(0xFF777777),
            modifier = Modifier.padding(top = 8.dp)
        )
    }
}

enum class TradeType {
    BUY, SELL
}