package com.udhaarpay.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.udhaarpay.app.data.local.dao.BankAccountDao
import com.udhaarpay.app.data.local.dao.ExpenseDao
import com.udhaarpay.app.data.local.entities.BankAccount
import com.udhaarpay.app.data.local.entities.Expense
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate
import javax.inject.Inject

@HiltViewModel
class BankAccountViewModel @Inject constructor(
    private val bankAccountDao: BankAccountDao,
    private val expenseDao: ExpenseDao,
) : ViewModel() {
    val accounts: StateFlow<List<BankAccount>> =
        bankAccountDao.getAll()
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    init {
        seedIfEmpty()
    }

    fun addBankAccount(account: BankAccount) {
        viewModelScope.launch {
            bankAccountDao.insert(account)
        }
    }

    fun deleteBankAccount(account: BankAccount) {
        viewModelScope.launch {
            bankAccountDao.delete(account)
        }
    }

    fun addMoney(
        account: BankAccount,
        amount: Double,
        note: String,
    ) {
        val safeAmount = amount.coerceAtLeast(0.0)
        if (safeAmount == 0.0) return

        viewModelScope.launch(Dispatchers.IO) {
            val updated = account.copy(balance = account.balance + safeAmount)
            bankAccountDao.update(updated)
            expenseDao.insert(
                Expense(
                    amount = safeAmount,
                    direction = "CREDIT",
                    category = "Bank",
                    subCategory = "Add money",
                    account = "bank",
                    accountName = account.displayName(),
                    description = note.ifBlank { "Account credited" },
                    month = currentMonthKey(),
                ),
            )
        }
    }

    fun withdrawMoney(
        account: BankAccount,
        amount: Double,
        note: String,
    ) {
        val safeAmount = amount.coerceAtLeast(0.0)
        if (safeAmount == 0.0) return
        if (safeAmount > account.balance) return

        viewModelScope.launch(Dispatchers.IO) {
            val updated = account.copy(balance = (account.balance - safeAmount).coerceAtLeast(0.0))
            bankAccountDao.update(updated)
            expenseDao.insert(
                Expense(
                    amount = safeAmount,
                    direction = "DEBIT",
                    category = "Bank",
                    subCategory = "Withdraw",
                    account = "bank",
                    accountName = account.displayName(),
                    description = note.ifBlank { "Cash withdrawal" },
                    month = currentMonthKey(),
                ),
            )
        }
    }

    private fun seedIfEmpty() {
        viewModelScope.launch(Dispatchers.IO) {
            if (bankAccountDao.getAll().first().isNotEmpty()) return@launch
            bankAccountDao.insert(
                BankAccount(
                    bankName = "HDFC Bank",
                    accountNumber = "123456789012",
                    ifscCode = "HDFC0000123",
                    accountType = "SAVINGS",
                    balance = 10_000.0,
                    nickname = "Primary",
                    accountHolderName = "Amit Sharma",
                ),
            )
        }
    }

    private fun currentMonthKey(): String {
        val now = LocalDate.now()
        return "%04d-%02d".format(now.year, now.monthValue)
    }
}
