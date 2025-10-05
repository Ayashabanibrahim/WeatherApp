package com.example.weatherapp

import android.view.animation.OvershootInterpolator
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(navController: NavHostController) {


    var startAnimation by remember { mutableStateOf(false) }

    val alphaAnima= animateFloatAsState(
        targetValue = if(startAnimation) 1f else 0f,
        animationSpec = tween(
            durationMillis = 3000,
            easing = {
                OvershootInterpolator(2f).getInterpolation(it)
            }
        )
    )
    LaunchedEffect(key1 = true) {
        startAnimation=true
        delay(3000L)
        navController.popBackStack("weather_screen", inclusive = true)
        navController.navigate( "weather_screen")
    }

    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier.fillMaxSize()
    ) {
        Image(
            painter = painterResource( R.drawable.splash),
            //if(isSystemInDarkTheme()) R.drawable.img_1 else R.drawable.img),
            contentDescription = "image",
            modifier = Modifier.fillMaxSize()
                .alpha(alpha =alphaAnima.value )
        )
    }
}