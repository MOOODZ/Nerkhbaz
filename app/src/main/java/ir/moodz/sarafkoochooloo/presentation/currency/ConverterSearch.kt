package ir.moodz.sarafkoochooloo.presentation.currency

import ir.moodz.sarafkoochooloo.domain.model.currency.CurrencyInfo
import ir.moodz.sarafkoochooloo.presentation.currency.model.CurrencyUi

/** Never turn an unsupported/stale identifier into a selectable USD row. */
internal fun filterConverterCurrencies(
    availableIds: List<Int>, query: String, title: (CurrencyInfo) -> String
): List<CurrencyInfo> {
    val byId = CurrencyInfo.entries.associateBy { it.id }
    val rows = availableIds.distinct().mapNotNull { id -> byId[id]?.let { CurrencyUi(it, 0, "") } }
    return filterCurrencies(rows, query, CurrencyCategory.ALL, title = title).map { it.info }
}
