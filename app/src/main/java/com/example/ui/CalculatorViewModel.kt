package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.calc.AngleUnit
import com.example.calc.EvalResult
import com.example.calc.NumberFormatMode
import com.example.calc.ScientificMathEngine
import com.example.data.AppPreferencesRepository
import com.example.data.CalculationHistoryItem
import com.example.data.UserPreferencesState
import com.example.ui.theme.AppThemeMode
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class CalculatorInputState(
  val expression: String = "",
  val committedResult: String = "",
  val isResultCommitted: Boolean = false,
  val errorMessage: String? = null,
  val isShiftActive: Boolean = false,
  val isHypActive: Boolean = false,
)

data class CalculatorUiState(
  val prefs: UserPreferencesState = UserPreferencesState(),
  val expression: String = "",
  val displayOutput: String = "",
  val isError: Boolean = false,
  val isResultCommitted: Boolean = false,
  val isShiftActive: Boolean = false,
  val isHypActive: Boolean = false,
)

class CalculatorViewModel(
  private val repository: AppPreferencesRepository,
) : ViewModel() {

  private val inputState = MutableStateFlow(CalculatorInputState())

  val uiState: StateFlow<CalculatorUiState> = combine(
    repository.preferencesFlow,
    inputState,
  ) { prefs, input ->
    val liveOutput: Pair<String, Boolean> = when {
      input.errorMessage != null -> input.errorMessage to true
      input.isResultCommitted -> input.committedResult to false
      input.expression.isBlank() -> "" to false
      !prefs.livePreviewEnabled -> "" to false
      else -> {
        when (
          val eval = ScientificMathEngine.evaluate(
            rawExpression = input.expression,
            angleUnit = prefs.angleUnit,
            ansValue = prefs.lastAnswer,
            formatMode = prefs.numberFormat,
          )
        ) {
          is EvalResult.Success -> eval.formatted to false
          is EvalResult.Error -> "" to false
        }
      }
    }

    CalculatorUiState(
      prefs = prefs,
      expression = input.expression,
      displayOutput = liveOutput.first,
      isError = liveOutput.second,
      isResultCommitted = input.isResultCommitted,
      isShiftActive = input.isShiftActive,
      isHypActive = input.isHypActive,
    )
  }.stateIn(
    scope = viewModelScope,
    started = SharingStarted.WhileSubscribed(5_000),
    initialValue = CalculatorUiState(),
  )

  fun completeWelcomeGate() {
    viewModelScope.launch {
      repository.setWelcomeCompleted(true)
    }
  }

  fun replayWelcomeGate() {
    viewModelScope.launch {
      repository.setWelcomeCompleted(false)
    }
  }

  fun toggleShift() {
    inputState.update { it.copy(isShiftActive = !it.isShiftActive) }
  }

  fun toggleHyp() {
    inputState.update { it.copy(isHypActive = !it.isHypActive) }
  }

  fun cycleAngleUnit() {
    val current = uiState.value.prefs.angleUnit
    val next = when (current) {
      AngleUnit.DEG -> AngleUnit.RAD
      AngleUnit.RAD -> AngleUnit.GRAD
      AngleUnit.GRAD -> AngleUnit.DEG
    }
    setAngleUnit(next)
  }

  fun setAngleUnit(unit: AngleUnit) {
    viewModelScope.launch { repository.setAngleUnit(unit) }
  }

  fun setNumberFormat(mode: NumberFormatMode) {
    viewModelScope.launch { repository.setNumberFormat(mode) }
  }

  fun setHapticEnabled(enabled: Boolean) {
    viewModelScope.launch { repository.setHapticEnabled(enabled) }
  }

  fun setLivePreviewEnabled(enabled: Boolean) {
    viewModelScope.launch { repository.setLivePreviewEnabled(enabled) }
  }

  fun setThemeMode(mode: AppThemeMode) {
    viewModelScope.launch { repository.setThemeMode(mode) }
  }

  fun appendDigitOrConstant(token: String) {
    inputState.update { state ->
      val base = if (state.isResultCommitted) "" else state.expression
      state.copy(
        expression = base + token,
        committedResult = "",
        isResultCommitted = false,
        errorMessage = null,
      )
    }
  }

  fun appendScientificE() {
    inputState.update { state ->
      val base = if (state.isResultCommitted) "" else state.expression
      val token = if (base.lastOrNull()?.isDigit() == true) "E" else "e"
      state.copy(
        expression = base + token,
        committedResult = "",
        isResultCommitted = false,
        errorMessage = null,
      )
    }
  }

  fun appendFunction(funcPrefix: String) {
    inputState.update { state ->
      val base = if (state.isResultCommitted) "" else state.expression
      state.copy(
        expression = base + funcPrefix,
        committedResult = "",
        isResultCommitted = false,
        errorMessage = null,
        isShiftActive = false,
      )
    }
  }

  fun appendOperator(op: String) {
    inputState.update { state ->
      val base = if (state.isResultCommitted) "Ans" else state.expression
      // Replace trailing binary operator if user taps another binary operator
      val binaryOps = listOf("+", "−", "×", "÷", "^", "mod", "nCr", "nPr", "ʸ√")
      val nextExpr = if (base.isEmpty() && op != "−") {
        base
      } else {
        val matchedTrailing = binaryOps.firstOrNull { base.endsWith(it) }
        if (matchedTrailing != null && op != "−") {
          base.dropLast(matchedTrailing.length) + op
        } else {
          base + op
        }
      }
      state.copy(
        expression = nextExpr,
        committedResult = "",
        isResultCommitted = false,
        errorMessage = null,
        isShiftActive = false,
      )
    }
  }

  fun appendPostfix(postfix: String) {
    inputState.update { state ->
      val base = if (state.isResultCommitted) "Ans" else state.expression
      if (base.isEmpty()) return@update state
      state.copy(
        expression = base + postfix,
        committedResult = "",
        isResultCommitted = false,
        errorMessage = null,
        isShiftActive = false,
      )
    }
  }

  fun toggleNegate() {
    inputState.update { state ->
      val expr = if (state.isResultCommitted) "Ans" else state.expression
      if (expr.isEmpty()) {
        return@update state.copy(expression = "−", isResultCommitted = false, errorMessage = null)
      }
      if (expr.startsWith("−(") && expr.endsWith(")")) {
        return@update state.copy(
          expression = expr.drop(2).dropLast(1),
          isResultCommitted = false,
          errorMessage = null,
        )
      }
      if (expr.startsWith("−")) {
        return@update state.copy(
          expression = expr.drop(1),
          isResultCommitted = false,
          errorMessage = null,
        )
      }
      state.copy(
        expression = "−($expr)",
        isResultCommitted = false,
        errorMessage = null,
      )
    }
  }

  fun backspace() {
    inputState.update { state ->
      if (state.errorMessage != null) {
        return@update state.copy(errorMessage = null)
      }
      if (state.isResultCommitted) {
        return@update CalculatorInputState()
      }
      val expr = state.expression
      if (expr.isEmpty()) return@update state

      val multiTokens = listOf(
        "sinh⁻¹(", "cosh⁻¹(", "tanh⁻¹(",
        "sin⁻¹(", "cos⁻¹(", "tan⁻¹(",
        "sinh(", "cosh(", "tanh(",
        "sin(", "cos(", "tan(",
        "log₂(", "log(", "ln(",
        "abs(", "10^(", "2^(", "e^(",
        "√(", "∛(", "Ran#", "Ans",
        "nCr", "nPr", "mod", "ʸ√", "⁻¹",
      )
      val matched = multiTokens.firstOrNull { expr.endsWith(it) }
      val next = if (matched != null) expr.dropLast(matched.length) else expr.dropLast(1)
      state.copy(expression = next, errorMessage = null)
    }
  }

  fun clearAll() {
    inputState.value = CalculatorInputState()
  }

  fun evaluateExpression() {
    val snapshot = uiState.value
    val expr = snapshot.expression.trim()
    if (expr.isEmpty()) return

    val result = ScientificMathEngine.evaluate(
      rawExpression = expr,
      angleUnit = snapshot.prefs.angleUnit,
      ansValue = snapshot.prefs.lastAnswer,
      formatMode = snapshot.prefs.numberFormat,
    )

    when (result) {
      is EvalResult.Success -> {
        inputState.update {
          it.copy(
            committedResult = result.formatted,
            isResultCommitted = true,
            errorMessage = null,
            isShiftActive = false,
          )
        }
        val item = CalculationHistoryItem(
          id = System.currentTimeMillis(),
          expression = expr,
          result = result.formatted,
          angleUnit = snapshot.prefs.angleUnit,
          timestampMs = System.currentTimeMillis(),
        )
        viewModelScope.launch {
          repository.saveCalculation(item, result.value)
        }
      }
      is EvalResult.Error -> {
        inputState.update {
          it.copy(
            errorMessage = result.message,
            isResultCommitted = false,
          )
        }
      }
    }
  }

  fun memoryClear() {
    viewModelScope.launch { repository.updateMemory(0.0, false) }
  }

  fun memoryRecall() {
    val prefs = uiState.value.prefs
    if (!prefs.hasMemory) return
    val formatted = ScientificMathEngine.formatNumber(prefs.memoryValue, prefs.numberFormat)
    appendDigitOrConstant(formatted)
  }

  fun memoryAdd(subtract: Boolean = false) {
    val snapshot = uiState.value
    val currentVal: Double? = when {
      snapshot.isResultCommitted -> {
        (ScientificMathEngine.evaluate(
          snapshot.expression,
          snapshot.prefs.angleUnit,
          snapshot.prefs.lastAnswer,
          snapshot.prefs.numberFormat,
        ) as? EvalResult.Success)?.value
      }
      snapshot.expression.isNotBlank() -> {
        (ScientificMathEngine.evaluate(
          snapshot.expression,
          snapshot.prefs.angleUnit,
          snapshot.prefs.lastAnswer,
          snapshot.prefs.numberFormat,
        ) as? EvalResult.Success)?.value
      }
      else -> snapshot.prefs.lastAnswer
    }
    if (currentVal != null) {
      val updated = if (subtract) {
        snapshot.prefs.memoryValue - currentVal
      } else {
        snapshot.prefs.memoryValue + currentVal
      }
      viewModelScope.launch {
        repository.updateMemory(updated, true)
      }
    }
  }

  fun loadHistoryExpression(expression: String) {
    inputState.value = CalculatorInputState(
      expression = expression,
      isResultCommitted = false,
      errorMessage = null,
    )
  }

  fun clearHistory() {
    viewModelScope.launch { repository.clearHistory() }
  }

  class Factory(
    private val repository: AppPreferencesRepository,
  ) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
      return CalculatorViewModel(repository) as T
    }
  }
}
