package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.SimulationEngine
import com.example.game.BattingPhysics
import com.example.game.FielderPos
import com.example.game.FootworkMode
import com.example.game.ShotPowerMode
import com.example.ui.theme.BoundaryCrimson
import com.example.ui.theme.CardBorder
import com.example.ui.theme.FloodlightCyan
import com.example.ui.theme.FloodlightWhite
import com.example.ui.theme.StadiumMidnight
import com.example.ui.theme.TrophyGold
import com.example.ui.theme.TurfEmerald
import com.example.ui.theme.TurfPitchTan
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin

/**
 * Circular Real Cricket-style 360° field radar mini-map showing boundary, 30-yd circle,
 * pitch, 9 live fielder positions, and the batter's aim arrow.
 */
@Composable
fun FieldRadarMiniMap(
    fielders: List<FielderPos>,
    shotAngleDeg: Float,
    powerMode: ShotPowerMode,
    isLeave: Boolean,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = CircleShape,
        color = Color(0xFF1F3B1F).copy(alpha = 0.80f),
        border = BorderStroke(1.5.dp, Color.White.copy(alpha = 0.85f)),
        modifier = modifier.size(82.dp)
    ) {
        Canvas(modifier = Modifier.fillMaxSize().padding(4.dp)) {
            val c = Offset(size.width / 2f, size.height / 2f)
            val r = size.minDimension / 2f

            // Inner 30-yard oval
            drawOval(
                color = Color.White.copy(alpha = 0.55f),
                topLeft = Offset(c.x - r * 0.44f, c.y - r * 0.54f),
                size = Size(r * 0.88f, r * 1.08f),
                style = Stroke(width = 1.4f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(5f, 4f)))
            )

            // Pitch strip
            drawRect(
                color = TurfPitchTan,
                topLeft = Offset(c.x - 2.5f, c.y - r * 0.22f),
                size = Size(5f, r * 0.44f)
            )

            // Aim vector line
            if (!isLeave) {
                val rad = shotAngleDeg * PI.toFloat() / 180f
                val aimLen = when (powerMode) {
                    ShotPowerMode.PUSH -> r * 0.46f
                    ShotPowerMode.STROKE -> r * 0.72f
                    ShotPowerMode.LOFT -> r * 0.90f
                }
                val aimColor = when (powerMode) {
                    ShotPowerMode.PUSH -> TurfEmerald
                    ShotPowerMode.STROKE -> FloodlightCyan
                    ShotPowerMode.LOFT -> TrophyGold
                }
                val end = Offset(c.x + sin(rad) * aimLen, c.y - cos(rad) * aimLen)
                drawLine(color = aimColor, start = c, end = end, strokeWidth = 2.6f, cap = StrokeCap.Round)
                drawCircle(color = aimColor, radius = 3.2f, center = end)
            }

            // 9 live fielder dots
            fielders.forEach { f ->
                val nx = (f.x / BattingPhysics.BOUNDARY_RADIUS).coerceIn(-0.92f, 0.92f)
                val nz = (f.z / BattingPhysics.BOUNDARY_RADIUS).coerceIn(-0.92f, 0.92f)
                drawCircle(
                    color = Color.White,
                    radius = 2.5f,
                    center = Offset(c.x + nx * r * 0.88f, c.y - nz * r * 0.88f)
                )
            }

            // Batter marker
            drawCircle(color = TrophyGold, radius = 2.6f, center = Offset(c.x, c.y + 4f))
        }
    }
}

/**
 * Horizontal EARLY | PERFECT | LATE broadcast timing bar matching Real Cricket HUD.
 */
@Composable
fun BroadcastTimingBar(
    timingProgress: Float,
    isBallInFlight: Boolean,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.width(142.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(10.dp)
                .clip(RoundedCornerShape(5.dp))
                .background(Color(0xFF0F172A).copy(alpha = 0.85f))
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height
                drawRoundRect(
                    brush = Brush.horizontalGradient(
                        0.0f to BoundaryCrimson,
                        0.28f to Color(0xFFF59E0B),
                        0.45f to TurfEmerald,
                        0.55f to TurfEmerald,
                        0.72f to Color(0xFFF59E0B),
                        1.0f to BoundaryCrimson
                    ),
                    cornerRadius = CornerRadius(5f, 5f)
                )
                // Sweet-spot highlight frame
                drawRect(
                    color = Color.White.copy(alpha = 0.9f),
                    topLeft = Offset(w * 0.44f, 0f),
                    size = Size(w * 0.12f, h),
                    style = Stroke(width = 1.6f)
                )
                // Moving needle
                val norm = if (isBallInFlight) (timingProgress * 0.52f).coerceIn(0.03f, 0.97f) else 0.50f
                val nx = w * norm
                drawRoundRect(
                    color = Color.White,
                    topLeft = Offset(nx - 3f, -1f),
                    size = Size(6f, h + 2f),
                    cornerRadius = CornerRadius(3f, 3f)
                )
            }
        }
        Spacer(Modifier.height(2.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFF0F172A).copy(alpha = 0.65f), RoundedCornerShape(4.dp))
                .padding(horizontal = 4.dp, vertical = 1.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text("EARLY", fontSize = 8.sp, fontWeight = FontWeight.Bold, color = BoundaryCrimson)
            Text("PERFECT", fontSize = 8.sp, fontWeight = FontWeight.ExtraBold, color = FloodlightWhite)
            Text("LATE", fontSize = 8.sp, fontWeight = FontWeight.Bold, color = TrophyGold)
        }
    }
}

/**
 * Compact RHB crease guard mover positioned under the field radar.
 */
@Composable
fun MoveBatsmanStrip(
    onMoveLeft: () -> Unit,
    onMoveRight: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(2.dp)) {
            Surface(
                shape = CircleShape,
                color = Color(0xFF1E293B).copy(alpha = 0.85f),
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.5f)),
                modifier = Modifier
                    .size(48.dp)
                    .clickable(onClick = onMoveLeft)
                    .testTag("move_batsman_left")
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                        contentDescription = "Move batsman left",
                        tint = FloodlightWhite,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(horizontal = 2.dp)) {
                Text("RHB", fontSize = 10.sp, fontWeight = FontWeight.ExtraBold, color = FloodlightWhite)
                Text("GUARD", fontSize = 7.sp, color = TrophyGold)
            }
            Surface(
                shape = CircleShape,
                color = Color(0xFF1E293B).copy(alpha = 0.85f),
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.5f)),
                modifier = Modifier
                    .size(48.dp)
                    .clickable(onClick = onMoveRight)
                    .testTag("move_batsman_right")
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                        contentDescription = "Move batsman right",
                        tint = FloodlightWhite,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
        }
    }
}

/**
 * 360° Virtual Analog Joystick inspired by Real Cricket mobile controls.
 * Dragging rotates the shot aim vector and slightly adjusts crease alignment.
 */
@Composable
fun ShotAimJoystick(
    shotAngleDeg: Float,
    onAimChange: (angleDeg: Float, footShiftNorm: Float) -> Unit,
    modifier: Modifier = Modifier
) {
    var knobOffset by remember { mutableStateOf(Offset.Zero) }
    val rad = shotAngleDeg * PI.toFloat() / 180f

    Box(
        modifier = modifier
            .size(116.dp)
            .pointerInput(Unit) {
                val maxR = size.width * 0.34f
                detectDragGestures(
                    onDragEnd = { knobOffset = Offset.Zero },
                    onDragCancel = { knobOffset = Offset.Zero }
                ) { change, _ ->
                    change.consume()
                    val cx = size.width / 2f
                    val cy = size.height / 2f
                    val dx = change.position.x - cx
                    val dy = change.position.y - cy
                    val d = hypot(dx, dy).coerceAtLeast(1f)
                    val clamped = d.coerceAtMost(maxR)
                    knobOffset = Offset(dx / d * clamped, dy / d * clamped)
                    if (d > 8f) {
                        val angle = (atan2(dx, -dy) * 180f / PI.toFloat())
                        val footNorm = (dx / maxR).coerceIn(-1f, 1f)
                        onAimChange(angle, footNorm)
                    }
                }
            }
            .testTag("shot_aim_joystick")
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val c = Offset(size.width / 2f, size.height / 2f)
            val r = size.minDimension / 2f

            // Outer metallic dark bevel ring
            drawCircle(
                brush = Brush.radialGradient(
                    listOf(Color(0xFF0F172A).copy(alpha = 0.75f), Color(0xFF334155).copy(alpha = 0.88f)),
                    center = c,
                    radius = r
                ),
                radius = r,
                center = c
            )
            drawCircle(
                color = Color.White.copy(alpha = 0.35f),
                radius = r - 2f,
                center = c,
                style = Stroke(width = 2.5f)
            )

            // 8 directional ring chevrons
            for (i in 0 until 8) {
                val a = i * (PI.toFloat() / 4f)
                val tip = Offset(c.x + sin(a) * (r * 0.90f), c.y - cos(a) * (r * 0.90f))
                val l = Offset(c.x + sin(a - 0.14f) * (r * 0.76f), c.y - cos(a - 0.14f) * (r * 0.76f))
                val rr = Offset(c.x + sin(a + 0.14f) * (r * 0.76f), c.y - cos(a + 0.14f) * (r * 0.76f))
                val tri = Path().apply { moveTo(tip.x, tip.y); lineTo(l.x, l.y); lineTo(rr.x, rr.y); close() }
                drawPath(tri, Color.White.copy(alpha = 0.48f))
            }

            // Active aim glow arc indicator
            val aimTip = Offset(c.x + sin(rad) * (r * 0.84f), c.y - cos(rad) * (r * 0.84f))
            drawCircle(color = TrophyGold, radius = 5f, center = aimTip)

            // Thumb puck
            val puckCenter = if (knobOffset == Offset.Zero) {
                Offset(c.x + sin(rad) * (r * 0.22f), c.y - cos(rad) * (r * 0.22f))
            } else {
                Offset(c.x + knobOffset.x, c.y + knobOffset.y)
            }
            drawCircle(
                brush = Brush.radialGradient(
                    listOf(Color(0xFF475569), Color(0xFF0F172A)),
                    center = puckCenter,
                    radius = r * 0.42f
                ),
                radius = r * 0.40f,
                center = puckCenter
            )
            drawCircle(
                color = FloodlightCyan.copy(alpha = 0.65f),
                radius = r * 0.40f,
                center = puckCenter,
                style = Stroke(width = 2f)
            )
            drawCircle(
                color = Color(0xFF1E293B),
                radius = r * 0.23f,
                center = puckCenter
            )
        }
    }
}

/**
 * Compact power selector (PUSH | STROKE | LOFT).
 */
@Composable
fun ShotPowerStrip(
    selected: ShotPowerMode,
    onSelect: (ShotPowerMode) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(modifier = modifier, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        ShotPowerMode.entries.forEach { mode ->
            val active = selected == mode
            val accent = when (mode) {
                ShotPowerMode.PUSH -> TurfEmerald
                ShotPowerMode.STROKE -> FloodlightCyan
                ShotPowerMode.LOFT -> TrophyGold
            }
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = if (active) accent.copy(alpha = 0.26f) else Color(0xFF1E293B).copy(alpha = 0.85f),
                border = BorderStroke(1.5.dp, if (active) accent else Color.White.copy(alpha = 0.40f)),
                modifier = Modifier
                    .height(48.dp)
                    .clickable { onSelect(mode) }
                    .testTag("power_mode_${mode.name.lowercase()}")
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.padding(horizontal = 10.dp)
                ) {
                    Text(
                        text = mode.label,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = if (active) accent else FloodlightWhite
                    )
                }
            }
        }
    }
}

/**
 * Compact footwork selector chip (BACK FOOT, ADVANCE, FRONT FOOT, LEAVE).
 */
@Composable
fun FootworkChip(
    label: String,
    mode: FootworkMode,
    selected: Boolean,
    accent: Color = FloodlightCyan,
    onSelect: (FootworkMode) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = if (selected) accent.copy(alpha = 0.28f) else Color(0xFF1E293B).copy(alpha = 0.82f),
        border = BorderStroke(1.5.dp, if (selected) accent else Color.White.copy(alpha = 0.42f)),
        modifier = modifier
            .height(48.dp)
            .clickable { onSelect(mode) }
            .testTag("footwork_${mode.name.lowercase()}")
    ) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 8.dp)) {
            Text(
                text = label,
                fontSize = 9.sp,
                fontWeight = FontWeight.ExtraBold,
                color = if (selected) accent else FloodlightWhite,
                maxLines = 1
            )
        }
    }
}

/**
 * Real Cricket-style bottom broadcast scoreboard strip with team badges, striker/non-striker
 * stats, score/overs, run rate / target, bowler figures, and commentary ticker.
 */
@Composable
fun BroadcastScoreboardStrip(
    userShortName: String,
    oppShortName: String,
    userColor: Color,
    oppColor: Color,
    strikerName: String,
    strikerRuns: Int,
    strikerBalls: Int,
    nonStrikerName: String,
    nonStrikerRuns: Int,
    nonStrikerBalls: Int,
    teamRuns: Int,
    teamWickets: Int,
    ballsBowled: Int,
    maxOvers: Int,
    targetScore: Int,
    isMatchMode: Boolean,
    bowlerName: String,
    bowlerRuns: Int,
    bowlerWickets: Int,
    commentary: String,
    modifier: Modifier = Modifier
) {
    val curRr = if (ballsBowled > 0) (teamRuns.toDouble() / (ballsBowled / 6.0)) else 0.0
    Column(modifier = modifier.fillMaxWidth()) {
        if (commentary.isNotBlank()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(StadiumMidnight.copy(alpha = 0.78f))
                    .padding(horizontal = 10.dp, vertical = 2.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = commentary,
                    fontSize = 10.sp,
                    color = TrophyGold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    fontWeight = FontWeight.Medium
                )
            }
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(44.dp)
                .background(Color(0xFFF8FAFC).copy(alpha = 0.96f)),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Left team badge
            Box(
                modifier = Modifier
                    .width(42.dp)
                    .height(44.dp)
                    .background(userColor),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = userShortName.take(3),
                    fontSize = 10.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White
                )
            }

            // Striker & Non-striker compact column
            Column(
                modifier = Modifier
                    .weight(1.05f)
                    .padding(horizontal = 6.dp),
                verticalArrangement = Arrangement.Center
            ) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(
                        text = "${strikerName.substringAfterLast(" ").take(9)}*",
                        fontSize = 9.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color(0xFF0F172A),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Text("$strikerRuns ($strikerBalls)", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = Color(0xFF0F172A))
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(
                        text = nonStrikerName.substringAfterLast(" ").take(9),
                        fontSize = 8.5.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color(0xFF475569),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Text("$nonStrikerRuns ($nonStrikerBalls)", fontSize = 8.5.sp, color = Color(0xFF475569))
                }
            }

            // Center maroon/gold broadcast score block
            Column(
                modifier = Modifier
                    .weight(1.25f)
                    .height(44.dp)
                    .background(Color(0xFF4C1D3D)),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = "$userShortName $teamRuns-$teamWickets  ${SimulationEngine.formatOvers(ballsBowled)} ($maxOvers)",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White,
                    maxLines = 1
                )
                val subText = if (isMatchMode && targetScore > 0) {
                    val need = (targetScore - teamRuns).coerceAtLeast(0)
                    val left = (maxOvers * 6 - ballsBowled).coerceAtLeast(0)
                    "NEED $need ($left) • RR %.2f".format(curRr)
                } else {
                    "CUR RR %.2f".format(curRr)
                }
                Text(
                    text = subText,
                    fontSize = 8.sp,
                    fontWeight = FontWeight.Bold,
                    color = TrophyGold,
                    maxLines = 1
                )
            }

            // Bowler figures
            Column(
                modifier = Modifier
                    .weight(0.9f)
                    .padding(horizontal = 5.dp),
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = bowlerName.substringAfterLast(" ").take(10),
                    fontSize = 9.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color(0xFF0F172A),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "$bowlerRuns-$bowlerWickets (${SimulationEngine.formatOvers(ballsBowled % 6)})",
                    fontSize = 8.5.sp,
                    color = Color(0xFF475569),
                    fontWeight = FontWeight.SemiBold
                )
            }

            // Right opponent badge
            Box(
                modifier = Modifier
                    .width(42.dp)
                    .height(44.dp)
                    .background(oppColor),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = oppShortName.take(3),
                    fontSize = 10.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White
                )
            }
        }
    }
}
