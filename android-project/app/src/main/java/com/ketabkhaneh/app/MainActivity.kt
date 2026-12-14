package com.ketabkhaneh.app

import android.app.Application
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.graphics.Color
import android.os.Bundle
import android.os.PowerManager
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.viewmodel.compose.viewModel
import com.ketabkhaneh.app.database.ProfilePresentationStyle
import com.ketabkhaneh.app.designsystem.KetabkhanehTheme
import com.ketabkhaneh.app.designsystem.ReadingWorldCatalog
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
            val activeProfile by viewModel.activeProfile.collectAsState()
            val timePhase by viewModel.environmentTimePhase.collectAsState()
            val isDark = ReadingWorldCatalog.resolve(prefs.activeReadingWorld, prefs.themeMode, timePhase).colors.isDark
            val lifecycleOwner = LocalLifecycleOwner.current

            fun refreshSystemMotionConstraints() {
                val powerManager = getSystemService(Context.POWER_SERVICE) as? PowerManager
                val batterySave = powerManager?.isPowerSaveMode == true
                val animScale = runCatching {
                    Settings.Global.getFloat(contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f)
                }.getOrDefault(1f)
                viewModel.setSystemReducedOrBatterySave(batterySave || animScale == 0f)
            }

            DisposableEffect(lifecycleOwner) {
                refreshSystemMotionConstraints()
                val powerSaveReceiver = object : BroadcastReceiver() {
                    override fun onReceive(context: Context?, intent: Intent?) {
                        refreshSystemMotionConstraints()
                    }
                }
                ContextCompat.registerReceiver(
                    this@MainActivity,
                    powerSaveReceiver,
                    IntentFilter(PowerManager.ACTION_POWER_SAVE_MODE_CHANGED),
                    ContextCompat.RECEIVER_NOT_EXPORTED
                )

                val observer = LifecycleEventObserver { _, event ->
                    when (event) {
                        Lifecycle.Event.ON_START, Lifecycle.Event.ON_RESUME -> {
                            viewModel.setAppForeground(true)
                            viewModel.refreshEnvironmentTime()
                            refreshSystemMotionConstraints()
                        }
                        Lifecycle.Event.ON_STOP -> viewModel.setAppForeground(false)
                        else -> Unit
                    }
                }
                lifecycleOwner.lifecycle.addObserver(observer)
                onDispose {
                    lifecycleOwner.lifecycle.removeObserver(observer)
                    runCatching { unregisterReceiver(powerSaveReceiver) }
                }
            }

            DisposableEffect(isDark) {
                enableEdgeToEdge(
                    statusBarStyle = if (isDark) {
                        SystemBarStyle.dark(Color.TRANSPARENT)
                    } else {
                        SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
                    },
                    navigationBarStyle = if (isDark) {
                        SystemBarStyle.dark(Color.TRANSPARENT)
                    } else {
                        SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
                    }
                )
                onDispose {}
            }

            KetabkhanehTheme(
                themeMode = prefs.themeMode,
                readingWorld = prefs.activeReadingWorld,
                timePhase = timePhase,
                profileStyle = activeProfile?.presentationStyle ?: ProfilePresentationStyle.MAGICAL,
                fontScale = prefs.fontScale
            ) {
                KetabkhanehNavHost(viewModel = viewModel)
            }
        }
    }
}
