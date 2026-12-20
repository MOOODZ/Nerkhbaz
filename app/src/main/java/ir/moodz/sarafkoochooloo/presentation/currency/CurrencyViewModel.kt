package ir.moodz.sarafkoochooloo.presentation.currency

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import ir.moodz.sarafkoochooloo.BuildConfig
import ir.moodz.sarafkoochooloo.R
import ir.moodz.sarafkoochooloo.domain.mapper.DateMapper
import ir.moodz.sarafkoochooloo.domain.model.currency.Currency
import ir.moodz.sarafkoochooloo.domain.model.currency.CurrencyInfo
import ir.moodz.sarafkoochooloo.domain.repository.CurrenciesRepository
import ir.moodz.sarafkoochooloo.domain.local.UserPreferencesLocalDataSource
import java.math.RoundingMode
import ir.moodz.sarafkoochooloo.domain.util.onError
import ir.moodz.sarafkoochooloo.domain.util.onSuccess
import ir.moodz.sarafkoochooloo.presentation.currency.model.CurrencyUi
import ir.moodz.sarafkoochooloo.presentation.currency.model.asUi
import ir.moodz.sarafkoochooloo.presentation.util.UiText
import ir.moodz.sarafkoochooloo.presentation.util.asUiText
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch
import timber.log.Timber

class CurrencyViewModel(
    private val repository: CurrenciesRepository,
    private val mappingDispatcher: CoroutineDispatcher = Dispatchers.Default,
    private val preferences: UserPreferencesLocalDataSource? = null
) : ViewModel() {

    private val _events = Channel<CurrencyEvent>()
    val events = _events.receiveAsFlow()

    private var chartScope: Job? = null

    private var hasLoadedInitialData = false
    private var hasRestoredPair = false
    private var pairTouched = false

    private val _state = MutableStateFlow(CurrencyState())
    val state = _state
        .onStart {
            fetchCurrencies()
            if (!hasLoadedInitialData) {
                observePreferences()
                checkAppVersionValidationForUpdate()
                observeCurrencies()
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
            is CurrencyAction.OnReorder -> viewModelScope.launch {
                val current = _state.value
                val order = mergeOrder(current.currencyOrder, current.currencies.map { it.info.id }, action.ids)
                savePreference { preferences?.saveCurrencyOrder(order) }
            }.let { }
            is CurrencyAction.OnConvertCurrency -> {
                if (action.currencyId !in _state.value.currencyIds) return
                chartScope?.cancel()
                selectPair(action.currencyId, if (action.currencyId == CurrencyInfo.TOMAN.id) CurrencyInfo.USD.id else CurrencyInfo.TOMAN.id)
                resetConverter()
            }
            is CurrencyAction.OnCurrencyPickerQueryChange -> _state.update { it.copy(currencyPickerQuery = action.query) }

            is CurrencyAction.OnSearchQueryChange -> _state.update { it.copy(searchQuery = action.query) }
            is CurrencyAction.OnCategorySelect -> _state.update { it.copy(selectedCategory = action.category) }

            CurrencyAction.OnPullDownRefresh -> fetchCurrencies()

            CurrencyAction.OnOpenConverter -> resetConverter()

            is CurrencyAction.OnSelectDestinationCurrency -> {
                selectPair(_state.value.startingCurrencyId, action.currencyId)
                _state.update { it.copy(isDestinationCurrencyModalVisible = false, currencyPickerQuery = "") }
                _state.update { it.recalculate() }
            }

            is CurrencyAction.OnSelectStartingCurrency -> {
                selectPair(action.currencyId, _state.value.targetCurrencyId)
                _state.update { it.copy(isStartingCurrencyModalVisible = false, currencyPickerQuery = "") }
                _state.update { it.recalculate() }
            }

            is CurrencyAction.OnSelectAmount -> _state.update {
                val amount = if (action.destination) it.destinationCurrencyAmount else it.startingCurrencyAmount
                if (it.editingDestination == action.destination || !it.calculator.canCopy) it
                else it.copy(
                    editingDestination = action.destination,
                    calculator = ConverterCalculator(amount.ifEmpty { "0" })
                )
            }
            is CurrencyAction.OnCalculatorKey -> _state.update {
                val calculator = if (it.editingDestination) it.calculator.press(action.key)
                    else it.calculator.press(action.key, digitLimit = SOURCE_DIGITS)
                val amount = if (action.key == "AC") "" else calculator.display
                it.copy(calculator = calculator).convertAmount(amount)
            }

            CurrencyAction.OnSwapConvertingCurrenciesClick -> swapSelectedCurrencies()

            is CurrencyAction.OnStartingCurrencyAmountChange -> {
                val amount = action.amount

                if (isStartingCurrencyValid(amount)) {
                    _state.update {
                        it.copy(
                            editingDestination = false,
                            calculator = ConverterCalculator(amount.ifEmpty { "0" })
                        ).convertAmount(amount)
                    }
                }
            }

            CurrencyAction.OnToggleDestinationCurrencyModal -> {
                _state.update { it.copy(isDestinationCurrencyModalVisible = !it.isDestinationCurrencyModalVisible, currencyPickerQuery = "") }
            }

            CurrencyAction.OnToggleStartingCurrencyModal -> {
                _state.update { it.copy(isStartingCurrencyModalVisible = !it.isStartingCurrencyModalVisible, currencyPickerQuery = "") }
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
                _state.update { it.copy(isSourceModalVisible = !it.isSourceModalVisible) }
            }
        }
    }

    private suspend fun savePreference(save: suspend () -> Unit) {
        try { save() } catch (error: Exception) {
            if (error is CancellationException) throw error
            _events.send(CurrencyEvent.Error(UiText.StringResource(R.string.preferences_save_failed)))
        }
    }

    private fun observePreferences() {
        preferences?.observePreferences()
            ?.onEach { saved ->
                _state.update {
                    val pair = if (!hasRestoredPair && !pairTouched)
                        availablePair(saved.startingCurrencyId, saved.targetCurrencyId,
                            if (it.currencies.isEmpty()) emptyList() else it.currencyIds)
                    else it.startingCurrencyId to it.targetCurrencyId
                    it.copy(currencyOrder = saved.currencyOrder, startingCurrencyId = pair.first, targetCurrencyId = pair.second)
                }
                hasRestoredPair = true
            }
            ?.catch { error ->
                if (error is CancellationException) throw error
                _events.send(CurrencyEvent.Error(UiText.StringResource(R.string.preferences_save_failed)))
            }
            ?.launchIn(viewModelScope)
    }

    private fun availablePair(start: Int, target: Int, ids: List<Int>): Pair<Int, Int> {
        val validIds = CurrencyInfo.entries.map { it.id }
        val available = if (ids.isEmpty()) validIds else ids
        if (start in available && target in available && start != target) return start to target
        val fallback = CurrencyInfo.USD.id.takeIf { it in available }
            ?: available.firstOrNull { it != CurrencyInfo.TOMAN.id } ?: CurrencyInfo.USD.id
        return fallback to CurrencyInfo.TOMAN.id
    }

    private fun selectPair(start: Int, target: Int) {
        pairTouched = true
        val pair = availablePair(start, target, _state.value.currencyIds)
        _state.update { it.copy(startingCurrencyId = pair.first, targetCurrencyId = pair.second) }
        viewModelScope.launch { savePreference { preferences?.saveConverterPair(pair.first, pair.second) } }
    }

    private fun checkAppVersionValidationForUpdate() {
        viewModelScope.launch {
            repository.checkAppVersion(
                versionCode = BuildConfig.VERSION_CODE
            )
                .onSuccess { result ->
                    _state.update { it.copy(
                        isAppNeedToUpdate = result.isUpdatedNeeded,
                        updateUrl = result.updateUrl
                    ) }
                }
                .onError { Timber.w("Update check failed: $it") }
        }
    }

    private class CurrencyLists(
        val main: List<CurrencyUi>,
        val withToman: List<CurrencyUi>
    )

    private fun observeCurrencies() {
        repository.getCurrencies()
            .map { currencies ->
                CurrencyLists(
                    main = currencies.map { it.asUi() },
                    withToman = (currencies + Currency(CurrencyInfo.TOMAN, price = 1, date = ""))
                        .sortedWith(
                            compareByDescending<Currency> { it.info.type }.thenBy { it.info.id }
                        )
                        .map { it.asUi() }
                )
            }
            .flowOn(mappingDispatcher)
            .onEach { lists ->
                _state.update {
                    val ids = lists.withToman.map { c -> c.info.id }
                    val pair = availablePair(it.startingCurrencyId, it.targetCurrencyId,
                        if (lists.main.isEmpty()) emptyList() else ids)
                    it.copy(
                        startingCurrencyId = pair.first,
                        targetCurrencyId = pair.second,
                        currencies = lists.main,
                        currenciesWithToman = lists.withToman,
                        currencyIds = if (it.currencyIds == ids) it.currencyIds else ids
                    ).recalculate()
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

    private fun resetConverter() {
        _state.update {
            it.copy(
                isChartModalVisible = false,
                isStartingCurrencyModalVisible = false,
                isDestinationCurrencyModalVisible = false,
                calculator = ConverterCalculator("0"),
                editingDestination = false,
                startingCurrencyAmount = "",
                destinationCurrencyAmount = "",
                currencyPickerQuery = ""
            )
        }
    }

    private fun isStartingCurrencyValid(amount: String): Boolean {
        if (amount.startsWith("0")) return false
        if (!amount.all { it in '0'..'9' }) return false
        if (amount.length > SOURCE_DIGITS) return false
        return true
    }

    private fun CurrencyState.recalculate(): CurrencyState =
        convertAmount(if (editingDestination) destinationCurrencyAmount else startingCurrencyAmount)

    private fun CurrencyState.convertAmount(amount: String): CurrencyState {
        val from = if (editingDestination) targetCurrencyId else startingCurrencyId
        val to = if (editingDestination) startingCurrencyId else targetCurrencyId
        val fromRate = currenciesWithToman.find { it.info.id == from }?.price ?: 0L
        val toRate = currenciesWithToman.find { it.info.id == to }?.price ?: 0L
        val converted = if (amount.isBlank() || fromRate <= 0 || toRate <= 0 || calculator.error != null) {
            ""
        } else {
            amount.toBigDecimal().multiply(fromRate.toBigDecimal())
                .divide(toRate.toBigDecimal(), 12, RoundingMode.HALF_UP)
                .stripTrailingZeros().toPlainString()
        }
        return if (editingDestination) {
            copy(destinationCurrencyAmount = amount, startingCurrencyAmount = converted)
        } else {
            copy(startingCurrencyAmount = amount, destinationCurrencyAmount = converted)
        }
    }

    private fun swapSelectedCurrencies() {
        _state.update {
            it.copy(
                editingDestination = it.startingCurrencyAmount.isNotEmpty() && !it.editingDestination,
                startingCurrencyId = it.targetCurrencyId,
                targetCurrencyId = it.startingCurrencyId,
                destinationCurrencyAmount = it.startingCurrencyAmount,
                startingCurrencyAmount = it.destinationCurrencyAmount
            )
        }
        pairTouched = true
        val current = _state.value
        viewModelScope.launch { savePreference { preferences?.saveConverterPair(current.startingCurrencyId, current.targetCurrencyId) } }
    }

    private fun fetchCurrencies() {
        if (_state.value.isLoading) return
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, refreshError = null) }
            repository.fetchCurrencies()
                .onSuccess { _state.update { it.copy(isLoading = false, lastRefresh = java.time.Instant.now()) } }
                .onError { error ->
                    _state.update { it.copy(isLoading = false, refreshError = error.asUiText()) }
                    _events.send(CurrencyEvent.Error(message = error.asUiText()))
                }
        }
    }
}
