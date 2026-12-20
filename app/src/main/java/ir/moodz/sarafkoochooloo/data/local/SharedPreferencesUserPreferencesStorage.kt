package ir.moodz.sarafkoochooloo.data.local

import android.content.SharedPreferences
import ir.moodz.sarafkoochooloo.domain.local.UserPreferences
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.IOException

class SharedPreferencesUserPreferencesStorage(
    private val preferences: SharedPreferences,
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO
) : UserPreferencesStorage {
    override suspend fun read(): UserPreferences = withContext(ioDispatcher) {
        UserPreferences(
            currencyOrder = preferences.getString("currency_order", null).orEmpty().split(",").mapNotNull { it.toIntOrNull() },
            startingCurrencyId = preferences.getInt("converter_source", 1),
            targetCurrencyId = preferences.getInt("converter_target", 0)
        )
    }

    override suspend fun write(preferences: UserPreferences) = withContext(ioDispatcher) {
        val saved = this@SharedPreferencesUserPreferencesStorage.preferences.edit()
            .putString("currency_order", preferences.currencyOrder.joinToString(","))
            .putInt("converter_source", preferences.startingCurrencyId)
            .putInt("converter_target", preferences.targetCurrencyId)
            .commit()
        if (!saved) throw IOException("Could not save user preferences")
    }
}
