package com.example.muazzin

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.example.muazzin.ui.screens.MuazzinApp
import com.example.muazzin.ui.theme.MuazzinTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            var darkTheme by remember { mutableStateOf(false) }
            MuazzinTheme(darkTheme = darkTheme) {
                MuazzinApp(
                    darkTheme = darkTheme,
                    onToggleDarkTheme = { darkTheme = it }
                )
            }
        }
    }
}