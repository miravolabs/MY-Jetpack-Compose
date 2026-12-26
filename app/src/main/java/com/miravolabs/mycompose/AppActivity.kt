package com.miravolabs.mycompose

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import com.miravolabs.mycompose.animation_learn.intermediate.IntermediateAnimation8Part5
import com.miravolabs.mycompose.ui.theme.MyJetpackComposeTheme

class AppActivity: ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            MyJetpackComposeTheme {
                IntermediateAnimation8Part5()
            }
        }
    }
}