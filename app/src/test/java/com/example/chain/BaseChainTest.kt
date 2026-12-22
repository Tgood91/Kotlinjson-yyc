package com.example.chain

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import com.example.ui.WalletUiState
import com.example.ui.components.tabs.WalletTabContent
import java.io.IOException
import java.math.BigInteger
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Protocol
import okhttp3.Response
import okhttp3.ResponseBody.Companion.toResponseBody
import okio.Buffer
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Assume.assumeTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class BaseChainTest {
    @get:Rule val compose = createComposeRule()

    private val player = "0x" + "aB".repeat(20)
    private val escrow = "0x" + "11".repeat(20)
    private val calls = mutableListOf<String>()

    private fun word(n: Long) = "0x" + n.toString(16).padStart(64, '0')

    /** A client whose RPC answers come from [reply]: method and call data in, result out. */
    private fun client(chain: String = "0x14a34", reply: (String, String) -> String) = BaseChainClient(
        http = OkHttpClient.Builder().addInterceptor { chainCall ->
            val request = chainCall.request()
            val json = JSONObject(Buffer().also { request.body!!.writeTo(it) }.readUtf8())
            val method = json.getString("method")
            val data = json.getJSONArray("params").optJSONObject(0)?.getString("data").orEmpty()
            calls += data
            val result = if (method == "eth_chainId") chain else reply(method, data)
            Response.Builder().request(request).protocol(Protocol.HTTP_1_1).code(200).message("OK")
                .body(JSONObject().put("result", result).toString().toResponseBody("application/json".toMediaType()))
                .build()
        }.build(),
    )

    @Test fun `amounts and addresses`() {
        assertEquals("12.5", formatUnits(BigInteger("12500000"), 6))
        assertEquals("0", formatUnits(BigInteger.ONE, 18))
        assertEquals("100", formatUnits(BigInteger("100000000"), 6))
        assertTrue(isAddress(player))
        assertFalse(isAddress("0x" + "ab".repeat(32))) // a private key
        assertFalse(isAddress(player.drop(2)))
    }

    @Test fun `reads balances for the right player`() {
        val snapshot = client { method, _ -> if (method == "eth_getBalance") "0xde0b6b3a7640000" else word(5_000_000) }
            .wallet(player)
        assertEquals("1", formatUnits(snapshot.ethWei, 18))
        assertEquals("5", formatUnits(snapshot.usdcMicro, 6))
        assertTrue(calls.contains("0x70a08231" + "0".repeat(24) + "ab".repeat(20)))
    }

    @Test fun `reads the escrow for the current UTC day`() {
        val snapshot = client { _, data -> if (data.length > 10) word(2400) else if (data == "0x5c975abb") word(1) else word(7) }
            .escrow(escrow, player, 86_400L * 20_000 + 5)
        assertTrue(snapshot.paused)
        assertEquals(BigInteger("7"), snapshot.reserveMicro)
        assertEquals(BigInteger("2400"), snapshot.cashedOutToday)
        assertTrue(calls.any { it.endsWith(20_000.toString(16).padStart(64, '0')) })
    }

    @Test fun `wrong network and missing contract are errors, not zero balances`() {
        assertThrows(IOException::class.java) { client(chain = "0x1") { _, _ -> word(0) }.wallet(player) }
        assertThrows(IOException::class.java) { client { _, _ -> "0x" }.wallet(player) }
    }

    /** Set BASE_LIVE=1 to read the real testnet. */
    @Test fun `live Base Sepolia answers`() {
        assumeTrue(System.getenv("BASE_LIVE") == "1")
        assertTrue(BaseChainClient().wallet(BaseSepolia.USDC).usdcMicro.signum() >= 0)
    }

    @Test fun `the tab passes on the typed address`() {
        var watched = ""
        compose.setContent { WalletTabContent(WalletUiState(), { watched = it }, {}, {}) }
        compose.onNodeWithTag("wallet_address").performTextInput(player)
        compose.onNodeWithTag("wallet_watch").performClick()
        assertEquals(player, watched)
    }

    @Test fun `the tab shows balances`() {
        val state = WalletUiState(
            address = player,
            wallet = WalletSnapshot(BigInteger.TEN.pow(18), BigInteger("5250000")),
            escrow = EscrowSnapshot(paused = false, reserveMicro = BigInteger("7000000"), cashedOutToday = BigInteger("2400")),
        )
        compose.setContent { WalletTabContent(state, {}, {}, {}) }
        compose.onNodeWithText("5.25").assertIsDisplayed()
        compose.onNodeWithText("2400 / 20000 Silver").assertIsDisplayed()
    }
}
