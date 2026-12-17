package com.example.ui

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import com.example.ui.theme.LocalNeonExtras

@Composable
fun NeonAtomGraphic(
  modifier: Modifier = Modifier,
) {
  val extras = LocalNeonExtras.current
  val cyan = extras.atomGlowPrimary
  val magenta = extras.atomGlowSecondary

  Canvas(modifier = modifier) {
    val cx = size.width / 2f
    val cy = size.height / 2f
    val rx = size.minDimension * 0.44f
    val ry = size.minDimension * 0.16f

    // Soft radial aura behind atom
    drawCircle(
      brush = Brush.radialGradient(
        colors = listOf(
          cyan.copy(alpha = 0.35f),
          magenta.copy(alpha = 0.18f),
          Color.Transparent,
        ),
        center = Offset(cx, cy),
        radius = size.minDimension * 0.55f,
      ),
      radius = size.minDimension * 0.55f,
      center = Offset(cx, cy),
    )

    val angles = listOf(0f, 60f, -60f)
    angles.forEachIndexed { index, angle ->
      rotate(degrees = angle, pivot = Offset(cx, cy)) {
        val orbitBrush = Brush.linearGradient(
          colors = if (index % 2 == 0) {
            listOf(cyan, magenta, cyan)
          } else {
            listOf(magenta, cyan, magenta)
          },
          start = Offset(cx - rx, cy - ry),
          end = Offset(cx + rx, cy + ry),
        )

        // Outer soft glow ring
        drawOval(
          brush = orbitBrush,
          topLeft = Offset(cx - rx, cy - ry),
          size = androidx.compose.ui.geometry.Size(rx * 2f, ry * 2f),
          style = Stroke(width = 6.5f, cap = StrokeCap.Round),
          alpha = 0.25f,
        )

        // Crisp neon ring
        drawOval(
          brush = orbitBrush,
          topLeft = Offset(cx - rx, cy - ry),
          size = androidx.compose.ui.geometry.Size(rx * 2f, ry * 2f),
          style = Stroke(width = 2.6f, cap = StrokeCap.Round),
        )
      }
    }

    // Orbiting electron dots
    drawCircle(
      color = cyan,
      radius = size.minDimension * 0.036f,
      center = Offset(cx - rx * 0.72f, cy - ry * 1.45f),
    )
    drawCircle(
      color = magenta,
      radius = size.minDimension * 0.032f,
      center = Offset(cx + rx * 0.75f, cy + ry * 1.35f),
    )

    // Glowing nucleus
    drawCircle(
      brush = Brush.radialGradient(
        colors = listOf(Color.White, cyan, magenta.copy(alpha = 0.4f), Color.Transparent),
        center = Offset(cx, cy),
        radius = size.minDimension * 0.14f,
      ),
      radius = size.minDimension * 0.14f,
      center = Offset(cx, cy),
    )
    drawCircle(
      color = Color.White,
      radius = size.minDimension * 0.055f,
      center = Offset(cx, cy),
    )
  }
}
