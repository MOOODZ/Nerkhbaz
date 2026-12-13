package ir.moodz.sarafkoochooloo

import ir.moodz.sarafkoochooloo.domain.util.CurrencyConverter
import junit.framework.TestCase.assertEquals
import junit.framework.TestCase.assertNull
import org.junit.Test

class CurrencyConverterTest {
    @Test
    fun usdToToman() =
        assertEquals(100_000L, CurrencyConverter.calculate(1, 100_000, 1))
    @Test fun tomanToUsd_rounds() =
        assertEquals(1L, CurrencyConverter.calculate(60_000, 1, 100_000)) // 0.6 -> 1 (HALF_UP)
    @Test fun zeroTargetRate_returnsNull() =
        assertNull(CurrencyConverter.calculate(1, 100, 0))
    @Test fun overflow_returnsNull() =
        assertNull(CurrencyConverter.calculate(Long.MAX_VALUE, Long.MAX_VALUE, 1))
}