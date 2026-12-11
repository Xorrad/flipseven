package views

import core.*
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import org.jetbrains.compose.reload.DevelopmentEntryPoint
import kotlin.math.roundToInt

const val MIN_PLAYERS = 2
const val MAX_PLAYERS = 6
const val MIN_ROUNDS = 1
const val MAX_ROUNDS = 10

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
            } else {
                GameScreen(
                    game = currentGame,
                    onGameChange = { game = it },
                    onNewGame = { game = null },
                )
            }
        }
    }
}

/** First screen: choose how many players will play, and for how many rounds. */
@Composable
private fun SetupScreen(
    playerCount: Int,
    roundCount: Int,
    onPlayerCountChange: (Int) -> Unit,
    onRoundCountChange: (Int) -> Unit,
    onStart: () -> Unit,
) {
    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
    ) {
        // Text("Flip 7", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)

        Text("Number of players: $playerCount")
        Slider(
            value = playerCount.toFloat(),
            onValueChange = { onPlayerCountChange(it.roundToInt()) },
            valueRange = MIN_PLAYERS.toFloat()..MAX_PLAYERS.toFloat(),
            steps = MAX_PLAYERS - MIN_PLAYERS - 1, // one tick per whole number
            modifier = Modifier.width(300.dp),
        )

        Text("Number of rounds: $roundCount")
        Slider(
            value = roundCount.toFloat(),
            onValueChange = { onRoundCountChange(it.roundToInt()) },
            valueRange = MIN_ROUNDS.toFloat()..MAX_ROUNDS.toFloat(),
            steps = MAX_ROUNDS - MIN_ROUNDS - 1, // one tick per whole number
            modifier = Modifier.width(300.dp),
        )

        // Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        //    for (index in 0 until playerCount) {
        //        PlayerIconView(playerIcon(index))
        //    }
        //}

        Button(onClick = onStart) {
            Text("Start")
        }
    }
}
