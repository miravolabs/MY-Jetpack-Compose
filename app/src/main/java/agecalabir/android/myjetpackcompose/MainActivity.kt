package agecalabir.android.myjetpackcompose

import agecalabir.android.myjetpackcompose.room_learning.SubTrackApp
import agecalabir.android.myjetpackcompose.ui.theme.MyJetpackComposeTheme
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            MyJetpackComposeTheme {
                SubTrackApp()
            }
        }
    }
}




/*
*git add .
*git commit -m "Navigation Practice"
*git push origin main
*
*/
