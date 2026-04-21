package dao

import androidx.room.*
import kotlinx.coroutines.flow.Flow
import model.Income

@Dao
interface IncomeDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertIncome(income: Income)

    @Update
    suspend fun updateIncome(income: Income)

    @Delete
    suspend fun deleteIncome(income: Income)

    @Query("SELECT * FROM income")
    fun getAllIncome(): Flow<List<Income>>
    
    @Query("SELECT * FROM income WHERE id = :id")
    suspend fun getIncomeById(id: Int): Income?
}
