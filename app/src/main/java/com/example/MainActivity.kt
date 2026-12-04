package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.ui.graphics.toArgb
import com.example.ui.AutoRechargeApp
import com.example.ui.theme.AutoRechargeTheme
import com.example.ui.theme.SysBackground

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(
                SysBackground.toArgb(),
                SysBackground.toArgb()
            )
        )
        setContent {
            AutoRechargeTheme {
                AutoRechargeApp()
            }
        }
    }
}
