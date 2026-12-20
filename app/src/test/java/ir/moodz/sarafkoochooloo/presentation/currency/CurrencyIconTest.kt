package ir.moodz.sarafkoochooloo.presentation.currency

import ir.moodz.sarafkoochooloo.R
import ir.moodz.sarafkoochooloo.domain.model.currency.CurrencyInfo
import ir.moodz.sarafkoochooloo.domain.model.currency.CurrencyType
import ir.moodz.sarafkoochooloo.presentation.currency.model.iconResId
import org.junit.Assert.*
import org.junit.Test

class CurrencyIconTest {
    @Test fun `every supported currency has its own flag instead of a generic dollar icon`() {
        val currencies = CurrencyInfo.entries.filter { it.type == CurrencyType.CURRENCY }
        val flagResources: List<Int?> = currencies.map { it.iconResId }
        assertTrue("Every currency needs a flag drawable", flagResources.all { it != null && it != 0 })
        assertEquals("Each currency needs its own flag", currencies.size, currencies.map { it.iconResId }.toSet().size)
    }

    @Test fun `Iraqi dinar uses the Iraqi flag`() {
        assertEquals(R.drawable.ic_flag_iq, CurrencyInfo.IQD.iconResId)
    }

    @Test fun `existing flag and commodity icons are preserved`() {
        assertEquals(R.drawable.ic_usa, CurrencyInfo.USD.iconResId)
        assertEquals(R.drawable.ic_eu, CurrencyInfo.EUR.iconResId)
        assertEquals(R.drawable.ic_england, CurrencyInfo.GBP.iconResId)
        CurrencyInfo.entries.filter { it.type == CurrencyType.COMMODITY }.forEach {
            assertEquals(if (it.name.endsWith("COIN")) R.drawable.ic_coin else R.drawable.ic_gold, it.iconResId)
        }
    }
}
