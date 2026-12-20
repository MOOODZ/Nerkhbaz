package ir.moodz.sarafkoochooloo.presentation.currency

import androidx.compose.runtime.Stable
import ir.moodz.sarafkoochooloo.domain.model.currency.CurrencyInfo
import ir.moodz.sarafkoochooloo.presentation.currency.model.CurrencyUi
import ir.moodz.sarafkoochooloo.presentation.util.UiText

@Stable
data class CurrencyState(
    val currencies: List<CurrencyUi> = emptyList(),
    val currenciesWithToman: List<CurrencyUi> = emptyList(),
    val currencyIds: List<Int> = emptyList(),
    val isLoading: Boolean = false,
    val refreshError: UiText? = null,
    val lastRefresh: java.time.Instant? = null,
    val searchQuery: String = "",
    val currencyOrder: List<Int> = emptyList(),
    val currencyPickerQuery: String = "",
    val selectedCategory: CurrencyCategory = CurrencyCategory.ALL,
    val startingCurrencyId: Int = CurrencyInfo.USD.id,
    val targetCurrencyId: Int = CurrencyInfo.TOMAN.id,
    val startingCurrencyAmount: String = "",
    val destinationCurrencyAmount: String = "",
    val calculator: ConverterCalculator = ConverterCalculator("0"),
    val editingDestination: Boolean = false,
    val isStartingCurrencyModalVisible: Boolean = false,
    val isDestinationCurrencyModalVisible: Boolean = false,
    val selectedCurrencyDays: List<CurrencyUi> = emptyList(),
    val selectedChartCurrencies: List<CurrencyUi> = emptyList(),
    val isChartLoading: Boolean = false,
    val isChartModalVisible: Boolean = false,
    val selectedDetailCurrency: CurrencyUi? = null,
    val isAppNeedToUpdate: Boolean = false,
    val updateUrl: String = "",
    val isSourceModalVisible: Boolean = false,
) {
    val hasRefreshed: Boolean get() = lastRefresh != null
}
