package com.example.snakeladder

import androidx.compose.animation.core.animateIntOffsetAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.min

private val GRID = 10

@Composable
fun BoardView(state: GameState, modifier: Modifier = Modifier) {
    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(1f)
            .border(2.dp, Color(0xFF3E2723)),
    ) {
        val boardSizePx = with(androidx.compose.ui.platform.LocalDensity.current) { minOf(maxWidth, maxHeight).toPx() }
        val cellPx = boardSizePx / GRID

        Canvas(modifier = Modifier.fillMaxWidth().aspectRatio(1f)) {
            drawBoard(cellPx)
            drawLadders(cellPx)
            drawSnakes(cellPx)
        }

        state.players.forEach { player ->
            PlayerToken(player = player, cellPx = cellPx, playerIndex = player.id, totalPlayers = state.players.size)
        }
    }
}

private fun DrawScope.drawBoard(cellPx: Float) {
    for (cell in 1..BOARD_SIZE) {
        val (col, row) = cellToGridCoordinate(cell)
        val x = col * cellPx
        val y = (GRID - 1 - row) * cellPx
        val isEven = (col + row) % 2 == 0
        drawRect(
            color = if (isEven) Color(0xFFFFF3E0) else Color(0xFFFFE0B2),
            topLeft = Offset(x, y),
            size = androidx.compose.ui.geometry.Size(cellPx, cellPx),
        )
        drawRect(
            color = Color(0xFFD7CCC8),
            topLeft = Offset(x, y),
            size = androidx.compose.ui.geometry.Size(cellPx, cellPx),
            style = androidx.compose.ui.graphics.drawscope.Stroke(width = 1f),
        )
        drawContext.canvas.nativeCanvas.drawText(
            cell.toString(),
            x + 4.dp.toPx(),
            y + 14.dp.toPx(),
            android.graphics.Paint().apply {
                textSize = with(this@drawBoard) { 9.sp.toPx() }
                color = android.graphics.Color.DKGRAY
            },
        )
    }
}

private fun DrawScope.cellCenter(cell: Int, cellPx: Float): Offset {
    val (col, row) = cellToGridCoordinate(cell)
    val x = col * cellPx + cellPx / 2
    val y = (GRID - 1 - row) * cellPx + cellPx / 2
    return Offset(x, y)
}

private fun DrawScope.drawLadders(cellPx: Float) {
    LADDERS.forEach { (start, end) ->
        val from = cellCenter(start, cellPx)
        val to = cellCenter(end, cellPx)
        val dx = to.x - from.x
        val dy = to.y - from.y
        val len = kotlin.math.sqrt(dx * dx + dy * dy)
        val perpX = -dy / len * cellPx * 0.12f
        val perpY = dx / len * cellPx * 0.12f

        val rail1Start = Offset(from.x + perpX, from.y + perpY)
        val rail1End = Offset(to.x + perpX, to.y + perpY)
        val rail2Start = Offset(from.x - perpX, from.y - perpY)
        val rail2End = Offset(to.x - perpX, to.y - perpY)

        drawLine(Color(0xFF6D4C41), rail1Start, rail1End, strokeWidth = 4f)
        drawLine(Color(0xFF6D4C41), rail2Start, rail2End, strokeWidth = 4f)

        val rungCount = 6
        for (i in 1 until rungCount) {
            val t = i / rungCount.toFloat()
            val p1 = Offset(
                rail1Start.x + (rail1End.x - rail1Start.x) * t,
                rail1Start.y + (rail1End.y - rail1Start.y) * t,
            )
            val p2 = Offset(
                rail2Start.x + (rail2End.x - rail2Start.x) * t,
                rail2Start.y + (rail2End.y - rail2Start.y) * t,
            )
            drawLine(Color(0xFF8D6E63), p1, p2, strokeWidth = 3f)
        }
    }
}

private fun DrawScope.drawSnakes(cellPx: Float) {
    SNAKES.forEach { (head, tail) ->
        val from = cellCenter(head, cellPx)
        val to = cellCenter(tail, cellPx)
        drawLine(Color(0xFF2E7D32), from, to, strokeWidth = 6f)
        drawCircle(Color(0xFF1B5E20), radius = cellPx * 0.18f, center = from)
    }
}

@Composable
private fun PlayerToken(player: Player, cellPx: Float, playerIndex: Int, totalPlayers: Int) {
    val density = androidx.compose.ui.platform.LocalDensity.current
    val tokenSizePx = with(density) { 20.dp.toPx() }

    val displayCell = if (player.position == 0) 1 else player.position
    val (col, row) = cellToGridCoordinate(displayCell)

    // Spread tokens toward the four quadrants of the cell so stacked players stay distinguishable.
    val quadrant = cellPx * 0.22f
    val offsetXInCell = if (playerIndex % 2 == 0) -quadrant else quadrant
    val offsetYInCell = if (playerIndex / 2 == 0) -quadrant else quadrant

    val targetX = (col * cellPx + cellPx / 2 - tokenSizePx / 2 + offsetXInCell).toInt()
    val targetY = ((GRID - 1 - row) * cellPx + cellPx / 2 - tokenSizePx / 2 + offsetYInCell).toInt()

    val animatedOffset by animateIntOffsetAsState(
        targetValue = IntOffset(targetX, targetY),
        animationSpec = tween(durationMillis = 400),
        label = "tokenOffset",
    )

    Box(
        modifier = Modifier
            .offset { animatedOffset }
            .size(20.dp)
            .clip(CircleShape)
            .background(player.color)
            .border(2.dp, Color.White, CircleShape),
    )
}