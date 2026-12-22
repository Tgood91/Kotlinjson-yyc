package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.PhoneTab
import com.example.ui.GameUiState
import com.example.ui.components.tabs.ArmoryTabContent
import com.example.ui.components.tabs.CoverageAndTexturesTabContent
import com.example.ui.components.tabs.GarageTabContent
import com.example.ui.components.tabs.JobsTabContent
import com.example.ui.components.tabs.MarketTabContent
import com.example.ui.components.tabs.ShopsTabContent
import com.example.ui.theme.AsphaltBlack
import com.example.ui.theme.AsphaltBorder
import com.example.ui.theme.AsphaltElevated
import com.example.ui.theme.BowCyan
import com.example.ui.theme.ChalkWhite
import com.example.ui.theme.ChinookGold
import com.example.ui.theme.DisplayFontFamily
import com.example.ui.theme.HudPanel
import com.example.ui.theme.JdmPurple
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.PrairieEmerald
import com.example.ui.theme.SignalOrange
import com.example.ui.theme.StampedeRed
import com.example.ui.theme.SteelGrey

@Composable
fun PhoneHubOverlay(
    ui: GameUiState,
    onClose: () -> Unit,
    onGoHome: () -> Unit,
    onSelectTab: (PhoneTab) -> Unit,
    walletContent: @Composable () -> Unit,
    onCyclePov: () -> Unit,
    onBuyVehicle: (String) -> Unit,
    onSpawnVehicle: (String, Boolean) -> Unit,
    onGarageCommand: (String) -> Unit,
    onUseEpochService: () -> Unit,
    onAdvanceEpoch: () -> Unit,
    onEquipWeapon: (String) -> Unit,
    onInstallMod: (String, String) -> Unit,
    onOpenWorkbench: () -> Unit,
    onBuyShopItem: (String) -> Unit,
    onBuyCommodity: (String) -> Unit,
    onSellCommodity: (String) -> Unit,
    onRunJobCommand: (String) -> Unit,
    onQuickDeliver: () -> Unit,
    onSetWaypoint: (Float, Float, String) -> Unit,
    modifier: Modifier = Modifier,
) {
    AnimatedVisibility(
        visible = ui.phoneOpen,
        enter = slideInVertically(initialOffsetY = { it }),
        exit = slideOutVertically(targetOffsetY = { it }),
        modifier = modifier,
    ) {
        // Smartphone /phone Bezel Frame (non-pausing floating HUD!)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .windowInsetsPadding(WindowInsets.navigationBars)
                .padding(horizontal = 10.dp, vertical = 62.dp)
                .background(Color(0xFF0B0E14), RoundedCornerShape(18.dp))
                .border(2.5.dp, Color(0xFF3A4354), RoundedCornerShape(18.dp))
                .padding(8.dp)
                .testTag("phone_hub_drawer"),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            // Smartphone Status Bar (403-LTE • Notch • Battery)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(AsphaltBlack, RoundedCornerShape(8.dp))
                    .padding(horizontal = 10.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text("403-LTE • ${ui.epoch.shortLabel}", fontFamily = MonoFontFamily, fontWeight = FontWeight.Bold, fontSize = 9.sp, color = PrairieEmerald)
                Box(
                    modifier = Modifier
                        .width(46.dp)
                        .background(Color(0xFF1F2937), RoundedCornerShape(4.dp))
                        .padding(vertical = 2.dp),
                )
                Text("⏱️ ${ui.epoch.countdownText}", fontFamily = MonoFontFamily, fontSize = 9.sp, color = ChinookGold)
            }

            // Inner Screen Container
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(HudPanel, RoundedCornerShape(10.dp))
                    .border(1.dp, AsphaltBorder, RoundedCornerShape(10.dp))
                    .padding(10.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        if (!ui.phoneHomeScreen) {
                            Box(
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(AsphaltElevated)
                                    .clickable { onGoHome() }
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                                    .testTag("phone_home_button"),
                            ) {
                                Text("◀ /phone", fontFamily = MonoFontFamily, fontWeight = FontWeight.Bold, fontSize = 9.sp, color = ChinookGold)
                            }
                        } else {
                            Text("📱 /phone", fontFamily = DisplayFontFamily, fontWeight = FontWeight.Bold, fontSize = 18.sp, color = ChalkWhite)
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(4.dp))
                                .background(AsphaltElevated)
                                .border(1.dp, BowCyan, RoundedCornerShape(4.dp))
                                .clickable { onCyclePov() }
                                .padding(horizontal = 8.dp, vertical = 5.dp),
                        ) {
                            val lbl = if (ui.inVehicle) ui.vehiclePov.label else ui.footPov.label
                            Text("POV: $lbl", fontFamily = MonoFontFamily, fontWeight = FontWeight.Bold, fontSize = 8.sp, color = BowCyan)
                        }
                        Box(
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(4.dp))
                                .background(StampedeRed)
                                .clickable { onClose() }
                                .padding(horizontal = 10.dp, vertical = 5.dp)
                                .testTag("close_phone_button"),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text("✕", fontFamily = MonoFontFamily, fontWeight = FontWeight.Bold, fontSize = 10.sp, color = ChalkWhite)
                        }
                    }
                }

                if (ui.phoneHomeScreen) {
                    // Authentic /phone Home App Launcher Grid!
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(AsphaltBlack, RoundedCornerShape(6.dp))
                                .border(1.dp, ChinookGold, RoundedCornerShape(6.dp))
                                .padding(horizontal = 10.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column {
                                Text("CASH \$${ui.cash}  •  BANK \$${ui.bankSilver}", fontFamily = MonoFontFamily, fontWeight = FontWeight.Bold, fontSize = 10.sp, color = PrairieEmerald)
                                Text("1 Silver = \$1 = \$0.005 eq. • ${ui.currentQuadrant} (${ui.currentStreet})", fontFamily = MonoFontFamily, fontSize = 8.sp, color = SteelGrey)
                            }
                            Text("LIVE", fontFamily = MonoFontFamily, fontWeight = FontWeight.Bold, fontSize = 8.sp, color = AsphaltBlack, modifier = Modifier.background(ChinookGold, RoundedCornerShape(3.dp)).padding(horizontal = 5.dp, vertical = 2.dp))
                        }

                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            PhoneAppIcon("🚗", "Garage", "57 Cars • JDM", JdmPurple, Modifier.weight(1f)) { onSelectTab(PhoneTab.GARAGE) }
                            PhoneAppIcon("🎯", "Armory", "Draco / .223", StampedeRed, Modifier.weight(1f)) { onSelectTab(PhoneTab.ARMORY) }
                            PhoneAppIcon("🏪", "Shops", "80% Restock", SignalOrange, Modifier.weight(1f)) { onSelectTab(PhoneTab.SHOPS) }
                        }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            PhoneAppIcon("📈", ".market", "0 Fee • Live", PrairieEmerald, Modifier.weight(1f)) { onSelectTab(PhoneTab.MARKET) }
                            PhoneAppIcon("🌲", "Mill Job", "\$145 / log", ChinookGold, Modifier.weight(1f)) { onSelectTab(PhoneTab.JOBS) }
                            PhoneAppIcon("🗺️", "Map", "${ui.coverage.totalDriven}/${ui.coverage.totalSegments}", BowCyan, Modifier.weight(1f)) { onSelectTab(PhoneTab.COVERAGE) }
                        }
                        Row(modifier = Modifier.fillMaxWidth()) {
                            PhoneAppIcon("🔵", "Base Wallet", "Testnet • View only", BowCyan, Modifier.weight(1f)) { onSelectTab(PhoneTab.WALLET) }
                        }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            PhoneAppIcon(
                                emoji = if (ui.inVehicle) ui.vehiclePov.emoji else ui.footPov.emoji,
                                title = "Switch POV",
                                sub = if (ui.inVehicle) "Chase/Hood/Cockpit" else "Street/Tac/FPS",
                                color = BowCyan,
                                modifier = Modifier.weight(1f),
                                onClick = onCyclePov,
                            )
                            PhoneAppIcon(
                                emoji = "🔧",
                                title = "Workbench",
                                sub = "Mods & Skins",
                                color = StampedeRed,
                                modifier = Modifier.weight(1f),
                                onClick = onOpenWorkbench,
                            )
                            PhoneAppIcon(
                                emoji = "⏱️",
                                title = "Epoch ${ui.epoch.shortLabel}",
                                sub = "+1E Roll Sim",
                                color = ChinookGold,
                                modifier = Modifier.weight(1f),
                                onClick = onAdvanceEpoch,
                            )
                        }
                    }
                } else {
                    // Quick app switcher strip
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        for (tab in PhoneTab.entries) {
                            val active = tab == ui.activePhoneTab
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .minimumInteractiveComponentSize()
                                    .clip(RoundedCornerShape(5.dp))
                                    .background(if (active) StampedeRed else AsphaltElevated)
                                    .border(1.dp, if (active) ChalkWhite else AsphaltBorder, RoundedCornerShape(5.dp))
                                    .clickable { onSelectTab(tab) }
                                    .padding(vertical = 4.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                            ) {
                                Text(tab.emoji, fontSize = 11.sp)
                                Text(tab.label, fontFamily = MonoFontFamily, fontWeight = FontWeight.Bold, fontSize = 8.sp, color = if (active) ChalkWhite else SteelGrey, maxLines = 1)
                            }
                        }
                    }

                    // Active App Screen
                    when (ui.activePhoneTab) {
                        PhoneTab.WALLET -> walletContent()
                        PhoneTab.GARAGE -> GarageTabContent(ui, onBuyVehicle, onSpawnVehicle, onGarageCommand, onUseEpochService, onAdvanceEpoch)
                        PhoneTab.ARMORY -> ArmoryTabContent(
                            ui = ui,
                            onEquipWeapon = onEquipWeapon,
                            onInstallMod = onInstallMod,
                            onGoRange = {
                                onSetWaypoint(620f, -580f, "Stampede Target Range")
                                onClose()
                            },
                            onOpenWorkbench = onOpenWorkbench,
                        )
                        PhoneTab.SHOPS -> ShopsTabContent(
                            ui = ui,
                            onBuyItem = onBuyShopItem,
                            onSetGps = { x, y, lbl ->
                                onSetWaypoint(x, y, lbl)
                                onClose()
                            },
                        )
                        PhoneTab.MARKET -> MarketTabContent(ui, onBuyCommodity, onSellCommodity)
                        PhoneTab.JOBS -> JobsTabContent(
                            ui = ui,
                            onRunJobCommand = onRunJobCommand,
                            onQuickDeliver = onQuickDeliver,
                            onRouteMill = {
                                onSetWaypoint(-1490f, -1240f, "Hollow Creek Mill ($145/log)")
                                onClose()
                            },
                        )
                        PhoneTab.COVERAGE -> CoverageAndTexturesTabContent(
                            ui = ui,
                            onSetWaypoint = { x, y, lbl ->
                                onSetWaypoint(x, y, lbl)
                                onClose()
                            },
                        )
                    }
                }
            }

            // Home Indicator Bar
            Box(
                modifier = Modifier
                    .align(Alignment.CenterHorizontally)
                    .minimumInteractiveComponentSize()
                    .width(96.dp)
                    .clip(RoundedCornerShape(3.dp))
                    .background(Color(0xFF475569))
                    .clickable { if (ui.phoneHomeScreen) onClose() else onGoHome() }
                    .padding(vertical = 2.dp),
            )
        }
    }
}

@Composable
private fun PhoneAppIcon(
    emoji: String,
    title: String,
    sub: String,
    color: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    Column(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(10.dp))
            .background(AsphaltBlack)
            .border(1.5.dp, color, RoundedCornerShape(10.dp))
            .clickable { onClick() }
            .padding(vertical = 10.dp, horizontal = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        Text(emoji, fontSize = 20.sp)
        Text(title, fontFamily = MonoFontFamily, fontWeight = FontWeight.Bold, fontSize = 10.sp, color = ChalkWhite, maxLines = 1)
        Text(sub, fontFamily = MonoFontFamily, fontSize = 7.sp, color = color, maxLines = 1)
    }
}
