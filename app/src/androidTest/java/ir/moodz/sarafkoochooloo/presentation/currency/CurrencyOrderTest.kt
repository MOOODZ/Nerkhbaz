package ir.moodz.sarafkoochooloo.presentation.currency

import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.remember
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import ir.moodz.sarafkoochooloo.R
import ir.moodz.sarafkoochooloo.domain.model.currency.CurrencyInfo
import ir.moodz.sarafkoochooloo.presentation.currency.model.CurrencyUi
import ir.moodz.sarafkoochooloo.theme.NerkhbazTheme
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test

class CurrencyOrderTest {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()
    @Before fun keepHostAwake() {
        compose.activityRule.scenario.onActivity {
            it.window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        }
    }
    private val dollar = CurrencyUi(CurrencyInfo.USD, 5_123_456_789L, "")
    private fun text(id: Int) = compose.activity.getString(id)
    private fun show(state: CurrencyState, actions: MutableList<CurrencyAction>) {
        compose.setContent { NerkhbazTheme {
            CurrencyScreen(state, remember { SnackbarHostState() }, {}, actions::add)
        } }
        compose.mainClock.advanceTimeBy(1_000)
        compose.waitUntil(10000) { compose.onAllNodes(isRoot()).fetchSemanticsNodes(atLeastOneRootRequired = false).isNotEmpty() }
    }

    @Test fun dragMovesRateWithoutOpeningChart() {
        val actions = mutableListOf<CurrencyAction>()
        val euro = CurrencyUi(CurrencyInfo.EUR, 100L, "")
        show(CurrencyState(currencies = listOf(dollar, euro)), actions)
        compose.onNodeWithText(text(R.string.currencies_coin_gold)).assertIsDisplayed()
        compose.onNodeWithText(text(R.string.eur)).performScrollTo()
        compose.onNodeWithText(text(R.string.usd)).performTouchInput {
            down(center)
            advanceEventTime(700)
            moveBy(androidx.compose.ui.geometry.Offset(0f, height.toFloat()), 200)
            up()
        }
        compose.runOnIdle {
            assertEquals(listOf(CurrencyAction.OnReorder(listOf(euro.info.id, dollar.info.id))), actions)
        }
    }
}
