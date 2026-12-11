package views

import core.*
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlin.math.sin
import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds

// Every size on a card is a fraction of the card width,
// so the same card can be drawn small (in a hand) or big (in the gallery).

/** Card height divided by card width. */
const val CARD_RATIO = 1.4f

val inkColor = Color(43, 36, 32)
val paperColor = Color(240, 227, 193)
val paperLightColor = Color(255, 246, 219)
val backColor = Color(46, 42, 58)
val bonusColor = Color(251, 185, 84)
val bonusTextColor = Color(233, 78, 78)
val freezeColor = Color(116, 201, 223)
val flipThreeColor = Color(244, 236, 43)
val secondChanceColor = Color(239, 99, 78)

fun Card.color(): Color = when (this) {
    Card.ZERO -> Color(231, 37, 125)
    Card.ONE -> Color(196, 179, 155)
    Card.TWO -> Color(218, 231, 28)
    Card.THREE -> Color(233, 78, 108)
    Card.FOUR -> Color(77, 192, 189)
    Card.FIVE -> Color(57, 178, 78)
    Card.SIX -> Color(196, 78, 157)
    Card.SEVEN -> Color(218, 130, 128)
    Card.EIGHT -> Color(181, 212, 133)
    Card.NINE -> Color(244, 145, 42)
    Card.TEN -> Color(236, 32, 42)
    Card.ELEVEN -> Color(128, 167, 206)
    Card.TWELVE -> Color(153, 135, 118)
}

/** Number card: big coloured number with its name written underneath. */
@Composable
fun NumberCard(card: Card, width: Dp = 120.dp) {
    val numberSize = if (card.value >= 10) width.value * 0.5f else width.value * 0.64f

    CardBox(width, paperColor) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            // ColorBand(card.color(), width)

            Box(
                modifier = Modifier.fillMaxWidth().weight(1f),
                contentAlignment = Alignment.Center,
            ) {
                OutlinedText(card.value.toString(), numberSize, card.color())
            }

            /* Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(paperLightColor)
                    .border(width * 0.008f, inkColor.copy(alpha = 0.3f))
                    .padding(vertical = width * 0.02f),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = card.name,
                    color = inkColor,
                    fontSize = (width.value * 0.09f).sp,
                    // Without this the default line height (24sp) makes the label huge on small cards
                    lineHeight = (width.value * 0.09f).sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                )
            } */

            // Spacer(Modifier.height(width * 0.03f))
            // ColorBand(card.color(), width)
        }
    }
}

/** Modifier card, e.g. "+4" or "×2". */
@Composable
fun BonusCard(text: String, width: Dp = 120.dp) {
    CardBox(width, bonusColor) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            OutlinedText(text, width.value * 0.4f, bonusTextColor)
        }
    }
}

/** Action card, e.g. "FREEZE". */
@Composable
fun ActionCard(title: String, color: Color, width: Dp = 120.dp) {
    CardBox(width, color) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(inkColor, RoundedCornerShape(width * 0.02f))
                    .padding(vertical = width * 0.04f),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = title,
                    color = color,
                    fontSize = (width.value * 0.17f).sp,
                    fontWeight = FontWeight.Black,
                    textAlign = TextAlign.Center,
                    lineHeight = (width.value * 0.18f).sp,
                )
            }
        }
    }
}

/** Action card from the game model. */
@Composable
fun ActionCard(action: Action, width: Dp = 120.dp) {
    when (action) {
        Action.FREEZE -> ActionCard("FREEZE", freezeColor, width)
        Action.FLIP_THREE -> ActionCard("FLIP\nTHREE", flipThreeColor, width)
        Action.SECOND_CHANCE -> ActionCard("SECOND\nCHANCE", secondChanceColor, width)
    }
}

/** Front of any card from the deck (number, bonus or action). */
@Composable
fun DeckCardFront(card: DeckCard, width: Dp = 120.dp) {
    when (card) {
        is Card -> NumberCard(card, width)
        is Bonus -> BonusCard(card.label, width)
        is Action -> ActionCard(card, width)
    }
}

/** Back of every card. */
@Composable
fun BackCard(width: Dp = 120.dp) {
    CardBox(width, backColor) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Box(
                modifier = Modifier
                    .size(width * 0.5f)
                    .background(paperLightColor, CircleShape)
                    .border(width * 0.015f, inkColor, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                OutlinedText("7", width.value * 0.34f, Card.SEVEN.color())
            }
        }
    }
}

/**
 * Shows [front] or the card back. Clicking the card turns it over.
 */
@Composable
fun FlippableCard(width: Dp = 120.dp, front: @Composable () -> Unit) {
    var faceUp by remember { mutableStateOf(true) }

    Box(Modifier.clickable { faceUp = !faceUp }) {
        FlippableCard(faceUp, width, front)
    }
}

/**
 * Shows [front] when [faceUp] is true, the card back otherwise.
 * Changing [faceUp] turns the card over with a 3D rotation around its vertical axis.
 */
@Composable
fun FlippableCard(faceUp: Boolean, width: Dp = 120.dp, front: @Composable () -> Unit) {
    // 0° = front facing us, 180° = back facing us
    val rotation by animateFloatAsState(
        targetValue = if (faceUp) 0f else 180f,
        animationSpec = tween(durationMillis = 600, easing = FastOutSlowInEasing),
    )

    // The card comes a bit closer (bigger) halfway through the flip, when it is edge-on
    val lift = 1f + 0.1f * sin(Math.toRadians(rotation.toDouble())).toFloat()

    Box(
        Modifier.graphicsLayer {
            rotationY = rotation
            scaleX = lift
            scaleY = lift
            // Camera further away = softer perspective (default looks too stretched)
            cameraDistance = 12f * density
        }
    ) {
        if (rotation < 90f) {
            front()
        } else {
            // Past 90° we see the other side. It would be drawn mirrored,
            // so turn it another 180° to show it the right way round.
            Box(Modifier.graphicsLayer { rotationY = 180f }) {
                BackCard(width)
            }
        }
    }
}

/**
 * The top card of the deck turning face up.
 * Starts face down, waits [startDelay], flips, stays visible a moment, then calls [onDone].
 */
@Composable
fun RevealedCard(card: DeckCard, width: Dp, startDelay: Duration = Duration.ZERO, onDone: () -> Unit) {
    var faceUp by remember { mutableStateOf(false) }

    FlippableCard(faceUp, width) {
        DeckCardFront(card, width)
    }

    // Runs once, when the card appears
    LaunchedEffect(Unit) {
        delay(startDelay)
        faceUp = true   // starts the flip animation (600 ms)
        delay(800.milliseconds)     // flip + time to see the card
        onDone()
    }
}

/**
 * A face-up card moving by [to] from where it is drawn,
 * shrinking from [fromWidth] to [toWidth] on the way, then calls [onDone].
 */
@Composable
fun FlyingCard(card: DeckCard, to: DpOffset, fromWidth: Dp, toWidth: Dp, onDone: () -> Unit) =
    FlyingCards(listOf(card), to, fromWidth, toWidth, onDone)

/**
 * Face-up cards side by side, moving together by [to],
 * shrinking from [fromWidth] to [toWidth] on the way, then calls [onDone].
 */
@Composable
fun FlyingCards(cards: List<DeckCard>, to: DpOffset, fromWidth: Dp, toWidth: Dp, onDone: () -> Unit) {
    // 0 = at the start, 1 = arrived
    val progress = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        progress.animateTo(1f, tween(durationMillis = 500, easing = FastOutSlowInEasing))
        onDone()
    }

    val p = progress.value
    val scale = 1f + (toWidth / fromWidth - 1f) * p // from start size to end size

    Box(
        Modifier
            .offset(to.x * p, to.y * p)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
    ) {
        // The whole row is scaled as one block, so the cards stay side by side
        Row(horizontalArrangement = Arrangement.spacedBy(fromWidth * 0.1f)) {
            for (card in cards) {
                DeckCardFront(card, fromWidth)
            }
        }
    }
}

/**
 * Flip Three: the next [cards] are revealed side by side, one after the other,
 * then fly together by [to] (to the target's hand), then calls [onDone].
 * Clicking skips the animation.
 */
@Composable
fun FlipThreeCards(cards: List<DeckCard>, to: DpOffset, fromWidth: Dp, toWidth: Dp, onDone: () -> Unit) {
    var flying by remember { mutableStateOf(false) }

    Box(Modifier.clickable { onDone() }) {
        if (!flying) {
            Row(horizontalArrangement = Arrangement.spacedBy(fromWidth * 0.1f)) {
                cards.forEachIndexed { i, card ->
                    RevealedCard(
                        card = card,
                        width = fromWidth,
                        startDelay = 300.milliseconds * i, // flip one after the other
                        // The last card to flip starts the flight
                        onDone = { if (i == cards.lastIndex) flying = true },
                    )
                }
            }
        } else {
            FlyingCards(cards, to, fromWidth, toWidth, onDone)
        }
    }

    // Nothing left in the deck: nothing to show
    if (cards.isEmpty()) {
        LaunchedEffect(Unit) { onDone() }
    }
}

/**
 * A card breaking in two: the halves tilt apart, fall and fade out, then calls [onDone].
 * Used when a Second Chance is spent.
 */
@Composable
fun BreakingCard(width: Dp, onDone: () -> Unit, card: @Composable () -> Unit) {
    // 0 = whole card, 1 = halves gone
    val progress = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        progress.animateTo(1f, tween(durationMillis = 800, easing = FastOutSlowInEasing))
        onDone()
    }

    val p = progress.value

    Box {
        // Left half: tilts left and falls
        Box(
            Modifier
                .graphicsLayer {
                    rotationZ = -30f * p
                    translationX = -width.toPx() * 0.4f * p
                    translationY = width.toPx() * 0.8f * p
                    alpha = 1f - p
                }
                // Only draw the left half of the card
                .drawWithContent { clipRect(right = size.width / 2) { this@drawWithContent.drawContent() } }
        ) {
            card()
        }

        // Right half: tilts right and falls
        Box(
            Modifier
                .graphicsLayer {
                    rotationZ = 30f * p
                    translationX = width.toPx() * 0.4f * p
                    translationY = width.toPx() * 0.8f * p
                    alpha = 1f - p
                }
                // Only draw the right half of the card
                .drawWithContent { clipRect(left = size.width / 2) { this@drawWithContent.drawContent() } }
        ) {
            card()
        }
    }
}

/** The card shape: rounded rectangle with a dark border and an inner frame. */
@Composable
private fun CardBox(width: Dp, background: Color, content: @Composable () -> Unit) {
    val height = width * CARD_RATIO
    val shape = RoundedCornerShape(width * 0.06f)

    Box(
        modifier = Modifier
            .size(width, height)
            .background(background, shape)
            .border(width * 0.012f, inkColor, shape)
            .padding(width * 0.04f)
            .border(width * 0.008f, inkColor.copy(alpha = 0.35f), RoundedCornerShape(width * 0.03f))
            .padding(width * 0.03f)
    ) {
        content()
    }
}

/** Thin coloured stripe at the top and bottom of number cards. */
@Composable
private fun ColorBand(color: Color, width: Dp) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(width * 0.04f)
            .background(color, RoundedCornerShape(50))
            .border(width * 0.008f, inkColor, RoundedCornerShape(50))
    )
}

/**
 * Big text with a dark outline.
 * Drawn twice on top of each other: first the outline only, then the coloured letters.
 */
@Composable
private fun OutlinedText(text: String, size: Float, color: Color) {
    val style = TextStyle(
        fontSize = size.sp,
        lineHeight = size.sp,
        fontWeight = FontWeight.Black,
    )
    Box(contentAlignment = Alignment.Center) {
        Text(text, style = style.copy(drawStyle = Stroke(width = size * 0.1f)), color = inkColor)
        Text(text, style = style, color = color)
    }
}
