@file:OptIn(ExperimentalMaterial3Api::class)

package ir.moodz.sarafkoochooloo.presentation.currency

import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.core.text.isDigitsOnly
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import ir.moodz.sarafkoochooloo.BuildConfig
import ir.moodz.sarafkoochooloo.R
import ir.moodz.sarafkoochooloo.domain.mapper.DateMapper
import ir.moodz.sarafkoochooloo.domain.model.currency.Currency
import ir.moodz.sarafkoochooloo.presentation.currency.model.CurrencyInfo
import ir.moodz.sarafkoochooloo.domain.remote.RemoteDataSource
import ir.moodz.sarafkoochooloo.domain.repository.CurrenciesRepository
import ir.moodz.sarafkoochooloo.domain.util.CurrencyConverter
import ir.moodz.sarafkoochooloo.domain.util.UiText
import ir.moodz.sarafkoochooloo.domain.util.asUiText
import ir.moodz.sarafkoochooloo.domain.util.onError
import ir.moodz.sarafkoochooloo.domain.util.onSuccess
import ir.moodz.sarafkoochooloo.navigation.Destination
import ir.moodz.sarafkoochooloo.navigation.Navigator
import ir.moodz.sarafkoochooloo.presentation.currency.model.CurrencyUi
import ir.moodz.sarafkoochooloo.presentation.currency.model.asUi
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class CurrencyViewModel(
    private val repository: CurrenciesRepository,
    private val navigator: Navigator,
    private val remoteDataSource: RemoteDataSource
) : ViewModel() {

    private val _events = Channel<CurrencyEvent>()
    val events = _events.receiveAsFlow()

    private var chartScope: Job? = null

    private var hasLoadedInitialData = false

    private val _state = MutableStateFlow(CurrencyState())
    val state = _state
        .onStart {
            fetchCurrencies()
            if (!hasLoadedInitialData) {
                checkAppVersionValidationForUpdate()
                getMainCurrencies()
                getCurrenciesWithToman()
                hasLoadedInitialData = true
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000L),
            initialValue = CurrencyState()
        )

    fun onAction(action: CurrencyAction) {
        when (action) {

            CurrencyAction.OnPullDownRefresh -> fetchCurrencies()

            CurrencyAction.OnToggleConvertCurrencyModal -> {
                _state.update {
                    it.copy(
                        isConvertCurrencyModalVisible = !state.value.isConvertCurrencyModalVisible
                    )
                }
                clearDestinationCurrencyModalState()
            }

            is CurrencyAction.OnSelectDestinationCurrency -> {
                _state.update { it.copy(targetCurrencyId = action.currencyId) }
                calculateDestinationCurrency()
            }

            is CurrencyAction.OnSelectStartingCurrency -> {
                _state.update { it.copy(startingCurrencyId = action.currencyId) }
                calculateDestinationCurrency()
            }

            CurrencyAction.OnSwapConvertingCurrenciesClick -> swapSelectedCurrencies()

            is CurrencyAction.OnStartingCurrencyAmountChange -> {
                val amount = action.amount

                if (isStartingCurrencyValid(amount)) {
                    _state.update { it.copy(startingCurrencyAmount = amount) }
                    calculateDestinationCurrency(amount)
                }
            }

            CurrencyAction.OnToggleDestinationCurrencyModal -> {
                _state.update {
                    it.copy(
                        isDestinationCurrencyModalVisible =
                            !state.value.isDestinationCurrencyModalVisible
                    )
                }
            }

            CurrencyAction.OnToggleStartingCurrencyModal -> {
                _state.update {
                    it.copy(
                        isStartingCurrencyModalVisible =
                            !state.value.isStartingCurrencyModalVisible
                    )
                }
            }

            is CurrencyAction.OnCurrencyChartClick -> getCurrenciesByDays(action.currency)

            CurrencyAction.OnToggleChartModalDismiss -> {
                chartScope?.cancel()
                _state.update {
                    it.copy(
                        isChartModalVisible = false,
                        selectedCurrencyDays = emptyList(),
                        selectedChartCurrencies = emptyList(),
                        selectedDetailCurrency = null
                    )
                }
            }

            CurrencyAction.OnToggleCurrencySourceInfoModal -> {
                _state.update { it.copy(isSourceModalVisible = !state.value.isSourceModalVisible) }
            }
        }
    }

    private fun checkAppVersionValidationForUpdate() {
        viewModelScope.launch {
            remoteDataSource.isAppVersionValid(
                versionCode = BuildConfig.VERSION_CODE
            )
                .onSuccess { result ->
                    _state.update { it.copy(
                        isAppNeedToUpdate = result.isUpdatedNeeded,
                        updateUrl = result.updateUrl
                    ) }
                }
                .onError {
                    // TODO : Handle update error
                }
        }
    }

    private fun getMainCurrencies() {
        repository.getCurrencies()
            .onEach { currencies ->
                _state.update { currencyState ->
                    currencyState.copy(
                        currencies = currencies
                            .map { it.asUi() }
//                            .sortedBy { it.info.id }
                    )
                }
            }.launchIn(viewModelScope)
    }

    private fun getCurrenciesWithToman() {
        repository.getCurrencies()
            .onEach { currencies ->
                // Added Toman as our default currency in order to convert
                // with different sorting for converting
                val currenciesWithToman = currencies.toMutableList()
                    .apply {
                       add(
                            Currency(
                                info = CurrencyInfo.TOMAN,
                                price = 1,
                                date = ""
                            )
                        )
                        sortedWith(
                            compareByDescending<Currency> { it.info.type }
                                .thenBy { it.info.id }
                        )
                    }
                    .map { it.asUi() }
                    .toList()

                _state.update { currencyState ->
                    currencyState.copy(
                        currenciesWithToman = currenciesWithToman,
                        currencyIds = currenciesWithToman.map { it.info.id }
                    )
                }
            }
            .launchIn(viewModelScope)
    }

    private fun getCurrenciesByDays(currency: CurrencyUi) {
        chartScope?.cancel()
        chartScope = viewModelScope.launch {
            _state.update {
                it.copy(
                    isChartLoading = true,
                    isChartModalVisible = true,
                    selectedDetailCurrency = currency
                )
            }
            repository.getCurrenciesByDays(currency.info.name)
                .onSuccess { result ->
                    if (result.isNotEmpty()) {
                        val chartCurrencies = result
                            .reversed()
                            .takeLast(5)
                            .map {
                                CurrencyUi(
                                    info = it.info,
                                    price = it.price,
                                    date = DateMapper.removeYear(it.date)
                                )
                            }
                        _state.update { currencyState ->
                            currencyState.copy(
                                isChartLoading = false,
                                selectedCurrencyDays = result.map { it.asUi() },
                                selectedChartCurrencies = chartCurrencies
                            )
                        }
                    } else {
                        _state.update {
                            it.copy(
                                isChartLoading = false,
                                isChartModalVisible = false,
                                selectedDetailCurrency = null
                            )
                        }
                        _events.send(CurrencyEvent.Error(message = UiText.StringResource(R.string.no_recod_found)))
                    }
                }
                .onError { error ->
                    _state.update {
                        it.copy(
                            isChartLoading = false,
                            isChartModalVisible = false
                        )
                    }
                    _events.send(CurrencyEvent.Error(message = error.asUiText()))
                }
        }
    }

    private fun clearDestinationCurrencyModalState() {
        _state.update {
            it.copy(
                startingCurrencyId = CurrencyInfo.USD.id,
                targetCurrencyId = CurrencyInfo.TOMAN.id,
                startingCurrencyAmount = "",
                destinationCurrencyAmount = ""
            )
        }
    }

    private fun isStartingCurrencyValid(amount: String): Boolean {
        if (amount.startsWith("0")) {
            return false
        }
        if (!amount.isDigitsOnly()) {
            return false
        }
        if (amount.length >= 12) {
            return false
        }
        return true
    }

    private fun calculateDestinationCurrency(
        startingAmount: String = state.value.startingCurrencyAmount
    ) {

        if (startingAmount.isBlank()) {
            _state.update { it.copy(destinationCurrencyAmount = "") }
            return
        }

        val startingCurrencyRate = state.value.currenciesWithToman
            .find { it.info.id == state.value.startingCurrencyId }?.price ?: return

        val targetCurrencyRate = state.value.currenciesWithToman
            .find { it.info.id == state.value.targetCurrencyId }?.price ?: return

        val calculatedAmount =
            CurrencyConverter.calculate(
                amount = startingAmount.toLong(),
                startingRate = startingCurrencyRate,
                targetRate = targetCurrencyRate
            )

        calculatedAmount?.let { result ->
            _state.update {
                it.copy(destinationCurrencyAmount = result.toString())
            }
        }
    }

    private fun swapSelectedCurrencies() {
        _state.update {
            it.copy(
                startingCurrencyId = state.value.targetCurrencyId,
                targetCurrencyId = state.value.startingCurrencyId,
                destinationCurrencyAmount = state.value.startingCurrencyAmount,
                startingCurrencyAmount = state.value.destinationCurrencyAmount
            )
        }
    }

    private fun navigateToConvertScreen() {
        viewModelScope.launch {
            navigator.navigateTo(Destination.Convert)
        }
    }

    private fun fetchCurrencies() {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true) }
            repository.fetchCurrencies()
                .onSuccess { _state.update { it.copy(isLoading = false) } }
                .onError { error ->
                    _state.update { it.copy(isLoading = false) }
                    _events.send(CurrencyEvent.Error(message = error.asUiText()))
                }
        }
    }
}