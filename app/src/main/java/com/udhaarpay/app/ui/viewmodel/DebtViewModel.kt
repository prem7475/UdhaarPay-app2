package com.udhaarpay.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.udhaarpay.app.data.local.dao.DebtDao
import com.udhaarpay.app.data.local.entities.Debt
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class DebtViewModel @Inject constructor(
    private val debtDao: DebtDao,
) : ViewModel() {

    val debts: StateFlow<List<Debt>> =
        debtDao.getAll()
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    init {
        seedIfEmpty()
    }

    fun addDebt(
        personName: String,
        amount: Double,
        type: String, // given/taken
        reason: String,
        dueDate: Long? = null,
    ) {
        viewModelScope.launch {
            debtDao.insert(
                Debt(
                    personName = personName,
                    amount = amount,
                    type = type,
                    dueDate = dueDate,
                    reason = reason,
                    status = "pending",
                ),
            )
        }
    }

    fun markSettled(debt: Debt) {
        viewModelScope.launch {
            debtDao.update(
                debt.copy(
                    status = "settled",
                    settledDate = System.currentTimeMillis(),
                    amountSettled = debt.amount,
                ),
            )
        }
    }

    fun deleteDebt(debt: Debt) {
        viewModelScope.launch {
            debtDao.delete(debt)
        }
    }

    private fun seedIfEmpty() {
        viewModelScope.launch(Dispatchers.IO) {
            if (debtDao.getAll().first().isNotEmpty()) return@launch
            debtDao.insert(
                Debt(
                    personName = "Raj",
                    amount = 500.0,
                    type = "given",
                    reason = "Dinner",
                    dueDate = System.currentTimeMillis() + 3 * 24 * 60 * 60 * 1000L,
                    status = "pending",
                ),
            )
            debtDao.insert(
                Debt(
                    personName = "Mom",
                    amount = 2000.0,
                    type = "taken",
                    reason = "Groceries",
                    dueDate = System.currentTimeMillis() + 7 * 24 * 60 * 60 * 1000L,
                    status = "pending",
                ),
            )
        }
    }
}
