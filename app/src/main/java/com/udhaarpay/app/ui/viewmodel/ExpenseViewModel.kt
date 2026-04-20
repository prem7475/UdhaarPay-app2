package com.udhaarpay.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.udhaarpay.app.data.local.dao.ExpenseDao
import com.udhaarpay.app.data.local.entities.Expense
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.Instant
import java.time.ZoneId
import javax.inject.Inject

@HiltViewModel
class ExpenseViewModel @Inject constructor(
    private val expenseDao: ExpenseDao,
) : ViewModel() {

    val expenses: StateFlow<List<Expense>> =
        expenseDao.getAll()
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    init {
        seedIfEmpty()
    }

    fun addExpense(
        amount: Double,
        category: String,
        subCategory: String?,
        account: String,
        accountName: String,
        description: String,
        date: Long = System.currentTimeMillis(),
        direction: String = "DEBIT",
    ) {
        val normalizedDirection =
            when {
                direction.equals("credit", ignoreCase = true) -> "CREDIT"
                direction.equals("debit", ignoreCase = true) -> "DEBIT"
                category.equals("salary", ignoreCase = true) -> "CREDIT"
                else -> "DEBIT"
            }
        viewModelScope.launch {
            expenseDao.insert(
                Expense(
                    amount = amount,
                    direction = normalizedDirection,
                    category = category,
                    subCategory = subCategory,
                    account = account,
                    accountName = accountName,
                    description = description,
                    date = date,
                    month = monthKey(date),
                ),
            )
        }
    }

    fun deleteExpense(expense: Expense) {
        viewModelScope.launch {
            expenseDao.delete(expense)
        }
    }

    private fun seedIfEmpty() {
        viewModelScope.launch(Dispatchers.IO) {
            if (expenseDao.getAll().first().isNotEmpty()) return@launch
            val now = System.currentTimeMillis()
            val month = monthKey(now)
            expenseDao.insert(
                Expense(
                    amount = 245.0,
                    category = "Food",
                    subCategory = "Coffee",
                    account = "upi",
                    accountName = "UPI",
                    description = "Coffee Shop",
                    date = now,
                    month = month,
                ),
            )
        }
    }

    private fun monthKey(epochMillis: Long): String {
        val local = Instant.ofEpochMilli(epochMillis).atZone(ZoneId.systemDefault()).toLocalDate()
        return "%04d-%02d".format(local.year, local.monthValue)
    }
}
