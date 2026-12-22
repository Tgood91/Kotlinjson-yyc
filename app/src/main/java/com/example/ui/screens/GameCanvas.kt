package com.example.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.nativeCanvas
import com.example.data.catalog.WorldCatalog
import com.example.data.model.BuildingBlock
import com.example.data.model.RoadSegment
import com.example.data.model.VehicleBodyType
import com.example.data.model.VehicleSpec
import com.example.ui.FootPov
import com.example.ui.GameUiState
import com.example.ui.VehiclePov
import com.example.ui.WorldFrameState
import com.example.ui.theme.AlleyPaved
import com.example.ui.theme.AsphaltBlack
import com.example.ui.theme.AsphaltBorder
import com.example.ui.theme.AsphaltElevated
import com.example.ui.theme.BowCyan
import com.example.ui.theme.BowWater
import com.example.ui.theme.BowWaterEdge
import com.example.ui.theme.BrickDistrict
import com.example.ui.theme.BuildingRoof
import com.example.ui.theme.BuildingWall
import com.example.ui.theme.ChalkWhite
import com.example.ui.theme.ChinookGold
import com.example.ui.theme.DowntownGlass
import com.example.ui.theme.DowntownRoof
import com.example.ui.theme.GrassFoothills
import com.example.ui.theme.GrassPark
import com.example.ui.theme.MountainRock
import com.example.ui.theme.PrairieEmerald
import com.example.ui.theme.RoadAsphalt
import com.example.ui.theme.RoadHighway
import com.example.ui.theme.SnowPeak
import com.example.ui.theme.StampedeRed
import com.example.ui.theme.TimberYard
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun GameCanvas(
    ui: GameUiState,
    frame: WorldFrameState,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier.fillMaxSize()) {
        // Dedicated true forward-facing First-Person Shooter view when on-foot in FPS P.O.V.!
        if (!ui.inVehicle && ui.footPov == FootPov.FIRST_PERSON) {
            drawTrueFirstPersonShooterView(ui, frame)
            return@Canvas
        }

        val cx = size.width / 2f
        val isHeadingUp = ui.inVehicle && (ui.vehiclePov == VehiclePov.HOOD || ui.vehiclePov == VehiclePov.COCKPIT)
        val cy = when {
            ui.inVehicle && ui.vehiclePov == VehiclePov.COCKPIT -> size.height * 0.62f
            ui.inVehicle && ui.vehiclePov == VehiclePov.HOOD -> size.height * 0.68f
            else -> size.height * 0.48f
        }
        val camX = frame.x
        val camY = frame.y
        val speedZoomOut = (frame.speedMs / 320f).coerceIn(0f, 0.24f)
        val zoom = when {
            ui.inVehicle && ui.vehiclePov == VehiclePov.COCKPIT -> 1.18f
            ui.inVehicle && ui.vehiclePov == VehiclePov.HOOD -> 1.32f
            ui.inVehicle && ui.activeVehicle.bodyType == VehicleBodyType.PLANE -> 0.68f
            ui.inVehicle -> (0.98f - speedZoomOut).coerceAtLeast(0.72f)
            ui.footPov == FootPov.STREET -> 1.24f
            else -> 0.62f
        }

        val worldRotDeg = if (isHeadingUp) -(frame.heading * 180f / PI.toFloat()) - 90f else 0f

        fun sx(wx: Float) = cx + (wx - camX) * zoom
        fun sy(wy: Float) = cy + (wy - camY) * zoom

        // 1. Large-scale Calgary prairie/foothills base (flat color — zero gradients/tiling)
        drawRect(color = GrassFoothills, size = size)

        rotate(degrees = worldRotDeg, pivot = Offset(cx, cy)) {
            // Procedural foothills green ridges & park patches (large non-tiling world-scale polygons)
            drawTerrainRegions(::sx, ::sy, zoom)

            // 2. Bow & Elbow Rivers (with bridge gaps overlaid right after)
            drawRivers(::sx, ::sy, zoom)

            // 3. Drivable road network (alleys -> streets -> highways -> bridges -> undriven highlights)
            drawRoads(ui.segments, ::sx, ::sy, zoom)

            // 4. Tire skid marks
            for (skid in frame.skidMarks) {
                drawLine(
                    color = Color.Black.copy(alpha = skid.alpha * 0.75f),
                    start = Offset(sx(skid.x1), sy(skid.y1)),
                    end = Offset(sx(skid.x2), sy(skid.y2)),
                    strokeWidth = 3.5f * zoom,
                    cap = StrokeCap.Round,
                )
            }

            // 5. GPS Waypoint route dashed line
            val wx = ui.waypointX
            val wy = ui.waypointY
            if (wx != null && wy != null) {
                drawLine(
                    color = ChinookGold.copy(alpha = 0.85f),
                    start = Offset(sx(frame.x), sy(frame.y)),
                    end = Offset(sx(wx), sy(wy)),
                    strokeWidth = 4f,
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(18f, 14f), 0f),
                )
                val pulse = 14f + (sin(frame.sirenPhase * 0.7f) * 4f)
                drawCircle(
                    color = ChinookGold.copy(alpha = 0.3f),
                    radius = pulse * 1.8f,
                    center = Offset(sx(wx), sy(wy)),
                )
                drawCircle(
                    color = ChinookGold,
                    radius = 9f,
                    center = Offset(sx(wx), sy(wy)),
                    style = Stroke(width = 3f),
                )
            }

            // 6. World POIs (Shops, Lumber Mill, Garage, Market, Target Range)
            drawPois(::sx, ::sy, zoom)

            // 7. PG-13 Range target crates
            for (crate in frame.targetCrates) {
                if (crate.hp <= 0) continue
                val tx = sx(crate.x)
                val ty = sy(crate.y)
                val sz = 20f * zoom
                drawRect(
                    color = if (crate.armored) BowCyan else StampedeRed,
                    topLeft = Offset(tx - sz / 2f, ty - sz / 2f),
                    size = Size(sz, sz),
                )
                drawRect(
                    color = Color.White,
                    topLeft = Offset(tx - sz / 2f, ty - sz / 2f),
                    size = Size(sz, sz),
                    style = Stroke(width = 2f),
                )
                val frac = crate.hp.toFloat() / crate.maxHp.toFloat()
                drawRect(
                    color = AsphaltBlack,
                    topLeft = Offset(tx - sz / 2f, ty - sz / 2f - 7f),
                    size = Size(sz, 4f),
                )
                drawRect(
                    color = if (crate.armored) BowCyan else PrairieEmerald,
                    topLeft = Offset(tx - sz / 2f, ty - sz / 2f - 7f),
                    size = Size(sz * frac, 4f),
                )
            }

            // 8. Traffic & Patrol Cars
            for (car in frame.traffic) {
                val px = sx(car.x)
                val py = sy(car.y)
                if (!isHeadingUp && (px < -120f || px > size.width + 120f || py < -120f || py > size.height + 120f)) continue
                drawTrafficVehicle(px, py, car.heading, car.color, car.isPatrol, frame.sirenPhase, zoom)
            }

            // 9. Weapon bullet tracers
            for (t in frame.tracers) {
                drawLine(
                    color = t.color.copy(alpha = (t.life / 0.09f).coerceIn(0f, 1f)),
                    start = Offset(sx(t.x1), sy(t.y1)),
                    end = Offset(sx(t.x2), sy(t.y2)),
                    strokeWidth = 3.5f,
                    cap = StrokeCap.Round,
                )
            }

            // 10. Player Vehicle or On-Foot character (hidden when inside Cockpit/FPS visor)
            val playerScreenX = sx(frame.x)
            val playerScreenY = sy(frame.y)
            if (ui.inVehicle && ui.vehiclePov == VehiclePov.CHASE) {
                drawPlayerVehicle(
                    cx = playerScreenX,
                    cy = playerScreenY,
                    heading = frame.heading,
                    spec = ui.activeVehicle,
                    sirenPhase = frame.sirenPhase,
                    carryingLog = ui.carryingLog,
                    zoom = zoom,
                )
            } else if (!ui.inVehicle && ui.footPov != FootPov.FIRST_PERSON) {
                drawOnFootPlayer(playerScreenX, playerScreenY, frame.heading, ui.armor > 10f, zoom)
            }

            // 11. Particles (drift smoke, Coquihalla snow spray, impact sparks)
            for (p in frame.particles) {
                val alpha = (p.life / p.maxLife).coerceIn(0f, 1f)
                drawCircle(
                    color = p.color.copy(alpha = alpha * 0.85f),
                    radius = p.size * zoom * (1f + (1f - alpha) * 0.8f),
                    center = Offset(sx(p.x), sy(p.y)),
                )
            }

            // 12. Pseudo-3D extruded buildings (Downtown towers + Calgary Tower + Brick + Mill)
            for (b in WorldCatalog.buildings) {
                drawPseudo3DBuilding(b, camX, camY, ::sx, ::sy, zoom, size.width, size.height)
            }

            // 13. Floating world callouts
            if (frame.callouts.isNotEmpty()) {
                val paint = android.graphics.Paint().apply {
                    textSize = 30f
                    isFakeBoldText = true
                    textAlign = android.graphics.Paint.Align.CENTER
                    isAntiAlias = true
                }
                for (c in frame.callouts) {
                    paint.color = android.graphics.Color.argb(
                        (c.life.coerceIn(0f, 1f) * 255).toInt(),
                        (c.color.red * 255).toInt(),
                        (c.color.green * 255).toInt(),
                        (c.color.blue * 255).toInt(),
                    )
                    drawContext.canvas.nativeCanvas.drawText(c.text, sx(c.x), sy(c.y), paint)
                }
            }
        }

        // === Screen-Space P.O.V. Overlays ===
        if (ui.inVehicle && ui.vehiclePov == VehiclePov.COCKPIT) {
            drawCockpitOverlay(ui, frame)
        } else if (ui.inVehicle && ui.vehiclePov == VehiclePov.HOOD) {
            drawHoodCamOverlay(ui.activeVehicle)
        } else if (!ui.inVehicle && ui.footPov == FootPov.FIRST_PERSON) {
            drawFirstPersonFootOverlay(ui)
        }
    }
}

private fun DrawScope.drawCockpitOverlay(ui: GameUiState, frame: WorldFrameState) {
    val w = size.width
    val h = size.height
    val spec = ui.activeVehicle

    // Hood visible through windshield
    val hoodTop = h * 0.64f
    drawRect(color = spec.primaryColor, topLeft = Offset(w * 0.14f, hoodTop), size = Size(w * 0.72f, h * 0.14f))
    if (spec.isJdm) {
        drawRect(color = spec.accentColor, topLeft = Offset(w * 0.44f, hoodTop), size = Size(w * 0.12f, h * 0.12f))
    }

    // A-pillars (left/right windshield frame)
    val leftPillar = Path().apply {
        moveTo(0f, 0f)
        lineTo(w * 0.08f, 0f)
        lineTo(w * 0.02f, h * 0.74f)
        lineTo(0f, h * 0.74f)
        close()
    }
    val rightPillar = Path().apply {
        moveTo(w, 0f)
        lineTo(w * 0.92f, 0f)
        lineTo(w * 0.98f, h * 0.74f)
        lineTo(w, h * 0.74f)
        close()
    }
    drawPath(leftPillar, color = Color(0xFF0E1117))
    drawPath(rightPillar, color = Color(0xFF0E1117))

    // Dashboard bezel
    val dashTop = h * 0.72f
    drawRect(color = Color(0xFF151922), topLeft = Offset(0f, dashTop), size = Size(w, h - dashTop))
    drawLine(color = AsphaltBorder, start = Offset(0f, dashTop), end = Offset(w, dashTop), strokeWidth = 4f)

    // RPM Shift Bar above wheel
    val rpmFrac = (frame.speedMs / spec.speedMs.coerceAtLeast(1f)).coerceIn(0f, 1f)
    drawRect(color = AsphaltBlack, topLeft = Offset(w * 0.28f, dashTop + 14f), size = Size(w * 0.44f, 14f))
    drawRect(
        color = when {
            rpmFrac > 0.85f -> StampedeRed
            rpmFrac > 0.6f -> ChinookGold
            else -> PrairieEmerald
        },
        topLeft = Offset(w * 0.28f, dashTop + 14f),
        size = Size(w * 0.44f * rpmFrac, 14f),
    )

    // Live Rotating Steering Wheel (rotates as you steer!)
    val wheelCx = w * 0.28f
    val wheelCy = h * 0.83f
    val wheelR = (w * 0.14f).coerceIn(48f, 88f)
    rotate(degrees = ui.steerVisual * 52f, pivot = Offset(wheelCx, wheelCy)) {
        drawCircle(color = Color(0xFF232936), radius = wheelR, center = Offset(wheelCx, wheelCy), style = Stroke(width = 16f))
        drawLine(color = StampedeRed, start = Offset(wheelCx, wheelCy - wheelR - 6f), end = Offset(wheelCx, wheelCy - wheelR + 10f), strokeWidth = 8f)
        drawLine(color = Color(0xFF3A4354), start = Offset(wheelCx - wheelR + 8f, wheelCy), end = Offset(wheelCx + wheelR - 8f, wheelCy), strokeWidth = 10f)
        drawLine(color = Color(0xFF3A4354), start = Offset(wheelCx, wheelCy), end = Offset(wheelCx, wheelCy + wheelR - 8f), strokeWidth = 10f)
        drawCircle(color = Color(0xFF151922), radius = wheelR * 0.28f, center = Offset(wheelCx, wheelCy))
        drawCircle(color = ChinookGold, radius = wheelR * 0.12f, center = Offset(wheelCx, wheelCy))
    }

    // Center Infotainment Screen label
    val paint = android.graphics.Paint().apply {
        color = android.graphics.Color.rgb(242, 183, 5)
        textSize = 26f
        isFakeBoldText = true
        textAlign = android.graphics.Paint.Align.CENTER
        isAntiAlias = true
    }
    drawContext.canvas.nativeCanvas.drawText("COCKPIT • ${spec.vehicleClass.uppercase()}", w * 0.5f, dashTop + 56f, paint)
}

private fun DrawScope.drawHoodCamOverlay(spec: VehicleSpec) {
    val w = size.width
    val h = size.height
    val hoodTop = h * 0.72f
    drawRoundRect(
        color = spec.primaryColor,
        topLeft = Offset(w * 0.08f, hoodTop),
        size = Size(w * 0.84f, h * 0.16f),
        cornerRadius = CornerRadius(24f, 24f),
    )
    drawRect(color = spec.accentColor, topLeft = Offset(w * 0.43f, hoodTop), size = Size(w * 0.14f, h * 0.16f))
    drawRoundRect(
        color = Color.White.copy(alpha = 0.25f),
        topLeft = Offset(w * 0.08f, hoodTop),
        size = Size(w * 0.84f, h * 0.16f),
        cornerRadius = CornerRadius(24f, 24f),
        style = Stroke(width = 3f),
    )
}

private fun DrawScope.drawFirstPersonFootOverlay(ui: GameUiState) {
    // Handled by drawTrueFirstPersonShooterView
}

private fun DrawScope.drawTrueFirstPersonShooterView(ui: GameUiState, frame: WorldFrameState) {
    val w = size.width
    val h = size.height
    val horizonY = h * 0.43f + frame.recoilKick * 16f
    val fov = if (ui.adsActive) 0.72f else 1.18f

    // 1. Crisp flat dusk sky (NO gradients!)
    drawRect(color = Color(0xFF1E293B), topLeft = Offset.Zero, size = Size(w, horizonY * 0.55f))
    drawRect(color = Color(0xFF7C2D12), topLeft = Offset(0f, horizonY * 0.55f), size = Size(w, horizonY * 0.28f))
    drawRect(color = Color(0xFFD97706), topLeft = Offset(0f, horizonY * 0.83f), size = Size(w, horizonY * 0.17f + 4f))

    // Helper: wrap angle diff to [-PI..PI]
    fun relAngle(targetAngle: Float): Float {
        var d = (targetAngle - frame.heading) % (2f * PI.toFloat())
        if (d > PI.toFloat()) d -= 2f * PI.toFloat()
        if (d < -PI.toFloat()) d += 2f * PI.toFloat()
        return d
    }

    // 2. Parallax Rockies Snow Peaks (west bearing) + Downtown Calgary Tower (south bearing)
    val rockBearing = relAngle(PI.toFloat())
    val rockScreenX = w * 0.5f + (rockBearing / fov) * (w * 0.5f)
    val peakPath = Path().apply {
        moveTo(rockScreenX - 240f, horizonY)
        lineTo(rockScreenX - 110f, horizonY - 120f)
        lineTo(rockScreenX, horizonY - 62f)
        lineTo(rockScreenX + 95f, horizonY - 145f)
        lineTo(rockScreenX + 240f, horizonY)
        close()
    }
    drawPath(peakPath, color = MountainRock)
    val snowCap = Path().apply {
        moveTo(rockScreenX + 52f, horizonY - 82f)
        lineTo(rockScreenX + 95f, horizonY - 145f)
        lineTo(rockScreenX + 138f, horizonY - 80f)
        close()
    }
    drawPath(snowCap, color = SnowPeak)

    // Calgary Tower skyline silhouette on the real bearing to (83, 300)
    val towerAngle = kotlin.math.atan2(300f - frame.y, 83f - frame.x)
    val towerDiff = relAngle(towerAngle)
    if (kotlin.math.abs(towerDiff) < fov * 1.3f) {
        val tx = w * 0.5f + (towerDiff / fov) * (w * 0.5f)
        // Downtown blocks
        drawRect(DowntownGlass, topLeft = Offset(tx - 110f, horizonY - 95f), size = Size(48f, 95f))
        drawRect(DowntownRoof, topLeft = Offset(tx - 54f, horizonY - 135f), size = Size(52f, 135f))
        drawRect(DowntownGlass, topLeft = Offset(tx + 36f, horizonY - 108f), size = Size(56f, 108f))
        // Iconic Calgary Tower needle & red deck
        drawRect(Color(0xFF94A3B8), topLeft = Offset(tx - 6f, horizonY - 148f), size = Size(12f, 148f))
        drawRect(StampedeRed, topLeft = Offset(tx - 24f, horizonY - 156f), size = Size(48f, 16f))
        drawRect(Color(0xFFF4F6F8), topLeft = Offset(tx - 2f, horizonY - 192f), size = Size(4f, 36f))
    }

    // 3. Perspective ground / street asphalt plane
    drawRect(color = GrassFoothills, topLeft = Offset(0f, horizonY), size = Size(w, h - horizonY))
    val roadPath = Path().apply {
        moveTo(w * 0.44f, horizonY)
        lineTo(w * 0.56f, horizonY)
        lineTo(w * 0.94f, h)
        lineTo(w * 0.06f, h)
        close()
    }
    drawPath(roadPath, color = RoadAsphalt)
    // Center dashed lane line
    drawLine(
        color = ChinookGold.copy(alpha = 0.7f),
        start = Offset(w * 0.5f, horizonY),
        end = Offset(w * 0.5f, h),
        strokeWidth = 6f,
        pathEffect = PathEffect.dashPathEffect(floatArrayOf(28f, 24f), (frame.x + frame.y) % 52f),
    )

    // 4. Depth-projected Range Target Crates & Armor Plates
    val sortedCrates = frame.targetCrates
        .filter { it.hp > 0 }
        .map { crate ->
            val dx = crate.x - frame.x
            val dy = crate.y - frame.y
            val dist = kotlin.math.hypot(dx, dy).coerceAtLeast(18f)
            val ang = kotlin.math.atan2(dy, dx)
            Triple(crate, dist, relAngle(ang))
        }
        .filter { kotlin.math.abs(it.third) < fov }
        .sortedByDescending { it.second }

    for ((crate, dist, diff) in sortedCrates) {
        val sxPos = w * 0.5f + (diff / fov) * (w * 0.5f)
        val scale = (220f / dist).coerceIn(0.28f, 2.2f) * (if (ui.adsActive) 1.32f else 1.0f)
        val boxSz = 56f * scale
        val baseY = horizonY + 115f * scale

        // Shadow & stand
        drawRect(Color.Black.copy(alpha = 0.3f), topLeft = Offset(sxPos - boxSz * 0.45f, baseY - 4f), size = Size(boxSz * 0.9f, 10f))
        // Target panel
        drawRect(
            color = if (crate.armored) BowCyan else StampedeRed,
            topLeft = Offset(sxPos - boxSz / 2f, baseY - boxSz),
            size = Size(boxSz, boxSz),
        )
        drawRect(
            color = ChalkWhite,
            topLeft = Offset(sxPos - boxSz / 2f, baseY - boxSz),
            size = Size(boxSz, boxSz),
            style = Stroke(width = 3f),
        )
        // Bullseye ring
        drawCircle(ChalkWhite, radius = boxSz * 0.22f, center = Offset(sxPos, baseY - boxSz / 2f), style = Stroke(width = 2.5f))
        // HP Bar
        val frac = crate.hp.toFloat() / crate.maxHp.toFloat()
        drawRect(AsphaltBlack, topLeft = Offset(sxPos - boxSz / 2f, baseY - boxSz - 12f), size = Size(boxSz, 6f))
        drawRect(if (crate.armored) BowCyan else PrairieEmerald, topLeft = Offset(sxPos - boxSz / 2f, baseY - boxSz - 12f), size = Size(boxSz * frac, 6f))
    }

    // 5. Screen-space ADS Optic Scope / Tactical Reticle
    val cx = w * 0.5f
    val cy = horizonY + 26f
    val loadout = ui.weaponLoadouts[ui.equippedWeaponId]
    val opticId = loadout?.opticId ?: "optic_iron"
    val spread = (if (ui.adsActive) 6f else 16f) + frame.recoilKick * 22f

    if (ui.adsActive && opticId != "optic_iron") {
        // Optic housing ring
        drawCircle(Color.Black.copy(alpha = 0.55f), radius = if (opticId == "optic_4x") 112f else 68f, center = Offset(cx, cy), style = Stroke(width = 16f))
        drawCircle(StampedeRed, radius = 4f, center = Offset(cx, cy))
        drawLine(ChalkWhite.copy(alpha = 0.8f), Offset(cx - 48f, cy), Offset(cx - 10f, cy), strokeWidth = 2f)
        drawLine(ChalkWhite.copy(alpha = 0.8f), Offset(cx + 10f, cy), Offset(cx + 48f, cy), strokeWidth = 2f)
    } else {
        drawLine(ChalkWhite, Offset(cx - spread - 12f, cy), Offset(cx - spread, cy), strokeWidth = 2.5f)
        drawLine(ChalkWhite, Offset(cx + spread, cy), Offset(cx + spread + 12f, cy), strokeWidth = 2.5f)
        drawLine(ChalkWhite, Offset(cx, cy - spread - 12f), Offset(cx, cy - spread), strokeWidth = 2.5f)
        drawLine(ChalkWhite, Offset(cx, cy + spread), Offset(cx, cy + spread + 12f), strokeWidth = 2.5f)
        drawCircle(StampedeRed, radius = 2.5f, center = Offset(cx, cy))
    }

    // Crisp Hitmarker X flash (white = HP, cyan = Teflon armor!)
    if (frame.hitmarkerTimer > 0f) {
        val hmColor = if (frame.hitmarkerArmored) BowCyan else ChalkWhite
        val r1 = 8f
        val r2 = 22f
        drawLine(hmColor, Offset(cx - r2, cy - r2), Offset(cx - r1, cy - r1), strokeWidth = 4f)
        drawLine(hmColor, Offset(cx + r1, cy - r1), Offset(cx + r2, cy - r2), strokeWidth = 4f)
        drawLine(hmColor, Offset(cx - r2, cy + r2), Offset(cx - r1, cy + r1), strokeWidth = 4f)
        drawLine(hmColor, Offset(cx + r1, cy + r1), Offset(cx + r2, cy + r2), strokeWidth = 4f)
    }

    // 6. Equipped Weapon First-Person Viewmodel (recoil kick + custom finish + muzzle flash!)
    val finishColor = com.example.data.catalog.ShopWeaponCatalog.weaponMods.firstOrNull { it.id == loadout?.finishId }?.finishColor ?: Color(0xFF1F2937)
    val kickY = frame.recoilKick * 34f
    val gunX = if (ui.adsActive) w * 0.5f else w * 0.66f
    val gunY = (if (ui.adsActive) h * 0.71f else h * 0.78f) + kickY

    // Muzzle flash burst!
    if (frame.muzzleFlashTimer > 0f) {
        val flashCenter = Offset(gunX, gunY - 128f)
        drawCircle(ChinookGold, radius = 34f, center = flashCenter)
        drawCircle(ChalkWhite, radius = 16f, center = flashCenter)
    }

    // Receiver & Barrel
    val isDraco = ui.equippedWeaponId == "draco_762"
    val bodyW = if (ui.equippedWeaponId == "glizzy19") 36f else 44f
    val bodyH = if (isDraco) 136f else 118f
    drawRoundRect(
        color = finishColor,
        topLeft = Offset(gunX - bodyW / 2f, gunY - bodyH * 0.7f),
        size = Size(bodyW, bodyH),
        cornerRadius = CornerRadius(6f, 6f),
    )
    drawRect(color = Color(0xFF334155), topLeft = Offset(gunX - 7f, gunY - bodyH * 1.05f), size = Size(14f, 48f))
    if (isDraco) {
        // Curved Draco 7.62 wood-accent handguard
        drawRect(color = Color(0xFF92400E), topLeft = Offset(gunX - 18f, gunY - 46f), size = Size(36f, 24f))
    }
    drawCircle(color = ChinookGold, radius = 4f, center = Offset(gunX, gunY - bodyH * 0.72f))
    drawRoundRect(
        color = ChalkWhite.copy(alpha = 0.25f),
        topLeft = Offset(gunX - bodyW / 2f, gunY - bodyH * 0.7f),
        size = Size(bodyW, bodyH),
        cornerRadius = CornerRadius(6f, 6f),
        style = Stroke(width = 2f),
    )

    // Floating FPS weapon & damage badge label
    val paint = android.graphics.Paint().apply {
        color = android.graphics.Color.rgb(244, 246, 248)
        textSize = 22f
        isFakeBoldText = true
        textAlign = android.graphics.Paint.Align.CENTER
        isAntiAlias = true
    }
    val wSpec = com.example.data.catalog.ShopWeaponCatalog.weapons.firstOrNull { it.id == ui.equippedWeaponId }
    if (wSpec != null) {
        drawContext.canvas.nativeCanvas.drawText("${wSpec.name} • ${wSpec.caliber}", w * 0.5f, h * 0.56f, paint)
    }
}

private fun DrawScope.drawTerrainRegions(
    sx: (Float) -> Float,
    sy: (Float) -> Float,
    zoom: Float,
) {
    // Large-scale Rockies / Coquihalla mountain mass (west side, non-tiling ridge bands)
    val rockPoly = Path().apply {
        moveTo(sx(-2200f), sy(-2000f))
        lineTo(sx(-1280f), sy(-1800f))
        lineTo(sx(-1350f), sy(-900f))
        lineTo(sx(-1480f), sy(-100f))
        lineTo(sx(-1180f), sy(850f))
        lineTo(sx(-1300f), sy(2200f))
        lineTo(sx(-2200f), sy(2200f))
        close()
    }
    drawPath(rockPoly, color = MountainRock)

    // Snowline above ~2,200 m (Matches ambientCG peak-snow-preview convention!)
    val snowPoly = Path().apply {
        moveTo(sx(-2200f), sy(-250f))
        lineTo(sx(-1620f), sy(100f))
        lineTo(sx(-1560f), sy(520f))
        lineTo(sx(-1380f), sy(980f))
        lineTo(sx(-1440f), sy(1850f))
        lineTo(sx(-2200f), sy(2000f))
        close()
    }
    drawPath(snowPoly, color = SnowPeak.copy(alpha = 0.85f))

    // Ridge contour lines (drainage channels, zero patio tiling)
    drawLine(Color(0xFF6B7280), Offset(sx(-2080f), sy(260f)), Offset(sx(-1560f), sy(540f)), strokeWidth = 10f * zoom)
    drawLine(Color(0xFF94A3B8), Offset(sx(-2120f), sy(640f)), Offset(sx(-1520f), sy(880f)), strokeWidth = 8f * zoom)

    // Foothills & urban parks (Prince's Island, Nose Hill, Fish Creek feel)
    drawRoundRect(
        color = GrassPark,
        topLeft = Offset(sx(-1080f), sy(-1650f)),
        size = Size(540f * zoom, 320f * zoom),
        cornerRadius = CornerRadius(60f * zoom, 60f * zoom),
    )
    drawRoundRect(
        color = GrassPark,
        topLeft = Offset(sx(-1080f), sy(1040f)),
        size = Size(920f * zoom, 300f * zoom),
        cornerRadius = CornerRadius(45f * zoom, 45f * zoom),
    )

    // Mount 770 Hollow Creek Lumber Yard clearing
    drawRect(
        color = TimberYard,
        topLeft = Offset(sx(-1880f), sy(-1460f)),
        size = Size(520f * zoom, 400f * zoom),
    )

    // Brick District ground pads (Beltline / East Village / Inglewood)
    drawRect(
        color = BrickDistrict.copy(alpha = 0.5f),
        topLeft = Offset(sx(-480f), sy(390f)),
        size = Size(820f * zoom, 120f * zoom),
    )
    drawRect(
        color = BrickDistrict.copy(alpha = 0.5f),
        topLeft = Offset(sx(540f), sy(245f)),
        size = Size(420f * zoom, 130f * zoom),
    )
}

private fun DrawScope.drawRivers(
    sx: (Float) -> Float,
    sy: (Float) -> Float,
    zoom: Float,
) {
    // Bow River
    val bowPath = Path().apply {
        val startX = WorldCatalog.WORLD_MIN_X
        moveTo(sx(startX), sy(WorldCatalog.bowRiverY(startX)))
        var x = startX
        while (x <= WorldCatalog.WORLD_MAX_X) {
            lineTo(sx(x), sy(WorldCatalog.bowRiverY(x)))
            x += 120f
        }
    }
    drawPath(bowPath, color = BowWaterEdge, style = Stroke(width = (WorldCatalog.BOW_RIVER_HALF_WIDTH * 2.15f) * zoom))
    drawPath(bowPath, color = BowWater, style = Stroke(width = (WorldCatalog.BOW_RIVER_HALF_WIDTH * 1.9f) * zoom))

    // Elbow River
    val elbowPath = Path().apply {
        moveTo(sx(WorldCatalog.elbowRiverX(-40f)), sy(-40f))
        var y = -40f
        while (y <= WorldCatalog.WORLD_MAX_Y) {
            lineTo(sx(WorldCatalog.elbowRiverX(y)), sy(y))
            y += 140f
        }
    }
    drawPath(elbowPath, color = BowWaterEdge, style = Stroke(width = (WorldCatalog.ELBOW_RIVER_HALF_WIDTH * 2.15f) * zoom))
    drawPath(elbowPath, color = BowWater, style = Stroke(width = (WorldCatalog.ELBOW_RIVER_HALF_WIDTH * 1.9f) * zoom))
}

private fun DrawScope.drawRoads(
    segments: List<RoadSegment>,
    sx: (Float) -> Float,
    sy: (Float) -> Float,
    zoom: Float,
) {
    // Draw curbs / outer borders first
    for (seg in segments) {
        val roadColor = when {
            seg.kind == "CANADA_HWY" -> RoadHighway
            seg.kind == "ALLEY" -> AlleyPaved
            else -> RoadAsphalt
        }
        val baseW = seg.width * zoom
        if (seg.isBridge) {
            drawLine(
                color = Color(0xFF6B7280),
                start = Offset(sx(seg.x1), sy(seg.y1)),
                end = Offset(sx(seg.x2), sy(seg.y2)),
                strokeWidth = baseW + 10f * zoom,
                cap = StrokeCap.Square,
            )
        }
        drawLine(
            color = roadColor,
            start = Offset(sx(seg.x1), sy(seg.y1)),
            end = Offset(sx(seg.x2), sy(seg.y2)),
            strokeWidth = baseW,
            cap = StrokeCap.Round,
        )

        // Highlight UNDRIVEN segments in bold Chinook Gold so players can drive 577 -> 601!
        if (!seg.isDriven) {
            drawLine(
                color = ChinookGold.copy(alpha = 0.85f),
                start = Offset(sx(seg.x1), sy(seg.y1)),
                end = Offset(sx(seg.x2), sy(seg.y2)),
                strokeWidth = (baseW * 0.48f).coerceAtLeast(8f),
                cap = StrokeCap.Round,
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(22f * zoom, 12f * zoom), 0f),
            )
        } else if (seg.kind == "CANADA_HWY" || seg.kind == "STREET") {
            drawLine(
                color = ChinookGold.copy(alpha = 0.35f),
                start = Offset(sx(seg.x1), sy(seg.y1)),
                end = Offset(sx(seg.x2), sy(seg.y2)),
                strokeWidth = 2.5f * zoom,
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(18f * zoom, 18f * zoom), 0f),
            )
        }
    }
}

private fun DrawScope.drawPois(
    sx: (Float) -> Float,
    sy: (Float) -> Float,
    zoom: Float,
) {
    val labelPaint = android.graphics.Paint().apply {
        color = android.graphics.Color.WHITE
        textSize = 22f
        isFakeBoldText = true
        textAlign = android.graphics.Paint.Align.CENTER
        isAntiAlias = true
    }
    for (poi in WorldCatalog.pois) {
        val px = sx(poi.x)
        val py = sy(poi.y)
        if (px < -120f || px > size.width + 120f || py < -120f || py > size.height + 120f) continue
        drawCircle(
            color = poi.color.copy(alpha = 0.25f),
            radius = 30f * zoom,
            center = Offset(px, py),
        )
        drawCircle(
            color = poi.color,
            radius = 12f * zoom,
            center = Offset(px, py),
            style = Stroke(width = 3f),
        )
        drawContext.canvas.nativeCanvas.drawText("${poi.emoji} ${poi.label}", px, py - 24f * zoom, labelPaint)
    }
}

private fun DrawScope.drawPseudo3DBuilding(
    b: BuildingBlock,
    camX: Float,
    camY: Float,
    sx: (Float) -> Float,
    sy: (Float) -> Float,
    zoom: Float,
    viewW: Float,
    viewH: Float,
) {
    val x1 = sx(b.x)
    val y1 = sy(b.y)
    val w = b.w * zoom
    val h = b.h * zoom
    if (x1 + w < -200f || x1 > viewW + 200f || y1 + h < -200f || y1 > viewH + 200f) return

    val bcx = b.x + b.w / 2f
    val bcy = b.y + b.h / 2f
    val offX = ((bcx - camX) * b.heightFactor * 0.35f).coerceIn(-68f, 68f) * zoom
    val offY = ((bcy - camY) * b.heightFactor * 0.35f).coerceIn(-68f, 68f) * zoom

    val wallColor = when (b.style) {
        "TOWER" -> DowntownGlass
        "CALGARY_TOWER" -> Color(0xFF475569)
        "BRICK" -> BrickDistrict
        "MILL" -> TimberYard
        else -> BuildingWall
    }
    val roofColor = when (b.style) {
        "TOWER" -> DowntownRoof
        "CALGARY_TOWER" -> StampedeRed
        "BRICK" -> Color(0xFF7C4A3F)
        "MILL" -> Color(0xFF7B5B3A)
        else -> BuildingRoof
    }

    if (b.style == "CALGARY_TOWER") {
        // Iconic Calgary Tower column + red observation ring + spire!
        val baseCx = x1 + w / 2f
        val baseCy = y1 + h / 2f
        val topCx = baseCx + offX * 1.4f
        val topCy = baseCy + offY * 1.4f
        drawCircle(color = Color.Black.copy(alpha = 0.35f), radius = 26f * zoom, center = Offset(baseCx + 6f, baseCy + 8f))
        drawLine(color = Color(0xFF94A3B8), start = Offset(baseCx, baseCy), end = Offset(topCx, topCy), strokeWidth = 22f * zoom, cap = StrokeCap.Round)
        drawCircle(color = Color(0xFFCBD5E1), radius = 28f * zoom, center = Offset(topCx, topCy))
        drawCircle(color = StampedeRed, radius = 20f * zoom, center = Offset(topCx, topCy))
        drawCircle(color = Color(0xFFF4F6F8), radius = 6f * zoom, center = Offset(topCx, topCy))
        drawLine(color = Color(0xFFF4F6F8), start = Offset(topCx, topCy), end = Offset(topCx + offX * 0.35f, topCy + offY * 0.35f), strokeWidth = 4f * zoom)
        return
    }

    // Shadow base
    drawRect(
        color = Color.Black.copy(alpha = 0.32f),
        topLeft = Offset(x1 + 6f * zoom, y1 + 8f * zoom),
        size = Size(w, h),
    )
    // Extruded walls
    drawRect(
        color = wallColor,
        topLeft = Offset(x1, y1),
        size = Size(w, h),
    )
    // Roof shifted in pseudo-3D
    drawRect(
        color = roofColor,
        topLeft = Offset(x1 + offX, y1 + offY),
        size = Size(w, h),
    )
    drawRect(
        color = Color.White.copy(alpha = 0.14f),
        topLeft = Offset(x1 + offX, y1 + offY),
        size = Size(w, h),
        style = Stroke(width = 1.5f),
    )
    if (b.label.isNotEmpty() && zoom >= 0.7f) {
        val paint = android.graphics.Paint().apply {
            color = android.graphics.Color.argb(190, 244, 246, 248)
            textSize = 18f * zoom
            isFakeBoldText = true
            textAlign = android.graphics.Paint.Align.CENTER
            isAntiAlias = true
        }
        drawContext.canvas.nativeCanvas.drawText(b.label, x1 + offX + w / 2f, y1 + offY + h / 2f + 6f, paint)
    }
}

private fun DrawScope.drawTrafficVehicle(
    cx: Float,
    cy: Float,
    heading: Float,
    color: Color,
    isPatrol: Boolean,
    sirenPhase: Float,
    zoom: Float,
) {
    rotate(degrees = (heading * 180f / PI.toFloat()), pivot = Offset(cx, cy)) {
        val len = 34f * zoom
        val wid = 17f * zoom
        drawRoundRect(
            color = Color.Black.copy(alpha = 0.35f),
            topLeft = Offset(cx - len / 2f + 2f, cy - wid / 2f + 3f),
            size = Size(len, wid),
            cornerRadius = CornerRadius(4f * zoom, 4f * zoom),
        )
        drawRoundRect(
            color = color,
            topLeft = Offset(cx - len / 2f, cy - wid / 2f),
            size = Size(len, wid),
            cornerRadius = CornerRadius(4f * zoom, 4f * zoom),
        )
        // Windshield
        drawRect(
            color = Color(0xFF0F172A),
            topLeft = Offset(cx - 2f * zoom, cy - wid * 0.38f),
            size = Size(10f * zoom, wid * 0.76f),
        )
        if (isPatrol) {
            val redOn = sin(sirenPhase) > 0f
            drawCircle(color = if (redOn) StampedeRed else BowCyan, radius = 4.5f * zoom, center = Offset(cx - 3f * zoom, cy - 4f * zoom))
            drawCircle(color = if (!redOn) StampedeRed else BowCyan, radius = 4.5f * zoom, center = Offset(cx - 3f * zoom, cy + 4f * zoom))
        }
    }
}

private fun DrawScope.drawPlayerVehicle(
    cx: Float,
    cy: Float,
    heading: Float,
    spec: VehicleSpec,
    sirenPhase: Float,
    carryingLog: Boolean,
    zoom: Float,
) {
    rotate(degrees = (heading * 180f / PI.toFloat()), pivot = Offset(cx, cy)) {
        val isPlane = spec.bodyType == VehicleBodyType.PLANE
        val isSemi = spec.bodyType == VehicleBodyType.SEMI || spec.bodyType == VehicleBodyType.BUS
        val isBike = spec.bodyType == VehicleBodyType.MOTORCYCLE

        val len = when {
            isPlane -> 56f * zoom
            isSemi -> 66f * zoom
            isBike -> 26f * zoom
            else -> 42f * zoom
        }
        val wid = when {
            isPlane -> 16f * zoom
            isSemi -> 22f * zoom
            isBike -> 10f * zoom
            else -> 21f * zoom
        }

        // Headlight beams
        val beamPath = Path().apply {
            moveTo(cx + len / 2f, cy - wid * 0.32f)
            lineTo(cx + len / 2f + 78f * zoom, cy - wid * 1.4f)
            lineTo(cx + len / 2f + 78f * zoom, cy + wid * 1.4f)
            lineTo(cx + len / 2f, cy + wid * 0.32f)
            close()
        }
        drawPath(beamPath, color = ChinookGold.copy(alpha = 0.14f))

        // Shadow
        drawRoundRect(
            color = Color.Black.copy(alpha = 0.42f),
            topLeft = Offset(cx - len / 2f + 3f, cy - wid / 2f + 4f),
            size = Size(len, wid),
            cornerRadius = CornerRadius(5f * zoom, 5f * zoom),
        )

        if (isPlane) {
            // Swept wings
            drawRect(
                color = spec.accentColor,
                topLeft = Offset(cx - 8f * zoom, cy - 38f * zoom),
                size = Size(16f * zoom, 76f * zoom),
            )
            // Tail stabilizer
            drawRect(
                color = spec.accentColor,
                topLeft = Offset(cx - len / 2f, cy - 16f * zoom),
                size = Size(8f * zoom, 32f * zoom),
            )
        }

        // Main chassis
        drawRoundRect(
            color = spec.primaryColor,
            topLeft = Offset(cx - len / 2f, cy - wid / 2f),
            size = Size(len, wid),
            cornerRadius = CornerRadius(if (isSemi) 3f * zoom else 5f * zoom, 5f * zoom),
        )

        // JDM Accent Stripes / Hood / Wing details
        if (spec.modelName == "skylinegtr34") {
            // Iconic R34 GT-R rear wing & quad round red taillights!
            drawRect(color = spec.accentColor, topLeft = Offset(cx - len / 2f - 1f, cy - wid / 2f), size = Size(4.5f * zoom, wid))
            drawCircle(color = StampedeRed, radius = 2.6f * zoom, center = Offset(cx - len / 2f + 1.5f, cy - 6.5f * zoom))
            drawCircle(color = StampedeRed, radius = 2.6f * zoom, center = Offset(cx - len / 2f + 1.5f, cy - 2.5f * zoom))
            drawCircle(color = StampedeRed, radius = 2.6f * zoom, center = Offset(cx - len / 2f + 1.5f, cy + 2.5f * zoom))
            drawCircle(color = StampedeRed, radius = 2.6f * zoom, center = Offset(cx - len / 2f + 1.5f, cy + 6.5f * zoom))
        } else if (spec.modelName == "280sx") {
            // 280SX black aero stripe & rear spoiler
            drawRect(color = spec.accentColor, topLeft = Offset(cx - 2f * zoom, cy - 4f * zoom), size = Size(len * 0.45f, 8f * zoom))
            drawRect(color = spec.accentColor, topLeft = Offset(cx - len / 2f, cy - wid / 2f), size = Size(4f * zoom, wid))
        } else if (spec.isJdm) {
            drawRect(color = spec.accentColor, topLeft = Offset(cx - len / 2f, cy - wid / 2f), size = Size(4f * zoom, wid))
        }

        // Windshield
        if (!isBike) {
            drawRoundRect(
                color = Color(0xFF0B1120),
                topLeft = Offset(cx + 1f * zoom, cy - wid * 0.37f),
                size = Size(10f * zoom, wid * 0.74f),
                cornerRadius = CornerRadius(2f * zoom, 2f * zoom),
            )
            // Rear glass
            drawRect(
                color = Color(0xFF0B1120),
                topLeft = Offset(cx - len * 0.32f, cy - wid * 0.34f),
                size = Size(7f * zoom, wid * 0.68f),
            )
        } else {
            // Rider helmet
            drawCircle(color = ChinookGold, radius = 5f * zoom, center = Offset(cx - 2f * zoom, cy))
        }

        // Log loaded on roof/bed for Hollow Creek Mill!
        if (carryingLog) {
            drawRoundRect(
                color = Color(0xFF92400E),
                topLeft = Offset(cx - len * 0.42f, cy - 5f * zoom),
                size = Size(len * 0.68f, 10f * zoom),
                cornerRadius = CornerRadius(4f * zoom, 4f * zoom),
            )
        }

        // Emergency lightbar
        if (spec.bodyType == VehicleBodyType.EMERGENCY) {
            val redOn = sin(sirenPhase) > 0f
            drawRect(
                color = if (redOn) StampedeRed else BowCyan,
                topLeft = Offset(cx - 4f * zoom, cy - wid * 0.35f),
                size = Size(5f * zoom, wid * 0.35f),
            )
            drawRect(
                color = if (!redOn) StampedeRed else BowCyan,
                topLeft = Offset(cx - 4f * zoom, cy),
                size = Size(5f * zoom, wid * 0.35f),
            )
        }

        // Bright outline ring so player always stands out on phone screen
        drawRoundRect(
            color = Color.White.copy(alpha = 0.55f),
            topLeft = Offset(cx - len / 2f, cy - wid / 2f),
            size = Size(len, wid),
            cornerRadius = CornerRadius(5f * zoom, 5f * zoom),
            style = Stroke(width = 1.6f),
        )
    }
}

private fun DrawScope.drawOnFootPlayer(
    cx: Float,
    cy: Float,
    heading: Float,
    hasTeflon: Boolean,
    zoom: Float,
) {
    rotate(degrees = (heading * 180f / PI.toFloat()), pivot = Offset(cx, cy)) {
        if (hasTeflon) {
            drawCircle(color = BowCyan.copy(alpha = 0.32f), radius = 15f * zoom, center = Offset(cx, cy))
        }
        drawCircle(color = StampedeRed, radius = 9.5f * zoom, center = Offset(cx, cy))
        drawCircle(color = Color.White, radius = 9.5f * zoom, center = Offset(cx, cy), style = Stroke(width = 2f))
        // Equipped weapon silhouette
        drawLine(
            color = Color(0xFF1F2937),
            start = Offset(cx + 4f * zoom, cy + 4f * zoom),
            end = Offset(cx + 22f * zoom, cy + 4f * zoom),
            strokeWidth = 4f * zoom,
            cap = StrokeCap.Round,
        )
    }
}
