package ir.moodz.sarafkoochooloo.data.repository

import ir.moodz.sarafkoochooloo.domain.model.currency.Currency
import ir.moodz.sarafkoochooloo.domain.model.currency.CurrencyInfo
import ir.moodz.sarafkoochooloo.domain.util.DataError
import ir.moodz.sarafkoochooloo.domain.util.Result
import ir.moodz.sarafkoochooloo.util.FakeLocalDataSource
import ir.moodz.sarafkoochooloo.util.FakeRemoteDataSource
import junit.framework.TestCase.assertEquals
import junit.framework.TestCase.assertNull
import kotlinx.coroutines.test.runTest
import org.junit.Test

class OfflineFirstCurrencyRepositoryTest {

    private val remote = FakeRemoteDataSource()
    private val local = FakeLocalDataSource()
    private val repo = OfflineFirstCurrencyRepository(remote, local)
    private val usd = Currency(CurrencyInfo.USD, 100, "")

    @Test
    fun `chart data is cached between calls`() = runTest {
        remote.daysResult = Result.Success(listOf(usd))
        repo.getCurrenciesByDays("USD")
        repo.getCurrenciesByDays("USD")
        assertEquals(1, remote.daysCalls)
    }

    @Test
    fun `different currencies are cached separately`() = runTest {
        remote.daysResult = Result.Success(listOf(usd))
        repo.getCurrenciesByDays("USD")
        repo.getCurrenciesByDays("EUR")
        assertEquals(2, remote.daysCalls)
    }

    @Test
    fun `fetch persists remote data`() = runTest {
        remote.currenciesResult = Result.Success(listOf(usd))
        assertEquals(Result.Success(Unit), repo.fetchCurrencies())
        assertEquals(listOf(usd), local.upserted)
    }

    @Test
    fun `fetch propagates local write error`() = runTest {
        remote.currenciesResult = Result.Success(listOf(usd))
        local.upsertResult = Result.Error(DataError.Local.DISK_FULL)
        assertEquals(Result.Error(DataError.Local.DISK_FULL), repo.fetchCurrencies())
    }

    @Test
    fun `fetch propagates remote error and skips db`() = runTest {
        remote.currenciesResult = Result.Error(DataError.Network.NO_INTERNET)
        assertEquals(Result.Error(DataError.Network.NO_INTERNET), repo.fetchCurrencies())
        assertNull(local.upserted)
    }
}