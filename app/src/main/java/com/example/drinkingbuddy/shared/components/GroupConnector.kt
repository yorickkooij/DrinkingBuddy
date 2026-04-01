package com.example.drinkingbuddy.shared.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.wear.compose.material3.ButtonDefaults

enum class GroupPosition { TOP, MIDDLE, BOTTOM, SINGLE }

/**
 * Draws vertical lines on left and right edges to visually group items.
 * - TOP: side lines from middle to bottom (connects to filled chip above)
 * - MIDDLE: side lines from top to bottom
 * - BOTTOM: side lines from top down + rounded bottom outline following chip shape
 * - SINGLE: side lines from middle down + rounded bottom outline following chip shape
 */
@Composable
fun Modifier.groupConnector(
    position: GroupPosition,
    color: Color = ButtonDefaults.filledTonalButtonColors().containerColor,
    strokeWidth: Dp = 2.dp,
): Modifier {
    val density = LocalDensity.current
    val strokePx = with(density) { strokeWidth.toPx() }

    return this.drawWithCache {
        val w = size.width
        val h = size.height
        val midY = h / 2
        // Wear Material3 buttons use a pill/stadium shape: corner radius = half the height
        val r = h / 2

        val top = when (position) {
            GroupPosition.TOP, GroupPosition.SINGLE -> midY
            else -> 0f
        }

        val drawBottom = position == GroupPosition.BOTTOM || position == GroupPosition.SINGLE

        onDrawBehind {
            if (drawBottom) {
                // Draw a U-shape: left line down, arc around bottom-left, straight bottom, arc around bottom-right, right line up
                val path = Path().apply {
                    // Left side line
                    moveTo(0f, top)
                    lineTo(0f, h - r)
                    // Bottom-left arc
                    arcTo(Rect(0f, h - 2 * r, 2 * r, h), 180f, -90f, false)
                    // Bottom straight line
                    lineTo(w - r, h)
                    // Bottom-right arc
                    arcTo(Rect(w - 2 * r, h - 2 * r, w, h), 90f, -90f, false)
                    // Right side line
                    lineTo(w, top)
                }
                drawPath(path, color = color, style = Stroke(width = strokePx))
            } else {
                // Just side lines
                val bottom = h
                drawLine(color, Offset(0f, top), Offset(0f, bottom), strokePx)
                drawLine(color, Offset(w, top), Offset(w, bottom), strokePx)
            }
        }
    }
}
