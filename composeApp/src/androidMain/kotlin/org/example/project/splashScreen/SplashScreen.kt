package org.example.project.splashScreen

import android.annotation.SuppressLint
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import kotlinx.coroutines.delay
import org.example.project.R

@SuppressLint("UseOfNonLambdaOffsetOverload")
@Composable
fun SplashScreen(
    navController: NavController,
    viewModel: SplashViewModel
) {
    val isLoadingCompleted by viewModel.isLoadingCompleted.collectAsState()

    var animationPhase by remember { mutableIntStateOf(0) }

    val initialIconScale by animateFloatAsState(
        targetValue = if (animationPhase == 0) 1f else 0f,
        animationSpec = tween(
            durationMillis = 400,
            easing = FastOutSlowInEasing
        ),
        label = "initialIconScale"
    )

    val finalLogoOffsetX by animateDpAsState(
        targetValue = if (animationPhase == 2) 0.dp else (-80).dp,
        animationSpec = tween(
            durationMillis = 500,
            easing = FastOutSlowInEasing
        ),
        label = "finalLogoOffset"
    )

    val finalTextOffsetX by animateDpAsState(
        targetValue = if (animationPhase == 2) 0.dp else 80.dp,
        animationSpec = tween(
            durationMillis = 500,
            easing = FastOutSlowInEasing
        ),
        label = "finalTextOffset"
    )

    val finalAlpha by animateFloatAsState(
        targetValue = if (animationPhase == 2) 1f else 0f,
        animationSpec = tween(
            durationMillis = 400,
            easing = LinearOutSlowInEasing
        ),
        label = "finalAlpha"
    )

    LaunchedEffect(isLoadingCompleted) {
        if (!isLoadingCompleted) return@LaunchedEffect

        delay(1200)

        animationPhase = 1
        delay(300)

        animationPhase = 2

        delay(1200)
        navController.navigate("main") {
            popUpTo("splash") { inclusive = true }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF4CCFC)),
        contentAlignment = Alignment.Center
    ) {
        if (animationPhase < 2) {
            Image(
                painter = painterResource(R.drawable.logo),
                contentDescription = "logo",
                modifier = Modifier
                    .size(180.dp)
                    .scale(initialIconScale)
            )
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier
                .alpha(finalAlpha)
        ) {
            Image(
                painter = painterResource(R.drawable.logo),
                contentDescription = "logo",
                modifier = Modifier
                    .height(85.dp)
                    .offset(x = finalLogoOffsetX)
            )

            Image(
                painter = painterResource(R.drawable.logotext),
                contentDescription = "logotext",
                modifier = Modifier
                    .padding(top = 20.dp)
                    .height(40.dp)
                    .offset(x = finalTextOffsetX)
            )
        }
    }
}