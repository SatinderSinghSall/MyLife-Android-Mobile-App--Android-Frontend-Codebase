package com.mylife.app

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue

import com.mylife.app.core.navigation.AppNavGraph
import com.mylife.app.feature.splash.SplashScreen

@Composable
fun MyLifeApp() {

    var splashFinished by rememberSaveable {
        mutableStateOf(false)
    }

    if (splashFinished) {

        // Existing navigation handles authentication,
        // onboarding and the main dashboard.
        AppNavGraph()

    } else {

        SplashScreen(
            onSplashFinished = {
                splashFinished = true
            }
        )
    }
}
