
package com.mylife.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.mylife.app.core.navigation.AppNavGraph
import com.mylife.app.ui.theme.MyLifeTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            MyLifeTheme {
                AppNavGraph()
            }
        }
    }
}
