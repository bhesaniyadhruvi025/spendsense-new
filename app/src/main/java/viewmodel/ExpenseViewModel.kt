package viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.asLiveData
import androidx.lifecycle.viewModelScope
import database.AppDatabase
import kotlinx.coroutines.launch
import model.Expense
import repository.ExpenseRepository

class ExpenseViewModel(application: Application) : AndroidViewModel(application) {

    private val dao = AppDatabase.getDatabase(application).expenseDao()
    private val repo = ExpenseRepository(dao)

    val expenses = repo.getExpenses().asLiveData()

    fun addExpense(expense: Expense) {
        viewModelScope.launch {
            repo.addExpense(expense)
        }
    }
}
