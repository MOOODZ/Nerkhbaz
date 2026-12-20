package ir.moodz.sarafkoochooloo.data.local

import ir.moodz.sarafkoochooloo.domain.local.UserPreferences
import ir.moodz.sarafkoochooloo.domain.local.UserPreferencesLocalDataSource
import ir.moodz.sarafkoochooloo.domain.model.currency.CurrencyInfo
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

interface UserPreferencesStorage {
    suspend fun read(): UserPreferences
    suspend fun write(preferences: UserPreferences)
}

class StoredUserPreferences(private val storage: UserPreferencesStorage) : UserPreferencesLocalDataSource {
    private val mutex = Mutex()
    private val state = MutableStateFlow(UserPreferences())
    private var loaded = false
    private val validIds = CurrencyInfo.entries.map { it.id }.toSet()

    private fun cleanOrder(ids: List<Int>) = ids.distinct().filter { it in validIds && it != CurrencyInfo.TOMAN.id }

    private suspend fun load() {
        if (!loaded) {
            val saved = storage.read()
            val pairValid = saved.startingCurrencyId in validIds && saved.targetCurrencyId in validIds &&
                saved.startingCurrencyId != saved.targetCurrencyId
            state.value = saved.copy(
                currencyOrder = cleanOrder(saved.currencyOrder),
                startingCurrencyId = if (pairValid) saved.startingCurrencyId else CurrencyInfo.USD.id,
                targetCurrencyId = if (pairValid) saved.targetCurrencyId else CurrencyInfo.TOMAN.id
            )
            loaded = true
        }
    }

    override fun observePreferences(): Flow<UserPreferences> = flow {
        mutex.withLock { load() }
        emitAll(state)
    }

    override suspend fun saveCurrencyOrder(ids: List<Int>) = mutex.withLock {
        load()
        val next = state.value.copy(currencyOrder = cleanOrder(ids))
        storage.write(next)
        state.value = next
    }

    override suspend fun saveConverterPair(startingCurrencyId: Int, targetCurrencyId: Int) = mutex.withLock {
        if (startingCurrencyId !in validIds || targetCurrencyId !in validIds || startingCurrencyId == targetCurrencyId) return@withLock
        load()
        val next = state.value.copy(startingCurrencyId = startingCurrencyId, targetCurrencyId = targetCurrencyId)
        storage.write(next)
        state.value = next
    }
}
