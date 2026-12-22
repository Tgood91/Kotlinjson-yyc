package com.example.game

import androidx.compose.ui.graphics.Color
import com.example.data.catalog.VehicleCatalog
import com.example.data.catalog.WorldCatalog
import com.example.data.model.BulletTracer
import com.example.data.model.FloatingCallout
import com.example.data.model.Particle
import com.example.data.model.SkidMark
import com.example.data.model.TargetCrate
import com.example.data.model.TrafficCar
import com.example.data.model.VehicleBodyType
import com.example.data.model.VehicleSpec
import com.example.ui.theme.BowCyan
import com.example.ui.theme.ChinookGold
import com.example.ui.theme.PrairieEmerald
import com.example.ui.theme.SignalOrange
import com.example.ui.theme.StampedeRed
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.min
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.random.Random

data class ControlInput(
    val steer: Float = 0f,       // -1 left .. +1 right
    val throttle: Float = 0f,    // 0..1
    val brake: Float = 0f,       // 0..1 (reverses when slow)
    val drift: Boolean = false,
    val joyX: Float = 0f,        // on-foot / optional steer
    val joyY: Float = 0f,        // on-foot / optional move
    val sprint: Boolean = false,
)

data class PhysicsStepResult(
    val x: Float,
    val y: Float,
    val vx: Float,
    val vy: Float,
    val heading: Float,
    val speedWorld: Float,
    val speedMsDisplay: Float,
    val driftIntensity: Float,
    val impactStrength: Float,
    val hitWater: Boolean,
    val onSnow: Boolean,
    val nearMountainMill: Boolean,
    val nearMillDepot: Boolean,
    val hitPatrol: Boolean,
)

object PhysicsEngine {

    // World scale maps authentic class m/s into crisp, controllable phone open-world speed
    // e.g., Super 232 m/s -> ~435 world units/s, Compact 120 m/s -> ~265 world units/s
    private fun maxWorldSpeed(spec: VehicleSpec): Float = 140f + spec.speedMs * 1.32f

    fun stepVehicle(
        x: Float,
        y: Float,
        vx: Float,
        vy: Float,
        heading: Float,
        spec: VehicleSpec,
        input: ControlInput,
        dt: Float,
    ): PhysicsStepResult {
        val isPlane = spec.bodyType == VehicleBodyType.PLANE
        val fwdX = cos(heading)
        val fwdY = sin(heading)
        val rightX = -fwdY
        val rightY = fwdX

        var forwardVel = vx * fwdX + vy * fwdY
        var lateralVel = vx * rightX + vy * rightY

        val maxSpeed = maxWorldSpeed(spec)
        val onSnow = x < -1450f && y > -150f && !isPlane

        // Combine touch pedals with joystick fallback
        val throttle = if (input.throttle > 0.01f) input.throttle else (-input.joyY).coerceAtLeast(0f)
        val brake = if (input.brake > 0.01f) input.brake else input.joyY.coerceAtLeast(0f)
        val steerInput = when {
            abs(input.steer) > 0.02f -> input.steer
            abs(input.joyX) > 0.05f -> input.joyX
            else -> 0f
        }

        // Throttle & brake acceleration
        if (throttle > 0f) {
            val gearPunch = if (abs(forwardVel) < maxSpeed * 0.35f) 1.25f else 1.0f
            forwardVel += spec.accelRate * throttle * gearPunch * dt
        }
        if (brake > 0f) {
            if (forwardVel > 22f) {
                forwardVel -= spec.brakeRate * brake * dt
            } else {
                forwardVel -= spec.accelRate * 0.58f * brake * dt
            }
        }

        // Natural rolling resistance + air drag
        val drag = if (isPlane) 0.25f else 0.52f
        val rolling = if (throttle < 0.05f && brake < 0.05f) 1.05f else 0.1f
        forwardVel *= (1f - (drag + rolling * 0.55f) * dt).coerceIn(0.6f, 1f)
        if (abs(forwardVel) < 4f && throttle < 0.05f && brake < 0.05f) forwardVel = 0f

        forwardVel = forwardVel.coerceIn(-maxSpeed * 0.38f, maxSpeed)

        // Steering response scales realistically with speed (planes turn wider at high speed)
        val speedRatio = (abs(forwardVel) / 140f).coerceIn(0f, 1f)
        val turnBase = when (spec.bodyType) {
            VehicleBodyType.MOTORCYCLE -> 3.4f
            VehicleBodyType.SEMI, VehicleBodyType.BUS -> 1.7f
            VehicleBodyType.PLANE -> 1.85f
            else -> 2.75f
        }
        val driftBoost = if (input.drift) 1.38f else 1.0f
        val dirSign = if (forwardVel >= -5f) 1f else -1f
        val newHeading = heading + steerInput * turnBase * driftBoost * speedRatio * dirSign * dt

        // Lateral friction — lower when drifting or on Coquihalla snow!
        val snowGripMod = if (onSnow) 0.42f else 1.0f
        val driftGripMod = if (input.drift) (1f - spec.driftFactor * 0.72f) else 1.0f
        val lateralGrip = (if (isPlane) 6.0f else (8.5f * spec.handlingGrip)) * snowGripMod * driftGripMod
        lateralVel *= (1f - lateralGrip * dt).coerceIn(0.05f, 0.99f)

        val nFwdX = cos(newHeading)
        val nFwdY = sin(newHeading)
        val nRightX = -nFwdY
        val nRightY = nFwdX

        var newVx = nFwdX * forwardVel + nRightX * lateralVel
        var newVy = nFwdY * forwardVel + nRightY * lateralVel

        var nx = x + newVx * dt
        var ny = y + newVy * dt

        // World bounds
        val pad = 40f
        if (nx < WorldCatalog.WORLD_MIN_X + pad) { nx = WorldCatalog.WORLD_MIN_X + pad; newVx = -newVx * 0.35f }
        if (nx > WorldCatalog.WORLD_MAX_X - pad) { nx = WorldCatalog.WORLD_MAX_X - pad; newVx = -newVx * 0.35f }
        if (ny < WorldCatalog.WORLD_MIN_Y + pad) { ny = WorldCatalog.WORLD_MIN_Y + pad; newVy = -newVy * 0.35f }
        if (ny > WorldCatalog.WORLD_MAX_Y - pad) { ny = WorldCatalog.WORLD_MAX_Y - pad; newVy = -newVy * 0.35f }

        var impact = 0f
        var hitWater = false

        // Collisions (planes fly over buildings & rivers!)
        if (!isPlane) {
            val carRadius = if (spec.bodyType == VehicleBodyType.SEMI || spec.bodyType == VehicleBodyType.BUS) 24f else 15f
            for (b in WorldCatalog.buildings) {
                val nearestX = nx.coerceIn(b.x, b.x + b.w)
                val nearestY = ny.coerceIn(b.y, b.y + b.h)
                val dx = nx - nearestX
                val dy = ny - nearestY
                val dist = hypot(dx, dy)
                if (dist < carRadius) {
                    val pushX: Float
                    val pushY: Float
                    if (dist > 0.001f) {
                        pushX = dx / dist
                        pushY = dy / dist
                    } else {
                        pushX = -nFwdX
                        pushY = -nFwdY
                    }
                    nx += pushX * (carRadius - dist + 1f)
                    ny += pushY * (carRadius - dist + 1f)
                    val speed = hypot(newVx, newVy)
                    if (speed > 45f) {
                        impact = (speed / 280f).coerceIn(0.1f, 1.0f)
                    }
                    newVx = (newVx * -0.28f) + pushX * 35f
                    newVy = (newVy * -0.28f) + pushY * 35f
                }
            }

            // River barrier (only bridges allow crossing)
            if (WorldCatalog.isInBowRiver(nx, ny) || WorldCatalog.isInElbowRiver(nx, ny)) {
                hitWater = true
                nx = x - newVx * dt * 1.1f
                ny = y - newVy * dt * 1.1f
                newVx = -newVx * 0.25f
                newVy = -newVy * 0.25f
                impact = maxOf(impact, 0.35f)
            }
        }

        val speedWorld = hypot(newVx, newVy)
        val speedMsDisplay = (speedWorld / maxWorldSpeed(spec)).coerceIn(0f, 1.05f) * spec.speedMs
        val driftIntensity = when {
            isPlane -> 0f
            speedWorld < 60f -> 0f
            input.drift && abs(steerInput) > 0.1f -> 1f
            abs(lateralVel) > 36f -> (abs(lateralVel) / 140f).coerceIn(0f, 1f)
            else -> 0f
        }

        val nearMill = hypot(nx - (-1490f), ny - (-1240f)) < 120f
        val nearDepot = hypot(nx - (-1740f), ny - (-1380f)) < 120f

        return PhysicsStepResult(
            x = nx,
            y = ny,
            vx = newVx,
            vy = newVy,
            heading = newHeading,
            speedWorld = speedWorld,
            speedMsDisplay = speedMsDisplay,
            driftIntensity = driftIntensity,
            impactStrength = impact,
            hitWater = hitWater,
            onSnow = onSnow,
            nearMountainMill = nearMill,
            nearMillDepot = nearDepot,
            hitPatrol = false,
        )
    }

    fun stepOnFoot(
        x: Float,
        y: Float,
        heading: Float,
        input: ControlInput,
        dt: Float,
    ): PhysicsStepResult {
        val mag = hypot(input.joyX, input.joyY).coerceIn(0f, 1f)
        val speed = if (input.sprint) 168f else 108f
        val vx = if (mag > 0.08f) (input.joyX / mag) * speed * mag else 0f
        val vy = if (mag > 0.08f) (input.joyY / mag) * speed * mag else 0f
        val newHeading = if (mag > 0.1f) atan2(vy, vx) else heading

        var nx = (x + vx * dt).coerceIn(WorldCatalog.WORLD_MIN_X + 30f, WorldCatalog.WORLD_MAX_X - 30f)
        var ny = (y + vy * dt).coerceIn(WorldCatalog.WORLD_MIN_Y + 30f, WorldCatalog.WORLD_MAX_Y - 30f)

        // Building collisions
        for (b in WorldCatalog.buildings) {
            if (nx in (b.x - 10f)..(b.x + b.w + 10f) && ny in (b.y - 10f)..(b.y + b.h + 10f)) {
                nx = x
                ny = y
            }
        }
        val hitWater = WorldCatalog.isInBowRiver(nx, ny) || WorldCatalog.isInElbowRiver(nx, ny)
        if (hitWater) {
            nx = x
            ny = y
        }
        val onSnow = nx < -1450f && ny > -150f

        return PhysicsStepResult(
            x = nx,
            y = ny,
            vx = vx,
            vy = vy,
            heading = newHeading,
            speedWorld = hypot(vx, vy),
            speedMsDisplay = hypot(vx, vy) / 28f,
            driftIntensity = 0f,
            impactStrength = 0f,
            hitWater = hitWater,
            onSnow = onSnow,
            nearMountainMill = hypot(nx - (-1490f), ny - (-1240f)) < 110f,
            nearMillDepot = hypot(nx - (-1740f), ny - (-1380f)) < 110f,
            hitPatrol = false,
        )
    }

    fun initialTraffic(): List<TrafficCar> = listOf(
        TrafficCar(1, -400f, -780f, 0f, 92f, Color(0xFF94A3B8), true, -780f, 1f),
        TrafficCar(2, 600f, -580f, PI.toFloat(), 108f, Color(0xFF38BDF8), true, -580f, -1f),
        TrafficCar(3, -120f, -340f, 0f, 138f, Color(0xFFF4F6F8), true, -340f, 1f),
        TrafficCar(4, 900f, -340f, PI.toFloat(), 144f, Color(0xFFE0282F), true, -340f, -1f),
        TrafficCar(5, 1040f, -900f, (PI / 2).toFloat(), 165f, Color(0xFFF2B705), false, 1040f, 1f),
        TrafficCar(6, 1040f, 700f, (-PI / 2).toFloat(), 158f, Color(0xFF1EB980), false, 1040f, -1f),
        TrafficCar(7, 0f, -500f, (PI / 2).toFloat(), 86f, Color(0xFFCBD5E1), false, 0f, 1f),
        TrafficCar(8, -540f, 500f, (-PI / 2).toFloat(), 96f, Color(0xFFF4722B), false, -540f, -1f),
        TrafficCar(9, 240f, 240f, 0f, 88f, Color(0xFF64748B), true, 240f, 1f),
        TrafficCar(10, -200f, 520f, PI.toFloat(), 98f, Color(0xFF8C52FF), true, 520f, -1f),
        TrafficCar(11, 180f, 1050f, (PI / 2).toFloat(), 120f, Color(0xFFEF4444), false, 180f, 1f),
        TrafficCar(12, 600f, 920f, 0f, 130f, Color(0xFF2A9DF4), true, 920f, 1f),
        // Two ambient patrol cars that pursue when Wanted Heat > 0
        TrafficCar(99, 420f, -180f, 0f, 118f, Color(0xFF1E293B), true, -180f, 1f, isPatrol = true),
        TrafficCar(100, -140f, 380f, 0f, 122f, Color(0xFF1E293B), true, 380f, -1f, isPatrol = true),
    )

    fun stepTraffic(
        cars: List<TrafficCar>,
        playerX: Float,
        playerY: Float,
        wantedHeat: Int,
        dt: Float,
    ): List<TrafficCar> {
        return cars.map { car ->
            if (car.isPatrol && wantedHeat > 0) {
                val dx = playerX - car.x
                val dy = playerY - car.y
                val dist = hypot(dx, dy).coerceAtLeast(1f)
                val chaseSpeed = (128f + wantedHeat * 22f)
                if (dist > 60f) {
                    val nx = car.x + (dx / dist) * chaseSpeed * dt
                    val ny = car.y + (dy / dist) * chaseSpeed * dt
                    // Avoid driving straight through deep river if not on bridge
                    val safeX = if (WorldCatalog.isInBowRiver(nx, ny)) car.x else nx
                    val safeY = if (WorldCatalog.isInBowRiver(nx, ny)) car.y else ny
                    car.copy(x = safeX, y = safeY, heading = atan2(dy, dx), speed = chaseSpeed)
                } else {
                    car
                }
            } else {
                var nx = car.x + cos(car.heading) * car.speed * dt
                var ny = car.y + sin(car.heading) * car.speed * dt
                if (car.isHorizontal) {
                    if (nx > 1900f) nx = -1800f
                    if (nx < -1900f) nx = 1800f
                } else {
                    if (ny > 1900f) ny = -1700f
                    if (ny < -1800f) ny = 1800f
                }
                car.copy(x = nx, y = ny)
            }
        }
    }

    fun makeSparkParticles(x: Float, y: Float, count: Int, color: Color = ChinookGold): List<Particle> {
        return List(count) {
            val ang = Random.nextFloat() * (2f * PI.toFloat())
            val spd = 40f + Random.nextFloat() * 140f
            Particle(
                x = x,
                y = y,
                vx = cos(ang) * spd,
                vy = sin(ang) * spd,
                life = 0.25f + Random.nextFloat() * 0.25f,
                maxLife = 0.5f,
                size = 2.5f + Random.nextFloat() * 3f,
                color = color,
            )
        }
    }

    fun makeSmokeParticle(x: Float, y: Float, color: Color = Color(0xFFD1D5DB)): Particle {
        return Particle(
            x = x + (Random.nextFloat() - 0.5f) * 8f,
            y = y + (Random.nextFloat() - 0.5f) * 8f,
            vx = (Random.nextFloat() - 0.5f) * 18f,
            vy = (Random.nextFloat() - 0.5f) * 18f,
            life = 0.55f,
            maxLife = 0.55f,
            size = 5f + Random.nextFloat() * 5f,
            color = color,
        )
    }

    fun stepParticles(list: List<Particle>, dt: Float): List<Particle> {
        return list.mapNotNull { p ->
            val nl = p.life - dt
            if (nl <= 0f) null else p.copy(x = p.x + p.vx * dt, y = p.y + p.vy * dt, life = nl)
        }
    }

    fun stepSkids(list: List<SkidMark>, dt: Float): List<SkidMark> {
        val trimmed = if (list.size > 160) list.takeLast(160) else list
        return trimmed.mapNotNull { s ->
            val na = s.alpha - dt * 0.08f
            if (na <= 0.03f) null else s.copy(alpha = na)
        }
    }

    fun stepTracers(list: List<BulletTracer>, dt: Float): List<BulletTracer> {
        return list.mapNotNull { t ->
            val nl = t.life - dt
            if (nl <= 0f) null else t.copy(life = nl)
        }
    }

    fun stepCallouts(list: List<FloatingCallout>, dt: Float): List<FloatingCallout> {
        return list.mapNotNull { c ->
            val nl = c.life - dt
            if (nl <= 0f) null else c.copy(y = c.y - 26f * dt, life = nl)
        }
    }

    fun stepTargetCrates(list: List<TargetCrate>, dt: Float): List<TargetCrate> {
        return list.map { c ->
            if (c.hp <= 0) {
                val nt = c.respawnTimer - dt
                if (nt <= 0f) c.copy(hp = c.maxHp, respawnTimer = 0f) else c.copy(respawnTimer = nt)
            } else {
                c
            }
        }
    }

    fun distanceBetween(x1: Float, y1: Float, x2: Float, y2: Float): Float {
        val dx = x2 - x1
        val dy = y2 - y1
        return sqrt(dx * dx + dy * dy)
    }

    // Teflon Armour damage reduction formula: Armour reduces damage, NEVER deletes it!
    fun calculateWeaponDamage(baseHpDmg: Int, vsTeflonDmg: Int, targetHasTeflon: Boolean): Int {
        return if (targetHasTeflon) vsTeflonDmg.coerceAtLeast(1) else baseHpDmg.coerceAtLeast(1)
    }

    fun gearForSpeed(speedMs: Float, maxMs: Float): String {
        if (speedMs < 2f) return "N"
        val ratio = (speedMs / maxMs.coerceAtLeast(1f)).coerceIn(0f, 1f)
        return when {
            ratio < 0.18f -> "1"
            ratio < 0.36f -> "2"
            ratio < 0.54f -> "3"
            ratio < 0.72f -> "4"
            ratio < 0.88f -> "5"
            else -> "6"
        }
    }

    val defaultVehicle: VehicleSpec
        get() = VehicleCatalog.byModel["skylinegtr34"] ?: VehicleCatalog.allVehicles.first()
}
