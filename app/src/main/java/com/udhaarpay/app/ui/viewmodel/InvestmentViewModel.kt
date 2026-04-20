package com.udhaarpay.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.udhaarpay.app.data.local.dao.InvestmentDao
import com.udhaarpay.app.data.local.entities.Investment
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class InvestmentViewModel @Inject constructor(
    private val investmentDao: InvestmentDao,
) : ViewModel() {

    val investments: StateFlow<List<Investment>> =
        investmentDao.getAll()
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    fun addInvestment(
        brokerName: String,
        fundName: String,
        type: String,
        amount: Double,
        frequency: String,
    ) {
        viewModelScope.launch {
            investmentDao.insert(
                Investment(
                    brokerName = brokerName,
                    fundName = fundName,
                    type = type,
                    amount = amount,
                    frequency = frequency,
                    currentValue = amount,
                    returns = 0.0,
                ),
            )
        }
    }
}

