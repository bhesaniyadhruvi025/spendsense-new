package repository

import dao.IncomeDao
import model.Income

class IncomeRepository(private val dao: IncomeDao) {
    fun getAllIncome() = dao.getAllIncome()

    suspend fun insertIncome(income: Income) {
        dao.insertIncome(income)
    }

    suspend fun updateIncome(income: Income) {
        dao.updateIncome(income)
    }

    suspend fun deleteIncome(income: Income) {
        dao.deleteIncome(income)
    }
}
