package org.example.project

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import org.example.project.repository.PortfolioRepository
import org.example.project.viewmodel.PortfolioViewModel

class MainActivity : ComponentActivity() {

    private val portfolioRepository by lazy {
        PortfolioRepository(this)
    }
    private val portfolioViewModel: PortfolioViewModel by viewModels {
        PortfolioViewModelFactory(portfolioRepository)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        installSplashScreen()

        setContent {
            AppNavigation(portfolioViewModel = portfolioViewModel)
        }
    }
}

class PortfolioViewModelFactory(
    private val portfolioRepository: PortfolioRepository
) : androidx.lifecycle.ViewModelProvider.Factory {
    override fun <T : androidx.lifecycle.ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(PortfolioViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return PortfolioViewModel(portfolioRepository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}