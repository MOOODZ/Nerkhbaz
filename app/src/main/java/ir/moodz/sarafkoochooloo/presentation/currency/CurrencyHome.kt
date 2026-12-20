package ir.moodz.sarafkoochooloo.presentation.currency

import ir.moodz.sarafkoochooloo.domain.mapper.DateMapper
import ir.moodz.sarafkoochooloo.domain.model.currency.CurrencyInfo
import ir.moodz.sarafkoochooloo.domain.model.currency.CurrencyType
import ir.moodz.sarafkoochooloo.presentation.currency.model.CurrencyUi
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

enum class CurrencyCategory { ALL, CURRENCIES, GOLD, COINS, SILVER }

private fun String.searchKey(): String = lowercase(Locale.ROOT)
    .replace('ي', 'ی').replace('ى', 'ی').replace('ك', 'ک')
    .map { char -> when (char) {
        in '۰'..'۹' -> '0' + (char - '۰')
        in '٠'..'٩' -> '0' + (char - '٠')
        else -> char
    } }.joinToString("")
    .filterNot { it.isWhitespace() || it == '\u200c' || it == '\u200d' || it == '_' }

internal fun mergeOrder(saved: List<Int>, available: List<Int>, reordered: List<Int>): List<Int> {
    val slots = reordered.toSet()
    val replacements = slots.iterator()
    return (saved + available + reordered).distinct().map { if (it in slots) replacements.next() else it }
}

internal fun filterCurrencies(
    currencies: List<CurrencyUi>, query: String, category: CurrencyCategory,
    title: (CurrencyInfo) -> String
): List<CurrencyUi> {
    val key = query.searchKey()
    return currencies.filter { currency ->
        val info = currency.info
        val coin = info.name.endsWith("_COIN")
        val inCategory = when (category) {
            CurrencyCategory.ALL -> true
            CurrencyCategory.CURRENCIES -> info.type == CurrencyType.CURRENCY
            CurrencyCategory.COINS -> coin
            CurrencyCategory.GOLD -> info.type == CurrencyType.COMMODITY && !coin && info != CurrencyInfo.SILVER_999
            CurrencyCategory.SILVER -> info == CurrencyInfo.SILVER_999
        }
        inCategory && (key.isEmpty() || (title(info) + " " + info.name + " " + info.englishName).searchKey().contains(key))
    }
}

// Search aliases supplement ISO codes and localized titles; labels remain string resources.
private val CurrencyInfo.englishName: String get() = when (this) {
    CurrencyInfo.TOMAN -> "Iran toman"
    CurrencyInfo.USD -> "US dollar"
    CurrencyInfo.EUR -> "euro"
    CurrencyInfo.GBP -> "British pound sterling"
    CurrencyInfo.AZN -> "Azerbaijan manat"
    CurrencyInfo.RUB -> "Russian ruble"
    CurrencyInfo.THB -> "Thai baht"
    CurrencyInfo.MYR -> "Malaysian ringgit"
    CurrencyInfo.HKD -> "Hong Kong dollar"
    CurrencyInfo.SGD -> "Singapore dollar"
    CurrencyInfo.PKR -> "Pakistani rupee"
    CurrencyInfo.INR -> "Indian rupee"
    CurrencyInfo.SYP -> "Syrian pound"
    CurrencyInfo.BHD -> "Bahraini dinar"
    CurrencyInfo.IQD -> "Iraqi dinar"
    CurrencyInfo.OMR -> "Omani rial"
    CurrencyInfo.QAR -> "Qatari riyal"
    CurrencyInfo.SAR -> "Saudi riyal"
    CurrencyInfo.KWD -> "Kuwaiti dinar"
    CurrencyInfo.NOK -> "Norwegian krone"
    CurrencyInfo.DKK -> "Danish krone"
    CurrencyInfo.SEK -> "Swedish krona"
    CurrencyInfo.AFN -> "Afghan afghani"
    CurrencyInfo.NZD -> "New Zealand dollar"
    CurrencyInfo.AUD -> "Australian dollar"
    CurrencyInfo.CAD -> "Canadian dollar"
    CurrencyInfo.JPY -> "Japanese yen"
    CurrencyInfo.CNY -> "Chinese yuan"
    CurrencyInfo.CHF -> "Swiss franc"
    CurrencyInfo.TRY -> "Turkish lira"
    CurrencyInfo.AED -> "UAE dirham"
    CurrencyInfo.TMT -> "Turkmen manat"
    CurrencyInfo.AMD -> "Armenian dram"
    else -> name.replace('_', ' ')
}

internal fun refreshLabel(instant: Instant): String {
    val date = DateMapper.mapInstantToJalaliDate(instant.toString())
    val time = instant.atZone(ZoneId.of("Asia/Tehran")).format(DateTimeFormatter.ofPattern("HH:mm", Locale.ROOT))
    return "$date  $time"
}
