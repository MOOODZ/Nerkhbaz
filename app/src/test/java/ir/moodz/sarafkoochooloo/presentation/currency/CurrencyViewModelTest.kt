@file:OptIn(ExperimentalCoroutinesApi::class)

package ir.moodz.sarafkoochooloo.presentation.currency

import app.cash.turbine.ReceiveTurbine
import app.cash.turbine.test
import ir.moodz.sarafkoochooloo.R
import ir.moodz.sarafkoochooloo.domain.model.currency.Currency
import ir.moodz.sarafkoochooloo.domain.model.currency.CurrencyInfo
import ir.moodz.sarafkoochooloo.domain.util.DataError
import ir.moodz.sarafkoochooloo.domain.util.Result
import ir.moodz.sarafkoochooloo.presentation.util.UiText
import ir.moodz.sarafkoochooloo.util.FakeCurrenciesRepository
import ir.moodz.sarafkoochooloo.util.MainDispatcherRule
import junit.framework.TestCase.assertEquals
import org.junit.Assert.assertTrue
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Rule
import org.junit.Test

class CurrencyViewModelTest {
    @Test fun `initial empty cache does not discard remembered pair before rates arrive`() = runTest {
        val disk = ir.moodz.sarafkoochooloo.data.local.StoredUserPreferencesTest.Storage(
            ir.moodz.sarafkoochooloo.domain.local.UserPreferences(emptyList(), 2, 1))
        val vm = CurrencyViewModel(repo, UnconfinedTestDispatcher(testScheduler),
            ir.moodz.sarafkoochooloo.data.local.StoredUserPreferences(disk))
        vm.state.test {
            awaitUntil { it.currencyIds.isNotEmpty() }
            repo.currencies.value = listOf(usd, Currency(CurrencyInfo.EUR, 200_000, ""))
            val loaded = awaitUntil { it.currencies.isNotEmpty() }
            assertEquals(2, loaded.startingCurrencyId)
            assertEquals(1, loaded.targetCurrencyId)
        }
    }
    @Test fun `failed order save preserves previous selection and reports retry error`() = runTest {
        val disk = ir.moodz.sarafkoochooloo.data.local.StoredUserPreferencesTest.Storage(
            ir.moodz.sarafkoochooloo.domain.local.UserPreferences(listOf(1))).apply { failWrite = true }
        repo.currencies.value = listOf(usd)
        val vm = CurrencyViewModel(repo, UnconfinedTestDispatcher(testScheduler),
            ir.moodz.sarafkoochooloo.data.local.StoredUserPreferences(disk))
        vm.state.test {
            awaitUntil { it.currencies.isNotEmpty() }
            vm.events.test {
                vm.onAction(CurrencyAction.OnReorder(listOf(2, 1)))
                val event = awaitItem() as CurrencyEvent.Error
                assertEquals(R.string.preferences_save_failed, (event.message as UiText.StringResource).id)
            }
            assertEquals(listOf(1), vm.state.value.currencyOrder)
        }
    }

    @Test fun `swapped converter pair survives screen reopen and ViewModel recreation`() = runTest {
        val disk = ir.moodz.sarafkoochooloo.data.local.StoredUserPreferencesTest.Storage()
        val source = ir.moodz.sarafkoochooloo.data.local.StoredUserPreferences(disk)
        repo.currencies.value = listOf(usd, Currency(CurrencyInfo.EUR, 200_000, ""))
        val vm = CurrencyViewModel(repo, UnconfinedTestDispatcher(testScheduler), source)
        vm.state.test {
            awaitUntil { it.currencies.isNotEmpty() }
            vm.onAction(CurrencyAction.OnSelectStartingCurrency(2))
            awaitUntil { it.startingCurrencyId == 2 }
            vm.onAction(CurrencyAction.OnSwapConvertingCurrenciesClick)
            awaitUntil { it.startingCurrencyId == 0 && it.targetCurrencyId == 2 }
            vm.onAction(CurrencyAction.OnCalculatorKey("2"))
            awaitUntil { it.startingCurrencyAmount == "2" }
            vm.onAction(CurrencyAction.OnOpenConverter)
            val reopened = awaitUntil { it.startingCurrencyAmount.isEmpty() }
            assertEquals(0, reopened.startingCurrencyId)
            assertEquals(2, reopened.targetCurrencyId)
        }
        val recreated = CurrencyViewModel(repo, UnconfinedTestDispatcher(testScheduler),
            ir.moodz.sarafkoochooloo.data.local.StoredUserPreferences(disk))
        recreated.state.test {
            val restored = awaitUntil { it.currencies.isNotEmpty() }
            assertEquals(0, restored.startingCurrencyId)
            assertEquals(2, restored.targetCurrencyId)
        }
    }
    @Test fun `positions restore and change without changing cached rates`() = runTest {
        val disk = ir.moodz.sarafkoochooloo.data.local.StoredUserPreferencesTest.Storage(
            ir.moodz.sarafkoochooloo.domain.local.UserPreferences(listOf(1)))
        repo.currencies.value = listOf(usd)
        val vm = CurrencyViewModel(repo, UnconfinedTestDispatcher(testScheduler),
            ir.moodz.sarafkoochooloo.data.local.StoredUserPreferences(disk))
        vm.state.test {
            val loaded = awaitUntil { it.currencies.isNotEmpty() }
            assertEquals(listOf(1), loaded.currencyOrder)
            vm.onAction(CurrencyAction.OnReorder(listOf(2, 1)))
            val changed = awaitUntil { it.currencyOrder == listOf(2, 1) }
            assertEquals(usd.price, changed.currencies.single().price)
            assertEquals(listOf(2, 1), disk.value.currencyOrder)
        }
    }

    @Test fun `converter remembers valid pair and shortcut opens converter instead of chart`() = runTest {
        val disk = ir.moodz.sarafkoochooloo.data.local.StoredUserPreferencesTest.Storage(
            ir.moodz.sarafkoochooloo.domain.local.UserPreferences(emptyList(), 2, 1))
        repo.currencies.value = listOf(usd, Currency(CurrencyInfo.EUR, 200_000, ""))
        val vm = CurrencyViewModel(repo, UnconfinedTestDispatcher(testScheduler),
            ir.moodz.sarafkoochooloo.data.local.StoredUserPreferences(disk))
        vm.state.test {
            val loaded = awaitUntil { it.currencies.isNotEmpty() }
            assertEquals(2, loaded.startingCurrencyId)
            assertEquals(1, loaded.targetCurrencyId)
            vm.onAction(CurrencyAction.OnConvertCurrency(1))
            val opened = awaitUntil { it.startingCurrencyId == 1 && it.targetCurrencyId == 0 }
            assertEquals(1, opened.startingCurrencyId)
            assertEquals(0, opened.targetCurrencyId)
            assertEquals(false, opened.isChartModalVisible)
            assertEquals(1, disk.value.startingCurrencyId)
            assertEquals(0, disk.value.targetCurrencyId)
        }
    }

    @Test fun `missing restored rate falls back and picker query clears on close`() = runTest {
        val disk = ir.moodz.sarafkoochooloo.data.local.StoredUserPreferencesTest.Storage(
            ir.moodz.sarafkoochooloo.domain.local.UserPreferences(emptyList(), 2, 3))
        repo.currencies.value = listOf(usd)
        val vm = CurrencyViewModel(repo, UnconfinedTestDispatcher(testScheduler),
            ir.moodz.sarafkoochooloo.data.local.StoredUserPreferences(disk))
        vm.state.test {
            val loaded = awaitUntil { it.currencies.isNotEmpty() }
            assertEquals(1, loaded.startingCurrencyId)
            assertEquals(0, loaded.targetCurrencyId)
            vm.onAction(CurrencyAction.OnCurrencyPickerQueryChange("usd"))
            assertEquals("usd", awaitUntil { it.currencyPickerQuery.isNotEmpty() }.currencyPickerQuery)
            vm.onAction(CurrencyAction.OnToggleStartingCurrencyModal)
            assertEquals("", awaitUntil { it.isStartingCurrencyModalVisible }.currencyPickerQuery)
        }
    }

    @get:Rule
    val mainRule = MainDispatcherRule()

    private val repo = FakeCurrenciesRepository()
    private val usd = Currency(CurrencyInfo.USD, price = 100_000, date = "")

    private suspend fun <T> ReceiveTurbine<T>.awaitUntil(predicate: (T) -> Boolean): T {
        while (true) {
            val item = awaitItem()
            if (predicate(item)) return item
        }
    }

    @Test
    fun `failed refresh keeps cached prices and exposes persistent retry state`() = runTest {
        repo.currencies.value = listOf(usd)
        repo.fetchResult = Result.Error(DataError.Network.NO_INTERNET)
        val vm = CurrencyViewModel(repo, UnconfinedTestDispatcher(testScheduler))
        vm.state.test {
            val state = awaitUntil { it.currencies.isNotEmpty() && !it.isLoading }
            assertEquals(R.string.error_no_internet,
                (state.refreshError as? UiText.StringResource)?.id)
            assertEquals(false, state.hasRefreshed)
            repo.fetchResult = Result.Success(Unit)
            vm.onAction(CurrencyAction.OnPullDownRefresh)
            val recovered = awaitUntil { it.hasRefreshed }
            assertEquals(null, recovered.refreshError)
            assertEquals(usd.price, recovered.currencies.single().price)
        }
    }

    @Test
    fun `refresh keeps prices visible and ignores repeated gestures while pending`() = runTest {
        repo.currencies.value = listOf(usd)
        val vm = CurrencyViewModel(repo, UnconfinedTestDispatcher(testScheduler))
        vm.state.test {
            awaitUntil { it.currencies.isNotEmpty() && !it.isLoading }
            repo.pendingFetch = kotlinx.coroutines.CompletableDeferred()
            vm.onAction(CurrencyAction.OnPullDownRefresh)
            val pending = awaitUntil { it.isLoading }
            assertEquals(usd.price, pending.currencies.single().price)
            vm.onAction(CurrencyAction.OnPullDownRefresh)
            assertEquals(2, repo.fetchCalls)
            repo.pendingFetch?.complete(Unit)
            awaitUntil { !it.isLoading }
        }
    }

    @Test
    fun `collecting state fetches and exposes currencies`() = runTest {
        repo.currencies.value = listOf(usd)
        val vm = CurrencyViewModel(repo, UnconfinedTestDispatcher(testScheduler))

        vm.state.test {
            val state = awaitUntil { it.currencies.isNotEmpty() }
            assertEquals(CurrencyInfo.USD, state.currencies.single().info)
            assertEquals(1, repo.fetchCalls)
        }
    }

    @Test
    fun `fetch error emits error event`() = runTest {
        repo.fetchResult = Result.Error(DataError.Network.NO_INTERNET)
        val vm = CurrencyViewModel(repo, UnconfinedTestDispatcher(testScheduler))

        vm.events.test {
            // subscribing to state is what triggers the lazy load (onStart)
            backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
                vm.state.collect {}
            }
            val event = awaitItem() as CurrencyEvent.Error
            assertEquals(
                R.string.error_no_internet,
                (event.message as UiText.StringResource).id
            )
        }
    }

    @Test
    fun `source entry stops at fifteen digits and keeps the full conversion`() = runTest {
        repo.currencies.value = listOf(usd)
        val vm = CurrencyViewModel(repo, UnconfinedTestDispatcher(testScheduler))
        vm.state.test {
            awaitUntil { it.currencies.isNotEmpty() }
            "1234567890123456".forEach { vm.onAction(CurrencyAction.OnCalculatorKey(it.toString())) }
            assertEquals("123456789012345", vm.state.value.startingCurrencyAmount)
            assertEquals("12345678901234500000", vm.state.value.destinationCurrencyAmount)
            vm.onAction(CurrencyAction.OnCalculatorKey("⌫"))
            vm.onAction(CurrencyAction.OnCalculatorKey("9"))
            assertEquals("123456789012349", vm.state.value.startingCurrencyAmount)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `keypad converts decimals and calculates a fee on the destination`() = runTest {
        repo.currencies.value = listOf(usd)
        val vm = CurrencyViewModel(repo, UnconfinedTestDispatcher(testScheduler))
        fun press(keys: String) = keys.forEach { vm.onAction(CurrencyAction.OnCalculatorKey(it.toString())) }
        vm.state.test {
            awaitUntil { it.currencies.isNotEmpty() }
            press("2.5")
            assertEquals("250000", vm.state.value.destinationCurrencyAmount)
            vm.onAction(CurrencyAction.OnSelectAmount(destination = true))
            press("+10%=")
            assertEquals("275000", vm.state.value.destinationCurrencyAmount)
            assertEquals("2.75", vm.state.value.startingCurrencyAmount)
            vm.onAction(CurrencyAction.OnCalculatorKey("AC"))
            assertEquals("", vm.state.value.destinationCurrencyAmount)
            assertEquals("", vm.state.value.startingCurrencyAmount)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `converts starting amount to toman`() = runTest {
        repo.currencies.value = listOf(usd)
        val vm = CurrencyViewModel(repo, UnconfinedTestDispatcher(testScheduler))

        vm.state.test {
            awaitUntil { it.currenciesWithToman.isNotEmpty() }   // mapped on Dispatchers.Default
            vm.onAction(CurrencyAction.OnStartingCurrencyAmountChange("2"))
            val state = awaitUntil { it.destinationCurrencyAmount.isNotEmpty() }
            assertEquals("200000", state.destinationCurrencyAmount)
        }
    }

    @Test
    fun `rejects leading zero and non digits`() = runTest {
        val vm = CurrencyViewModel(repo, UnconfinedTestDispatcher(testScheduler))

        vm.state.test {
            awaitItem()
            vm.onAction(CurrencyAction.OnStartingCurrencyAmountChange("0"))
            vm.onAction(CurrencyAction.OnStartingCurrencyAmountChange("12a"))
            vm.onAction(CurrencyAction.OnStartingCurrencyAmountChange("12"))
            val state = awaitUntil { it.startingCurrencyAmount.isNotEmpty() }
            assertEquals("12", state.startingCurrencyAmount)
        }
    }
}
