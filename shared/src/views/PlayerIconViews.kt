package views

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.math.cos
import kotlin.math.sin

/** What identifies a player: a shape name and a colour (flat UI palette). One per player, in turn order. */
enum class PlayerIcon(val label: String, val color: Color) {
    CIRCLE("Circle", Color(0xFFE74C3C)), // alizarin
    SQUARE("Square", Color(0xFF3498DB)), // peter river
    TRIANGLE("Triangle", Color(0xFF2ECC71)), // emerald
    DIAMOND("Diamond", Color(0xFFE67E22)), // carrot
    HEXAGON("Hexagon", Color(0xFF9B59B6)), // amethyst
    STAR("Star", Color(0xFF1ABC9C)), // turquoise
}

/** Icon of the player at [index] (0 = first player). */
fun playerIcon(index: Int): PlayerIcon = PlayerIcon.entries[index]

/** Draws the player's shape filled with their colour. */
@Composable
fun PlayerIconView(icon: PlayerIcon, size: Dp = 24.dp) {
    Canvas(Modifier.size(size)) {
        when (icon) {
            PlayerIcon.CIRCLE -> drawCircle(icon.color)
            PlayerIcon.SQUARE -> drawRect(icon.color)
            PlayerIcon.TRIANGLE -> drawTriangle(icon.color)
            PlayerIcon.DIAMOND -> drawDiamond(icon.color)
            PlayerIcon.HEXAGON -> drawHexagon(icon.color)
            PlayerIcon.STAR -> drawStar(icon.color)
        }
    }
}

// In the functions below, `size.width` and `size.height` are the icon size,
// and `center` is the middle of the icon.

private fun DrawScope.drawTriangle(color: Color) {
    val w = size.width
    val h = size.height
    drawShape(color, listOf(Offset(w / 2, 0f), Offset(w, h), Offset(0f, h)))
}

private fun DrawScope.drawDiamond(color: Color) {
    val w = size.width
    val h = size.height
    drawShape(color, listOf(Offset(w / 2, 0f), Offset(w, h / 2), Offset(w / 2, h), Offset(0f, h / 2)))
}

private fun DrawScope.drawHexagon(color: Color) {
    val w = size.width
    val h = size.height
    drawShape(
        color,
        listOf(
            Offset(w / 4, 0f), Offset(w * 3 / 4, 0f), Offset(w, h / 2),
            Offset(w * 3 / 4, h), Offset(w / 4, h), Offset(0f, h / 2),
        ),
    )
}

/** 5-pointed star: alternates between an outer point and an inner point, going around the centre. */
private fun DrawScope.drawStar(color: Color) {
    val outerRadius = size.minDimension / 2
    val innerRadius = outerRadius * 0.4f
    val points = List(10) { i ->
        val radius = if (i % 2 == 0) outerRadius else innerRadius
        val angle = Math.toRadians(-90.0 + i * 36.0) // start at the top, 36° between points
        Offset(center.x + radius * cos(angle).toFloat(), center.y + radius * sin(angle).toFloat())
    }
    drawShape(color, points)
}

/** Fills the shape made by joining [corners] in order. */
private fun DrawScope.drawShape(color: Color, corners: List<Offset>) {
    val path = Path()
    path.moveTo(corners[0].x, corners[0].y)
    for (corner in corners.drop(1)) {
        path.lineTo(corner.x, corner.y)
    }
    path.close()
    drawPath(path, color)
}
