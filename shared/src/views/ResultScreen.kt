package views

import core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp

// Column widths of the score table
private val RANK_WIDTH = 32.dp
private val PLAYER_WIDTH = 140.dp
private val ROUND_WIDTH = 48.dp
private val TOTAL_WIDTH = 64.dp
private val ROW_PADDING = 12.dp

/** End of the game: victory label with the winner(s), then the score table. */
@Composable
fun ResultScreen(game: FlipSeven, onNewGame: () -> Unit) {
    val bestScore = game.players.maxOf { it.points }

    // Player indices sorted by score, best first
    val ranking = game.players.indices.sortedByDescending { game.players[it].points }

    // Everyone with the best score wins (there can be a tie)
    val winners = ranking.filter { game.players[it].points == bestScore }

    Box(Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier.fillMaxSize().padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(24.dp, Alignment.CenterVertically),
        ) {
            VictoryLabel(game, winners)

            ScoreTable(game, ranking)

            Button(onClick = onNewGame) {
                Text("New game")
            }
        }

        // On top of everything, in the players' colours
        Confetti(
            colors = game.players.indices.map { playerIcon(it).color },
            modifier = Modifier.matchParentSize(),
        )
    }
}

/** "Victory!" with the winner's shape and name in their colour. */
@Composable
private fun VictoryLabel(game: FlipSeven, winners: List<Int>) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(
            text = if (winners.size > 1) "Draw!" else "Victory!",
            style = MaterialTheme.typography.displayMedium,
            fontWeight = FontWeight.Black,
        )

        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            for (index in winners) {
                val icon = playerIcon(index)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    PlayerIconView(icon, size = 32.dp)
                    Spacer(Modifier.width(8.dp))
                    Text(
                        game.players[index].name,
                        color = icon.color,
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }
        }
    }
}

/**
 * One row per player, best score first: rank, player, the score of each round, then the total.
 * Winners get a light background in their colour.
 */
@Composable
private fun ScoreTable(game: FlipSeven, ranking: List<Int>) {
    val bestScore = game.players.maxOf { it.points }
    val roundCount = game.totalRounds

    // Every row has the same fixed column widths, so the columns line up
    val tableWidth = RANK_WIDTH + PLAYER_WIDTH + ROUND_WIDTH * roundCount + TOTAL_WIDTH + ROW_PADDING * 2

    Column(Modifier.width(tableWidth)) {
        // Header
        Row(Modifier.padding(horizontal = ROW_PADDING, vertical = 8.dp)) {
            Text("#", color = Color.Gray, modifier = Modifier.width(RANK_WIDTH))
            Text("Player", color = Color.Gray, modifier = Modifier.width(PLAYER_WIDTH))
            for (round in 1..roundCount) {
                Text("R$round", color = Color.Gray, textAlign = TextAlign.End, modifier = Modifier.width(ROUND_WIDTH))
            }
            Text("Total", color = Color.Gray, textAlign = TextAlign.End, modifier = Modifier.width(TOTAL_WIDTH))
        }
        HorizontalDivider()

        for (index in ranking) {
            val player = game.players[index]
            val icon = playerIcon(index)

            // Same score = same rank (1 + number of players with more points)
            val rank = 1 + game.players.count { it.points > player.points }
            val isWinner = player.points == bestScore

            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        if (isWinner) icon.color.copy(alpha = 0.15f) else Color.Transparent,
                        RoundedCornerShape(8.dp),
                    )
                    .padding(horizontal = ROW_PADDING, vertical = 10.dp),
            ) {
                Text("$rank", fontWeight = FontWeight.Bold, modifier = Modifier.width(RANK_WIDTH))

                Row(Modifier.width(PLAYER_WIDTH), verticalAlignment = Alignment.CenterVertically) {
                    PlayerIconView(icon, size = 20.dp)
                    Spacer(Modifier.width(8.dp))
                    Text(player.name, color = icon.color, fontWeight = FontWeight.Bold)
                }

                for (score in player.roundScores) {
                    Text(
                        "$score",
                        // 0 (busted or stayed with nothing) is greyed out
                        color = if (score == 0) Color.Gray else Color.Unspecified,
                        textAlign = TextAlign.End,
                        modifier = Modifier.width(ROUND_WIDTH),
                    )
                }

                Text(
                    "${player.points}",
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.End,
                    modifier = Modifier.width(TOTAL_WIDTH),
                )
            }
        }
    }
}
