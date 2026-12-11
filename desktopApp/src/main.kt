package me.mimic.flipseven

import views.App
import views.CardGallery
import androidx.compose.runtime.*
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import androidx.compose.ui.window.rememberWindowState

fun main() = application {
    Window(
        onCloseRequest = ::exitApplication,
        title = "Flip 7",
        state = rememberWindowState(width = 1200.dp, height = 850.dp),
    ) {
        App()
    }

    var showGallery by remember { mutableStateOf(true) }
    if (showGallery) {
        Window(
            onCloseRequest = { showGallery = false },
            title = "Card designs",
            state = rememberWindowState(width = 1100.dp, height = 900.dp),
        ) {
            CardGallery()
        }
    }
}
