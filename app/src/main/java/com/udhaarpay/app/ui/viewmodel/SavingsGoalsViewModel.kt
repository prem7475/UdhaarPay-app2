package com.udhaarpay.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.udhaarpay.app.data.local.dao.SavingsGoalDao
import com.udhaarpay.app.data.local.entities.SavingsGoal
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SavingsGoalsViewModel @Inject constructor(
    private val savingsGoalDao: SavingsGoalDao,
) : ViewModel() {

    val goals: StateFlow<List<SavingsGoal>> =
        savingsGoalDao.getAll()
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    init {
        seedIfEmpty()
    }

    fun createGoal(
        name: String,
        targetAmount: Double,
    ) {
        viewModelScope.launch {
            savingsGoalDao.insert(
                SavingsGoal(
                    name = name.ifBlank { "Goal" },
                    targetAmount = targetAmount.coerceAtLeast(0.0),
                ),
            )
        }
    }

    fun addMoney(
        goal: SavingsGoal,
        amount: Double,
    ) {
        val delta = amount.coerceAtLeast(0.0)
        if (delta == 0.0) return
        viewModelScope.launch {
            savingsGoalDao.update(goal.copy(savedAmount = goal.savedAmount + delta))
        }
    }

    fun setAutoSave(
        goal: SavingsGoal,
        enabled: Boolean,
        amount: Double? = null,
    ) {
        viewModelScope.launch {
            savingsGoalDao.update(
                goal.copy(
                    autoSaveEnabled = enabled,
                    autoSaveAmount = amount?.coerceAtLeast(0.0) ?: goal.autoSaveAmount,
                ),
            )
        }
    }

    fun deleteGoal(goal: SavingsGoal) {
        viewModelScope.launch {
            savingsGoalDao.delete(goal)
        }
    }

    private fun seedIfEmpty() {
        viewModelScope.launch(Dispatchers.IO) {
            if (savingsGoalDao.getAll().first().isNotEmpty()) return@launch
            savingsGoalDao.insert(
                SavingsGoal(
                    name = "Emergency fund",
                    targetAmount = 50_000.0,
                    savedAmount = 18_500.0,
                    autoSaveEnabled = true,
                    autoSaveAmount = 500.0,
                ),
            )
            savingsGoalDao.insert(
                SavingsGoal(
                    name = "Goa trip",
                    targetAmount = 20_000.0,
                    savedAmount = 6_200.0,
                ),
            )
            savingsGoalDao.insert(
                SavingsGoal(
                    name = "New phone",
                    targetAmount = 80_000.0,
                    savedAmount = 14_000.0,
                ),
            )
        }
    }
}

