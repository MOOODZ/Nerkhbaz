package ir.moodz.sarafkoochooloo.data.repository

import ir.moodz.sarafkoochooloo.domain.local.LocalDataSource
import ir.moodz.sarafkoochooloo.domain.model.CheckUpdate
import ir.moodz.sarafkoochooloo.domain.model.currency.Currency
import ir.moodz.sarafkoochooloo.domain.remote.RemoteDataSource
import ir.moodz.sarafkoochooloo.domain.repository.CurrenciesRepository
import ir.moodz.sarafkoochooloo.domain.util.DataError
import ir.moodz.sarafkoochooloo.domain.util.Result
import ir.moodz.sarafkoochooloo.domain.util.asEmptyDataResult
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import java.util.concurrent.ConcurrentHashMap

class OfflineFirstCurrencyRepository(
    private val remoteDataSource: RemoteDataSource,
    private val localDataSource: LocalDataSource
) : CurrenciesRepository {

    private class CachedDays(val savedAt: Long, val data: List<Currency>)
    private val daysCache = ConcurrentHashMap<String, CachedDays>()
    private companion object {
        const val CACHE_TTL_MS = 5 * 60_000L
    }

    override fun getCurrencies(): Flow<List<Currency>> = localDataSource.getCurrencies()

    override suspend fun fetchCurrencies(): Result<Unit, DataError> {
        return when (val result = remoteDataSource.getCurrencies()) {
            is Result.Success -> withContext(NonCancellable) {
                localDataSource.upsertCurrencies(result.data)
            }.asEmptyDataResult()
            is Result.Error -> Result.Error(result.error)
        }
    }

    override suspend fun getCurrenciesByDays(
        currencyTitle: String
    ): Result<List<Currency>, DataError> {
        val now = System.currentTimeMillis()
        val cached = daysCache[currencyTitle]
        if (cached != null && now - cached.savedAt < CACHE_TTL_MS) {
            return Result.Success(cached.data)
        }
        val result = remoteDataSource.getCurrencyInfoByDays(currencyTitle)
        return when {
            result is Result.Success -> {
                daysCache[currencyTitle] = CachedDays(now, result.data)
                result
            }
            cached != null -> Result.Success(cached.data)   // offline: serve stale data
            else -> result
        }
    }

    override suspend fun checkAppVersion(versionCode: Int): Result<CheckUpdate, DataError> =
        remoteDataSource.isAppVersionValid(versionCode)
}