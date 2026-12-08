import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import org.jetbrains.compose.reload.DevelopmentEntryPoint
import kotlin.math.roundToInt

const val MIN_PLAYERS = 2
const val MAX_PLAYERS = 6

@Composable
@Preview
@DevelopmentEntryPoint
fun App() {
    // null until the players press "Start"
    var game by remember { mutableStateOf<FlipSeven?>(null) }

    MaterialTheme {
        Surface(Modifier.fillMaxSize()) {
            val currentGame = game
            if (currentGame == null) {
                SetupScreen(onStart = { playerCount ->
                    game = FlipSeven(
                        players = List(playerCount) { Player("Player ${it + 1}") },
                        totalRounds = 3,
                    )
                })
            } else {
                // TODO: game UI
                Box(contentAlignment = Alignment.Center) {
                    Text("Game started with ${currentGame.players.size} players")
                }
            }
        }
    }
}

/** First screen: choose how many players will play. */
@Composable
private fun SetupScreen(onStart: (playerCount: Int) -> Unit) {
    var playerCount by remember { mutableStateOf(3) }

    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
    ) {
        // Text("Flip 7", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)

        Text("Number of players: $playerCount")
        Slider(
            value = playerCount.toFloat(),
            onValueChange = { playerCount = it.roundToInt() },
            valueRange = MIN_PLAYERS.toFloat()..MAX_PLAYERS.toFloat(),
            steps = MAX_PLAYERS - MIN_PLAYERS - 1, // one tick per whole number
            modifier = Modifier.width(300.dp),
        )

        Button(onClick = { onStart(playerCount) }) {
            Text("Start")
        }
    }
}
