package com.example.chain

import java.io.IOException
import java.math.BigDecimal
import java.math.BigInteger
import java.util.concurrent.TimeUnit
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject

/** Base Sepolia testnet. The app only reads: it holds no key and cannot move funds. */
object BaseSepolia {
    const val CHAIN_ID = 84532L
    const val RPC_URL = "https://sepolia.base.org"
    const val EXPLORER = "https://sepolia.basescan.org"
    const val USDC = "0x036CbD53842c5426634e7929541eC2318f3dCF7e"

    /** SilverEscrow. Fill in after the contracts are deployed; the app shows "not deployed" until then. */
    const val SILVER_ESCROW = ""
}

data class WalletSnapshot(val ethWei: BigInteger, val usdcMicro: BigInteger)

data class EscrowSnapshot(val paused: Boolean, val reserveMicro: BigInteger, val cashedOutToday: BigInteger)

fun isAddress(text: String): Boolean = Regex("0x[0-9a-fA-F]{40}").matches(text)

/** Whole units with trailing zeros removed, rounded down, e.g. 12500000 at 6 decimals = "12.5". */
fun formatUnits(value: BigInteger, decimals: Int, shown: Int = 6): String {
    val amount = BigDecimal(value, decimals).setScale(shown.coerceAtMost(decimals), java.math.RoundingMode.DOWN)
    return if (amount.signum() == 0) "0" else amount.stripTrailingZeros().toPlainString()
}

/** Blocking JSON-RPC reads. Call off the main thread. */
class BaseChainClient(
    private val rpcUrl: String = BaseSepolia.RPC_URL,
    private val http: OkHttpClient = OkHttpClient.Builder().callTimeout(15, TimeUnit.SECONDS).build(),
) {
    fun wallet(address: String): WalletSnapshot {
        require(isAddress(address)) { "Not a wallet address" }
        checkChain()
        return WalletSnapshot(
            ethWei = quantity(rpc("eth_getBalance", address, "latest")),
            usdcMicro = call(BaseSepolia.USDC, BALANCE_OF + word(address)),
        )
    }

    fun escrow(escrow: String, player: String, nowSeconds: Long): EscrowSnapshot {
        require(isAddress(escrow) && isAddress(player)) { "Not an address" }
        checkChain()
        val day = BigInteger.valueOf(nowSeconds / 86_400).toString(16).padStart(64, '0')
        return EscrowSnapshot(
            paused = call(escrow, PAUSED).signum() != 0,
            reserveMicro = call(escrow, RESERVE_MICRO),
            cashedOutToday = call(escrow, PLAYER_SILVER_ON_DAY + word(player) + day),
        )
    }

    private fun checkChain() {
        val id = quantity(rpc("eth_chainId"))
        if (id != BigInteger.valueOf(BaseSepolia.CHAIN_ID)) throw IOException("Wrong network: chain $id")
    }

    private fun call(to: String, data: String): BigInteger {
        val result = rpc("eth_call", JSONObject().put("to", to).put("data", data), "latest")
        // An address with no contract answers "0x", which must not be read as zero.
        if (result.length != 66) throw IOException("No contract answered at $to")
        return quantity(result)
    }

    private fun rpc(method: String, vararg params: Any): String {
        val body = JSONObject().put("jsonrpc", "2.0").put("id", 1).put("method", method)
            .put("params", JSONArray(params.toList()))
        val request = Request.Builder().url(rpcUrl)
            .post(body.toString().toRequestBody("application/json".toMediaType())).build()
        http.newCall(request).execute().use { response ->
            if (!response.isSuccessful) throw IOException("Base RPC error ${response.code}")
            val json = JSONObject(response.body?.string().orEmpty())
            json.optJSONObject("error")?.let { throw IOException(it.optString("message", "Base RPC error")) }
            return json.getString("result")
        }
    }

    private fun quantity(hex: String): BigInteger =
        hex.removePrefix("0x").toBigIntegerOrNull(16) ?: throw IOException("Unexpected answer from Base")

    private fun word(address: String) = address.drop(2).lowercase().padStart(64, '0')

    private companion object {
        const val BALANCE_OF = "0x70a08231"
        const val PAUSED = "0x5c975abb"
        const val RESERVE_MICRO = "0xea9d0913"
        const val PLAYER_SILVER_ON_DAY = "0x5778b4d2"
    }
}
