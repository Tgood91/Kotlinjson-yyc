package com.example.data.catalog

import com.example.data.model.BuildingBlock
import com.example.data.model.Quadrant
import com.example.data.model.RoadSegment
import com.example.data.model.TargetCrate
import com.example.data.model.WorldPoi
import com.example.ui.theme.BowCyan
import com.example.ui.theme.ChinookGold
import com.example.ui.theme.PrairieEmerald
import com.example.ui.theme.SignalOrange
import com.example.ui.theme.StampedeRed

/**
 * Continuous Calgary open-world layout:
 * - Spawn: Huntington Hills NW (Huntercrest Rd, Hunterview Dr, 64 Ave NW)
 * - Bow River & Elbow River with 11 named bridges
 * - Downtown pseudo-3D skyline (14 St to Deerfoot, Bow River to 17 Ave) + Calgary Tower at 9 Ave
 * - Brick low-rise districts: Beltline, East Village, Inglewood
 * - Hwy 1 Trans-Canada west-east band + Coquihalla Hwy 5 (1,244 m summit)
 * - Mount 770 / Hollow Creek Lumber Mill ($145/log)
 * - Atlanta 1017 south connector & Chicago 312 north-east spur
 * - 24 named UNDRIVEN segments across NW (1), NE (6), SE (4), Canada Hwy (7), GP->NS (2), Mount 770/Chicago (4)
 *   so players can drive live from 577/601 (96.0%) up to 601/601 (100.0%).
 */
object WorldCatalog {

    const val WORLD_MIN_X = -2200f
    const val WORLD_MAX_X = 2200f
    const val WORLD_MIN_Y = -2000f
    const val WORLD_MAX_Y = 2200f

    // Spawn: Huntington Hills, NW
    const val SPAWN_X = -260f
    const val SPAWN_Y = -980f

    // Bow River y-center helper (curves west-east)
    fun bowRiverY(x: Float): Float {
        return when {
            x < -600f -> -80f + (x + 600f) * -0.08f
            x < 450f -> -80f
            x < 1000f -> -80f + (x - 450f) * 0.42f
            else -> 150f + (x - 1000f) * 0.25f
        }
    }

    const val BOW_RIVER_HALF_WIDTH = 62f

    // Elbow River joins Bow River at East Village / Inglewood (x=430)
    fun elbowRiverX(y: Float): Float {
        return 430f + (y - (-40f)) * 0.08f
    }

    const val ELBOW_RIVER_HALF_WIDTH = 36f

    // 11 named Bow/Elbow bridges (all drivable!)
    val bridges: List<RoadSegment> = listOf(
        RoadSegment("br_crowchild", "Crowchild Tr Bridge", Quadrant.NW, "BRIDGE", -860f, -200f, -860f, 80f, 70f, "SW", true, true, isBridge = true),
        RoadSegment("br_louise", "Louise Bridge (10 St)", Quadrant.NW, "BRIDGE", -540f, -200f, -540f, 80f, 52f, "SW", true, true, isBridge = true),
        RoadSegment("br_peace", "Peace Bridge", Quadrant.DT, "BRIDGE", -310f, -200f, -310f, 80f, 34f, "SW", true, true, isBridge = true),
        RoadSegment("br_centre", "Centre St Bridge", Quadrant.DT, "BRIDGE", 0f, -200f, 0f, 80f, 66f, "NW", true, true, isBridge = true),
        RoadSegment("br_reconciliation", "Reconciliation Bridge", Quadrant.NE, "BRIDGE", 240f, -200f, 240f, 80f, 52f, "NE", true, true, isBridge = true),
        RoadSegment("br_9ave", "9 Ave SE Bridge", Quadrant.SE, "BRIDGE", 520f, -150f, 520f, 160f, 54f, "SE", true, true, isBridge = true),
        RoadSegment("br_cushing", "Cushing Bridge", Quadrant.SE, "BRIDGE", 800f, -60f, 800f, 250f, 54f, "SE", true, true, isBridge = true),
        RoadSegment("br_deerfoot_n", "Deerfoot Tr Bow Bridge", Quadrant.NE, "BRIDGE", 1040f, 0f, 1040f, 360f, 82f, "NE", true, true, isBridge = true),
        RoadSegment("br_macdonald", "MacDonald Ave Bridge", Quadrant.SE, "BRIDGE", 360f, 240f, 540f, 240f, 44f, "SE", true, true, isBridge = true),
        RoadSegment("br_25ave", "25 Ave SE Elbow Bridge", Quadrant.SE, "BRIDGE", 370f, 620f, 590f, 620f, 48f, "SE", true, true, isBridge = true),
        RoadSegment("br_mission", "Mission Rd Bridge", Quadrant.SW, "BRIDGE", 390f, 920f, 620f, 920f, 48f, "SW", true, true, isBridge = true),
    )

    // Main drivable road grid (already driven roads + highways)
    val mainRoads: List<RoadSegment> = listOf(
        // === Huntington Hills NW Spawn ===
        RoadSegment("rd_huntercrest", "Huntercrest Rd NW", Quadrant.NW, "STREET", -620f, -1060f, 120f, -1060f, 48f, "NW", true, true),
        RoadSegment("rd_hunterview", "Hunterview Dr NW", Quadrant.NW, "STREET", -620f, -920f, 120f, -920f, 48f, "NW", true, true),
        RoadSegment("rd_64ave_nw", "64 Ave NW", Quadrant.NW, "STREET", -940f, -780f, 1180f, -780f, 58f, "NW", true, true),
        RoadSegment("rd_beddington", "Beddington Tr NW", Quadrant.NW, "STREET", -940f, -1240f, 1180f, -1240f, 64f, "NW", true, true),
        RoadSegment("rd_4st_nw", "4 St NW", Quadrant.NW, "STREET", -260f, -1380f, -260f, -200f, 52f, "NW", true, true),
        RoadSegment("rd_centre_st", "Centre St N/S", Quadrant.DT, "STREET", 0f, -1380f, 0f, 1480f, 66f, "NW", true, true),
        RoadSegment("rd_14st_nw", "14 St NW / SW", Quadrant.NW, "STREET", -540f, -1280f, -540f, 1260f, 56f, "SW", true, true),
        RoadSegment("rd_crowchild", "Crowchild Tr NW/SW", Quadrant.NW, "STREET", -860f, -1420f, -860f, 1380f, 74f, "SW", true, true),
        RoadSegment("rd_mcknight", "McKnight Blvd NW/NE", Quadrant.NE, "STREET", -940f, -580f, 1480f, -580f, 62f, "NE", true, true),
        RoadSegment("rd_16ave_hwy1", "Hwy 1 Trans-Canada / 16 Ave", Quadrant.HWY, "CANADA_HWY", -2100f, -340f, 2100f, -340f, 84f, "CANADA", true, true),
        RoadSegment("rd_memorial", "Memorial Dr NW/NE", Quadrant.NE, "STREET", -1040f, -180f, 1240f, -180f, 54f, "NE", true, true),
        RoadSegment("rd_edmonton_tr", "Edmonton Tr NE", Quadrant.NE, "STREET", 240f, -1240f, 240f, -180f, 50f, "NE", true, true),
        RoadSegment("rd_barlow", "Barlow Tr NE/SE", Quadrant.NE, "STREET", 1420f, -1280f, 1420f, 1280f, 66f, "NE", true, true),
        RoadSegment("rd_deerfoot", "Deerfoot Tr (QE2)", Quadrant.NE, "CANADA_HWY", 1040f, -1900f, 1040f, 2000f, 88f, "CANADA", true, true),

        // === Downtown & Beltline / Inglewood ===
        RoadSegment("rd_4ave_dt", "4 Ave SW/SE", Quadrant.DT, "STREET", -860f, 80f, 840f, 80f, 54f, "SW", true, true),
        RoadSegment("rd_9ave_dt", "9 Ave SW/SE (Calgary Tower)", Quadrant.DT, "STREET", -860f, 240f, 1420f, 240f, 58f, "SE", true, true),
        RoadSegment("rd_12ave_dt", "12 Ave SW/SE", Quadrant.DT, "STREET", -860f, 380f, 1040f, 380f, 48f, "SW", true, true),
        RoadSegment("rd_17ave", "17 Ave SW/SE (Red Mile)", Quadrant.SW, "STREET", -1080f, 520f, 1420f, 520f, 58f, "SW", true, true),
        RoadSegment("rd_macleod", "Macleod Tr SE/SW", Quadrant.SE, "STREET", 180f, 80f, 180f, 1520f, 66f, "SE", true, true),
        RoadSegment("rd_25ave", "25 Ave SE", Quadrant.SE, "STREET", -860f, 620f, 1420f, 620f, 48f, "SE", true, true),
        RoadSegment("rd_glenmore", "Glenmore Tr SW/SE", Quadrant.SW, "STREET", -1480f, 920f, 1580f, 920f, 76f, "SE", true, true),
        RoadSegment("rd_blackfoot", "Blackfoot Tr SE", Quadrant.SE, "STREET", 740f, 240f, 740f, 1520f, 62f, "SE", true, true),
        RoadSegment("rd_50ave_sw", "50 Ave SW / Elbow Dr", Quadrant.SW, "STREET", -1240f, 1240f, 1420f, 1240f, 54f, "SW", true, true),

        // === Alleys (Downtown & Hunting Hills flavor) ===
        RoadSegment("al_hh_north", "Huntington Alley N", Quadrant.NW, "ALLEY", -520f, -990f, -60f, -990f, 26f, "NW", true, true),
        RoadSegment("al_dt_8ave", "8 Ave Stephen Ave Alley", Quadrant.DT, "ALLEY", -480f, 160f, 340f, 160f, 26f, "SW", true, true),
        RoadSegment("al_beltline_15", "15 Ave Beltline Alley", Quadrant.SW, "ALLEY", -480f, 450f, 340f, 450f, 26f, "SW", true, true),
        RoadSegment("al_inglewood", "Inglewood Brick Alley", Quadrant.SE, "ALLEY", 560f, 310f, 960f, 310f, 28f, "SE", true, true),

        // === Major Regional Highways ===
        RoadSegment("hwy_coquihalla", "Coquihalla Hwy 5 (1,244 m)", Quadrant.HWY, "CANADA_HWY", -2100f, -340f, -1520f, 1080f, 74f, "CANADA", true, true),
        RoadSegment("hwy_mount770", "Mount 770 Hollow Creek Rd", Quadrant.MTN, "CORRIDOR", -1520f, -1240f, -940f, -1240f, 56f, "EXTRA", true, true),
        RoadSegment("hwy_atlanta", "Atlanta 1017 South Connector", Quadrant.ATL, "CORRIDOR", 180f, 1520f, 180f, 2120f, 72f, "EXTRA", true, true),
        RoadSegment("hwy_chicago", "Chicago 312 Spur", Quadrant.CHI, "CORRIDOR", 1040f, -1680f, 1980f, -1680f, 64f, "EXTRA", true, true),
    )

    // 24 NAMED UNDRIVEN SEGMENTS (matching exact live truth gap: 601 - 577 = 24!)
    // NW: 1, NE: 6, SE: 4, Canada Hwy: 7, GP->NS: 2, Extra (Mount 770/Chicago 312): 4 = 24 exact!
    val undrivenSegments: List<RoadSegment> = listOf(
        // NW (1)
        RoadSegment("u_nw_1", "Hunterhorn Alley NW", Quadrant.NW, "ALLEY", -480f, -1140f, -100f, -1140f, 32f, "NW", false, false),
        // NE (6)
        RoadSegment("u_ne_1", "Falconridge Blvd NE", Quadrant.NE, "STREET", 1120f, -1120f, 1680f, -1120f, 44f, "NE", false, false),
        RoadSegment("u_ne_2", "Castleridge Dr NE", Quadrant.NE, "STREET", 1120f, -960f, 1680f, -960f, 44f, "NE", false, false),
        RoadSegment("u_ne_3", "Whitehorn Way NE", Quadrant.NE, "STREET", 1120f, -680f, 1680f, -680f, 44f, "NE", false, false),
        RoadSegment("u_ne_4", "Marlborough Alley NE", Quadrant.NE, "ALLEY", 1120f, -460f, 1680f, -460f, 34f, "NE", false, false),
        RoadSegment("u_ne_5", "Rundle Ridge Rd NE", Quadrant.NE, "STREET", 1420f, -1080f, 1820f, -1080f, 42f, "NE", false, false),
        RoadSegment("u_ne_6", "Sunridge Industrial Spur", Quadrant.NE, "ALLEY", 1180f, -260f, 1660f, -260f, 34f, "NE", false, false),
        // SE (4)
        RoadSegment("u_se_1", "Ogden Mill Rd SE", Quadrant.SE, "STREET", 1120f, 760f, 1680f, 760f, 44f, "SE", false, false),
        RoadSegment("u_se_2", "Dover Glen Alley SE", Quadrant.SE, "ALLEY", 1120f, 410f, 1680f, 410f, 34f, "SE", false, false),
        RoadSegment("u_se_3", "Quarry Park Link SE", Quadrant.SE, "STREET", 820f, 1120f, 1420f, 1120f, 46f, "SE", false, false),
        RoadSegment("u_se_4", "Bonnybrook Yard Rd SE", Quadrant.SE, "ALLEY", 560f, 760f, 1020f, 760f, 34f, "SE", false, false),
        // Canada Hwy (7)
        RoadSegment("u_can_1", "Hwy 1 Banff West Gate", Quadrant.HWY, "CANADA_HWY", -1960f, -340f, -1580f, -340f, 76f, "CANADA", false, false),
        RoadSegment("u_can_2", "Hwy 1 Chestermere East", Quadrant.HWY, "CANADA_HWY", 1560f, -340f, 1980f, -340f, 76f, "CANADA", false, false),
        RoadSegment("u_can_3", "Coquihalla Summit 1,244m", Quadrant.HWY, "CANADA_HWY", -1880f, 220f, -1720f, 620f, 70f, "CANADA", false, false),
        RoadSegment("u_can_4", "Coquihalla Snowshed Grade", Quadrant.HWY, "CANADA_HWY", -1720f, 620f, -1540f, 1020f, 68f, "CANADA", false, false),
        RoadSegment("u_can_5", "QE2 Airdrie North Run", Quadrant.HWY, "CANADA_HWY", 1040f, -1780f, 1040f, -1420f, 78f, "CANADA", false, false),
        RoadSegment("u_can_6", "QE2 Okotoks South Run", Quadrant.HWY, "CANADA_HWY", 1040f, 1420f, 1040f, 1820f, 78f, "CANADA", false, false),
        RoadSegment("u_can_7", "Hwy 22X Cowboy Trail", Quadrant.HWY, "CANADA_HWY", -1380f, 1520f, -620f, 1520f, 60f, "CANADA", false, false),
        // GP -> NS Legs (2)
        RoadSegment("u_gpns_1", "GP->NS Leg 8: Quebec Corridor", Quadrant.HWY, "GP_NS_LEG", 1520f, -1520f, 1980f, -1520f, 58f, "GP_NS", false, false),
        RoadSegment("u_gpns_2", "GP->NS Leg 9: Halifax Finale", Quadrant.HWY, "GP_NS_LEG", 1520f, 1520f, 1980f, 1520f, 58f, "GP_NS", false, false),
        // Remaining 4 to close 577->601 (Mount 770 / Chicago 312 / Foothills)
        RoadSegment("u_ext_1", "Hollow Creek Mill Loop", Quadrant.MTN, "CORRIDOR", -1860f, -1380f, -1460f, -1380f, 52f, "EXTRA", false, false),
        RoadSegment("u_ext_2", "Mount 770 Ridge Switchback", Quadrant.MTN, "CORRIDOR", -1960f, -920f, -1480f, -920f, 48f, "EXTRA", false, false),
        RoadSegment("u_ext_3", "Chicago 312 Rail Spur", Quadrant.CHI, "CORRIDOR", 1220f, -1820f, 1820f, -1820f, 52f, "EXTRA", false, false),
        RoadSegment("u_ext_4", "Atlanta 1017 Freight Loop", Quadrant.ATL, "CORRIDOR", -140f, 1860f, 480f, 1860f, 52f, "EXTRA", false, false),
    )

    val allRoadSegments: List<RoadSegment> = mainRoads + bridges + undrivenSegments

    // Downtown pseudo-3D skyscrapers + Calgary Tower at 9 Ave + Brick districts + Mount 770 Lumber Mill
    val buildings: List<BuildingBlock> = listOf(
        // Downtown core (14 St to Deerfoot, Bow River to 17 Ave)
        BuildingBlock(-460f, 110f, 95f, 75f, 0.22f, "TOWER", "Nexen"),
        BuildingBlock(-320f, 110f, 110f, 80f, 0.30f, "TOWER", "Eighth Ave"),
        BuildingBlock(-160f, 115f, 100f, 75f, 0.28f, "TOWER", "Brookfield"),
        BuildingBlock(60f, 112f, 105f, 80f, 0.34f, "TOWER", "The Bow"),
        BuildingBlock(225f, 115f, 90f, 75f, 0.24f, "TOWER", "City Hall"),
        BuildingBlock(-440f, 280f, 90f, 72f, 0.20f, "TOWER"),
        BuildingBlock(-280f, 282f, 110f, 74f, 0.26f, "TOWER", "Telus Sky"),
        BuildingBlock(-120f, 282f, 82f, 70f, 0.18f, "TOWER"),
        // Iconic Calgary Tower at 9 Ave!
        BuildingBlock(55f, 272f, 56f, 56f, 0.54f, "CALGARY_TOWER", "Calgary Tower"),
        BuildingBlock(225f, 282f, 95f, 72f, 0.21f, "TOWER"),
        // Brick low-rise: Beltline / East Village / Inglewood
        BuildingBlock(-420f, 415f, 85f, 65f, 0.11f, "BRICK", "Beltline"),
        BuildingBlock(-250f, 418f, 92f, 62f, 0.10f, "BRICK"),
        BuildingBlock(-95f, 418f, 80f, 62f, 0.12f, "BRICK"),
        BuildingBlock(235f, 418f, 86f, 64f, 0.11f, "BRICK", "East Village"),
        BuildingBlock(585f, 278f, 90f, 62f, 0.10f, "BRICK", "Inglewood"),
        BuildingBlock(820f, 278f, 82f, 60f, 0.11f, "BRICK"),
        // Huntington Hills NW homes
        BuildingBlock(-460f, -1180f, 76f, 58f, 0.08f, "RESIDENTIAL"),
        BuildingBlock(-340f, -1180f, 76f, 58f, 0.08f, "RESIDENTIAL"),
        BuildingBlock(-170f, -1180f, 76f, 58f, 0.08f, "RESIDENTIAL"),
        BuildingBlock(-460f, -870f, 80f, 56f, 0.08f, "RESIDENTIAL"),
        BuildingBlock(-150f, -870f, 80f, 56f, 0.08f, "RESIDENTIAL"),
        // Hollow Creek Lumber Mill (Mount 770)
        BuildingBlock(-1560f, -1350f, 150f, 90f, 0.13f, "MILL", "Hollow Creek Mill"),
        BuildingBlock(-1780f, -1160f, 120f, 80f, 0.10f, "MILL", "Timber Stack"),
    )

    val pois: List<WorldPoi> = listOf(
        WorldPoi("poi_mill", "Hollow Creek Mill ($145/log)", "🌲", -1490f, -1240f, PrairieEmerald, "JOB_PICKUP"),
        WorldPoi("poi_mill_depot", "Timber Drop Depot", "🪵", -1740f, -1380f, ChinookGold, "JOB_DEPOT"),
        WorldPoi("poi_garage", "YYC Garage & /veh", "🚗", -190f, -920f, BowCyan, "GARAGE"),
        WorldPoi("poi_market", "403 Market Exchange", "📈", 90f, 520f, PrairieEmerald, "MARKET"),
        WorldPoi("poi_tower", "Calgary Tower (9 Ave)", "🗼", 83f, 300f, StampedeRed, "LANDMARK"),
        WorldPoi("poi_range", "Stampede Target Range", "🎯", 620f, -580f, SignalOrange, "RANGE"),
        WorldPoi("poi_tanaz_ammo", "Tanaz Ammo", "🎯", -180f, -400f, StampedeRed, "SHOP"),
        WorldPoi("poi_bushido", "Bushido Supply", "⚔️", 320f, -120f, BowCyan, "SHOP"),
        WorldPoi("poi_glizzys", "Glizzys Depot", "📦", 580f, 340f, SignalOrange, "SHOP"),
        WorldPoi("poi_tummy", "Tanaz-tummy Express", "🍔", -260f, 220f, ChinookGold, "SHOP"),
        WorldPoi("poi_calgary_arms", "Calgary Arms (Armor)", "🛡️", -480f, 520f, BowCyan, "SHOP"),
        WorldPoi("poi_broker", "Underground Broker", "🕶️", 960f, 680f, PrairieEmerald, "SHOP"),
    )

    // PG-13 arcade steel target plates & supply crates to test weapon card damage & Teflon reduction
    fun defaultTargetCrates(): List<TargetCrate> = listOf(
        TargetCrate(1, 560f, -640f, 60, 60, armored = false),
        TargetCrate(2, 620f, -640f, 60, 60, armored = true),
        TargetCrate(3, 680f, -640f, 60, 60, armored = false),
        TargetCrate(4, 740f, -640f, 60, 60, armored = true),
        TargetCrate(5, -360f, -1020f, 50, 50, armored = false),
        TargetCrate(6, -150f, -1020f, 50, 50, armored = true),
    )

    fun quadrantAndStreetAt(x: Float, y: Float): Pair<String, String> {
        val riverY = bowRiverY(x)
        val quad = when {
            x < -1200f && y < -700f -> "MOUNT 770"
            x < -1300f && y >= -700f -> "COQUIHALLA"
            y > 1600f -> "ATLANTA 1017"
            x > 1100f && y < -1500f -> "CHICAGO 312"
            x in -560f..360f && y in (riverY + 40f)..400f -> "DOWNTOWN"
            y < riverY && x < 0f -> "NW"
            y < riverY && x >= 0f -> "NE"
            y >= riverY && x < 180f -> "SW"
            else -> "SE"
        }

        // Nearest road segment label
        var nearestName = "Huntington Hills"
        var bestDist = Float.MAX_VALUE
        for (seg in allRoadSegments) {
            val d = pointToSegmentDistance(x, y, seg.x1, seg.y1, seg.x2, seg.y2)
            if (d < bestDist) {
                bestDist = d
                nearestName = seg.name
            }
        }
        return quad to nearestName
    }

    fun pointToSegmentDistance(px: Float, py: Float, x1: Float, y1: Float, x2: Float, y2: Float): Float {
        val dx = x2 - x1
        val dy = y2 - y1
        val lenSq = dx * dx + dy * dy
        if (lenSq <= 0.001f) return kotlin.math.hypot(px - x1, py - y1)
        val t = (((px - x1) * dx + (py - y1) * dy) / lenSq).coerceIn(0f, 1f)
        val cx = x1 + t * dx
        val cy = y1 + t * dy
        return kotlin.math.hypot(px - cx, py - cy)
    }

    fun isInBowRiver(x: Float, y: Float): Boolean {
        val ry = bowRiverY(x)
        if (kotlin.math.abs(y - ry) > BOW_RIVER_HALF_WIDTH) return false
        return !isOnAnyBridge(x, y)
    }

    fun isInElbowRiver(x: Float, y: Float): Boolean {
        if (y < -40f) return false
        val rx = elbowRiverX(y)
        if (kotlin.math.abs(x - rx) > ELBOW_RIVER_HALF_WIDTH) return false
        return !isOnAnyBridge(x, y)
    }

    private fun isOnAnyBridge(x: Float, y: Float): Boolean {
        for (b in bridges) {
            if (pointToSegmentDistance(x, y, b.x1, b.y1, b.x2, b.y2) <= b.width * 0.72f) {
                return true
            }
        }
        return false
    }
}
