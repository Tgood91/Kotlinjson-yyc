package com.example.ui

import android.app.Application
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.catalog.EpochSystem
import com.example.data.catalog.ShopWeaponCatalog
import com.example.data.catalog.VehicleCatalog
import com.example.data.catalog.WorldCatalog
import com.example.data.local.GameDatabase
import com.example.data.local.GameRepository
import com.example.data.local.PlayerSaveEntity
import com.example.data.local.WeaponLoadoutEntity
import com.example.data.model.BulletTracer
import com.example.data.model.CoverageTruth
import com.example.data.model.FloatingCallout
import com.example.data.model.HudToast
import com.example.data.model.MarketCommodity
import com.example.data.model.Particle
import com.example.data.model.PhoneTab
import com.example.data.model.RoadSegment
import com.example.data.model.ShopItem
import com.example.data.model.SkidMark
import com.example.data.model.TargetCrate
import com.example.data.model.TrafficCar
import com.example.data.model.VehicleSpec
import com.example.data.model.WeaponLoadout
import com.example.game.ControlInput
import com.example.game.PhysicsEngine
import com.example.ui.theme.BowCyan
import com.example.ui.theme.ChinookGold
import com.example.ui.theme.PrairieEmerald
import com.example.ui.theme.SignalOrange
import com.example.ui.theme.StampedeRed
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin
import kotlin.random.Random

data class WorldFrameState(
    val x: Float = WorldCatalog.SPAWN_X,
    val y: Float = WorldCatalog.SPAWN_Y,
    val vx: Float = 0f,
    val vy: Float = 0f,
    val heading: Float = 0f,
    val speedMs: Float = 0f,
    val driftIntensity: Float = 0f,
    val onSnow: Boolean = false,
    val nearMill: Boolean = false,
    val nearMillDepot: Boolean = false,
    val traffic: List<TrafficCar> = PhysicsEngine.initialTraffic(),
    val skidMarks: List<SkidMark> = emptyList(),
    val particles: List<Particle> = emptyList(),
    val tracers: List<BulletTracer> = emptyList(),
    val callouts: List<FloatingCallout> = emptyList(),
    val targetCrates: List<TargetCrate> = WorldCatalog.defaultTargetCrates(),
    val sirenPhase: Float = 0f,
    val recoilKick: Float = 0f,
    val muzzleFlashTimer: Float = 0f,
    val hitmarkerTimer: Float = 0f,
    val hitmarkerArmored: Boolean = false,
)

data class LedgerEntry(
    val id: Long,
    val label: String,
    val deltaSilver: Int,
    val channel: String, // "CASH", "BANK", "JOB", "MARKET"
    val note: String,
)

enum class VehiclePov(val label: String, val emoji: String) {
    CHASE("Chase", "🎥"),
    HOOD("Hood", "🏎️"),
    COCKPIT("Cockpit", "🕹️"),
}

enum class FootPov(val label: String, val emoji: String) {
    STREET("Street", "🚶"),
    TACTICAL("Tactical", "🛰️"),
    FIRST_PERSON("FPS", "👁️"),
}

data class GameUiState(
    val onTitleScreen: Boolean = true,
    val inVehicle: Boolean = false,
    val vehiclePov: VehiclePov = VehiclePov.COCKPIT,
    val footPov: FootPov = FootPov.FIRST_PERSON,
    val adsActive: Boolean = false,
    val steerVisual: Float = 0f,
    val currentVehicleModel: String = "skylinegtr34",
    val previewMode: Boolean = false,
    val hp: Float = 100f,
    val armor: Float = 65f,
    val hunger: Float = 86f,
    val energy: Float = 92f,
    val wantedHeat: Int = 0,
    val cash: Int = 85000,
    val bankSilver: Int = 285000,
    val currentQuadrant: String = "NW",
    val currentStreet: String = "Huntercrest Rd NW",
    val waypointX: Float? = -1490f,
    val waypointY: Float? = -1240f,
    val waypointLabel: String? = "Hollow Creek Mill ($145/log)",
    val coverage: CoverageTruth = CoverageTruth(),
    val segments: List<RoadSegment> = WorldCatalog.allRoadSegments,
    val coverageExpanded: Boolean = false,
    val phoneOpen: Boolean = false,
    val phoneHomeScreen: Boolean = true,
    val workbenchOpen: Boolean = false,
    val activePhoneTab: PhoneTab = PhoneTab.GARAGE,
    val epochOffset: Long = 0L,
    val epoch: EpochSystem.EpochSnapshot = EpochSystem.currentSnapshot(),
    val garageServiceUsedEpoch: Long = -1L,
    val ownedVehicles: Set<String> = VehicleCatalog.starterOwnedModels,
    val consoleLog: List<String> = listOf(
        "YYC Garage v1.0 • 57 vehicles / 18 classes loaded",
        "4hr Epochs (6/day) active • Try /workbench • /veh 280sx",
    ),
    val weaponLoadouts: Map<String, WeaponLoadout> = defaultWeaponLoadouts(),
    val ownedWeaponMods: Set<String> = emptySet(),
    val gearUpgradeTiers: Map<String, Int> = mapOf(
        "upgrade_teflon" to 0,
        "upgrade_recoil" to 0,
        "upgrade_fastmag" to 0,
        "upgrade_stamina" to 0,
    ),
    val equippedWeaponId: String = "draco_762",
    val shopItems: List<ShopItem> = ShopWeaponCatalog.defaultShopItems(),
    val marketCommodities: List<MarketCommodity> = ShopWeaponCatalog.defaultMarketCommodities(),
    val lumberApplied: Boolean = false,
    val onLumberDuty: Boolean = false,
    val carryingLog: Boolean = false,
    val logsDelivered: Int = 0,
    val jobLog: List<String> = listOf(
        "Hollow Creek Mill (Mount 770) — $145 / log",
        "Run /apply lumbermill then /duty to start hauling",
    ),
    val ledger: List<LedgerEntry> = listOf(
        LedgerEntry(1L, "Starter Bank Deposit", 285000, "BANK", "1 Silver = \$1 = \$0.005 eq. • 0 fee"),
        LedgerEntry(2L, "Wallet Cash", 85000, "CASH", "Huntington Hills spawn"),
    ),
    val snackCount: Int = 2,
    val toasts: List<HudToast> = emptyList(),
    val minimapZoom: Float = 1.0f,
    val minimapOffsetX: Float = 0f,
    val minimapOffsetY: Float = 0f,
    val soundSirenHint: Boolean = false,
) {
    val activeVehicle: VehicleSpec
        get() = VehicleCatalog.byModel[currentVehicleModel.lowercase()] ?: PhysicsEngine.defaultVehicle

    val garageServiceReady: Boolean
        get() = garageServiceUsedEpoch != epoch.absoluteEpoch
}

private fun defaultWeaponLoadouts(): Map<String, WeaponLoadout> = mapOf(
    "draco_762" to WeaponLoadout("draco_762", owned = true, ammoInMag = 32, reserveAmmo = 128),
    "carbine_223" to WeaponLoadout("carbine_223", owned = true, ammoInMag = 21, reserveAmmo = 84),
    "glizzy19" to WeaponLoadout("glizzy19", owned = true, ammoInMag = 18, reserveAmmo = 72),
)

class GameViewModel(application: Application) : AndroidViewModel(application) {

    private val repo = GameRepository(GameDatabase.getInstance(application).gameSaveDao())

    private val _uiState = MutableStateFlow(GameUiState())
    val uiState: StateFlow<GameUiState> = _uiState.asStateFlow()

    private val _worldFrame = MutableStateFlow(WorldFrameState())
    val worldFrame: StateFlow<WorldFrameState> = _worldFrame.asStateFlow()

    @Volatile
    private var controlInput = ControlInput()

    @Volatile
    private var firingHeld = false

    private var lastFireMs = 0L
    private var nextId = 10L
    private var saveTimer = 0f
    private var marketTimer = 0f
    private var heatCooldownTimer = 0f
    private var streetCheckTimer = 0f
    private var metabolismTimer = 0f
    private var epochTickTimer = 0f
    private var lastObservedEpoch = EpochSystem.currentSnapshot().absoluteEpoch
    private var prevRearX = WorldCatalog.SPAWN_X
    private var prevRearY = WorldCatalog.SPAWN_Y

    init {
        loadSavedGame()
        startGameLoop()
    }

    private fun loadSavedGame() {
        viewModelScope.launch {
            val saved = repo.loadSave()
            val owned = repo.loadOwnedVehicles()
            val drivenIds = repo.loadDrivenSegments()
            val loadouts = repo.loadWeaponLoadouts()

            if (saved != null) {
                val mergedOwned = if (owned.isEmpty()) VehicleCatalog.starterOwnedModels else owned + VehicleCatalog.starterOwnedModels
                val updatedSegments = WorldCatalog.allRoadSegments.map { seg ->
                    if (seg.id in drivenIds) seg.copy(isDriven = true) else seg
                }
                val mergedWeapons = defaultWeaponLoadouts().toMutableMap()
                for (w in loadouts) {
                    mergedWeapons[w.weaponId] = WeaponLoadout(
                        weaponId = w.weaponId,
                        owned = w.owned,
                        opticId = w.opticId,
                        muzzleId = w.muzzleId,
                        magId = w.magId,
                        gripId = w.gripId,
                        finishId = w.finishId,
                        ammoInMag = w.ammoInMag,
                        reserveAmmo = w.reserveAmmo,
                    )
                }
                val (quad, street) = WorldCatalog.quadrantAndStreetAt(saved.x, saved.y)
                _worldFrame.update {
                    it.copy(x = saved.x, y = saved.y, heading = saved.heading)
                }
                _uiState.update { state ->
                    state.copy(
                        inVehicle = saved.inVehicle,
                        currentVehicleModel = saved.currentVehicleModel,
                        hp = saved.hp,
                        armor = saved.armor,
                        hunger = saved.hunger,
                        energy = saved.energy,
                        cash = saved.cash,
                        bankSilver = saved.bankSilver,
                        currentQuadrant = quad,
                        currentStreet = street,
                        ownedVehicles = mergedOwned,
                        lumberApplied = saved.lumberApplied,
                        onLumberDuty = saved.onLumberDuty,
                        logsDelivered = saved.logsDelivered,
                        carryingLog = saved.carryingLog,
                        equippedWeaponId = saved.equippedWeaponId,
                        weaponLoadouts = mergedWeapons,
                        segments = updatedSegments,
                        coverage = CoverageTruth(
                            totalDriven = saved.totalDriven,
                            swDriven = saved.swDriven,
                            nwDriven = saved.nwDriven,
                            neDriven = saved.neDriven,
                            seDriven = saved.seDriven,
                            canadaDriven = saved.canadaDriven,
                            gpNsDriven = saved.gpNsDriven,
                            atlantaDriven = saved.atlantaDriven,
                        ),
                    )
                }
            }
        }
    }

    private fun startGameLoop() {
        viewModelScope.launch {
            var lastTime = System.nanoTime()
            while (true) {
                delay(16L) // ~60 FPS tick
                val now = System.nanoTime()
                val dt = ((now - lastTime) / 1_000_000_000f).coerceIn(0.005f, 0.05f)
                lastTime = now

                val ui = _uiState.value
                if (ui.onTitleScreen) continue

                tickSimulation(dt, ui)
            }
        }
    }

    private fun tickSimulation(dt: Float, ui: GameUiState) {
        val frame = _worldFrame.value
        val spec = ui.activeVehicle

        val res = if (ui.inVehicle) {
            PhysicsEngine.stepVehicle(frame.x, frame.y, frame.vx, frame.vy, frame.heading, spec, controlInput, dt)
        } else {
            PhysicsEngine.stepOnFoot(frame.x, frame.y, frame.heading, controlInput, dt)
        }

        // Skid marks & smoke / snow spray
        val newSkids = frame.skidMarks.toMutableList()
        val newParticles = PhysicsEngine.stepParticles(frame.particles, dt).toMutableList()
        val rearX = res.x - cos(res.heading) * 14f
        val rearY = res.y - sin(res.heading) * 14f

        if (ui.inVehicle && res.driftIntensity > 0.25f) {
            val rightX = -sin(res.heading) * 7f
            val rightY = cos(res.heading) * 7f
            newSkids.add(SkidMark(prevRearX + rightX, prevRearY + rightY, rearX + rightX, rearY + rightY, res.driftIntensity * 0.65f))
            newSkids.add(SkidMark(prevRearX - rightX, prevRearY - rightY, rearX - rightX, rearY - rightY, res.driftIntensity * 0.65f))
            if (Random.nextFloat() < 0.6f) {
                newParticles.add(
                    PhysicsEngine.makeSmokeParticle(
                        rearX,
                        rearY,
                        if (res.onSnow) Color(0xFFE2E8F0) else Color(0xFFCBD5E1),
                    )
                )
            }
        } else if (ui.inVehicle && res.onSnow && res.speedWorld > 50f && Random.nextFloat() < 0.3f) {
            newParticles.add(PhysicsEngine.makeSmokeParticle(rearX, rearY, Color(0xFFE2E8F0)))
        }
        prevRearX = rearX
        prevRearY = rearY

        val newCallouts = PhysicsEngine.stepCallouts(frame.callouts, dt).toMutableList()
        if (res.impactStrength > 0.3f) {
            newParticles.addAll(PhysicsEngine.makeSparkParticles(res.x, res.y, 7, ChinookGold))
            if (res.hitWater) {
                newCallouts.add(FloatingCallout(nextId++, res.x, res.y - 20f, "Use a Bridge!", BowCyan, 1.0f))
            }
        }

        // Traffic & Patrol AI
        val updatedTraffic = PhysicsEngine.stepTraffic(frame.traffic, res.x, res.y, ui.wantedHeat, dt)
        val updatedTracers = PhysicsEngine.stepTracers(frame.tracers, dt)
        val updatedCrates = PhysicsEngine.stepTargetCrates(frame.targetCrates, dt)

        // Fire held weapon (full-auto Draco ~600 rpm!)
        if (firingHeld) {
            val w = ShopWeaponCatalog.weapons.firstOrNull { it.id == ui.equippedWeaponId }
            val nowMs = System.currentTimeMillis()
            if (w != null && nowMs - lastFireMs >= w.fireRateMs) {
                fireWeaponInternal()
                lastFireMs = nowMs
            }
        }

        // Patrol heat bump check if speeding near patrol or colliding hard
        if (res.impactStrength > 0.72f && ui.wantedHeat < 2) {
            _uiState.update { it.copy(wantedHeat = (it.wantedHeat + 1).coerceAtMost(5)) }
            pushToast("🚨", "Heat increased! Patrol units alerted", StampedeRed)
            heatCooldownTimer = 0f
        }
        if (ui.wantedHeat > 0) {
            heatCooldownTimer += dt
            if (heatCooldownTimer > 12f) {
                heatCooldownTimer = 0f
                _uiState.update { it.copy(wantedHeat = (it.wantedHeat - 1).coerceAtLeast(0)) }
            }
        }

        // Automatic Lumber Mill pickup/drop loop when on duty!
        if (ui.onLumberDuty) {
            if (!ui.carryingLog && res.nearMountainMill) {
                _uiState.update { it.copy(carryingLog = true, waypointX = -1740f, waypointY = -1380f, waypointLabel = "Timber Drop Depot") }
                newCallouts.add(FloatingCallout(nextId++, res.x, res.y - 26f, "+1 LOG LOADED", ChinookGold, 1.5f))
                pushToast("🪵", "Loaded Mount 770 timber — deliver to Timber Drop Depot!", ChinookGold)
            } else if (ui.carryingLog && res.nearMillDepot) {
                val payout = 145
                _uiState.update {
                    it.copy(
                        carryingLog = false,
                        logsDelivered = it.logsDelivered + 1,
                        cash = it.cash + payout,
                        waypointX = -1490f,
                        waypointY = -1240f,
                        waypointLabel = "Hollow Creek Mill ($145/log)",
                        jobLog = (listOf("Delivered log #${it.logsDelivered + 1} • +\$145 Silver") + it.jobLog).take(8),
                        ledger = (listOf(LedgerEntry(nextId++, "Lumber Mill Log #${it.logsDelivered + 1}", payout, "JOB", "Hollow Creek, Mount 770")) + it.ledger).take(16),
                    )
                }
                newCallouts.add(FloatingCallout(nextId++, res.x, res.y - 26f, "+\$145 LOG", PrairieEmerald, 1.6f))
                pushToast("💰", "Hollow Creek payout: +\$145 (1 Silver = \$1)", PrairieEmerald)
            }
        }

        _worldFrame.value = frame.copy(
            x = res.x,
            y = res.y,
            vx = res.vx,
            vy = res.vy,
            heading = res.heading,
            speedMs = res.speedMsDisplay,
            driftIntensity = res.driftIntensity,
            onSnow = res.onSnow,
            nearMill = res.nearMountainMill,
            nearMillDepot = res.nearMillDepot,
            traffic = updatedTraffic,
            skidMarks = PhysicsEngine.stepSkids(newSkids, dt),
            particles = newParticles,
            tracers = updatedTracers,
            callouts = newCallouts,
            targetCrates = updatedCrates,
            sirenPhase = (frame.sirenPhase + dt * 8f) % (2f * PI.toFloat()),
            recoilKick = (frame.recoilKick - dt * 5.5f).coerceAtLeast(0f),
            muzzleFlashTimer = (frame.muzzleFlashTimer - dt).coerceAtLeast(0f),
            hitmarkerTimer = (frame.hitmarkerTimer - dt).coerceAtLeast(0f),
        )

        // Periodic quadrant/street + undriven segment discovery
        streetCheckTimer += dt
        if (streetCheckTimer >= 0.35f) {
            streetCheckTimer = 0f
            checkStreetAndCoverage(res.x, res.y)
        }

        // Gentle life metabolism tick (hunger / energy)
        metabolismTimer += dt
        if (metabolismTimer >= 4.0f) {
            metabolismTimer = 0f
            val staminaTier = _uiState.value.gearUpgradeTiers["upgrade_stamina"] ?: 0
            val staminaScale = (1f - staminaTier * 0.15f).coerceAtLeast(0.45f)
            val draining = if (res.speedWorld > 20f || controlInput.sprint) 0.55f else 0.18f
            _uiState.update { state ->
                val newHunger = (state.hunger - draining).coerceAtLeast(10f)
                val newEnergy = (state.energy - ((if (controlInput.sprint) 1.4f else 0.25f) * staminaScale)).coerceAtLeast(12f)
                val newHp = if (newHunger <= 12f) (state.hp - 0.5f).coerceAtLeast(15f) else state.hp
                state.copy(hunger = newHunger, energy = newEnergy, hp = newHp)
            }
        }

        // Dynamic .marketplace economy tick every 9s
        marketTimer += dt
        if (marketTimer >= 9.0f) {
            marketTimer = 0f
            tickDynamicMarket()
        }

        // 4-Hour Epoch Clock tick (6 epochs per day)
        epochTickTimer += dt
        if (epochTickTimer >= 1.0f) {
            epochTickTimer = 0f
            val snap = EpochSystem.currentSnapshot(epochOffset = _uiState.value.epochOffset)
            if (snap.absoluteEpoch != lastObservedEpoch) {
                lastObservedEpoch = snap.absoluteEpoch
                handleEpochRollover(snap)
            } else {
                _uiState.update { it.copy(epoch = snap) }
            }
        }

        // Autosave position & coverage every 5s
        saveTimer += dt
        if (saveTimer >= 5.0f) {
            saveTimer = 0f
            persistGameState()
        }
    }

    private fun handleEpochRollover(snap: EpochSystem.EpochSnapshot) {
        _uiState.update { state ->
            val restockedShops = state.shopItems.map { it.copy(currentStock = it.maxStock) }
            state.copy(
                epoch = snap,
                shopItems = restockedShops,
                ledger = (listOf(LedgerEntry(nextId++, "Epoch Roll ${snap.shortLabel}", 0, "MARKET", "Shops 100% • Garage bay reset")) + state.ledger).take(16),
            )
        }
        tickDynamicMarket()
        pushToast("⏱️", "${snap.fullLabel} • Garages & Shops refreshed!", ChinookGold)
        appendConsole("[EPOCH ${snap.shortLabel}] ${snap.windowLabel} — Garage bay & shops refreshed!")
    }

    fun advanceEpochSim() {
        val nextOffset = _uiState.value.epochOffset + 1L
        val snap = EpochSystem.currentSnapshot(epochOffset = nextOffset)
        lastObservedEpoch = snap.absoluteEpoch
        _uiState.update { it.copy(epochOffset = nextOffset) }
        handleEpochRollover(snap)
    }

    fun useGarageEpochService() {
        val state = _uiState.value
        if (!state.garageServiceReady) {
            pushToast("⏱️", "Garage tune already used in ${state.epoch.shortLabel} (${state.epoch.countdownText})", ChinookGold)
            return
        }
        _uiState.update {
            it.copy(
                garageServiceUsedEpoch = it.epoch.absoluteEpoch,
                hp = (it.hp + 25f).coerceAtMost(100f),
                armor = (it.armor + 20f).coerceAtMost(100f),
                energy = 100f,
                ledger = (listOf(LedgerEntry(nextId++, "Garage Tune (${it.epoch.shortLabel})", 0, "BANK", "Free 4hr epoch bay service")) + it.ledger).take(16),
            )
        }
        appendConsole("Garage bay service complete for ${state.epoch.shortLabel}! Next free tune in ${state.epoch.countdownText}")
        pushToast("🔧", "Garage ${state.epoch.shortLabel} Tune Complete! HP/Armor/Stamina topped", PrairieEmerald)
    }

    fun toggleWorkbench(open: Boolean? = null) {
        _uiState.update {
            val next = open ?: !it.workbenchOpen
            it.copy(workbenchOpen = next, phoneOpen = if (next) false else it.phoneOpen)
        }
    }

    private fun checkStreetAndCoverage(x: Float, y: Float) {
        val (quad, street) = WorldCatalog.quadrantAndStreetAt(x, y)
        val state = _uiState.value

        var updatedSegments = state.segments
        var cov = state.coverage
        var discoveredName: String? = null

        for (i in state.segments.indices) {
            val seg = state.segments[i]
            if (!seg.isDriven) {
                val dist = WorldCatalog.pointToSegmentDistance(x, y, seg.x1, seg.y1, seg.x2, seg.y2)
                if (dist <= seg.width * 0.9f + 22f) {
                    val m = updatedSegments.toMutableList()
                    m[i] = seg.copy(isDriven = true)
                    updatedSegments = m
                    discoveredName = seg.name
                    cov = when (seg.countBucket) {
                        "NW" -> cov.copy(totalDriven = (cov.totalDriven + 1).coerceAtMost(cov.totalSegments), calgaryDriven = (cov.calgaryDriven + 1).coerceAtMost(cov.calgaryTotal), nwDriven = (cov.nwDriven + 1).coerceAtMost(cov.nwTotal))
                        "NE" -> cov.copy(totalDriven = (cov.totalDriven + 1).coerceAtMost(cov.totalSegments), calgaryDriven = (cov.calgaryDriven + 1).coerceAtMost(cov.calgaryTotal), neDriven = (cov.neDriven + 1).coerceAtMost(cov.neTotal))
                        "SE" -> cov.copy(totalDriven = (cov.totalDriven + 1).coerceAtMost(cov.totalSegments), calgaryDriven = (cov.calgaryDriven + 1).coerceAtMost(cov.calgaryTotal), seDriven = (cov.seDriven + 1).coerceAtMost(cov.seTotal))
                        "CANADA" -> cov.copy(totalDriven = (cov.totalDriven + 1).coerceAtMost(cov.totalSegments), canadaDriven = (cov.canadaDriven + 1).coerceAtMost(cov.canadaTotal))
                        "GP_NS" -> cov.copy(totalDriven = (cov.totalDriven + 1).coerceAtMost(cov.totalSegments), gpNsDriven = (cov.gpNsDriven + 1).coerceAtMost(cov.gpNsTotal))
                        else -> cov.copy(totalDriven = (cov.totalDriven + 1).coerceAtMost(cov.totalSegments))
                    }
                    viewModelScope.launch { repo.markSegmentDriven(seg.id) }
                    break
                }
            }
        }

        if (discoveredName != null) {
            pushToast("🏁", "Mapped $discoveredName • ${cov.totalDriven}/${cov.totalSegments} (${cov.pctText})", ChinookGold)
            _uiState.update { it.copy(segments = updatedSegments, coverage = cov, currentQuadrant = quad, currentStreet = street) }
            persistGameState()
        } else if (quad != state.currentQuadrant || street != state.currentStreet) {
            _uiState.update { it.copy(currentQuadrant = quad, currentStreet = street) }
        }
    }

    private fun tickDynamicMarket() {
        _uiState.update { state ->
            val updated = state.marketCommodities.map { c ->
                val swingPct = (Random.nextFloat() * 0.14f) - 0.07f
                val target = (c.currentPrice * (1f + swingPct)).toInt()
                val clamped = target.coerceIn((c.basePrice * 0.65f).toInt(), (c.basePrice * 1.45f).toInt())
                c.copy(
                    previousPrice = c.currentPrice,
                    currentPrice = clamped,
                    history = (c.history + clamped).takeLast(12),
                )
            }
            state.copy(marketCommodities = updated)
        }
    }

    fun startFromTitle() {
        _uiState.update { it.copy(onTitleScreen = false) }
        // Aim straight toward Huntington Hills target crates on launch so FPS feels instant!
        _worldFrame.update { it.copy(x = -310f, y = -980f, heading = -0.35f) }
        pushToast("🎯", "FPS Mode • Drag screen to aim • Tap 🚗 for R34/280SX", StampedeRed)
    }

    fun onLookDrag(deltaX: Float) {
        val sens = if (_uiState.value.adsActive) 0.0042f else 0.0075f
        _worldFrame.update { it.copy(heading = it.heading + deltaX * sens) }
    }

    fun toggleAds() {
        _uiState.update { it.copy(adsActive = !it.adsActive) }
    }

    fun setControls(input: ControlInput) {
        controlInput = input
        val nextSteer = if (kotlin.math.abs(input.steer) > 0.02f) input.steer else input.joyX
        if (kotlin.math.abs(nextSteer - _uiState.value.steerVisual) > 0.05f) {
            _uiState.update { it.copy(steerVisual = nextSteer) }
        }
    }

    fun cyclePov() {
        val state = _uiState.value
        if (state.inVehicle) {
            val vals = VehiclePov.entries
            val next = vals[(vals.indexOf(state.vehiclePov) + 1) % vals.size]
            _uiState.update { it.copy(vehiclePov = next) }
            pushToast(next.emoji, "Vehicle P.O.V.: ${next.label}", BowCyan)
        } else {
            val vals = FootPov.entries
            val next = vals[(vals.indexOf(state.footPov) + 1) % vals.size]
            _uiState.update { it.copy(footPov = next) }
            pushToast(next.emoji, "On-Foot P.O.V.: ${next.label}", BowCyan)
        }
    }

    fun setFiring(held: Boolean) {
        firingHeld = held
        if (held) {
            fireWeaponInternal()
            lastFireMs = System.currentTimeMillis()
        }
    }

    fun toggleVehicleEntry() {
        _uiState.update { it.copy(inVehicle = !it.inVehicle) }
        val st = _uiState.value
        if (st.inVehicle) {
            pushToast(st.vehiclePov.emoji, "Entered ${st.activeVehicle.displayName} (${st.vehiclePov.label} POV)", BowCyan)
        } else {
            pushToast(st.footPov.emoji, "On foot — ${st.footPov.label} POV • Weapon ready", BowCyan)
        }
    }

    fun toggleCoverageExpanded() {
        _uiState.update { it.copy(coverageExpanded = !it.coverageExpanded) }
    }

    fun togglePhone(open: Boolean? = null, tab: PhoneTab? = null, showHome: Boolean = false) {
        _uiState.update {
            val nextOpen = open ?: !it.phoneOpen
            it.copy(
                phoneOpen = nextOpen,
                phoneHomeScreen = showHome && tab == null,
                activePhoneTab = tab ?: it.activePhoneTab,
            )
        }
    }

    fun showPhoneHome() {
        _uiState.update { it.copy(phoneHomeScreen = true) }
    }

    fun selectPhoneTab(tab: PhoneTab) {
        _uiState.update { it.copy(activePhoneTab = tab, phoneHomeScreen = false) }
    }

    fun adjustMinimapZoom(delta: Float) {
        _uiState.update { it.copy(minimapZoom = (it.minimapZoom + delta).coerceIn(0.6f, 2.6f)) }
    }

    fun panMinimap(dx: Float, dy: Float) {
        _uiState.update {
            it.copy(
                minimapOffsetX = (it.minimapOffsetX + dx).coerceIn(-600f, 600f),
                minimapOffsetY = (it.minimapOffsetY + dy).coerceIn(-600f, 600f),
            )
        }
    }

    fun recenterMinimap() {
        _uiState.update { it.copy(minimapOffsetX = 0f, minimapOffsetY = 0f, minimapZoom = 1.0f) }
    }

    fun setWaypoint(x: Float, y: Float, label: String) {
        _uiState.update { it.copy(waypointX = x, waypointY = y, waypointLabel = label, coverageExpanded = false) }
        pushToast("📍", "GPS set: $label", ChinookGold)
    }

    fun clearWaypoint() {
        _uiState.update { it.copy(waypointX = null, waypointY = null, waypointLabel = null) }
    }

    // === Garage / Vehicles Commands ===
    fun spawnVehicle(model: String, preview: Boolean = false) {
        val spec = VehicleCatalog.byModel[model.lowercase()]
        if (spec == null) {
            appendConsole("Unknown model '$model'. Try /cars")
            return
        }
        val state = _uiState.value
        if (!preview && spec.jobLocked) {
            appendConsole("${spec.displayName} is job-locked. Use /veh ${spec.modelName} to preview.")
            pushToast("🚨", "Job-locked — previewing ${spec.modelName}", SignalOrange)
            _uiState.update { it.copy(currentVehicleModel = spec.modelName, inVehicle = true, previewMode = true) }
            return
        }
        if (!preview && spec.modelName !in state.ownedVehicles) {
            appendConsole("You don't own '${spec.modelName}'. Use /buyveh ${spec.modelName} (\$${spec.priceSilver}) or /veh ${spec.modelName}")
            return
        }
        _uiState.update { it.copy(currentVehicleModel = spec.modelName, inVehicle = true, previewMode = preview) }
        appendConsole(if (preview) "[PREVIEW] ${spec.displayName} (${spec.modelName}) — glitch-check mode (not saved)" else "Spawned ${spec.displayName} (${spec.speedMs.toInt()} m/s)")
        pushToast(if (spec.isJdm) "🇯🇵" else "🚗", "${if (preview) "Preview: " else ""}${spec.displayName}", if (spec.isJdm) Color(0xFF8C52FF) else BowCyan)
        persistGameState()
    }

    fun buyVehicle(model: String) {
        val spec = VehicleCatalog.byModel[model.lowercase()]
        if (spec == null) {
            appendConsole("Unknown model '$model'.")
            return
        }
        if (spec.jobLocked) {
            appendConsole("${spec.displayName} is Emergency job-locked (not for public sale). Preview with /veh ${spec.modelName}")
            pushToast("🚫", "Emergency vehicle — job-locked", StampedeRed)
            return
        }
        val state = _uiState.value
        if (spec.modelName in state.ownedVehicles) {
            appendConsole("Already owned! Spawning ${spec.displayName}.")
            spawnVehicle(spec.modelName, preview = false)
            return
        }
        if (state.bankSilver < spec.priceSilver) {
            appendConsole("Insufficient bank Silver! Need \$${spec.priceSilver} (you have \$${state.bankSilver}).")
            pushToast("💸", "Need \$${spec.priceSilver} bank Silver", StampedeRed)
            return
        }
        _uiState.update {
            it.copy(
                bankSilver = it.bankSilver - spec.priceSilver,
                ownedVehicles = it.ownedVehicles + spec.modelName,
                currentVehicleModel = spec.modelName,
                inVehicle = true,
                previewMode = false,
                ledger = (listOf(LedgerEntry(nextId++, "Bought ${spec.displayName}", -spec.priceSilver, "BANK", "0 fee • /buyveh ${spec.modelName}")) + it.ledger).take(16),
            )
        }
        viewModelScope.launch { repo.addOwnedVehicle(spec.modelName) }
        appendConsole("Purchased ${spec.displayName} for \$${spec.priceSilver} Silver (bank)!")
        pushToast("🎉", "Owned & spawned: ${spec.displayName}", PrairieEmerald)
        persistGameState()
    }

    fun runGarageCommand(raw: String) {
        val cmd = raw.trim()
        if (cmd.isEmpty()) return
        appendConsole("> $cmd")
        val parts = cmd.split(Regex("\\s+"))
        when (parts[0].lowercase()) {
            "/garage" -> {
                val owned = _uiState.value.ownedVehicles.sorted().joinToString(", ")
                appendConsole("Garage (${_uiState.value.ownedVehicles.size}): $owned")
            }
            "/cars" -> {
                val sample = VehicleCatalog.allVehicles.take(8).joinToString(" | ") { "${it.modelName} (\$${it.priceSilver})" }
                appendConsole("Catalog (${VehicleCatalog.allVehicles.size}/18 classes): $sample ...")
            }
            "/buyveh" -> {
                if (parts.size < 2) appendConsole("Usage: /buyveh <model>") else buyVehicle(parts[1])
            }
            "/spawnveh" -> {
                if (parts.size < 2) appendConsole("Usage: /spawnveh <model>") else spawnVehicle(parts[1], preview = false)
            }
            "/veh" -> {
                if (parts.size < 2) appendConsole("Usage: /veh <model>") else spawnVehicle(parts[1], preview = true)
            }
            "/phone" -> {
                togglePhone(open = true, showHome = true)
                appendConsole("Opened 403/YYC /phone HUD")
            }
            "/pov" -> {
                cyclePov()
            }
            "/workbench" -> {
                toggleWorkbench(open = true)
                appendConsole("Opened Weapon Workbench")
            }
            "/epoch" -> {
                val ep = _uiState.value.epoch
                appendConsole("${ep.fullLabel} • Window ${ep.windowLabel} • Next in ${ep.countdownText}")
            }
            else -> appendConsole("Commands: /workbench • /epoch • /phone • /pov • /garage • /cars • /buyveh <m> • /veh <m>")
        }
    }

    private fun appendConsole(line: String) {
        _uiState.update { it.copy(consoleLog = (listOf(line) + it.consoleLog).take(6)) }
    }

    // === Lumber Mill Job Commands ===
    fun runJobCommand(raw: String) {
        val cmd = raw.trim().lowercase()
        when {
            cmd == "/apply lumbermill" -> {
                _uiState.update {
                    it.copy(
                        lumberApplied = true,
                        jobLog = (listOf("Accepted at Hollow Creek Mill (Mount 770) • \$145/log") + it.jobLog).take(8),
                    )
                }
                pushToast("🌲", "Hired at Hollow Creek Mill! Run /duty", PrairieEmerald)
                persistGameState()
            }
            cmd == "/duty" -> {
                if (!_uiState.value.lumberApplied) {
                    _uiState.update {
                        it.copy(jobLog = (listOf("Run /apply lumbermill first!") + it.jobLog).take(8))
                    }
                    pushToast("⚠️", "Apply first: /apply lumbermill", ChinookGold)
                    return
                }
                val nextDuty = !_uiState.value.onLumberDuty
                _uiState.update {
                    it.copy(
                        onLumberDuty = nextDuty,
                        waypointX = if (nextDuty) -1490f else it.waypointX,
                        waypointY = if (nextDuty) -1240f else it.waypointY,
                        waypointLabel = if (nextDuty) "Hollow Creek Mill ($145/log)" else it.waypointLabel,
                        jobLog = (listOf(if (nextDuty) "ON DUTY — head to Hollow Creek Mill (-1490, -1240)" else "OFF DUTY") + it.jobLog).take(8),
                    )
                }
                pushToast("🪵", if (nextDuty) "Lumber Mill ON DUTY (\$145/log)" else "Clocked off shift", ChinookGold)
                persistGameState()
            }
            else -> {
                _uiState.update { it.copy(jobLog = (listOf("Commands: /apply lumbermill • /duty") + it.jobLog).take(8)) }
            }
        }
    }

    fun quickDeliverLogShift() {
        val state = _uiState.value
        if (!state.lumberApplied) runJobCommand("/apply lumbermill")
        if (!_uiState.value.onLumberDuty) runJobCommand("/duty")
        val payout = 145
        _uiState.update {
            it.copy(
                logsDelivered = it.logsDelivered + 1,
                cash = it.cash + payout,
                energy = (it.energy - 6f).coerceAtLeast(15f),
                hunger = (it.hunger - 4f).coerceAtLeast(15f),
                jobLog = (listOf("Quick chop #${it.logsDelivered + 1} • +\$145 Silver") + it.jobLog).take(8),
                ledger = (listOf(LedgerEntry(nextId++, "Lumber Mill Log #${it.logsDelivered + 1}", payout, "JOB", "Hollow Creek, Mount 770")) + it.ledger).take(16),
            )
        }
        pushToast("🪵", "Log processed at Hollow Creek: +\$145", PrairieEmerald)
        persistGameState()
    }

    // === Weapons & Customizer ===
    fun equipWeapon(id: String) {
        _uiState.update { it.copy(equippedWeaponId = id) }
        val w = ShopWeaponCatalog.weapons.firstOrNull { it.id == id }
        if (w != null) pushToast("🎯", "Equipped ${w.name} (${w.caliber})", StampedeRed)
    }

    fun installWeaponMod(weaponId: String, modId: String) {
        val mod = ShopWeaponCatalog.weaponMods.firstOrNull { it.id == modId } ?: return
        val state = _uiState.value
        val loadout = state.weaponLoadouts[weaponId] ?: return
        val alreadySelected = when (mod.slot) {
            "Optic" -> loadout.opticId == modId
            "Muzzle" -> loadout.muzzleId == modId
            "Mag" -> loadout.magId == modId
            "Grip" -> loadout.gripId == modId
            "Finish" -> loadout.finishId == modId
            else -> false
        }
        if (alreadySelected) return

        val ownedKey = "$weaponId:$modId"
        val isOwned = mod.priceSilver == 0 || ownedKey in state.ownedWeaponMods
        val charge = if (isOwned) 0 else mod.priceSilver

        if (charge > 0 && state.bankSilver < charge) {
            pushToast("💸", "Need \$$charge bank Silver for ${mod.label}", StampedeRed)
            return
        }
        val updatedLoadout = when (mod.slot) {
            "Optic" -> loadout.copy(opticId = modId)
            "Muzzle" -> loadout.copy(muzzleId = modId)
            "Mag" -> loadout.copy(magId = modId)
            "Grip" -> loadout.copy(gripId = modId)
            "Finish" -> loadout.copy(finishId = modId)
            else -> loadout
        }
        _uiState.update {
            it.copy(
                bankSilver = it.bankSilver - charge,
                ownedWeaponMods = it.ownedWeaponMods + ownedKey,
                weaponLoadouts = it.weaponLoadouts + (weaponId to updatedLoadout),
                ledger = if (charge > 0) (listOf(LedgerEntry(nextId++, "Mod: ${mod.label}", -charge, "BANK", weaponId)) + it.ledger).take(16) else it.ledger,
            )
        }
        viewModelScope.launch {
            repo.persistWeaponLoadout(
                WeaponLoadoutEntity(
                    updatedLoadout.weaponId,
                    updatedLoadout.owned,
                    updatedLoadout.opticId,
                    updatedLoadout.muzzleId,
                    updatedLoadout.magId,
                    updatedLoadout.gripId,
                    updatedLoadout.finishId,
                    updatedLoadout.ammoInMag,
                    updatedLoadout.reserveAmmo,
                )
            )
        }
        pushToast(if (charge > 0) "🔧" else "✅", if (charge > 0) "Bought & equipped ${mod.label}" else "Equipped ${mod.label}", BowCyan)
    }

    fun upgradeGear(upgradeId: String) {
        val def = ShopWeaponCatalog.gearUpgrades.firstOrNull { it.id == upgradeId } ?: return
        val state = _uiState.value
        val curTier = state.gearUpgradeTiers[upgradeId] ?: 0
        if (curTier >= def.maxTier) return
        val cost = def.baseCostSilver + curTier * def.costStepSilver
        if (state.bankSilver < cost) {
            pushToast("💸", "Need \$$cost bank Silver for ${def.name}", StampedeRed)
            return
        }
        val nextTier = curTier + 1
        val newArmor = if (upgradeId == "upgrade_teflon") (state.armor + 15f).coerceAtMost(100f) else state.armor
        val newLoadouts = if (upgradeId == "upgrade_fastmag") {
            state.weaponLoadouts.mapValues { (_, l) -> l.copy(reserveAmmo = l.reserveAmmo + 24) }
        } else {
            state.weaponLoadouts
        }
        _uiState.update {
            it.copy(
                bankSilver = it.bankSilver - cost,
                armor = newArmor,
                weaponLoadouts = newLoadouts,
                gearUpgradeTiers = it.gearUpgradeTiers + (upgradeId to nextTier),
                ledger = (listOf(LedgerEntry(nextId++, "Gear T$nextTier: ${def.name}", -cost, "BANK", "Workbench upgrade")) + it.ledger).take(16),
            )
        }
        pushToast(def.emoji, "${def.name} upgraded to T$nextTier/${def.maxTier}!", PrairieEmerald)
    }

    fun reloadWeapon() {
        val state = _uiState.value
        val w = ShopWeaponCatalog.weapons.firstOrNull { it.id == state.equippedWeaponId } ?: return
        val loadout = state.weaponLoadouts[w.id] ?: return
        val extBonus = ShopWeaponCatalog.weaponMods.firstOrNull { it.id == loadout.magId }?.magBonus ?: 0
        val cap = w.baseMagSize + extBonus
        val need = (cap - loadout.ammoInMag).coerceAtLeast(0)
        if (need == 0 || loadout.reserveAmmo <= 0) return
        val take = minOf(need, loadout.reserveAmmo)
        val updated = loadout.copy(ammoInMag = loadout.ammoInMag + take, reserveAmmo = loadout.reserveAmmo - take)
        _uiState.update { it.copy(weaponLoadouts = it.weaponLoadouts + (w.id to updated)) }
        pushToast("🔄", "Reloaded ${w.name} (${updated.ammoInMag}/$cap)", ChinookGold)
    }

    private fun fireWeaponInternal() {
        val state = _uiState.value
        val w = ShopWeaponCatalog.weapons.firstOrNull { it.id == state.equippedWeaponId } ?: return
        val loadout = state.weaponLoadouts[w.id] ?: return
        if (loadout.ammoInMag <= 0) {
            reloadWeapon()
            return
        }
        val updated = loadout.copy(ammoInMag = loadout.ammoInMag - 1)
        _uiState.update { it.copy(weaponLoadouts = it.weaponLoadouts + (w.id to updated)) }

        val frame = _worldFrame.value
        val range = 290f
        val endX = frame.x + cos(frame.heading) * range
        val endY = frame.y + sin(frame.heading) * range

        val finishColor = ShopWeaponCatalog.weaponMods.firstOrNull { it.id == loadout.finishId }?.finishColor ?: ChinookGold
        val tracerColor = if (finishColor == Color(0xFF1F2937)) ChinookGold else finishColor

        val callouts = frame.callouts.toMutableList()
        val particles = frame.particles.toMutableList()
        var hitAny = false
        // Mod-adjusted recoil factor
        val opticMod = ShopWeaponCatalog.weaponMods.firstOrNull { it.id == loadout.opticId }
        val muzzleMod = ShopWeaponCatalog.weaponMods.firstOrNull { it.id == loadout.muzzleId }
        val gripMod = ShopWeaponCatalog.weaponMods.firstOrNull { it.id == loadout.gripId }
        val recoilTier = state.gearUpgradeTiers["upgrade_recoil"] ?: 0
        val recoilScale = (1f + (opticMod?.recoilDelta ?: 0f) + (muzzleMod?.recoilDelta ?: 0f) + (gripMod?.recoilDelta ?: 0f) - recoilTier * 0.10f).coerceIn(0.32f, 1.1f)
        val adsScale = if (state.adsActive) 0.55f else 1f
        val kickAmt = (0.75f * recoilScale * adsScale)

        var hitArmored = false
        val newCrates = frame.targetCrates.map { crate ->
            if (crate.hp <= 0) return@map crate
            val dist = WorldCatalog.pointToSegmentDistance(crate.x, crate.y, frame.x, frame.y, endX, endY)
            if (dist < (if (state.adsActive) 44f else 36f) && !hitAny) {
                hitAny = true
                hitArmored = crate.armored
                // Exact weapon card damage vs Teflon reduction (NEVER deletes damage!)
                val dmg = PhysicsEngine.calculateWeaponDamage(w.damageHp, w.damageVsTeflon, crate.armored)
                val newHp = crate.hp - dmg
                callouts.add(
                    FloatingCallout(
                        nextId++,
                        crate.x,
                        crate.y - 24f,
                        if (crate.armored) "-$dmg TEFLON" else "-$dmg HP",
                        if (crate.armored) BowCyan else StampedeRed,
                        1.1f,
                    )
                )
                particles.addAll(PhysicsEngine.makeSparkParticles(crate.x, crate.y, 6, if (crate.armored) BowCyan else SignalOrange))
                if (newHp <= 0) {
                    _uiState.update { it.copy(cash = it.cash + 40) }
                    pushToast("🎯", "Target down! +\$40 bonus", PrairieEmerald)
                    crate.copy(hp = 0, respawnTimer = 5f)
                } else {
                    crate.copy(hp = newHp)
                }
            } else crate
        }

        _worldFrame.update {
            it.copy(
                tracers = it.tracers + BulletTracer(frame.x, frame.y, endX, endY, 0.09f, tracerColor),
                targetCrates = newCrates,
                callouts = callouts,
                particles = particles,
                recoilKick = (it.recoilKick + kickAmt).coerceAtMost(1.3f),
                muzzleFlashTimer = 0.06f,
                hitmarkerTimer = if (hitAny) 0.18f else it.hitmarkerTimer,
                hitmarkerArmored = if (hitAny) hitArmored else it.hitmarkerArmored,
            )
        }
    }

    // === Standalone Shops SDK (80% restock rule) ===
    fun buyShopItem(itemId: String) {
        val state = _uiState.value
        val idx = state.shopItems.indexOfFirst { it.id == itemId }
        if (idx < 0) return
        val item = state.shopItems[idx]

        val canPayBank = state.bankSilver >= item.priceSilver
        val canPayCash = state.cash >= item.priceSilver
        val payWithBank = when (item.paymentMode) {
            "BANK" -> if (canPayBank) true else { pushToast("💸", "Requires \$${item.priceSilver} bank Silver", StampedeRed); return }
            "CASH" -> if (canPayCash) false else { pushToast("💸", "Requires \$${item.priceSilver} cash", StampedeRed); return }
            else -> if (canPayCash) false else if (canPayBank) true else { pushToast("💸", "Insufficient funds (\$${item.priceSilver})", StampedeRed); return }
        }

        // Apply item effects
        var newHp = state.hp
        var newArmor = state.armor
        var newHunger = state.hunger
        var newEnergy = state.energy
        var newSnacks = state.snackCount
        val newLoadouts = state.weaponLoadouts.toMutableMap()

        if (item.category == "FOOD") {
            newHunger = (newHunger + item.hungerRestore).coerceAtMost(100f)
            newEnergy = (newEnergy + item.energyRestore).coerceAtMost(100f)
            newHp = (newHp + item.hpRestore).coerceAtMost(100f)
            newSnacks = (newSnacks + 1).coerceAtMost(9)
        } else {
            newHp = (newHp + item.hpRestore).coerceAtMost(100f)
            newEnergy = (newEnergy + item.energyRestore).coerceAtMost(100f)
        }
        if (item.armorGrant > 0f) {
            newArmor = (newArmor + item.armorGrant).coerceAtMost(100f)
        }
        if (item.ammoGrant > 0) {
            val eq = newLoadouts[state.equippedWeaponId]
            if (eq != null) {
                newLoadouts[state.equippedWeaponId] = eq.copy(reserveAmmo = eq.reserveAmmo + item.ammoGrant)
            }
        }

        // Apply exact 80% restock rule: when stock drops to <= 20% (i.e. >= 80% sold), auto-restock to 100%!
        var nextStock = (item.currentStock - 1).coerceAtLeast(0)
        var restocked = false
        val soldPct = ((item.maxStock - nextStock) * 100f) / item.maxStock.coerceAtLeast(1)
        if (soldPct >= 80f) {
            nextStock = item.maxStock
            restocked = true
        }

        val updatedItems = state.shopItems.toMutableList()
        updatedItems[idx] = item.copy(currentStock = nextStock)

        val heatBump = if (item.shopId == "underground_broker") (state.wantedHeat + 1).coerceAtMost(5) else state.wantedHeat

        _uiState.update {
            it.copy(
                bankSilver = if (payWithBank) it.bankSilver - item.priceSilver else it.bankSilver,
                cash = if (!payWithBank) it.cash - item.priceSilver else it.cash,
                hp = newHp,
                armor = newArmor,
                hunger = newHunger,
                energy = newEnergy,
                snackCount = newSnacks,
                wantedHeat = heatBump,
                weaponLoadouts = newLoadouts,
                shopItems = updatedItems,
                ledger = (listOf(LedgerEntry(nextId++, item.name, -item.priceSilver, if (payWithBank) "BANK" else "CASH", "0 fee • 1 Silver = \$1")) + it.ledger).take(16),
            )
        }

        pushToast(item.emoji, "Bought ${item.name} (-\$${item.priceSilver})", PrairieEmerald)
        if (restocked) {
            pushToast("📦", "80% Restock Rule triggered: ${item.name} refilled to 100%!", ChinookGold)
        }
        persistGameState()
    }

    fun eatQuickSnack() {
        val state = _uiState.value
        if (state.snackCount <= 0) {
            pushToast("🍔", "No snacks left — visit Tanaz-tummy Express!", ChinookGold)
            return
        }
        _uiState.update {
            it.copy(
                snackCount = it.snackCount - 1,
                hunger = (it.hunger + 38f).coerceAtMost(100f),
                energy = (it.energy + 28f).coerceAtMost(100f),
                hp = (it.hp + 16f).coerceAtMost(100f),
            )
        }
        pushToast("🍔", "Ate ration • Hunger/Energy/HP restored!", PrairieEmerald)
    }

    // === Dynamic .marketplace Economy (0 fee, 0 spread) ===
    fun buyCommodity(commodityId: String) {
        val state = _uiState.value
        val idx = state.marketCommodities.indexOfFirst { it.id == commodityId }
        if (idx < 0) return
        val c = state.marketCommodities[idx]
        if (state.bankSilver < c.currentPrice) {
            pushToast("💸", "Need \$${c.currentPrice} bank Silver", StampedeRed)
            return
        }
        val list = state.marketCommodities.toMutableList()
        list[idx] = c.copy(ownedQty = c.ownedQty + 1)
        _uiState.update {
            it.copy(
                bankSilver = it.bankSilver - c.currentPrice,
                marketCommodities = list,
                ledger = (listOf(LedgerEntry(nextId++, "Buy 1x ${c.name}", -c.currentPrice, "MARKET", "Zero fee • Zero spread")) + it.ledger).take(16),
            )
        }
        pushToast(c.emoji, "Bought 1x ${c.name} @ \$${c.currentPrice}", BowCyan)
    }

    fun sellCommodity(commodityId: String) {
        val state = _uiState.value
        val idx = state.marketCommodities.indexOfFirst { it.id == commodityId }
        if (idx < 0) return
        val c = state.marketCommodities[idx]
        if (c.ownedQty <= 0) return
        val list = state.marketCommodities.toMutableList()
        list[idx] = c.copy(ownedQty = c.ownedQty - 1)
        _uiState.update {
            it.copy(
                bankSilver = it.bankSilver + c.currentPrice,
                marketCommodities = list,
                ledger = (listOf(LedgerEntry(nextId++, "Sell 1x ${c.name}", c.currentPrice, "MARKET", "Zero fee • Zero spread")) + it.ledger).take(16),
            )
        }
        pushToast("💰", "Sold 1x ${c.name} @ +\$${c.currentPrice}", PrairieEmerald)
    }

    fun triggerHonkOrSiren() {
        val isEmergency = _uiState.value.activeVehicle.jobLocked
        pushToast(if (isEmergency) "🚨" else "📯", if (isEmergency) "Calgary Siren ACTIVE" else "Honk! 403 YYC", if (isEmergency) StampedeRed else ChinookGold)
    }

    fun teleportToWaypoint() {
        val ui = _uiState.value
        val wx = ui.waypointX ?: return
        val wy = ui.waypointY ?: return
        _worldFrame.update { it.copy(x = wx, y = wy, vx = 0f, vy = 0f) }
        checkStreetAndCoverage(wx, wy)
        pushToast("⚡", "Fast-traveled to ${ui.waypointLabel ?: "waypoint"}", BowCyan)
        persistGameState()
    }

    private fun pushToast(emoji: String, msg: String, accent: Color) {
        val id = nextId++
        val toast = HudToast(id, emoji, msg, accent)
        _uiState.update { it.copy(toasts = (listOf(toast) + it.toasts).take(2)) }
        viewModelScope.launch {
            delay(3200L)
            _uiState.update { st -> st.copy(toasts = st.toasts.filterNot { it.id == id }) }
        }
    }

    fun persistGameState() {
        val st = _uiState.value
        val fr = _worldFrame.value
        viewModelScope.launch {
            repo.persistSave(
                PlayerSaveEntity(
                    id = 1,
                    x = fr.x,
                    y = fr.y,
                    heading = fr.heading,
                    inVehicle = st.inVehicle,
                    currentVehicleModel = st.currentVehicleModel,
                    hp = st.hp,
                    armor = st.armor,
                    hunger = st.hunger,
                    energy = st.energy,
                    cash = st.cash,
                    bankSilver = st.bankSilver,
                    lumberApplied = st.lumberApplied,
                    onLumberDuty = st.onLumberDuty,
                    logsDelivered = st.logsDelivered,
                    carryingLog = st.carryingLog,
                    equippedWeaponId = st.equippedWeaponId,
                    totalDriven = st.coverage.totalDriven,
                    swDriven = st.coverage.swDriven,
                    nwDriven = st.coverage.nwDriven,
                    neDriven = st.coverage.neDriven,
                    seDriven = st.coverage.seDriven,
                    canadaDriven = st.coverage.canadaDriven,
                    gpNsDriven = st.coverage.gpNsDriven,
                    atlantaDriven = st.coverage.atlantaDriven,
                )
            )
        }
    }

    override fun onCleared() {
        persistGameState()
        super.onCleared()
    }
}
