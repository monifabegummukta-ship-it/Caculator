package com.example

import com.example.calc.AngleUnit
import com.example.calc.EvalResult
import com.example.calc.NumberFormatMode
import com.example.calc.ScientificMathEngine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ScientificMathEngineTest {

  private fun evalOk(
    expr: String,
    unit: AngleUnit = AngleUnit.DEG,
    ans: Double = 0.0,
    format: NumberFormatMode = NumberFormatMode.NORMAL,
  ): String {
    val result = ScientificMathEngine.evaluate(expr, unit, ans, format)
    assertTrue("Expected Success for '$expr', got $result", result is EvalResult.Success)
    return (result as EvalResult.Success).formatted
  }

  private fun evalErr(expr: String, unit: AngleUnit = AngleUnit.DEG) {
    val result = ScientificMathEngine.evaluate(expr, unit)
    assertTrue("Expected Error for '$expr', got $result", result is EvalResult.Error)
  }

  @Test
  fun basicArithmeticAndPrecedence() {
    assertEquals("14", evalOk("2+3×4"))
    assertEquals("20", evalOk("(2+3)×4"))
    assertEquals("2.5", evalOk("5÷2"))
    assertEquals("2", evalOk("17mod5"))
    assertEquals("0.25", evalOk("25%"))
  }

  @Test
  fun trigDegRadGrad() {
    assertEquals("0.5", evalOk("sin(30)", AngleUnit.DEG))
    assertEquals("0", evalOk("cos(90)", AngleUnit.DEG))
    assertEquals("1", evalOk("tan(45)", AngleUnit.DEG))
    assertEquals("90", evalOk("sin⁻¹(1)", AngleUnit.DEG))
    assertEquals("1", evalOk("sin(π÷2)", AngleUnit.RAD))
    assertEquals("1", evalOk("sin(100)", AngleUnit.GRAD))
    evalErr("tan(90)", AngleUnit.DEG)
  }

  @Test
  fun hyperbolicAndLogs() {
    assertEquals("0", evalOk("sinh(0)"))
    assertEquals("1", evalOk("cosh(0)"))
    assertEquals("0", evalOk("tanh(0)"))
    assertEquals("2", evalOk("log(100)"))
    assertEquals("3", evalOk("log₂(8)"))
    assertEquals("1", evalOk("ln(e)"))
  }

  @Test
  fun powersRootsCombinatoricsAndPostfix() {
    assertEquals("8", evalOk("2^3"))
    assertEquals("512", evalOk("2^3^2"))
    assertEquals("3", evalOk("3ʸ√27"))
    assertEquals("5", evalOk("√(25)"))
    assertEquals("3", evalOk("∛(27)"))
    assertEquals("120", evalOk("5!"))
    assertEquals("10", evalOk("5nCr2"))
    assertEquals("20", evalOk("5nPr2"))
    assertEquals("9", evalOk("3²"))
    assertEquals("27", evalOk("3³"))
    assertEquals("0.25", evalOk("4⁻¹"))
    assertEquals("7", evalOk("abs(−7)"))
  }

  @Test
  fun implicitMultiplicationAndAns() {
    assertEquals("12", evalOk("2(3+3)"))
    assertEquals("25", evalOk("Ans+5", ans = 20.0))
    assertEquals("0", evalOk("sin(30)-0.5"))
    evalErr("5÷0")
    evalErr("ln(−2)")
  }

  @Test
  fun graphVariableAndScientificNotation() {
    assertEquals("2000", evalOk("2E3"))
    assertEquals("0.002", evalOk("2E−3"))
    val fx = ScientificMathEngine.evaluate("sin(x) + √(16)", AngleUnit.DEG, xValue = 30.0)
    assertTrue(fx is EvalResult.Success)
    assertEquals("4.5", (fx as EvalResult.Success).formatted)
  }
}
