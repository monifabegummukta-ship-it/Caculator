package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.AutoGraph
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.ai.AiSolverViewModel
import com.example.ai.configureAppCheck
import com.example.data.AppPreferencesRepository
import com.example.ui.AiSolverScreen
import com.example.ui.CalculatorScreen
import com.example.ui.CalculatorUiState
import com.example.ui.CalculatorViewModel
import com.example.ui.GraphScreen
import com.example.ui.HistoryScreen
import com.example.ui.SettingsScreen
import com.example.ui.ThemeScreen
import com.example.ui.WelcomeScreen
import com.example.ui.theme.LocalNeonExtras
import com.example.ui.theme.SciCalcTheme

object AppRoutes {
  const val WELCOME = "welcome"
  const val MAIN = "main"
}

enum class MainTab(
  val label: String,
  val icon: ImageVector,
  val tag: String,
) {
  CALCULATOR("Calc", Icons.Rounded.Calculate, "tab_calculator"),
  AI_SOLVER("AI", Icons.Rounded.AutoAwesome, "tab_ai"),
  GRAPH("Graph", Icons.Rounded.AutoGraph, "tab_graph"),
  HISTORY("History", Icons.Rounded.History, "tab_history"),
  SETTINGS("Settings", Icons.Rounded.Settings, "tab_settings"),
  THEME("Theme", Icons.Rounded.Palette, "tab_theme"),
}

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)

    // Configure Firebase App Check with launch intent before any UI or ViewModel creation.
    configureAppCheck(this, intent)

    enableEdgeToEdge()
    val repository = AppPreferencesRepository(applicationContext)
    setContent {
      SciCalcApp(repository = repository)
    }
  }
}

@Composable
fun SciCalcApp(repository: AppPreferencesRepository) {
  val factory = remember(repository) { CalculatorViewModel.Factory(repository) }
  val viewModel: CalculatorViewModel = viewModel(factory = factory)
  val aiViewModel: AiSolverViewModel = viewModel()
  val uiState by viewModel.uiState.collectAsStateWithLifecycle()

  SciCalcTheme(themeMode = uiState.prefs.themeMode) {
    if (!uiState.prefs.isLoaded) {
      Box(
        modifier = Modifier
          .fillMaxSize()
          .background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.Center,
      ) {
        CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
      }
      return@SciCalcTheme
    }

    val navController = rememberNavController()
    val startDestination = remember {
      if (uiState.prefs.hasCompletedWelcome) {
        AppRoutes.MAIN
      } else {
        AppRoutes.WELCOME
      }
    }

    NavHost(
      navController = navController,
      startDestination = startDestination,
    ) {
      composable(AppRoutes.WELCOME) {
        WelcomeScreen(
          onSubscribeAndEnter = {
            viewModel.completeWelcomeGate()
            navController.navigate(AppRoutes.MAIN) {
              popUpTo(AppRoutes.WELCOME) { inclusive = true }
            }
          },
        )
      }

      composable(AppRoutes.MAIN) {
        MainShell(
          uiState = uiState,
          viewModel = viewModel,
          aiViewModel = aiViewModel,
          onOpenWelcome = {
            viewModel.replayWelcomeGate()
            navController.navigate(AppRoutes.WELCOME) {
              popUpTo(AppRoutes.MAIN) { inclusive = true }
            }
          },
        )
      }
    }
  }
}

@Composable
private fun MainShell(
  uiState: CalculatorUiState,
  viewModel: CalculatorViewModel,
  aiViewModel: AiSolverViewModel,
  onOpenWelcome: () -> Unit,
) {
  var currentTab by rememberSaveable { mutableStateOf(MainTab.CALCULATOR) }

  BackHandler(enabled = currentTab != MainTab.CALCULATOR) {
    currentTab = MainTab.CALCULATOR
  }

  Scaffold(
    modifier = Modifier.fillMaxSize(),
    containerColor = MaterialTheme.colorScheme.background,
    contentWindowInsets = WindowInsets(0, 0, 0, 0),
    bottomBar = {
      CosmicBottomNavigationBar(
        currentTab = currentTab,
        onSelectTab = { currentTab = it },
      )
    },
  ) { innerPadding ->
    Box(
      modifier = Modifier
        .fillMaxSize()
        .padding(innerPadding)
        .statusBarsPadding(),
    ) {
      Crossfade(targetState = currentTab, label = "main_tab_crossfade") { tab ->
        when (tab) {
          MainTab.CALCULATOR -> CalculatorScreen(
            uiState = uiState,
            viewModel = viewModel,
            onOpenWelcome = onOpenWelcome,
            onOpenAi = {
              val expr = uiState.expression.trim()
              currentTab = MainTab.AI_SOLVER
              if (expr.isNotEmpty()) {
                aiViewModel.askExpressionFromCalculator(expr, uiState.prefs.angleUnit)
              }
            },
          )
          MainTab.AI_SOLVER -> AiSolverScreen(
            aiViewModel = aiViewModel,
            currentExpression = uiState.expression,
            angleUnit = uiState.prefs.angleUnit,
          )
          MainTab.GRAPH -> GraphScreen(
            angleUnit = uiState.prefs.angleUnit,
          )
          MainTab.HISTORY -> HistoryScreen(
            history = uiState.prefs.history,
            onBack = null,
            onSelectExpression = { expr ->
              viewModel.loadHistoryExpression(expr)
              currentTab = MainTab.CALCULATOR
            },
            onClearHistory = { viewModel.clearHistory() },
          )
          MainTab.SETTINGS -> SettingsScreen(
            prefs = uiState.prefs,
            viewModel = viewModel,
            onBack = null,
            onOpenWelcome = onOpenWelcome,
          )
          MainTab.THEME -> ThemeScreen(
            selectedTheme = uiState.prefs.themeMode,
            onSelectTheme = { viewModel.setThemeMode(it) },
          )
        }
      }
    }
  }
}

@Composable
private fun CosmicBottomNavigationBar(
  currentTab: MainTab,
  onSelectTab: (MainTab) -> Unit,
) {
  val extras = LocalNeonExtras.current
  val barBg = if (extras.isDark) {
    Color(0xFF040714)
  } else {
    MaterialTheme.colorScheme.surface
  }

  Box(
    modifier = Modifier
      .fillMaxWidth()
      .background(barBg)
      .border(
        width = 0.8.dp,
        brush = Brush.horizontalGradient(extras.displayBorderColors),
        shape = RectangleShape,
      )
      .navigationBarsPadding()
      .padding(horizontal = 4.dp, vertical = 6.dp),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(3.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      MainTab.entries.forEach { tab ->
        val selected = tab == currentTab
        val itemShape = RoundedCornerShape(14.dp)

        val itemModifier = if (selected) {
          Modifier
            .weight(1f)
            .heightIn(min = 56.dp)
            .clip(itemShape)
            .background(
              Brush.verticalGradient(
                listOf(
                  extras.accentKeyTop.copy(alpha = 0.38f),
                  extras.accentKeyBottom.copy(alpha = 0.55f),
                ),
              ),
            )
            .border(
              width = 1.2.dp,
              brush = Brush.horizontalGradient(
                listOf(extras.accentBorder, extras.atomGlowPrimary),
              ),
              shape = itemShape,
            )
        } else {
          Modifier
            .weight(1f)
            .heightIn(min = 56.dp)
            .clip(itemShape)
        }

        Column(
          modifier = itemModifier
            .clickable { onSelectTab(tab) }
            .padding(vertical = 6.dp, horizontal = 2.dp)
            .testTag(tab.tag),
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.Center,
        ) {
          Icon(
            imageVector = tab.icon,
            contentDescription = tab.label,
            tint = if (selected) {
              if (extras.isDark) Color.White else MaterialTheme.colorScheme.primary
            } else {
              MaterialTheme.colorScheme.onSurfaceVariant
            },
            modifier = Modifier.size(21.dp),
          )
          Spacer(modifier = Modifier.height(2.dp))
          Text(
            text = tab.label,
            style = MaterialTheme.typography.labelSmall.copy(
              fontSize = 10.sp,
              fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            ),
            color = if (selected) {
              if (extras.isDark) extras.accentBorder else MaterialTheme.colorScheme.primary
            } else {
              MaterialTheme.colorScheme.onSurfaceVariant
            },
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        }
      }
    }
  }
}
