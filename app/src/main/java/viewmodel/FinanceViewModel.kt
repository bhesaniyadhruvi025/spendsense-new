package viewmodel

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.asLiveData
import androidx.lifecycle.viewModelScope
import database.AppDatabase
import kotlinx.coroutines.launch
import model.Expense
import model.Income
import model.Budget
import repository.ExpenseRepository
import repository.IncomeRepository
import java.util.Calendar
import java.util.Locale

class FinanceViewModel(application: Application) : AndroidViewModel(application) {

    private val db by lazy { AppDatabase.getDatabase(application) }
    private val expenseRepo by lazy { ExpenseRepository(db.expenseDao()) }
    private val incomeRepo by lazy { IncomeRepository(db.incomeDao()) }
    private val budgetDao by lazy { db.budgetDao() }

    val expenses by lazy { expenseRepo.getExpenses().asLiveData() }
    val income by lazy { incomeRepo.getAllIncome().asLiveData() }
    
    private fun getCurrentMonth() = Calendar.getInstance().getDisplayName(Calendar.MONTH, Calendar.LONG, Locale.getDefault()) ?: ""
    
    val currentBudget by lazy { 
        budgetDao.getBudgetForMonth(getCurrentMonth()).asLiveData() 
    }

    // State for editing
    var editingExpense by mutableStateOf<Expense?>(null)
    var editingIncome by mutableStateOf<Income?>(null)

    fun addExpense(expense: Expense) {
        viewModelScope.launch {
            expenseRepo.addExpense(expense)
        }
    }

    fun updateExpense(expense: Expense) {
        viewModelScope.launch {
            expenseRepo.updateExpense(expense)
        }
    }

    fun deleteExpense(expense: Expense) {
        viewModelScope.launch {
            expenseRepo.deleteExpense(expense)
        }
    }

    fun addIncome(income: Income) {
        viewModelScope.launch {
            incomeRepo.insertIncome(income)
        }
    }
    
    fun updateIncome(income: Income) {
        viewModelScope.launch {
            incomeRepo.updateIncome(income)
        }
    }
    
    fun deleteIncome(income: Income) {
        viewModelScope.launch {
            incomeRepo.deleteIncome(income)
        }
    }

    fun setBudget(limit: Double) {
        viewModelScope.launch {
            budgetDao.insertBudget(Budget(month = getCurrentMonth(), limitAmount = limit))
        }
    }
    
    fun clearAllData() {
        viewModelScope.launch {
            db.clearAllTables()
        }
    }
}
