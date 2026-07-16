package ir.moodz.sarafkoochooloo.presentation.currency

import androidx.compose.runtime.Stable
import ir.moodz.sarafkoochooloo.presentation.currency.model.CurrencyInfo
import ir.moodz.sarafkoochooloo.presentation.currency.model.CurrencyUi

@Stable
data class CurrencyState(
    val currencies: List<CurrencyUi> = emptyList(),
    val currenciesWithToman: List<CurrencyUi> = emptyList(),
    val currencyIds: List<Int> = emptyList(),
    val isLoading: Boolean = false,
    val isConvertCurrencyModalVisible: Boolean = false,
    val startingCurrencyId: Int = CurrencyInfo.USD.id,
    val targetCurrencyId: Int = CurrencyInfo.TOMAN.id,
    val startingCurrencyAmount: String = "",
    val destinationCurrencyAmount: String = "",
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
    )