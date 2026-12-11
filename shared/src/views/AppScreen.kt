package views

import core.*
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import org.jetbrains.compose.reload.DevelopmentEntryPoint

@Composable
@Preview
@DevelopmentEntryPoint
fun App() {
    // null until the players press "Start"
    var game by remember { mutableStateOf<FlipSeven?>(null) }

    // Kept here (not in SetupScreen) so "New game" shows the last settings
    var playerCount by remember { mutableStateOf(3) }
    var roundCount by remember { mutableStateOf(3) }

    // Buttons (and slider) use the card back colour, with white text, on a white background
    val colors = lightColorScheme(
        primary = backColor,
        onPrimary = Color.White,
        background = Color.White,
        surface = Color.White,
    )

    MaterialTheme(colorScheme = colors) {
        Surface(Modifier.fillMaxSize()) {
            val currentGame = game
            if (currentGame == null) {
                SetupScreen(
                    playerCount = playerCount,
                    roundCount = roundCount,
                    onPlayerCountChange = { playerCount = it },
                    onRoundCountChange = { roundCount = it },
                    onStart = {
                        game = FlipSeven(
                            players = List(playerCount) { Player(playerIcon(it).label) },
                            totalRounds = roundCount,
                        )
                    },
                )
            } else if (currentGame.isOver) {
                ResultScreen(
                    game = currentGame,
                    onNewGame = { game = null },
                )
            } else {
                GameScreen(
                    game = currentGame,
                    onGameChange = { game = it },
                )
            }
        }
    }
}