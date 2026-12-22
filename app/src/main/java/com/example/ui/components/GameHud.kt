package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.catalog.WorldCatalog
import com.example.data.model.PhoneTab
import com.example.game.ControlInput
import com.example.game.PhysicsEngine
import com.example.ui.GameUiState
import com.example.ui.WorldFrameState
import com.example.ui.theme.AsphaltBlack
import com.example.ui.theme.AsphaltBorder
import com.example.ui.theme.AsphaltElevated
import com.example.ui.theme.BowCyan
import com.example.ui.theme.BowWater
import com.example.ui.theme.ChalkWhite
import com.example.ui.theme.ChinookGold
import com.example.ui.theme.DisplayFontFamily
import com.example.ui.theme.HudBackdrop
import com.example.ui.theme.HudPanel
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.PrairieEmerald
import com.example.ui.theme.SignalOrange
import com.example.ui.theme.StampedeRed
import com.example.ui.theme.SteelGrey
import java.util.Locale
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun GameHudOverlay(
    ui: GameUiState,
    frame: WorldFrameState,
    onControlsChange: (ControlInput) -> Unit,
    onFiringChange: (Boolean) -> Unit,
    onToggleCoverage: () -> Unit,
    onToggleVehicle: () -> Unit,
    onOpenPhone: (PhoneTab) -> Unit,
    onOpenPhoneHome: () -> Unit,
    onCyclePov: () -> Unit,
    onLookDrag: (Float) -> Unit,
    onToggleAds: () -> Unit,
    onEquipWeapon: (String) -> Unit,
    onOpenWorkbench: () -> Unit,
    onEatSnack: () -> Unit,
    onReload: () -> Unit,
    onHorn: () -> Unit,
    onMinimapZoom: (Float) -> Unit,
    onMinimapPan: (Float, Float) -> Unit,
    onMinimapRecenter: () -> Unit,
    onSetWaypoint: (Float, Float, String) -> Unit,
    onTeleportWaypoint: () -> Unit,
) {
    // Persistent touch control states for smooth 60fps driving/walking
    var steerVal by remember { mutableFloatStateOf(0f) }
    var throttleVal by remember { mutableFloatStateOf(0f) }
    var brakeVal by remember { mutableFloatStateOf(0f) }
    var driftHeld by remember { mutableStateOf(false) }
    var joyX by remember { mutableFloatStateOf(0f) }
    var joyY by remember { mutableFloatStateOf(0f) }
    var sprintHeld by remember { mutableStateOf(false) }

    fun pushControls() {
        onControlsChange(
            ControlInput(
                steer = steerVal,
                throttle = throttleVal,
                brake = brakeVal,
                drift = driftHeld,
                joyX = joyX,
                joyY = joyY,
                sprint = sprintHeld,
            )
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .pointerInput(ui.inVehicle, ui.phoneOpen) {
                if (!ui.inVehicle && !ui.phoneOpen) {
                    detectDragGestures { change, dragAmount ->
                        change.consume()
                        onLookDrag(dragAmount.x)
                    }
                }
            },
    ) {
        // === TOP BAR: Slim Coverage Pull-Down + Street + Zoomable Minimap ===
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .windowInsetsPadding(WindowInsets.statusBars)
                .padding(horizontal = 10.dp, vertical = 6.dp)
                .align(Alignment.TopCenter),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top,
        ) {
            // Left: Slim coverage pull-down pill + compact vital bars + cash
            Column(
                modifier = Modifier.weight(1f).padding(end = 8.dp),
                verticalArrangement = Arrangement.spacedBy(5.dp),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(6.dp))
                        .background(HudBackdrop)
                        .border(1.dp, if (ui.coverageExpanded) ChinookGold else AsphaltBorder, RoundedCornerShape(6.dp))
                        .clickable { onToggleCoverage() }
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                        .testTag("coverage_pulldown_pill"),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "${ui.currentQuadrant} • ${ui.currentStreet}",
                            fontFamily = MonoFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 10.sp,
                            color = ChalkWhite,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = "🗺️ ${ui.coverage.totalDriven}/${ui.coverage.totalSegments} (${ui.coverage.pctText}) • ⏱️ ${ui.epoch.shortLabel}",
                            fontFamily = MonoFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 10.sp,
                            color = ChinookGold,
                        )
                    }
                    if (ui.wantedHeat > 0) {
                        Text(
                            text = "★".repeat(ui.wantedHeat),
                            fontSize = 11.sp,
                            color = StampedeRed,
                            modifier = Modifier.padding(start = 6.dp),
                        )
                    }
                }

                // Slim expandable coverage pull-down — DOES NOT PAUSE DRIVING!
                AnimatedVisibility(visible = ui.coverageExpanded) {
                    val nextUndriven = ui.segments.firstOrNull { !it.isDriven }
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(HudPanel, RoundedCornerShape(6.dp))
                            .border(1.dp, ChinookGold, RoundedCornerShape(6.dp))
                            .padding(8.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Text(
                            text = "YYC ${ui.coverage.calgaryDriven}/${ui.coverage.calgaryTotal}  •  SW ${ui.coverage.swDriven}/${ui.coverage.swTotal}  NW ${ui.coverage.nwDriven}/${ui.coverage.nwTotal}  NE ${ui.coverage.neDriven}/${ui.coverage.neTotal}  SE ${ui.coverage.seDriven}/${ui.coverage.seTotal}",
                            fontFamily = MonoFontFamily,
                            fontSize = 9.sp,
                            color = ChalkWhite,
                        )
                        Text(
                            text = "Canada ${ui.coverage.canadaDriven}/${ui.coverage.canadaTotal}  •  GP→NS ${ui.coverage.gpNsDriven}/${ui.coverage.gpNsTotal}  •  ATL ${ui.coverage.atlantaDriven}/${ui.coverage.atlantaTotal}",
                            fontFamily = MonoFontFamily,
                            fontSize = 9.sp,
                            color = SteelGrey,
                        )
                        if (nextUndriven != null) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(AsphaltElevated)
                                    .clickable {
                                        onSetWaypoint((nextUndriven.x1 + nextUndriven.x2) / 2f, (nextUndriven.y1 + nextUndriven.y2) / 2f, nextUndriven.name)
                                    }
                                    .padding(horizontal = 8.dp, vertical = 5.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Text("Next: ${nextUndriven.name}", fontFamily = MonoFontFamily, fontSize = 9.sp, color = ChinookGold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text("GPS ▶", fontFamily = MonoFontFamily, fontSize = 9.sp, fontWeight = FontWeight.Bold, color = BowCyan)
                            }
                        }
                    }
                }

                // Compact money + vitals strip
                Row(
                    modifier = Modifier
                        .background(HudBackdrop, RoundedCornerShape(6.dp))
                        .border(1.dp, AsphaltBorder, RoundedCornerShape(6.dp))
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "💵 \$${formatCompact(ui.cash)}",
                        fontFamily = MonoFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 10.sp,
                        color = PrairieEmerald,
                    )
                    Text(
                        text = "🏦 \$${formatCompact(ui.bankSilver)}",
                        fontFamily = MonoFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 10.sp,
                        color = BowCyan,
                    )
                    val povLabel = if (ui.inVehicle) "${ui.vehiclePov.emoji} ${ui.vehiclePov.label}" else "${ui.footPov.emoji} ${ui.footPov.label}"
                    Box(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(4.dp))
                            .background(AsphaltElevated)
                            .border(1.dp, ChinookGold, RoundedCornerShape(4.dp))
                            .clickable { onCyclePov() }
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                            .testTag("btn_cycle_pov"),
                    ) {
                        Text("POV: $povLabel", fontFamily = MonoFontFamily, fontWeight = FontWeight.Bold, fontSize = 9.sp, color = ChinookGold)
                    }
                }

                // Mini HP / Teflon / Hunger bars
                Row(
                    modifier = Modifier.fillMaxWidth(0.95f),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    MiniVitalBar("❤️", ui.hp / 100f, StampedeRed, Modifier.weight(1f))
                    MiniVitalBar("🛡️", ui.armor / 100f, BowCyan, Modifier.weight(1f))
                    MiniVitalBar("🍔", ui.hunger / 100f, ChinookGold, Modifier.weight(1f))
                }
            }

            // Right: Zoomable & Draggable Minimap (never pauses drive!)
            Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(2.dp)) {
                ZoomableMinimap(
                    ui = ui,
                    frame = frame,
                    onPan = onMinimapPan,
                    onTapWorld = { wx, wy -> onSetWaypoint(wx, wy, "Custom Pin") },
                )
                Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                    TinyHudChip("−", onClick = { onMinimapZoom(-0.3f) })
                    TinyHudChip("◎", onClick = onMinimapRecenter)
                    TinyHudChip("+", onClick = { onMinimapZoom(0.3f) })
                }
            }
        }

        // === Small Auto-Fading Toast Strip ===
        Column(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .windowInsetsPadding(WindowInsets.statusBars)
                .padding(top = 98.dp, start = 14.dp, end = 14.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            for (t in ui.toasts) {
                Row(
                    modifier = Modifier
                        .background(HudBackdrop, RoundedCornerShape(4.dp))
                        .border(1.dp, t.accent, RoundedCornerShape(4.dp))
                        .padding(horizontal = 10.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text(t.emoji, fontSize = 11.sp)
                    Text(t.message, fontFamily = MonoFontFamily, fontSize = 10.sp, color = ChalkWhite, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
        }

        // === Active GPS Chip (with fast-travel helper!) ===
        if (ui.waypointLabel != null && !ui.phoneOpen) {
            Row(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .windowInsetsPadding(WindowInsets.navigationBars)
                    .padding(bottom = 172.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(HudBackdrop)
                    .border(1.dp, ChinookGold, RoundedCornerShape(4.dp))
                    .clickable { onTeleportWaypoint() }
                    .padding(horizontal = 10.dp, vertical = 5.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text("📍 ${ui.waypointLabel}", fontFamily = MonoFontFamily, fontSize = 10.sp, color = ChinookGold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text("⚡ GO", fontFamily = MonoFontFamily, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = BowCyan)
            }
        }

        // === BOTTOM: Mobile-Optimized Touch Controls + Speedometer + Phone Strip ===
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter)
                .windowInsetsPadding(WindowInsets.navigationBars)
                .padding(horizontal = 10.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            // Controls row (hidden only while phone drawer covers center if desired — here kept accessible!)
            if (!ui.phoneOpen) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Bottom,
                ) {
                    // LEFT SIDE: Steering buttons (in car) OR 360° Joystick (on foot)
                    if (ui.inVehicle) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.Bottom) {
                            HoldPadButton(
                                label = "◀",
                                sub = "LEFT",
                                color = AsphaltElevated,
                                activeColor = BowCyan,
                                widthDp = 64,
                                heightDp = 64,
                                testTag = "btn_steer_left",
                                onHoldChange = { held -> steerVal = if (held) -1f else if (steerVal < 0f) 0f else steerVal; pushControls() },
                            )
                            HoldPadButton(
                                label = "▶",
                                sub = "RIGHT",
                                color = AsphaltElevated,
                                activeColor = BowCyan,
                                widthDp = 64,
                                heightDp = 64,
                                testTag = "btn_steer_right",
                                onHoldChange = { held -> steerVal = if (held) 1f else if (steerVal > 0f) 0f else steerVal; pushControls() },
                            )
                        }
                    } else {
                        VirtualJoystick(
                            onMove = { x, y ->
                                joyX = x
                                joyY = y
                                pushControls()
                            },
                        )
                    }

                    // CENTER: Speedometer / Weapon Telemetry
                    if (ui.inVehicle) {
                        val spec = ui.activeVehicle
                        val kmh = (frame.speedMs * 3.6f).toInt()
                        val gear = PhysicsEngine.gearForSpeed(frame.speedMs, spec.speedMs)
                        Column(
                            modifier = Modifier
                                .background(HudBackdrop, RoundedCornerShape(6.dp))
                                .border(1.dp, if (ui.previewMode) SignalOrange else AsphaltBorder, RoundedCornerShape(6.dp))
                                .padding(horizontal = 10.dp, vertical = 6.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Row(verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(
                                    text = "${frame.speedMs.toInt()}",
                                    fontFamily = DisplayFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 26.sp,
                                    color = if (frame.onSnow) BowCyan else ChalkWhite,
                                )
                                Text("m/s", fontFamily = MonoFontFamily, fontSize = 9.sp, color = SteelGrey, modifier = Modifier.padding(bottom = 4.dp))
                                Text("G$gear", fontFamily = MonoFontFamily, fontWeight = FontWeight.Bold, fontSize = 11.sp, color = ChinookGold, modifier = Modifier.padding(bottom = 4.dp, start = 4.dp))
                            }
                            Text(
                                text = "$kmh km/h • ${if (ui.previewMode) "PREVIEW" else spec.vehicleClass}",
                                fontFamily = MonoFontFamily,
                                fontSize = 9.sp,
                                color = if (ui.previewMode) SignalOrange else SteelGrey,
                            )
                            Text(
                                text = spec.displayName,
                                fontFamily = MonoFontFamily,
                                fontSize = 9.sp,
                                color = ChinookGold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    } else {
                        val loadout = ui.weaponLoadouts[ui.equippedWeaponId]
                        Column(
                            modifier = Modifier
                                .background(HudBackdrop, RoundedCornerShape(6.dp))
                                .border(1.dp, StampedeRed, RoundedCornerShape(6.dp))
                                .clickable { onReload() }
                                .padding(horizontal = 12.dp, vertical = 6.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Text(
                                text = "${loadout?.ammoInMag ?: 0} / ${loadout?.reserveAmmo ?: 0}",
                                fontFamily = MonoFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                color = ChalkWhite,
                            )
                            Text("TAP RELOAD", fontFamily = MonoFontFamily, fontSize = 9.sp, color = ChinookGold)
                        }
                    }

                    // RIGHT SIDE: Gas / Brake / Drift OR Fire / Sprint
                    if (ui.inVehicle) {
                        Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                HoldPadButton(
                                    label = "DRIFT",
                                    sub = "HANDBRK",
                                    color = Color(0xFF3A2F08),
                                    activeColor = ChinookGold,
                                    widthDp = 56,
                                    heightDp = 48,
                                    testTag = "btn_drift",
                                    onHoldChange = { held -> driftHeld = held; pushControls() },
                                )
                                HoldPadButton(
                                    label = "BRAKE",
                                    sub = "REV",
                                    color = Color(0xFF3D1719),
                                    activeColor = StampedeRed,
                                    widthDp = 56,
                                    heightDp = 48,
                                    testTag = "btn_brake",
                                    onHoldChange = { held -> brakeVal = if (held) 1f else 0f; pushControls() },
                                )
                            }
                            HoldPadButton(
                                label = "GAS",
                                sub = "BOOST",
                                color = Color(0xFF0E3A2A),
                                activeColor = PrairieEmerald,
                                widthDp = 118,
                                heightDp = 56,
                                testTag = "btn_gas",
                                onHoldChange = { held -> throttleVal = if (held) 1f else 0f; pushControls() },
                            )
                        }
                    } else {
                        Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                                Box(
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(AsphaltElevated)
                                        .border(1.dp, BowCyan, RoundedCornerShape(6.dp))
                                        .clickable { onOpenWorkbench() }
                                        .padding(horizontal = 8.dp, vertical = 7.dp)
                                        .testTag("btn_open_workbench_hud"),
                                ) {
                                    Text("🔧 WB", fontFamily = MonoFontFamily, fontWeight = FontWeight.Bold, fontSize = 10.sp, color = BowCyan)
                                }
                                Box(
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(if (ui.adsActive) ChinookGold else AsphaltElevated)
                                        .border(1.5.dp, if (ui.adsActive) ChalkWhite else ChinookGold, RoundedCornerShape(6.dp))
                                        .clickable { onToggleAds() }
                                        .padding(horizontal = 10.dp, vertical = 7.dp)
                                        .testTag("btn_ads"),
                                ) {
                                    Text(if (ui.adsActive) "ADS ON" else "ADS", fontFamily = MonoFontFamily, fontWeight = FontWeight.Bold, fontSize = 10.sp, color = if (ui.adsActive) AsphaltBlack else ChinookGold)
                                }
                                // Quick weapon cycle pill
                                val nextWeapon = when (ui.equippedWeaponId) {
                                    "draco_762" -> "carbine_223" to ".223"
                                    "carbine_223" -> "glizzy19" to "G19"
                                    else -> "draco_762" to "DRACO"
                                }
                                Box(
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(AsphaltElevated)
                                        .border(1.dp, StampedeRed, RoundedCornerShape(6.dp))
                                        .clickable { onEquipWeapon(nextWeapon.first) }
                                        .padding(horizontal = 8.dp, vertical = 7.dp)
                                        .testTag("btn_swap_weapon"),
                                ) {
                                    Text("⇄ ${nextWeapon.second}", fontFamily = MonoFontFamily, fontWeight = FontWeight.Bold, fontSize = 10.sp, color = ChalkWhite)
                                }
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.Bottom) {
                                HoldPadButton(
                                    label = "RUN",
                                    sub = "SPRINT",
                                    color = AsphaltElevated,
                                    activeColor = ChinookGold,
                                    widthDp = 56,
                                    heightDp = 56,
                                    testTag = "btn_sprint",
                                    onHoldChange = { held -> sprintHeld = held; pushControls() },
                                )
                                HoldPadButton(
                                    label = "FIRE",
                                    sub = if (ui.equippedWeaponId == "draco_762") "AUTO" else "BURST",
                                    color = Color(0xFF4A1317),
                                    activeColor = StampedeRed,
                                    widthDp = 72,
                                    heightDp = 72,
                                    testTag = "btn_fire",
                                    onHoldChange = onFiringChange,
                                )
                            }
                        }
                    }
                }
            }

            // Bottom quick action strip (/phone launcher + POV + Enter/Exit + Eat + Shortcuts)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(HudBackdrop, RoundedCornerShape(8.dp))
                    .border(1.dp, AsphaltBorder, RoundedCornerShape(8.dp))
                    .padding(horizontal = 4.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                StripButton("📱", "/phone", ChinookGold, "btn_open_phone_home", onOpenPhoneHome)
                StripButton(if (ui.inVehicle) ui.vehiclePov.emoji else ui.footPov.emoji, "POV", BowCyan, "btn_pov_strip", onCyclePov)
                StripButton(if (ui.inVehicle) "🚶" else "🚗", if (ui.inVehicle) "Exit" else "Drive", BowCyan, "btn_toggle_vehicle", onToggleVehicle)
                StripButton("🍔", "Eat(${ui.snackCount})", ChinookGold, "btn_eat", onEatSnack)
                StripButton("🚗", "Garage", Color(0xFF8C52FF), "tab_garage") { onOpenPhone(PhoneTab.GARAGE) }
                StripButton("🎯", "Guns", StampedeRed, "tab_armory") { onOpenPhone(PhoneTab.ARMORY) }
                StripButton("📈", "Mkt", PrairieEmerald, "tab_market") { onOpenPhone(PhoneTab.MARKET) }
                StripButton("🌲", "Mill", ChinookGold, "tab_jobs") { onOpenPhone(PhoneTab.JOBS) }
            }
        }
    }
}

@Composable
private fun MiniVitalBar(emoji: String, fraction: Float, color: Color, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .background(HudBackdrop, RoundedCornerShape(4.dp))
            .padding(horizontal = 4.dp, vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(3.dp),
    ) {
        Text(emoji, fontSize = 8.sp)
        LinearProgressIndicator(
            progress = { fraction.coerceIn(0f, 1f) },
            color = color,
            trackColor = AsphaltElevated,
            modifier = Modifier.weight(1f).height(4.dp).clip(RoundedCornerShape(2.dp)),
        )
    }
}

@Composable
private fun TinyHudChip(label: String, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .size(width = 30.dp, height = 24.dp)
            .clip(RoundedCornerShape(4.dp))
            .background(HudBackdrop)
            .border(1.dp, AsphaltBorder, RoundedCornerShape(4.dp))
            .clickable { onClick() },
        contentAlignment = Alignment.Center,
    ) {
        Text(label, fontFamily = MonoFontFamily, fontWeight = FontWeight.Bold, fontSize = 11.sp, color = ChalkWhite)
    }
}

@Composable
private fun StripButton(
    emoji: String,
    label: String,
    accent: Color,
    tag: String,
    onClick: () -> Unit,
) {
    Column(
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(6.dp))
            .clickable { onClick() }
            .padding(horizontal = 3.dp, vertical = 3.dp)
            .testTag(tag),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(emoji, fontSize = 14.sp)
        Text(label, fontFamily = MonoFontFamily, fontWeight = FontWeight.Bold, fontSize = 8.sp, color = accent, maxLines = 1)
    }
}

@Composable
private fun HoldPadButton(
    label: String,
    sub: String,
    color: Color,
    activeColor: Color,
    widthDp: Int,
    heightDp: Int,
    testTag: String,
    onHoldChange: (Boolean) -> Unit,
) {
    var pressed by remember { mutableStateOf(false) }
    Box(
        modifier = Modifier
            .size(width = widthDp.dp, height = heightDp.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(if (pressed) activeColor else color)
            .border(2.dp, if (pressed) ChalkWhite else activeColor, RoundedCornerShape(8.dp))
            .pointerInput(Unit) {
                detectTapGestures(
                    onPress = {
                        pressed = true
                        onHoldChange(true)
                        tryAwaitRelease()
                        pressed = false
                        onHoldChange(false)
                    },
                )
            }
            .testTag(testTag),
        contentAlignment = Alignment.Center,
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = label,
                fontFamily = DisplayFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp,
                color = if (pressed) AsphaltBlack else ChalkWhite,
            )
            Text(
                text = sub,
                fontFamily = MonoFontFamily,
                fontSize = 7.sp,
                color = if (pressed) AsphaltBlack else SteelGrey,
            )
        }
    }
}

@Composable
private fun VirtualJoystick(onMove: (Float, Float) -> Unit) {
    var knobX by remember { mutableFloatStateOf(0f) }
    var knobY by remember { mutableFloatStateOf(0f) }
    val maxR = 40f

    Box(
        modifier = Modifier
            .size(110.dp)
            .clip(CircleShape)
            .background(HudBackdrop)
            .border(2.dp, AsphaltBorder, CircleShape)
            .pointerInput(Unit) {
                detectDragGestures(
                    onDragEnd = {
                        knobX = 0f
                        knobY = 0f
                        onMove(0f, 0f)
                    },
                    onDragCancel = {
                        knobX = 0f
                        knobY = 0f
                        onMove(0f, 0f)
                    },
                    onDrag = { change, dragAmount ->
                        change.consume()
                        val nx = (knobX + dragAmount.x).coerceIn(-maxR, maxR)
                        val ny = (knobY + dragAmount.y).coerceIn(-maxR, maxR)
                        knobX = nx
                        knobY = ny
                        onMove(nx / maxR, ny / maxR)
                    },
                )
            }
            .testTag("virtual_joystick"),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawCircle(
                color = BowCyan,
                radius = 22.dp.toPx(),
                center = Offset(size.width / 2f + knobX, size.height / 2f + knobY),
            )
        }
    }
}

@Composable
private fun ZoomableMinimap(
    ui: GameUiState,
    frame: WorldFrameState,
    onPan: (Float, Float) -> Unit,
    onTapWorld: (Float, Float) -> Unit,
) {
    Box(
        modifier = Modifier
            .size(width = 110.dp, height = 88.dp)
            .clip(RoundedCornerShape(6.dp))
            .background(Color(0xFF141B24))
            .border(1.5.dp, AsphaltBorder, RoundedCornerShape(6.dp))
            .pointerInput(ui.minimapZoom, frame.x, frame.y, ui.minimapOffsetX, ui.minimapOffsetY) {
                detectDragGestures { change, dragAmount ->
                    change.consume()
                    onPan(-dragAmount.x * 8f / ui.minimapZoom, -dragAmount.y * 8f / ui.minimapZoom)
                }
            }
            .pointerInput(ui.minimapZoom, frame.x, frame.y, ui.minimapOffsetX, ui.minimapOffsetY) {
                detectTapGestures { offset ->
                    val scale = 0.025f * ui.minimapZoom
                    val wx = frame.x + ui.minimapOffsetX + (offset.x - size.width / 2f) / scale
                    val wy = frame.y + ui.minimapOffsetY + (offset.y - size.height / 2f) / scale
                    onTapWorld(wx, wy)
                }
            }
            .testTag("zoomable_minimap"),
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val scale = 0.048f * ui.minimapZoom
            val cx = size.width / 2f
            val cy = size.height / 2f
            val centerX = frame.x + ui.minimapOffsetX
            val centerY = frame.y + ui.minimapOffsetY

            fun mx(wx: Float) = cx + (wx - centerX) * scale
            fun my(wy: Float) = cy + (wy - centerY) * scale

            // Bow River line
            drawLine(BowWater, Offset(mx(-2200f), my(-80f)), Offset(mx(450f), my(-80f)), strokeWidth = 5f)
            drawLine(BowWater, Offset(mx(450f), my(-80f)), Offset(mx(1600f), my(280f)), strokeWidth = 5f)

            // Roads
            for (seg in ui.segments) {
                drawLine(
                    color = if (!seg.isDriven) ChinookGold else Color(0xFF64748B),
                    start = Offset(mx(seg.x1), my(seg.y1)),
                    end = Offset(mx(seg.x2), my(seg.y2)),
                    strokeWidth = if (!seg.isDriven) 2.5f else 1.4f,
                    cap = StrokeCap.Round,
                )
            }

            // Waypoint
            val wx = ui.waypointX
            val wy = ui.waypointY
            if (wx != null && wy != null) {
                drawCircle(ChinookGold, radius = 4.5f, center = Offset(mx(wx), my(wy)))
            }

            // Player directional dot
            val px = mx(frame.x)
            val py = my(frame.y)
            drawCircle(StampedeRed, radius = 5f, center = Offset(px, py))
            drawLine(
                color = ChalkWhite,
                start = Offset(px, py),
                end = Offset(px + cos(frame.heading) * 9f, py + sin(frame.heading) * 9f),
                strokeWidth = 2f,
            )
        }
        Text(
            text = "N",
            fontFamily = MonoFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 8.sp,
            color = ChinookGold,
            modifier = Modifier.align(Alignment.TopStart).padding(3.dp),
        )
    }
}

private fun formatCompact(v: Int): String = when {
    v >= 1_000_000 -> String.format(Locale.US, "%.1fM", v / 1_000_000f)
    v >= 1_000 -> String.format(Locale.US, "%.1fk", v / 1_000f)
    else -> v.toString()
}
