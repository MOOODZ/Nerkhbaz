package ir.moodz.sarafkoochooloo.util

import ir.moodz.sarafkoochooloo.domain.local.LocalDataSource
import ir.moodz.sarafkoochooloo.domain.model.CheckUpdate
import ir.moodz.sarafkoochooloo.domain.model.currency.Currency
import ir.moodz.sarafkoochooloo.domain.remote.RemoteDataSource
import ir.moodz.sarafkoochooloo.domain.repository.CurrenciesRepository
import ir.moodz.sarafkoochooloo.domain.util.DataError
import ir.moodz.sarafkoochooloo.domain.util.Result
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flowOf

class FakeCurrenciesRepository : CurrenciesRepository {
    val currencies = MutableStateFlow<List<Currency>>(emptyList())
    var fetchResult: Result<Unit, DataError> = Result.Success(Unit)
    var fetchCalls = 0
    var pendingFetch: kotlinx.coroutines.CompletableDeferred<Unit>? = null

    override fun getCurrencies(): Flow<List<Currency>> = currencies
    override suspend fun fetchCurrencies(): Result<Unit, DataError> {
        fetchCalls++
        pendingFetch?.await()
        return fetchResult
    }
    override suspend fun getCurrenciesByDays(currencyTitle: String): Result<List<Currency>, DataError> =
        Result.Success(emptyList())
    override suspend fun checkAppVersion(versionCode: Int): Result<CheckUpdate, DataError> =
        Result.Success(CheckUpdate(isUpdatedNeeded = false, updateUrl = ""))
}

class FakeRemoteDataSource : RemoteDataSource {
    var currenciesResult: Result<List<Currency>, DataError.Network> = Result.Success(emptyList())
    var daysResult: Result<List<Currency>, DataError.Network> = Result.Success(emptyList())
    var daysCalls = 0

    override suspend fun getCurrencies() = currenciesResult
    override suspend fun getCurrencyInfoByDays(currencyTitle: String): Result<List<Currency>, DataError.Network> {
        daysCalls++
        return daysResult
    }
    override suspend fun isAppVersionValid(versionCode: Int): Result<CheckUpdate, DataError.Network> =
        Result.Success(CheckUpdate(false, ""))
}

class FakeLocalDataSource : LocalDataSource {
    var upsertResult: Result<List<Currency>, DataError.Local> = Result.Success(emptyList())
    var upserted: List<Currency>? = null

    override fun getCurrencies(): Flow<List<Currency>> = flowOf(emptyList())
    override suspend fun insertCurrencies(currencies: List<Currency>): Result<List<Currency>, DataError.Local> =
        Result.Success(currencies)
    override suspend fun upsertCurrencies(currencies: List<Currency>): Result<List<Currency>, DataError.Local> {
        upserted = currencies
        return upsertResult
    }
    override suspend fun deleteCurrencies() = Unit
}
