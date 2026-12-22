package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.GameViewModel
import com.example.ui.WalletViewModel
import com.example.ui.components.GameHudOverlay
import com.example.ui.components.PhoneHubOverlay
import com.example.ui.components.tabs.WalletTabContent
import com.example.ui.screens.GameCanvas
import com.example.ui.screens.TitleScreen
import com.example.ui.screens.WeaponWorkbenchScreen
import com.example.ui.theme.CalgaryGtaTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            CalgaryGtaTheme {
                val vm: GameViewModel = viewModel()
                val ui by vm.uiState.collectAsStateWithLifecycle()
                val frame by vm.worldFrame.collectAsStateWithLifecycle()

                if (ui.onTitleScreen) {
                    TitleScreen(
                        coverage = ui.coverage,
                        onStart = vm::startFromTitle,
                    )
                } else {
                    BackHandler(enabled = ui.workbenchOpen || ui.phoneOpen || ui.coverageExpanded) {
                        if (ui.workbenchOpen) vm.toggleWorkbench(open = false)
                        else if (ui.phoneOpen) vm.togglePhone(open = false)
                        else if (ui.coverageExpanded) vm.toggleCoverageExpanded()
                    }

                    Box(modifier = Modifier.fillMaxSize()) {
                        // Live continuous 60fps Calgary world (never paused!)
                        GameCanvas(
                            ui = ui,
                            frame = frame,
                            modifier = Modifier.fillMaxSize(),
                        )

                        // Non-blocking HUD + Zoomable Minimap + Mobile Touch Controls
                        GameHudOverlay(
                            ui = ui,
                            frame = frame,
                            onControlsChange = vm::setControls,
                            onFiringChange = vm::setFiring,
                            onToggleCoverage = vm::toggleCoverageExpanded,
                            onToggleVehicle = vm::toggleVehicleEntry,
                            onOpenPhone = { tab ->
                                if (ui.phoneOpen && !ui.phoneHomeScreen && ui.activePhoneTab == tab) {
                                    vm.togglePhone(open = false)
                                } else {
                                    vm.togglePhone(open = true, tab = tab)
                                }
                            },
                            onOpenPhoneHome = {
                                if (ui.phoneOpen && ui.phoneHomeScreen) {
                                    vm.togglePhone(open = false)
                                } else {
                                    vm.togglePhone(open = true, showHome = true)
                                }
                            },
                            onCyclePov = vm::cyclePov,
                            onLookDrag = vm::onLookDrag,
                            onToggleAds = vm::toggleAds,
                            onEquipWeapon = vm::equipWeapon,
                            onOpenWorkbench = { vm.toggleWorkbench(open = true) },
                            onEatSnack = vm::eatQuickSnack,
                            onReload = vm::reloadWeapon,
                            onHorn = vm::triggerHonkOrSiren,
                            onMinimapZoom = vm::adjustMinimapZoom,
                            onMinimapPan = vm::panMinimap,
                            onMinimapRecenter = vm::recenterMinimap,
                            onSetWaypoint = vm::setWaypoint,
                            onTeleportWaypoint = vm::teleportToWaypoint,
                        )

                        // Floating YYC /phone HUD (Garage, Armory, Shops, .marketplace, Mill, Map/Textures)
                        PhoneHubOverlay(
                            ui = ui,
                            onClose = { vm.togglePhone(open = false) },
                            onGoHome = vm::showPhoneHome,
                            onSelectTab = vm::selectPhoneTab,
                            walletContent = {
                                val walletVm: WalletViewModel = viewModel()
                                val wallet by walletVm.uiState.collectAsStateWithLifecycle()
                                WalletTabContent(wallet, walletVm::watch, walletVm::refresh, walletVm::forget)
                            },
                            onCyclePov = vm::cyclePov,
                            onBuyVehicle = vm::buyVehicle,
                            onSpawnVehicle = vm::spawnVehicle,
                            onGarageCommand = vm::runGarageCommand,
                            onUseEpochService = vm::useGarageEpochService,
                            onAdvanceEpoch = vm::advanceEpochSim,
                            onEquipWeapon = vm::equipWeapon,
                            onInstallMod = vm::installWeaponMod,
                            onOpenWorkbench = { vm.toggleWorkbench(open = true) },
                            onBuyShopItem = vm::buyShopItem,
                            onBuyCommodity = vm::buyCommodity,
                            onSellCommodity = vm::sellCommodity,
                            onRunJobCommand = vm::runJobCommand,
                            onQuickDeliver = vm::quickDeliverLogShift,
                            onSetWaypoint = vm::setWaypoint,
                            modifier = Modifier.align(Alignment.BottomCenter),
                        )

                        // Full-screen Weapon Workbench (Attachments, Skins, Gear Upgrades)
                        WeaponWorkbenchScreen(
                            visible = ui.workbenchOpen,
                            ui = ui,
                            onClose = { vm.toggleWorkbench(open = false) },
                            onEquipWeapon = vm::equipWeapon,
                            onInstallOrBuyMod = vm::installWeaponMod,
                            onUpgradeGear = vm::upgradeGear,
                            onTestAtRange = {
                                vm.toggleWorkbench(open = false)
                                vm.setWaypoint(620f, -580f, "Stampede Target Range")
                                vm.teleportToWaypoint()
                            },
                        )
                    }
                }
            }
        }
    }
}
