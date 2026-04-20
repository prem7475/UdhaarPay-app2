package com.udhaarpay.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.udhaarpay.app.data.local.dao.BankAccountDao
import com.udhaarpay.app.data.local.dao.CashAccountDao
import com.udhaarpay.app.data.local.dao.CreditCardDao
import com.udhaarpay.app.data.local.dao.DebtDao
import com.udhaarpay.app.data.local.dao.ExpenseDao
import com.udhaarpay.app.data.local.dao.WalletAccountDao
import com.udhaarpay.app.data.local.entities.CashAccount
import com.udhaarpay.app.data.local.entities.Expense
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate
import javax.inject.Inject

sealed class MoneyAccountRef {
    data class Bank(val accountId: Long) : MoneyAccountRef()
    data class Wallet(val walletId: Long) : MoneyAccountRef()
    data object Cash : MoneyAccountRef()
    data class Card(val cardId: Long) : MoneyAccountRef()
}

@HiltViewModel
class MoneyHubViewModel @Inject constructor(
    private val expenseDao: ExpenseDao,
    private val bankAccountDao: BankAccountDao,
    private val walletAccountDao: WalletAccountDao,
    private val cashAccountDao: CashAccountDao,
    private val creditCardDao: CreditCardDao,
    private val debtDao: DebtDao,
) : ViewModel() {

    val expenses: StateFlow<List<Expense>> =
        expenseDao.getAll().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val bankAccounts = bankAccountDao.getAll().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
    val wallets = walletAccountDao.getAll().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
    val cards = creditCardDao.getAll().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
    val debts = debtDao.getAll().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val cash: StateFlow<CashAccount?> =
        cashAccountDao.get()
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    private val _lastError = MutableStateFlow<String?>(null)
    val lastError = _lastError.asStateFlow()

    init {
        seedCashIfEmpty()
    }

    fun clearError() {
        _lastError.value = null
    }

    fun setCashBalance(balance: Double) {
        viewModelScope.launch(Dispatchers.IO) {
            cashAccountDao.upsert(CashAccount(balance = balance.coerceAtLeast(0.0)))
        }
    }

    fun addMoneyEntry(
        amount: Double,
        direction: String, // DEBIT/CREDIT
        category: String,
        subCategory: String?,
        account: MoneyAccountRef,
        description: String,
    ) {
        val safeAmount = amount.coerceAtLeast(0.0)
        if (safeAmount == 0.0) return
        val normalizedDirection =
            when {
                direction.equals("credit", ignoreCase = true) -> "CREDIT"
                direction.equals("debit", ignoreCase = true) -> "DEBIT"
                else -> "DEBIT"
            }

        viewModelScope.launch(Dispatchers.IO) {
            val (accountId, accountName) =
                when (account) {
                    is MoneyAccountRef.Bank -> {
                        val acct = bankAccountDao.getAll().first().firstOrNull { it.accountId == account.accountId }
                            ?: run {
                                _lastError.value = "Bank account not found."
                                return@launch
                            }
                        val updatedBalance =
                            if (normalizedDirection == "DEBIT") {
                                if (acct.balance < safeAmount) {
                                    _lastError.value = "Insufficient bank balance."
                                    return@launch
                                }
                                (acct.balance - safeAmount).coerceAtLeast(0.0)
                            } else {
                                acct.balance + safeAmount
                            }
                        bankAccountDao.update(acct.copy(balance = updatedBalance))
                        "bank" to acct.displayName()
                    }

                    is MoneyAccountRef.Wallet -> {
                        val wallet = walletAccountDao.getAll().first().firstOrNull { it.walletId == account.walletId }
                            ?: run {
                                _lastError.value = "Wallet not found."
                                return@launch
                            }
                        val updatedBalance =
                            if (normalizedDirection == "DEBIT") {
                                if (wallet.balance < safeAmount) {
                                    _lastError.value = "Insufficient wallet balance."
                                    return@launch
                                }
                                (wallet.balance - safeAmount).coerceAtLeast(0.0)
                            } else {
                                wallet.balance + safeAmount
                            }
                        walletAccountDao.update(wallet.copy(balance = updatedBalance))
                        "wallet" to wallet.name
                    }

                    MoneyAccountRef.Cash -> {
                        val existing = cashAccountDao.get().first() ?: CashAccount(balance = 0.0)
                        val updatedBalance =
                            if (normalizedDirection == "DEBIT") {
                                if (existing.balance < safeAmount) {
                                    _lastError.value = "Insufficient cash balance."
                                    return@launch
                                }
                                (existing.balance - safeAmount).coerceAtLeast(0.0)
                            } else {
                                existing.balance + safeAmount
                            }
                        cashAccountDao.upsert(existing.copy(balance = updatedBalance, updatedDate = System.currentTimeMillis()))
                        "cash" to "Cash"
                    }

                    is MoneyAccountRef.Card -> {
                        val card = creditCardDao.getAll().first().firstOrNull { it.cardId == account.cardId }
                            ?: run {
                                _lastError.value = "Card not found."
                                return@launch
                            }
                        // Prototype semantics: CreditCard.balance = "due / spent on card" in this app.
                        val updatedDue =
                            if (normalizedDirection == "DEBIT") {
                                card.balance + safeAmount
                            } else {
                                (card.balance - safeAmount).coerceAtLeast(0.0)
                            }
                        creditCardDao.update(card.copy(balance = updatedDue))
                        "card" to card.title()
                    }
                }

            expenseDao.insert(
                Expense(
                    amount = safeAmount,
                    direction = normalizedDirection,
                    category = category,
                    subCategory = subCategory,
                    account = accountId,
                    accountName = accountName,
                    description = description,
                    month = currentMonthKey(),
                ),
            )
        }
    }

    private fun seedCashIfEmpty() {
        viewModelScope.launch(Dispatchers.IO) {
            if (cashAccountDao.get().first() != null) return@launch
            cashAccountDao.upsert(CashAccount(balance = 1_500.0))
        }
    }

    private fun currentMonthKey(): String {
        val now = LocalDate.now()
        return "%04d-%02d".format(now.year, now.monthValue)
    }
}

