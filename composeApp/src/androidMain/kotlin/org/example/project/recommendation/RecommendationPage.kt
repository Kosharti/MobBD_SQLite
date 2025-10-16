package org.example.project.recommendation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import kotlinx.coroutines.flow.collectLatest
import org.example.project.recommendation.components.ProfileButton
import org.example.project.recommendation.components.StocksList
import org.example.project.viewmodel.PortfolioViewModel

@Composable
fun RecommendationPage(
    navController: NavController,
    viewModel: PortfolioViewModel
) {
    var portfolio by remember { mutableStateOf<Map<String, Int>>(emptyMap()) }
    var refreshCounter by remember { mutableStateOf(0) }

    LaunchedEffect(key1 = refreshCounter) {
        viewModel.getPortfolioMap().collectLatest { portfolioMap ->
            portfolio = portfolioMap
        }
    }

    LaunchedEffect(key1 = viewModel.tradeResult) {
        viewModel.tradeResult.collectLatest { result ->
            if (result != null) {
                refreshCounter++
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
        ProfileButton(navController, viewModel)
        Spacer(
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 16.dp)
                .background(color = Color.LightGray)
                .height(1.5.dp)
        )
        StocksList(portfolio = portfolio, viewModel = viewModel)
    }
}