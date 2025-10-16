package org.example.project.splashScreen

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch

class SplashViewModel : ViewModel() {
    val loadingProgress = MutableStateFlow(0f)
    val isLoadingCompleted = MutableStateFlow(false)

    init {
        simulateLoading()
    }

    private fun simulateLoading() {
        viewModelScope.launch {
            val steps = 5
            repeat(steps) { step ->
                delay(100)
                loadingProgress.value = (step + 1) / steps.toFloat()
            }

            isLoadingCompleted.value = true
        }
    }
}