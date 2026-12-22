package com.example.data.model

import androidx.compose.ui.graphics.Color

enum class Quadrant(val label: String) {
    NW("NW"),
    NE("NE"),
    SW("SW"),
    SE("SE"),
    DT("DOWNTOWN"),
    HWY("HWY 1 / COQUIHALLA"),
    MTN("MOUNT 770"),
    ATL("ATLANTA 1017"),
    CHI("CHICAGO 312"),
}

enum class VehicleBodyType {
    COMPACT,
    SEDAN,
    COUPE_JDM,
    SPORTS,
    SUPER,
    MUSCLE,
    SUV,
    PICKUP,
    VAN,
    MOTORCYCLE,
    EMERGENCY,
    SEMI,
    PLANE,
    BUS,
    TOW,
}

data class VehicleSpec(
    val modelName: String,
    val displayName: String,
    val vehicleClass: String,
    val speedMs: Float,
    val accelRate: Float,
    val brakeRate: Float,
    val handlingGrip: Float,
    val driftFactor: Float,
    val massKg: Float,
    val priceSilver: Int,
    val jobLocked: Boolean = false,
    val isJdm: Boolean = false,
    val isAddon: Boolean = false,
    val bodyType: VehicleBodyType,
    val primaryColor: Color,
    val accentColor: Color,
    val note: String = "",
)

enum class WeaponFireMode(val label: String) {
    FULL_AUTO("Full-Auto ~600 RPM"),
    SEMI_BURST("Semi / Burst"),
    SEMI("Semi-Auto"),
}

data class WeaponSpec(
    val id: String,
    val name: String,
    val caliber: String,
    val baseMagSize: Int,
    val damageHp: Int,
    val damageVsTeflon: Int,
    val fireMode: WeaponFireMode,
    val fireRateMs: Long,
    val priceSilver: Int,
    val shopName: String,
    val summary: String,
)

data class WeaponModOption(
    val id: String,
    val slot: String,
    val label: String,
    val priceSilver: Int,
    val magBonus: Int = 0,
    val recoilDelta: Float = 0f,
    val adsDelta: Float = 0f,
    val finishColor: Color? = null,
)

data class WeaponLoadout(
    val weaponId: String,
    val owned: Boolean,
    val opticId: String = "optic_iron",
    val muzzleId: String = "muzzle_stock",
    val magId: String = "mag_stock",
    val gripId: String = "grip_stock",
    val finishId: String = "finish_matte",
    val ammoInMag: Int = 0,
    val reserveAmmo: Int = 120,
)

data class ShopItem(
    val id: String,
    val shopId: String,
    val name: String,
    val emoji: String,
    val description: String,
    val priceSilver: Int,
    val paymentMode: String, // "BANK", "CASH", "EITHER"
    val maxStock: Int,
    val currentStock: Int,
    val category: String, // "FOOD", "AMMO", "ARMOR", "GEAR", "MOD"
    val hungerRestore: Float = 0f,
    val energyRestore: Float = 0f,
    val hpRestore: Float = 0f,
    val armorGrant: Float = 0f,
    val ammoGrant: Int = 0,
)

data class ShopDef(
    val id: String,
    val name: String,
    val emoji: String,
    val subtitle: String,
    val worldX: Float,
    val worldY: Float,
    val accent: Color,
    val restockThresholdPct: Int = 80,
)

data class MarketCommodity(
    val id: String,
    val name: String,
    val emoji: String,
    val basePrice: Int,
    val currentPrice: Int,
    val previousPrice: Int,
    val ownedQty: Int,
    val history: List<Int>,
    val category: String,
)

data class RoadSegment(
    val id: String,
    val name: String,
    val quadrant: Quadrant,
    val kind: String, // "STREET", "ALLEY", "BRIDGE", "CANADA_HWY", "GP_NS_LEG", "CORRIDOR"
    val x1: Float,
    val y1: Float,
    val x2: Float,
    val y2: Float,
    val width: Float,
    val countBucket: String, // "NW", "NE", "SE", "CANADA", "GP_NS", "EXTRA"
    val initiallyDriven: Boolean,
    val isDriven: Boolean = initiallyDriven,
    val isBridge: Boolean = false,
)

data class BuildingBlock(
    val x: Float,
    val y: Float,
    val w: Float,
    val h: Float,
    val heightFactor: Float, // pseudo-3D extrusion ratio
    val style: String, // "TOWER", "BRICK", "RESIDENTIAL", "MILL", "CALGARY_TOWER"
    val label: String = "",
)

data class WorldPoi(
    val id: String,
    val label: String,
    val emoji: String,
    val x: Float,
    val y: Float,
    val color: Color,
    val type: String, // "SHOP", "JOB_PICKUP", "JOB_DEPOT", "GARAGE", "MARKET", "LANDMARK", "RANGE"
)

data class TargetCrate(
    val id: Int,
    val x: Float,
    val y: Float,
    val hp: Int,
    val maxHp: Int,
    val armored: Boolean,
    val respawnTimer: Float = 0f,
)

data class TrafficCar(
    val id: Int,
    val x: Float,
    val y: Float,
    val heading: Float,
    val speed: Float,
    val color: Color,
    val isHorizontal: Boolean,
    val axisCoord: Float,
    val dir: Float,
    val isPatrol: Boolean = false,
)

data class SkidMark(
    val x1: Float,
    val y1: Float,
    val x2: Float,
    val y2: Float,
    val alpha: Float,
)

data class Particle(
    val x: Float,
    val y: Float,
    val vx: Float,
    val vy: Float,
    val life: Float,
    val maxLife: Float,
    val size: Float,
    val color: Color,
)

data class BulletTracer(
    val x1: Float,
    val y1: Float,
    val x2: Float,
    val y2: Float,
    val life: Float,
    val color: Color,
)

data class FloatingCallout(
    val id: Long,
    val x: Float,
    val y: Float,
    val text: String,
    val color: Color,
    val life: Float,
)

data class CoverageTruth(
    val totalDriven: Int = 577,
    val totalSegments: Int = 601,
    val calgaryDriven: Int = 242,
    val calgaryTotal: Int = 253,
    val swDriven: Int = 70,
    val swTotal: Int = 70,
    val nwDriven: Int = 56,
    val nwTotal: Int = 57,
    val neDriven: Int = 54,
    val neTotal: Int = 60,
    val seDriven: Int = 62,
    val seTotal: Int = 66,
    val canadaDriven: Int = 17,
    val canadaTotal: Int = 24,
    val gpNsDriven: Int = 7,
    val gpNsTotal: Int = 9,
    val atlantaDriven: Int = 240,
    val atlantaTotal: Int = 240,
) {
    val pctText: String
        get() = String.format(java.util.Locale.US, "%.1f%%", (totalDriven * 100f) / totalSegments.coerceAtLeast(1))
}

data class HudToast(
    val id: Long,
    val emoji: String,
    val message: String,
    val accent: Color,
)

enum class PhoneTab(val label: String, val emoji: String) {
    GARAGE("Garage", "🚗"),
    ARMORY("Armory", "🎯"),
    SHOPS("Shops", "🏪"),
    MARKET("Market", "📈"),
    JOBS("Jobs", "🌲"),
    COVERAGE("Map", "🗺️"),
    WALLET("Base", "🔵"),
}
