package com.udhaarpay.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.udhaarpay.app.data.local.dao.WalletAccountDao
import com.udhaarpay.app.data.local.entities.WalletAccount
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class WalletViewModel @Inject constructor(
    private val walletAccountDao: WalletAccountDao,
) : ViewModel() {

    val wallets: StateFlow<List<WalletAccount>> =
        walletAccountDao.getAll()
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    init {
        seedIfEmpty()
    }

    fun addWallet(
        name: String,
        balance: Double,
        makeDefault: Boolean,
    ) {
        viewModelScope.launch {
            val id =
                walletAccountDao.insert(
                    WalletAccount(
                        name = name.ifBlank { "Wallet" },
                        balance = balance.coerceAtLeast(0.0),
                        isDefault = makeDefault,
                    ),
                )
            if (makeDefault) walletAccountDao.setDefault(id)
        }
    }

    fun setDefault(walletId: Long) {
        viewModelScope.launch {
            walletAccountDao.setDefault(walletId)
        }
    }

    fun deleteWallet(wallet: WalletAccount) {
        viewModelScope.launch {
            walletAccountDao.delete(wallet)
        }
    }

    private fun seedIfEmpty() {
        viewModelScope.launch(Dispatchers.IO) {
            if (walletAccountDao.getAll().first().isNotEmpty()) return@launch
            val mainId =
                walletAccountDao.insert(
                    WalletAccount(
                        name = "Main Wallet",
                        balance = 10_000.0,
                        isDefault = true,
                    ),
                )
            walletAccountDao.setDefault(mainId)
            walletAccountDao.insert(WalletAccount(name = "Travel Wallet", balance = 2_500.0))
            walletAccountDao.insert(WalletAccount(name = "Shopping Wallet", balance = 1_200.0))
        }
    }
}

