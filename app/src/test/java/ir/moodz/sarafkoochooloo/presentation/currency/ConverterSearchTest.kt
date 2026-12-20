package ir.moodz.sarafkoochooloo.presentation.currency

import ir.moodz.sarafkoochooloo.domain.model.currency.CurrencyInfo
import org.junit.Assert.*
import org.junit.Test

class ConverterSearchTest {
    // Break vectors: unknown IDs silently becoming dollars, duplicate rows,
    // unavailable currencies leaking into results, mixed Arabic/Persian input.
    private val titles = mapOf(CurrencyInfo.TRY to "لیره ترکیه", CurrencyInfo.GOLD_18K to "طلای ۱۸ عیار")
    private val available = listOf(CurrencyInfo.TRY.id, CurrencyInfo.GOLD_18K.id, CurrencyInfo.USD.id)
    private fun search(query: String) = filterConverterCurrencies(available, query) { titles[it].orEmpty() }

    @Test fun `invalid and duplicate identifiers do not produce extra dollar rows`() {
        assertEquals(listOf(CurrencyInfo.TRY, CurrencyInfo.USD),
            filterConverterCurrencies(listOf(Int.MIN_VALUE, CurrencyInfo.TRY.id, CurrencyInfo.TRY.id, Int.MAX_VALUE, CurrencyInfo.USD.id), "") { "" })
    }

    @Test fun `search uses normalized localized names codes and English names within available currencies`() {
        assertEquals(listOf(CurrencyInfo.TRY), search("  تركيه  "))
        assertEquals(listOf(CurrencyInfo.GOLD_18K), search("طلای ١٨"))
        assertEquals(listOf(CurrencyInfo.USD), search("uSd"))
        assertEquals(listOf(CurrencyInfo.TRY), search("Turkish"))
        assertTrue(search("EUR").isEmpty())
        assertTrue(search("😀").isEmpty())
        assertEquals(3, search("   ").size)
    }
}
