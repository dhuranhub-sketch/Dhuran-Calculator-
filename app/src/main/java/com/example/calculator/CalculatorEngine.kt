package com.example.calculator

import com.example.data.DecimalPlacesOption
import java.math.BigDecimal
import java.math.MathContext
import java.math.RoundingMode
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.Locale
import kotlin.math.abs
import kotlin.math.acos
import kotlin.math.asin
import kotlin.math.atan
import kotlin.math.cbrt
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.ln
import kotlin.math.log10
import kotlin.math.pow
import kotlin.math.roundToLong
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.math.tan

enum class AngleMode {
  DEG,
  RAD,
}

sealed interface EvalResult {
  data class Success(val value: BigDecimal, val formatted: String, val rawPlain: String) :
    EvalResult

  data object DivideByZero : EvalResult

  data object DomainError : EvalResult

  data object Invalid : EvalResult

  data object Empty : EvalResult
}

object CalculatorEngine {
  private val mathContext = MathContext(15, RoundingMode.HALF_UP)
  private val transcendentalContext = MathContext(12, RoundingMode.HALF_UP)
  private val displaySymbols = DecimalFormatSymbols(Locale.US)

  private val prefixFunctions =
    listOf(
      "sin⁻¹(",
      "cos⁻¹(",
      "tan⁻¹(",
      "sin(",
      "cos(",
      "tan(",
      "log(",
      "ln(",
      "abs(",
      "√(",
      "∛(",
    )

  fun evaluate(
    expression: String,
    angleMode: AngleMode = AngleMode.DEG,
    ansValue: BigDecimal = BigDecimal.ZERO,
    decimalPlaces: DecimalPlacesOption = DecimalPlacesOption.AUTO,
  ): EvalResult {
    val trimmed = expression.trim()
    if (trimmed.isEmpty()) return EvalResult.Empty

    val prepared = prepareForEvaluation(trimmed)
    if (prepared.isEmpty()) return EvalResult.Empty

    val tokens = tokenize(prepared) ?: return EvalResult.Invalid
    if (tokens.isEmpty()) return EvalResult.Empty

    return try {
      val parser = Parser(tokens, angleMode, ansValue)
      val value = parser.parse()
      if (!parser.isAtEnd()) return EvalResult.Invalid
      val normalized = normalizeBigDecimal(value)
      val displayValue = applyDecimalPrecision(normalized, decimalPlaces)
      EvalResult.Success(
        value = normalized,
        formatted = formatForDisplay(displayValue),
        rawPlain = displayValue.toPlainString(),
      )
    } catch (_: DivideByZeroException) {
      EvalResult.DivideByZero
    } catch (_: DomainException) {
      EvalResult.DomainError
    } catch (_: ArithmeticException) {
      EvalResult.DomainError
    } catch (_: Exception) {
      EvalResult.Invalid
    }
  }

  private fun prepareForEvaluation(expr: String): String {
    var current = expr
    // Strip trailing incomplete binary operators or open parens for live preview
    while (current.isNotEmpty()) {
      current =
        when {
          current.endsWith("mod") -> current.dropLast(3)
          current.endsWith("ʸ√") -> current.dropLast(2)
          isBinaryOperatorChar(current.last()) -> current.dropLast(1)
          current == "−" -> ""
          else -> break
        }
    }
    if (current.isEmpty()) return ""

    // Auto-close unmatched parentheses so e.g. sin(30 previews & evaluates cleanly
    val openCount = current.count { it == '(' }
    val closeCount = current.count { it == ')' }
    if (openCount > closeCount) {
      val sb = StringBuilder(current)
      repeat(openCount - closeCount) { sb.append(')') }
      current = sb.toString()
    }
    return current
  }

  fun formatExpressionForDisplay(expression: String): String {
    if (expression.isEmpty()) return ""
    val sb = StringBuilder()
    var i = 0
    while (i < expression.length) {
      when {
        expression.startsWith("mod", i) -> {
          sb.append(" mod ")
          i += 3
        }
        expression.startsWith("ʸ√", i) -> {
          sb.append(" ʸ√ ")
          i += 2
        }
        expression[i] == '+' || expression[i] == '×' || expression[i] == '÷' -> {
          sb.append(' ').append(expression[i]).append(' ')
          i++
        }
        expression[i] == '−' -> {
          val isUnary =
            i == 0 ||
              expression[i - 1] == '(' ||
              expression[i - 1] == '^' ||
              isBinaryOperatorChar(expression[i - 1]) ||
              (i >= 3 && expression.startsWith("mod", i - 3)) ||
              (i >= 2 && expression.startsWith("ʸ√", i - 2))
          if (isUnary) {
            sb.append('−')
          } else {
            sb.append(" − ")
          }
          i++
        }
        else -> {
          sb.append(expression[i])
          i++
        }
      }
    }
    return sb.toString().replace("  ", " ").trim()
  }

  fun isBinaryOperatorChar(ch: Char): Boolean =
    ch == '+' || ch == '−' || ch == '×' || ch == '÷' || ch == '^'

  fun endsWithBinaryOperator(expr: String): Boolean {
    if (expr.isEmpty()) return false
    return isBinaryOperatorChar(expr.last()) ||
      expr.endsWith("mod") ||
      expr.endsWith("ʸ√")
  }

  fun endsWithValue(expr: String): Boolean {
    if (expr.isEmpty()) return false
    val last = expr.last()
    return last.isDigit() ||
      last == '.' ||
      last == ')' ||
      last == 'π' ||
      last == 'e' ||
      last == '%' ||
      last == '!' ||
      last == '²' ||
      last == '³' ||
      expr.endsWith("Ans")
  }

  fun dropLastToken(expr: String): String {
    if (expr.isEmpty()) return ""
    for (fn in prefixFunctions) {
      if (expr.endsWith(fn)) return expr.dropLast(fn.length)
    }
    if (expr.endsWith("10^(")) return expr.dropLast(4)
    if (expr.endsWith("e^(")) return expr.dropLast(3)
    if (expr.endsWith("Ans")) return expr.dropLast(3)
    if (expr.endsWith("mod")) return expr.dropLast(3)
    if (expr.endsWith("ʸ√")) return expr.dropLast(2)
    return expr.dropLast(1)
  }

  private sealed interface Token {
    data class Number(val value: BigDecimal) : Token

    data object Pi : Token

    data object Euler : Token

    data object Ans : Token

    data class Func(val name: String) : Token

    data class BinaryOp(val op: String) : Token

    data class PostfixOp(val op: Char) : Token

    data object LParen : Token

    data object RParen : Token
  }

  private fun tokenize(expr: String): List<Token>? {
    val tokens = mutableListOf<Token>()
    var i = 0
    while (i < expr.length) {
      val ch = expr[i]
      if (ch == ' ') {
        i++
        continue
      }

      // Check named functions first
      val matchedFunc = prefixFunctions.firstOrNull { expr.startsWith(it, i) }
      if (matchedFunc != null) {
        if (shouldInsertImplicitMultiply(tokens)) tokens.add(Token.BinaryOp("×"))
        tokens.add(Token.Func(matchedFunc.dropLast(1)))
        tokens.add(Token.LParen)
        i += matchedFunc.length
        continue
      }

      if (expr.startsWith("Ans", i)) {
        if (shouldInsertImplicitMultiply(tokens)) tokens.add(Token.BinaryOp("×"))
        tokens.add(Token.Ans)
        i += 3
        continue
      }

      if (expr.startsWith("mod", i)) {
        tokens.add(Token.BinaryOp("mod"))
        i += 3
        continue
      }

      if (expr.startsWith("ʸ√", i)) {
        tokens.add(Token.BinaryOp("ʸ√"))
        i += 2
        continue
      }

      when {
        ch.isDigit() || ch == '.' -> {
          if (shouldInsertImplicitMultiply(tokens)) tokens.add(Token.BinaryOp("×"))
          val start = i
          var hasDot = false
          var digits = 0
          while (i < expr.length && (expr[i].isDigit() || expr[i] == '.')) {
            if (expr[i] == '.') {
              if (hasDot) return null
              hasDot = true
            } else {
              digits++
            }
            i++
          }
          if (digits == 0) return null
          val num = expr.substring(start, i).toBigDecimalOrNull() ?: return null
          tokens.add(Token.Number(num))
        }
        ch == 'π' -> {
          if (shouldInsertImplicitMultiply(tokens)) tokens.add(Token.BinaryOp("×"))
          tokens.add(Token.Pi)
          i++
        }
        ch == 'e' -> {
          if (shouldInsertImplicitMultiply(tokens)) tokens.add(Token.BinaryOp("×"))
          tokens.add(Token.Euler)
          i++
        }
        ch == '(' -> {
          if (shouldInsertImplicitMultiply(tokens)) tokens.add(Token.BinaryOp("×"))
          tokens.add(Token.LParen)
          i++
        }
        ch == ')' -> {
          tokens.add(Token.RParen)
          i++
        }
        ch == '+' || ch == '−' || ch == '×' || ch == '÷' || ch == '^' -> {
          tokens.add(Token.BinaryOp(ch.toString()))
          i++
        }
        ch == '%' || ch == '!' || ch == '²' || ch == '³' -> {
          tokens.add(Token.PostfixOp(ch))
          i++
        }
        else -> return null
      }
    }
    return tokens
  }

  private fun shouldInsertImplicitMultiply(tokens: List<Token>): Boolean {
    val last = tokens.lastOrNull() ?: return false
    return last is Token.Number ||
      last is Token.Pi ||
      last is Token.Euler ||
      last is Token.Ans ||
      last is Token.RParen ||
      last is Token.PostfixOp
  }

  private class DivideByZeroException : RuntimeException()

  private class DomainException : RuntimeException()

  private data class ExprResult(val value: BigDecimal, val isPercentLiteral: Boolean = false)

  private class Parser(
    private val tokens: List<Token>,
    private val angleMode: AngleMode,
    private val ansValue: BigDecimal,
  ) {
    private var pos = 0

    fun isAtEnd(): Boolean = pos >= tokens.size

    fun parse(): BigDecimal = parseAddSub()

    // + and - (with smart A ± B% handling)
    private fun parseAddSub(): BigDecimal {
      var left = parseMulDivMod()
      while (pos < tokens.size) {
        val op = (tokens[pos] as? Token.BinaryOp)?.op
        if (op == "+" || op == "−") {
          pos++
          val rightTerm = parseMulDivModWithPercentCheck()
          val rhs =
            if (rightTerm.isPercentLiteral) {
              // Smart percent: 200 + 10% = 220
              left.multiply(rightTerm.value, mathContext)
            } else {
              rightTerm.value
            }
          left =
            if (op == "+") {
              left.add(rhs, mathContext)
            } else {
              left.subtract(rhs, mathContext)
            }
        } else {
          break
        }
      }
      return left
    }

    private fun parseMulDivModWithPercentCheck(): ExprResult {
      // Check if the entire multiplicative term is a single primary followed by '%'
      val savedPos = pos
      val firstPrimary = parseUnaryRaw(allowPercent = false)
      if (pos < tokens.size && tokens[pos] == Token.PostfixOp('%')) {
        val afterPct = tokens.getOrNull(pos + 1)
        val isStandalonePercentTerm =
          afterPct == null ||
            afterPct == Token.RParen ||
            (afterPct is Token.BinaryOp && (afterPct.op == "+" || afterPct.op == "−"))
        if (isStandalonePercentTerm) {
          pos++ // consume '%'
          return ExprResult(
            value = firstPrimary.divide(BigDecimal(100), mathContext),
            isPercentLiteral = true,
          )
        }
      }
      pos = savedPos
      return ExprResult(parseMulDivMod(), isPercentLiteral = false)
    }

    private fun parseMulDivMod(): BigDecimal {
      var left = parseUnary()
      while (pos < tokens.size) {
        val op = (tokens[pos] as? Token.BinaryOp)?.op
        if (op == "×" || op == "÷" || op == "mod") {
          pos++
          val right = parseUnary()
          left =
            when (op) {
              "×" -> left.multiply(right, mathContext)
              "÷" -> {
                if (right.compareTo(BigDecimal.ZERO) == 0) throw DivideByZeroException()
                left.divide(right, mathContext)
              }
              "mod" -> {
                if (right.compareTo(BigDecimal.ZERO) == 0) throw DivideByZeroException()
                left.remainder(right, mathContext)
              }
              else -> left
            }
        } else {
          break
        }
      }
      return left
    }

    private fun parseUnary(): BigDecimal = parseUnaryRaw(allowPercent = true)

    private fun parseUnaryRaw(allowPercent: Boolean): BigDecimal {
      val op = (tokens.getOrNull(pos) as? Token.BinaryOp)?.op
      if (op == "+" || op == "−") {
        pos++
        val operand = parseUnaryRaw(allowPercent)
        return if (op == "−") operand.negate() else operand
      }
      return parsePower(allowPercent)
    }

    // Right-associative power & nth root
    private fun parsePower(allowPercent: Boolean): BigDecimal {
      val base = parsePostfix(allowPercent)
      val op = (tokens.getOrNull(pos) as? Token.BinaryOp)?.op
      if (op == "^" || op == "ʸ√") {
        pos++
        val expVal = parseUnaryRaw(allowPercent = true)
        return if (op == "^") {
          computePower(base, expVal)
        } else {
          computeNthRoot(base, expVal)
        }
      }
      return base
    }

    private fun parsePostfix(allowPercent: Boolean): BigDecimal {
      var value = parsePrimary()
      while (pos < tokens.size) {
        val post = tokens[pos] as? Token.PostfixOp ?: break
        if (post.op == '%' && !allowPercent) break
        pos++
        value =
          when (post.op) {
            '%' -> value.divide(BigDecimal(100), mathContext)
            '²' -> value.multiply(value, mathContext)
            '³' -> value.multiply(value, mathContext).multiply(value, mathContext)
            '!' -> computeFactorial(value)
            else -> value
          }
      }
      return value
    }

    private fun parsePrimary(): BigDecimal {
      if (pos >= tokens.size) throw IllegalArgumentException("Unexpected end")
      return when (val tok = tokens[pos]) {
        is Token.Number -> {
          pos++
          tok.value
        }
        Token.Pi -> {
          pos++
          BigDecimal(Math.PI, transcendentalContext)
        }
        Token.Euler -> {
          pos++
          BigDecimal(Math.E, transcendentalContext)
        }
        Token.Ans -> {
          pos++
          ansValue
        }
        Token.LParen -> {
          pos++
          val inside = parseAddSub()
          if (tokens.getOrNull(pos) != Token.RParen) {
            throw IllegalArgumentException("Missing closing paren")
          }
          pos++
          inside
        }
        is Token.Func -> {
          pos++
          if (tokens.getOrNull(pos) != Token.LParen) {
            throw IllegalArgumentException("Expected (")
          }
          pos++
          val arg = parseAddSub()
          if (tokens.getOrNull(pos) != Token.RParen) {
            throw IllegalArgumentException("Missing closing paren")
          }
          pos++
          evalFunction(tok.name, arg)
        }
        else -> throw IllegalArgumentException("Unexpected token $tok")
      }
    }

    private fun evalFunction(name: String, arg: BigDecimal): BigDecimal {
      val d = arg.toDouble()
      if (d.isNaN() || d.isInfinite()) throw DomainException()

      val rawResult: Double =
        when (name) {
          "sin" -> sin(toRadiansIfDeg(d))
          "cos" -> cos(toRadiansIfDeg(d))
          "tan" -> {
            val rad = toRadiansIfDeg(d)
            if (abs(cos(rad)) < 1e-12) throw DomainException()
            tan(rad)
          }
          "sin⁻¹" -> {
            if (d < -1.0 || d > 1.0) throw DomainException()
            fromRadiansIfDeg(asin(d))
          }
          "cos⁻¹" -> {
            if (d < -1.0 || d > 1.0) throw DomainException()
            fromRadiansIfDeg(acos(d))
          }
          "tan⁻¹" -> fromRadiansIfDeg(atan(d))
          "log" -> {
            if (d <= 0.0) throw DomainException()
            log10(d)
          }
          "ln" -> {
            if (d <= 0.0) throw DomainException()
            ln(d)
          }
          "√" -> {
            if (d < 0.0) throw DomainException()
            sqrt(d)
          }
          "∛" -> cbrt(d)
          "abs" -> return arg.abs()
          else -> throw IllegalArgumentException("Unknown function $name")
        }

      return cleanDoubleToBigDecimal(rawResult)
    }

    private fun toRadiansIfDeg(value: Double): Double =
      if (angleMode == AngleMode.DEG) Math.toRadians(value) else value

    private fun fromRadiansIfDeg(radians: Double): Double =
      if (angleMode == AngleMode.DEG) Math.toDegrees(radians) else radians

    private fun computePower(base: BigDecimal, expVal: BigDecimal): BigDecimal {
      // Exact BigDecimal power for small non-negative integer exponents
      val isInteger = expVal.stripTrailingZeros().scale() <= 0
      if (isInteger && expVal >= BigDecimal.ZERO && expVal <= BigDecimal(50)) {
        return base.pow(expVal.intValueExact(), mathContext)
      }
      val b = base.toDouble()
      val e = expVal.toDouble()
      if (b == 0.0 && e < 0.0) throw DivideByZeroException()
      val res =
        if (base.compareTo(BigDecimal(10)) == 0 && e.isFinite()) {
          10.0.pow(e)
        } else if (abs(b - Math.E) < 1e-12) {
          exp(e)
        } else {
          b.pow(e)
        }
      return cleanDoubleToBigDecimal(res)
    }

    private fun computeNthRoot(radicand: BigDecimal, rootDegree: BigDecimal): BigDecimal {
      if (rootDegree.compareTo(BigDecimal.ZERO) == 0) throw DivideByZeroException()
      val x = radicand.toDouble()
      val n = rootDegree.toDouble()
      if (x < 0.0) {
        // Allow odd integer roots of negative numbers (e.g., (-8) ʸ√ 3 = -2)
        val isIntRoot = rootDegree.stripTrailingZeros().scale() <= 0
        if (isIntRoot && rootDegree.toLong() % 2L != 0L) {
          return cleanDoubleToBigDecimal(-((-x).pow(1.0 / n)))
        }
        throw DomainException()
      }
      if (x == 0.0 && n < 0.0) throw DivideByZeroException()
      return cleanDoubleToBigDecimal(x.pow(1.0 / n))
    }

    private fun computeFactorial(value: BigDecimal): BigDecimal {
      if (value < BigDecimal.ZERO) throw DomainException()
      val stripped = value.stripTrailingZeros()
      if (stripped.scale() > 0) throw DomainException()
      val n =
        try {
          stripped.intValueExact()
        } catch (_: ArithmeticException) {
          throw DomainException()
        }
      if (n > 170) throw DomainException()
      var result = BigDecimal.ONE
      for (k in 2..n) {
        result = result.multiply(BigDecimal(k), mathContext)
      }
      return result
    }

    private fun cleanDoubleToBigDecimal(raw: Double): BigDecimal {
      if (raw.isNaN() || raw.isInfinite()) throw DomainException()
      if (abs(raw) < 1e-12) return BigDecimal.ZERO
      val nearest = raw.roundToLong()
      if (abs(raw) < 1e12 && abs(raw - nearest.toDouble()) < 1e-11) {
        return BigDecimal.valueOf(nearest)
      }
      return BigDecimal(raw, transcendentalContext)
    }
  }

  private fun applyDecimalPrecision(
    value: BigDecimal,
    decimalPlaces: DecimalPlacesOption,
  ): BigDecimal {
    val scale = decimalPlaces.scale ?: return value
    val rounded = value.setScale(scale, RoundingMode.HALF_UP)
    return normalizeBigDecimal(rounded)
  }

  private fun normalizeBigDecimal(value: BigDecimal): BigDecimal {
    val stripped =
      if (value.compareTo(BigDecimal.ZERO) == 0) BigDecimal.ZERO else value.stripTrailingZeros()
    return if (stripped.scale() < 0) stripped.setScale(0, RoundingMode.UNNECESSARY) else stripped
  }

  fun formatForDisplay(value: BigDecimal): String {
    if (value.compareTo(BigDecimal.ZERO) == 0) return "0"
    val absVal = value.abs()
    if (absVal >= BigDecimal("1000000000000") ||
      (absVal > BigDecimal.ZERO && absVal < BigDecimal("0.00000001"))
    ) {
      val sciFormat = DecimalFormat("0.######E0", displaySymbols)
      return sciFormat.format(value)
    }

    val plain = value.toPlainString()
    val parts = plain.split('.')
    val intPart = parts[0]
    val negative = intPart.startsWith("-")
    val digits = if (negative) intPart.substring(1) else intPart
    val grouped = buildString {
      for (i in digits.indices) {
        if (i > 0 && (digits.length - i) % 3 == 0) {
          append(',')
        }
        append(digits[i])
      }
    }
    val prefix = if (negative) "−$grouped" else grouped
    return if (parts.size == 2) "$prefix.${parts[1]}" else prefix
  }
}
