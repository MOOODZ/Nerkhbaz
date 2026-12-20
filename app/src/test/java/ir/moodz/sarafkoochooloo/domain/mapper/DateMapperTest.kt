package ir.moodz.sarafkoochooloo.domain.mapper

import junit.framework.TestCase.assertEquals
import org.junit.Test

class DateMapperTest {
    @Test
    fun `jalali to instant and back is stable`() {
        listOf("1405/1/1", "1404/12/29", "1403/6/31", "1405/4/17").forEach { jalali ->
            val instant = DateMapper.mapJalaliDateToInstantString(jalali)
            assertEquals(jalali, DateMapper.mapInstantToJalaliDate(instant))
        }
    }

    @Test
    fun `removeYear keeps month and day`() {
        assertEquals("04/17", DateMapper.removeYear("1405/04/17"))
    }
}