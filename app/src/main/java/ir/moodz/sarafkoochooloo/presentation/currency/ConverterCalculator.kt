package ir.moodz.sarafkoochooloo.presentation.currency

import java.math.BigDecimal
import java.math.RoundingMode

internal const val SOURCE_DIGITS = 15
private const val OPERATORS = "+−×÷"

data class ConverterCalculator(
    val display: String,
    val expression: String = display,
    val replace: Boolean = true,
    val error: Error? = null
) {
    enum class Error { DivisionByZero, TooLarge }

    val canCopy get() = error == null && expression == display

    fun press(key: String, digitLimit: Int = 32): ConverterCalculator {
        if (key == "AC") return ConverterCalculator("0")
        if (error != null && replace && key != "⌫") return ConverterCalculator("0").press(key, digitLimit)
        val last = expression.last()
        val needsOperand = last in OPERATORS
        val operand = expression.takeLastWhile { it.isDigit() || it == '.' }
        val next = when (key) {
            "⌫" -> expression.dropLast(1).takeUnless { it.isEmpty() || it == "-" } ?: "0"
            "%" -> if (needsOperand || last == '%') return this else "$expression%"
            "=" -> if (needsOperand) return this else expression
            "+", "−", "×", "÷" -> when {
                last in OPERATORS -> expression.dropLast(1) + key
                else -> expression + key
            }
            else -> {
                if (key != "." && (key.length != 1 || !key.first().isDigit())) return this
                val prefix = when {
                    replace -> ""
                    last == '%' -> "$expression×"
                    operand == "0" && key != "." -> expression.dropLast(1)
                    else -> expression
                }
                if (key == "." && !replace && '.' in operand) return this
                val number = if (key == "." && (replace || operand.isEmpty())) "0." else key
                val result = prefix + number
                val entry = result.takeLastWhile { it.isDigit() || it == '.' }
                if (entry.count(Char::isDigit) > digitLimit || entry.substringAfter('.', "").length > 12) return this
                result
            }
        }
        if (next.length > 128) return this
        if (next.last() in OPERATORS) {
            return copy(expression = next, replace = false, error = null)
        }
        if (next.toBigDecimalOrNull() != null && key != "=") return ConverterCalculator(next, replace = false)
        val result = try {
            ExpressionReader(next).readSum().setScale(12, RoundingMode.HALF_UP).stripTrailingZeros().toPlainString()
        } catch (_: ArithmeticException) {
            return copy(expression = next, replace = key == "=", error = Error.DivisionByZero)
        }
        if (result.count(Char::isDigit) > 32) return copy(expression = next, error = Error.TooLarge)
        return if (key == "=") ConverterCalculator(result)
            else ConverterCalculator(result, next, replace = false)
    }

}

private class ExpressionReader(private val input: String) {
    private var index = 0
    private val current get() = input.getOrNull(index)

    fun readSum(): BigDecimal {
        var value = readProduct()
        while (current == '+' || current == '−') {
            val operator = input[index++]
            val start = index
            var term = readProduct()
            // A direct percentage adjustment is relative to the running subtotal.
            val token = input.substring(start, index)
            if (token.endsWith('%') && token.dropLast(1).toBigDecimalOrNull() != null) term *= value
            value = if (operator == '+') value + term else value - term
        }
        return value
    }

    private fun readProduct(): BigDecimal {
        var value = readFactor()
        while (current == '×' || current == '÷') {
            val operator = input[index++]
            val factor = readFactor()
            value = if (operator == '×') value * factor else value.divide(factor, 12, RoundingMode.HALF_UP)
        }
        return value
    }

    private fun readFactor(): BigDecimal {
        val start = index
        if (current == '-') index++
        while (current?.isDigit() == true || current == '.') index++
        val value = input.substring(start, index).toBigDecimal()
        if (current != '%') return value
        index++
        return value.movePointLeft(2)
    }
}
