package ir.moodz.sarafkoochooloo.domain.local

import ir.moodz.sarafkoochooloo.domain.model.currency.CurrencyInfo
import kotlinx.coroutines.flow.Flow

data class UserPreferences(
    val currencyOrder: List<Int> = emptyList(),
    val startingCurrencyId: Int = CurrencyInfo.USD.id,
    val targetCurrencyId: Int = CurrencyInfo.TOMAN.id
)

interface UserPreferencesLocalDataSource {
    fun observePreferences(): Flow<UserPreferences>
    suspend fun saveCurrencyOrder(ids: List<Int>)
    suspend fun saveConverterPair(startingCurrencyId: Int, targetCurrencyId: Int)
}
