package com.example.calc

import java.math.BigDecimal
import java.math.MathContext
import java.math.RoundingMode
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.acos
import kotlin.math.acosh
import kotlin.math.asin
import kotlin.math.asinh
import kotlin.math.atan
import kotlin.math.atanh
import kotlin.math.cbrt
import kotlin.math.cos
import kotlin.math.cosh
import kotlin.math.exp
import kotlin.math.ln
import kotlin.math.log10
import kotlin.math.log2
import kotlin.math.pow
import kotlin.math.roundToLong
import kotlin.math.sin
import kotlin.math.sinh
import kotlin.math.sqrt
import kotlin.math.tan
import kotlin.math.tanh

enum class AngleUnit(val label: String) {
  DEG("DEG"),
  RAD("RAD"),
  GRAD("GRAD"),
}

enum class NumberFormatMode(val label: String) {
  NORMAL("Normal"),
  SCIENTIFIC("Scientific"),
  FIXED_4("Fixed (4)"),
}

sealed interface EvalResult {
  data class Success(val value: Double, val formatted: String) : EvalResult
  data class Error(val message: String) : EvalResult
}

object ScientificMathEngine {

  private const val EPSILON = 1e-12

  fun evaluate(
    rawExpression: String,
    angleUnit: AngleUnit = AngleUnit.DEG,
    ansValue: Double = 0.0,
    formatMode: NumberFormatMode = NumberFormatMode.NORMAL,
    xValue: Double? = null,
  ): EvalResult {
    val trimmed = rawExpression.trim()
    if (trimmed.isEmpty()) return EvalResult.Error("Empty")

    return try {
      val tokens = tokenize(trimmed, ansValue, xValue)
      if (tokens.isEmpty()) return EvalResult.Error("Syntax Error")
      val parser = Parser(tokens, angleUnit)
      val value = parser.parseExpression()
      if (!parser.isAtEnd()) {
        return EvalResult.Error("Syntax Error")
      }
      if (value.isNaN() || value.isInfinite()) {
        return EvalResult.Error("Math Error")
      }
      val cleaned = if (abs(value) < EPSILON) 0.0 else value
      EvalResult.Success(cleaned, formatNumber(cleaned, formatMode))
    } catch (e: MathDomainException) {
      EvalResult.Error(e.message ?: "Math Error")
    } catch (_: SyntaxException) {
      EvalResult.Error("Syntax Error")
    } catch (_: Exception) {
      EvalResult.Error("Math Error")
    }
  }

  fun formatNumber(value: Double, mode: NumberFormatMode = NumberFormatMode.NORMAL): String {
    if (value.isNaN() || value.isInfinite()) return "Math Error"
    val cleanVal = if (abs(value) < EPSILON) 0.0 else value

    return when (mode) {
      NumberFormatMode.FIXED_4 -> {
        val bd = BigDecimal.valueOf(cleanVal).setScale(4, RoundingMode.HALF_UP)
        bd.toPlainString()
      }
      NumberFormatMode.SCIENTIFIC -> {
        if (cleanVal == 0.0) "0"
        else {
          val bd = BigDecimal(cleanVal, MathContext(10, RoundingMode.HALF_UP))
          bd.toString()
        }
      }
      NumberFormatMode.NORMAL -> {
        if (cleanVal == 0.0) return "0"
        val absVal = abs(cleanVal)
        if (absVal >= 1e12 || (absVal > 0 && absVal < 1e-9)) {
          val bd = BigDecimal(cleanVal, MathContext(10, RoundingMode.HALF_UP))
          bd.stripTrailingZeros().toString()
        } else {
          // Round to 12 significant digits to eliminate IEEE-754 noise like 0.30000000000000004
          val bd = BigDecimal(cleanVal, MathContext(12, RoundingMode.HALF_UP))
            .stripTrailingZeros()
          val plain = bd.toPlainString()
          if (plain == "-0") "0" else plain
        }
      }
    }
  }

  private class SyntaxException(msg: String = "Syntax Error") : RuntimeException(msg)
  private class MathDomainException(msg: String = "Math Error") : RuntimeException(msg)

  private sealed interface Token {
    data class Num(val value: Double) : Token
    data class Op(val symbol: String) : Token
    data class Func(val name: String) : Token
    data class Postfix(val symbol: String) : Token
    data object LParen : Token
    data object RParen : Token
  }

  private fun tokenize(input: String, ansValue: Double, xValue: Double? = null): List<Token> {
    val raw = mutableListOf<Token>()
    var i = 0
    val s = input
      .replace('−', '-')
      .replace('×', '*')
      .replace('÷', '/')
      .replace(" ", "")

    while (i < s.length) {
      val c = s[i]
      when {
        c.isDigit() || c == '.' -> {
          val start = i
          var hasDot = c == '.'
          i++
          while (i < s.length && (s[i].isDigit() || (s[i] == '.' && !hasDot))) {
            if (s[i] == '.') hasDot = true
            i++
          }
          // Scientific notation like 1.2E-5 or 3E8
          if (i < s.length && (s[i] == 'E' || s[i] == 'e')) {
            val nextIsExp = (i + 1 < s.length && (s[i + 1].isDigit() ||
              ((s[i + 1] == '+' || s[i + 1] == '-') && i + 2 < s.length && s[i + 2].isDigit())))
            if (nextIsExp) {
              i++
              if (s[i] == '+' || s[i] == '-') i++
              while (i < s.length && s[i].isDigit()) i++
            }
          }
          val numStr = s.substring(start, i)
          val num = numStr.toDoubleOrNull() ?: throw SyntaxException()
          raw.add(Token.Num(num))
        }
        c == 'π' -> {
          raw.add(Token.Num(PI))
          i++
        }
        c == '√' -> {
          raw.add(Token.Func("sqrt"))
          i++
        }
        c == '∛' -> {
          raw.add(Token.Func("cbrt"))
          i++
        }
        c == 'ʸ' && i + 1 < s.length && s[i + 1] == '√' -> {
          raw.add(Token.Op("yroot"))
          i += 2
        }
        c == '(' -> {
          raw.add(Token.LParen)
          i++
        }
        c == ')' -> {
          raw.add(Token.RParen)
          i++
        }
        c == '+' || c == '-' || c == '*' || c == '/' || c == '^' -> {
          raw.add(Token.Op(c.toString()))
          i++
        }
        c == '!' || c == '%' || c == '²' || c == '³' -> {
          raw.add(Token.Postfix(c.toString()))
          i++
        }
        s.startsWith("⁻¹", i) -> {
          raw.add(Token.Postfix("⁻¹"))
          i += 2
        }
        s.startsWith("nCr", i) -> {
          raw.add(Token.Op("nCr"))
          i += 3
        }
        s.startsWith("nPr", i) -> {
          raw.add(Token.Op("nPr"))
          i += 3
        }
        s.startsWith("mod", i) -> {
          raw.add(Token.Op("mod"))
          i += 3
        }
        s.startsWith("Ans", i) -> {
          raw.add(Token.Num(ansValue))
          i += 3
        }
        s.startsWith("Ran#", i) -> {
          raw.add(Token.Num(kotlin.random.Random.nextDouble()))
          i += 4
        }
        c == 'e' -> {
          // Check if it's exp( vs Euler's constant e
          if (s.startsWith("exp", i)) {
            raw.add(Token.Func("exp"))
            i += 3
          } else {
            raw.add(Token.Num(kotlin.math.E))
            i++
          }
        }
        c.isLetter() -> {
          val start = i
          while (i < s.length && (s[i].isLetterOrDigit() || s[i] == '₂')) {
            i++
          }
          // Check inverse symbol suffix like sin⁻¹
          if (s.startsWith("⁻¹", i)) {
            i += 2
          }
          val word = s.substring(start, i)
          when (word) {
            "sin", "cos", "tan",
            "asin", "acos", "atan",
            "sin⁻¹", "cos⁻¹", "tan⁻¹",
            "sinh", "cosh", "tanh",
            "asinh", "acosh", "atanh",
            "sinh⁻¹", "cosh⁻¹", "tanh⁻¹",
            "ln", "log", "log2", "log₂",
            "sqrt", "cbrt", "abs", "exp" -> raw.add(Token.Func(word))
            "pi" -> raw.add(Token.Num(PI))
            "x", "X" -> {
              if (xValue != null) raw.add(Token.Num(xValue)) else throw SyntaxException()
            }
            "C" -> raw.add(Token.Op("nCr"))
            "P" -> raw.add(Token.Op("nPr"))
            else -> throw SyntaxException()
          }
        }
        else -> throw SyntaxException()
      }
    }

    // Insert implicit multiplication tokens where mathematically natural:
    // Num/RParen/Postfix followed by Num/LParen/Func -> insert *
    val withImplicitMul = mutableListOf<Token>()
    for (idx in raw.indices) {
      val curr = raw[idx]
      if (withImplicitMul.isNotEmpty()) {
        val prev = withImplicitMul.last()
        val prevEndsValue = prev is Token.Num || prev is Token.RParen || prev is Token.Postfix
        val currStartsValue = curr is Token.Num || curr is Token.LParen || curr is Token.Func
        if (prevEndsValue && currStartsValue) {
          withImplicitMul.add(Token.Op("*"))
        }
      }
      withImplicitMul.add(curr)
    }

    return withImplicitMul
  }

  private class Parser(
    private val tokens: List<Token>,
    private val angleUnit: AngleUnit,
  ) {
    private var pos = 0

    fun isAtEnd(): Boolean = pos >= tokens.size

    private fun peek(): Token? = tokens.getOrNull(pos)

    private fun consume(): Token = tokens[pos++]

    fun parseExpression(): Double {
      var left = parseTerm()
      while (true) {
        val t = peek()
        if (t is Token.Op && (t.symbol == "+" || t.symbol == "-")) {
          consume()
          val right = parseTerm()
          left = if (t.symbol == "+") left + right else left - right
        } else {
          break
        }
      }
      return left
    }

    private fun parseTerm(): Double {
      var left = parseCombinatoric()
      while (true) {
        val t = peek()
        if (t is Token.Op && (t.symbol == "*" || t.symbol == "/" || t.symbol == "mod")) {
          consume()
          val right = parseCombinatoric()
          left = when (t.symbol) {
            "*" -> left * right
            "/" -> {
              if (abs(right) == 0.0) throw MathDomainException("Divide by 0")
              left / right
            }
            "mod" -> {
              if (abs(right) == 0.0) throw MathDomainException("Divide by 0")
              left % right
            }
            else -> left
          }
        } else {
          break
        }
      }
      return left
    }

    private fun parseCombinatoric(): Double {
      var left = parseUnary()
      while (true) {
        val t = peek()
        if (t is Token.Op && (t.symbol == "nCr" || t.symbol == "nPr")) {
          consume()
          val right = parseUnary()
          left = if (t.symbol == "nCr") nCr(left, right) else nPr(left, right)
        } else {
          break
        }
      }
      return left
    }

    private fun parseUnary(): Double {
      val t = peek()
      if (t is Token.Op && (t.symbol == "+" || t.symbol == "-")) {
        consume()
        val value = parseUnary()
        return if (t.symbol == "-") -value else value
      }
      return parsePower()
    }

    private fun parsePower(): Double {
      val base = parsePostfix()
      val t = peek()
      if (t is Token.Op && (t.symbol == "^" || t.symbol == "yroot")) {
        consume()
        val exponent = parseUnary() // right-associative, allows 2^-3
        return if (t.symbol == "^") {
          base.pow(exponent)
        } else {
          // base yroot exponent => exponent^(1/base), e.g., 3 ʸ√ 27 = 3
          if (abs(base) == 0.0) throw MathDomainException("Math Error")
          if (exponent < 0 && abs(base % 2.0) == 1.0) {
            -((-exponent).pow(1.0 / base))
          } else {
            exponent.pow(1.0 / base)
          }
        }
      }
      return base
    }

    private fun parsePostfix(): Double {
      var value = parsePrimary()
      while (true) {
        val t = peek()
        if (t is Token.Postfix) {
          consume()
          value = when (t.symbol) {
            "!" -> factorial(value)
            "%" -> value / 100.0
            "²" -> value * value
            "³" -> value * value * value
            "⁻¹" -> {
              if (abs(value) == 0.0) throw MathDomainException("Divide by 0")
              1.0 / value
            }
            else -> throw SyntaxException()
          }
        } else {
          break
        }
      }
      return value
    }

    private fun parsePrimary(): Double {
      val t = peek() ?: throw SyntaxException()
      return when (t) {
        is Token.Num -> {
          consume()
          t.value
        }
        is Token.LParen -> {
          consume()
          val v = parseExpression()
          // Auto-close unmatched '(' at end of expression for smooth UX
          if (peek() is Token.RParen) {
            consume()
          }
          v
        }
        is Token.Func -> {
          consume()
          val arg = if (peek() is Token.LParen) {
            consume()
            val inner = parseExpression()
            if (peek() is Token.RParen) consume()
            inner
          } else {
            parseUnary()
          }
          applyFunction(t.name, arg)
        }
        else -> throw SyntaxException()
      }
    }

    private fun toRadians(angle: Double): Double = when (angleUnit) {
      AngleUnit.DEG -> Math.toRadians(angle)
      AngleUnit.RAD -> angle
      AngleUnit.GRAD -> angle * PI / 200.0
    }

    private fun fromRadians(radians: Double): Double = when (angleUnit) {
      AngleUnit.DEG -> Math.toDegrees(radians)
      AngleUnit.RAD -> radians
      AngleUnit.GRAD -> radians * 200.0 / PI
    }

    private fun applyFunction(name: String, x: Double): Double {
      return when (name) {
        "sin" -> sin(toRadians(x))
        "cos" -> cos(toRadians(x))
        "tan" -> {
          val rad = toRadians(x)
          if (abs(cos(rad)) < 1e-12) throw MathDomainException("Undefined")
          tan(rad)
        }
        "asin", "sin⁻¹" -> {
          if (x < -1.0 || x > 1.0) throw MathDomainException("Domain Error")
          fromRadians(asin(x))
        }
        "acos", "cos⁻¹" -> {
          if (x < -1.0 || x > 1.0) throw MathDomainException("Domain Error")
          fromRadians(acos(x))
        }
        "atan", "tan⁻¹" -> fromRadians(atan(x))
        "sinh" -> sinh(x)
        "cosh" -> cosh(x)
        "tanh" -> tanh(x)
        "asinh", "sinh⁻¹" -> asinh(x)
        "acosh", "cosh⁻¹" -> {
          if (x < 1.0) throw MathDomainException("Domain Error")
          acosh(x)
        }
        "atanh", "tanh⁻¹" -> {
          if (x <= -1.0 || x >= 1.0) throw MathDomainException("Domain Error")
          atanh(x)
        }
        "ln" -> {
          if (x <= 0.0) throw MathDomainException("Domain Error")
          ln(x)
        }
        "log" -> {
          if (x <= 0.0) throw MathDomainException("Domain Error")
          log10(x)
        }
        "log2", "log₂" -> {
          if (x <= 0.0) throw MathDomainException("Domain Error")
          log2(x)
        }
        "sqrt" -> {
          if (x < 0.0) throw MathDomainException("Domain Error")
          sqrt(x)
        }
        "cbrt" -> cbrt(x)
        "exp" -> exp(x)
        "abs" -> abs(x)
        else -> throw SyntaxException()
      }
    }

    private fun factorial(n: Double): Double {
      if (n < 0 || n > 170 || abs(n - n.roundToLong()) > 1e-9) {
        throw MathDomainException("Domain Error")
      }
      val intN = n.roundToLong().toInt()
      var result = 1.0
      for (k in 2..intN) {
        result *= k
      }
      return result
    }

    private fun nPr(nVal: Double, rVal: Double): Double {
      val n = validateCombinatoricInt(nVal)
      val r = validateCombinatoricInt(rVal)
      if (r > n) throw MathDomainException("Domain Error")
      var res = 1.0
      for (k in 0 until r) {
        res *= (n - k)
      }
      return res
    }

    private fun nCr(nVal: Double, rVal: Double): Double {
      val n = validateCombinatoricInt(nVal)
      val r = validateCombinatoricInt(rVal)
      if (r > n) throw MathDomainException("Domain Error")
      val effectiveR = minOf(r, n - r)
      var res = 1.0
      for (k in 1..effectiveR) {
        res = res * (n - effectiveR + k) / k
      }
      return res
    }

    private fun validateCombinatoricInt(v: Double): Int {
      if (v < 0 || v > 170 || abs(v - v.roundToLong()) > 1e-9) {
        throw MathDomainException("Domain Error")
      }
      return v.roundToLong().toInt()
    }
  }
}
