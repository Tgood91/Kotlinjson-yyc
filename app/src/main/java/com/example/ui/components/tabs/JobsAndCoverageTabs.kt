package com.example.ui.components.tabs

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.GameUiState
import com.example.ui.theme.AsphaltBlack
import com.example.ui.theme.AsphaltBorder
import com.example.ui.theme.AsphaltElevated
import com.example.ui.theme.AsphaltPanel
import com.example.ui.theme.BowCyan
import com.example.ui.theme.ChalkWhite
import com.example.ui.theme.ChinookGold
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.PrairieEmerald
import com.example.ui.theme.SignalOrange
import com.example.ui.theme.StampedeRed
import com.example.ui.theme.SteelGrey

@Composable
fun JobsTabContent(
    ui: GameUiState,
    onRunJobCommand: (String) -> Unit,
    onQuickDeliver: () -> Unit,
    onRouteMill: () -> Unit,
) {
    var cmd by remember { mutableStateOf("/apply lumbermill") }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(AsphaltBlack, RoundedCornerShape(6.dp))
                .border(1.5.dp, PrairieEmerald, RoundedCornerShape(6.dp))
                .padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("🌲 HOLLOW CREEK LUMBER MILL", fontFamily = MonoFontFamily, fontWeight = FontWeight.Bold, fontSize = 11.sp, color = PrairieEmerald)
                Text("\$145 / LOG", fontFamily = MonoFontFamily, fontWeight = FontWeight.Bold, fontSize = 10.sp, color = ChinookGold)
            }
            Text("Mount 770 • Status: ${if (!ui.lumberApplied) "Not Applied" else if (ui.onLumberDuty) "ON DUTY" else "Off Duty"} • Logs Delivered: ${ui.logsDelivered}", fontFamily = MonoFontFamily, fontSize = 9.sp, color = ChalkWhite)
            Text("Drive into Mill → Auto-loads log → Deliver to Timber Drop Depot!", fontFamily = MonoFontFamily, fontSize = 8.sp, color = SteelGrey)
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Box(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(4.dp))
                        .background(ChinookGold)
                        .clickable { onRunJobCommand("/apply lumbermill") }
                        .padding(horizontal = 8.dp, vertical = 5.dp)
                        .testTag("btn_apply_mill"),
                ) {
                    Text("/apply", fontFamily = MonoFontFamily, fontWeight = FontWeight.Bold, fontSize = 9.sp, color = AsphaltBlack)
                }
                Box(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(4.dp))
                        .background(if (ui.onLumberDuty) StampedeRed else PrairieEmerald)
                        .clickable { onRunJobCommand("/duty") }
                        .padding(horizontal = 8.dp, vertical = 5.dp)
                        .testTag("btn_duty_mill"),
                ) {
                    Text(if (ui.onLumberDuty) "OFF DUTY" else "/duty", fontFamily = MonoFontFamily, fontWeight = FontWeight.Bold, fontSize = 9.sp, color = AsphaltBlack)
                }
                Box(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(4.dp))
                        .background(BowCyan)
                        .clickable { onRouteMill() }
                        .padding(horizontal = 8.dp, vertical = 5.dp),
                ) {
                    Text("GPS ▶", fontFamily = MonoFontFamily, fontWeight = FontWeight.Bold, fontSize = 9.sp, color = AsphaltBlack)
                }
                Box(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(4.dp))
                        .background(SignalOrange)
                        .clickable { onQuickDeliver() }
                        .padding(horizontal = 8.dp, vertical = 5.dp)
                        .testTag("btn_quick_chop"),
                ) {
                    Text("CHOP +\$145", fontFamily = MonoFontFamily, fontWeight = FontWeight.Bold, fontSize = 9.sp, color = AsphaltBlack)
                }
            }
        }

        // Command input
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            OutlinedTextField(
                value = cmd,
                onValueChange = { cmd = it },
                singleLine = true,
                textStyle = androidx.compose.ui.text.TextStyle(fontFamily = MonoFontFamily, fontSize = 11.sp, color = ChalkWhite),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = PrairieEmerald,
                    unfocusedBorderColor = AsphaltBorder,
                    focusedContainerColor = AsphaltBlack,
                    unfocusedContainerColor = AsphaltBlack,
                ),
                modifier = Modifier.weight(1f),
            )
            Box(
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .height(48.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(PrairieEmerald)
                    .clickable { onRunJobCommand(cmd) }
                    .padding(horizontal = 12.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text("SEND", fontFamily = MonoFontFamily, fontWeight = FontWeight.Bold, fontSize = 10.sp, color = AsphaltBlack)
            }
        }

        // Job activity feed
        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .height(145.dp)
                .background(AsphaltBlack, RoundedCornerShape(6.dp))
                .border(1.dp, AsphaltBorder, RoundedCornerShape(6.dp))
                .padding(8.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            items(ui.jobLog) { line ->
                Text("• $line", fontFamily = MonoFontFamily, fontSize = 9.sp, color = SteelGrey)
            }
        }
    }
}

@Composable
fun CoverageAndTexturesTabContent(
    ui: GameUiState,
    onSetWaypoint: (Float, Float, String) -> Unit,
) {
    val cov = ui.coverage
    val undriven = ui.segments.filter { !it.isDriven }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        // Exact live coverage truth summary
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(AsphaltBlack, RoundedCornerShape(6.dp))
                .border(1.5.dp, ChinookGold, RoundedCornerShape(6.dp))
                .padding(8.dp),
            verticalArrangement = Arrangement.spacedBy(3.dp),
        ) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("🗺️ LIVE COVERAGE TRUTH", fontFamily = MonoFontFamily, fontWeight = FontWeight.Bold, fontSize = 11.sp, color = ChinookGold)
                Text("${cov.totalDriven}/${cov.totalSegments} (${cov.pctText})", fontFamily = MonoFontFamily, fontWeight = FontWeight.Bold, fontSize = 11.sp, color = ChalkWhite)
            }
            Text("Calgary: ${cov.calgaryDriven}/${cov.calgaryTotal} (SW ${cov.swDriven}/${cov.swTotal} • NW ${cov.nwDriven}/${cov.nwTotal} • NE ${cov.neDriven}/${cov.neTotal} • SE ${cov.seDriven}/${cov.seTotal})", fontFamily = MonoFontFamily, fontSize = 9.sp, color = ChalkWhite)
            Text("Canada Hwy: ${cov.canadaDriven}/${cov.canadaTotal} • GP→NS: ${cov.gpNsDriven}/${cov.gpNsTotal} legs • Atlanta 1017: ${cov.atlantaDriven}/${cov.atlantaTotal}", fontFamily = MonoFontFamily, fontSize = 9.sp, color = SteelGrey)
            Text("Spawn: Huntington Hills NW • Chicago 312 • Mount 770 • Coquihalla 1,244 m", fontFamily = MonoFontFamily, fontSize = 8.sp, color = BowCyan)
        }

        // Terrain Textures Status (standing texture rule: previews only until approved!)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(AsphaltPanel, RoundedCornerShape(6.dp))
                .border(1.dp, AsphaltBorder, RoundedCornerShape(6.dp))
                .padding(8.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text("🏔️ TERRAIN TEXTURES (AMBIENTCG PREVIEWS ONLY)", fontFamily = MonoFontFamily, fontWeight = FontWeight.Bold, fontSize = 9.sp, color = SignalOrange)
            Text("• peak-snow-preview.jpg (309 KB) — Rockies/Coquihalla snowline > 2,200 m", fontFamily = MonoFontFamily, fontSize = 8.sp, color = SteelGrey)
            Text("• ridge-green-preview.jpg (549 KB) — Foothills ridges (tileLengthM 800–2000m)", fontFamily = MonoFontFamily, fontSize = 8.sp, color = SteelGrey)
            Text("Awaiting ambientCG asset IDs + size approval before downloading external packs.", fontFamily = MonoFontFamily, fontSize = 8.sp, color = ChinookGold)
        }

        // Remaining Undriven Named Segments
        Text("REMAINING UNDRIVEN SEGMENTS (${undriven.size})", fontFamily = MonoFontFamily, fontWeight = FontWeight.Bold, fontSize = 9.sp, color = SteelGrey)
        LazyColumn(
            modifier = Modifier.fillMaxWidth().height(165.dp),
            verticalArrangement = Arrangement.spacedBy(5.dp),
        ) {
            if (undriven.isEmpty()) {
                item {
                    Text("🎉 601/601 — EVERY SEGMENT DRIVEN!", fontFamily = MonoFontFamily, fontWeight = FontWeight.Bold, fontSize = 11.sp, color = PrairieEmerald)
                }
            } else {
                items(undriven, key = { it.id }) { seg ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(4.dp))
                            .background(AsphaltElevated)
                            .clickable {
                                onSetWaypoint((seg.x1 + seg.x2) / 2f, (seg.y1 + seg.y2) / 2f, seg.name)
                            }
                            .padding(horizontal = 8.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(seg.name, fontFamily = MonoFontFamily, fontWeight = FontWeight.Bold, fontSize = 10.sp, color = ChinookGold)
                            Text("${seg.quadrant.label} • ${seg.kind}", fontFamily = MonoFontFamily, fontSize = 8.sp, color = SteelGrey)
                        }
                        Text("GPS ▶", fontFamily = MonoFontFamily, fontWeight = FontWeight.Bold, fontSize = 9.sp, color = BowCyan)
                    }
                }
            }
        }
    }
}
