package com.udhaarpay.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.udhaarpay.app.data.local.dao.InsuranceDao
import com.udhaarpay.app.data.local.entities.Insurance
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class InsuranceViewModel @Inject constructor(
    private val insuranceDao: InsuranceDao,
) : ViewModel() {

    val policies: StateFlow<List<Insurance>> =
        insuranceDao.getAll()
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    init {
        seedIfEmpty()
    }

    fun addPolicy(
        policyType: String,
        provider: String,
        premium: Double,
        coverage: String,
        expiryDate: Long,
    ) {
        viewModelScope.launch {
            insuranceDao.insert(
                Insurance(
                    policyType = policyType,
                    provider = provider,
                    premium = premium,
                    coverage = coverage,
                    expiryDate = expiryDate,
                    status = "ACTIVE",
                ),
            )
        }
    }

    private fun seedIfEmpty() {
        viewModelScope.launch(Dispatchers.IO) {
            if (insuranceDao.getAll().first().isNotEmpty()) return@launch
            insuranceDao.insert(
                Insurance(
                    policyType = "Health",
                    provider = "CarePlus",
                    premium = 799.0,
                    coverage = "₹5,00,000",
                    expiryDate = System.currentTimeMillis() + 1000L * 60 * 60 * 24 * 180,
                    status = "ACTIVE",
                ),
            )
        }
    }
}

