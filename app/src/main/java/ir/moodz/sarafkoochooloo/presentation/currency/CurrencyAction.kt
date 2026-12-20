package ir.moodz.sarafkoochooloo.presentation.currency

import ir.moodz.sarafkoochooloo.presentation.currency.model.CurrencyUi

sealed interface CurrencyAction {
    data class OnReorder(val ids: List<Int>) : CurrencyAction
    data class OnConvertCurrency(val currencyId: Int) : CurrencyAction
    data class OnCurrencyPickerQueryChange(val query: String) : CurrencyAction
    data class OnSearchQueryChange(val query: String) : CurrencyAction
    data class OnCategorySelect(val category: CurrencyCategory) : CurrencyAction
    data object OnPullDownRefresh : CurrencyAction
    data object OnOpenConverter : CurrencyAction
    data class OnSelectStartingCurrency(val currencyId: Int) : CurrencyAction
    data class OnSelectDestinationCurrency(val currencyId: Int) : CurrencyAction
    data class OnCalculatorKey(val key: String) : CurrencyAction
    data class OnSelectAmount(val destination: Boolean) : CurrencyAction
    data object OnSwapConvertingCurrenciesClick : CurrencyAction
    data class OnStartingCurrencyAmountChange(val amount: String) : CurrencyAction
    data object OnToggleStartingCurrencyModal : CurrencyAction
    data object OnToggleDestinationCurrencyModal : CurrencyAction
    data class OnCurrencyChartClick(val currency: CurrencyUi) : CurrencyAction
    data object OnToggleChartModalDismiss : CurrencyAction
    data object OnToggleCurrencySourceInfoModal : CurrencyAction
}
