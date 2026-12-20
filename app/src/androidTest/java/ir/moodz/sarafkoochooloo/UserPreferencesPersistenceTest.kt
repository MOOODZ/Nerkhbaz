package ir.moodz.sarafkoochooloo

import android.content.Context
import androidx.test.platform.app.InstrumentationRegistry
import ir.moodz.sarafkoochooloo.data.local.SharedPreferencesUserPreferencesStorage
import ir.moodz.sarafkoochooloo.data.local.StoredUserPreferences
import ir.moodz.sarafkoochooloo.domain.model.currency.CurrencyInfo
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Test
import java.util.UUID

class UserPreferencesPersistenceTest {
    @Test fun recreatedPreferenceSourceRestoresOrderAndConverterPair() = runBlocking {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        // Dedicated fixture file; never read, reset, or overwrite user preferences.
        val name = "preferences_fixture_${UUID.randomUUID()}"
        fun reopen() = StoredUserPreferences(SharedPreferencesUserPreferencesStorage(
            context.getSharedPreferences(name, Context.MODE_PRIVATE)))
        val first = reopen()
        first.saveCurrencyOrder(listOf(2, 1))
        first.saveConverterPair(CurrencyInfo.IQD.id, CurrencyInfo.TOMAN.id)

        val restored = reopen().observePreferences().first()
        assertEquals(listOf(2, 1), restored.currencyOrder)
        assertEquals(CurrencyInfo.IQD.id, restored.startingCurrencyId)
        assertEquals(CurrencyInfo.TOMAN.id, restored.targetCurrencyId)
    }
}
