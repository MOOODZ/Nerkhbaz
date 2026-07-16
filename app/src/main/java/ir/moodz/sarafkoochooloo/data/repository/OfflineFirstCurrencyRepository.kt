package ir.moodz.sarafkoochooloo.data.repository

import ir.moodz.sarafkoochooloo.domain.local.LocalDataSource
import ir.moodz.sarafkoochooloo.domain.model.currency.Currency
import ir.moodz.sarafkoochooloo.domain.remote.RemoteDataSource
import ir.moodz.sarafkoochooloo.domain.repository.CurrenciesRepository
import ir.moodz.sarafkoochooloo.domain.util.DataError
import ir.moodz.sarafkoochooloo.domain.util.Result
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.Flow

class OfflineFirstCurrencyRepository(
    private val remoteDataSource: RemoteDataSource,
    private val localDataSource: LocalDataSource,
    private val applicationScope: CoroutineScope
) : CurrenciesRepository {

    override fun getCurrencies(): Flow<List<Currency>> {
        return localDataSource.getCurrencies()
    }

    override suspend fun fetchCurrencies(): Result<Unit, DataError> {
        return when (val result = remoteDataSource.getCurrencies()) {
            is Result.Success -> {
                applicationScope.async {
                    localDataSource.upsertCurrencies(result.data)
                }.await()
                Result.Success(Unit)
            }

            is Result.Error -> Result.Error(result.error)
        }
    }

    override suspend fun getCurrenciesByDays(
        currencyTitle: String
    ): Result<List<Currency>, DataError> {
        return remoteDataSource.getCurrencyInfoByDays(currencyTitle)
    }

}