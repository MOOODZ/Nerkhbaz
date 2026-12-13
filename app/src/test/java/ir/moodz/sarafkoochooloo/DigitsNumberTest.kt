package ir.moodz.sarafkoochooloo

import ir.moodz.sarafkoochooloo.presentation.util.DigitsNumber
import junit.framework.TestCase.assertEquals
import org.junit.Test

class DigitsNumberTest {
    @Test fun blank_returnsEmpty() = assertEquals("", DigitsNumber.numberToWords(""))
    @Test fun invalid_returnsEmpty() = assertEquals("", DigitsNumber.numberToWords("abc"))
    @Test fun zero() = assertEquals("صفر", DigitsNumber.numberToWords("0"))
    @Test fun twentyFive() = assertEquals("بیست و پنج", DigitsNumber.numberToWords("25"))
    @Test fun thousand() = assertEquals("یک هزار", DigitsNumber.numberToWords("1000"))
}