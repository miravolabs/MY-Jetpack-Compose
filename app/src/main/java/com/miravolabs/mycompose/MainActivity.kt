package com.miravolabs.mycompose

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import com.miravolabs.mycompose.ui.theme.MyJetpackComposeTheme
import com.miravolabs.mycompose.viewModel_learning.basic.TextFieldViewModelLearnScreen

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            MyJetpackComposeTheme {
                TextFieldViewModelLearnScreen()
            }
        }
    }
}