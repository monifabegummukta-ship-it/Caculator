package com.example.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ZoomIn
import androidx.compose.material.icons.rounded.ZoomOut
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.calc.AngleUnit
import com.example.calc.EvalResult
import com.example.calc.NumberFormatMode
import com.example.calc.ScientificMathEngine
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LocalNeonExtras
import kotlin.math.abs

@Composable
fun GraphScreen(
  angleUnit: AngleUnit,
  modifier: Modifier = Modifier,
) {
  val extras = LocalNeonExtras.current
  var functionExpr by remember { mutableStateOf("sin(x)") }
  var xRange by remember { mutableFloatStateOf(if (angleUnit == AngleUnit.DEG) 360f else 10f) }

  val presets = remember(angleUnit) {
    if (angleUnit == AngleUnit.DEG) {
      listOf("sin(x)", "cos(x)", "x^2÷5000", "tan(x)", "abs(x)÷100")
    } else {
      listOf("sin(x)", "cos(x)", "x^2", "x^3 - 3×x", "ln(x)", "√(x)")
    }
  }

  val plotSamples = remember(functionExpr, xRange, angleUnit) {
    val minX = -xRange.toDouble()
    val maxX = xRange.toDouble()
    val steps = 220
    val stepSize = (maxX - minX) / steps
    List(steps + 1) { i ->
      val x = minX + i * stepSize
      val res = ScientificMathEngine.evaluate(
        rawExpression = functionExpr,
        angleUnit = angleUnit,
        formatMode = NumberFormatMode.NORMAL,
        xValue = x,
      )
      val y = (res as? EvalResult.Success)?.value
      x to y
    }
  }

  val validYValues = remember(plotSamples) {
    plotSamples.mapNotNull { it.second }.filter { it.isFinite() && abs(it) < 1e6 }
  }
  val ySpan = remember(validYValues) {
    val maxAbs = validYValues.maxOfOrNull { abs(it) } ?: 2.0
    maxAbs.coerceIn(1.5, 50.0).toFloat() * 1.15f
  }

  Box(
    modifier = modifier
      .fillMaxSize()
      .background(MaterialTheme.colorScheme.background),
    contentAlignment = Alignment.TopCenter,
  ) {
    Column(
      modifier = Modifier
        .widthIn(max = 640.dp)
        .fillMaxSize()
        .verticalScroll(rememberScrollState())
        .padding(horizontal = 16.dp, vertical = 12.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Column {
          Text(
            text = "Function Grapher",
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onBackground,
          )
          Text(
            text = "@tomff-9x • Mode: ${angleUnit.label}",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.primary,
          )
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
          IconButton(
            onClick = { xRange = (xRange * 0.7f).coerceAtLeast(2f) },
            modifier = Modifier.testTag("graph_zoom_in"),
          ) {
            Icon(
              imageVector = Icons.Rounded.ZoomIn,
              contentDescription = "Zoom in",
              tint = MaterialTheme.colorScheme.primary,
            )
          }
          IconButton(
            onClick = { xRange = (xRange * 1.4f).coerceAtMost(720f) },
            modifier = Modifier.testTag("graph_zoom_out"),
          ) {
            Icon(
              imageVector = Icons.Rounded.ZoomOut,
              contentDescription = "Zoom out",
              tint = MaterialTheme.colorScheme.primary,
            )
          }
        }
      }

      OutlinedTextField(
        value = functionExpr,
        onValueChange = { functionExpr = it },
        label = { Text("f(x) =") },
        singleLine = true,
        textStyle = MaterialTheme.typography.bodyLarge.copy(fontFamily = JetBrainsMonoFontFamily),
        colors = OutlinedTextFieldDefaults.colors(
          focusedBorderColor = MaterialTheme.colorScheme.primary,
          unfocusedBorderColor = MaterialTheme.colorScheme.outline,
        ),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier
          .fillMaxWidth()
          .testTag("graph_function_input"),
      )

      Row(
        modifier = Modifier
          .fillMaxWidth()
          .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        presets.forEach { preset ->
          FilterChip(
            selected = functionExpr == preset,
            onClick = { functionExpr = preset },
            label = {
              Text(
                text = "y=$preset",
                fontFamily = JetBrainsMonoFontFamily,
              )
            },
            colors = FilterChipDefaults.filterChipColors(
              selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
              selectedLabelColor = MaterialTheme.colorScheme.primary,
            ),
          )
        }
      }

      // Neon Coordinate Plane Canvas
      Surface(
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(
          width = 1.5.dp,
          brush = Brush.linearGradient(extras.displayBorderColors),
        ),
        modifier = Modifier
          .fillMaxWidth()
          .height(310.dp),
      ) {
        Box(modifier = Modifier.fillMaxSize()) {
          val gridColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.28f)
          val axisColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.65f)
          val curveStart = extras.atomGlowPrimary
          val curveEnd = extras.atomGlowSecondary

          Canvas(
            modifier = Modifier
              .fillMaxSize()
              .padding(12.dp),
          ) {
            val w = size.width
            val h = size.height
            val minX = -xRange.toDouble()
            val maxX = xRange.toDouble()
            val minY = -ySpan.toDouble()
            val maxY = ySpan.toDouble()

            // Grid lines (8x6)
            for (i in 1..7) {
              val gx = w * (i / 8f)
              drawLine(gridColor, Offset(gx, 0f), Offset(gx, h), strokeWidth = 1f)
            }
            for (j in 1..5) {
              val gy = h * (j / 6f)
              drawLine(gridColor, Offset(0f, gy), Offset(w, gy), strokeWidth = 1f)
            }

            // Axes at x=0, y=0
            val zeroX = w / 2f
            val zeroY = h / 2f
            drawLine(axisColor, Offset(0f, zeroY), Offset(w, zeroY), strokeWidth = 2f)
            drawLine(axisColor, Offset(zeroX, 0f), Offset(zeroX, h), strokeWidth = 2f)

            // Function Curve
            val path = Path()
            var penDown = false
            var lastPy = 0f

            plotSamples.forEach { (x, y) ->
              if (y == null || !y.isFinite() || abs(y) > ySpan * 3.0) {
                penDown = false
              } else {
                val px = (((x - minX) / (maxX - minX)) * w).toFloat()
                val py = (h - (((y - minY) / (maxY - minY)) * h)).toFloat()
                if (!penDown || abs(py - lastPy) > h * 0.75f) {
                  path.moveTo(px, py)
                  penDown = true
                } else {
                  path.lineTo(px, py)
                }
                lastPy = py
              }
            }

            val curveBrush = Brush.horizontalGradient(listOf(curveStart, curveEnd))
            drawPath(
              path = path,
              brush = curveBrush,
              style = Stroke(width = 7f, cap = StrokeCap.Round, join = StrokeJoin.Round),
              alpha = 0.25f,
            )
            drawPath(
              path = path,
              brush = curveBrush,
              style = Stroke(width = 3.2f, cap = StrokeCap.Round, join = StrokeJoin.Round),
            )
          }

          Text(
            text = "X: [-${xRange.toInt()}, +${xRange.toInt()}]  •  Y: [-${"%.1f".format(ySpan)}, +${"%.1f".format(ySpan)}]",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier
              .align(Alignment.BottomStart)
              .padding(12.dp),
          )
        }
      }

      if (validYValues.isEmpty()) {
        Text(
          text = "Enter a valid expression in terms of x (for example: sin(x), x^2 - 4, or ln(x)).",
          style = MaterialTheme.typography.bodyMedium,
          color = Color(0xFFFF6B81),
          fontWeight = FontWeight.Medium,
        )
      }
    }
  }
}
