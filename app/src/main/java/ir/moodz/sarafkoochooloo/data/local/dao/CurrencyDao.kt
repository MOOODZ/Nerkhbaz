package ir.moodz.sarafkoochooloo.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Upsert
import ir.moodz.sarafkoochooloo.data.local.entity.CurrencyEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface CurrencyDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCurrencies(currencies: List<CurrencyEntity>)

    @Upsert
    suspend fun upsertCurrencies(currencies: List<CurrencyEntity>)

    @Query("SELECT * FROM currencies ORDER BY type,id ASC")
    fun getCurrencies(): Flow<List<CurrencyEntity>>

    @Query("DELETE FROM currencies")
    suspend fun deleteCurrencies()
}