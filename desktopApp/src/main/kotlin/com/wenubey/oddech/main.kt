package com.wenubey.oddech

import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import androidx.compose.ui.window.rememberWindowState

fun main() {
    initKoin(desktopPlatformModule())
    application {
        Window(
            onCloseRequest = ::exitApplication,
            title = "Oddech",
            state = rememberWindowState(width = 480.dp, height = 860.dp),
        ) {
            App()
        }
    }
}
