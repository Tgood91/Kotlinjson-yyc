package com.example.ui

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.chain.BaseChainClient
import com.example.chain.BaseSepolia
import com.example.chain.EscrowSnapshot
import com.example.chain.WalletSnapshot
import com.example.chain.isAddress
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

data class WalletUiState(
    val address: String = "",
    val loading: Boolean = false,
    val wallet: WalletSnapshot? = null,
    val escrow: EscrowSnapshot? = null,
    val error: String? = null,
)

/** Watches a public address on Base Sepolia. Only the address is saved, never a key. */
class WalletViewModel(app: Application) : AndroidViewModel(app) {
    private val prefs = app.getSharedPreferences("base_wallet", Context.MODE_PRIVATE)
    private val client = BaseChainClient()
    private var job: Job? = null
    private val state = MutableStateFlow(WalletUiState(address = prefs.getString("address", "").orEmpty()))
    val uiState = state.asStateFlow()

    init {
        if (state.value.address.isNotEmpty()) refresh()
    }

    fun watch(input: String) {
        val address = input.trim()
        if (!isAddress(address)) {
            state.update { it.copy(error = "Enter a public address: 0x and 40 characters. Never a private key.") }
            return
        }
        prefs.edit().putString("address", address).apply()
        state.value = WalletUiState(address = address)
        refresh()
    }

    fun forget() {
        job?.cancel()
        prefs.edit().remove("address").apply()
        state.value = WalletUiState()
    }

    fun refresh() {
        val address = state.value.address
        job?.cancel()
        job = viewModelScope.launch {
            state.update { it.copy(loading = true, error = null) }
            try {
                val (wallet, escrow) = withContext(Dispatchers.IO) {
                    client.wallet(address) to BaseSepolia.SILVER_ESCROW.takeIf(::isAddress)
                        ?.let { client.escrow(it, address, System.currentTimeMillis() / 1000) }
                }
                state.update { it.copy(loading = false, wallet = wallet, escrow = escrow) }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                state.update { it.copy(loading = false, error = e.message ?: "Could not reach Base") }
            }
        }
    }
}
