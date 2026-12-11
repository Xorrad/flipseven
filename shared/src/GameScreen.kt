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

        // While an action card waits for a target, the player who drew it is the one playing.
        val pending = game.pendingAction
        val activePlayer = pending?.chooser ?: game.turn
        val targets = game.targets()

        game.players.forEachIndexed { index, player ->
            // First player at the bottom, the others clockwise around the table.
            val angle = Math.toRadians(90.0 + index * 360.0 / game.players.size)
            val isTarget = index in targets
            PlayerPanel(
                player = player,
                icon = playerIcon(index),
                isCurrent = !game.isOver && index == activePlayer,
                isTarget = isTarget,
                modifier = Modifier
                    .align(Alignment.Center)
                    .offset(
                        x = radiusX * cos(angle).toFloat(),
                        y = radiusY * sin(angle).toFloat(),
                    )
                    .clickable(enabled = isTarget) { onGameChange(game.chooseTarget(index)) },
            )
        }

        Column(
            modifier = Modifier.align(Alignment.Center),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            if (game.isOver) {
                GameOver(game, onNewGame)
            } else if (pending != null) {
                ChooseTarget(pending)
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
 * (number cards first, then bonus cards, then action cards).
 * The current player gets a light background in their colour,
 * players that can be picked as a target get a stronger one.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun PlayerPanel(
    player: Player,
    icon: PlayerIcon,
    isCurrent: Boolean,
    isTarget: Boolean,
    modifier: Modifier,
) {
    val background = when {
        isTarget -> icon.color.copy(alpha = 0.35f)
        isCurrent -> icon.color.copy(alpha = 0.15f)
        else -> Color.Transparent
    }

    Surface(
        shape = RoundedCornerShape(12.dp),
        color = background,
        modifier = modifier
            .size(PANEL_WIDTH, PANEL_HEIGHT)
            // Greyed out once the player is out of the round (stayed, frozen or busted)
            .alpha(if (player.status == Status.ACTIVE) 1f else 0.5f),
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
                // Freeze and Flip Three are hidden once played: only show a Second Chance being held
                for (action in player.actions.filter { it == Action.SECOND_CHANCE }) {
                    ActionCard(action, HAND_CARD_WIDTH)
                }
            }
        }
    }
}

/** Shown instead of the deck while an action card waits for a target. */
@Composable
private fun ChooseTarget(pending: PendingAction) {
    val icon = playerIcon(pending.chooser)

    ActionCard(pending.action, DECK_CARD_WIDTH)
    Row(verticalAlignment = Alignment.CenterVertically) {
        PlayerIconView(icon, size = 16.dp)
        Spacer(Modifier.width(6.dp))
        Text(icon.label, color = icon.color, fontWeight = FontWeight.Bold)
        Text(", choose a player")
    }
    Text("(click a highlighted player)", color = Color.Gray)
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
