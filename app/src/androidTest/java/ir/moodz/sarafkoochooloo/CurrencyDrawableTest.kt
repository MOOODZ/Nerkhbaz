package ir.moodz.sarafkoochooloo

import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Surface
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.unit.dp
import ir.moodz.sarafkoochooloo.domain.model.currency.CurrencyInfo
import ir.moodz.sarafkoochooloo.presentation.currency.component.CurrencyIcon
import ir.moodz.sarafkoochooloo.theme.NerkhbazTheme
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class CurrencyDrawableTest {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()

    // Break vectors: malformed vector paths, transparent assets, or tint making
    // a flag disappear against a light/dark surface. Commodity icons also render.
    @Test fun everyCurrencyDrawableRendersInLightAndDarkThemes() {
        val dark = mutableStateOf(false)
        compose.setContent {
            NerkhbazTheme(isDarkMode = dark.value) {
                Surface {
                    Column {
                        CurrencyInfo.entries.chunked(6).forEach { group ->
                            Row {
                                group.forEach { info ->
                                    CurrencyIcon(info, Modifier.size(40.dp).testTag(info.name))
                                }
                            }
                        }
                    }
                }
            }
        }
        listOf(false, true).forEach { isDark ->
            compose.runOnIdle { dark.value = isDark }
            CurrencyInfo.entries.forEach { info ->
                val pixels = compose.onNodeWithTag(info.name).assertIsDisplayed().captureToImage().toPixelMap()
                val background = pixels[0, 0]
                assertTrue("${info.name} must contain visible artwork (dark=$isDark)",
                    (0 until pixels.height).any { y ->
                        (0 until pixels.width).any { x -> pixels[x, y] != background }
                    })
            }
        }
    }
}
