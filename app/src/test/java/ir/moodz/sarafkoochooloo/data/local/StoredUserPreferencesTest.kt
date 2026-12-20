package ir.moodz.sarafkoochooloo.data.local

import ir.moodz.sarafkoochooloo.domain.local.UserPreferences
import ir.moodz.sarafkoochooloo.domain.model.currency.CurrencyInfo
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.*
import org.junit.Test
import java.io.IOException

class StoredUserPreferencesTest {
    class Storage(var value: UserPreferences = UserPreferences()) : UserPreferencesStorage {
        var failWrite = false
        override suspend fun read() = value
        override suspend fun write(preferences: UserPreferences) {
            if (failWrite) throw IOException("disk full")
            value = preferences
        }
    }
    @Test fun `custom order persists and survives recreation offline`() = runTest {
        val disk = Storage()
        val source = StoredUserPreferences(disk)
        source.saveCurrencyOrder(listOf(2, 1))
        assertEquals(listOf(2, 1), StoredUserPreferences(disk).observePreferences().first().currencyOrder)
    }
    @Test fun `restore discards unknown order and invalid pair`() = runTest {
        val source = StoredUserPreferences(Storage(UserPreferences(listOf(1, 1, -1, 999, 0), 999, 999)))
        assertEquals(UserPreferences(listOf(1)), source.observePreferences().first())
    }
    @Test fun `converter pair persists without losing order`() = runTest {
        val disk = Storage(UserPreferences(listOf(1)))
        StoredUserPreferences(disk).saveConverterPair(2, 3)
        assertEquals(UserPreferences(listOf(1), 2, 3), StoredUserPreferences(disk).observePreferences().first())
    }
    @Test fun `identical converter pair is restored as default`() = runTest {
        val source = StoredUserPreferences(Storage(UserPreferences(emptyList(), 2, 2)))
        assertEquals(UserPreferences(), source.observePreferences().first())
    }
    @Test fun `failed persistence never publishes order as saved`() = runTest {
        val disk = Storage().apply { failWrite = true }
        val source = StoredUserPreferences(disk)
        var failed = false
        try { source.saveCurrencyOrder(listOf(1)) } catch (_: IOException) { failed = true }
        assertTrue(failed)
        assertTrue(source.observePreferences().first().currencyOrder.isEmpty())
    }
}
