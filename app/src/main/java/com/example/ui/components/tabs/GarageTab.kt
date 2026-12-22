package com.example.ui.components.tabs

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.catalog.VehicleCatalog
import com.example.data.model.VehicleSpec
import com.example.ui.GameUiState
import com.example.ui.theme.AsphaltBlack
import com.example.ui.theme.AsphaltBorder
import com.example.ui.theme.AsphaltElevated
import com.example.ui.theme.AsphaltPanel
import com.example.ui.theme.BowCyan
import com.example.ui.theme.ChalkWhite
import com.example.ui.theme.ChinookGold
import com.example.ui.theme.JdmPurple
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.PrairieEmerald
import com.example.ui.theme.SignalOrange
import com.example.ui.theme.StampedeRed
import com.example.ui.theme.SteelGrey

@Composable
fun GarageTabContent(
    ui: GameUiState,
    onBuy: (String) -> Unit,
    onSpawn: (String, Boolean) -> Unit,
    onRunCommand: (String) -> Unit,
    onUseEpochService: () -> Unit,
    onAdvanceEpoch: () -> Unit,
) {
    var selectedClass by remember { mutableStateOf("JDM") }
    var commandInput by remember { mutableStateOf("") }

    val filtered = remember(selectedClass) {
        when (selectedClass) {
            "All" -> VehicleCatalog.allVehicles
            "JDM" -> VehicleCatalog.allVehicles.filter { it.isJdm }
            else -> VehicleCatalog.allVehicles.filter { it.vehicleClass == selectedClass }
        }
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        // 4-Hour Garage Epoch Banner (6 epochs = 1 day)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(AsphaltBlack, RoundedCornerShape(6.dp))
                .border(1.dp, ChinookGold, RoundedCornerShape(6.dp))
                .padding(horizontal = 8.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "⏱️ ${ui.epoch.fullLabel}",
                    fontFamily = MonoFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 9.sp,
                    color = ChinookGold,
                )
                Text(
                    text = "4hr Epoch (${ui.epoch.windowLabel}) • Next in ${ui.epoch.countdownText}",
                    fontFamily = MonoFontFamily,
                    fontSize = 8.sp,
                    color = SteelGrey,
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                Box(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(4.dp))
                        .background(if (ui.garageServiceReady) PrairieEmerald else AsphaltElevated)
                        .clickable { onUseEpochService() }
                        .padding(horizontal = 7.dp, vertical = 5.dp)
                        .testTag("garage_epoch_tune_btn"),
                ) {
                    Text(
                        text = if (ui.garageServiceReady) "TUNE" else "USED",
                        fontFamily = MonoFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 8.sp,
                        color = if (ui.garageServiceReady) AsphaltBlack else SteelGrey,
                    )
                }
                Box(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(4.dp))
                        .background(BowCyan)
                        .clickable { onAdvanceEpoch() }
                        .padding(horizontal = 7.dp, vertical = 5.dp)
                        .testTag("garage_next_epoch_btn"),
                ) {
                    Text("+1E", fontFamily = MonoFontFamily, fontWeight = FontWeight.Bold, fontSize = 8.sp, color = AsphaltBlack)
                }
            }
        }

        // Class filter chips (57 vehicles / 18 classes)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            for (cls in VehicleCatalog.allClasses) {
                val active = selectedClass == cls
                Box(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(4.dp))
                        .background(
                            when {
                                active && cls == "JDM" -> JdmPurple
                                active -> StampedeRed
                                else -> AsphaltElevated
                            }
                        )
                        .border(1.dp, if (active) ChalkWhite else AsphaltBorder, RoundedCornerShape(4.dp))
                        .clickable { selectedClass = cls }
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                        .testTag("garage_filter_$cls"),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = if (cls == "JDM") "🇯🇵 JDM" else cls,
                        fontFamily = MonoFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 10.sp,
                        color = ChalkWhite,
                    )
                }
            }
        }

        // Command Console (/garage, /buyveh, /spawnveh, /cars, /veh)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            OutlinedTextField(
                value = commandInput,
                onValueChange = { commandInput = it },
                placeholder = { Text("/veh 280sx or /buyveh skylinegtr34", fontFamily = MonoFontFamily, fontSize = 10.sp, color = SteelGrey) },
                singleLine = true,
                textStyle = androidx.compose.ui.text.TextStyle(fontFamily = MonoFontFamily, fontSize = 11.sp, color = ChalkWhite),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = ChinookGold,
                    unfocusedBorderColor = AsphaltBorder,
                    focusedContainerColor = AsphaltBlack,
                    unfocusedContainerColor = AsphaltBlack,
                ),
                modifier = Modifier.weight(1f).testTag("garage_cmd_input"),
            )
            Box(
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .height(48.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(ChinookGold)
                    .clickable {
                        onRunCommand(commandInput)
                        commandInput = ""
                    }
                    .padding(horizontal = 12.dp)
                    .testTag("garage_cmd_run"),
                contentAlignment = Alignment.Center,
            ) {
                Text("RUN", fontFamily = MonoFontFamily, fontWeight = FontWeight.Bold, fontSize = 11.sp, color = AsphaltBlack)
            }
        }

        // Latest console output
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(AsphaltBlack, RoundedCornerShape(4.dp))
                .border(1.dp, AsphaltBorder, RoundedCornerShape(4.dp))
                .padding(horizontal = 8.dp, vertical = 5.dp),
        ) {
            for (line in ui.consoleLog.take(2)) {
                Text(line, fontFamily = MonoFontFamily, fontSize = 9.sp, color = PrairieEmerald, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }

        // Vehicle Catalog List
        LazyColumn(
            modifier = Modifier.fillMaxWidth().height(230.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            items(filtered, key = { it.modelName }) { spec ->
                VehicleRowCard(
                    spec = spec,
                    owned = spec.modelName in ui.ownedVehicles,
                    active = ui.currentVehicleModel == spec.modelName,
                    onBuy = { onBuy(spec.modelName) },
                    onSpawn = { onSpawn(spec.modelName, false) },
                    onPreview = { onSpawn(spec.modelName, true) },
                )
            }
        }
    }
}

@Composable
private fun VehicleRowCard(
    spec: VehicleSpec,
    owned: Boolean,
    active: Boolean,
    onBuy: () -> Unit,
    onSpawn: () -> Unit,
    onPreview: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(if (active) AsphaltElevated else AsphaltPanel, RoundedCornerShape(6.dp))
            .border(1.dp, if (active) ChinookGold else if (spec.isJdm) JdmPurple else AsphaltBorder, RoundedCornerShape(6.dp))
            .padding(8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        // Color swatch + info
        Row(
            modifier = Modifier.weight(1f).padding(end = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(width = 18.dp, height = 34.dp)
                    .background(spec.primaryColor, RoundedCornerShape(3.dp))
                    .border(1.dp, spec.accentColor, RoundedCornerShape(3.dp)),
            )
            Column {
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = spec.displayName,
                        fontFamily = MonoFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp,
                        color = ChalkWhite,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Text(
                    text = "${spec.modelName} • ${spec.vehicleClass} • ${spec.speedMs.toInt()} m/s",
                    fontFamily = MonoFontFamily,
                    fontSize = 9.sp,
                    color = if (spec.isJdm) JdmPurple else SteelGrey,
                )
                if (spec.note.isNotEmpty()) {
                    Text(spec.note, fontFamily = MonoFontFamily, fontSize = 8.sp, color = ChinookGold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                } else {
                    Text(
                        text = if (spec.jobLocked) "JOB-LOCKED" else if (owned) "OWNED IN GARAGE" else "\$${spec.priceSilver} Silver (bank)",
                        fontFamily = MonoFontFamily,
                        fontSize = 9.sp,
                        color = if (spec.jobLocked) StampedeRed else if (owned) PrairieEmerald else ChinookGold,
                    )
                }
            }
        }

        // Action buttons
        Column(verticalArrangement = Arrangement.spacedBy(4.dp), horizontalAlignment = Alignment.End) {
            if (owned && !spec.jobLocked) {
                ActionChip("DRIVE", BowCyan, AsphaltBlack, onSpawn, "spawn_${spec.modelName}")
            } else if (!spec.jobLocked) {
                ActionChip("BUY", PrairieEmerald, AsphaltBlack, onBuy, "buy_${spec.modelName}")
            }
            ActionChip("/veh", SignalOrange, AsphaltBlack, onPreview, "preview_${spec.modelName}")
        }
    }
}

@Composable
private fun ActionChip(label: String, bg: Color, fg: Color, onClick: () -> Unit, tag: String) {
    Box(
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .height(28.dp)
            .clip(RoundedCornerShape(4.dp))
            .background(bg)
            .clickable { onClick() }
            .padding(horizontal = 10.dp)
            .testTag(tag),
        contentAlignment = Alignment.Center,
    ) {
        Text(label, fontFamily = MonoFontFamily, fontWeight = FontWeight.Bold, fontSize = 9.sp, color = fg)
    }
}
