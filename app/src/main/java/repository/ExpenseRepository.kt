package repository

import dao.ExpenseDao
import model.Expense

class ExpenseRepository(private val dao: ExpenseDao) {
    fun getExpenses() = dao.getAllExpenses()

    suspend fun addExpense(expense: Expense) {
        dao.insertExpense(expense)
    }
}
