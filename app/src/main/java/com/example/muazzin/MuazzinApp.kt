package com.example.muazzin

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.example.muazzin.ui.MuazzinMainScaffold
import com.example.muazzin.ui.MuazzinTheme

@Composable
fun MuazzinHomeScreen() {
    var darkTheme by remember { mutableStateOf(false) }
    MuazzinTheme(darkTheme = darkTheme) {
        MuazzinMainScaffold(
            darkTheme = darkTheme,
            onToggleDarkTheme = { darkTheme = !darkTheme }
        )
    }
}
