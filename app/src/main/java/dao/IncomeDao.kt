package dao

import androidx.room.*
import kotlinx.coroutines.flow.Flow
import model.Income

@Dao
interface IncomeDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertIncome(income: Income)

    @Query("SELECT * FROM income")
    fun getAllIncome(): Flow<List<Income>>

    @Delete
    suspend fun deleteIncome(income: Income)
}
