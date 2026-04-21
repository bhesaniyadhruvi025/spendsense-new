package repository

import dao.ExpenseDao
import model.Expense

class ExpenseRepository(private val dao: ExpenseDao) {
    fun getExpenses() = dao.getAllExpenses()

    suspend fun addExpense(expense: Expense) {
        dao.insertExpense(expense)
    }

    suspend fun updateExpense(expense: Expense) {
        dao.updateExpense(expense)
    }

    suspend fun deleteExpense(expense: Expense) {
        dao.deleteExpense(expense)
    }
}
