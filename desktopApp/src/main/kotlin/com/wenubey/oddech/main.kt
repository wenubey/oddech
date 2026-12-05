package com.wenubey.oddech

import androidx.compose.ui.graphics.painter.BitmapPainter
import androidx.compose.ui.graphics.toComposeImageBitmap
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import androidx.compose.ui.window.rememberWindowState
import javax.imageio.ImageIO

fun main() {
    initKoin(desktopPlatformModule())
    application {
        Window(
            onCloseRequest = ::exitApplication,
            title = "Oddech",
            icon = windowIcon,
            state = rememberWindowState(width = 480.dp, height = 860.dp),
        ) {
            App()
        }
    }
}

private val windowIcon = object {}.javaClass.getResourceAsStream("/oddech.png")
    ?.use { BitmapPainter(ImageIO.read(it).toComposeImageBitmap()) }
