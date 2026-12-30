package com.example.game

import com.example.data.TimingGrade
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin
import kotlin.random.Random

enum class ArenaRole(val label: String) {
    BAT("BAT"),
    BOWL("BOWL")
}

/**
 * Generates realistic deliveries from user-selected line, length, type, and speed-meter accuracy,
 * and computes smart AI batting responses (including BOWLED, CAUGHT, boundaries, and dots).
 */
object BowlingEngine {

    fun buildUserDelivery(
        type: DeliveryType,
        targetPitchX: Float,
        targetPitchZ: Float,
        meterNorm: Float, // 0..1 where 0.45..0.60 is PERFECT golden release
        bowlerRating: Int
    ): DeliverySpec {
        val actualType = if (type == DeliveryType.AUTO) DeliveryType.FAST else type
        val accuracyErr = abs(meterNorm - 0.52f)
        val releaseBonus = when {
            accuracyErr <= 0.08f -> 1.07f
            accuracyErr <= 0.18f -> 1.00f
            else -> 0.88f
        }
        val speedScale = (0.93f + (bowlerRating.coerceIn(55, 98) - 70) * 0.0045f) * releaseBonus

        val baseSpeedKmh = when (actualType) {
            DeliveryType.FAST -> 143f * speedScale
            DeliveryType.IN_SWING -> 136f * speedScale
            DeliveryType.OUT_SWING -> 136f * speedScale
            DeliveryType.BOUNCER -> 141f * speedScale
            DeliveryType.YORKER -> 142f * speedScale
            DeliveryType.OFF_SPIN -> 89f * speedScale
            DeliveryType.LEG_SPIN -> 87f * speedScale
            DeliveryType.AUTO -> 136f * speedScale
        }

        val vzSpeed = (baseSpeedKmh / 3.6f) * 0.56f
        val jitter = (accuracyErr * 0.55f).coerceAtMost(0.28f)
        val pitchX = (targetPitchX + Random.nextDouble(-jitter.toDouble(), jitter.toDouble()).toFloat()).coerceIn(-1.1f, 1.1f)
        val pitchZ = (targetPitchZ + Random.nextDouble(-jitter.toDouble() * 2.5, jitter.toDouble() * 2.5).toFloat()).coerceIn(1.5f, 12.5f)

        val swingAccelX = when (actualType) {
            DeliveryType.IN_SWING -> -1.55f * releaseBonus
            DeliveryType.OUT_SWING -> 1.55f * releaseBonus
            else -> 0f
        }
        val spinTurnVx = when (actualType) {
            DeliveryType.OFF_SPIN -> -2.25f * releaseBonus
            DeliveryType.LEG_SPIN -> 2.45f * releaseBonus
            else -> 0f
        }
        val restitutionY = when (actualType) {
            DeliveryType.BOUNCER -> 0.82f
            DeliveryType.YORKER -> 0.46f
            DeliveryType.OFF_SPIN, DeliveryType.LEG_SPIN -> 0.68f
            else -> 0.62f
        }

        val startPos = Vec3(
            x = if (actualType == DeliveryType.OFF_SPIN || actualType == DeliveryType.LEG_SPIN) 0.34f else 0.28f,
            y = if (actualType == DeliveryType.OFF_SPIN || actualType == DeliveryType.LEG_SPIN) 2.26f else 2.10f,
            z = BattingPhysics.PITCH_LENGTH - 0.5f
        )

        val flightDist = (startPos.z - pitchZ).coerceAtLeast(1.2f)
        val timeToBounce = (flightDist / vzSpeed).coerceAtLeast(0.16f)
        val initialVy = (0f - startPos.y + 0.5f * BattingPhysics.GRAVITY * timeToBounce * timeToBounce) / timeToBounce
        val initialVx = (pitchX - startPos.x - 0.5f * swingAccelX * timeToBounce * timeToBounce) / timeToBounce
        val arrivalTimeSec = ((startPos.z - BattingPhysics.CREASE_Z) / vzSpeed)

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
     * Evaluates an AI batter swing against the user's bowled delivery.
     * Good yorkers, stump-attacking seamers, and accurate speed-meter releases increase wicket odds.
     */
    fun resolveAiBatterShot(
        ballPos: Vec3,
        ballVel: Vec3,
        delivery: DeliverySpec,
        meterNorm: Float,
        batterRating: Int,
        rng: Random = Random.Default
    ): Pair<Vec3, ShotOutcome>? {
        val accuracyErr = abs(meterNorm - 0.52f)
        val attackingStumps = abs(delivery.pitchX) <= 0.36f
        val isGreatLength = delivery.pitchZ <= 3.1f || delivery.pitchZ in 4.6f..6.9f

        // Chance AI gets beaten completely (could be bowled if on stumps!)
        val beatChance = (0.18f +
            (if (accuracyErr <= 0.08f) 0.18f else 0f) +
            (if (isGreatLength) 0.10f else 0f) +
            (if (attackingStumps) 0.08f else 0f) -
            (batterRating - 75) * 0.004f).coerceIn(0.08f, 0.56f)

        if (rng.nextFloat() < beatChance) {
            return null // AI beaten — ball continues toward stumps / keeper!
        }

        val edgeChance = (0.12f + if (accuracyErr <= 0.09f) 0.10f else 0f).coerceIn(0.08f, 0.28f)
        val isMistimed = rng.nextFloat() < edgeChance
        val angleDeg = rng.nextDouble(-128.0, 128.0).toFloat()
        val isLofted = isMistimed || rng.nextFloat() < 0.36f
        val rad = (angleDeg * PI / 180.0).toFloat()

        val speedMs = when {
            isMistimed -> rng.nextDouble(13.0, 20.5).toFloat()
            isLofted -> rng.nextDouble(22.0, 32.5).toFloat()
            else -> rng.nextDouble(16.0, 27.0).toFloat()
        }
        val launchDeg = when {
            isMistimed -> rng.nextDouble(34.0, 52.0).toFloat()
            isLofted -> rng.nextDouble(24.0, 36.0).toFloat()
            else -> rng.nextDouble(4.0, 12.0).toFloat()
        }
        val launchRad = (launchDeg * PI / 180.0).toFloat()
        val vH = speedMs * cos(launchRad)
        val vU = speedMs * sin(launchRad)
        val exitVel = Vec3(sin(rad) * vH, vU, cos(rad) * vH)
        val dist = BattingPhysics.estimateLandingDistance(ballPos, exitVel, isLofted)
        val shotName = BattingPhysics.shotNameForAngle(angleDeg, isLofted)

        return exitVel to ShotOutcome(
            runs = 0,
            isWicket = false,
            wicketType = "",
            shotName = if (isMistimed) "Leading Edge" else shotName,
            timing = if (isMistimed) TimingGrade.EARLY else TimingGrade.GOOD,
            exitSpeedKmh = speedMs * 3.6f * 1.1f,
            distanceMeters = dist,
            angleDeg = angleDeg,
            isLofted = isLofted,
            headline = if (isMistimed) "IN THE AIR! Chance!" else "STRUCK! $shotName"
        )
    }

    fun speedGradeLabel(meterNorm: Float): String = when {
        abs(meterNorm - 0.52f) <= 0.08f -> "PERFECT RELEASE!"
        abs(meterNorm - 0.52f) <= 0.18f -> "GOOD PACE"
        meterNorm < 0.34f -> "SLOWER BALL"
        else -> "SPRAYED WIDE"
    }
}
