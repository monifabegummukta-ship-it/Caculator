package com.example.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Backspace
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.calc.ScientificMathEngine
import com.example.ui.theme.CrimsonFlame
import com.example.ui.theme.CrownGold
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LocalNeonExtras
import com.example.ui.theme.SpaceGroteskFontFamily

private enum class NeonPillRole {
  STANDARD_BLUE,
  NUMBER_BLUE,
  PURPLE_ACCENT,
  MAGENTA_EQUALS,
  TOGGLE_ACTIVE,
}

private data class NeonCalcKey(
  val label: String,
  val role: NeonPillRole,
  val tag: String,
  val weight: Float = 1f,
  val isBackspace: Boolean = false,
  val onClick: () -> Unit,
)

@Composable
fun CalculatorScreen(
  uiState: CalculatorUiState,
  viewModel: CalculatorViewModel,
  onOpenWelcome: () -> Unit,
  onOpenAi: () -> Unit = {},
  modifier: Modifier = Modifier,
) {
  val context = LocalContext.current
  val haptic = LocalHapticFeedback.current
  val hapticEnabled = uiState.prefs.hapticEnabled
  val extras = LocalNeonExtras.current

  fun triggerKey(action: () -> Unit) {
    if (hapticEnabled) {
      haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
    }
    action()
  }

  val isShift = uiState.isShiftActive
  val isHyp = uiState.isHypActive

  val sinLabel = when {
    isHyp && isShift -> "sinh⁻¹"
    isHyp -> "sinh"
    isShift -> "sin⁻¹"
    else -> "sin"
  }
  val cosLabel = when {
    isHyp && isShift -> "cosh⁻¹"
    isHyp -> "cosh"
    isShift -> "cos⁻¹"
    else -> "cos"
  }
  val tanLabel = when {
    isHyp && isShift -> "tanh⁻¹"
    isHyp -> "tanh"
    isShift -> "tan⁻¹"
    else -> "tan"
  }

  // Row 1 (5 pills): 2nd, deg/rad/grad, sin, cos, tan
  val row1 = listOf(
    NeonCalcKey(
      label = "2nd",
      role = if (isShift) NeonPillRole.TOGGLE_ACTIVE else NeonPillRole.PURPLE_ACCENT,
      tag = "key_2nd",
    ) { triggerKey { viewModel.toggleShift() } },
    NeonCalcKey(
      label = uiState.prefs.angleUnit.label.lowercase(),
      role = NeonPillRole.STANDARD_BLUE,
      tag = "key_angle",
    ) { triggerKey { viewModel.cycleAngleUnit() } },
    NeonCalcKey(sinLabel, NeonPillRole.STANDARD_BLUE, "key_sin") {
      triggerKey { viewModel.appendFunction("$sinLabel(") }
    },
    NeonCalcKey(cosLabel, NeonPillRole.STANDARD_BLUE, "key_cos") {
      triggerKey { viewModel.appendFunction("$cosLabel(") }
    },
    NeonCalcKey(tanLabel, NeonPillRole.STANDARD_BLUE, "key_tan") {
      triggerKey { viewModel.appendFunction("$tanLabel(") }
    },
  )

  // Row 2 (5 pills): log, ln, x², xʸ, √
  val row2 = listOf(
    NeonCalcKey(if (isShift) "10ˣ" else "log", NeonPillRole.STANDARD_BLUE, "key_log") {
      triggerKey { viewModel.appendFunction(if (isShift) "10^(" else "log(") }
    },
    NeonCalcKey(if (isShift) "eˣ" else "ln", NeonPillRole.STANDARD_BLUE, "key_ln") {
      triggerKey { viewModel.appendFunction(if (isShift) "e^(" else "ln(") }
    },
    NeonCalcKey(if (isShift) "x³" else "x²", NeonPillRole.STANDARD_BLUE, "key_sq") {
      triggerKey { viewModel.appendPostfix(if (isShift) "³" else "²") }
    },
    NeonCalcKey(if (isShift) "ʸ√" else "xʸ", NeonPillRole.STANDARD_BLUE, "key_pow") {
      triggerKey { viewModel.appendOperator(if (isShift) "ʸ√" else "^") }
    },
    NeonCalcKey(if (isShift) "∛" else "√", NeonPillRole.STANDARD_BLUE, "key_sqrt") {
      triggerKey { viewModel.appendFunction(if (isShift) "∛(" else "√(") }
    },
  )

  // Row 3 (5 pills): (, ), %, ÷, ⌫ (or AC when 2nd)
  val row3 = listOf(
    NeonCalcKey("(", NeonPillRole.STANDARD_BLUE, "key_lparen") {
      triggerKey { viewModel.appendDigitOrConstant("(") }
    },
    NeonCalcKey(")", NeonPillRole.STANDARD_BLUE, "key_rparen") {
      triggerKey { viewModel.appendDigitOrConstant(")") }
    },
    NeonCalcKey(if (isShift) "mod" else "%", NeonPillRole.STANDARD_BLUE, "key_pct") {
      triggerKey {
        if (isShift) viewModel.appendOperator("mod")
        else viewModel.appendPostfix("%")
      }
    },
    NeonCalcKey("÷", NeonPillRole.STANDARD_BLUE, "key_div") {
      triggerKey { viewModel.appendOperator("÷") }
    },
    NeonCalcKey(
      label = if (isShift) "AC" else "DEL",
      role = NeonPillRole.PURPLE_ACCENT,
      tag = "key_del",
      isBackspace = !isShift,
    ) {
      triggerKey {
        if (isShift) viewModel.clearAll() else viewModel.backspace()
      }
    },
  )

  // Row 4-6 (4 wider pills per row): 7 8 9 × | 4 5 6 − | 1 2 3 +
  val row4 = listOf(
    NeonCalcKey("7", NeonPillRole.NUMBER_BLUE, "key_7") { triggerKey { viewModel.appendDigitOrConstant("7") } },
    NeonCalcKey("8", NeonPillRole.NUMBER_BLUE, "key_8") { triggerKey { viewModel.appendDigitOrConstant("8") } },
    NeonCalcKey("9", NeonPillRole.NUMBER_BLUE, "key_9") { triggerKey { viewModel.appendDigitOrConstant("9") } },
    NeonCalcKey("×", NeonPillRole.STANDARD_BLUE, "key_mul") { triggerKey { viewModel.appendOperator("×") } },
  )

  val row5 = listOf(
    NeonCalcKey("4", NeonPillRole.NUMBER_BLUE, "key_4") { triggerKey { viewModel.appendDigitOrConstant("4") } },
    NeonCalcKey("5", NeonPillRole.NUMBER_BLUE, "key_5") { triggerKey { viewModel.appendDigitOrConstant("5") } },
    NeonCalcKey("6", NeonPillRole.NUMBER_BLUE, "key_6") { triggerKey { viewModel.appendDigitOrConstant("6") } },
    NeonCalcKey("−", NeonPillRole.STANDARD_BLUE, "key_sub") { triggerKey { viewModel.appendOperator("−") } },
  )

  val row6 = listOf(
    NeonCalcKey("1", NeonPillRole.NUMBER_BLUE, "key_1") { triggerKey { viewModel.appendDigitOrConstant("1") } },
    NeonCalcKey("2", NeonPillRole.NUMBER_BLUE, "key_2") { triggerKey { viewModel.appendDigitOrConstant("2") } },
    NeonCalcKey("3", NeonPillRole.NUMBER_BLUE, "key_3") { triggerKey { viewModel.appendDigitOrConstant("3") } },
    NeonCalcKey("+", NeonPillRole.STANDARD_BLUE, "key_add") { triggerKey { viewModel.appendOperator("+") } },
  )

  // Row 7 (4 pills matching reference: wide 0, ., E, wide =)
  val row7 = listOf(
    NeonCalcKey("0", NeonPillRole.NUMBER_BLUE, "key_0", weight = 1.4f) {
      triggerKey { viewModel.appendDigitOrConstant("0") }
    },
    NeonCalcKey(".", NeonPillRole.NUMBER_BLUE, "key_dot", weight = 0.9f) {
      triggerKey { viewModel.appendDigitOrConstant(".") }
    },
    NeonCalcKey(if (isShift) "π" else "E", NeonPillRole.NUMBER_BLUE, "key_exp", weight = 0.9f) {
      triggerKey {
        if (isShift) viewModel.appendDigitOrConstant("π")
        else viewModel.appendScientificE()
      }
    },
    NeonCalcKey("=", NeonPillRole.MAGENTA_EQUALS, "key_eq", weight = 1.35f) {
      triggerKey { viewModel.evaluateExpression() }
    },
  )

  // Extra CW functions horizontal pill strip (plus Ask Gemini AI shortcut)
  val cwQuickChips = listOf(
    Triple("AI Solve", "key_ai_solve") { triggerKey { onOpenAi() } },
    Triple("AC", "key_ac") { triggerKey { viewModel.clearAll() } },
    Triple("HYP", "key_hyp") { triggerKey { viewModel.toggleHyp() } },
    Triple("π", "key_pi") { triggerKey { viewModel.appendDigitOrConstant("π") } },
    Triple("e", "key_e") { triggerKey { viewModel.appendDigitOrConstant("e") } },
    Triple("n!", "key_fact") { triggerKey { viewModel.appendPostfix("!") } },
    Triple("1/x", "key_inv") { triggerKey { viewModel.appendPostfix("⁻¹") } },
    Triple("|x|", "key_abs") { triggerKey { viewModel.appendFunction("abs(") } },
    Triple("nCr", "key_ncr") { triggerKey { viewModel.appendOperator("nCr") } },
    Triple("nPr", "key_npr") { triggerKey { viewModel.appendOperator("nPr") } },
    Triple("mod", "key_mod") { triggerKey { viewModel.appendOperator("mod") } },
    Triple("log₂", "key_log2") { triggerKey { viewModel.appendFunction("log₂(") } },
    Triple("2ˣ", "key_2pow") { triggerKey { viewModel.appendFunction("2^(") } },
    Triple("+/−", "key_negate") { triggerKey { viewModel.toggleNegate() } },
    Triple("Ans", "key_ans") { triggerKey { viewModel.appendDigitOrConstant("Ans") } },
    Triple("MC", "key_mc") { triggerKey { viewModel.memoryClear() } },
    Triple("MR", "key_mr") { triggerKey { viewModel.memoryRecall() } },
    Triple("M+", "key_m_plus") { triggerKey { viewModel.memoryAdd(false) } },
    Triple("M−", "key_m_minus") { triggerKey { viewModel.memoryAdd(true) } },
    Triple("Ran#", "key_ran") { triggerKey { viewModel.appendDigitOrConstant("Ran#") } },
  )

  val cosmicBgModifier = modifier
    .fillMaxSize()
    .background(MaterialTheme.colorScheme.background)
    .drawBehind {
      if (extras.isDark) {
        drawCircle(
          brush = Brush.radialGradient(
            colors = listOf(extras.atomGlowSecondary.copy(alpha = 0.22f), Color.Transparent),
            center = Offset(size.width * 0.12f, size.height * 0.08f),
            radius = size.width * 0.65f,
          ),
          radius = size.width * 0.65f,
          center = Offset(size.width * 0.12f, size.height * 0.08f),
        )
        drawCircle(
          brush = Brush.radialGradient(
            colors = listOf(extras.atomGlowPrimary.copy(alpha = 0.18f), Color.Transparent),
            center = Offset(size.width * 0.88f, size.height * 0.26f),
            radius = size.width * 0.6f,
          ),
          radius = size.width * 0.6f,
          center = Offset(size.width * 0.88f, size.height * 0.26f),
        )
      }
    }

  BoxWithConstraints(
    modifier = cosmicBgModifier.padding(horizontal = 12.dp, vertical = 6.dp),
  ) {
    val isWide = maxWidth >= 640.dp

    if (isWide) {
      Row(
        modifier = Modifier.fillMaxSize(),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
      ) {
        Column(
          modifier = Modifier
            .weight(0.45f)
            .fillMaxHeight(),
          verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          CwHeaderBar(
            onBrandClick = { ChannelHelper.openYouTubeChannel(context) },
            onClearAll = { triggerKey { viewModel.clearAll() } },
            onOpenWelcome = onOpenWelcome,
          )
          CosmicDisplayCard(
            uiState = uiState,
            onCycleAngle = { triggerKey { viewModel.cycleAngleUnit() } },
            modifier = Modifier
              .weight(1f)
              .fillMaxWidth(),
          )
          CwQuickFunctionsStrip(
            chips = cwQuickChips,
            isHypActive = isHyp,
          )
        }

        Column(
          modifier = Modifier
            .weight(0.55f)
            .fillMaxHeight(),
          verticalArrangement = Arrangement.spacedBy(7.dp, Alignment.Bottom),
        ) {
          NeonPillRow(row1, 48.dp)
          NeonPillRow(row2, 48.dp)
          NeonPillRow(row3, 48.dp)
          NeonPillRow(row4, 52.dp)
          NeonPillRow(row5, 52.dp)
          NeonPillRow(row6, 52.dp)
          NeonPillRow(row7, 52.dp)
        }
      }
    } else {
      Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        CwHeaderBar(
          onBrandClick = { ChannelHelper.openYouTubeChannel(context) },
          onClearAll = { triggerKey { viewModel.clearAll() } },
          onOpenWelcome = onOpenWelcome,
        )

        CosmicDisplayCard(
          uiState = uiState,
          onCycleAngle = { triggerKey { viewModel.cycleAngleUnit() } },
          modifier = Modifier
            .weight(1f)
            .heightIn(min = 110.dp)
            .fillMaxWidth(),
        )

        CwQuickFunctionsStrip(
          chips = cwQuickChips,
          isHypActive = isHyp,
        )

        NeonPillRow(row1, 48.dp)
        NeonPillRow(row2, 48.dp)
        NeonPillRow(row3, 48.dp)
        NeonPillRow(row4, 52.dp)
        NeonPillRow(row5, 52.dp)
        NeonPillRow(row6, 52.dp)
        NeonPillRow(row7, 52.dp)
      }
    }
  }
}

@Composable
private fun CwHeaderBar(
  onBrandClick: () -> Unit,
  onClearAll: () -> Unit,
  onOpenWelcome: () -> Unit,
) {
  val extras = LocalNeonExtras.current
  var menuExpanded by remember { mutableStateOf(false) }

  Row(
    modifier = Modifier.fillMaxWidth(),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.SpaceBetween,
  ) {
    // Left: Glowing rounded-square brand badge + "CW Scientific — Calculator —"
    Row(
      verticalAlignment = Alignment.CenterVertically,
      modifier = Modifier.weight(1f),
    ) {
      Surface(
        onClick = onBrandClick,
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(
          width = 1.5.dp,
          brush = Brush.linearGradient(extras.displayBorderColors),
        ),
        modifier = Modifier
          .size(48.dp)
          .testTag("header_logo_button"),
      ) {
        Image(
          painter = painterResource(id = R.drawable.brand_logo),
          contentDescription = stringResource(R.string.brand_logo_desc),
          contentScale = ContentScale.Crop,
          modifier = Modifier
            .fillMaxSize()
            .padding(2.dp)
            .clip(RoundedCornerShape(12.dp)),
        )
      }

      Spacer(modifier = Modifier.width(10.dp))

      Column {
        Text(
          text = buildAnnotatedString {
            withStyle(SpanStyle(color = MaterialTheme.colorScheme.onBackground, fontWeight = FontWeight.ExtraBold)) {
              append("CW ")
            }
            withStyle(
              SpanStyle(
                brush = Brush.horizontalGradient(listOf(extras.atomGlowPrimary, extras.atomGlowSecondary)),
                fontWeight = FontWeight.Bold,
              ),
            ) {
              append("Scientific")
            }
          },
          style = MaterialTheme.typography.titleLarge.copy(
            fontFamily = SpaceGroteskFontFamily,
            fontSize = 20.sp,
          ),
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
        Text(
          text = "— Calculator —",
          style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.5.sp),
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
    }

    // Right: @tomff-9x creator badge (NO Pro badge!) + 3-dot overflow
    Row(verticalAlignment = Alignment.CenterVertically) {
      Surface(
        onClick = onBrandClick,
        shape = RoundedCornerShape(999.dp),
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        border = BorderStroke(
          width = 1.dp,
          brush = Brush.horizontalGradient(listOf(extras.atomGlowPrimary, CrimsonFlame)),
        ),
        modifier = Modifier
          .heightIn(min = 48.dp)
          .testTag("header_brand_chip"),
      ) {
        Row(
          modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Box(
            modifier = Modifier
              .size(18.dp)
              .clip(CircleShape)
              .background(CrimsonFlame),
            contentAlignment = Alignment.Center,
          ) {
            Icon(
              imageVector = Icons.Rounded.PlayArrow,
              contentDescription = null,
              tint = Color.White,
              modifier = Modifier.size(12.dp),
            )
          }
          Spacer(modifier = Modifier.width(6.dp))
          Text(
            text = stringResource(R.string.creator_nickname),
            style = MaterialTheme.typography.labelLarge.copy(
              fontFamily = SpaceGroteskFontFamily,
              fontSize = 13.sp,
            ),
            color = MaterialTheme.colorScheme.onSurface,
          )
        }
      }

      Box {
        IconButton(
          onClick = { menuExpanded = true },
          modifier = Modifier.testTag("header_more_button"),
        ) {
          Icon(
            imageVector = Icons.Rounded.MoreVert,
            contentDescription = "More options",
            tint = MaterialTheme.colorScheme.onBackground,
          )
        }
        DropdownMenu(
          expanded = menuExpanded,
          onDismissRequest = { menuExpanded = false },
        ) {
          DropdownMenuItem(
            text = { Text("All Clear (AC)") },
            onClick = {
              menuExpanded = false
              onClearAll()
            },
          )
          DropdownMenuItem(
            text = { Text("YouTube (@tomff-9x)") },
            onClick = {
              menuExpanded = false
              onBrandClick()
            },
          )
          DropdownMenuItem(
            text = { Text("Show Welcome Screen") },
            onClick = {
              menuExpanded = false
              onOpenWelcome()
            },
          )
        }
      }
    }
  }
}

@Composable
private fun CosmicDisplayCard(
  uiState: CalculatorUiState,
  onCycleAngle: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val extras = LocalNeonExtras.current
  val exprScroll = rememberScrollState()
  LaunchedEffect(uiState.expression) {
    exprScroll.animateScrollTo(exprScroll.maxValue)
  }

  val cardShape = RoundedCornerShape(22.dp)
  val cardBg = if (extras.isDark) {
    Brush.linearGradient(
      colors = listOf(
        Color(0xFF0A2463).copy(alpha = 0.85f),
        Color(0xFF080E2C).copy(alpha = 0.92f),
        Color(0xFF1D0D4A).copy(alpha = 0.85f),
      ),
    )
  } else {
    Brush.linearGradient(
      colors = listOf(
        MaterialTheme.colorScheme.surface,
        MaterialTheme.colorScheme.surfaceVariant,
      ),
    )
  }

  Box(
    modifier = modifier
      .clip(cardShape)
      .background(cardBg)
      .border(
        width = 1.6.dp,
        brush = Brush.horizontalGradient(extras.displayBorderColors),
        shape = cardShape,
      )
      .padding(horizontal = 14.dp, vertical = 10.dp),
  ) {
    Row(
      modifier = Modifier.fillMaxSize(),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      // Left glowing Neon Atom graphic (matching the reference mockup!)
      Box(
        modifier = Modifier
          .size(92.dp)
          .padding(end = 6.dp),
        contentAlignment = Alignment.Center,
      ) {
        NeonAtomGraphic(modifier = Modifier.fillMaxSize())
      }

      // Right: Status badges + Expression + Big Output
      Column(
        modifier = Modifier
          .weight(1f)
          .fillMaxHeight(),
        verticalArrangement = Arrangement.SpaceBetween,
        horizontalAlignment = Alignment.End,
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          if (uiState.isShiftActive) {
            MiniBadge("2nd", CrownGold)
          }
          if (uiState.isHypActive) {
            MiniBadge("HYP", extras.atomGlowPrimary)
          }
          if (uiState.prefs.hasMemory) {
            val memStr = ScientificMathEngine.formatNumber(
              uiState.prefs.memoryValue,
              uiState.prefs.numberFormat,
            )
            MiniBadge("M:$memStr", CrownGold)
          }
          Surface(
            shape = RoundedCornerShape(8.dp),
            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
            modifier = Modifier
              .minimumInteractiveComponentSize()
              .clickable(onClick = onCycleAngle)
              .testTag("angle_unit_chip"),
          ) {
            Text(
              text = uiState.prefs.angleUnit.label,
              style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
              color = MaterialTheme.colorScheme.primary,
              modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
            )
          }
        }

        Column(
          modifier = Modifier.fillMaxWidth(),
          horizontalAlignment = Alignment.End,
        ) {
          val exprFontSize = when {
            uiState.expression.length > 22 -> 17.sp
            uiState.expression.length > 14 -> 20.sp
            else -> 23.sp
          }
          Box(
            modifier = Modifier
              .fillMaxWidth()
              .horizontalScroll(exprScroll),
            contentAlignment = Alignment.CenterEnd,
          ) {
            Text(
              text = uiState.expression.ifEmpty { "0" },
              style = MaterialTheme.typography.titleLarge.copy(
                fontFamily = JetBrainsMonoFontFamily,
                fontSize = exprFontSize,
                fontWeight = FontWeight.Medium,
              ),
              color = if (uiState.expression.isEmpty()) {
                MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
              } else {
                MaterialTheme.colorScheme.onSurfaceVariant
              },
              maxLines = 1,
              modifier = Modifier.testTag("display_expression"),
            )
          }

          Spacer(modifier = Modifier.height(2.dp))

          val outputColor = when {
            uiState.isError -> CrimsonFlame
            uiState.isResultCommitted -> MaterialTheme.colorScheme.onBackground
            else -> MaterialTheme.colorScheme.primary
          }
          val outputText = when {
            uiState.displayOutput.isNotEmpty() -> uiState.displayOutput
            uiState.expression.isEmpty() -> "0"
            else -> " "
          }

          Text(
            text = outputText,
            style = MaterialTheme.typography.displayLarge.copy(
              fontFamily = JetBrainsMonoFontFamily,
              fontSize = if (uiState.isResultCommitted || uiState.expression.isEmpty()) 38.sp else 26.sp,
              lineHeight = 42.sp,
              fontWeight = FontWeight.Bold,
            ),
            color = outputColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.End,
            modifier = Modifier
              .fillMaxWidth()
              .testTag("display_result"),
          )
        }
      }
    }
  }
}

@Composable
private fun MiniBadge(text: String, color: Color) {
  Surface(
    shape = RoundedCornerShape(6.dp),
    color = color.copy(alpha = 0.18f),
    border = BorderStroke(0.75.dp, color.copy(alpha = 0.6f)),
  ) {
    Text(
      text = text,
      style = MaterialTheme.typography.labelSmall,
      color = color,
      maxLines = 1,
      modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
    )
  }
}

@Composable
private fun CwQuickFunctionsStrip(
  chips: List<Triple<String, String, () -> Unit>>,
  isHypActive: Boolean,
) {
  val extras = LocalNeonExtras.current
  Row(
    modifier = Modifier
      .fillMaxWidth()
      .horizontalScroll(rememberScrollState()),
    horizontalArrangement = Arrangement.spacedBy(6.dp),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    chips.forEach { (label, tag, onClick) ->
      val isActiveHyp = label == "HYP" && isHypActive
      val isAc = label == "AC"
      val borderColor = when {
        isActiveHyp -> CrownGold
        isAc -> CrimsonFlame.copy(alpha = 0.8f)
        else -> extras.keyBorderStart.copy(alpha = 0.55f)
      }
      Surface(
        onClick = onClick,
        shape = RoundedCornerShape(999.dp),
        color = when {
          isActiveHyp -> CrownGold.copy(alpha = 0.22f)
          isAc -> CrimsonFlame.copy(alpha = 0.18f)
          else -> extras.keyBottomBg.copy(alpha = 0.85f)
        },
        border = BorderStroke(1.dp, borderColor),
        modifier = Modifier
          .minimumInteractiveComponentSize()
          .height(34.dp)
          .testTag(tag),
      ) {
        Box(
          contentAlignment = Alignment.Center,
          modifier = Modifier.padding(horizontal = 12.dp),
        ) {
          Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(
              fontFamily = SpaceGroteskFontFamily,
              fontSize = 12.sp,
              fontWeight = FontWeight.Bold,
            ),
            color = when {
              isActiveHyp -> CrownGold
              isAc -> CrimsonFlame
              else -> MaterialTheme.colorScheme.onSurface
            },
          )
        }
      }
    }
  }
}

@Composable
private fun NeonPillRow(
  keys: List<NeonCalcKey>,
  rowHeight: Dp,
) {
  Row(
    modifier = Modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.spacedBy(7.dp),
  ) {
    keys.forEach { key ->
      NeonPillButton(
        calcKey = key,
        modifier = Modifier
          .weight(key.weight)
          .height(rowHeight),
      )
    }
  }
}

@Composable
private fun NeonPillButton(
  calcKey: NeonCalcKey,
  modifier: Modifier = Modifier,
) {
  val extras = LocalNeonExtras.current
  val pillShape = RoundedCornerShape(50)

  val bgBrush = when (calcKey.role) {
    NeonPillRole.MAGENTA_EQUALS -> Brush.verticalGradient(
      colors = listOf(extras.accentKeyTop, extras.accentKeyBottom),
    )
    NeonPillRole.PURPLE_ACCENT -> Brush.verticalGradient(
      colors = listOf(
        extras.accentKeyBottom.copy(alpha = 0.9f),
        extras.keyBottomBg,
      ),
    )
    NeonPillRole.TOGGLE_ACTIVE -> Brush.verticalGradient(
      colors = listOf(
        CrownGold.copy(alpha = 0.35f),
        extras.keyBottomBg,
      ),
    )
    NeonPillRole.STANDARD_BLUE, NeonPillRole.NUMBER_BLUE -> Brush.verticalGradient(
      colors = listOf(extras.keyTopBg, extras.keyBottomBg),
    )
  }

  val borderBrush = when (calcKey.role) {
    NeonPillRole.MAGENTA_EQUALS, NeonPillRole.PURPLE_ACCENT -> Brush.horizontalGradient(
      listOf(extras.accentBorder, extras.atomGlowPrimary),
    )
    NeonPillRole.TOGGLE_ACTIVE -> Brush.horizontalGradient(
      listOf(CrownGold, extras.atomGlowPrimary),
    )
    else -> Brush.horizontalGradient(
      listOf(extras.keyBorderStart, extras.keyBorderEnd),
    )
  }

  val textColor = when (calcKey.role) {
    NeonPillRole.MAGENTA_EQUALS -> Color.White
    NeonPillRole.TOGGLE_ACTIVE -> CrownGold
    NeonPillRole.PURPLE_ACCENT -> if (extras.isDark) Color.White else MaterialTheme.colorScheme.secondary
    else -> MaterialTheme.colorScheme.onSurface
  }

  Box(
    contentAlignment = Alignment.Center,
    modifier = modifier
      .clip(pillShape)
      .background(bgBrush)
      .border(width = 1.3.dp, brush = borderBrush, shape = pillShape)
      .clickable(onClick = calcKey.onClick)
      .testTag(calcKey.tag),
  ) {
    if (calcKey.isBackspace) {
      Icon(
        imageVector = Icons.AutoMirrored.Rounded.Backspace,
        contentDescription = "Delete",
        tint = textColor,
        modifier = Modifier.size(21.dp),
      )
    } else {
      val fontSize = when {
        calcKey.role == NeonPillRole.NUMBER_BLUE || calcKey.role == NeonPillRole.MAGENTA_EQUALS -> 22.sp
        calcKey.label.length >= 5 -> 12.sp
        calcKey.label.length >= 3 -> 15.sp
        else -> 18.sp
      }
      Text(
        text = calcKey.label,
        style = MaterialTheme.typography.titleMedium.copy(
          fontFamily = if (calcKey.role == NeonPillRole.NUMBER_BLUE) {
            JetBrainsMonoFontFamily
          } else {
            SpaceGroteskFontFamily
          },
          fontSize = fontSize,
          fontWeight = FontWeight.Bold,
        ),
        color = textColor,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    }
  }
}
