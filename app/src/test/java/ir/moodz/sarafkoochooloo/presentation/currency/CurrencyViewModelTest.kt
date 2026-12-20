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
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Rule
import org.junit.Test

class CurrencyViewModelTest {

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
    fun `collecting state fetches and exposes currencies`() = runTest {
        repo.currencies.value = listOf(usd)
        val vm = CurrencyViewModel(repo)

        vm.state.test {
            val state = awaitUntil { it.currencies.isNotEmpty() }
            assertEquals(CurrencyInfo.USD, state.currencies.single().info)
            assertEquals(1, repo.fetchCalls)
        }
    }

    @Test
    fun `fetch error emits error event`() = runTest {
        repo.fetchResult = Result.Error(DataError.Network.NO_INTERNET)
        val vm = CurrencyViewModel(repo)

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
    fun `converts starting amount to toman`() = runTest {
        repo.currencies.value = listOf(usd)
        val vm = CurrencyViewModel(repo)

        vm.state.test {
            awaitUntil { it.currenciesWithToman.isNotEmpty() }   // mapped on Dispatchers.Default
            vm.onAction(CurrencyAction.OnStartingCurrencyAmountChange("2"))
            val state = awaitUntil { it.destinationCurrencyAmount.isNotEmpty() }
            assertEquals("200000", state.destinationCurrencyAmount)
        }
    }

    @Test
    fun `rejects leading zero and non digits`() = runTest {
        val vm = CurrencyViewModel(repo)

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