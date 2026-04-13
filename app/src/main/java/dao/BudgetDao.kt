package dao

import androidx.room.*
import kotlinx.coroutines.flow.Flow
import model.Budget

@Dao
interface BudgetDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBudget(budget: Budget)

    @Query("SELECT * FROM budget WHERE month = :month LIMIT 1")
    fun getBudgetForMonth(month: String): Flow<Budget?>

    @Query("SELECT * FROM budget")
    fun getAllBudgets(): Flow<List<Budget>>

    @Delete
    suspend fun deleteBudget(budget: Budget)
}
