package org.example.project.recommendation.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import kotlinx.coroutines.flow.collectLatest
import org.example.project.R
import org.example.project.portfolio.components.CustomClickable
import org.example.project.viewmodel.PortfolioViewModel

@Composable
fun ProfileButton(navController: NavController, viewModel: PortfolioViewModel) {
    val totalPortfolioValue by viewModel.totalPortfolioValueState.collectAsState()

    CustomClickable(
        onClick = { navController.navigate("profile") },
        shape = RoundedCornerShape(16.dp)
    ) {
        Row(
            horizontalArrangement = Arrangement.Start,
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp)
        ) {
            Avatar(isTrader = true)
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(
                    text = "Привет, Лера",
                    fontFamily = FontFamily(Font(R.font.montserrat_bold)),
                    fontSize = 18.sp
                )
                Text(
                    text = "Портфель: ${"%.2f".format(totalPortfolioValue)} ₽",
                    fontFamily = FontFamily(Font(R.font.montserrat_medium)),
                    fontSize = 14.sp,
                    color = Color(0xFF744B93)
                )
            }
        }
    }
}

@Composable
fun Avatar(
    isTrader: Boolean,
) {
    val premiumBorder = Brush.linearGradient(
        colors = listOf(
            Color(0xFF1EB200),
            Color(0xFF00D9FF)
        ),
        start = Offset(0f, Float.POSITIVE_INFINITY),
        end = Offset(Float.POSITIVE_INFINITY, 0f)
    )
    val commonBorder = Brush.linearGradient(
        colors = listOf(Color.Transparent, Color.Transparent)
    )

    Box(
        Modifier
            .border(
                width = 2.dp,
                brush = if (isTrader) premiumBorder else commonBorder,
                shape = RoundedCornerShape(32)
            )
            .padding(5.dp)
    ) {
        Image(
            painterResource(id = R.drawable.avatar),
            "avatar",
            modifier = Modifier
                .clip(RoundedCornerShape(28))
                .size(48.dp)
        )
    }
}