package ir.moodz.sarafkoochooloo.presentation.currency

import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.remember
import androidx.compose.ui.test.*
import androidx.compose.ui.unit.dp
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import ir.moodz.sarafkoochooloo.R
import ir.moodz.sarafkoochooloo.domain.model.currency.CurrencyInfo
import ir.moodz.sarafkoochooloo.presentation.currency.component.CurrencyItem
import ir.moodz.sarafkoochooloo.presentation.currency.model.CurrencyUi
import ir.moodz.sarafkoochooloo.presentation.util.UiText
import ir.moodz.sarafkoochooloo.presentation.util.toThousandSeparator
import ir.moodz.sarafkoochooloo.theme.NerkhbazTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test

class CurrencyScreenTest {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()
    @Before fun keepTestHostAwake() {
        compose.activityRule.scenario.onActivity {
            it.window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        }
    }
    private val dollar = CurrencyUi(CurrencyInfo.USD, 5_123_456_789L, "")
    private fun text(id: Int) = compose.activity.getString(id)
    private fun show(state: CurrencyState, actions: MutableList<CurrencyAction> = mutableListOf()) {
        compose.setContent {
            NerkhbazTheme {
                CurrencyScreen(state, remember { SnackbarHostState() }, {}, actions::add)
            }
        }
        compose.mainClock.advanceTimeBy(1_000)
        compose.waitUntil(10_000) { compose.onAllNodes(isRoot()).fetchSemanticsNodes(atLeastOneRootRequired = false).isNotEmpty() }
    }

    @Test fun successfulRefreshBeforeRatesArriveDoesNotFlashAnEmptyCard() {
        show(CurrencyState(lastRefresh = java.time.Instant.EPOCH))
        compose.onNodeWithText(text(R.string.home_empty_title)).assertDoesNotExist()
        compose.onNodeWithText(text(R.string.home_refresh)).assertDoesNotExist()
        compose.onNode(hasSetTextAction()).assertIsDisplayed()
    }

    @Test fun loadingKeepsTheStatusCardHidden() {
        show(CurrencyState(isLoading = true))
        compose.onNodeWithText(text(R.string.home_refreshing)).assertDoesNotExist()
        compose.onNodeWithText(text(R.string.home_empty_title)).assertDoesNotExist()
        compose.onNode(hasSetTextAction()).assertIsDisplayed()
    }

    @Test fun currencyRow_alignsIconTitleAndPrice() {
        show(CurrencyState(currencies = listOf(dollar), lastRefresh = java.time.Instant.EPOCH))
        fun bounds(matcher: SemanticsMatcher) = compose.onNode(matcher, useUnmergedTree = true)
            .assertIsDisplayed().fetchSemanticsNode().boundsInRoot
        val icon = bounds(hasTestTag("currency_icon"))
        val title = bounds(hasText(text(R.string.usd)))
        val price = bounds(hasText(dollar.price.toThousandSeparator()))
        assertEquals("Icon and title", icon.center.y, title.center.y, 1f)
        assertEquals("Title and price", title.center.y, price.center.y, 1f)
        assertTrue(price.right <= title.left && title.right <= icon.left)
    }

    @Test fun updatedRates_showRefreshTimeAndUnitLeftOfPrice() {
        show(CurrencyState(currencies = listOf(dollar), lastRefresh = java.time.Instant.parse("2026-12-20T12:05:00Z")))
        compose.onNodeWithText("1405/9/29  15:35", substring = true).assertIsDisplayed()
        compose.onNodeWithText(text(R.string.home_refresh)).assertDoesNotExist()
        val unit = compose.onNodeWithText(text(R.string.home_unit), useUnmergedTree = true)
            .assertIsDisplayed().fetchSemanticsNode().boundsInRoot
        val price = compose.onNodeWithText(dollar.price.toThousandSeparator(), useUnmergedTree = true)
            .assertIsDisplayed().fetchSemanticsNode().boundsInRoot
        assertTrue(unit.right <= price.left && unit.center.y in price.top..price.bottom)
    }

    @Test fun priceAboveIntMax_isExactAndRowOpensChart() {
        var clicked = false
        compose.setContent { NerkhbazTheme { CurrencyItem(currency = dollar, onClick = { clicked = true }) } }
        compose.onNodeWithText(dollar.price.toThousandSeparator()).assertIsDisplayed()
        compose.onNodeWithText(text(R.string.usd)).performClick()
        compose.runOnIdle { assertTrue(clicked) }
    }

    @Test fun failedRefresh_keepsCachedRatesAndOffersRetry() {
        val actions = mutableListOf<CurrencyAction>()
        show(CurrencyState(currencies = listOf(dollar), refreshError = UiText.DynamicString("offline")), actions)
        compose.onNodeWithText(text(R.string.home_cached_hint)).assertIsDisplayed()
        compose.onNodeWithText(text(R.string.usd)).assertIsDisplayed()
        compose.onNodeWithText(text(R.string.home_retry)).performClick()
        compose.runOnIdle { assertEquals(CurrencyAction.OnPullDownRefresh, actions.last()) }
    }

    @Test fun queryAndCategory_dispatchActionsAndConverterRemainsReachable() {
        val actions = mutableListOf<CurrencyAction>()
        show(CurrencyState(currencies = listOf(dollar)), actions)
        compose.onNode(hasSetTextAction()).performTextInput("USD")
        compose.onNodeWithText(text(R.string.home_coins)).performScrollTo().performClick()
        compose.onNodeWithContentDescription(text(R.string.currency_convert)).performClick()
        compose.runOnIdle {
            assertTrue(actions.contains(CurrencyAction.OnSearchQueryChange("USD")))
            assertTrue(actions.contains(CurrencyAction.OnCategorySelect(CurrencyCategory.COINS)))
            assertEquals(CurrencyAction.OnOpenConverter, actions.last())
        }
    }

    @Test fun emptySearchResults_offersResetRatherThanNetworkError() {
        val actions = mutableListOf<CurrencyAction>()
        show(CurrencyState(currencies = listOf(dollar), searchQuery = "not-a-currency"), actions)
        compose.onNodeWithText(text(R.string.home_no_results)).assertIsDisplayed()
        compose.onNodeWithText(text(R.string.home_reset_filters)).performClick()
        compose.runOnIdle {
            assertTrue(actions.contains(CurrencyAction.OnSearchQueryChange("")))
            assertTrue(actions.contains(CurrencyAction.OnCategorySelect(CurrencyCategory.ALL)))
        }
    }

    @Test fun targetDropdownStaysLeftAndKeypadRowsRemainCompact() {
        compose.setContent {
            NerkhbazTheme {
                ir.moodz.sarafkoochooloo.presentation.currency.component.ConverterScreen(
                    state = CurrencyState(startingCurrencyId = CurrencyInfo.AZN.id, startingCurrencyAmount = "1"),
                    onAction = {},
                    onBack = {}
                )
            }
        }
        val name = text(R.string.azn)
        val arrowDescription = compose.activity.getString(R.string.cd_change_currency, text(R.string.starting_currency))
        val selector = compose.onNode(hasClickAction() and hasText(name))
            .assertIsDisplayed().fetchSemanticsNode().boundsInRoot
        val arrow = compose.onNodeWithContentDescription(arrowDescription, useUnmergedTree = true)
            .assertIsDisplayed().fetchSemanticsNode().boundsInRoot
        val input = compose.onNode(hasContentDescription(text(R.string.starting_currency)) and hasText("1"))
            .assertIsDisplayed().fetchSemanticsNode().boundsInRoot
        val gap = with(compose.density) { 4.dp.toPx() }
        val keys = listOf("÷", "×", "−", "+").map {
            compose.onNodeWithContentDescription(it).fetchSemanticsNode().boundsInRoot
        }
        keys.zipWithNext().forEach { (above, below) ->
            assertEquals("Keypad row gap", gap, below.top - above.bottom, 2f)
        }
        assertTrue("Dropdown arrow must fit inside its selector", arrow.left >= selector.left && arrow.right <= selector.right)
        val targetDescription = compose.activity.getString(R.string.cd_change_currency, text(R.string.destination_currency))
        val target = compose.onNodeWithContentDescription(targetDescription, useUnmergedTree = true)
            .assertIsDisplayed().fetchSemanticsNode().boundsInRoot
        assertTrue(target.right < selector.left && target.bottom < input.top)
        val swap = compose.onNodeWithContentDescription(text(R.string.converter_swap))
            .assertIsDisplayed().fetchSemanticsNode().boundsInRoot
        assertTrue(target.right <= swap.left && swap.right <= selector.left + 1f)
    }
}
