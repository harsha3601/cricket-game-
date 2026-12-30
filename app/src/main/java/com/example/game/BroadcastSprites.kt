package com.example.game

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import com.example.ui.theme.BoundaryCrimson
import com.example.ui.theme.FloodlightCyan
import com.example.ui.theme.FloodlightWhite
import com.example.ui.theme.TrophyGold
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.sin

enum class StadiumTime { DAY, NIGHT }

enum class GraphicsQuality(val label: String) {
    LOW("LOW"),
    MEDIUM("MED"),
    HIGH("HIGH");

    companion object {
        fun fromName(raw: String?): GraphicsQuality = entries.find { it.name == raw } ?: HIGH
    }
}

enum class CameraView(val label: String) {
    BROADCAST("TV"),
    ZOOM("ZOOM"),
    HIGH("HIGH")
}

enum class FootworkMode(val label: String) {
    FRONT_FOOT("FRONT"),
    BACK_FOOT("BACK"),
    ADVANCE("ADV"),
    LEAVE("LEAVE")
}

enum class ShotPowerMode(val label: String) {
    PUSH("PUSH"),
    STROKE("STROKE"),
    LOFT("LOFT")
}

/**
 * Rich articulated broadcast cricket character & Day/Night stadium renderer.
 */
object BroadcastSprites {

    private val SkinTone = Color(0xFFD6A077)
    private val PadWhite = Color(0xFFF1F5F9)
    private val PadShadow = Color(0xFFCBD5E1)
    private val ShoeColor = Color(0xFFE2E8F0)
    private val WillowWood = Color(0xFFF2D29B)
    private val WillowEdge = Color(0xFFC59B5E)

    fun DrawScope.drawStadiumSkyAndStands(
        w: Float,
        h: Float,
        timeMode: StadiumTime,
        animTime: Float,
        celebrationIntensity: Float,
        quality: GraphicsQuality = GraphicsQuality.HIGH
    ) {
        val horizonY = h * 0.36f

        if (timeMode == StadiumTime.DAY) {
            drawRect(
                brush = Brush.verticalGradient(
                    0f to Color(0xFF1D4ED8),
                    0.22f to Color(0xFF60A5FA),
                    0.38f to Color(0xFFDBEAFE),
                    1f to Color(0xFF14532D)
                )
            )
            // Soft daylight clouds
            listOf(w * 0.22f, w * 0.58f, w * 0.84f).forEachIndexed { idx, cx ->
                val drift = ((animTime * (4f + idx * 1.5f)) % (w * 0.2f)) - w * 0.1f
                drawOval(
                    color = Color.White.copy(alpha = 0.48f),
                    topLeft = Offset(cx + drift - 55f, h * 0.08f + idx * 14f),
                    size = Size(110f, 32f)
                )
            }
        } else {
            drawRect(
                brush = Brush.verticalGradient(
                    0f to Color(0xFF01040E),
                    0.26f to Color(0xFF0A1B36),
                    0.40f to Color(0xFF15345E),
                    1f to Color(0xFF0A381F)
                )
            )
            // Subtle twinkling night stars above the bowl (HIGH quality)
            if (quality == GraphicsQuality.HIGH) {
                for (s in 0 until 26) {
                    val sx = ((s * 67 + 19) % 100) / 100f * w
                    val sy = ((s * 43 + 11) % 24) / 100f * h
                    val twinkle = 0.25f + 0.55f * abs(sin(animTime * (1.2f + (s % 4) * 0.4f) + s))
                    drawCircle(Color.White.copy(alpha = twinkle), radius = if (s % 5 == 0) 1.8f else 1.2f, center = Offset(sx, sy))
                }
            }
        }

        // Upper roof canopy & curved bowl stands
        val bowlPath = Path().apply {
            moveTo(0f, horizonY + 18f)
            quadraticBezierTo(w * 0.5f, horizonY - 58f, w, horizonY + 18f)
            lineTo(w, horizonY + 86f)
            lineTo(0f, horizonY + 86f)
            close()
        }
        drawPath(
            path = bowlPath,
            brush = Brush.verticalGradient(
                colors = if (timeMode == StadiumTime.DAY) {
                    listOf(Color(0xFF334155), Color(0xFF1E293B))
                } else {
                    listOf(Color(0xFF102240), Color(0xFF071326))
                },
                startY = horizonY - 58f,
                endY = horizonY + 86f
            )
        )

        // Roof arch highlight
        val roofPath = Path().apply {
            moveTo(0f, horizonY - 2f)
            quadraticBezierTo(w * 0.5f, horizonY - 68f, w, horizonY - 2f)
        }
        drawPath(
            path = roofPath,
            color = if (timeMode == StadiumTime.DAY) Color(0xFFE2E8F0) else Color(0xFF475569),
            style = Stroke(width = 7f)
        )

        // Animated moving/cheering crowd dots (scaled by GraphicsQuality)
        val crowdCount = when (quality) {
            GraphicsQuality.LOW -> 28
            GraphicsQuality.MEDIUM -> 58
            GraphicsQuality.HIGH -> 92
        }
        val bounceAmp = if (quality == GraphicsQuality.LOW) 0f else (1.5f + celebrationIntensity * 7.5f)
        for (i in 0 until crowdCount) {
            val x = ((i * 53) % 100) / 100f * w
            val curve = (abs(x - w * 0.5f) / (w * 0.5f)) * 28f
            val baseY = horizonY - 18f + curve + ((i * 23) % 44)
            val jump = sin(animTime * (4f + (i % 5)) + i) * bounceAmp
            val col = when (i % 5) {
                0 -> TrophyGold.copy(alpha = 0.72f)
                1 -> FloodlightCyan.copy(alpha = 0.65f)
                2 -> Color(0xFFF43F5E).copy(alpha = 0.60f)
                3 -> Color.White.copy(alpha = 0.55f)
                else -> Color(0xFF22C55E).copy(alpha = 0.58f)
            }
            drawCircle(color = col, radius = if (i % 3 == 0) 2.8f else 2.0f, center = Offset(x, baseY - abs(jump)))
        }

        // LED Perimeter Ribbon Advertising Board
        val ledY = horizonY + 34f
        drawRect(
            brush = Brush.horizontalGradient(
                listOf(Color(0xFF0F172A), Color(0xFF1D4ED8), Color(0xFFF59E0B), Color(0xFF7E22CE), Color(0xFF0F172A))
            ),
            topLeft = Offset(0f, ledY),
            size = Size(w, 12f)
        )

        // Team Dugouts on Left & Right Wings
        listOf(w * 0.08f, w * 0.80f).forEach { dx ->
            drawRoundRect(
                color = if (timeMode == StadiumTime.DAY) Color(0xFF475569) else Color(0xFF1E293B),
                topLeft = Offset(dx, ledY - 10f),
                size = Size(w * 0.12f, 20f),
                cornerRadius = CornerRadius(4f, 4f)
            )
            drawRect(
                color = TrophyGold.copy(alpha = 0.55f),
                topLeft = Offset(dx + 4f, ledY - 7f),
                size = Size(w * 0.12f - 8f, 3f)
            )
        }

        // Sightscreen centered behind bowler
        drawRoundRect(
            color = if (timeMode == StadiumTime.DAY) Color(0xFFF8FAFC) else Color(0xFFE2E8F0).copy(alpha = 0.92f),
            topLeft = Offset(w * 0.405f, ledY - 22f),
            size = Size(w * 0.19f, 32f),
            cornerRadius = CornerRadius(4f, 4f)
        )

        // Floodlight towers (blazing with volumetric light cones at night!)
        listOf(w * 0.13f, w * 0.87f).forEach { tx ->
            drawLine(
                color = Color(0xFF475569),
                start = Offset(tx, horizonY),
                end = Offset(tx, h * 0.09f),
                strokeWidth = 6f
            )
            if (timeMode == StadiumTime.NIGHT) {
                // Volumetric floodlight god-ray cone (HIGH quality)
                if (quality == GraphicsQuality.HIGH) {
                    val beamTargetX = if (tx < w * 0.5f) w * 0.46f else w * 0.54f
                    val cone = Path().apply {
                        moveTo(tx - 16f, h * 0.09f)
                        lineTo(tx + 16f, h * 0.09f)
                        lineTo(beamTargetX + w * 0.16f, horizonY + 180f)
                        lineTo(beamTargetX - w * 0.16f, horizonY + 180f)
                        close()
                    }
                    drawPath(
                        path = cone,
                        brush = Brush.verticalGradient(
                            0f to FloodlightWhite.copy(alpha = 0.13f),
                            0.45f to FloodlightCyan.copy(alpha = 0.06f),
                            1f to Color.Transparent,
                            startY = h * 0.09f,
                            endY = horizonY + 180f
                        )
                    )
                }
                drawCircle(
                    brush = Brush.radialGradient(
                        listOf(Color.White.copy(alpha = 0.94f), FloodlightCyan.copy(alpha = 0.30f), Color.Transparent),
                        center = Offset(tx, h * 0.09f),
                        radius = w * 0.26f
                    ),
                    radius = w * 0.26f,
                    center = Offset(tx, h * 0.09f)
                )
            }
            drawRoundRect(
                color = if (timeMode == StadiumTime.NIGHT) Color.White else Color(0xFFCBD5E1),
                topLeft = Offset(tx - 18f, h * 0.078f),
                size = Size(36f, 16f),
                cornerRadius = CornerRadius(4f, 4f)
            )
        }

        // Celebration Fireworks & Pyrotechnics on SIX / Victory! (MED & HIGH)
        if (celebrationIntensity > 0.15f && quality != GraphicsQuality.LOW) {
            val centers = listOf(
                Offset(w * 0.26f, h * 0.16f),
                Offset(w * 0.74f, h * 0.14f),
                Offset(w * 0.50f, h * 0.11f)
            )
            centers.forEachIndexed { cIdx, c ->
                val spread = (1f - celebrationIntensity * 0.35f) * 48f + 16f
                for (ray in 0 until 12) {
                    val ang = ray * (2f * PI.toFloat() / 12f) + animTime * 0.6f
                    val ex = c.x + cos(ang) * spread
                    val ey = c.y + sin(ang) * spread
                    val col = when ((ray + cIdx) % 3) {
                        0 -> TrophyGold
                        1 -> FloodlightCyan
                        else -> Color(0xFFFB7185)
                    }
                    drawLine(
                        color = col.copy(alpha = celebrationIntensity.coerceIn(0f, 1f)),
                        start = Offset(c.x + cos(ang) * (spread * 0.3f), c.y + sin(ang) * (spread * 0.3f)),
                        end = Offset(ex, ey),
                        strokeWidth = 3f,
                        cap = StrokeCap.Round
                    )
                }
            }
        }
    }

    fun DrawScope.drawArticulatedBatsman(
        footX: Float,
        jerseyColor: Color,
        accentColor: Color,
        swingProgress: Float,
        shotAngleDeg: Float,
        footwork: FootworkMode,
        isCelebrating: Boolean,
        runOffsetZ: Float,
        animTime: Float,
        w: Float, h: Float,
        camPos: Vec3, camTargetY: Float, camTargetZ: Float,
        shakeX: Float, shakeY: Float
    ) {
        val bx = footX - 0.34f
        val zPos = 0.85f + runOffsetZ + when (footwork) {
            FootworkMode.ADVANCE -> 0.55f
            FootworkMode.BACK_FOOT -> -0.28f
            else -> 0f
        }
        val feet = BattingPhysics.project(Vec3(bx, 0f, zPos), w, h, camPos, camTargetY, camTargetZ, shakeX, shakeY)
        val head = BattingPhysics.project(Vec3(bx, 1.78f, zPos), w, h, camPos, camTargetY, camTargetZ, shakeX, shakeY)
        if (!feet.visible || !head.visible) return

        val bh = abs(feet.y - head.y).coerceIn(30f, 220f)
        val alpha = 0.90f

        // Ground shadow
        drawOval(
            color = Color.Black.copy(alpha = 0.42f),
            topLeft = Offset(feet.x - bh * 0.28f, feet.y - bh * 0.06f),
            size = Size(bh * 0.56f, bh * 0.13f)
        )

        val stride = if (abs(runOffsetZ) > 0.2f) sin(animTime * 18f) * bh * 0.12f else 0f
        val frontFootShift = if (footwork == FootworkMode.FRONT_FOOT) bh * 0.08f else 0f

        // Shoes / spikes
        drawOval(ShoeColor, Offset(feet.x - bh * 0.17f - stride * 0.3f, feet.y - bh * 0.05f), Size(bh * 0.14f, bh * 0.07f))
        drawOval(ShoeColor, Offset(feet.x + bh * 0.04f + frontFootShift + stride * 0.3f, feet.y - bh * 0.05f), Size(bh * 0.14f, bh * 0.07f))

        // Sculpted Batting Pads with Horizontal Straps
        listOf(-bh * 0.09f - stride * 0.3f, bh * 0.08f + frontFootShift + stride * 0.3f).forEach { ox ->
            drawRoundRect(
                color = PadWhite.copy(alpha = alpha),
                topLeft = Offset(feet.x + ox - bh * 0.06f, feet.y - bh * 0.44f),
                size = Size(bh * 0.12f, bh * 0.41f),
                cornerRadius = CornerRadius(bh * 0.05f, bh * 0.05f)
            )
            // Knee roll lines
            drawLine(PadShadow, Offset(feet.x + ox - bh * 0.055f, feet.y - bh * 0.29f), Offset(feet.x + ox + bh * 0.055f, feet.y - bh * 0.29f), 2f)
            drawLine(PadShadow, Offset(feet.x + ox - bh * 0.055f, feet.y - bh * 0.22f), Offset(feet.x + ox + bh * 0.055f, feet.y - bh * 0.22f), 2f)
        }

        // Athletic Trousers
        drawRoundRect(
            color = jerseyColor.copy(alpha = 0.85f),
            topLeft = Offset(feet.x - bh * 0.13f, feet.y - bh * 0.50f),
            size = Size(bh * 0.26f, bh * 0.16f),
            cornerRadius = CornerRadius(bh * 0.06f, bh * 0.06f)
        )

        // Torso / Franchise Jersey with shoulder accent & jersey number
        drawRoundRect(
            brush = Brush.verticalGradient(
                listOf(jerseyColor.copy(alpha = alpha), jerseyColor.copy(alpha = alpha * 0.82f)),
                startY = feet.y - bh * 0.80f,
                endY = feet.y - bh * 0.46f
            ),
            topLeft = Offset(feet.x - bh * 0.16f, feet.y - bh * 0.80f),
            size = Size(bh * 0.32f, bh * 0.34f),
            cornerRadius = CornerRadius(bh * 0.09f, bh * 0.09f)
        )
        // Accent stripe
        drawRect(accentColor, Offset(feet.x - bh * 0.15f, feet.y - bh * 0.72f), Size(bh * 0.30f, bh * 0.05f))

        // Neck + Face + Helmet with Protective Visor Grille
        val hCenter = Offset(feet.x, feet.y - bh * 0.91f)
        drawCircle(SkinTone, bh * 0.105f, hCenter)
        drawArc(
            color = jerseyColor.copy(alpha = 0.96f),
            startAngle = 175f,
            sweepAngle = 190f,
            useCenter = true,
            topLeft = Offset(hCenter.x - bh * 0.125f, hCenter.y - bh * 0.13f),
            size = Size(bh * 0.25f, bh * 0.24f)
        )
        // Helmet peak, specular crown highlight & protective visor grille
        drawArc(
            color = Color.White.copy(alpha = 0.34f),
            startAngle = 210f,
            sweepAngle = 70f,
            useCenter = false,
            topLeft = Offset(hCenter.x - bh * 0.095f, hCenter.y - bh * 0.105f),
            size = Size(bh * 0.19f, bh * 0.14f),
            style = Stroke(width = 2.5f)
        )
        drawLine(accentColor, Offset(hCenter.x - bh * 0.11f, hCenter.y - bh * 0.01f), Offset(hCenter.x + bh * 0.13f, hCenter.y - bh * 0.01f), 2.5f)
        drawLine(Color(0xFF94A3B8), Offset(hCenter.x + bh * 0.02f, hCenter.y + bh * 0.04f), Offset(hCenter.x + bh * 0.12f, hCenter.y + bh * 0.04f), 1.8f)
        drawLine(Color(0xFF94A3B8), Offset(hCenter.x + bh * 0.04f, hCenter.y + bh * 0.07f), Offset(hCenter.x + bh * 0.11f, hCenter.y + bh * 0.07f), 1.4f)

        // Arms, Gloves & Animated Bat Swing / Celebration Raise
        val hand = Offset(feet.x + bh * 0.14f, feet.y - bh * 0.56f)
        val swingAngle = when {
            isCelebrating -> -175f + sin(animTime * 8f) * 10f // Raise bat to crowd!
            footwork == FootworkMode.LEAVE -> -160f
            swingProgress > 0f -> -112f + swingProgress * 205f + shotAngleDeg * 0.36f
            else -> -134f
        }
        // Shoulder -> Hand arm line
        drawLine(
            color = SkinTone,
            start = Offset(feet.x + bh * 0.13f, feet.y - bh * 0.72f),
            end = hand,
            strokeWidth = bh * 0.075f,
            cap = StrokeCap.Round
        )
        // Batting glove
        drawCircle(PadWhite, bh * 0.052f, hand)

        rotate(degrees = swingAngle, pivot = hand) {
            drawLine(Color(0xFF0F172A), hand, Offset(hand.x, hand.y + bh * 0.19f), bh * 0.048f, cap = StrokeCap.Round)
            drawRoundRect(
                color = WillowWood,
                topLeft = Offset(hand.x - bh * 0.056f, hand.y + bh * 0.17f),
                size = Size(bh * 0.112f, bh * 0.42f),
                cornerRadius = CornerRadius(6f, 6f)
            )
            drawRoundRect(
                color = WillowEdge,
                topLeft = Offset(hand.x - bh * 0.056f, hand.y + bh * 0.17f),
                size = Size(bh * 0.112f, bh * 0.42f),
                cornerRadius = CornerRadius(6f, 6f),
                style = Stroke(1.6f)
            )
            drawRect(TrophyGold, Offset(hand.x - bh * 0.032f, hand.y + bh * 0.27f), Size(bh * 0.064f, bh * 0.13f))
        }
    }

    fun DrawScope.drawArticulatedBowler(
        worldZ: Float,
        jerseyColor: Color,
        accentColor: Color,
        runPhase: Float,
        isDelivering: Boolean,
        isSpin: Boolean,
        isCelebrating: Boolean,
        w: Float, h: Float,
        camPos: Vec3, camTargetY: Float, camTargetZ: Float,
        shakeX: Float, shakeY: Float
    ) {
        val jumpY = if (isDelivering && !isSpin) sin(runPhase * PI.toFloat()).coerceAtLeast(0f) * 0.48f else 0f
        val bp = BattingPhysics.project(Vec3(0.32f, jumpY, worldZ), w, h, camPos, camTargetY, camTargetZ, shakeX, shakeY)
        if (!bp.visible) return
        val bh = (bp.scale * 1.88f).coerceIn(20f, 108f)

        val shadow = BattingPhysics.project(Vec3(0.32f, 0f, worldZ), w, h, camPos, camTargetY, camTargetZ, shakeX, shakeY)
        if (shadow.visible) {
            drawOval(Color.Black.copy(alpha = 0.35f), Offset(shadow.x - bh * 0.2f, shadow.y - bh * 0.05f), Size(bh * 0.4f, bh * 0.1f))
        }

        val stride = sin(runPhase * 16f) * bh * 0.14f
        // Legs running
        drawLine(jerseyColor, Offset(bp.x - bh * 0.06f, bp.y - bh * 0.40f), Offset(bp.x - bh * 0.09f - stride * 0.5f, bp.y), bh * 0.10f, cap = StrokeCap.Round)
        drawLine(jerseyColor, Offset(bp.x + bh * 0.06f, bp.y - bh * 0.40f), Offset(bp.x + bh * 0.09f + stride * 0.5f, bp.y), bh * 0.10f, cap = StrokeCap.Round)
        // Torso
        drawRoundRect(
            color = jerseyColor,
            topLeft = Offset(bp.x - bh * 0.14f, bp.y - bh * 0.78f),
            size = Size(bh * 0.28f, bh * 0.38f),
            cornerRadius = CornerRadius(bh * 0.08f, bh * 0.08f)
        )
        drawRect(accentColor, Offset(bp.x - bh * 0.13f, bp.y - bh * 0.66f), Size(bh * 0.26f, bh * 0.05f))
        // Head + Hair
        drawCircle(SkinTone, bh * 0.105f, Offset(bp.x, bp.y - bh * 0.89f))
        drawArc(Color(0xFF1E293B), 180f, 180f, true, Offset(bp.x - bh * 0.11f, bp.y - bh * 1.0f), Size(bh * 0.22f, bh * 0.16f))

        // Bowling arm action (high coil or celebration arms up!)
        val armAngle = when {
            isCelebrating -> -bh * 0.38f
            isDelivering -> -bh * 0.42f + (runPhase * bh * 0.55f)
            else -> stride
        }
        drawLine(SkinTone, Offset(bp.x + bh * 0.13f, bp.y - bh * 0.72f), Offset(bp.x + bh * 0.25f, bp.y - bh * 0.72f + armAngle), bh * 0.07f, cap = StrokeCap.Round)
        if (isCelebrating) {
            drawLine(SkinTone, Offset(bp.x - bh * 0.13f, bp.y - bh * 0.72f), Offset(bp.x - bh * 0.25f, bp.y - bh * 1.08f), bh * 0.07f, cap = StrokeCap.Round)
        }
    }

    fun DrawScope.drawWicketKeeper(
        jerseyColor: Color,
        diveX: Float,
        w: Float, h: Float,
        camPos: Vec3, camTargetY: Float, camTargetZ: Float,
        shakeX: Float, shakeY: Float
    ) {
        val kp = BattingPhysics.project(Vec3(0.05f + diveX, 0f, -2.5f), w, h, camPos, camTargetY, camTargetZ, shakeX, shakeY)
        if (!kp.visible) return
        val kh = (kp.scale * 1.35f).coerceIn(18f, 95f)
        drawOval(Color.Black.copy(alpha = 0.3f), Offset(kp.x - kh * 0.28f, kp.y - kh * 0.06f), Size(kh * 0.56f, kh * 0.12f))
        // Crouched torso & pads
        drawRoundRect(jerseyColor.copy(alpha = 0.72f), Offset(kp.x - kh * 0.20f, kp.y - kh * 0.58f), Size(kh * 0.40f, kh * 0.36f), CornerRadius(kh * 0.1f, kh * 0.1f))
        drawCircle(PadWhite.copy(alpha = 0.75f), kh * 0.09f, Offset(kp.x - kh * 0.22f, kp.y - kh * 0.38f))
        drawCircle(PadWhite.copy(alpha = 0.75f), kh * 0.09f, Offset(kp.x + kh * 0.22f, kp.y - kh * 0.38f))
        drawCircle(jerseyColor, kh * 0.12f, Offset(kp.x, kp.y - kh * 0.68f))
    }

    fun DrawScope.drawUmpire(
        signal: String, // "NONE", "OUT", "SIX", "FOUR"
        w: Float, h: Float,
        camPos: Vec3, camTargetY: Float, camTargetZ: Float,
        shakeX: Float, shakeY: Float
    ) {
        val up = BattingPhysics.project(Vec3(-0.92f, 0f, BattingPhysics.PITCH_LENGTH + 1.1f), w, h, camPos, camTargetY, camTargetZ, shakeX, shakeY)
        if (!up.visible) return
        val uh = (up.scale * 1.82f).coerceIn(16f, 76f)
        drawLine(Color(0xFF1E293B), Offset(up.x - uh * 0.06f, up.y - uh * 0.40f), Offset(up.x - uh * 0.07f, up.y), uh * 0.09f, cap = StrokeCap.Round)
        drawLine(Color(0xFF1E293B), Offset(up.x + uh * 0.06f, up.y - uh * 0.40f), Offset(up.x + uh * 0.07f, up.y), uh * 0.09f, cap = StrokeCap.Round)
        drawRoundRect(Color(0xFFF1F5F9), Offset(up.x - uh * 0.13f, up.y - uh * 0.75f), Size(uh * 0.26f, uh * 0.36f), CornerRadius(6f, 6f))
        drawCircle(SkinTone, uh * 0.095f, Offset(up.x, up.y - uh * 0.86f))
        // Wide-brim white sun hat
        drawOval(Color.White, Offset(up.x - uh * 0.19f, up.y - uh * 0.96f), Size(uh * 0.38f, uh * 0.08f))
        when (signal) {
            "SIX" -> {
                drawLine(Color(0xFFF1F5F9), Offset(up.x - uh * 0.12f, up.y - uh * 0.70f), Offset(up.x - uh * 0.16f, up.y - uh * 1.12f), uh * 0.06f, cap = StrokeCap.Round)
                drawLine(Color(0xFFF1F5F9), Offset(up.x + uh * 0.12f, up.y - uh * 0.70f), Offset(up.x + uh * 0.16f, up.y - uh * 1.12f), uh * 0.06f, cap = StrokeCap.Round)
            }
            "OUT" -> {
                drawLine(Color(0xFFF1F5F9), Offset(up.x + uh * 0.12f, up.y - uh * 0.70f), Offset(up.x + uh * 0.14f, up.y - uh * 1.14f), uh * 0.06f, cap = StrokeCap.Round)
            }
            "FOUR" -> {
                drawLine(Color(0xFFF1F5F9), Offset(up.x + uh * 0.12f, up.y - uh * 0.68f), Offset(up.x + uh * 0.34f, up.y - uh * 0.68f), uh * 0.06f, cap = StrokeCap.Round)
            }
        }
    }

    fun DrawScope.drawNonStriker(
        jerseyColor: Color,
        runOffsetZ: Float,
        w: Float, h: Float,
        camPos: Vec3, camTargetY: Float, camTargetZ: Float,
        shakeX: Float, shakeY: Float
    ) {
        val np = BattingPhysics.project(Vec3(-1.15f, 0f, BattingPhysics.PITCH_LENGTH - 1.2f - runOffsetZ), w, h, camPos, camTargetY, camTargetZ, shakeX, shakeY)
        if (!np.visible) return
        val nh = (np.scale * 1.78f).coerceIn(14f, 70f)
        drawLine(PadWhite, Offset(np.x - nh * 0.05f, np.y - nh * 0.38f), Offset(np.x - nh * 0.06f, np.y), nh * 0.09f, cap = StrokeCap.Round)
        drawLine(PadWhite, Offset(np.x + nh * 0.05f, np.y - nh * 0.38f), Offset(np.x + nh * 0.06f, np.y), nh * 0.09f, cap = StrokeCap.Round)
        drawRoundRect(jerseyColor, Offset(np.x - nh * 0.12f, np.y - nh * 0.74f), Size(nh * 0.24f, nh * 0.36f), CornerRadius(5f, 5f))
        drawCircle(jerseyColor, nh * 0.105f, Offset(np.x, np.y - nh * 0.85f))
    }

    fun DrawScope.drawFielderSprite(
        f: FielderPos,
        jerseyColor: Color,
        isDiving: Boolean,
        w: Float, h: Float,
        camPos: Vec3, camTargetY: Float, camTargetZ: Float,
        shakeX: Float, shakeY: Float
    ) {
        val fp = BattingPhysics.project(Vec3(f.x, 0f, f.z), w, h, camPos, camTargetY, camTargetZ, shakeX, shakeY)
        if (!fp.visible) return
        val fh = (fp.scale * 1.75f).coerceIn(10f, 44f)
        drawOval(Color.Black.copy(alpha = 0.35f), Offset(fp.x - fh * 0.28f, fp.y - fh * 0.07f), Size(fh * 0.56f, fh * 0.14f))
        if (isDiving) {
            rotate(degrees = 72f, pivot = Offset(fp.x, fp.y - fh * 0.22f)) {
                drawLine(jerseyColor, Offset(fp.x, fp.y - fh * 0.12f), Offset(fp.x, fp.y - fh * 0.68f), (fh * 0.26f).coerceAtLeast(3f), cap = StrokeCap.Round)
                drawCircle(SkinTone, (fh * 0.13f).coerceAtLeast(2f), Offset(fp.x, fp.y - fh * 0.80f))
            }
        } else {
            drawLine(jerseyColor, Offset(fp.x, fp.y - fh * 0.14f), Offset(fp.x, fp.y - fh * 0.68f), (fh * 0.26f).coerceAtLeast(3f), cap = StrokeCap.Round)
            drawCircle(SkinTone, (fh * 0.13f).coerceAtLeast(2f), Offset(fp.x, fp.y - fh * 0.82f))
        }
    }
}
