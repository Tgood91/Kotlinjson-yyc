package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.catalog.ShopWeaponCatalog
import com.example.data.model.WeaponLoadout
import com.example.data.model.WeaponSpec
import com.example.ui.GameUiState
import com.example.ui.theme.AsphaltBlack
import com.example.ui.theme.AsphaltBorder
import com.example.ui.theme.AsphaltElevated
import com.example.ui.theme.AsphaltPanel
import com.example.ui.theme.BowCyan
import com.example.ui.theme.ChalkWhite
import com.example.ui.theme.ChinookGold
import com.example.ui.theme.DisplayFontFamily
import com.example.ui.theme.JdmPurple
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.PrairieEmerald
import com.example.ui.theme.SignalOrange
import com.example.ui.theme.StampedeRed
import com.example.ui.theme.SteelGrey

private enum class WorkbenchTab(val label: String, val emoji: String) {
    ATTACHMENTS("Parts", "🔧"),
    SKINS("Skins", "🎨"),
    GEAR("Gear", "🛡️"),
}

@Composable
fun WeaponWorkbenchScreen(
    visible: Boolean,
    ui: GameUiState,
    onClose: () -> Unit,
    onEquipWeapon: (String) -> Unit,
    onInstallOrBuyMod: (String, String) -> Unit,
    onUpgradeGear: (String) -> Unit,
    onTestAtRange: () -> Unit,
) {
    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(),
        exit = fadeOut(),
    ) {
        var activeTab by remember { mutableStateOf(WorkbenchTab.ATTACHMENTS) }
        val activeWeapon = ShopWeaponCatalog.weapons.firstOrNull { it.id == ui.equippedWeaponId }
            ?: ShopWeaponCatalog.weapons.first()
        val loadout = ui.weaponLoadouts[activeWeapon.id] ?: WeaponLoadout(activeWeapon.id, true)

        val optic = ShopWeaponCatalog.weaponMods.firstOrNull { it.id == loadout.opticId }
        val muzzle = ShopWeaponCatalog.weaponMods.firstOrNull { it.id == loadout.muzzleId }
        val mag = ShopWeaponCatalog.weaponMods.firstOrNull { it.id == loadout.magId }
        val grip = ShopWeaponCatalog.weaponMods.firstOrNull { it.id == loadout.gripId }
        val finish = ShopWeaponCatalog.weaponMods.firstOrNull { it.id == loadout.finishId }

        val recoilTier = ui.gearUpgradeTiers["upgrade_recoil"] ?: 0
        val magSize = activeWeapon.baseMagSize + (mag?.magBonus ?: 0)
        val recoilControlPct = (
            58f - (((optic?.recoilDelta ?: 0f) + (muzzle?.recoilDelta ?: 0f) + (grip?.recoilDelta ?: 0f)) * 100f) + recoilTier * 10f
            ).coerceIn(30f, 100f)
        val adsSpeedPct = (
            65f + (((optic?.adsDelta ?: 0f) + (muzzle?.adsDelta ?: 0f) + (mag?.adsDelta ?: 0f) + (grip?.adsDelta ?: 0f)) * 100f)
            ).coerceIn(35f, 100f)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(AsphaltBlack)
                .windowInsetsPadding(WindowInsets.statusBars)
                .windowInsetsPadding(WindowInsets.navigationBars)
                .padding(horizontal = 12.dp, vertical = 10.dp)
                .testTag("weapon_workbench_screen"),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            // Top Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column {
                    Text(
                        text = "WEAPON WORKBENCH",
                        fontFamily = DisplayFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 26.sp,
                        letterSpacing = 1.sp,
                        color = ChalkWhite,
                    )
                    Text(
                        text = "🏦 \$${ui.bankSilver} Silver • ⏱️ ${ui.epoch.shortLabel} (${ui.epoch.countdownText})",
                        fontFamily = MonoFontFamily,
                        fontSize = 10.sp,
                        color = ChinookGold,
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Box(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(6.dp))
                            .background(PrairieEmerald)
                            .clickable { onTestAtRange() }
                            .padding(horizontal = 10.dp, vertical = 8.dp)
                            .testTag("workbench_test_range_btn"),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text("🎯 RANGE", fontFamily = MonoFontFamily, fontWeight = FontWeight.Bold, fontSize = 10.sp, color = AsphaltBlack)
                    }
                    Box(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(6.dp))
                            .background(StampedeRed)
                            .clickable { onClose() }
                            .padding(horizontal = 12.dp, vertical = 8.dp)
                            .testTag("workbench_close_btn"),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text("✕ EXIT", fontFamily = MonoFontFamily, fontWeight = FontWeight.Bold, fontSize = 10.sp, color = ChalkWhite)
                    }
                }
            }

            // Weapon Selector Strip
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                for (w in ShopWeaponCatalog.weapons) {
                    val selected = w.id == activeWeapon.id
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(6.dp))
                            .background(if (selected) AsphaltElevated else AsphaltPanel)
                            .border(1.5.dp, if (selected) ChinookGold else AsphaltBorder, RoundedCornerShape(6.dp))
                            .clickable { onEquipWeapon(w.id) }
                            .padding(horizontal = 8.dp, vertical = 6.dp)
                            .testTag("wb_weapon_${w.id}"),
                    ) {
                        Text(w.name, fontFamily = MonoFontFamily, fontWeight = FontWeight.Bold, fontSize = 9.sp, color = ChalkWhite, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text("${w.caliber} • Mag ${w.baseMagSize}", fontFamily = MonoFontFamily, fontSize = 8.sp, color = if (selected) ChinookGold else SteelGrey)
                    }
                }
            }

            // Live Blueprint Preview Canvas
            WeaponBlueprintPreview(
                weapon = activeWeapon,
                loadout = loadout,
                finishColor = finish?.finishColor ?: Color(0xFF1F2937),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(148.dp),
            )

            // Exact Source-of-Truth Card + Live Effective Stat Bars
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(AsphaltPanel, RoundedCornerShape(8.dp))
                    .border(1.dp, AsphaltBorder, RoundedCornerShape(8.dp))
                    .padding(10.dp),
                verticalArrangement = Arrangement.spacedBy(5.dp),
            ) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("${activeWeapon.name} (${activeWeapon.caliber})", fontFamily = MonoFontFamily, fontWeight = FontWeight.Bold, fontSize = 11.sp, color = ChinookGold)
                    Text(activeWeapon.fireMode.label, fontFamily = MonoFontFamily, fontSize = 9.sp, color = StampedeRed)
                }
                Text(
                    text = "CARD: Mag ${activeWeapon.baseMagSize} • -${activeWeapon.damageHp} HP • -${activeWeapon.damageVsTeflon} vs Teflon  |  Armour reduces dmg, never deletes it.",
                    fontFamily = MonoFontFamily,
                    fontSize = 8.sp,
                    color = BowCyan,
                )
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    StatBar("DMG HP", activeWeapon.damageHp / 20f, "-${activeWeapon.damageHp}", StampedeRed, Modifier.weight(1f))
                    StatBar("VS TEFLON", activeWeapon.damageVsTeflon / 20f, "-${activeWeapon.damageVsTeflon}", BowCyan, Modifier.weight(1f))
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    StatBar("CONTROL", recoilControlPct / 100f, "${recoilControlPct.toInt()}%", PrairieEmerald, Modifier.weight(1f))
                    StatBar("ADS SPD", adsSpeedPct / 100f, "${adsSpeedPct.toInt()}%", ChinookGold, Modifier.weight(1f))
                    StatBar("MAG", (magSize / 40f).coerceIn(0f, 1f), "$magSize", JdmPurple, Modifier.weight(0.8f))
                }
            }

            // Workbench Section Tabs
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                for (tab in WorkbenchTab.entries) {
                    val active = tab == activeTab
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(6.dp))
                            .background(if (active) StampedeRed else AsphaltElevated)
                            .border(1.dp, if (active) ChalkWhite else AsphaltBorder, RoundedCornerShape(6.dp))
                            .clickable { activeTab = tab }
                            .padding(vertical = 8.dp)
                            .testTag("wb_tab_${tab.name.lowercase()}"),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text("${tab.emoji} ${tab.label}", fontFamily = MonoFontFamily, fontWeight = FontWeight.Bold, fontSize = 10.sp, color = ChalkWhite)
                    }
                }
            }

            // Active Workbench Customization List
            LazyColumn(
                modifier = Modifier.fillMaxWidth().weight(1f),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                when (activeTab) {
                    WorkbenchTab.ATTACHMENTS -> {
                        val slots = listOf("Optic", "Muzzle", "Mag", "Grip")
                        for (slot in slots) {
                            item(key = "hdr_$slot") {
                                Text(
                                    text = "$slot SLOT",
                                    fontFamily = MonoFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 9.sp,
                                    color = SteelGrey,
                                    modifier = Modifier.padding(top = 4.dp),
                                )
                            }
                            val opts = ShopWeaponCatalog.weaponMods.filter { it.slot == slot }
                            items(opts, key = { "${slot}_${it.id}" }) { opt ->
                                val equipped = when (slot) {
                                    "Optic" -> loadout.opticId == opt.id
                                    "Muzzle" -> loadout.muzzleId == opt.id
                                    "Mag" -> loadout.magId == opt.id
                                    else -> loadout.gripId == opt.id
                                }
                                val owned = opt.priceSilver == 0 || "${activeWeapon.id}:${opt.id}" in ui.ownedWeaponMods
                                val bonusText = buildString {
                                    if (opt.magBonus > 0) append("+${opt.magBonus} mag ")
                                    if (opt.recoilDelta < 0f) append("${(opt.recoilDelta * 100).toInt()}% recoil ")
                                    if (opt.adsDelta > 0f) append("+${(opt.adsDelta * 100).toInt()}% ADS ")
                                    if (opt.adsDelta < 0f) append("${(opt.adsDelta * 100).toInt()}% ADS ")
                                }.ifBlank { "Standard factory spec" }

                                WorkbenchOptionRow(
                                    title = opt.label,
                                    subtitle = bonusText.trim(),
                                    swatch = null,
                                    equipped = equipped,
                                    owned = owned,
                                    priceSilver = opt.priceSilver,
                                    onAction = { onInstallOrBuyMod(activeWeapon.id, opt.id) },
                                    tag = "wb_mod_${opt.id}",
                                )
                            }
                        }
                    }

                    WorkbenchTab.SKINS -> {
                        val skins = ShopWeaponCatalog.weaponMods.filter { it.slot == "Finish" }
                        items(skins, key = { it.id }) { skin ->
                            val equipped = loadout.finishId == skin.id
                            val owned = skin.priceSilver == 0 || "${activeWeapon.id}:${skin.id}" in ui.ownedWeaponMods
                            WorkbenchOptionRow(
                                title = skin.label,
                                subtitle = "Custom receiver & furniture finish • Reflected live in FPS",
                                swatch = skin.finishColor,
                                equipped = equipped,
                                owned = owned,
                                priceSilver = skin.priceSilver,
                                onAction = { onInstallOrBuyMod(activeWeapon.id, skin.id) },
                                tag = "wb_skin_${skin.id}",
                            )
                        }
                    }

                    WorkbenchTab.GEAR -> {
                        items(ShopWeaponCatalog.gearUpgrades, key = { it.id }) { up ->
                            val tier = ui.gearUpgradeTiers[up.id] ?: 0
                            val maxed = tier >= up.maxTier
                            val nextCost = up.baseCostSilver + tier * up.costStepSilver
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(AsphaltPanel, RoundedCornerShape(6.dp))
                                    .border(1.dp, if (maxed) PrairieEmerald else AsphaltBorder, RoundedCornerShape(6.dp))
                                    .padding(10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Column(modifier = Modifier.weight(1f).padding(end = 8.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                    Text("${up.emoji} ${up.name} (T$tier/${up.maxTier})", fontFamily = MonoFontFamily, fontWeight = FontWeight.Bold, fontSize = 11.sp, color = ChalkWhite)
                                    Text(up.description, fontFamily = MonoFontFamily, fontSize = 8.sp, color = SteelGrey)
                                    Text(up.bonusLabel, fontFamily = MonoFontFamily, fontSize = 8.sp, color = BowCyan)
                                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                        for (t in 1..up.maxTier) {
                                            Box(
                                                modifier = Modifier
                                                    .width(26.dp)
                                                    .height(5.dp)
                                                    .background(if (t <= tier) ChinookGold else AsphaltElevated, RoundedCornerShape(2.dp)),
                                            )
                                        }
                                    }
                                }
                                Box(
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .clip(RoundedCornerShape(5.dp))
                                        .background(if (maxed) AsphaltElevated else PrairieEmerald)
                                        .clickable(enabled = !maxed) { onUpgradeGear(up.id) }
                                        .padding(horizontal = 10.dp, vertical = 7.dp)
                                        .testTag("wb_upgrade_${up.id}"),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Text(
                                        text = if (maxed) "MAXED" else "UP \$$nextCost",
                                        fontFamily = MonoFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 9.sp,
                                        color = if (maxed) PrairieEmerald else AsphaltBlack,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun WorkbenchOptionRow(
    title: String,
    subtitle: String,
    swatch: Color?,
    equipped: Boolean,
    owned: Boolean,
    priceSilver: Int,
    onAction: () -> Unit,
    tag: String,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(if (equipped) AsphaltElevated else AsphaltPanel, RoundedCornerShape(6.dp))
            .border(1.dp, if (equipped) StampedeRed else AsphaltBorder, RoundedCornerShape(6.dp))
            .padding(horizontal = 10.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(
            modifier = Modifier.weight(1f).padding(end = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            if (swatch != null) {
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .background(swatch, RoundedCornerShape(5.dp))
                        .border(1.5.dp, ChalkWhite, RoundedCornerShape(5.dp)),
                )
            }
            Column {
                Text(title, fontFamily = MonoFontFamily, fontWeight = FontWeight.Bold, fontSize = 10.sp, color = ChalkWhite)
                Text(subtitle, fontFamily = MonoFontFamily, fontSize = 8.sp, color = SteelGrey)
            }
        }
        Box(
            modifier = Modifier
                .minimumInteractiveComponentSize()
                .clip(RoundedCornerShape(5.dp))
                .background(
                    when {
                        equipped -> StampedeRed
                        owned -> BowCyan
                        else -> ChinookGold
                    }
                )
                .clickable(enabled = !equipped) { onAction() }
                .padding(horizontal = 10.dp, vertical = 6.dp)
                .testTag(tag),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = when {
                    equipped -> "EQUIPPED"
                    owned -> "EQUIP"
                    else -> "BUY \$$priceSilver"
                },
                fontFamily = MonoFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 9.sp,
                color = if (equipped) ChalkWhite else AsphaltBlack,
            )
        }
    }
}

@Composable
private fun StatBar(label: String, frac: Float, valueText: String, color: Color, modifier: Modifier = Modifier) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(label, fontFamily = MonoFontFamily, fontSize = 7.sp, color = SteelGrey)
            Text(valueText, fontFamily = MonoFontFamily, fontWeight = FontWeight.Bold, fontSize = 8.sp, color = color)
        }
        LinearProgressIndicator(
            progress = { frac.coerceIn(0f, 1f) },
            color = color,
            trackColor = AsphaltElevated,
            modifier = Modifier.fillMaxWidth().height(5.dp).clip(RoundedCornerShape(2.dp)),
        )
    }
}

@Composable
private fun WeaponBlueprintPreview(
    weapon: WeaponSpec,
    loadout: WeaponLoadout,
    finishColor: Color,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(Color(0xFF141B26))
            .border(1.5.dp, BowCyan, RoundedCornerShape(8.dp)),
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            // Crisp blueprint grid lines (flat, no gradients)
            val step = 28f
            var gx = 0f
            while (gx < w) {
                drawLine(Color(0xFF1F2A3A), Offset(gx, 0f), Offset(gx, h), strokeWidth = 1f)
                gx += step
            }
            var gy = 0f
            while (gy < h) {
                drawLine(Color(0xFF1F2A3A), Offset(0f, gy), Offset(w, gy), strokeWidth = 1f)
                gy += step
            }

            val cx = w * 0.5f
            val cy = h * 0.52f
            val isPistol = weapon.id == "glizzy19"
            val isDraco = weapon.id == "draco_762"

            val bodyLen = if (isPistol) w * 0.30f else w * 0.44f
            val bodyH = if (isPistol) 30f else 36f
            val left = cx - bodyLen * 0.52f

            // Stock / Brace (rifles)
            if (!isPistol && !isDraco) {
                drawRoundRect(
                    color = Color(0xFF334155),
                    topLeft = Offset(left - 58f, cy - 10f),
                    size = Size(60f, 24f),
                    cornerRadius = CornerRadius(4f, 4f),
                )
            }

            // Receiver body colored by live finish/skin!
            drawRoundRect(
                color = finishColor,
                topLeft = Offset(left, cy - bodyH / 2f),
                size = Size(bodyLen, bodyH),
                cornerRadius = CornerRadius(6f, 6f),
            )
            drawRoundRect(
                color = ChalkWhite.copy(alpha = 0.35f),
                topLeft = Offset(left, cy - bodyH / 2f),
                size = Size(bodyLen, bodyH),
                cornerRadius = CornerRadius(6f, 6f),
                style = Stroke(width = 2f),
            )

            // Barrel + Handguard
            val barrelLen = if (isPistol) 42f else if (isDraco) 78f else 112f
            val barrelStart = left + bodyLen
            drawRect(
                color = Color(0xFF475569),
                topLeft = Offset(barrelStart, cy - 7f),
                size = Size(barrelLen, 14f),
            )
            if (isDraco) {
                drawRect(
                    color = Color(0xFF92400E),
                    topLeft = Offset(barrelStart - 16f, cy - 12f),
                    size = Size(52f, 24f),
                )
            }

            // Muzzle Attachment
            when (loadout.muzzleId) {
                "muzzle_comp" -> drawRect(ChinookGold, Offset(barrelStart + barrelLen - 4f, cy - 10f), Size(22f, 20f))
                "muzzle_flash" -> drawRect(Color(0xFFCBD5E1), Offset(barrelStart + barrelLen - 2f, cy - 9f), Size(28f, 18f))
                "muzzle_brake" -> drawRect(SignalOrange, Offset(barrelStart + barrelLen - 4f, cy - 12f), Size(30f, 24f))
            }

            // Pistol Grip
            drawRoundRect(
                color = Color(0xFF1F2937),
                topLeft = Offset(left + bodyLen * 0.14f, cy + bodyH * 0.35f),
                size = Size(24f, 44f),
                cornerRadius = CornerRadius(4f, 4f),
            )

            // Magazine (Extended +6 is visibly longer!)
            val magH = if (loadout.magId == "mag_ext") 64f else 42f
            val magX = if (isPistol) left + bodyLen * 0.18f else left + bodyLen * 0.56f
            drawRoundRect(
                color = if (loadout.magId == "mag_ext") ChinookGold else Color(0xFF334155),
                topLeft = Offset(magX, cy + bodyH * 0.35f),
                size = Size(20f, magH),
                cornerRadius = CornerRadius(3f, 3f),
            )

            // Underbarrel Grip
            if (!isPistol) {
                when (loadout.gripId) {
                    "grip_angled" -> drawRect(BowCyan, Offset(barrelStart - 8f, cy + bodyH * 0.42f), Size(34f, 14f))
                    "grip_vert" -> drawRect(BowCyan, Offset(barrelStart + 4f, cy + bodyH * 0.42f), Size(14f, 34f))
                }
            }

            // Optic Sight mounted on top rail!
            when (loadout.opticId) {
                "optic_reddot" -> {
                    drawRect(Color(0xFF1E293B), Offset(cx - 18f, cy - bodyH / 2f - 18f), Size(32f, 18f))
                    drawCircle(StampedeRed, radius = 3.5f, center = Offset(cx - 2f, cy - bodyH / 2f - 10f))
                }
                "optic_holo" -> {
                    drawRect(Color(0xFF0F172A), Offset(cx - 24f, cy - bodyH / 2f - 24f), Size(44f, 24f))
                    drawCircle(ChinookGold, radius = 6f, center = Offset(cx - 2f, cy - bodyH / 2f - 12f), style = Stroke(width = 2f))
                }
                "optic_4x" -> {
                    drawRoundRect(Color(0xFF1E293B), Offset(cx - 42f, cy - bodyH / 2f - 24f), Size(82f, 22f), CornerRadius(6f, 6f))
                    drawRect(BowCyan, Offset(cx + 34f, cy - bodyH / 2f - 22f), Size(6f, 18f))
                }
            }
        }
        Spacer(modifier = Modifier.height(0.dp))
        Text(
            text = "BLUEPRINT PREVIEW • ${weapon.caliber.uppercase()}",
            fontFamily = MonoFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 8.sp,
            color = BowCyan,
            modifier = Modifier.align(Alignment.TopStart).padding(8.dp),
        )
        Text(
            text = if (loadout.opticId == "optic_iron") "IRON" else loadout.opticId.removePrefix("optic_").uppercase(),
            fontFamily = MonoFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 8.sp,
            color = ChinookGold,
            modifier = Modifier.align(Alignment.TopEnd).padding(8.dp),
        )
    }
}
