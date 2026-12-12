package com.example.ui.components

import android.graphics.Paint
import android.graphics.Typeface
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.floor

private const val MATRIX_GLYPHS = "0123456789ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789ABCDEF"

private data class MatrixColumnSeed(
  val speedPxPerSec: Float,
  val phaseOffset: Float,
  val trailLength: Int,
  val charShift: Int,
)

/**
 * Subtle, non-invasive green Matrix code rain (letters and numbers falling from top to bottom)
 * rendered smoothly using DrawScope dimensions so it adapts cleanly to any orientation or window size.
 */
@Composable
fun MatrixCodeBackground(
  darkTheme: Boolean,
  modifier: Modifier = Modifier,
) {
  var frameTimeNanos by remember { mutableLongStateOf(0L) }
  LaunchedEffect(Unit) {
    val startNanos = withFrameNanos { it }
    while (true) {
      withFrameNanos { now ->
        frameTimeNanos = now - startNanos
      }
    }
  }

  val density = LocalDensity.current
  val textSizePx = with(density) { 13.sp.toPx() }
  val colSpacingPx = with(density) { 22.dp.toPx() }
  val rowSpacingPx = with(density) { 17.dp.toPx() }

  val seeds = remember {
    List(96) { i ->
      val hash = ((i * 73 + 19) % 37) / 37f
      MatrixColumnSeed(
        speedPxPerSec = 42f + (i % 7) * 11f + hash * 16f,
        phaseOffset = ((i * 137) % 100) / 100f,
        trailLength = 7 + (i % 6),
        charShift = (i * 11) % MATRIX_GLYPHS.length,
      )
    }
  }

  val textPaint = remember(textSizePx) {
    Paint(Paint.ANTI_ALIAS_FLAG).apply {
      typeface = Typeface.MONOSPACE
      textSize = textSizePx
      textAlign = Paint.Align.CENTER
    }
  }

  Canvas(
    modifier = modifier
      .fillMaxSize()
      .testTag("matrix_code_background"),
  ) {
    val elapsedSec = frameTimeNanos / 1_000_000_000f
    val colCount = (size.width / colSpacingPx).toInt().coerceAtLeast(1)
    val rowsTotal = (size.height / rowSpacingPx).toInt().coerceAtLeast(1) + 12

    val nativeCanvas = drawContext.canvas.nativeCanvas
    val baseR = if (darkTheme) 56 else 18
    val baseG = if (darkTheme) 232 else 135
    val baseB = if (darkTheme) 118 else 64
    val headR = if (darkTheme) 168 else 22
    val headG = if (darkTheme) 255 else 175
    val headB = if (darkTheme) 196 else 92

    for (col in 0 until colCount) {
      val seed = seeds[col % seeds.size]
      val cycleRows = rowsTotal + seed.trailLength
      val rawRow = (elapsedSec * (seed.speedPxPerSec / rowSpacingPx) + seed.phaseOffset * cycleRows) % cycleRows
      val headRow = floor(rawRow).toInt()
      val x = col * colSpacingPx + colSpacingPx * 0.5f

      for (step in 0..seed.trailLength) {
        val row = headRow - step
        if (row < 0 || row > rowsTotal) continue

        val y = row * rowSpacingPx
        if (y < 0f || y > size.height + rowSpacingPx) continue

        val fraction = 1f - (step.toFloat() / (seed.trailLength + 1).toFloat())
        val alphaFloat = if (step == 0) {
          if (darkTheme) 0.28f else 0.16f
        } else {
          (fraction * (if (darkTheme) 0.20f else 0.11f)).coerceAtLeast(0.02f)
        }
        val alphaInt = (alphaFloat * 255f).toInt().coerceIn(0, 255)

        if (step == 0) {
          textPaint.setARGB(alphaInt, headR, headG, headB)
        } else {
          textPaint.setARGB(alphaInt, baseR, baseG, baseB)
        }

        val glyphTick = (elapsedSec * 2.5f).toInt()
        val glyphIdx = (seed.charShift + col * 3 + row * 7 + if (step == 0) glyphTick else 0) % MATRIX_GLYPHS.length
        val glyph = MATRIX_GLYPHS[glyphIdx].toString()
        nativeCanvas.drawText(glyph, x, y, textPaint)
      }
    }
  }
}
