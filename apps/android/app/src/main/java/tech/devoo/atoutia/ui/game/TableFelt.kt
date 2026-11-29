package tech.devoo.atoutia.ui.game

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.unit.dp

/** Local vector decoration only: no bitmap, random noise, animation or game information. */
internal object TablePalette {
    val rail = Color(0xFF173B31)
    val litFelt = Color(0xFF24764F)
    val shadedFelt = Color(0xFF0A4334)
    val seat = Color(0xFF093B2C)
    val piping = Color(0xFFD8BD7A)
    val paper = Color(0xFFFFF8E8)
    val ink = Color(0xFF182D2A)
}

@Composable
internal fun TableFelt(modifier: Modifier = Modifier) {
    Canvas(modifier.clearAndSetSemantics {}) {
        drawRect(Brush.radialGradient(
            colors = listOf(TablePalette.litFelt, TablePalette.shadedFelt),
            center = Offset(size.width * 0.42f, size.height * 0.3f),
            radius = size.maxDimension * 0.9f,
        ))
        // A light weave stays behind every card and label, without interactive nodes.
        val spacing = 6.dp.toPx()
        var y = 0f
        while (y < size.height) {
            drawLine(Color.White.copy(alpha = 0.022f), Offset(0f, y), Offset(size.width, y), strokeWidth = 0.5.dp.toPx())
            y += spacing
        }
        val inset = 7.dp.toPx()
        if (size.width > inset * 2 && size.height > inset * 2) {
            drawRoundRect(
                color = TablePalette.piping.copy(alpha = 0.48f),
                topLeft = Offset(inset, inset),
                size = Size(size.width - inset * 2, size.height - inset * 2),
                cornerRadius = CornerRadius(18.dp.toPx()),
                style = Stroke(1.dp.toPx()),
            )
        }
    }
}
