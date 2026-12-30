package com.example.game

import com.example.data.TimingGrade
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.random.Random

enum class DeliveryType(val label: String, val shortCode: String) {
    AUTO("Auto Mix", "MIX"),
    FAST("Fast", "FAST"),
    IN_SWING("In-Swing", "IN"),
    OUT_SWING("Out-Swing", "OUT"),
    BOUNCER("Bouncer", "BNC"),
    YORKER("Yorker", "YRK"),
    OFF_SPIN("Off-Spin", "OFF"),
    LEG_SPIN("Leg-Spin", "LEG")
}

enum class BallPhase {
    READY,
    RUN_UP,
    IN_FLIGHT,
    HIT_FLIGHT,
    DEAD
}

data class Vec3(val x: Float = 0f, val y: Float = 0f, val z: Float = 0f) {
    operator fun plus(o: Vec3) = Vec3(x + o.x, y + o.y, z + o.z)
    operator fun times(s: Float) = Vec3(x * s, y * s, z * s)
}

data class ScreenPoint(val x: Float, val y: Float, val scale: Float, val visible: Boolean)

data class FielderPos(
    val id: String,
    val label: String,
    val x: Float,
    val z: Float,
    val baseAngleDeg: Float,
    val radius: Float
)

data class StumpDebris(
    val pos: Vec3,
    val vel: Vec3,
    val angle: Float,
    val angVel: Float,
    val isBail: Boolean
)

data class DeliverySpec(
    val type: DeliveryType,
    val releaseSpeedKmh: Float,
    val pitchX: Float,
    val pitchZ: Float,
    val initialPos: Vec3,
    val initialVel: Vec3,
    val swingAccelX: Float,
    val spinTurnVx: Float,
    val restitutionY: Float,
    val arrivalTimeSec: Float
)

data class ShotOutcome(
    val runs: Int,
    val isWicket: Boolean,
    val wicketType: String,
    val shotName: String,
    val timing: TimingGrade,
    val exitSpeedKmh: Float,
    val distanceMeters: Float,
    val angleDeg: Float,
    val isLofted: Boolean,
    val headline: String
)

data class DeliveryFrame(
    val ballPos: Vec3,
    val ballVisible: Boolean,
    val trail: List<Vec3>,
    val batterFootX: Float,
    val batSwingProgress: Float,
    val shotAngleDeg: Float,
    val footwork: FootworkMode,
    val bowlerZ: Float,
    val bowlerRunPhase: Float,
    val bowlerDelivering: Boolean,
    val bowlerCelebrating: Boolean,
    val batterCelebrating: Boolean,
    val runOffsetZ: Float,
    val keeperDiveX: Float,
    val umpireSignal: String,
    val stumpDebris: List<StumpDebris>,
    val fielders: List<FielderPos>,
    val camPos: Vec3,
    val camTargetY: Float,
    val camTargetZ: Float,
    val isHitFlight: Boolean
)

object BattingPhysics {

    const val PITCH_LENGTH = 20.12f
    const val CREASE_Z = 1.22f
    const val BOUNDARY_RADIUS = 62f
    const val GRAVITY = 9.81f

    /**
     * 360-degree camera projection matching a broadcast behind-the-batter perspective.
     * Supports dynamic camera offset for post-hit follow-through.
     */
    fun project(
        world: Vec3,
        width: Float,
        height: Float,
        camPos: Vec3 = Vec3(0f, 3.05f, -6.2f),
        camTargetY: Float = 0.72f,
        camTargetZ: Float = 11.5f,
        shakeX: Float = 0f,
        shakeY: Float = 0f
    ): ScreenPoint {
        val dz = world.z - camPos.z
        if (dz <= 0.35f) return ScreenPoint(0f, 0f, 0f, false)

        val fovFactor = min(width, height) * 1.18f
        val pitchSlope = (camTargetY - camPos.y) / (camTargetZ - camPos.z)
        val dx = world.x - camPos.x
        val dy = world.y - (camPos.y + dz * pitchSlope)

        val scale = fovFactor / dz
        val sx = width * 0.5f + dx * scale + shakeX
        val sy = height * 0.44f - dy * scale + shakeY
        return ScreenPoint(sx, sy, scale, true)
    }

    /**
     * Top-down 9 fielders guarding the 360° field (realistic T20 powerplay/middle-overs spread).
     */
    fun defaultFielders(): List<FielderPos> = listOf(
        FielderPos("f1", "Long Off", 20f, 48f, 22f, 52f),
        FielderPos("f2", "Long On", -20f, 48f, -22f, 52f),
        FielderPos("f3", "Deep Cover", 42f, 20f, 64f, 46f),
        FielderPos("f4", "Mid-Wicket", -36f, 22f, -58f, 42f),
        FielderPos("f5", "Point", 24f, 4f, 80f, 24f),
        FielderPos("f6", "Square Leg", -26f, 3f, -84f, 26f),
        FielderPos("f7", "Third Man", 28f, -24f, 130f, 37f),
        FielderPos("f8", "Fine Leg", -28f, -22f, -128f, 36f),
        FielderPos("f9", "Mid-Off", 11f, 22f, 26f, 25f)
    )

    fun shotNameForAngle(angleDeg: Float, isLofted: Boolean): String {
        val norm = normalizeAngle(angleDeg)
        val prefix = if (isLofted) "Lofted " else ""
        return when {
            abs(norm) <= 18f -> "${prefix}Straight Drive"
            norm in 18f..58f -> "${prefix}Cover Drive"
            norm in 58f..95f -> if (isLofted) "Lofted Cut" else "Square Cut"
            norm in 95f..145f -> if (isLofted) "Upper Cut" else "Late Cut"
            norm in -58f..-18f -> "${prefix}On Drive"
            norm in -95f..-58f -> if (isLofted) "Hook Shot" else "Pull Shot"
            norm in -145f..-95f -> if (isLofted) "Slog Sweep" else "Sweep Shot"
            else -> "Scoop Shot"
        }
    }

    fun normalizeAngle(deg: Float): Float {
        var a = deg % 360f
        if (a > 180f) a -= 360f
        if (a < -180f) a += 360f
        return a
    }

    fun generateDelivery(
        requested: DeliveryType,
        bowlerRating: Int,
        rng: Random = Random.Default
    ): DeliverySpec {
        val actualType = if (requested == DeliveryType.AUTO) {
            listOf(
                DeliveryType.FAST,
                DeliveryType.IN_SWING,
                DeliveryType.OUT_SWING,
                DeliveryType.BOUNCER,
                DeliveryType.YORKER,
                DeliveryType.OFF_SPIN,
                DeliveryType.LEG_SPIN
            ).random(rng)
        } else requested

        val speedScale = 0.92f + (bowlerRating.coerceIn(55, 98) - 70) * 0.0045f

        val baseSpeedKmh = when (actualType) {
            DeliveryType.FAST -> rng.nextDouble(136.0, 149.0).toFloat() * speedScale
            DeliveryType.IN_SWING -> rng.nextDouble(128.0, 140.0).toFloat() * speedScale
            DeliveryType.OUT_SWING -> rng.nextDouble(128.0, 140.0).toFloat() * speedScale
            DeliveryType.BOUNCER -> rng.nextDouble(134.0, 146.0).toFloat() * speedScale
            DeliveryType.YORKER -> rng.nextDouble(135.0, 148.0).toFloat() * speedScale
            DeliveryType.OFF_SPIN -> rng.nextDouble(84.0, 96.0).toFloat() * speedScale
            DeliveryType.LEG_SPIN -> rng.nextDouble(82.0, 94.0).toFloat() * speedScale
            DeliveryType.AUTO -> 132f
        }

        // Convert km/h to m/s (tuned slightly slower for crisp readable mobile gameplay)
        val vzSpeed = (baseSpeedKmh / 3.6f) * 0.56f
        val startPos = Vec3(
            x = rng.nextDouble(-0.32, 0.32).toFloat(),
            y = if (actualType == DeliveryType.OFF_SPIN || actualType == DeliveryType.LEG_SPIN) 2.25f else 2.08f,
            z = PITCH_LENGTH - 0.5f
        )

        val pitchZ = when (actualType) {
            DeliveryType.YORKER -> rng.nextDouble(1.8, 3.0).toFloat()
            DeliveryType.BOUNCER -> rng.nextDouble(9.6, 12.2).toFloat()
            DeliveryType.OFF_SPIN, DeliveryType.LEG_SPIN -> rng.nextDouble(4.6, 6.8).toFloat()
            else -> rng.nextDouble(4.2, 7.6).toFloat()
        }

        val pitchX = when (actualType) {
            DeliveryType.IN_SWING -> rng.nextDouble(0.22, 0.52).toFloat()
            DeliveryType.OUT_SWING -> rng.nextDouble(-0.18, 0.16).toFloat()
            DeliveryType.OFF_SPIN -> rng.nextDouble(0.18, 0.58).toFloat()
            DeliveryType.LEG_SPIN -> rng.nextDouble(-0.42, 0.10).toFloat()
            else -> rng.nextDouble(-0.26, 0.34).toFloat()
        }

        val swingAccelX = when (actualType) {
            DeliveryType.IN_SWING -> -1.45f
            DeliveryType.OUT_SWING -> 1.45f
            else -> 0f
        }

        val spinTurnVx = when (actualType) {
            DeliveryType.OFF_SPIN -> -2.1f
            DeliveryType.LEG_SPIN -> 2.35f
            else -> 0f
        }

        val restitutionY = when (actualType) {
            DeliveryType.BOUNCER -> 0.80f
            DeliveryType.YORKER -> 0.48f
            DeliveryType.OFF_SPIN, DeliveryType.LEG_SPIN -> 0.66f
            else -> 0.62f
        }

        val flightDist = startPos.z - pitchZ
        val timeToBounce = (flightDist / vzSpeed).coerceAtLeast(0.15f)
        val initialVy = (0f - startPos.y + 0.5f * GRAVITY * timeToBounce * timeToBounce) / timeToBounce
        val initialVx = (pitchX - startPos.x - 0.5f * swingAccelX * timeToBounce * timeToBounce) / timeToBounce

        val arrivalTimeSec = ((startPos.z - CREASE_Z) / vzSpeed)

        return DeliverySpec(
            type = actualType,
            releaseSpeedKmh = baseSpeedKmh,
            pitchX = pitchX,
            pitchZ = pitchZ,
            initialPos = startPos,
            initialVel = Vec3(initialVx, initialVy, -vzSpeed),
            swingAccelX = swingAccelX,
            spinTurnVx = spinTurnVx,
            restitutionY = restitutionY,
            arrivalTimeSec = arrivalTimeSec
        )
    }

    /**
     * Evaluates swing timing offset (seconds relative to crease arrival) and computes realistic
     * 3D bat-ball collision physics exit velocity, launch angle, and trajectory.
     */
    fun resolveSwingCollision(
        ballPos: Vec3,
        ballVel: Vec3,
        delivery: DeliverySpec,
        shotAngleDeg: Float,
        isLofted: Boolean,
        isDefend: Boolean,
        batterFootX: Float,
        playerPower: Int,
        playerTiming: Int,
        footwork: FootworkMode = FootworkMode.FRONT_FOOT,
        powerMode: ShotPowerMode = if (isLofted) ShotPowerMode.LOFT else ShotPowerMode.STROKE,
        rng: Random = Random.Default
    ): Pair<Vec3, ShotOutcome> {
        if (footwork == FootworkMode.LEAVE) {
            return ballVel to ShotOutcome(
                runs = 0,
                isWicket = false,
                wicketType = "",
                shotName = "Well Left",
                timing = TimingGrade.MISS,
                exitSpeedKmh = 0f,
                distanceMeters = 0f,
                angleDeg = shotAngleDeg,
                isLofted = false,
                headline = "LEFT ALONE • Safe leave"
            )
        }

        val effectiveLoft = !isDefend && (powerMode == ShotPowerMode.LOFT || (isLofted && powerMode != ShotPowerMode.PUSH))

        // Footwork shifts batter reach along the pitch to meet length properly
        val footCreaseOffset = when (footwork) {
            FootworkMode.ADVANCE -> 1.15f
            FootworkMode.FRONT_FOOT -> 0.25f
            FootworkMode.BACK_FOOT -> -0.55f
            FootworkMode.LEAVE -> 0f
        }
        val dzFromCrease = ballPos.z - (BattingPhysics.CREASE_Z + footCreaseOffset)
        val speedZ = max(4f, abs(ballVel.z))
        val timeError = dzFromCrease / speedZ // positive = early, negative = late

        // Matching footwork to delivery bounce length rewards wider sweet spot!
        val footworkBonus = when {
            footwork == FootworkMode.BACK_FOOT && delivery.pitchZ >= 7.8f -> 0.045f
            footwork == FootworkMode.FRONT_FOOT && delivery.pitchZ in 3.2f..7.8f -> 0.030f
            footwork == FootworkMode.ADVANCE && delivery.type in listOf(DeliveryType.OFF_SPIN, DeliveryType.LEG_SPIN) -> 0.055f
            else -> 0f
        }

        // Higher timing rating widens the sweet spot slightly
        val sweetSpotHalf = 0.095f + (playerTiming - 70) * 0.0012f + footworkBonus
        val goodHalf = 0.24f + (playerTiming - 70) * 0.0015f + footworkBonus

        val grade = when {
            abs(timeError) <= sweetSpotHalf -> TimingGrade.PERFECT
            abs(timeError) <= goodHalf -> TimingGrade.GOOD
            timeError > goodHalf && timeError <= 0.44f -> TimingGrade.EARLY
            timeError < -goodHalf && timeError >= -0.44f -> TimingGrade.LATE
            else -> TimingGrade.MISS
        }

        val shotName = when {
            isDefend || powerMode == ShotPowerMode.PUSH -> "Placed ${shotNameForAngle(shotAngleDeg, false)}"
            else -> shotNameForAngle(shotAngleDeg, effectiveLoft)
        }

        if (grade == TimingGrade.MISS) {
            return ballVel to ShotOutcome(
                runs = 0,
                isWicket = false,
                wicketType = "",
                shotName = "Swing & Miss",
                timing = TimingGrade.MISS,
                exitSpeedKmh = 0f,
                distanceMeters = 0f,
                angleDeg = shotAngleDeg,
                isLofted = effectiveLoft,
                headline = "BEATEN! Swung too ${if (timeError > 0) "early" else "late"}"
            )
        }

        // Bat-ball horizontal alignment factor
        val reachErr = abs((ballPos.x - batterFootX))
        val contactQuality = (1f - (reachErr * 0.42f)).coerceIn(0.45f, 1.0f)

        val timingMult = when (grade) {
            TimingGrade.PERFECT -> 1.08f
            TimingGrade.GOOD -> 0.85f
            TimingGrade.EARLY -> 0.56f
            TimingGrade.LATE -> 0.52f
            TimingGrade.MISS -> 0f
        }

        val powerModeScale = when {
            isDefend -> 0.30f
            powerMode == ShotPowerMode.PUSH -> 0.62f
            powerMode == ShotPowerMode.STROKE -> 0.96f
            powerMode == ShotPowerMode.LOFT -> 1.14f
            else -> 1.0f
        }

        val footPowerBoost = if (footwork == FootworkMode.ADVANCE) 1.09f else 1.0f
        val powerBoost = 0.86f + (playerPower.coerceIn(30, 99) / 99f) * 0.34f
        val baseExitSpeedMs = if (isDefend) {
            6.5f * timingMult
        } else {
            (25.5f + delivery.releaseSpeedKmh * 0.05f) * timingMult * powerBoost * powerModeScale * footPowerBoost * contactQuality
        }

        // Small angular deflection from imperfect timing
        val timingDeflect = when (grade) {
            TimingGrade.EARLY -> -14f
            TimingGrade.LATE -> 16f
            else -> rng.nextDouble(-4.0, 4.0).toFloat()
        }
        val finalAngleDeg = normalizeAngle(shotAngleDeg + timingDeflect)
        val rad = (finalAngleDeg * PI / 180.0).toFloat()

        // Launch elevation angle in degrees
        val launchDeg = when {
            isDefend -> 6f
            powerMode == ShotPowerMode.PUSH -> rng.nextDouble(2.0, 6.0).toFloat()
            effectiveLoft && grade == TimingGrade.PERFECT -> rng.nextDouble(27.0, 37.0).toFloat()
            effectiveLoft && grade == TimingGrade.GOOD -> rng.nextDouble(24.0, 42.0).toFloat()
            effectiveLoft -> rng.nextDouble(38.0, 56.0).toFloat() // mistimed loft risks skyer!
            grade == TimingGrade.PERFECT -> rng.nextDouble(4.0, 10.0).toFloat()
            else -> rng.nextDouble(6.0, 16.0).toFloat()
        }
        val launchRad = (launchDeg * PI / 180.0).toFloat()

        val vHoriz = baseExitSpeedMs * cos(launchRad)
        val vUp = baseExitSpeedMs * sin(launchRad)
        val exitVel = Vec3(
            x = sin(rad) * vHoriz,
            y = vUp,
            z = cos(rad) * vHoriz
        )

        val exitSpeedKmh = baseExitSpeedMs * 3.6f * 1.12f

        // Predict landing distance analytically for telemetry + outcome preview
        val projectedDist = estimateLandingDistance(ballPos, exitVel, effectiveLoft)

        val headline = when {
            isDefend -> "SOLID DEFENSE • $shotName"
            powerMode == ShotPowerMode.PUSH -> "SOFT HANDS • $shotName"
            grade == TimingGrade.PERFECT && effectiveLoft -> "CRUSHED! $shotName"
            grade == TimingGrade.PERFECT -> "PURE TIMING! $shotName"
            grade == TimingGrade.GOOD -> "GOOD SHOT! $shotName"
            else -> "${grade.label} • $shotName"
        }

        return exitVel to ShotOutcome(
            runs = 0, // updated once ball completes flight / hits boundary / caught!
            isWicket = false,
            wicketType = "",
            shotName = shotName,
            timing = grade,
            exitSpeedKmh = exitSpeedKmh,
            distanceMeters = projectedDist,
            angleDeg = finalAngleDeg,
            isLofted = effectiveLoft,
            headline = headline
        )
    }

    fun estimateLandingDistance(start: Vec3, vel: Vec3, isLofted: Boolean): Float {
        val vH = hypot(vel.x, vel.z)
        if (vH < 0.5f) return 0f
        val y0 = max(0.3f, start.y)
        val disc = sqrt(vel.y * vel.y + 2f * GRAVITY * y0)
        val tAir = (vel.y + disc) / GRAVITY
        val carry = vH * tAir * 1.18f
        val roll = if (isLofted) carry * 0.14f else carry * 0.85f
        return (carry + roll).coerceIn(2f, 118f)
    }

    fun evaluatePostHitResult(
        finalPos: Vec3,
        hasBounced: Boolean,
        pending: ShotOutcome,
        fielders: List<FielderPos>,
        wasCaught: Boolean,
        catcherName: String
    ): ShotOutcome {
        val dist = hypot(finalPos.x, finalPos.z).coerceAtLeast(pending.distanceMeters * 0.5f)
        if (wasCaught) {
            return pending.copy(
                runs = 0,
                isWicket = true,
                wicketType = "CAUGHT",
                distanceMeters = dist,
                headline = "OUT! Caught by $catcherName"
            )
        }

        val runs = when {
            dist >= BOUNDARY_RADIUS && !hasBounced -> 6
            dist >= BOUNDARY_RADIUS -> 4
            dist >= BOUNDARY_RADIUS * 0.72f -> 3
            dist >= BOUNDARY_RADIUS * 0.42f -> 2
            dist >= 12f -> 1
            else -> 0
        }

        val distLabel = if (dist >= 20f) "${dist.toInt()}m" else ""
        val headline = when (runs) {
            6 -> "SIX! ${pending.shotName.uppercase()} • $distLabel"
            4 -> "FOUR! ${pending.shotName.uppercase()}"
            3 -> "3 RUNS • Placed in the gap"
            2 -> "2 RUNS • Quick running"
            1 -> "1 RUN • Rotated strike"
            else -> "DOT BALL • Fielded cleanly"
        }
        return pending.copy(
            runs = runs,
            distanceMeters = dist,
            headline = headline
        )
    }

    fun createShatteredStumps(impactX: Float): List<StumpDebris> = listOf(
        StumpDebris(
            pos = Vec3(-0.14f, 0.36f, 0f),
            vel = Vec3(-1.4f + impactX * 1.8f, 3.6f, -5.8f),
            angle = 0f,
            angVel = -8.5f,
            isBail = false
        ),
        StumpDebris(
            pos = Vec3(0f, 0.36f, 0f),
            vel = Vec3(impactX * 2.5f, 4.4f, -7.2f),
            angle = 0f,
            angVel = 11.2f,
            isBail = false
        ),
        StumpDebris(
            pos = Vec3(0.14f, 0.36f, 0f),
            vel = Vec3(1.5f + impactX * 1.8f, 3.2f, -5.4f),
            angle = 0f,
            angVel = 9.0f,
            isBail = false
        ),
        StumpDebris(
            pos = Vec3(-0.07f, 0.76f, 0f),
            vel = Vec3(-2.6f, 6.2f, -4.8f),
            angle = 0f,
            angVel = -16f,
            isBail = true
        ),
        StumpDebris(
            pos = Vec3(0.07f, 0.76f, 0f),
            vel = Vec3(2.8f, 5.8f, -5.2f),
            angle = 0f,
            angVel = 15f,
            isBail = true
        )
    )
}
