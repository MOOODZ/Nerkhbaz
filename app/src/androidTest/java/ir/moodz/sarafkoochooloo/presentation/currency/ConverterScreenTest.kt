package ir.moodz.sarafkoochooloo.presentation.currency

import android.content.ClipboardManager
import android.content.Context
import androidx.activity.ComponentActivity
import androidx.navigation.compose.rememberNavController
import androidx.activity.compose.setContent
import androidx.compose.runtime.Composable
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.test.*
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.lifecycle.ViewModelStore
import ir.moodz.sarafkoochooloo.R
import ir.moodz.sarafkoochooloo.domain.local.UserPreferences
import ir.moodz.sarafkoochooloo.domain.local.UserPreferencesLocalDataSource
import ir.moodz.sarafkoochooloo.domain.model.CheckUpdate
import ir.moodz.sarafkoochooloo.domain.model.currency.Currency
import ir.moodz.sarafkoochooloo.domain.model.currency.CurrencyInfo
import ir.moodz.sarafkoochooloo.domain.repository.CurrenciesRepository
import ir.moodz.sarafkoochooloo.domain.util.Result
import ir.moodz.sarafkoochooloo.theme.NerkhbazTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flowOf
import org.junit.After
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test

class ConverterScreenTest {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()
    private val store = ViewModelStore()
    private lateinit var model: CurrencyViewModel
    private val preferences = MemoryPreferences()
    private fun text(id: Int) = compose.activity.getString(id)

    private fun show() {
        compose.runOnUiThread {
            model = CurrencyViewModel(FixtureRepository(), Dispatchers.Main.immediate, preferences)
            store.put("converter", model)
        }
        val content: @Composable () -> Unit = {
            val state by model.state.collectAsState()
            NerkhbazTheme {
                CurrencyNavHost(rememberNavController(), state, remember { SnackbarHostState() }, {}, {}, model::onAction)
            }
        }
        var host = compose.activity
        compose.setContent(content)
        // A cold-launch configuration change can replace the host before rates arrive.
        compose.waitUntil(10_000) {
            compose.activityRule.scenario.onActivity { activity ->
                if (activity !== host) {
                    host = activity
                    activity.setContent(content = content)
                }
            }
            model.state.value.currencyIds.size == 4
        }
        compose.mainClock.advanceTimeBy(1_000)
    }

    @After fun closeModel() { compose.runOnUiThread { store.clear() } }

    @Test fun pickerOffersSearchInsteadOfRequiringWheelScrolling() {
        show()
        compose.onNodeWithContentDescription(text(R.string.currency_convert)).performClick()
        compose.mainClock.advanceTimeBy(1_000)
        val description = compose.activity.getString(R.string.cd_change_currency, text(R.string.starting_currency))
        compose.onNodeWithContentDescription(description, useUnmergedTree = true).performClick()
        compose.mainClock.advanceTimeBy(1_000)
        val search = compose.onNode(hasSetTextAction() and hasText(text(R.string.converter_search)))
        search.performTextInput("missing-😀")
        compose.onNodeWithText(text(R.string.converter_no_results)).assertIsDisplayed()
        search.performTextReplacement("iQd")
        compose.onNode(hasText(text(R.string.iqd)) and hasText(CurrencyInfo.IQD.name)).assertIsDisplayed().performClick()
        compose.mainClock.advanceTimeBy(1_000)
        compose.runOnIdle {
            assertEquals(CurrencyInfo.IQD.id, model.state.value.startingCurrencyId)
            assertFalse(model.state.value.isStartingCurrencyModalVisible)
            assertEquals("", model.state.value.currencyPickerQuery)
            assertEquals(CurrencyInfo.IQD.id, preferences.current.value.startingCurrencyId)
        }
        compose.onNodeWithContentDescription(description, useUnmergedTree = true).assertIsDisplayed()
    }

    @Test fun copyIsDisabledForEmptyResultAndCopiesExactLargeAmount() {
        show()
        compose.onNodeWithContentDescription(text(R.string.currency_convert)).performClick()
        compose.mainClock.advanceTimeBy(1_000)
        val target = compose.onNodeWithContentDescription(text(R.string.destination_currency))
        target.assert(SemanticsMatcher.keyNotDefined(SemanticsActions.OnLongClick))
        "123456".forEach { compose.onNodeWithContentDescription(it.toString()).performScrollTo().performClick() }
        target.performScrollTo().performTouchInput { longClick() }
        compose.runOnIdle {
            val clipboard = compose.activity.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
            assertEquals("12345600000", clipboard.primaryClip?.getItemAt(0)?.text?.toString())
        }
    }

    @Test fun longPressCopiesRawAmountsWithoutChangingSelection() {
        show()
        compose.onNodeWithContentDescription(text(R.string.currency_convert)).performClick()
        compose.mainClock.advanceTimeBy(1_000)
        compose.onNodeWithContentDescription("2").performScrollTo().performClick()
        for ((title, expected) in listOf(R.string.starting_currency to "2", R.string.destination_currency to "200000")) {
            compose.onNodeWithContentDescription(text(title)).performScrollTo().performTouchInput { longClick() }
            compose.runOnIdle {
                val clipboard = compose.activity.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                assertEquals(expected, clipboard.primaryClip?.getItemAt(0)?.text?.toString())
                assertFalse(model.state.value.editingDestination)
            }
        }
    }

    @Test fun converterSwapsCurrenciesAndBothBackActionsReturnToRates() {
        show()
        val open = compose.onNodeWithContentDescription(text(R.string.currency_convert))
        open.performClick()
        compose.mainClock.advanceTimeBy(1_000)
        open.assertDoesNotExist()
        compose.onNodeWithContentDescription(text(R.string.converter_swap)).performClick()
        compose.runOnIdle {
            assertEquals(CurrencyInfo.TOMAN.id, model.state.value.startingCurrencyId)
            assertEquals(CurrencyInfo.USD.id, model.state.value.targetCurrencyId)
        }
        compose.onNodeWithContentDescription(text(R.string.back)).performClick()
        compose.mainClock.advanceTimeBy(1_000)
        open.assertIsDisplayed().performClick()
        compose.mainClock.advanceTimeBy(1_000)
        compose.activityRule.scenario.onActivity { it.onBackPressedDispatcher.onBackPressed() }
        compose.mainClock.advanceTimeBy(1_000)
        open.assertIsDisplayed()
    }

    @Test fun targetDropdownOpensPickerAndExpressionShowsLiveAnswer() {
        show()
        compose.onNodeWithContentDescription(text(R.string.currency_convert)).performClick()
        compose.mainClock.advanceTimeBy(1_000)
        val description = compose.activity.getString(R.string.cd_change_currency, text(R.string.destination_currency))
        compose.onNodeWithContentDescription(description, useUnmergedTree = true).performClick()
        compose.mainClock.advanceTimeBy(1_000)
        compose.runOnIdle { assertTrue(model.state.value.isDestinationCurrencyModalVisible) }
        compose.onNode(hasText(text(R.string.iqd)) and hasText(CurrencyInfo.IQD.name)).performClick()
        compose.mainClock.advanceTimeBy(1_000)
        compose.runOnIdle { assertEquals(CurrencyInfo.IQD.id, model.state.value.targetCurrencyId) }
        "2+3".forEach { compose.onNodeWithContentDescription(it.toString()).performClick() }
        compose.onNodeWithText("2+3", useUnmergedTree = true).assertIsDisplayed()
        compose.onNode(hasText("5") and hasAnyAncestor(hasContentDescription(text(R.string.starting_currency))),
            useUnmergedTree = true).assertIsDisplayed()
    }

    @Test fun calculatorUsesConvertedAmountAndCopiesComputedResult() {
        show()
        compose.onNodeWithContentDescription(text(R.string.currency_convert)).performClick()
        compose.mainClock.advanceTimeBy(1_000)
        compose.onNodeWithContentDescription("2").performScrollTo().performClick()
        compose.onNodeWithText("200,000").assertExists()
        compose.onNodeWithContentDescription(text(R.string.destination_currency)).performScrollTo().performClick()
        compose.onNodeWithContentDescription("×").performScrollTo().performClick()
        val target = compose.onNodeWithContentDescription(text(R.string.destination_currency))
        target.assert(SemanticsMatcher.keyNotDefined(SemanticsActions.OnLongClick))
        compose.onNodeWithContentDescription("3").performScrollTo().performClick()
        compose.onNodeWithText("=").performScrollTo().performClick()
        target.performScrollTo().performTouchInput { longClick() }
        compose.runOnIdle {
            val clipboard = compose.activity.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
            assertEquals("600000", clipboard.primaryClip?.getItemAt(0)?.text?.toString())
            assertEquals("6", model.state.value.startingCurrencyAmount)
        }
    }

    @Test fun chartShortcutOpensConverterWithSelectedCurrencyAndRemembersPair() {
        show()
        compose.onNodeWithText(text(R.string.iqd)).performScrollTo().performClick()
        compose.mainClock.advanceTimeBy(2_000)
        compose.onNodeWithContentDescription(text(R.string.converter_from_chart)).assertIsDisplayed().performClick()
        compose.mainClock.advanceTimeBy(1_000)
        compose.runOnIdle {
            assertFalse(model.state.value.isChartModalVisible)
            assertEquals(CurrencyInfo.IQD.id, model.state.value.startingCurrencyId)
            assertEquals(CurrencyInfo.TOMAN.id, model.state.value.targetCurrencyId)
            assertEquals(CurrencyInfo.IQD.id, preferences.current.value.startingCurrencyId)
        }
        compose.onNodeWithContentDescription(text(R.string.destination_currency)).assertIsDisplayed()
    }

    private class MemoryPreferences : UserPreferencesLocalDataSource {
        val current = MutableStateFlow(UserPreferences())
        override fun observePreferences() = current
        override suspend fun saveCurrencyOrder(ids: List<Int>) = Unit
        override suspend fun saveConverterPair(startingCurrencyId: Int, targetCurrencyId: Int) {
            current.value = current.value.copy(startingCurrencyId = startingCurrencyId, targetCurrencyId = targetCurrencyId)
        }
    }

    private class FixtureRepository : CurrenciesRepository {
        val rows = listOf(
            Currency(CurrencyInfo.USD, 100_000, "1405/9/29"),
            Currency(CurrencyInfo.AZN, 50_000, "1405/9/29"),
            Currency(CurrencyInfo.IQD, 100, "1405/9/29")
        )
        override fun getCurrencies() = flowOf(rows)
        override suspend fun fetchCurrencies() = Result.Success(Unit)
        override suspend fun getCurrenciesByDays(currencyTitle: String) = Result.Success(rows.filter { it.info.name == currencyTitle })
        override suspend fun checkAppVersion(versionCode: Int) = Result.Success(CheckUpdate(false, ""))
    }
}
