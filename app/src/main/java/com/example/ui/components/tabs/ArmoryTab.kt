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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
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
import com.example.data.catalog.ShopWeaponCatalog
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
import com.example.ui.theme.StampedeRed
import com.example.ui.theme.SteelGrey

@Composable
fun ArmoryTabContent(
    ui: GameUiState,
    onEquipWeapon: (String) -> Unit,
    onInstallMod: (String, String) -> Unit,
    onGoRange: () -> Unit,
    onOpenWorkbench: () -> Unit,
) {
    val activeWeapon = ShopWeaponCatalog.weapons.firstOrNull { it.id == ui.equippedWeaponId } ?: ShopWeaponCatalog.weapons.first()
    val loadout = ui.weaponLoadouts[activeWeapon.id]

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .height(315.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        // Weapon Cards (Exact Source of Truth!)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            for (w in ShopWeaponCatalog.weapons) {
                val selected = w.id == ui.equippedWeaponId
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(6.dp))
                        .background(if (selected) AsphaltElevated else AsphaltPanel)
                        .border(1.5.dp, if (selected) StampedeRed else AsphaltBorder, RoundedCornerShape(6.dp))
                        .clickable { onEquipWeapon(w.id) }
                        .padding(7.dp)
                        .testTag("weapon_card_${w.id}"),
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    Text(w.name, fontFamily = MonoFontFamily, fontWeight = FontWeight.Bold, fontSize = 9.sp, color = ChalkWhite, maxLines = 2)
                    Text(w.caliber, fontFamily = MonoFontFamily, fontSize = 9.sp, color = ChinookGold)
                    Text("Mag ${w.baseMagSize}", fontFamily = MonoFontFamily, fontSize = 8.sp, color = SteelGrey)
                    Text("-${w.damageHp} HP / -${w.damageVsTeflon} Tef", fontFamily = MonoFontFamily, fontSize = 8.sp, color = BowCyan)
                }
            }
        }

        // Active Weapon Truth Card + Teflon Armour Rule
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(AsphaltBlack, RoundedCornerShape(6.dp))
                .border(1.dp, ChinookGold, RoundedCornerShape(6.dp))
                .padding(8.dp),
            verticalArrangement = Arrangement.spacedBy(3.dp),
        ) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("${activeWeapon.name} (${activeWeapon.caliber})", fontFamily = MonoFontFamily, fontWeight = FontWeight.Bold, fontSize = 11.sp, color = ChinookGold)
                Text(activeWeapon.fireMode.label, fontFamily = MonoFontFamily, fontSize = 9.sp, color = StampedeRed)
            }
            Text(activeWeapon.summary, fontFamily = MonoFontFamily, fontSize = 9.sp, color = ChalkWhite)
            Text(
                text = "🛡️ Teflon Armour: Calgary Arms 2,400 Silver bank / Broker 2,200 cash. Reduces damage, never deletes it.",
                fontFamily = MonoFontFamily,
                fontSize = 8.sp,
                color = BowCyan,
            )
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Box(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(4.dp))
                        .background(ChinookGold)
                        .clickable { onOpenWorkbench() }
                        .padding(horizontal = 10.dp, vertical = 5.dp)
                        .testTag("open_workbench_from_armory"),
                ) {
                    Text("🔧 OPEN WORKBENCH", fontFamily = MonoFontFamily, fontWeight = FontWeight.Bold, fontSize = 9.sp, color = AsphaltBlack)
                }
                Box(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(4.dp))
                        .background(PrairieEmerald)
                        .clickable { onGoRange() }
                        .padding(horizontal = 10.dp, vertical = 5.dp)
                        .testTag("goto_range_button"),
                ) {
                    Text("🎯 RANGE GPS", fontFamily = MonoFontFamily, fontWeight = FontWeight.Bold, fontSize = 9.sp, color = AsphaltBlack)
                }
            }
        }

        // Customizer Slots
        val slots = listOf("Optic", "Muzzle", "Mag", "Grip", "Finish")
        for (slot in slots) {
            val options = ShopWeaponCatalog.weaponMods.filter { it.slot == slot }
            val currentId = when (slot) {
                "Optic" -> loadout?.opticId
                "Muzzle" -> loadout?.muzzleId
                "Mag" -> loadout?.magId
                "Grip" -> loadout?.gripId
                else -> loadout?.finishId
            }
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("$slot Attachment", fontFamily = MonoFontFamily, fontWeight = FontWeight.Bold, fontSize = 9.sp, color = SteelGrey)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    for (opt in options) {
                        val equipped = opt.id == currentId
                        Row(
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(4.dp))
                                .background(if (equipped) StampedeRed else AsphaltElevated)
                                .border(1.dp, if (equipped) ChalkWhite else AsphaltBorder, RoundedCornerShape(4.dp))
                                .clickable { onInstallMod(activeWeapon.id, opt.id) }
                                .padding(horizontal = 8.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            if (opt.finishColor != null) {
                                Box(
                                    modifier = Modifier
                                        .height(10.dp)
                                        .fillMaxWidth(0f)
                                        .padding(end = 2.dp)
                                        .background(opt.finishColor, RoundedCornerShape(2.dp))
                                        .border(1.dp, Color.White, RoundedCornerShape(2.dp))
                                        .padding(horizontal = 5.dp),
                                )
                            }
                            Text(
                                text = if (equipped) "✓ ${opt.label}" else if (opt.priceSilver == 0) opt.label else "${opt.label} (\$${opt.priceSilver})",
                                fontFamily = MonoFontFamily,
                                fontSize = 9.sp,
                                color = ChalkWhite,
                            )
                        }
                    }
                }
            }
        }
    }
}
