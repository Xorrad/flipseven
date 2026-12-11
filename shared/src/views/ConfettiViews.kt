package views

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.rotate
import kotlin.math.sin
import kotlin.random.Random

private const val CONFETTI_COUNT = 150

/** One piece of confetti. Positions are fractions of the screen, times are in seconds. */
private class Confetto(
    val startX: Float,       // where it starts, 0 = left edge, 1 = right edge
    val delay: Float,        // when it starts falling
    val fallSpeed: Float,    // screen heights per second
    val swayWidth: Float,    // how far it swings left and right (in px)
    val swaySpeed: Float,    // how fast it swings
    val spinSpeed: Float,    // turns per second
    val width: Float,
    val height: Float,
    val color: Color,
)

/**
 * Confetti falling once from the top of the screen.
 * Draws on top of the screen without catching clicks.
 */
@Composable
fun Confetti(colors: List<Color>, modifier: Modifier = Modifier) {
    val pieces = remember {
        List(CONFETTI_COUNT) {
            Confetto(
                startX = Random.nextFloat(),
                delay = Random.nextFloat() * 1.5f,
                fallSpeed = 0.25f + Random.nextFloat() * 0.25f,
                swayWidth = 10f + Random.nextFloat() * 30f,
                swaySpeed = 2f + Random.nextFloat() * 3f,
                spinSpeed = 0.5f + Random.nextFloat() * 1.5f,
                width = 6f + Random.nextFloat() * 6f,
                height = 10f + Random.nextFloat() * 8f,
                color = colors.random(),
            )
        }
    }

    // Seconds since the confetti started, updated every frame
    var time by remember { mutableStateOf(0f) }

    LaunchedEffect(Unit) {
        val start = withFrameNanos { it }
        // The slowest piece takes about 6s to fall through the screen: stop after that
        while (time < 6f) {
            withFrameNanos { now -> time = (now - start) / 1_000_000_000f }
        }
    }

    Canvas(modifier) {
        for (piece in pieces) {
            val t = time - piece.delay
            if (t < 0f) continue // not started yet

            // Falls straight down from just above the screen, swinging left and right
            val y = -piece.height + t * piece.fallSpeed * size.height
            val x = piece.startX * size.width + sin(t * piece.swaySpeed) * piece.swayWidth
            if (y > size.height + piece.height) continue // already fallen out of the screen

            rotate(degrees = t * piece.spinSpeed * 360f, pivot = Offset(x, y)) {
                drawRect(
                    color = piece.color,
                    topLeft = Offset(x - piece.width / 2, y - piece.height / 2),
                    size = Size(piece.width, piece.height),
                )
            }
        }
    }
}
