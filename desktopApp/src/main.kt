package me.mimic.flipseven

import views.App
import views.CardGallery
import java.awt.GraphicsEnvironment
import androidx.compose.runtime.*
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.WindowPlacement
import androidx.compose.ui.window.WindowPosition
import androidx.compose.ui.window.application
import androidx.compose.ui.window.rememberWindowState

fun main() = application {
    // Created directly at the size of the screen (minus the taskbar), then maximized.
    // Creating a smaller window and maximizing it leaves a black, unpainted area
    // on some Linux setups (XWayland) until the window is resized.
    val screen = GraphicsEnvironment.getLocalGraphicsEnvironment().maximumWindowBounds
    val windowState = rememberWindowState(
        placement = WindowPlacement.Maximized,
        position = WindowPosition(screen.x.dp, screen.y.dp),
        width = screen.width.dp,
        height = screen.height.dp,
    )

    Window(
        onCloseRequest = ::exitApplication,
        title = "Flip 7",
        state = windowState,
    ) {
        App()
    }

    // Card designs window, for development only: run with FLIPSEVEN_DEV=1 to open it
    var showGallery by remember { mutableStateOf(System.getenv("FLIPSEVEN_DEV") != null) }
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
