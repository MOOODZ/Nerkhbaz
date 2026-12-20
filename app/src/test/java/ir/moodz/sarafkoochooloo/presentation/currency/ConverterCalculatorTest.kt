package ir.moodz.sarafkoochooloo.presentation.currency

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ConverterCalculatorTest {
    @Test
    fun calculatesRelativeAndStandalonePercentages() {
        assertEquals("220", calculate("200", "+10%=").display)
        assertEquals("180", calculate("200", "−10%=").display)
        assertEquals("20", calculate("200", "×10%=").display)
        assertEquals("0.25", calculate("25", "%").display)
    }

    @Test
    fun respectsPrecedenceAndFractionalDivisors() {
        assertEquals("14", calculate("2", "+3×4=").display)
        assertEquals("6", calculate("3", "÷0.5=").display)
        assertEquals("60000", calculate("3000", "×20=").display)
    }

    private fun calculate(seed: String, keys: String) =
        keys.fold(ConverterCalculator(seed)) { state, key -> state.press(key.toString()) }

    @Test
    fun preservesLongPrecisionAndChainsFromResult() {
        val result = calculate(Long.MAX_VALUE.toString(), "+1=÷2=")
        assertEquals("4611686018427387904", result.display)
        assertTrue(result.canCopy)
    }

    @Test
    fun replacesOperatorAndEditsDecimalOperand() {
        assertEquals("-0.5", calculate("2", "+−2.45⌫⌫5=").display)
        assertFalse(calculate("2", "×3").canCopy)
        assertEquals("0.333333333333", calculate("1", "÷3=").display)
    }

    @Test
    fun divisionByZeroBlocksCopyUntilRecovery() {
        val error = calculate("42", "÷0=")
        assertEquals(ConverterCalculator.Error.DivisionByZero, error.error)
        assertFalse(error.canCopy)
        assertEquals(ConverterCalculator("0"), error.press("AC"))
    }

    @Test
    fun rejectsOversizedProducts() {
        assertEquals(ConverterCalculator.Error.TooLarge,
            calculate(Long.MAX_VALUE.toString(), "×${Long.MAX_VALUE}=").error)
    }
}
