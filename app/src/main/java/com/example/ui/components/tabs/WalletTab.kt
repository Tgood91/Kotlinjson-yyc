package com.example.ui.components.tabs

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.chain.BaseSepolia
import com.example.chain.formatUnits
import com.example.ui.WalletUiState
import com.example.ui.theme.AsphaltBlack
import com.example.ui.theme.AsphaltBorder
import com.example.ui.theme.AsphaltElevated
import com.example.ui.theme.BowCyan
import com.example.ui.theme.ChalkWhite
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.PrairieEmerald
import com.example.ui.theme.SignalOrange
import com.example.ui.theme.SteelGrey

@Composable
fun WalletTabContent(
    state: WalletUiState,
    onWatch: (String) -> Unit,
    onRefresh: () -> Unit,
    onForget: () -> Unit,
) {
    val links = LocalUriHandler.current
    Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Label("BASE SEPOLIA TESTNET • VIEW ONLY", BowCyan)
        if (state.address.isEmpty()) {
            var input by rememberSaveable { mutableStateOf("") }
            Label("Paste your public wallet address. Never a private key or seed phrase.", SteelGrey)
            OutlinedTextField(
                value = input,
                onValueChange = { input = it },
                singleLine = true,
                placeholder = { Text("0x…", color = SteelGrey) },
                textStyle = TextStyle(color = ChalkWhite, fontFamily = MonoFontFamily, fontSize = 12.sp),
                modifier = Modifier.fillMaxWidth().testTag("wallet_address"),
            )
            Action("Watch wallet", PrairieEmerald, "wallet_watch") { onWatch(input) }
        } else {
            Label("${state.address.take(8)}…${state.address.takeLast(6)}", ChalkWhite)
            state.wallet?.let {
                Line("ETH (gas)", formatUnits(it.ethWei, 18))
                Line("USDC", formatUnits(it.usdcMicro, 6))
            }
            val escrow = state.escrow
            if (escrow != null) {
                Line("Cash-outs", if (escrow.paused) "Paused" else "Open")
                Line("Payout reserve", "${formatUnits(escrow.reserveMicro, 6)} USDC")
                Line("You cashed out today", "${escrow.cashedOutToday} / 20000 Silver")
            } else if (BaseSepolia.SILVER_ESCROW.isEmpty()) {
                Line("Silver cash-outs", "Not deployed yet")
            }
            if (state.loading) Label("Loading…", SteelGrey)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Action("Refresh", PrairieEmerald, "wallet_refresh", onRefresh)
                Action("Explorer", BowCyan, "wallet_explorer") {
                    // Throws if the phone has no browser.
                    runCatching { links.openUri("${BaseSepolia.EXPLORER}/address/${state.address}") }
                }
                Action("Remove", SignalOrange, "wallet_forget", onForget)
            }
        }
        state.error?.let { Label(it, SignalOrange) }
    }
}

@Composable
private fun Label(text: String, color: Color) =
    Text(text, fontFamily = MonoFontFamily, fontSize = 11.sp, color = color)

@Composable
private fun Line(name: String, value: String) = Row(
    modifier = Modifier.fillMaxWidth().background(AsphaltElevated, RoundedCornerShape(6.dp))
        .border(1.dp, AsphaltBorder, RoundedCornerShape(6.dp)).padding(10.dp),
    horizontalArrangement = Arrangement.SpaceBetween,
) {
    Label(name, SteelGrey)
    Text(value, fontFamily = MonoFontFamily, fontWeight = FontWeight.Bold, fontSize = 12.sp, color = ChalkWhite)
}

@Composable
private fun Action(text: String, color: Color, tag: String, onClick: () -> Unit) = Box(
    modifier = Modifier.minimumInteractiveComponentSize().clip(RoundedCornerShape(4.dp)).background(color)
        .clickable(onClick = onClick).padding(horizontal = 12.dp, vertical = 8.dp).testTag(tag),
    contentAlignment = Alignment.Center,
) {
    Text(text, fontFamily = MonoFontFamily, fontWeight = FontWeight.Bold, fontSize = 11.sp, color = AsphaltBlack)
}
