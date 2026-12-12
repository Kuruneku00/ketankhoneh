package com.ketabkhaneh.app

import android.app.Application
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.viewmodel.compose.viewModel
import com.ketabkhaneh.app.designsystem.KetabkhanehTheme
import com.ketabkhaneh.app.ui.KetabkhanehNavHost
import com.ketabkhaneh.app.ui.MainViewModel

class KetabkhanehApp : Application()

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val viewModel: MainViewModel = viewModel()
            val prefs by viewModel.preferences.collectAsState()
            KetabkhanehTheme(
                themeMode = prefs.themeMode,
                fontScale = prefs.fontScale
            ) {
                KetabkhanehNavHost(viewModel = viewModel)
            }
        }
    }
}
