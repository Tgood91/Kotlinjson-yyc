package com.example.data.catalog

import androidx.compose.ui.graphics.Color
import com.example.data.model.MarketCommodity
import com.example.data.model.ShopDef
import com.example.data.model.ShopItem
import com.example.data.model.WeaponFireMode
import com.example.data.model.WeaponModOption
import com.example.data.model.WeaponSpec
import com.example.ui.theme.BowCyan
import com.example.ui.theme.ChinookGold
import com.example.ui.theme.JdmPurple
import com.example.ui.theme.PrairieEmerald
import com.example.ui.theme.SignalOrange
import com.example.ui.theme.StampedeRed

/**
 * Weapons, Teflon Armour, Standalone Shops SDK (80% restock rule),
 * Food/Life rations, and Dynamic Economy commodities.
 *
 * Economy peg: 1 Silver = $1 in-game = $0.005 USDC reference peg.
 * Prices identical in both currencies. No hidden fees, no spread.
 */
object ShopWeaponCatalog {

    val SILVER_USDC_PEG = 0.005

    // Exact weapon card specs from project instructions
    val weapons: List<WeaponSpec> = listOf(
        WeaponSpec(
            id = "draco_762",
            name = "Mythical Black Draco",
            caliber = "7.62mm",
            baseMagSize = 32,
            damageHp = 15,
            damageVsTeflon = 10,
            fireMode = WeaponFireMode.FULL_AUTO,
            fireRateMs = 100L, // ~600 rpm
            priceSilver = 4800,
            shopName = "Tanaz Ammo",
            summary = "Mag 32 • -15 HP • -10 vs Teflon • Full-auto ~600 rpm",
        ),
        WeaponSpec(
            id = "carbine_223",
            name = ".223 Carbine",
            caliber = ".223",
            baseMagSize = 21,
            damageHp = 12,
            damageVsTeflon = 10,
            fireMode = WeaponFireMode.SEMI_BURST,
            fireRateMs = 175L,
            priceSilver = 3400,
            shopName = "Bushido Supply",
            summary = "Mag 21 • -12 HP • -10 vs Teflon • Semi/burst",
        ),
        WeaponSpec(
            id = "glizzy19",
            name = "Glizzy19",
            caliber = "9mm",
            baseMagSize = 18,
            damageHp = 10,
            damageVsTeflon = 8,
            fireMode = WeaponFireMode.SEMI,
            fireRateMs = 210L,
            priceSilver = 1600,
            shopName = "Glizzys Depot",
            summary = "Mag 18 • -10 HP • -8 vs Teflon",
        ),
    )

    val weaponMods: List<WeaponModOption> = listOf(
        // Optics
        WeaponModOption("optic_iron", "Optic", "Iron Sights", 0, adsDelta = 0f),
        WeaponModOption("optic_reddot", "Optic", "Red Dot", 280, recoilDelta = -0.05f, adsDelta = 0.08f),
        WeaponModOption("optic_holo", "Optic", "Holo Pro", 420, recoilDelta = -0.08f, adsDelta = 0.05f),
        WeaponModOption("optic_4x", "Optic", "4x Range", 640, recoilDelta = -0.12f, adsDelta = -0.04f),
        // Muzzles
        WeaponModOption("muzzle_stock", "Muzzle", "Standard", 0),
        WeaponModOption("muzzle_comp", "Muzzle", "Compensator", 320, recoilDelta = -0.12f),
        WeaponModOption("muzzle_flash", "Muzzle", "Flash Hider", 260, recoilDelta = -0.07f),
        WeaponModOption("muzzle_brake", "Muzzle", "Heavy Brake", 480, recoilDelta = -0.18f, adsDelta = -0.03f),
        // Magazines (note: keeps base card stats visible; ext adds spare capacity)
        WeaponModOption("mag_stock", "Mag", "Card Spec Mag", 0, magBonus = 0),
        WeaponModOption("mag_ext", "Mag", "Extended +6", 450, magBonus = 6, adsDelta = -0.03f),
        // Grips
        WeaponModOption("grip_stock", "Grip", "Stock", 0),
        WeaponModOption("grip_angled", "Grip", "Angled Grip", 240, adsDelta = 0.10f, recoilDelta = -0.06f),
        WeaponModOption("grip_vert", "Grip", "Vertical Grip", 300, recoilDelta = -0.14f),
        // Finishes / Skins
        WeaponModOption("finish_matte", "Finish", "Matte Black", 0, finishColor = Color(0xFF1F2937)),
        WeaponModOption("finish_stampede", "Finish", "Stampede Red", 350, finishColor = StampedeRed),
        WeaponModOption("finish_gold", "Finish", "Prairie Gold", 520, finishColor = ChinookGold),
        WeaponModOption("finish_chrome", "Finish", "Chinook Chrome", 440, finishColor = Color(0xFFCBD5E1)),
        WeaponModOption("finish_arctic", "Finish", "Coquihalla White", 380, finishColor = Color(0xFFF4F6F8)),
        WeaponModOption("finish_bayside", "Finish", "Bayside R34 Blue", 600, finishColor = Color(0xFF1F66D1)),
        WeaponModOption("finish_neon_jdm", "Finish", "Midnight Purple", 680, finishColor = JdmPurple),
        WeaponModOption("finish_emerald", "Finish", "Hollow Creek Jade", 460, finishColor = PrairieEmerald),
    )

    data class GearUpgradeDef(
        val id: String,
        val emoji: String,
        val name: String,
        val description: String,
        val maxTier: Int,
        val baseCostSilver: Int,
        val costStepSilver: Int,
        val bonusLabel: String,
    )

    val gearUpgrades: List<GearUpgradeDef> = listOf(
        GearUpgradeDef(
            id = "upgrade_teflon",
            emoji = "🛡️",
            name = "Teflon Armour Weave",
            description = "Boosts armor plate capacity & durability. Reduces damage, never deletes it.",
            maxTier = 3,
            baseCostSilver = 900,
            costStepSilver = 650,
            bonusLabel = "+15 max plate integrity / tier",
        ),
        GearUpgradeDef(
            id = "upgrade_recoil",
            emoji = "🎯",
            name = "Recoil Harness",
            description = "Tightens ADS & hip-fire muzzle climb across all weapons.",
            maxTier = 3,
            baseCostSilver = 650,
            costStepSilver = 480,
            bonusLabel = "-10% recoil kick / tier",
        ),
        GearUpgradeDef(
            id = "upgrade_fastmag",
            emoji = "🔄",
            name = "Fast-Mag Rig",
            description = "Expands reserve ammo pouches carried on foot.",
            maxTier = 3,
            baseCostSilver = 520,
            costStepSilver = 420,
            bonusLabel = "+24 reserve ammo / tier",
        ),
        GearUpgradeDef(
            id = "upgrade_stamina",
            emoji = "⚡",
            name = "Chinook Runner Kit",
            description = "Cuts sprint stamina drain and keeps you moving between shops & range.",
            maxTier = 3,
            baseCostSilver = 480,
            costStepSilver = 360,
            bonusLabel = "-15% energy drain / tier",
        ),
    )

    val shops: List<ShopDef> = listOf(
        ShopDef("tanaz_ammo", "Tanaz Ammo", "🎯", "7.62 / .223 / 9mm rounds • 80% restock", -180f, -400f, StampedeRed),
        ShopDef("bushido_supply", "Bushido Supply", "⚔️", "Tactical optics, grips & range kits • 80% restock", 320f, -120f, JdmPurple),
        ShopDef("glizzys_depot", "Glizzys Depot", "📦", "Street depot, Glizzy19 mags & quick gear • 80% restock", 580f, 340f, SignalOrange),
        ShopDef("tanaz_tummy", "Tanaz-tummy Express", "🍔", "Hot Calgary eats, energy & rations • 80% restock", -260f, 220f, ChinookGold),
        ShopDef("calgary_arms", "Calgary Arms", "🛡️", "Teflon Armour — 2,400 Silver bank", -480f, 520f, BowCyan),
        ShopDef("underground_broker", "Underground Broker", "🕶️", "Teflon Armour — 2,200 cash", 960f, 680f, PrairieEmerald),
    )

    fun defaultShopItems(): List<ShopItem> = listOf(
        // Tanaz Ammo
        ShopItem("ammo_762_pack", "tanaz_ammo", "7.62mm Crate (64 rds)", "📦", "Fits Mythical Black Draco", 180, "EITHER", 15, 15, "AMMO", ammoGrant = 64),
        ShopItem("ammo_223_pack", "tanaz_ammo", ".223 Box (42 rds)", "📦", "Fits .223 Carbine", 140, "EITHER", 15, 15, "AMMO", ammoGrant = 42),
        ShopItem("ammo_9mm_pack", "tanaz_ammo", "9mm Pack (36 rds)", "📦", "Fits Glizzy19", 95, "EITHER", 20, 20, "AMMO", ammoGrant = 36),
        // Bushido Supply
        ShopItem("bushido_kit", "bushido_supply", "Range Maintenance Kit", "🛠️", "Restores 35 HP & 40 Energy", 240, "EITHER", 10, 10, "GEAR", hpRestore = 35f, energyRestore = 40f),
        ShopItem("bushido_plate", "bushido_supply", "Armor Patch Strip", "🩹", "Tops off +35 Teflon integrity", 420, "EITHER", 10, 10, "ARMOR", armorGrant = 35f),
        ShopItem("bushido_optic_pack", "bushido_supply", "Optic Calibration Case", "🔭", "Reserve +50 universal ammo", 210, "EITHER", 10, 10, "AMMO", ammoGrant = 50),
        // Glizzys Depot
        ShopItem("glizzy_mag_bundle", "glizzys_depot", "Glizzy19 Twin Mag", "🔋", "+36 reserve 9mm rounds", 110, "EITHER", 12, 12, "AMMO", ammoGrant = 36),
        ShopItem("glizzy_hot_dog", "glizzys_depot", "Chinook Glizzy Dog", "🌭", "+42 Hunger, +20 Energy", 28, "EITHER", 20, 20, "FOOD", hungerRestore = 42f, energyRestore = 20f, hpRestore = 8f),
        ShopItem("glizzy_toolkit", "glizzys_depot", "Garage Drift Tire Pack", "🛞", "Full stamina boost (+50)", 160, "EITHER", 10, 10, "GEAR", energyRestore = 50f),
        // Tanaz-tummy Express
        ShopItem("food_smash", "tanaz_tummy", "Stampede Smash Burger", "🍔", "+55 Hunger, +25 HP, +15 Energy", 45, "EITHER", 20, 20, "FOOD", hungerRestore = 55f, hpRestore = 25f, energyRestore = 15f),
        ShopItem("food_poutine", "tanaz_tummy", "Prairie Poutine Bowl", "🍟", "+48 Hunger, +22 Energy, +12 HP", 38, "EITHER", 20, 20, "FOOD", hungerRestore = 48f, energyRestore = 22f, hpRestore = 12f),
        ShopItem("food_espresso", "tanaz_tummy", "Rocky Mtn Double-Double", "☕", "+60 Energy, +10 Hunger", 22, "EITHER", 25, 25, "FOOD", energyRestore = 60f, hungerRestore = 10f),
        ShopItem("food_bannock", "tanaz_tummy", "Maple Bannock Box", "🥞", "+40 Hunger, +30 Energy", 30, "EITHER", 15, 15, "FOOD", hungerRestore = 40f, energyRestore = 30f),
        ShopItem("food_jerky", "tanaz_tummy", "Bison Jerky Ration", "🥩", "+35 Hunger, +35 HP (trail pack)", 55, "EITHER", 15, 15, "FOOD", hungerRestore = 35f, hpRestore = 35f),
        // Calgary Arms — Official Teflon Armour (2,400 Silver bank)
        ShopItem("teflon_bank", "calgary_arms", "Teflon Armour (Official)", "🛡️", "Reduces damage, never deletes it • Bank", 2400, "BANK", 5, 5, "ARMOR", armorGrant = 100f),
        // Underground Broker — Street Teflon Armour (2,200 cash)
        ShopItem("teflon_cash", "underground_broker", "Teflon Armour (Street)", "🦺", "Reduces damage, never deletes it • Cash", 2200, "CASH", 5, 5, "ARMOR", armorGrant = 100f),
    )

    fun defaultMarketCommodities(): List<MarketCommodity> = listOf(
        MarketCommodity("lumber", "Mount 770 Softwood", "🪵", 145, 145, 145, 0, listOf(138, 141, 144, 140, 145), "Timber"),
        MarketCommodity("fuel91", "91 Octane Fuel Crate", "⛽", 120, 124, 118, 2, listOf(115, 118, 120, 118, 124), "Energy"),
        MarketCommodity("scrap", "JDM Alloy Scrap", "⚙️", 210, 205, 214, 1, listOf(220, 216, 214, 210, 205), "Auto"),
        MarketCommodity("grain", "Prairie Grain Sack", "🌾", 85, 88, 84, 3, listOf(80, 82, 85, 84, 88), "Agri"),
        MarketCommodity("merch", "Stampede City Crate", "🤠", 160, 172, 165, 0, listOf(155, 158, 162, 165, 172), "Retail"),
        MarketCommodity("kevlar", "Tactical Weave Roll", "🧵", 340, 328, 344, 0, listOf(355, 348, 342, 344, 328), "Supply"),
    )
}
