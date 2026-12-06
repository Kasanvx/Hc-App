package com.hotelcianjur.housekeeping

import android.graphics.Color as AColor
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.Crossfade
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import com.hotelcianjur.housekeeping.ui.HociTheme
import com.hotelcianjur.housekeeping.ui.LoginScreen
import com.hotelcianjur.housekeeping.ui.MainScreen

class MainActivity : ComponentActivity() {
    private val vm: AppViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        // Header berwarna teal gelap, jadi ikon status bar selalu terang.
        enableEdgeToEdge(statusBarStyle = SystemBarStyle.dark(AColor.TRANSPARENT))
        setContent {
            HociTheme {
                Crossfade(targetState = vm.session != null, label = "root") { loggedIn ->
                    if (loggedIn) MainScreen(vm) else LoginScreen(vm)
                }
            }
        }
    }
}
