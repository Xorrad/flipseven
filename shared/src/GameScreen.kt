import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import kotlin.math.cos
import kotlin.math.sin

private val PANEL_WIDTH = 300.dp
private val PANEL_HEIGHT = 170.dp
private val HAND_CARD_WIDTH = 30.dp
private val DECK_CARD_WIDTH = 100.dp

/**
 * The table: the deck in the middle with the Stay button under it,
 * and the players sitting around it.
 *
 * Clicking the deck draws a card for the current player.
 */
@Composable
fun GameScreen(game: FlipSeven, onGameChange: (FlipSeven) -> Unit, onNewGame: () -> Unit) {
    BoxWithConstraints(Modifier.fillMaxSize().padding(16.dp)) {
        // Players sit on an ellipse that fits in the window.
        val radiusX = (maxWidth - PANEL_WIDTH) / 2
        val radiusY = (maxHeight - PANEL_HEIGHT) / 2

        game.players.forEachIndexed { index, player ->
            // First player at the bottom, the others clockwise around the table.
            val angle = Math.toRadians(90.0 + index * 360.0 / game.players.size)
            PlayerPanel(
                player = player,
                icon = playerIcon(index),
                isCurrent = !game.isOver && index == game.turn,
                modifier = Modifier
                    .align(Alignment.Center)
                    .offset(
                        x = radiusX * cos(angle).toFloat(),
                        y = radiusY * sin(angle).toFloat(),
                    ),
            )
        }

        Column(
            modifier = Modifier.align(Alignment.Center),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            if (game.isOver) {
                GameOver(game, onNewGame)
            } else {
                Text("Round ${game.round} / ${game.totalRounds}", fontWeight = FontWeight.Bold)

                Box(Modifier.clickable { onGameChange(game.hit()) }) {
                    BackCard(DECK_CARD_WIDTH)
                }

                Button(onClick = { onGameChange(game.stay()) }) {
                    Text("Stay")
                }
            }
        }
    }
}

/**
 * One player, on separate lines: shape, name, points and the cards in their hand
 * (number cards first, then bonus cards).
 * The current player gets a light background in their colour.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun PlayerPanel(player: Player, icon: PlayerIcon, isCurrent: Boolean, modifier: Modifier) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = if (isCurrent) icon.color.copy(alpha = 0.15f) else Color.Transparent,
        modifier = modifier
            .size(PANEL_WIDTH, PANEL_HEIGHT)
            .alpha(if (player.status == Status.BUSTED) 0.5f else 1f),
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            PlayerIconView(icon, size = 24.dp)

            Text(player.name, color = icon.color, fontWeight = FontWeight.Bold)

            // "{points this round} + {total} pts", this round's points greyed out
            Row {
                Text("${player.roundPoints} + ", color = Color.Gray)
                Text("${player.points} pts", fontWeight = FontWeight.Bold)
            }

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                for (card in player.cards.sortedBy { it.ordinal }) {
                    NumberCard(card, HAND_CARD_WIDTH)
                }
                Spacer(Modifier.width(8.dp))
                for (bonus in player.bonuses.sortedBy { it.ordinal }) {
                    BonusCard(bonus.label, HAND_CARD_WIDTH)
                }
            }
        }
    }
}

@Composable
private fun GameOver(game: FlipSeven, onNewGame: () -> Unit) {
    val winnerIndex = game.players.indices.maxBy { game.players[it].points }
    val winner = game.players[winnerIndex]

    Row(verticalAlignment = Alignment.CenterVertically) {
        PlayerIconView(playerIcon(winnerIndex))
        Spacer(Modifier.width(8.dp))
        Text(
            winner.name,
            color = playerIcon(winnerIndex).color,
            fontWeight = FontWeight.Bold,
            style = MaterialTheme.typography.titleLarge,
        )
        Text(
            " wins with ${winner.points} points!",
            style = MaterialTheme.typography.titleLarge,
        )
    }
    Button(onClick = onNewGame) {
        Text("New game")
    }
}
