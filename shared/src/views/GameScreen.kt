package views

import core.*
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.PointerIcon
import androidx.compose.ui.input.pointer.pointerHoverIcon
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import kotlin.math.cos
import kotlin.math.sin

private val PANEL_WIDTH = 300.dp
private val PANEL_HEIGHT = 170.dp
private val HAND_CARD_WIDTH = 30.dp
private val DECK_CARD_WIDTH = 100.dp

/**
 * Where the flying card lands, below the centre of a player panel (roughly).
 * ≈ 22dp from the panel centre to the middle of the hand
 * + ≈ 10dp because the deck sits a bit above the centre of the table.
 */
private val HAND_OFFSET_Y = 32.dp

/** Steps of drawing a card from the deck. */
private enum class DrawStep {
    NONE,   // nothing happening
    REVEAL, // top card flipping face up on the deck
    FLY,    // card moving to the player's hand
}

/**
 * The table: the deck in the middle with the Stay button under it,
 * and the players sitting around it.
 *
 * Clicking the deck draws a card for the current player.
 */
@Composable
fun GameScreen(game: FlipSeven, onGameChange: (FlipSeven) -> Unit) {
    // Where the card being drawn is in its animation
    var drawStep by remember { mutableStateOf(DrawStep.NONE) }

    // Player a Freeze / Flip Three card is flying to, once chosen (null otherwise)
    var actionTarget by remember { mutableStateOf<Int?>(null) }

    // Player a Flip Three is being played on, while its 3 cards are animated (null otherwise)
    var flipThreeTarget by remember { mutableStateOf<Int?>(null) }

    BoxWithConstraints(Modifier.fillMaxSize().padding(16.dp)) {
        // Players sit on an ellipse that fits in the window.
        val radiusX = (maxWidth - PANEL_WIDTH) / 2
        val radiusY = (maxHeight - PANEL_HEIGHT) / 2

        /** Position of player [index]'s panel, from the centre of the table. */
        fun seat(index: Int): DpOffset {
            // First player at the bottom, the others clockwise around the table.
            val angle = Math.toRadians(90.0 + index * 360.0 / game.players.size)
            return DpOffset(radiusX * cos(angle).toFloat(), radiusY * sin(angle).toFloat())
        }

        // While an action card waits for a target, the player who drew it is the one playing.
        val pending = game.pendingAction
        val activePlayer = pending?.chooser ?: game.turn
        val targets = game.targets()

        game.players.forEachIndexed { index, player ->
            val isTarget = index in targets
            val canPick = isTarget && actionTarget == null && flipThreeTarget == null
            PlayerPanel(
                player = player,
                icon = playerIcon(index),
                isCurrent = !game.roundOver && index == activePlayer,
                isTarget = isTarget,
                modifier = Modifier
                    .align(Alignment.Center)
                    .offset(seat(index).x, seat(index).y)
                    // Hand cursor over the players that can be picked
                    .pointerHoverIcon(if (canPick) PointerIcon.Hand else PointerIcon.Default)
                    // The action card first flies to the chosen player (see ChooseTarget)
                    .clickable(enabled = canPick) {
                        actionTarget = index
                    },
            )
        }

        Column(
            modifier = Modifier.align(Alignment.Center),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            val target = flipThreeTarget
            if (game.roundOver) {
                RoundOver(game)
            } else if (pending != null && target != null) {
                FlipThreeCards(
                    cards = game.deck.take(3),
                    to = DpOffset(seat(target).x, seat(target).y + HAND_OFFSET_Y),
                    fromWidth = DECK_CARD_WIDTH,
                    toWidth = HAND_CARD_WIDTH,
                    onDone = {
                        onGameChange(game.chooseTarget(target))
                        flipThreeTarget = null
                    },
                )
            } else if (pending != null) {
                val flyTarget = actionTarget
                ChooseTarget(
                    pending = pending,
                    // The card sits a bit higher than the deck, so it has a bit further to go
                    flyTo = flyTarget?.let { DpOffset(seat(it).x, seat(it).y + HAND_OFFSET_Y + 18.dp) },
                    onFlown = {
                        if (pending.action == Action.FLIP_THREE) {
                            flipThreeTarget = flyTarget // animate the 3 cards, then play it
                        } else {
                            onGameChange(game.chooseTarget(flyTarget!!))
                        }
                        actionTarget = null
                    },
                )
            } else {
                Text("Round ${game.round} / ${game.totalRounds}", fontWeight = FontWeight.Bold)

                // Gives the drawn card to the player
                fun finishDraw() {
                    onGameChange(game.hit())
                    drawStep = DrawStep.NONE
                }

                // The deck grows a little while the mouse is over it (only when a card can be drawn)
                val deckHover = remember { MutableInteractionSource() }
                val isDeckHovered by deckHover.collectIsHoveredAsState()
                val deckScale by animateFloatAsState(
                    targetValue = if (isDeckHovered && drawStep == DrawStep.NONE) 1.05f else 1f,
                    animationSpec = tween(durationMillis = 150),
                )

                // The deck. Clicking it: the top card flips, flies to the player's hand, then is added.
                // Clicking again during the animation skips it.
                Box(
                    Modifier
                        .graphicsLayer {
                            scaleX = deckScale
                            scaleY = deckScale
                        }
                        .hoverable(deckHover)
                        .pointerHoverIcon(PointerIcon.Hand) // hand cursor: the deck can be clicked
                        .clickable {
                            if (drawStep == DrawStep.NONE) drawStep = DrawStep.REVEAL else finishDraw()
                        }
                ) {
                    BackCard(DECK_CARD_WIDTH) // rest of the deck, under the drawn card

                    // Leaving the screen cancels their timers, so a skip can't draw twice
                    when (drawStep) {
                        DrawStep.NONE -> {}
                        DrawStep.REVEAL -> RevealedCard(
                            card = game.deck.first(),
                            width = DECK_CARD_WIDTH,
                            onDone = {
                                val card = game.deck.first()
                                // Freeze / Flip Three don't go to the hand: the player picks a target right away
                                if (card == Action.FREEZE || card == Action.FLIP_THREE) {
                                    finishDraw()
                                } else {
                                    drawStep = DrawStep.FLY
                                }
                            },
                        )
                        DrawStep.FLY -> FlyingCard(
                            card = game.deck.first(),
                            // The hand is a bit below the panel's centre
                            to = DpOffset(seat(game.turn).x, seat(game.turn).y + HAND_OFFSET_Y),
                            fromWidth = DECK_CARD_WIDTH,
                            toWidth = HAND_CARD_WIDTH,
                            onDone = { finishDraw() },
                        )
                    }
                }

                Button(enabled = drawStep == DrawStep.NONE, onClick = { onGameChange(game.stay()) }) {
                    Text("Stay")
                }
            }
        }

        // End of round: a click anywhere goes to the next round (or to the results)
        if (game.roundOver) {
            Box(Modifier.matchParentSize().clickable { onGameChange(game.nextRound()) })
        }
    }
}

/** Shown instead of the deck once the round is finished, until the players click. */
@Composable
private fun RoundOver(game: FlipSeven) {
    Text("Round ${game.round} / ${game.totalRounds} over", fontWeight = FontWeight.Bold)
    Text(
        if (game.round == game.totalRounds) "Click to see the results" else "Click to continue",
        color = Color.Gray,
    )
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

    // True while the player's Second Chance is breaking (it was just used to cancel a duplicate)
    var secondChanceBreaking by remember { mutableStateOf(false) }
    var hadSecondChance by remember { mutableStateOf(player.hasSecondChance) }
    LaunchedEffect(player.hasSecondChance) {
        // Lost it while still having cards = used it (at the end of a round the hand is empty)
        if (hadSecondChance && !player.hasSecondChance && player.cards.isNotEmpty()) {
            secondChanceBreaking = true
        }
        hadSecondChance = player.hasSecondChance
    }

    // Greyed out once the player is out of the round (stayed, frozen or busted).
    // Applied to each part separately so the red bust cross stays bright.
    val fade = Modifier.alpha(if (player.status == Status.ACTIVE) 1f else 0.5f)

    Surface(
        shape = RoundedCornerShape(12.dp),
        color = background,
        modifier = modifier.size(PANEL_WIDTH, PANEL_HEIGHT),
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Box(fade) {
                PlayerIconView(icon, size = 24.dp)
            }

            Text(player.name, color = icon.color, fontWeight = FontWeight.Bold, modifier = fade)

            // "{points this round} + {total} pts", this round's points greyed out
            Row(fade) {
                Text("${player.roundPoints} + ", color = Color.Gray)
                Text("${player.points} pts", fontWeight = FontWeight.Bold)
            }

            // The hand, with a red cross drawn over it when the player busts
            Box {
                FlowRow(
                    modifier = fade,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    for (card in player.cards.sortedBy { it.ordinal }) {
                        NumberCard(card, HAND_CARD_WIDTH)
                    }
                    if (player.bonuses.size + player.actions.size > 0) Spacer(Modifier.width(8.dp))
                    for (bonus in player.bonuses.sortedBy { it.ordinal }) {
                        BonusCard(bonus.label, HAND_CARD_WIDTH)
                    }
                    // Freeze and Flip Three are hidden once played: only show a Second Chance being held
                    for (action in player.actions.filter { it == Action.SECOND_CHANCE }) {
                        ActionCard(action, HAND_CARD_WIDTH)
                    }
                    if (secondChanceBreaking) {
                        BreakingCard(width = HAND_CARD_WIDTH, onDone = { secondChanceBreaking = false }) {
                            ActionCard(Action.SECOND_CHANCE, HAND_CARD_WIDTH)
                        }
                    }
                }
                BustCross(busted = player.status == Status.BUSTED, modifier = Modifier.matchParentSize())
            }
        }
    }
}

/**
 * Red cross drawn over a busted player's hand.
 * When [busted] becomes true the cross draws itself: first line, then the second one.
 */
@Composable
private fun BustCross(busted: Boolean, modifier: Modifier) {
    // Goes from 0 (nothing drawn) to 1 (full cross). Disappears at once for the next round.
    val progress by animateFloatAsState(
        targetValue = if (busted) 1f else 0f,
        animationSpec = if (busted) tween(durationMillis = 500) else snap(),
    )

    Canvas(modifier) {
        val stroke = 4.dp.toPx()
        val first = (progress * 2).coerceIn(0f, 1f)        // first half of the animation
        val second = (progress * 2 - 1).coerceIn(0f, 1f)   // second half

        if (first > 0f) {
            // Top-left to bottom-right
            drawLine(
                color = Color.Red,
                start = Offset(0f, 0f),
                end = Offset(size.width * first, size.height * first),
                strokeWidth = stroke,
                cap = StrokeCap.Round,
            )
        }
        if (second > 0f) {
            // Top-right to bottom-left
            drawLine(
                color = Color.Red,
                start = Offset(size.width, 0f),
                end = Offset(size.width * (1 - second), size.height * second),
                strokeWidth = stroke,
                cap = StrokeCap.Round,
            )
        }
    }
}

/**
 * Shown instead of the deck while an action card waits for a target.
 * Once a target is chosen ([flyTo] is set), the card flies to their hand, then calls [onFlown].
 */
@Composable
private fun ChooseTarget(pending: PendingAction, flyTo: DpOffset?, onFlown: () -> Unit) {
    val icon = playerIcon(pending.chooser)

    if (flyTo == null) {
        ActionCard(pending.action, DECK_CARD_WIDTH)
    } else {
        // Target chosen: the card flies to their hand
        FlyingCard(
            card = pending.action,
            to = flyTo,
            fromWidth = DECK_CARD_WIDTH,
            toWidth = HAND_CARD_WIDTH,
            onDone = onFlown,
        )
    }
    Row(verticalAlignment = Alignment.CenterVertically) {
        PlayerIconView(icon, size = 16.dp)
        Spacer(Modifier.width(6.dp))
        Text(icon.label, color = icon.color, fontWeight = FontWeight.Bold)
        Text(", choose a player")
    }
    Text("(click a highlighted player)", color = Color.Gray)
}
