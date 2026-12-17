package ir.moodz.baselineprofile

import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.uiautomator.By
import androidx.test.uiautomator.UiDevice
import androidx.test.uiautomator.UiObject2
import androidx.test.uiautomator.Until

internal val targetAppId: String
    get() = requireNotNull(InstrumentationRegistry.getArguments().getString("targetAppId")) {
        "targetAppId not passed as instrumentation runner arg"
    }.also { require(it.isNotBlank()) { "targetAppId must not be blank" } }

internal fun UiDevice.waitForPopulatedCurrencyList(): UiObject2 =
    checkNotNull(wait(Until.findObject(By.res("currency_list_populated")), 30_000)) {
        "Currency list did not populate within 30 seconds; check connectivity or cached price data"
    }
