package ir.moodz.sarafkoochooloo.presentation.currency

import ir.moodz.sarafkoochooloo.domain.model.currency.CurrencyInfo
import ir.moodz.sarafkoochooloo.presentation.currency.model.CurrencyUi
import org.junit.Assert.*
import org.junit.Test

class CurrencyHomeTest {
    @Test fun `filtered reorder keeps hidden and unavailable rows in place`() {
        assertEquals(listOf(3, 2, 1, 4), mergeOrder(listOf(1, 2, 3), listOf(1, 3, 4), listOf(3, 1)))
    }

    private val rows = listOf(CurrencyInfo.USD, CurrencyInfo.TRY, CurrencyInfo.EMAMI_COIN,
        CurrencyInfo.GOLD_18K, CurrencyInfo.SILVER_999).map { CurrencyUi(it, 100_000, "") }
    private val titles = mapOf(CurrencyInfo.USD to "دلار آمریکا", CurrencyInfo.TRY to "لیره ترکیه",
        CurrencyInfo.EMAMI_COIN to "سکه امامی", CurrencyInfo.GOLD_18K to "طلای ۱۸ عیار")
    private fun search(query: String, category: CurrencyCategory = CurrencyCategory.ALL) =
        filterCurrencies(rows, query, category) { titles[it].orEmpty() }.map { it.info }

    @Test fun `search normalizes Arabic letters digits whitespace and zero width separators`() {
        assertEquals(listOf(CurrencyInfo.TRY), search("  تركيه  "))
        assertEquals(listOf(CurrencyInfo.GOLD_18K), search("طلای ١٨"))
        assertEquals(listOf(CurrencyInfo.EMAMI_COIN), search("سکه‌امامی"))
    }
    @Test fun `search supports English names and case insensitive codes`() {
        assertEquals(listOf(CurrencyInfo.USD), search("uSd"))
        assertEquals(listOf(CurrencyInfo.USD), search("dollar"))
        assertEquals(listOf(CurrencyInfo.GOLD_18K), search("18k"))
    }
    @Test fun `category and query intersect without changing source list`() {
        assertEquals(listOf(CurrencyInfo.USD, CurrencyInfo.TRY), search("", CurrencyCategory.CURRENCIES))
        assertEquals(listOf(CurrencyInfo.EMAMI_COIN), search("", CurrencyCategory.COINS))
        assertEquals(listOf(CurrencyInfo.GOLD_18K), search("", CurrencyCategory.GOLD))
        assertEquals(listOf(CurrencyInfo.SILVER_999), search("", CurrencyCategory.SILVER))
        assertTrue(search("USD", CurrencyCategory.COINS).isEmpty())
        assertEquals(5, search("   ").size)
        assertTrue(search("😀").isEmpty())
        assertEquals(5, rows.size)
    }
    @Test fun `refresh label uses Tehran date and time across midnight`() {
        assertEquals("1405/9/29  00:05", refreshLabel(java.time.Instant.parse("2026-12-19T20:35:00Z")))
        assertEquals("1405/9/29  15:35", refreshLabel(java.time.Instant.parse("2026-12-20T12:05:00Z")))
    }
}
