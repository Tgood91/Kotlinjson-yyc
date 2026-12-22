package com.example.data.catalog

import androidx.compose.ui.graphics.Color
import com.example.data.model.VehicleBodyType
import com.example.data.model.VehicleSpec

/**
 * Exact 57 vehicles across 18 classes:
 * - 38 starter stock catalog cars (Emergency models job-locked)
 * - 12 JDM Legends add-ons (featuring 280SX & 2001 Skyline GT-R R34!)
 * - 7 additional utility/air/heavy classes (Semi, Plane, Off-Road, Classic, Coupe, Transit, Service)
 *
 * Class top speeds (m/s) follow the project spec:
 * Compact 120, Sedan 136, Sports 192, Super 232, Semi 108, Plane 300.
 */
object VehicleCatalog {

    val allVehicles: List<VehicleSpec> = listOf(
        // === JDM LEGENDS (12) — Class: JDM ===
        VehicleSpec(
            modelName = "skylinegtr34",
            displayName = "2001 Nissan Skyline GT-R R34",
            vehicleClass = "JDM",
            speedMs = 216f,
            accelRate = 250f,
            brakeRate = 320f,
            handlingGrip = 0.94f,
            driftFactor = 0.86f,
            massKg = 1560f,
            priceSilver = 185000,
            isJdm = true,
            isAddon = true,
            bodyType = VehicleBodyType.COUPE_JDM,
            primaryColor = Color(0xFF1F66D1), // Bayside Blue
            accentColor = Color(0xFFE2E8F0),
            note = "RB26DETT Twin-Turbo • ATTESA E-TS AWD",
        ),
        VehicleSpec(
            modelName = "280sx",
            displayName = "Nissan 280SX Turbo",
            vehicleClass = "JDM",
            speedMs = 196f,
            accelRate = 225f,
            brakeRate = 295f,
            handlingGrip = 0.89f,
            driftFactor = 0.93f,
            massKg = 1280f,
            priceSilver = 68000,
            isJdm = true,
            isAddon = true,
            bodyType = VehicleBodyType.COUPE_JDM,
            primaryColor = Color(0xFFE0282F),
            accentColor = Color(0xFF12151B),
            note = "RWD Drift Spec • Pop-up Coupe Fastback",
        ),
        VehicleSpec(
            modelName = "s15specr",
            displayName = "Nissan Silvia S15 Spec-R",
            vehicleClass = "JDM",
            speedMs = 198f,
            accelRate = 230f,
            brakeRate = 300f,
            handlingGrip = 0.91f,
            driftFactor = 0.95f,
            massKg = 1240f,
            priceSilver = 92000,
            isJdm = true,
            isAddon = true,
            bodyType = VehicleBodyType.COUPE_JDM,
            primaryColor = Color(0xFFF2B705),
            accentColor = Color(0xFF181C24),
            note = "SR20DET • Helical LSD Drift Weapon",
        ),
        VehicleSpec(
            modelName = "rx7fd",
            displayName = "Mazda RX-7 FD3S Type-R",
            vehicleClass = "JDM",
            speedMs = 204f,
            accelRate = 236f,
            brakeRate = 310f,
            handlingGrip = 0.93f,
            driftFactor = 0.92f,
            massKg = 1260f,
            priceSilver = 128000,
            isJdm = true,
            isAddon = true,
            bodyType = VehicleBodyType.COUPE_JDM,
            primaryColor = Color(0xFFF4722B),
            accentColor = Color(0xFF12151B),
            note = "13B-REW Sequential Twin-Rotary",
        ),
        VehicleSpec(
            modelName = "supramk4",
            displayName = "Toyota Supra MK4 RZ",
            vehicleClass = "JDM",
            speedMs = 222f,
            accelRate = 248f,
            brakeRate = 315f,
            handlingGrip = 0.90f,
            driftFactor = 0.89f,
            massKg = 1510f,
            priceSilver = 175000,
            isJdm = true,
            isAddon = true,
            bodyType = VehicleBodyType.COUPE_JDM,
            primaryColor = Color(0xFFF4F6F8),
            accentColor = Color(0xFFE0282F),
            note = "2JZ-GTE Twin-Turbo • 6-Speed Getrag",
        ),
        VehicleSpec(
            modelName = "evo9mr",
            displayName = "Mitsubishi Lancer Evo IX MR",
            vehicleClass = "JDM",
            speedMs = 198f,
            accelRate = 242f,
            brakeRate = 310f,
            handlingGrip = 0.96f,
            driftFactor = 0.82f,
            massKg = 1480f,
            priceSilver = 105000,
            isJdm = true,
            isAddon = true,
            bodyType = VehicleBodyType.COUPE_JDM,
            primaryColor = Color(0xFFD93025),
            accentColor = Color(0xFF20242C),
            note = "4G63T MIVEC • Active Yaw Control",
        ),
        VehicleSpec(
            modelName = "wrxsti",
            displayName = "Subaru Impreza WRX STI",
            vehicleClass = "JDM",
            speedMs = 194f,
            accelRate = 236f,
            brakeRate = 305f,
            handlingGrip = 0.95f,
            driftFactor = 0.84f,
            massKg = 1490f,
            priceSilver = 88000,
            isJdm = true,
            isAddon = true,
            bodyType = VehicleBodyType.COUPE_JDM,
            primaryColor = Color(0xFF2563EB),
            accentColor = Color(0xFFF2B705),
            note = "EJ257 Boxer • Gold Rally Spec Wheels",
        ),
        VehicleSpec(
            modelName = "ek9typer",
            displayName = "Honda Civic Type R EK9",
            vehicleClass = "JDM",
            speedMs = 178f,
            accelRate = 205f,
            brakeRate = 285f,
            handlingGrip = 0.92f,
            driftFactor = 0.78f,
            massKg = 1050f,
            priceSilver = 42000,
            isJdm = true,
            isAddon = true,
            bodyType = VehicleBodyType.COMPACT,
            primaryColor = Color(0xFFF4F6F8),
            accentColor = Color(0xFFE0282F),
            note = "B16B VTEC • Championship White",
        ),
        VehicleSpec(
            modelName = "nsxna1",
            displayName = "Honda NSX Type-S NA1",
            vehicleClass = "JDM",
            speedMs = 214f,
            accelRate = 244f,
            brakeRate = 325f,
            handlingGrip = 0.96f,
            driftFactor = 0.85f,
            massKg = 1365f,
            priceSilver = 198000,
            isJdm = true,
            isAddon = true,
            bodyType = VehicleBodyType.SUPER,
            primaryColor = Color(0xFFE0282F),
            accentColor = Color(0xFF12151B),
            note = "C30A Mid-Engine V6 • Aluminum Monocoque",
        ),
        VehicleSpec(
            modelName = "ae86trueno",
            displayName = "Toyota Sprinter Trueno AE86",
            vehicleClass = "JDM",
            speedMs = 166f,
            accelRate = 185f,
            brakeRate = 265f,
            handlingGrip = 0.86f,
            driftFactor = 0.96f,
            massKg = 940f,
            priceSilver = 36000,
            isJdm = true,
            isAddon = true,
            bodyType = VehicleBodyType.COUPE_JDM,
            primaryColor = Color(0xFFF4F6F8),
            accentColor = Color(0xFF181C24),
            note = "4A-GE • Panda Two-Tone Touge Legend",
        ),
        VehicleSpec(
            modelName = "jzx100",
            displayName = "Toyota Chaser Tourer V JZX100",
            vehicleClass = "JDM",
            speedMs = 192f,
            accelRate = 218f,
            brakeRate = 290f,
            handlingGrip = 0.87f,
            driftFactor = 0.94f,
            massKg = 1480f,
            priceSilver = 58000,
            isJdm = true,
            isAddon = true,
            bodyType = VehicleBodyType.SEDAN,
            primaryColor = Color(0xFF1EB980),
            accentColor = Color(0xFF1A1F28),
            note = "1JZ-GTE • 4-Door Drift Sedan",
        ),
        VehicleSpec(
            modelName = "300zx",
            displayName = "Nissan 300ZX Twin-Turbo Z32",
            vehicleClass = "JDM",
            speedMs = 200f,
            accelRate = 226f,
            brakeRate = 298f,
            handlingGrip = 0.90f,
            driftFactor = 0.88f,
            massKg = 1540f,
            priceSilver = 74000,
            isJdm = true,
            isAddon = true,
            bodyType = VehicleBodyType.COUPE_JDM,
            primaryColor = Color(0xFF8C52FF),
            accentColor = Color(0xFFE2E8F0),
            note = "VG30DETT • T-Top 90s Cruiser",
        ),

        // === COMPACT (3) — 120 m/s ===
        VehicleSpec("panto", "Benefactor Panto", "Compact", 120f, 150f, 220f, 0.88f, 0.72f, 820f, 9000, bodyType = VehicleBodyType.COMPACT, primaryColor = Color(0xFF38BDF8), accentColor = Color(0xFFF4F6F8)),
        VehicleSpec("blista", "Dinka Blista", "Compact", 120f, 160f, 225f, 0.89f, 0.75f, 1020f, 12000, bodyType = VehicleBodyType.COMPACT, primaryColor = Color(0xFFEAB308), accentColor = Color(0xFF1E293B)),
        VehicleSpec("issi2", "Weeny Issi", "Compact", 120f, 162f, 230f, 0.90f, 0.74f, 980f, 14000, bodyType = VehicleBodyType.COMPACT, primaryColor = Color(0xFFEF4444), accentColor = Color(0xFFF4F6F8)),

        // === SEDAN (4) — 136 m/s ===
        VehicleSpec("asea", "Declasse Asea", "Sedan", 136f, 160f, 225f, 0.86f, 0.74f, 1340f, 15000, bodyType = VehicleBodyType.SEDAN, primaryColor = Color(0xFF64748B), accentColor = Color(0xFFCBD5E1)),
        VehicleSpec("primo", "Albany Primo", "Sedan", 136f, 155f, 220f, 0.85f, 0.77f, 1480f, 16000, bodyType = VehicleBodyType.SEDAN, primaryColor = Color(0xFF334155), accentColor = Color(0xFFE2E8F0)),
        VehicleSpec("washington", "Albany Washington", "Sedan", 136f, 158f, 225f, 0.86f, 0.76f, 1560f, 18000, bodyType = VehicleBodyType.SEDAN, primaryColor = Color(0xFF1E293B), accentColor = Color(0xFF94A3B8)),
        VehicleSpec("tailgater", "Obey Tailgater", "Sedan", 136f, 178f, 245f, 0.90f, 0.78f, 1520f, 22000, bodyType = VehicleBodyType.SEDAN, primaryColor = Color(0xFF0F766E), accentColor = Color(0xFFE2E8F0)),

        // === SUV (4) ===
        VehicleSpec("granger", "Declasse Granger", "SUV", 128f, 145f, 210f, 0.82f, 0.70f, 2480f, 35000, bodyType = VehicleBodyType.SUV, primaryColor = Color(0xFF27272A), accentColor = Color(0xFFA1A1AA)),
        VehicleSpec("cavalcade", "Albany Cavalcade", "SUV", 130f, 148f, 215f, 0.83f, 0.72f, 2320f, 45000, bodyType = VehicleBodyType.SUV, primaryColor = Color(0xFFF4F6F8), accentColor = Color(0xFF475569)),
        VehicleSpec("dubsta", "Benefactor Dubsta", "SUV", 134f, 160f, 225f, 0.84f, 0.75f, 2420f, 48000, bodyType = VehicleBodyType.SUV, primaryColor = Color(0xFF3F3F46), accentColor = Color(0xFFE0282F)),
        VehicleSpec("baller", "Gallivanter Baller", "SUV", 138f, 168f, 235f, 0.86f, 0.74f, 2210f, 55000, bodyType = VehicleBodyType.SUV, primaryColor = Color(0xFF1E3A8A), accentColor = Color(0xFFE2E8F0)),

        // === WORK (4) ===
        VehicleSpec("bison", "Bravado Bison", "Work", 122f, 142f, 200f, 0.80f, 0.78f, 2550f, 25000, bodyType = VehicleBodyType.PICKUP, primaryColor = Color(0xFF475569), accentColor = Color(0xFFF2B705)),
        VehicleSpec("bobcatxl", "Vapid Bobcat XL", "Work", 120f, 140f, 198f, 0.80f, 0.80f, 2350f, 28000, bodyType = VehicleBodyType.PICKUP, primaryColor = Color(0xFFB45309), accentColor = Color(0xFF1E293B)),
        VehicleSpec("rebel", "Karin Rebel", "Work", 126f, 152f, 210f, 0.83f, 0.82f, 1980f, 30000, bodyType = VehicleBodyType.PICKUP, primaryColor = Color(0xFF7F1D1D), accentColor = Color(0xFFF4F6F8)),
        VehicleSpec("sandking", "Vapid Sandking XL", "Work", 132f, 155f, 210f, 0.81f, 0.80f, 2850f, 55000, bodyType = VehicleBodyType.PICKUP, primaryColor = Color(0xFF1D4ED8), accentColor = Color(0xFFF2B705)),

        // === VAN (2) ===
        VehicleSpec("burrito", "Declasse Burrito", "Van", 116f, 132f, 195f, 0.79f, 0.72f, 2240f, 20000, bodyType = VehicleBodyType.VAN, primaryColor = Color(0xFFE2E8F0), accentColor = Color(0xFF475569)),
        VehicleSpec("rumpo", "Bravado Rumpo", "Van", 118f, 135f, 198f, 0.79f, 0.73f, 2180f, 22000, bodyType = VehicleBodyType.VAN, primaryColor = Color(0xFF14532D), accentColor = Color(0xFFCBD5E1)),

        // === MUSCLE (4) ===
        VehicleSpec("vigero", "Declasse Vigero", "Muscle", 162f, 200f, 240f, 0.82f, 0.90f, 1580f, 38000, bodyType = VehicleBodyType.MUSCLE, primaryColor = Color(0xFFDC2626), accentColor = Color(0xFF181C24)),
        VehicleSpec("sabreturbo", "Declasse Sabre Turbo", "Muscle", 168f, 208f, 245f, 0.83f, 0.92f, 1620f, 45000, bodyType = VehicleBodyType.MUSCLE, primaryColor = Color(0xFF0284C7), accentColor = Color(0xFFF4F6F8)),
        VehicleSpec("dominator", "Vapid Dominator", "Muscle", 176f, 216f, 260f, 0.84f, 0.91f, 1650f, 65000, bodyType = VehicleBodyType.MUSCLE, primaryColor = Color(0xFFF2B705), accentColor = Color(0xFF12151B)),
        VehicleSpec("gauntlet", "Bravado Gauntlet", "Muscle", 180f, 222f, 268f, 0.85f, 0.89f, 1710f, 85000, bodyType = VehicleBodyType.MUSCLE, primaryColor = Color(0xFFF4722B), accentColor = Color(0xFF12151B)),

        // === SPORTS (6) — 192 m/s ===
        VehicleSpec("kuruma", "Karin Kuruma", "Sports", 192f, 224f, 290f, 0.92f, 0.82f, 1520f, 95000, bodyType = VehicleBodyType.SPORTS, primaryColor = Color(0xFF334155), accentColor = Color(0xFFE0282F)),
        VehicleSpec("elegy2", "Annis Elegy RH8", "Sports", 192f, 232f, 298f, 0.93f, 0.87f, 1560f, 110000, isJdm = true, bodyType = VehicleBodyType.SPORTS, primaryColor = Color(0xFFE0282F), accentColor = Color(0xFF12151B)),
        VehicleSpec("sultan", "Karin Sultan", "Sports", 192f, 228f, 292f, 0.93f, 0.85f, 1460f, 120000, isJdm = true, bodyType = VehicleBodyType.SPORTS, primaryColor = Color(0xFF2A9DF4), accentColor = Color(0xFFF2B705)),
        VehicleSpec("banshee", "Bravado Banshee", "Sports", 192f, 235f, 298f, 0.88f, 0.91f, 1490f, 160000, bodyType = VehicleBodyType.SPORTS, primaryColor = Color(0xFFF4F6F8), accentColor = Color(0xFF2563EB)),
        VehicleSpec("jester", "Dinka Jester", "Sports", 192f, 238f, 305f, 0.94f, 0.84f, 1480f, 180000, isJdm = true, bodyType = VehicleBodyType.SPORTS, primaryColor = Color(0xFFF4722B), accentColor = Color(0xFF181C24)),
        VehicleSpec("carbonizzare", "Grotti Carbonizzare", "Sports", 192f, 240f, 308f, 0.91f, 0.86f, 1540f, 195000, bodyType = VehicleBodyType.SPORTS, primaryColor = Color(0xFFB91C1C), accentColor = Color(0xFFF2B705)),

        // === SUPER (3) — 232 m/s ===
        VehicleSpec("turismo", "Grotti Turismo R", "Super", 232f, 276f, 340f, 0.96f, 0.82f, 1340f, 450000, bodyType = VehicleBodyType.SUPER, primaryColor = Color(0xFFE0282F), accentColor = Color(0xFF181C24)),
        VehicleSpec("zentorno", "Pegassi Zentorno", "Super", 232f, 286f, 350f, 0.97f, 0.83f, 1380f, 725000, bodyType = VehicleBodyType.SUPER, primaryColor = Color(0xFF181C24), accentColor = Color(0xFFF2B705)),
        VehicleSpec("adder", "Truffade Adder", "Super", 232f, 280f, 345f, 0.94f, 0.80f, 1680f, 750000, bodyType = VehicleBodyType.SUPER, primaryColor = Color(0xFF0EA5E9), accentColor = Color(0xFF12151B)),

        // === MOTORCYCLE (3) ===
        VehicleSpec("faggio", "Pegassi Faggio", "Motorcycle", 96f, 140f, 220f, 0.92f, 0.68f, 140f, 8000, bodyType = VehicleBodyType.MOTORCYCLE, primaryColor = Color(0xFFEC4899), accentColor = Color(0xFFF4F6F8)),
        VehicleSpec("akuma", "Dinka Akuma", "Motorcycle", 174f, 260f, 310f, 0.95f, 0.72f, 195f, 18000, bodyType = VehicleBodyType.MOTORCYCLE, primaryColor = Color(0xFF1EB980), accentColor = Color(0xFF12151B)),
        VehicleSpec("bati801", "Pegassi Bati 801", "Motorcycle", 188f, 275f, 325f, 0.96f, 0.75f, 205f, 25000, bodyType = VehicleBodyType.MOTORCYCLE, primaryColor = Color(0xFFE0282F), accentColor = Color(0xFFF4F6F8)),

        // === EMERGENCY (5) — jobLocked, never sold publicly ===
        VehicleSpec("police", "Police Cruiser", "Emergency", 168f, 208f, 280f, 0.90f, 0.84f, 1780f, 0, jobLocked = true, bodyType = VehicleBodyType.EMERGENCY, primaryColor = Color(0xFF12151B), accentColor = Color(0xFFF4F6F8), note = "Job-locked — preview via /veh police"),
        VehicleSpec("police2", "Police Cruiser (Buffalo)", "Emergency", 176f, 218f, 290f, 0.91f, 0.85f, 1820f, 0, jobLocked = true, bodyType = VehicleBodyType.EMERGENCY, primaryColor = Color(0xFF1E293B), accentColor = Color(0xFFF4F6F8), note = "Job-locked — preview via /veh police2"),
        VehicleSpec("sheriff", "Sheriff Cruiser", "Emergency", 166f, 204f, 275f, 0.89f, 0.84f, 1860f, 0, jobLocked = true, bodyType = VehicleBodyType.EMERGENCY, primaryColor = Color(0xFF78350F), accentColor = Color(0xFFF2B705), note = "Job-locked — preview via /veh sheriff"),
        VehicleSpec("ambulance", "Ambulance", "Emergency", 132f, 152f, 210f, 0.82f, 0.72f, 3100f, 0, jobLocked = true, bodyType = VehicleBodyType.EMERGENCY, primaryColor = Color(0xFFF4F6F8), accentColor = Color(0xFFE0282F), note = "Job-locked — preview via /veh ambulance"),
        VehicleSpec("firetruk", "Fire Truck", "Emergency", 118f, 130f, 190f, 0.78f, 0.65f, 6800f, 0, jobLocked = true, bodyType = VehicleBodyType.EMERGENCY, primaryColor = Color(0xFFDC2626), accentColor = Color(0xFFF4F6F8), note = "Job-locked — preview via /veh firetruk"),

        // === EXTRA 7 CLASSES (1 each -> exact 57 vehicles / 18 classes!) ===
        VehicleSpec("phantom", "JoBuilt Phantom Semi", "Semi", 108f, 108f, 175f, 0.76f, 0.62f, 8400f, 145000, bodyType = VehicleBodyType.SEMI, primaryColor = Color(0xFF475569), accentColor = Color(0xFFF2B705), note = "Hwy 1 Trans-Canada Hauler • 108 m/s"),
        VehicleSpec("mammatus", "JoBuilt Mammatus Plane", "Plane", 300f, 220f, 190f, 0.90f, 0.60f, 1180f, 480000, bodyType = VehicleBodyType.PLANE, primaryColor = Color(0xFFF4F6F8), accentColor = Color(0xFF2A9DF4), note = "YYC Air Class • 300 m/s"),
        VehicleSpec("bfinjection", "BF Injection Baja", "Off-Road", 142f, 178f, 235f, 0.88f, 0.88f, 1120f, 32000, bodyType = VehicleBodyType.PICKUP, primaryColor = Color(0xFF1EB980), accentColor = Color(0xFFF2B705), note = "Mount 770 Gravel & Snowline Rig"),
        VehicleSpec("stirlinggt", "Benefactor Stirling GT", "Classic", 172f, 198f, 255f, 0.89f, 0.87f, 1310f, 240000, bodyType = VehicleBodyType.SPORTS, primaryColor = Color(0xFFCBD5E1), accentColor = Color(0xFFE0282F), note = "Gullwing Heritage Grand Tourer"),
        VehicleSpec("zion", "Ubermacht Zion Coupe", "Coupe", 158f, 188f, 250f, 0.89f, 0.84f, 1490f, 52000, bodyType = VehicleBodyType.COUPE_JDM, primaryColor = Color(0xFF334155), accentColor = Color(0xFF38BDF8), note = "Downtown Commuter Coupe"),
        VehicleSpec("bus", "YYC Transit Bus", "Transit", 104f, 102f, 168f, 0.75f, 0.58f, 9200f, 95000, bodyType = VehicleBodyType.BUS, primaryColor = Color(0xFFF4F6F8), accentColor = Color(0xFFE0282F), note = "Route 301 BRT Heavy"),
        VehicleSpec("towtruck", "Calgary Tow Rig", "Service", 114f, 132f, 195f, 0.79f, 0.70f, 4200f, 62000, bodyType = VehicleBodyType.TOW, primaryColor = Color(0xFFF2B705), accentColor = Color(0xFF181C24), note = "403 Recovery Flatbed"),
    )

    val byModel: Map<String, VehicleSpec> = allVehicles.associateBy { it.modelName.lowercase() }

    val allClasses: List<String> = listOf("All", "JDM") + allVehicles.map { it.vehicleClass }.distinct().filter { it != "JDM" }

    val starterOwnedModels: Set<String> = setOf("280sx", "skylinegtr34", "sultan", "blista", "phantom", "rebel")
}
