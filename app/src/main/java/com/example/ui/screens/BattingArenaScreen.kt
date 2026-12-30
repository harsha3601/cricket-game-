package com.example.ui.screens

import android.app.Activity
import android.content.pm.ActivityInfo
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.runtime.DisposableEffect
import androidx.compose.ui.platform.LocalContext
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.NightsStay
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PieChart
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material.icons.filled.SportsCricket
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.audio.CricketCommentary
import com.example.audio.SoundEngine
import com.example.data.MatchFixture
import com.example.data.SavedMatchSnapshot
import com.example.data.SimulationEngine
import com.example.data.TimingGrade
import com.example.data.TournamentState
import com.example.data.WagonWheelShot
import com.example.game.ArenaRole
import com.example.game.BallPhase
import com.example.game.BattingPhysics
import com.example.game.BowlingEngine
import com.example.game.BroadcastSprites.drawArticulatedBatsman
import com.example.game.BroadcastSprites.drawArticulatedBowler
import com.example.game.BroadcastSprites.drawFielderSprite
import com.example.game.BroadcastSprites.drawNonStriker
import com.example.game.BroadcastSprites.drawStadiumSkyAndStands
import com.example.game.BroadcastSprites.drawUmpire
import com.example.game.BroadcastSprites.drawWicketKeeper
import com.example.game.CameraView
import com.example.game.DeliveryFrame
import com.example.game.DeliveryType
import com.example.game.FielderPos
import com.example.game.FootworkMode
import com.example.game.GraphicsQuality
import com.example.game.ShotOutcome
import com.example.game.ShotPowerMode
import com.example.game.StadiumTime
import com.example.game.StumpDebris
import com.example.game.Vec3
import com.example.ui.components.BroadcastScoreboardStrip
import com.example.ui.components.BroadcastTimingBar
import com.example.ui.components.FieldRadarMiniMap
import com.example.ui.components.FootworkChip
import com.example.ui.components.MoveBatsmanStrip
import com.example.ui.components.ShotAimJoystick
import com.example.ui.components.ShotPowerStrip
import com.example.ui.theme.BoundaryCrimson
import com.example.ui.theme.CardBorder
import com.example.ui.theme.CardSurface
import com.example.ui.theme.CardSurfaceHigh
import com.example.ui.theme.FloodlightCyan
import com.example.ui.theme.FloodlightWhite
import com.example.ui.theme.StadiumMidnight
import com.example.ui.theme.TrophyGold
import com.example.ui.theme.TurfEmerald
import com.example.ui.theme.TurfEmeraldDeep
import com.example.ui.theme.TurfPitchEdge
import com.example.ui.theme.TurfPitchTan
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.sin
import kotlin.random.Random

private fun cameraPreset(view: CameraView): Triple<Vec3, Float, Float> = when (view) {
    CameraView.BROADCAST -> Triple(Vec3(0f, 3.35f, -6.5f), 0.72f, 11.8f)
    CameraView.ZOOM -> Triple(Vec3(0f, 2.35f, -4.3f), 0.96f, 9.6f)
    CameraView.HIGH -> Triple(Vec3(0f, 6.20f, -9.8f), 0.45f, 13.5f)
}

@Composable
fun BattingArenaScreen(
    state: TournamentState,
    matchFixture: MatchFixture?,
    onRecordNetShot: (WagonWheelShot) -> Unit,
    onRecordNetHighScore: (Int) -> Unit,
    onFinishMatch: (
        fixtureId: String,
        userRuns: Int,
        userWickets: Int,
        userBalls: Int,
        oppRuns: Int,
        oppWickets: Int,
        oppBalls: Int,
        strikerRunsMap: Map<String, Pair<Int, Int>>
    ) -> Unit,
    onExit: () -> Unit,
    soundEngine: SoundEngine? = null,
    onCommentary: (String) -> Unit = {},
    initialGraphicsQuality: String = "HIGH",
    onUpdateGraphics: (String) -> Unit = {},
    onSaveMatchSnapshot: (SavedMatchSnapshot) -> Unit = {},
    onClearSavedMatch: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    // Lock to landscape full-screen while playing a match, restore on exit
    DisposableEffect(Unit) {
        val activity = context as? Activity
        val prev = activity?.requestedOrientation ?: ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
        activity?.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
        onDispose {
            activity?.requestedOrientation = prev
        }
    }

    val isMatchMode = matchFixture != null
    val haptics = LocalHapticFeedback.current
    val focusRequester = remember { FocusRequester() }
    val saved = remember(matchFixture?.id) {
        if (matchFixture != null && state.savedMatch?.fixtureId == matchFixture.id) state.savedMatch else null
    }

    // Match & teams setup
    val userTeam = state.teamById(state.userTeamId)
    val oppTeamId = if (matchFixture != null) {
        if (matchFixture.homeTeamId == state.userTeamId) matchFixture.awayTeamId else matchFixture.homeTeamId
    } else state.teams.firstOrNull { it.id != state.userTeamId }?.id ?: "CSK"
    val oppTeam = state.teamById(oppTeamId)

    val userJersey = userTeam?.let { Color(it.primaryColorHex) } ?: FloodlightCyan
    val userAccent = userTeam?.let { Color(it.secondaryColorHex) } ?: TrophyGold
    val oppJersey = oppTeam?.let { Color(it.primaryColorHex) } ?: BoundaryCrimson
    val oppAccent = oppTeam?.let { Color(it.secondaryColorHex) } ?: TrophyGold

    val maxOvers = if (isMatchMode) state.matchOversFormat else 99
    val maxBalls = maxOvers * 6

    val oppRatings = remember(oppTeamId) { SimulationEngine.teamRatings(state, oppTeamId) }
    val targetScore = remember(matchFixture?.id, maxOvers) {
        if (saved != null) saved.targetScore
        else if (!isMatchMode) 0 else {
            val baseRpo = 8.2 + (oppRatings.overall - 75) * 0.14
            (baseRpo * maxOvers + Random.nextInt(-2, 5)).toInt().coerceAtLeast(maxOvers * 6)
        }
    }
    val oppWicketsSeed = remember(matchFixture?.id) { Random.nextInt(1, 5) }

    val batLineup = remember(userTeam?.battingOrderIds, state.players) {
        userTeam?.battingOrderIds?.mapNotNull { state.playerById(it) }
            ?.ifEmpty { state.squadOf(state.userTeamId) }
            ?: state.squadOf(state.userTeamId)
    }
    val oppBowlers = remember(oppTeam?.bowlingOrderIds, state.players) {
        oppTeam?.bowlingOrderIds?.mapNotNull { state.playerById(it) }
            ?.ifEmpty { state.squadOf(oppTeamId) }
            ?: state.squadOf(oppTeamId)
    }

    // Scoreboard & player tracking (restored from savedMatch if resuming)
    var runs by remember { mutableIntStateOf(saved?.runs ?: 0) }
    var wickets by remember { mutableIntStateOf(saved?.wickets ?: 0) }
    var ballsBowled by remember { mutableIntStateOf(saved?.ballsBowled ?: 0) }
    var strikerIdx by remember { mutableIntStateOf(saved?.strikerIdx ?: 0) }
    var nonStrikerIdx by remember { mutableIntStateOf(saved?.nonStrikerIdx ?: 1) }
    val strikerStats = remember {
        mutableMapOf<String, Pair<Int, Int>>().apply {
            saved?.strikerRunsMap?.forEach { (pid, r) ->
                put(pid, r to (saved.strikerBallsMap[pid] ?: 0))
            }
        }
    }
    var bowlerRuns by remember { mutableIntStateOf(saved?.bowlerRuns ?: 0) }
    var bowlerWickets by remember { mutableIntStateOf(saved?.bowlerWickets ?: 0) }
    val lastSixBalls = remember {
        mutableStateListOf<String>().apply { saved?.lastSixBalls?.let { addAll(it) } }
    }
    var liveCommentary by remember {
        mutableStateOf(
            if (saved != null) "Match resumed! ${saved.runs}/${saved.wickets} (${SimulationEngine.formatOvers(saved.ballsBowled)})"
            else "Ready for the first delivery under the lights!"
        )
    }
    var isMatchComplete by remember { mutableStateOf(false) }

    val currentBatter = batLineup.getOrNull(strikerIdx % batLineup.size.coerceAtLeast(1))
    val currentNonStriker = batLineup.getOrNull(nonStrikerIdx % batLineup.size.coerceAtLeast(1))
    val currentBowler = oppBowlers.getOrNull((ballsBowled / 6) % oppBowlers.size.coerceAtLeast(1))

    // Broadcast Environment, Graphics & Camera Controls
    var stadiumTime by remember {
        mutableStateOf(if (saved?.stadiumTime == "DAY") StadiumTime.DAY else StadiumTime.NIGHT)
    }
    var graphicsQuality by remember {
        mutableStateOf(GraphicsQuality.fromName(initialGraphicsQuality))
    }
    var cameraView by remember { mutableStateOf(CameraView.BROADCAST) }
    var isPaused by remember { mutableStateOf(false) }
    var soundMuted by remember { mutableStateOf(!(soundEngine?.settings?.soundEnabled ?: true)) }
    var showWagonWheel by remember { mutableStateOf(false) }
    var showKeyHelp by remember { mutableStateOf(false) }

    BackHandler {
        isPaused = !isPaused
    }

    // Arena role (BAT or BOWL) & Bowling Controls State
    var arenaRole by remember {
        mutableStateOf(if (saved?.arenaRole == "BOWL") ArenaRole.BOWL else ArenaRole.BAT)
    }
    var bowlDeliveryType by remember { mutableStateOf(DeliveryType.FAST) }
    var bowlTargetX by remember { mutableFloatStateOf(0.08f) }
    var bowlTargetZ by remember { mutableFloatStateOf(5.8f) }
    var bowlSpeedMeter by remember { mutableFloatStateOf(0.5f) }
    var bowlMeterDir by remember { mutableFloatStateOf(1f) }
    var aiSwungThisBall by remember { mutableStateOf(false) }

    // Batting Controls State
    var requestedDelivery by remember { mutableStateOf(DeliveryType.AUTO) }
    var shotAngleDeg by remember { mutableFloatStateOf(26f) }
    var powerMode by remember { mutableStateOf(ShotPowerMode.STROKE) }
    var footworkMode by remember { mutableStateOf(FootworkMode.FRONT_FOOT) }
    var batterFootX by remember { mutableFloatStateOf(0f) }

    // 3D Physics State
    var phase by remember { mutableStateOf(BallPhase.READY) }
    var phaseTime by remember { mutableFloatStateOf(0f) }
    var animTime by remember { mutableFloatStateOf(0f) }
    var activeDelivery by remember {
        mutableStateOf(BattingPhysics.generateDelivery(DeliveryType.FAST, currentBowler?.bowling ?: 82))
    }
    var ballPos by remember { mutableStateOf(Vec3(0.2f, 2.08f, BattingPhysics.PITCH_LENGTH)) }
    var ballVel by remember { mutableStateOf(Vec3()) }
    var hasBounced by remember { mutableStateOf(false) }
    var swingTriggered by remember { mutableStateOf(false) }
    var batSwingProgress by remember { mutableFloatStateOf(0f) }
    var pendingOutcome by remember { mutableStateOf<ShotOutcome?>(null) }
    var lastOutcome by remember { mutableStateOf<ShotOutcome?>(null) }
    var shakeMag by remember { mutableFloatStateOf(0f) }
    var hitStopTimer by remember { mutableFloatStateOf(0f) }
    var celebrationIntensity by remember { mutableFloatStateOf(0f) }
    var umpireSignal by remember { mutableStateOf("NONE") }
    var runOffsetZ by remember { mutableFloatStateOf(0f) }
    var keeperDiveX by remember { mutableFloatStateOf(0f) }

    val trailPoints = remember { mutableStateListOf<Vec3>() }
    val fielders = remember { mutableStateListOf<FielderPos>().apply { addAll(BattingPhysics.defaultFielders()) } }
    val stumpDebris = remember { mutableStateListOf<StumpDebris>() }

    // Camera state
    val initCam = cameraPreset(cameraView)
    var camPos by remember { mutableStateOf(initCam.first) }
    var camTargetY by remember { mutableFloatStateOf(initCam.second) }
    var camTargetZ by remember { mutableFloatStateOf(initCam.third) }

    // Slow-motion Replay Buffer
    val currentDeliveryFrames = remember { mutableListOf<DeliveryFrame>() }
    val lastReplayFrames = remember { mutableStateListOf<DeliveryFrame>() }
    var isReplaying by remember { mutableStateOf(false) }
    var replayIndex by remember { mutableFloatStateOf(0f) }

    fun resetCameraToPreset() {
        val (p, ty, tz) = cameraPreset(cameraView)
        camPos = p
        camTargetY = ty
        camTargetZ = tz
    }

    fun startReplay() {
        if (lastReplayFrames.size < 8) return
        isPaused = false
        isReplaying = true
        replayIndex = 0f
    }

    fun cycleCamera() {
        val vals = CameraView.entries
        cameraView = vals[(cameraView.ordinal + 1) % vals.size]
        resetCameraToPreset()
    }

    fun toggleSound() {
        val se = soundEngine ?: return
        val nextEnabled = !se.settings.soundEnabled
        se.applySettings(se.settings.copy(soundEnabled = nextEnabled))
        soundMuted = !nextEnabled
    }

    val timingProgress = if (phase == BallPhase.IN_FLIGHT) {
        val distRatio = 1f - ((ballPos.z - BattingPhysics.CREASE_Z) / (activeDelivery.initialPos.z - BattingPhysics.CREASE_Z))
        distRatio.coerceIn(0f, 1.35f)
    } else 0f

    fun captureFrame() {
        if (currentDeliveryFrames.size > 220) currentDeliveryFrames.removeAt(0)
        val isRunUpOrFlight = phase == BallPhase.RUN_UP || phase == BallPhase.IN_FLIGHT
        val bowlerZ = if (phase == BallPhase.RUN_UP) {
            BattingPhysics.PITCH_LENGTH + (1f - phaseTime / 0.72f) * 5.2f
        } else BattingPhysics.PITCH_LENGTH
        val bowlerRunPhase = if (phase == BallPhase.RUN_UP) phaseTime / 0.72f else 0.9f
        val batterCelebrating = phase == BallPhase.DEAD && (lastOutcome?.runs ?: 0) >= 4
        val bowlerCelebrating = phase == BallPhase.DEAD && (lastOutcome?.isWicket == true)
        currentDeliveryFrames.add(
            DeliveryFrame(
                ballPos = ballPos,
                ballVisible = phase == BallPhase.IN_FLIGHT || phase == BallPhase.HIT_FLIGHT,
                trail = trailPoints.toList(),
                batterFootX = batterFootX,
                batSwingProgress = batSwingProgress,
                shotAngleDeg = shotAngleDeg,
                footwork = footworkMode,
                bowlerZ = bowlerZ,
                bowlerRunPhase = bowlerRunPhase,
                bowlerDelivering = isRunUpOrFlight,
                bowlerCelebrating = bowlerCelebrating,
                batterCelebrating = batterCelebrating,
                runOffsetZ = runOffsetZ,
                keeperDiveX = keeperDiveX,
                umpireSignal = umpireSignal,
                stumpDebris = stumpDebris.toList(),
                fielders = fielders.toList(),
                camPos = camPos,
                camTargetY = camTargetY,
                camTargetZ = camTargetZ,
                isHitFlight = phase == BallPhase.HIT_FLIGHT
            )
        )
    }

    fun prepareNextBall() {
        if (isMatchMode && (ballsBowled >= maxBalls || wickets >= 10 || runs >= targetScore)) {
            isMatchComplete = true
            return
        }
        if (isMatchComplete) return

        if (ballsBowled > 0 && ballsBowled % 6 == 0) {
            bowlerRuns = 0
            bowlerWickets = 0
        }

        hasBounced = false
        swingTriggered = false
        aiSwungThisBall = false
        batSwingProgress = 0f
        pendingOutcome = null
        umpireSignal = "NONE"
        runOffsetZ = 0f
        keeperDiveX = 0f
        trailPoints.clear()
        stumpDebris.clear()
        fielders.clear()
        fielders.addAll(BattingPhysics.defaultFielders())
        currentDeliveryFrames.clear()
        resetCameraToPreset()
        phaseTime = 0f

        if (arenaRole == ArenaRole.BOWL) {
            // Wait for user to aim line/length and tap BOWL!
            activeDelivery = BowlingEngine.buildUserDelivery(
                type = bowlDeliveryType,
                targetPitchX = bowlTargetX,
                targetPitchZ = bowlTargetZ,
                meterNorm = bowlSpeedMeter,
                bowlerRating = currentBowler?.bowling ?: 82
            )
            ballPos = activeDelivery.initialPos
            ballVel = activeDelivery.initialVel
            phase = BallPhase.READY
        } else {
            val del = BattingPhysics.generateDelivery(requestedDelivery, currentBowler?.bowling ?: 82)
            activeDelivery = del
            ballPos = del.initialPos
            ballVel = del.initialVel
            phase = BallPhase.RUN_UP
        }
    }

    fun releaseUserBowl() {
        if (isReplaying) { isReplaying = false; return }
        if (isPaused || phase != BallPhase.READY) return
        val del = BowlingEngine.buildUserDelivery(
            type = bowlDeliveryType,
            targetPitchX = bowlTargetX,
            targetPitchZ = bowlTargetZ,
            meterNorm = bowlSpeedMeter,
            bowlerRating = currentBowler?.bowling ?: 82
        )
        activeDelivery = del
        ballPos = del.initialPos
        ballVel = del.initialVel
        hasBounced = false
        aiSwungThisBall = false
        swingTriggered = false
        batSwingProgress = 0f
        trailPoints.clear()
        stumpDebris.clear()
        currentDeliveryFrames.clear()
        phaseTime = 0f
        liveCommentary = "${BowlingEngine.speedGradeLabel(bowlSpeedMeter)} • ${del.type.label} (${del.releaseSpeedKmh.toInt()} km/h)"
        phase = BallPhase.RUN_UP
    }

    fun concludeDelivery(outcome: ShotOutcome) {
        lastOutcome = outcome
        phase = BallPhase.DEAD
        phaseTime = 0f

        runs += outcome.runs
        bowlerRuns += outcome.runs
        ballsBowled += 1

        if (outcome.isWicket) {
            wickets += 1
            bowlerWickets += 1
            lastSixBalls.add("W")
            umpireSignal = "OUT"
            shakeMag = 16f
            celebrationIntensity = 0.35f
            soundEngine?.playWicketFall()
            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
        } else {
            lastSixBalls.add(
                when (outcome.runs) {
                    6 -> "6"
                    4 -> "4"
                    0 -> "•"
                    else -> outcome.runs.toString()
                }
            )
            when (outcome.runs) {
                6 -> {
                    umpireSignal = "SIX"
                    celebrationIntensity = 1.0f
                    shakeMag = 14f
                    soundEngine?.playBoundaryCelebration(true)
                    haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                }
                4 -> {
                    umpireSignal = "FOUR"
                    celebrationIntensity = 0.65f
                    shakeMag = 7f
                    soundEngine?.playBoundaryCelebration(false)
                    haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                }
                else -> Unit
            }
        }

        // Save replay snapshot
        captureFrame()
        if (currentDeliveryFrames.isNotEmpty()) {
            lastReplayFrames.clear()
            lastReplayFrames.addAll(currentDeliveryFrames)
        }

        val commLine = CricketCommentary.forShot(outcome.runs, outcome.isWicket, outcome.shotName)
        liveCommentary = commLine
        onCommentary(commLine)
        if (lastSixBalls.size > 6) lastSixBalls.removeAt(0)

        currentBatter?.id?.let { id ->
            val prev = strikerStats[id] ?: (0 to 0)
            strikerStats[id] = (prev.first + outcome.runs) to (prev.second + 1)
        }

        if (outcome.isWicket && isMatchMode) {
            val nextIdx = max(strikerIdx, nonStrikerIdx) + 1
            strikerIdx = nextIdx.coerceAtMost(batLineup.lastIndex.coerceAtLeast(0))
        } else if (outcome.runs % 2 == 1) {
            val tmp = strikerIdx
            strikerIdx = nonStrikerIdx
            nonStrikerIdx = tmp
        }

        if (outcome.runs > 0 || outcome.timing != TimingGrade.MISS) {
            onRecordNetShot(
                WagonWheelShot(
                    angleDeg = outcome.angleDeg,
                    distanceMeters = outcome.distanceMeters,
                    runs = outcome.runs,
                    shotName = outcome.shotName,
                    timing = outcome.timing,
                    exitSpeedKmh = outcome.exitSpeedKmh
                )
            )
        }
        if (!isMatchMode) {
            onRecordNetHighScore(runs)
        }

        if (isMatchMode && (ballsBowled >= maxBalls || wickets >= 10 || runs >= targetScore)) {
            isMatchComplete = true
            celebrationIntensity = if (runs >= targetScore) 1f else 0.25f
            onClearSavedMatch()
            onFinishMatch(
                matchFixture.id,
                runs,
                wickets,
                ballsBowled,
                (targetScore - 1).coerceAtLeast(0),
                oppWicketsSeed,
                maxBalls,
                strikerStats.toMap()
            )
        } else if (isMatchMode) {
            onSaveMatchSnapshot(
                SavedMatchSnapshot(
                    fixtureId = matchFixture.id,
                    runs = runs,
                    wickets = wickets,
                    ballsBowled = ballsBowled,
                    targetScore = targetScore,
                    strikerIdx = strikerIdx,
                    nonStrikerIdx = nonStrikerIdx,
                    bowlerRuns = bowlerRuns,
                    bowlerWickets = bowlerWickets,
                    arenaRole = arenaRole.name,
                    stadiumTime = stadiumTime.name,
                    lastSixBalls = lastSixBalls.toList(),
                    strikerRunsMap = strikerStats.mapValues { it.value.first },
                    strikerBallsMap = strikerStats.mapValues { it.value.second }
                )
            )
        }
    }

    fun triggerSwing() {
        if (isReplaying) {
            isReplaying = false
            return
        }
        if (isPaused) return
        if (phase == BallPhase.READY) {
            prepareNextBall()
            return
        }
        if (phase != BallPhase.IN_FLIGHT || swingTriggered) return
        swingTriggered = true
        batSwingProgress = 0.01f

        val (exitVel, outcome) = BattingPhysics.resolveSwingCollision(
            ballPos = ballPos,
            ballVel = ballVel,
            delivery = activeDelivery,
            shotAngleDeg = shotAngleDeg,
            isLofted = powerMode == ShotPowerMode.LOFT,
            isDefend = false,
            batterFootX = batterFootX,
            playerPower = currentBatter?.power ?: 82,
            playerTiming = currentBatter?.timing ?: 84,
            footwork = footworkMode,
            powerMode = powerMode
        )

        if (outcome.timing != TimingGrade.MISS) {
            soundEngine?.playBatHit(outcome.timing == TimingGrade.PERFECT)
            ballVel = exitVel
            hasBounced = false
            pendingOutcome = outcome
            phase = BallPhase.HIT_FLIGHT
            phaseTime = 0f
            hitStopTimer = if (outcome.timing == TimingGrade.PERFECT) 0.055f else 0.025f
            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            shakeMag = if (outcome.timing == TimingGrade.PERFECT) 9f else 4f
        } else {
            lastOutcome = outcome
        }
    }

    LaunchedEffect(Unit) {
        try { focusRequester.requestFocus() } catch (_: Exception) {}
    }

    LaunchedEffect(Unit) {
        delay(550L)
        if (phase == BallPhase.READY && !isMatchComplete && !isPaused) {
            prepareNextBall()
        }
    }

    // Main 60fps physics + slow-motion replay loop
    LaunchedEffect(isMatchComplete, isPaused, isReplaying) {
        var lastNanos = 0L
        while (true) {
            withFrameNanos { nanos ->
                if (lastNanos == 0L) {
                    lastNanos = nanos
                    return@withFrameNanos
                }
                val rawDt = ((nanos - lastNanos) / 1_000_000_000f).coerceIn(0f, 0.035f)
                lastNanos = nanos
                animTime += rawDt

                if (celebrationIntensity > 0f && phase != BallPhase.DEAD) {
                    celebrationIntensity = (celebrationIntensity - rawDt * 0.45f).coerceAtLeast(0f)
                } else if (celebrationIntensity > 0f && phase == BallPhase.DEAD) {
                    celebrationIntensity = (celebrationIntensity - rawDt * 0.25f).coerceAtLeast(0f)
                }

                if (isPaused) return@withFrameNanos

                if (isReplaying) {
                    if (lastReplayFrames.isEmpty()) {
                        isReplaying = false
                    } else {
                        replayIndex += rawDt * 26f // smooth ~0.45x slow-mo replay
                        if (replayIndex >= lastReplayFrames.size) {
                            isReplaying = false
                        }
                    }
                    return@withFrameNanos
                }

                if (isMatchComplete) return@withFrameNanos

                if (shakeMag > 0f) shakeMag = (shakeMag - rawDt * 28f).coerceAtLeast(0f)

                if (hitStopTimer > 0f) {
                    hitStopTimer = (hitStopTimer - rawDt).coerceAtLeast(0f)
                    return@withFrameNanos
                }

                if (batSwingProgress in 0.001f..1f) {
                    batSwingProgress = (batSwingProgress + rawDt * 4.4f).coerceAtMost(1f)
                }

                when (phase) {
                    BallPhase.READY -> {
                        if (arenaRole == ArenaRole.BOWL) {
                            bowlSpeedMeter += bowlMeterDir * rawDt * 1.15f
                            if (bowlSpeedMeter >= 1f) { bowlSpeedMeter = 1f; bowlMeterDir = -1f }
                            if (bowlSpeedMeter <= 0f) { bowlSpeedMeter = 0f; bowlMeterDir = 1f }
                        }
                    }

                    BallPhase.RUN_UP -> {
                        phaseTime += rawDt
                        captureFrame()
                        if (phaseTime >= 0.72f) {
                            phase = BallPhase.IN_FLIGHT
                            phaseTime = 0f
                            ballPos = activeDelivery.initialPos
                            ballVel = activeDelivery.initialVel
                            trailPoints.clear()
                            trailPoints.add(ballPos)
                        }
                    }

                    BallPhase.IN_FLIGHT -> {
                        phaseTime += rawDt
                        val ax = if (!hasBounced) activeDelivery.swingAccelX else 0f
                        ballVel = Vec3(ballVel.x + ax * rawDt, ballVel.y - BattingPhysics.GRAVITY * rawDt, ballVel.z)
                        ballPos = ballPos + ballVel * rawDt

                        if (!hasBounced && ballPos.y <= 0.055f) {
                            hasBounced = true
                            ballPos = ballPos.copy(y = 0.055f)
                            ballVel = Vec3(
                                x = ballVel.x + activeDelivery.spinTurnVx,
                                y = abs(ballVel.y) * activeDelivery.restitutionY,
                                z = ballVel.z * 0.94f
                            )
                        }

                        // AI Batter automatically swings when user is in BOWL mode
                        if (arenaRole == ArenaRole.BOWL && !aiSwungThisBall && ballPos.z <= BattingPhysics.CREASE_Z + 0.5f) {
                            aiSwungThisBall = true
                            batSwingProgress = 0.01f
                            val aiShot = BowlingEngine.resolveAiBatterShot(
                                ballPos = ballPos,
                                ballVel = ballVel,
                                delivery = activeDelivery,
                                meterNorm = bowlSpeedMeter,
                                batterRating = currentBatter?.batting ?: 80
                            )
                            if (aiShot != null) {
                                soundEngine?.playBatHit(false)
                                ballVel = aiShot.first
                                hasBounced = false
                                pendingOutcome = aiShot.second
                                phase = BallPhase.HIT_FLIGHT
                                phaseTime = 0f
                                return@withFrameNanos
                            }
                        }

                        // Keeper anticipates laterally if ball passes batter
                        if (ballPos.z < 4.5f) {
                            val targetDive = ballPos.x.coerceIn(-1.4f, 1.4f)
                            keeperDiveX += (targetDive - keeperDiveX) * rawDt * 6.5f
                        }

                        trailPoints.add(ballPos)
                        if (trailPoints.size > 22) trailPoints.removeAt(0)
                        captureFrame()

                        if (ballPos.z <= 0.14f && ballPos.z >= -0.6f) {
                            if (abs(ballPos.x) <= 0.25f && ballPos.y <= 0.80f) {
                                stumpDebris.clear()
                                stumpDebris.addAll(BattingPhysics.createShatteredStumps(ballPos.x))
                                concludeDelivery(
                                    ShotOutcome(
                                        runs = 0,
                                        isWicket = true,
                                        wicketType = "BOWLED",
                                        shotName = "Missed Delivery",
                                        timing = TimingGrade.MISS,
                                        exitSpeedKmh = activeDelivery.releaseSpeedKmh,
                                        distanceMeters = 0f,
                                        angleDeg = 0f,
                                        isLofted = false,
                                        headline = "BOWLED! Stumps shattered!"
                                    )
                                )
                            } else if (ballPos.z <= -1.2f) {
                                concludeDelivery(
                                    lastOutcome?.takeIf { it.shotName == "Well Left" || it.timing == TimingGrade.MISS }
                                        ?.copy(headline = if (footworkMode == FootworkMode.LEAVE) "SAFE LEAVE • Keeper collects" else "DOT BALL • Keeper collects")
                                        ?: ShotOutcome(
                                            runs = 0,
                                            isWicket = false,
                                            wicketType = "",
                                            shotName = if (footworkMode == FootworkMode.LEAVE) "Leave" else "Dot",
                                            timing = TimingGrade.MISS,
                                            exitSpeedKmh = 0f,
                                            distanceMeters = 0f,
                                            angleDeg = 0f,
                                            isLofted = false,
                                            headline = "DOT BALL • Past the bat"
                                        )
                                )
                            }
                        } else if (ballPos.z <= -1.6f) {
                            concludeDelivery(
                                ShotOutcome(
                                    runs = 0,
                                    isWicket = false,
                                    wicketType = "",
                                    shotName = if (footworkMode == FootworkMode.LEAVE) "Leave" else "Dot",
                                    timing = TimingGrade.MISS,
                                    exitSpeedKmh = 0f,
                                    distanceMeters = 0f,
                                    angleDeg = 0f,
                                    isLofted = false,
                                    headline = if (footworkMode == FootworkMode.LEAVE) "SAFE LEAVE • Keeper collects" else "DOT BALL • Keeper collects"
                                )
                            )
                        }
                    }

                    BallPhase.HIT_FLIGHT -> {
                        phaseTime += rawDt
                        val drag = if (hasBounced) 0.55f else 0.16f
                        ballVel = Vec3(
                            ballVel.x * (1f - drag * rawDt),
                            ballVel.y - BattingPhysics.GRAVITY * rawDt,
                            ballVel.z * (1f - drag * rawDt)
                        )
                        ballPos = ballPos + ballVel * rawDt

                        if (ballPos.y <= 0.055f) {
                            hasBounced = true
                            ballPos = ballPos.copy(y = 0.055f)
                            ballVel = Vec3(ballVel.x * 0.88f, abs(ballVel.y) * 0.36f, ballVel.z * 0.88f)
                        }

                        // Batsmen run between wickets on active hits!
                        val projected = pendingOutcome?.distanceMeters ?: 0f
                        if (projected >= 12f) {
                            runOffsetZ = (sin(phaseTime * 3.1f).coerceAtLeast(0f)) * 5.2f
                        }

                        trailPoints.add(ballPos)
                        if (trailPoints.size > 32) trailPoints.removeAt(0)

                        // Smooth ball-following broadcast camera
                        val baseCam = cameraPreset(cameraView)
                        val targetCamX = (ballPos.x * 0.24f).coerceIn(-10f, 10f)
                        val targetCamY = (baseCam.first.y + ballPos.y * 0.28f).coerceIn(baseCam.first.y, 9.8f)
                        camPos = Vec3(
                            x = camPos.x + (targetCamX - camPos.x) * rawDt * 4f,
                            y = camPos.y + (targetCamY - camPos.y) * rawDt * 3.5f,
                            z = baseCam.first.z
                        )
                        camTargetY = (ballPos.y * 0.45f + 0.6f).coerceIn(0.6f, 6.2f)
                        camTargetZ = (ballPos.z * 0.45f + 10f).coerceIn(10f, 36f)

                        for (i in fielders.indices) {
                            val f = fielders[i]
                            val dx = ballPos.x - f.x
                            val dz = ballPos.z - f.z
                            val d = hypot(dx, dz)
                            if (d > 1.0f && d < 26f) {
                                val step = 7.8f * rawDt
                                fielders[i] = f.copy(x = f.x + (dx / d) * step, z = f.z + (dz / d) * step)
                            }
                        }

                        captureFrame()

                        val dist = hypot(ballPos.x, ballPos.z)
                        val speed = hypot(ballVel.x, ballVel.z)
                        val pending = pendingOutcome

                        if (!hasBounced && pending != null && pending.isLofted && phaseTime > 0.42f && ballPos.y in 0.2f..2.6f) {
                            val catcher = fielders.firstOrNull { hypot(it.x - ballPos.x, it.z - ballPos.z) < 3.4f }
                            if (catcher != null && pending.timing != TimingGrade.PERFECT) {
                                concludeDelivery(
                                    BattingPhysics.evaluatePostHitResult(ballPos, false, pending, fielders, true, catcher.label)
                                )
                                return@withFrameNanos
                            }
                        }

                        if (pending != null && (dist >= BattingPhysics.BOUNDARY_RADIUS || phaseTime >= 2.15f || (hasBounced && speed < 3.5f))) {
                            concludeDelivery(
                                BattingPhysics.evaluatePostHitResult(ballPos, hasBounced, pending, fielders, false, "")
                            )
                        }
                    }

                    BallPhase.DEAD -> {
                        phaseTime += rawDt
                        for (i in stumpDebris.indices) {
                            val s = stumpDebris[i]
                            val nv = Vec3(s.vel.x, s.vel.y - BattingPhysics.GRAVITY * rawDt, s.vel.z)
                            var np = s.pos + nv * rawDt
                            if (np.y < 0.05f) {
                                np = np.copy(y = 0.05f)
                                stumpDebris[i] = s.copy(
                                    pos = np,
                                    vel = Vec3(nv.x * 0.65f, abs(nv.y) * 0.25f, nv.z * 0.65f),
                                    angle = s.angle + s.angVel * rawDt
                                )
                            } else {
                                stumpDebris[i] = s.copy(pos = np, vel = nv, angle = s.angle + s.angVel * rawDt)
                            }
                        }
                        if (phaseTime >= 1.9f && !isMatchComplete) {
                            prepareNextBall()
                        }
                    }
                }
            }
        }
    }

    val replayFrame = if (isReplaying && lastReplayFrames.isNotEmpty()) {
        lastReplayFrames[replayIndex.toInt().coerceIn(0, lastReplayFrames.lastIndex)]
    } else null

    val renderBallPos = replayFrame?.ballPos ?: ballPos
    val renderBallVisible = replayFrame?.ballVisible ?: (phase == BallPhase.IN_FLIGHT || phase == BallPhase.HIT_FLIGHT)
    val renderTrail = replayFrame?.trail ?: trailPoints
    val renderFootX = replayFrame?.batterFootX ?: batterFootX
    val renderSwing = replayFrame?.batSwingProgress ?: batSwingProgress
    val renderAngle = replayFrame?.shotAngleDeg ?: shotAngleDeg
    val renderFootwork = replayFrame?.footwork ?: footworkMode
    val renderBowlerZ = replayFrame?.bowlerZ ?: if (phase == BallPhase.RUN_UP) BattingPhysics.PITCH_LENGTH + (1f - phaseTime / 0.72f) * 5.2f else BattingPhysics.PITCH_LENGTH
    val renderBowlerRunPhase = replayFrame?.bowlerRunPhase ?: if (phase == BallPhase.RUN_UP) phaseTime / 0.72f else 0.9f
    val renderBowlerDelivering = replayFrame?.bowlerDelivering ?: (phase == BallPhase.RUN_UP || phase == BallPhase.IN_FLIGHT)
    val renderBowlerCelebrating = replayFrame?.bowlerCelebrating ?: (phase == BallPhase.DEAD && lastOutcome?.isWicket == true)
    val renderBatterCelebrating = replayFrame?.batterCelebrating ?: (phase == BallPhase.DEAD && (lastOutcome?.runs ?: 0) >= 4)
    val renderRunOffsetZ = replayFrame?.runOffsetZ ?: runOffsetZ
    val renderKeeperDiveX = replayFrame?.keeperDiveX ?: keeperDiveX
    val renderUmpireSignal = replayFrame?.umpireSignal ?: umpireSignal
    val renderDebris = replayFrame?.stumpDebris ?: stumpDebris
    val renderFielders = replayFrame?.fielders ?: fielders
    val renderCamPos = replayFrame?.camPos ?: camPos
    val renderCamTargetY = replayFrame?.camTargetY ?: camTargetY
    val renderCamTargetZ = replayFrame?.camTargetZ ?: camTargetZ
    val renderIsHitFlight = replayFrame?.isHitFlight ?: (phase == BallPhase.HIT_FLIGHT)

    val isSpinDelivery = activeDelivery.type == DeliveryType.OFF_SPIN || activeDelivery.type == DeliveryType.LEG_SPIN
    val currentShotName = if (footworkMode == FootworkMode.LEAVE) "Leave Ball" else BattingPhysics.shotNameForAngle(shotAngleDeg, powerMode == ShotPowerMode.LOFT)

    val activeBatJersey = if (arenaRole == ArenaRole.BOWL) oppJersey else userJersey
    val activeBatAccent = if (arenaRole == ArenaRole.BOWL) oppAccent else userAccent
    val activeBowlJersey = if (arenaRole == ArenaRole.BOWL) userJersey else oppJersey
    val activeBowlAccent = if (arenaRole == ArenaRole.BOWL) userAccent else oppAccent

    val strikerPair = currentBatter?.id?.let { strikerStats[it] } ?: (0 to 0)
    val nonStrikerPair = currentNonStriker?.id?.let { strikerStats[it] } ?: (0 to 0)

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(StadiumMidnight)
            .focusRequester(focusRequester)
            .focusable()
            .onPreviewKeyEvent { event ->
                if (event.type == KeyEventType.KeyDown) {
                    when (event.key) {
                        Key.Spacebar, Key.Enter -> {
                            if (arenaRole == ArenaRole.BOWL && phase == BallPhase.READY) releaseUserBowl() else triggerSwing()
                            true
                        }
                        Key.A, Key.DirectionLeft -> {
                            if (arenaRole == ArenaRole.BOWL) {
                                bowlTargetX = (bowlTargetX - 0.14f).coerceIn(-0.95f, 0.95f)
                            } else {
                                shotAngleDeg = BattingPhysics.normalizeAngle(shotAngleDeg - 14f)
                                batterFootX = (batterFootX - 0.14f).coerceIn(-0.45f, 0.45f)
                            }
                            true
                        }
                        Key.D, Key.DirectionRight -> {
                            if (arenaRole == ArenaRole.BOWL) {
                                bowlTargetX = (bowlTargetX + 0.14f).coerceIn(-0.95f, 0.95f)
                            } else {
                                shotAngleDeg = BattingPhysics.normalizeAngle(shotAngleDeg + 14f)
                                batterFootX = (batterFootX + 0.14f).coerceIn(-0.45f, 0.45f)
                            }
                            true
                        }
                        Key.W, Key.DirectionUp -> {
                            if (arenaRole == ArenaRole.BOWL) {
                                bowlTargetZ = (bowlTargetZ + 0.8f).coerceIn(1.6f, 11.8f)
                            } else {
                                shotAngleDeg = 0f; footworkMode = FootworkMode.ADVANCE
                            }
                            true
                        }
                        Key.S, Key.DirectionDown -> {
                            if (arenaRole == ArenaRole.BOWL) {
                                bowlTargetZ = (bowlTargetZ - 0.8f).coerceIn(1.6f, 11.8f)
                            } else {
                                shotAngleDeg = -115f; footworkMode = FootworkMode.BACK_FOOT
                            }
                            true
                        }
                        Key.ShiftLeft, Key.ShiftRight, Key.L -> {
                            powerMode = when (powerMode) {
                                ShotPowerMode.PUSH -> ShotPowerMode.STROKE
                                ShotPowerMode.STROKE -> ShotPowerMode.LOFT
                                ShotPowerMode.LOFT -> ShotPowerMode.PUSH
                            }
                            true
                        }
                        Key.C -> { cycleCamera(); true }
                        Key.R -> { startReplay(); true }
                        Key.One -> { footworkMode = FootworkMode.FRONT_FOOT; shotAngleDeg = 38f; true }
                        Key.Two -> { footworkMode = FootworkMode.FRONT_FOOT; shotAngleDeg = 0f; true }
                        Key.Three -> { footworkMode = FootworkMode.BACK_FOOT; shotAngleDeg = -78f; true }
                        Key.Four -> { footworkMode = FootworkMode.FRONT_FOOT; shotAngleDeg = -118f; true }
                        Key.Five -> { footworkMode = FootworkMode.BACK_FOOT; shotAngleDeg = 82f; true }
                        Key.Six -> { footworkMode = FootworkMode.LEAVE; true }
                        else -> false
                    }
                } else false
            }
            .testTag("batting_arena_root")
    ) {
        // FULL-BLEED 3D BROADCAST CRICKET CANVAS
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(arenaRole) {
                    detectDragGestures { change, _ ->
                        change.consume()
                        if (arenaRole == ArenaRole.BOWL) {
                            // Drag to aim bowling pitch line & length reticle!
                            val nx = ((change.position.x / size.width) - 0.5f) * 2.6f
                            val ny = ((size.height * 0.72f - change.position.y) / (size.height * 0.34f))
                            bowlTargetX = nx.coerceIn(-0.95f, 0.95f)
                            bowlTargetZ = (1.6f + ny * 9.8f).coerceIn(1.6f, 11.8f)
                        } else {
                            val cx = size.width * 0.5f
                            val cy = size.height * 0.58f
                            val dx = change.position.x - cx
                            val dy = cy - change.position.y
                            if (hypot(dx, dy) > 14f) {
                                if (footworkMode == FootworkMode.LEAVE) footworkMode = FootworkMode.FRONT_FOOT
                                shotAngleDeg = (atan2(dx, dy) * 180f / PI.toFloat())
                                batterFootX = (dx / (size.width * 0.5f) * 0.35f).coerceIn(-0.42f, 0.42f)
                            }
                        }
                    }
                }
        ) {
            val w = size.width
            val h = size.height
            val shakeX = if (shakeMag > 0f && !isReplaying) (Random.nextFloat() - 0.5f) * shakeMag else 0f
            val shakeY = if (shakeMag > 0f && !isReplaying) (Random.nextFloat() - 0.5f) * shakeMag else 0f

            // 1. Day/Night sky, stands, cheering crowd, LED boards, dugouts, sightscreen, floodlights, fireworks
            drawStadiumSkyAndStands(w, h, stadiumTime, animTime, celebrationIntensity, graphicsQuality)

            // 2. Outfield mowing bands, 30-yd circle, boundary rope
            drawBroadcastOutfield(w, h, stadiumTime, renderCamPos, renderCamTargetY, renderCamTargetZ, shakeX, shakeY)

            // 3. 22-yard cricket pitch + worn spots + creases
            drawBroadcastPitch(w, h, renderCamPos, renderCamTargetY, renderCamTargetZ, shakeX, shakeY)

            // 4. Pitch bounce marker (length indicator / interactive bowling reticle)
            val showMarker = (phase == BallPhase.RUN_UP || phase == BallPhase.IN_FLIGHT || (arenaRole == ArenaRole.BOWL && phase == BallPhase.READY)) && !isReplaying
            if (showMarker) {
                val mx = if (arenaRole == ArenaRole.BOWL && phase == BallPhase.READY) bowlTargetX else activeDelivery.pitchX
                val mz = if (arenaRole == ArenaRole.BOWL && phase == BallPhase.READY) bowlTargetZ else activeDelivery.pitchZ
                val mType = if (arenaRole == ArenaRole.BOWL && phase == BallPhase.READY) bowlDeliveryType else activeDelivery.type
                val markPt = BattingPhysics.project(
                    Vec3(mx, 0.02f, mz),
                    w, h, renderCamPos, renderCamTargetY, renderCamTargetZ, shakeX, shakeY
                )
                if (markPt.visible) {
                    val markColor = when (mType) {
                        DeliveryType.YORKER -> BoundaryCrimson
                        DeliveryType.BOUNCER -> TrophyGold
                        DeliveryType.OFF_SPIN, DeliveryType.LEG_SPIN -> Color(0xFFC084FC)
                        else -> FloodlightCyan
                    }
                    val r = (markPt.scale * 0.36f).coerceIn(8f, 30f)
                    drawOval(markColor.copy(alpha = if (arenaRole == ArenaRole.BOWL) 0.35f else 0.25f), Offset(markPt.x - r * 1.4f, markPt.y - r * 0.7f), Size(r * 2.8f, r * 1.4f))
                    drawOval(markColor, Offset(markPt.x - r * 0.85f, markPt.y - r * 0.42f), Size(r * 1.7f, r * 0.84f), style = Stroke(if (arenaRole == ArenaRole.BOWL) 3.2f else 2.4f))
                    if (arenaRole == ArenaRole.BOWL && phase == BallPhase.READY) {
                        // Target crosshair
                        drawLine(Color.White, Offset(markPt.x - r * 0.45f, markPt.y), Offset(markPt.x + r * 0.45f, markPt.y), 2f)
                        drawLine(Color.White, Offset(markPt.x, markPt.y - r * 0.32f), Offset(markPt.x, markPt.y + r * 0.32f), 2f)
                    }
                }
            }

            // 5. Far stumps, Umpire (with OUT/SIX/FOUR signals), Non-striker running
            drawStumps(Vec3(0f, 0f, BattingPhysics.PITCH_LENGTH), emptyList(), w, h, renderCamPos, renderCamTargetY, renderCamTargetZ, shakeX, shakeY)
            drawUmpire(renderUmpireSignal, w, h, renderCamPos, renderCamTargetY, renderCamTargetZ, shakeX, shakeY)
            drawNonStriker(activeBatJersey, renderRunOffsetZ, w, h, renderCamPos, renderCamTargetY, renderCamTargetZ, shakeX, shakeY)

            // 6. Fielders (with diving animation near intercepted ball)
            renderFielders.forEach { f ->
                val isDiving = renderIsHitFlight && hypot(f.x - renderBallPos.x, f.z - renderBallPos.z) < 4.8f && renderBallPos.y < 1.8f
                drawFielderSprite(f, activeBowlJersey, isDiving, w, h, renderCamPos, renderCamTargetY, renderCamTargetZ, shakeX, shakeY)
            }

            // 7. Articulated Bowler (run-up jump / spin action / wicket celebration)
            drawArticulatedBowler(
                worldZ = renderBowlerZ,
                jerseyColor = activeBowlJersey,
                accentColor = activeBowlAccent,
                runPhase = renderBowlerRunPhase,
                isDelivering = renderBowlerDelivering,
                isSpin = isSpinDelivery,
                isCelebrating = renderBowlerCelebrating,
                w = w, h = h,
                camPos = renderCamPos, camTargetY = renderCamTargetY, camTargetZ = renderCamTargetZ,
                shakeX = shakeX, shakeY = shakeY
            )

            // 8. 360-degree Shot Aim Arc (shown only when batting)
            if (arenaRole == ArenaRole.BAT && !isReplaying && footworkMode != FootworkMode.LEAVE && (phase == BallPhase.READY || phase == BallPhase.RUN_UP || phase == BallPhase.IN_FLIGHT)) {
                val aimOrigin = BattingPhysics.project(Vec3(batterFootX, 0.04f, BattingPhysics.CREASE_Z), w, h, renderCamPos, renderCamTargetY, renderCamTargetZ, shakeX, shakeY)
                if (aimOrigin.visible) {
                    val rad = shotAngleDeg * PI.toFloat() / 180f
                    val len = when (powerMode) {
                        ShotPowerMode.PUSH -> 6.5f
                        ShotPowerMode.STROKE -> 11.5f
                        ShotPowerMode.LOFT -> 15.5f
                    }
                    val aimEnd = BattingPhysics.project(
                        Vec3(batterFootX + sin(rad) * len, 0.06f, BattingPhysics.CREASE_Z + cos(rad) * len),
                        w, h, renderCamPos, renderCamTargetY, renderCamTargetZ, shakeX, shakeY
                    )
                    if (aimEnd.visible) {
                        val aimColor = when (powerMode) {
                            ShotPowerMode.PUSH -> TurfEmerald
                            ShotPowerMode.STROKE -> FloodlightCyan
                            ShotPowerMode.LOFT -> TrophyGold
                        }
                        drawLine(
                            color = aimColor.copy(alpha = 0.88f),
                            start = Offset(aimOrigin.x, aimOrigin.y),
                            end = Offset(aimEnd.x, aimEnd.y),
                            strokeWidth = 5f,
                            cap = StrokeCap.Round,
                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(18f, 10f))
                        )
                        drawCircle(color = aimColor, radius = 8.5f, center = Offset(aimEnd.x, aimEnd.y))
                    }
                }
            }

            // 9. Ball trajectory trail & 3D cricket ball with seam & shadow
            if (renderTrail.size > 1) {
                val trailColor = if (renderIsHitFlight) {
                    if (powerMode == ShotPowerMode.LOFT) TrophyGold else FloodlightCyan
                } else BoundaryCrimson
                for (i in 1 until renderTrail.size) {
                    val p0 = BattingPhysics.project(renderTrail[i - 1], w, h, renderCamPos, renderCamTargetY, renderCamTargetZ, shakeX, shakeY)
                    val p1 = BattingPhysics.project(renderTrail[i], w, h, renderCamPos, renderCamTargetY, renderCamTargetZ, shakeX, shakeY)
                    if (p0.visible && p1.visible) {
                        val alpha = (i.toFloat() / renderTrail.size) * 0.72f
                        drawLine(
                            color = trailColor.copy(alpha = alpha),
                            start = Offset(p0.x, p0.y),
                            end = Offset(p1.x, p1.y),
                            strokeWidth = (p1.scale * 0.08f).coerceIn(2f, 14f),
                            cap = StrokeCap.Round
                        )
                    }
                }
            }

            if (renderBallVisible) {
                val shadowPt = BattingPhysics.project(Vec3(renderBallPos.x, 0.01f, renderBallPos.z), w, h, renderCamPos, renderCamTargetY, renderCamTargetZ, shakeX, shakeY)
                val ballPt = BattingPhysics.project(renderBallPos, w, h, renderCamPos, renderCamTargetY, renderCamTargetZ, shakeX, shakeY)
                if (shadowPt.visible) {
                    val sr = (shadowPt.scale * 0.09f).coerceIn(3f, 16f)
                    drawOval(
                        color = Color.Black.copy(alpha = (0.48f - renderBallPos.y * 0.04f).coerceIn(0.12f, 0.48f)),
                        topLeft = Offset(shadowPt.x - sr * 1.2f, shadowPt.y - sr * 0.55f),
                        size = Size(sr * 2.4f, sr * 1.1f)
                    )
                }
                if (ballPt.visible) {
                    val br = (ballPt.scale * 0.095f).coerceIn(4.5f, 22f)
                    if (renderIsHitFlight) {
                        drawCircle(color = TrophyGold.copy(alpha = 0.30f), radius = br * 2.1f, center = Offset(ballPt.x, ballPt.y))
                    }
                    drawCircle(color = Color(0xFFD91E36), radius = br, center = Offset(ballPt.x, ballPt.y))
                    drawLine(
                        color = TrophyGold,
                        start = Offset(ballPt.x - br * 0.65f, ballPt.y - br * 0.4f),
                        end = Offset(ballPt.x + br * 0.65f, ballPt.y + br * 0.4f),
                        strokeWidth = max(1.5f, br * 0.16f)
                    )
                    drawCircle(color = Color.White.copy(alpha = 0.6f), radius = br * 0.28f, center = Offset(ballPt.x - br * 0.3f, ballPt.y - br * 0.32f))
                }
            }

            // 10. Near stumps (shatter on BOWLED) + Wicketkeeper dive
            drawStumps(Vec3(0f, 0f, 0f), renderDebris, w, h, renderCamPos, renderCamTargetY, renderCamTargetZ, shakeX, shakeY)
            drawWicketKeeper(activeBowlJersey, renderKeeperDiveX, w, h, renderCamPos, renderCamTargetY, renderCamTargetZ, shakeX, shakeY)

            // 11. Articulated Batter with pads, helmet visor, gloves, footwork, and celebration raise-bat
            drawArticulatedBatsman(
                footX = renderFootX,
                jerseyColor = activeBatJersey,
                accentColor = activeBatAccent,
                swingProgress = renderSwing,
                shotAngleDeg = renderAngle,
                footwork = renderFootwork,
                isCelebrating = renderBatterCelebrating,
                runOffsetZ = renderRunOffsetZ,
                animTime = animTime,
                w = w, h = h,
                camPos = renderCamPos, camTargetY = renderCamTargetY, camTargetZ = renderCamTargetZ,
                shakeX = shakeX, shakeY = shakeY
            )
        }

        // TOP-LEFT: Live 360° Field Radar + Guard Mover
        Column(
            modifier = Modifier
                .align(Alignment.TopStart)
                .statusBarsPadding()
                .padding(start = 10.dp, top = 8.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
            horizontalAlignment = Alignment.Start
        ) {
            FieldRadarMiniMap(
                fielders = renderFielders,
                shotAngleDeg = shotAngleDeg,
                powerMode = powerMode,
                isLeave = footworkMode == FootworkMode.LEAVE
            )
            MoveBatsmanStrip(
                onMoveLeft = { batterFootX = (batterFootX - 0.14f).coerceIn(-0.46f, 0.46f) },
                onMoveRight = { batterFootX = (batterFootX + 0.14f).coerceIn(-0.46f, 0.46f) }
            )
            // Last 6 balls mini tracker
            if (lastSixBalls.isNotEmpty()) {
                Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                    lastSixBalls.forEach { b ->
                        val bg = when (b) {
                            "6" -> TrophyGold
                            "4" -> FloodlightCyan
                            "W" -> BoundaryCrimson
                            else -> CardSurfaceHigh.copy(alpha = 0.85f)
                        }
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier.size(20.dp).clip(CircleShape).background(bg)
                        ) {
                            Text(
                                text = b,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = if (b == "6" || b == "4") StadiumMidnight else FloodlightWhite
                            )
                        }
                    }
                }
            }
        }

        // TOP-RIGHT: Timing Bar + Day/Night + Camera + Replay + Pause
        Column(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .statusBarsPadding()
                .padding(end = 10.dp, top = 8.dp),
            horizontalAlignment = Alignment.End,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                BroadcastTimingBar(
                    timingProgress = timingProgress,
                    isBallInFlight = phase == BallPhase.IN_FLIGHT && !isReplaying
                )
                Surface(
                    shape = CircleShape,
                    color = Color(0xFF0F172A).copy(alpha = 0.82f),
                    border = BorderStroke(1.5.dp, FloodlightCyan)
                ) {
                    IconButton(
                        onClick = { isPaused = true },
                        modifier = Modifier.testTag("arena_pause_button")
                    ) {
                        Icon(Icons.Default.Pause, contentDescription = "Pause match", tint = FloodlightCyan)
                    }
                }
            }

            // Compact Broadcast Controls: BAT/BOWL toggle, Day/Night, Camera, Replay, Wagon Wheel
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = if (arenaRole == ArenaRole.BOWL) TrophyGold.copy(alpha = 0.90f) else Color(0xFF0F172A).copy(alpha = 0.84f),
                    border = BorderStroke(1.2.dp, TrophyGold),
                    modifier = Modifier
                        .height(48.dp)
                        .clickable {
                            arenaRole = if (arenaRole == ArenaRole.BAT) ArenaRole.BOWL else ArenaRole.BAT
                            prepareNextBall()
                        }
                        .testTag("toggle_arena_role_button")
                ) {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 9.dp)) {
                        Text(
                            text = arenaRole.label,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = if (arenaRole == ArenaRole.BOWL) StadiumMidnight else TrophyGold
                        )
                    }
                }
                Surface(
                    shape = CircleShape,
                    color = Color(0xFF0F172A).copy(alpha = 0.80f),
                    border = BorderStroke(1.dp, if (stadiumTime == StadiumTime.DAY) TrophyGold else CardBorder)
                ) {
                    IconButton(
                        onClick = { stadiumTime = if (stadiumTime == StadiumTime.DAY) StadiumTime.NIGHT else StadiumTime.DAY },
                        modifier = Modifier.testTag("toggle_day_night_button")
                    ) {
                        Icon(
                            imageVector = if (stadiumTime == StadiumTime.DAY) Icons.Default.WbSunny else Icons.Default.NightsStay,
                            contentDescription = "Toggle Day/Night",
                            tint = TrophyGold,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = Color(0xFF0F172A).copy(alpha = 0.80f),
                    border = BorderStroke(1.dp, FloodlightCyan.copy(alpha = 0.7f)),
                    modifier = Modifier
                        .height(48.dp)
                        .clickable { cycleCamera() }
                        .testTag("camera_mode_button")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Icon(Icons.Default.Videocam, contentDescription = "Switch camera", tint = FloodlightCyan, modifier = Modifier.size(16.dp))
                        Text(cameraView.label, fontSize = 9.sp, fontWeight = FontWeight.ExtraBold, color = FloodlightWhite)
                    }
                }
                if (lastReplayFrames.size >= 8 && !isReplaying) {
                    Surface(
                        shape = CircleShape,
                        color = Color(0xFF0F172A).copy(alpha = 0.80f),
                        border = BorderStroke(1.dp, TrophyGold.copy(alpha = 0.75f))
                    ) {
                        IconButton(
                            onClick = { startReplay() },
                            modifier = Modifier.testTag("replay_button")
                        ) {
                            Icon(Icons.Default.Replay, contentDescription = "Slow-motion replay", tint = TrophyGold, modifier = Modifier.size(20.dp))
                        }
                    }
                }
                Surface(
                    shape = CircleShape,
                    color = Color(0xFF0F172A).copy(alpha = 0.80f),
                    border = BorderStroke(1.dp, CardBorder)
                ) {
                    IconButton(
                        onClick = { showWagonWheel = true },
                        modifier = Modifier.testTag("wagon_wheel_button")
                    ) {
                        Icon(Icons.Default.PieChart, contentDescription = "Wagon Wheel", tint = FloodlightCyan, modifier = Modifier.size(20.dp))
                    }
                }
            }
        }

        // REPLAY BADGE OVERLAY
        AnimatedVisibility(
            visible = isReplaying,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier
                .align(Alignment.TopCenter)
                .statusBarsPadding()
                .padding(top = 12.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = BoundaryCrimson.copy(alpha = 0.90f),
                border = BorderStroke(1.5.dp, Color.White),
                modifier = Modifier.clickable { isReplaying = false }
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text("● REPLAY 0.45x", fontSize = 11.sp, fontWeight = FontWeight.ExtraBold, color = Color.White)
                    Text("TAP TO SKIP", fontSize = 9.sp, color = TrophyGold, fontWeight = FontWeight.Bold)
                }
            }
        }

        // CENTER TELEMETRY POPUP (Shot Grade / Speed / Distance)
        AnimatedVisibility(
            visible = !isReplaying && lastOutcome != null && (phase == BallPhase.DEAD || phase == BallPhase.HIT_FLIGHT),
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier
                .align(Alignment.Center)
                .padding(bottom = 125.dp)
        ) {
            lastOutcome?.let { out ->
                val accent = when {
                    out.isWicket -> BoundaryCrimson
                    out.runs == 6 -> TrophyGold
                    out.runs == 4 -> FloodlightCyan
                    out.timing == TimingGrade.PERFECT -> TurfEmerald
                    else -> FloodlightWhite
                }
                Surface(
                    color = StadiumMidnight.copy(alpha = 0.88f),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.5.dp, accent)
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(out.headline, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold), color = accent)
                        if (out.exitSpeedKmh > 1f) {
                            Text(
                                text = "${out.timing.label} • ${out.exitSpeedKmh.toInt()} km/h • ${out.distanceMeters.toInt()}m",
                                style = MaterialTheme.typography.labelSmall,
                                color = FloodlightWhite
                            )
                        }
                    }
                }
            }
        }

        // LEFT CLUSTER: 360° Virtual Analog Joystick (above bottom scoreboard)
        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .navigationBarsPadding()
                .padding(start = 12.dp, bottom = 68.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = StadiumMidnight.copy(alpha = 0.72f)
            ) {
                Text(
                    text = "$currentShotName (${shotAngleDeg.toInt()}°)",
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold,
                    color = when {
                        footworkMode == FootworkMode.LEAVE -> FloodlightWhite
                        powerMode == ShotPowerMode.LOFT -> TrophyGold
                        powerMode == ShotPowerMode.PUSH -> TurfEmerald
                        else -> FloodlightCyan
                    },
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                )
            }
            ShotAimJoystick(
                shotAngleDeg = shotAngleDeg,
                onAimChange = { angle, footNorm ->
                    if (footworkMode == FootworkMode.LEAVE) footworkMode = FootworkMode.FRONT_FOOT
                    shotAngleDeg = angle
                    batterFootX = (footNorm * 0.42f).coerceIn(-0.46f, 0.46f)
                }
            )
        }

        // RIGHT CLUSTER: Batting Controls OR Bowling Controls
        Column(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .navigationBarsPadding()
                .padding(end = 10.dp, bottom = 68.dp),
            horizontalAlignment = Alignment.End,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            if (arenaRole == ArenaRole.BOWL) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = StadiumMidnight.copy(alpha = 0.80f),
                    border = BorderStroke(1.dp, TrophyGold.copy(alpha = 0.7f))
                ) {
                    Text(
                        text = "DRAG PITCH TO AIM • ${bowlDeliveryType.label.uppercase()}",
                        fontSize = 9.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = TrophyGold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }

                // Bowling Speed / Release Meter
                BroadcastTimingBar(
                    timingProgress = bowlSpeedMeter * 1.92f,
                    isBallInFlight = phase == BallPhase.READY,
                    modifier = Modifier.width(198.dp)
                )

                // Delivery Type Chips (Fast, Swing, Bouncer, Yorker, Spin)
                val bowlTypes = listOf(
                    DeliveryType.FAST, DeliveryType.IN_SWING, DeliveryType.OUT_SWING,
                    DeliveryType.YORKER, DeliveryType.BOUNCER, DeliveryType.OFF_SPIN, DeliveryType.LEG_SPIN
                )
                Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                    bowlTypes.take(4).forEach { dt ->
                        val active = bowlDeliveryType == dt
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = if (active) FloodlightCyan.copy(alpha = 0.28f) else StadiumMidnight.copy(alpha = 0.82f),
                            border = BorderStroke(1.dp, if (active) FloodlightCyan else CardBorder),
                            modifier = Modifier
                                .height(48.dp)
                                .clickable { bowlDeliveryType = dt }
                        ) {
                            Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 8.dp)) {
                                Text(dt.shortCode, fontSize = 10.sp, fontWeight = FontWeight.ExtraBold, color = if (active) FloodlightCyan else FloodlightWhite)
                            }
                        }
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                    bowlTypes.drop(4).forEach { dt ->
                        val active = bowlDeliveryType == dt
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = if (active) TrophyGold.copy(alpha = 0.28f) else StadiumMidnight.copy(alpha = 0.82f),
                            border = BorderStroke(1.dp, if (active) TrophyGold else CardBorder),
                            modifier = Modifier
                                .height(48.dp)
                                .clickable { bowlDeliveryType = dt }
                        ) {
                            Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 10.dp)) {
                                Text(dt.shortCode, fontSize = 10.sp, fontWeight = FontWeight.ExtraBold, color = if (active) TrophyGold else FloodlightWhite)
                            }
                        }
                    }
                }

                Button(
                    onClick = { releaseUserBowl() },
                    colors = ButtonDefaults.buttonColors(containerColor = TrophyGold, contentColor = StadiumMidnight),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .width(198.dp)
                        .height(52.dp)
                        .testTag("bowl_release_button")
                ) {
                    Icon(Icons.Default.SportsCricket, contentDescription = null, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = if (isReplaying) "SKIP REPLAY" else if (phase == BallPhase.READY) "BOWL!" else "IN PLAY...",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold)
                    )
                }
            } else {
                // Delivery speed readout pill
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = StadiumMidnight.copy(alpha = 0.76f),
                    border = BorderStroke(1.dp, CardBorder)
                ) {
                    Text(
                        text = "${activeDelivery.type.shortCode} • ${activeDelivery.releaseSpeedKmh.toInt()} km/h",
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        color = FloodlightCyan,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                    )
                }

                ShotPowerStrip(
                    selected = powerMode,
                    onSelect = {
                        powerMode = it
                        if (footworkMode == FootworkMode.LEAVE) footworkMode = FootworkMode.FRONT_FOOT
                    }
                )

                // Footwork cluster: BACK FOOT / ADVANCE / LEAVE / FRONT FOOT
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    FootworkChip(
                        label = "BACK",
                        mode = FootworkMode.BACK_FOOT,
                        selected = footworkMode == FootworkMode.BACK_FOOT,
                        onSelect = { footworkMode = it }
                    )
                    FootworkChip(
                        label = "ADV",
                        mode = FootworkMode.ADVANCE,
                        selected = footworkMode == FootworkMode.ADVANCE,
                        accent = TrophyGold,
                        onSelect = { footworkMode = it }
                    )
                    FootworkChip(
                        label = "FRONT",
                        mode = FootworkMode.FRONT_FOOT,
                        selected = footworkMode == FootworkMode.FRONT_FOOT,
                        accent = TurfEmerald,
                        onSelect = { footworkMode = it }
                    )
                    FootworkChip(
                        label = "LEAVE",
                        mode = FootworkMode.LEAVE,
                        selected = footworkMode == FootworkMode.LEAVE,
                        accent = BoundaryCrimson,
                        onSelect = { footworkMode = it }
                    )
                }

                // Bold Primary Action: SWING! / BOWL
                Button(
                    onClick = { triggerSwing() },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = when {
                            footworkMode == FootworkMode.LEAVE -> BoundaryCrimson
                            powerMode == ShotPowerMode.LOFT -> TrophyGold
                            powerMode == ShotPowerMode.PUSH -> TurfEmerald
                            else -> FloodlightCyan
                        },
                        contentColor = if (footworkMode == FootworkMode.LEAVE) Color.White else StadiumMidnight
                    ),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .width(198.dp)
                        .height(52.dp)
                        .testTag("swing_bat_button")
                ) {
                    Icon(
                        imageVector = if (phase == BallPhase.READY) Icons.Default.PlayArrow else Icons.Default.SportsCricket,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = when {
                            isReplaying -> "SKIP REPLAY"
                            phase == BallPhase.READY -> "BOWL NOW"
                            footworkMode == FootworkMode.LEAVE -> "LEAVE BALL"
                            else -> "SWING!"
                        },
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold)
                    )
                }
            }
        }

        // BOTTOM BROADCAST SCOREBOARD STRIP
        BroadcastScoreboardStrip(
            userShortName = userTeam?.shortName ?: "IND",
            oppShortName = oppTeam?.shortName ?: "OPP",
            userColor = userJersey,
            oppColor = oppJersey,
            strikerName = currentBatter?.name ?: "Batter",
            strikerRuns = strikerPair.first,
            strikerBalls = strikerPair.second,
            nonStrikerName = currentNonStriker?.name ?: "Runner",
            nonStrikerRuns = nonStrikerPair.first,
            nonStrikerBalls = nonStrikerPair.second,
            teamRuns = runs,
            teamWickets = wickets,
            ballsBowled = ballsBowled,
            maxOvers = maxOvers,
            targetScore = targetScore,
            isMatchMode = isMatchMode,
            bowlerName = currentBowler?.name ?: "Bowler",
            bowlerRuns = bowlerRuns,
            bowlerWickets = bowlerWickets,
            commentary = liveCommentary,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
        )
    }

    // PAUSE MENU DIALOG
    if (isPaused) {
        AlertDialog(
            onDismissRequest = { isPaused = false },
            containerColor = CardSurface,
            title = { Text("Match Paused", style = MaterialTheme.typography.headlineMedium, color = TrophyGold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (lastReplayFrames.size >= 8) {
                        OutlinedButton(
                            onClick = { startReplay() },
                            modifier = Modifier.fillMaxWidth().height(48.dp)
                        ) {
                            Icon(Icons.Default.Replay, contentDescription = null, tint = TrophyGold)
                            Spacer(Modifier.width(8.dp))
                            Text("Slow-Mo Replay (Last Ball)", color = FloodlightWhite)
                        }
                    }
                    OutlinedButton(
                        onClick = {
                            arenaRole = if (arenaRole == ArenaRole.BAT) ArenaRole.BOWL else ArenaRole.BAT
                            isPaused = false
                            prepareNextBall()
                        },
                        modifier = Modifier.fillMaxWidth().height(48.dp)
                    ) {
                        Icon(Icons.Default.SportsCricket, contentDescription = null, tint = TrophyGold)
                        Spacer(Modifier.width(8.dp))
                        Text("Switch to ${if (arenaRole == ArenaRole.BAT) "BOWLING" else "BATTING"} Mode", color = FloodlightWhite)
                    }
                    OutlinedButton(
                        onClick = { stadiumTime = if (stadiumTime == StadiumTime.DAY) StadiumTime.NIGHT else StadiumTime.DAY },
                        modifier = Modifier.fillMaxWidth().height(48.dp)
                    ) {
                        Icon(if (stadiumTime == StadiumTime.DAY) Icons.Default.NightsStay else Icons.Default.WbSunny, contentDescription = null, tint = TrophyGold)
                        Spacer(Modifier.width(8.dp))
                        Text("Switch to ${if (stadiumTime == StadiumTime.DAY) "Night" else "Day"} Mode", color = FloodlightWhite)
                    }
                    OutlinedButton(
                        onClick = { cycleCamera() },
                        modifier = Modifier.fillMaxWidth().height(48.dp)
                    ) {
                        Icon(Icons.Default.Videocam, contentDescription = null, tint = FloodlightCyan)
                        Spacer(Modifier.width(8.dp))
                        Text("Camera View: ${cameraView.label}", color = FloodlightWhite)
                    }
                    OutlinedButton(
                        onClick = {
                            val next = when (graphicsQuality) {
                                GraphicsQuality.LOW -> GraphicsQuality.MEDIUM
                                GraphicsQuality.MEDIUM -> GraphicsQuality.HIGH
                                GraphicsQuality.HIGH -> GraphicsQuality.LOW
                            }
                            graphicsQuality = next
                            onUpdateGraphics(next.name)
                        },
                        modifier = Modifier.fillMaxWidth().height(48.dp)
                    ) {
                        Icon(Icons.Default.WbSunny, contentDescription = null, tint = FloodlightCyan)
                        Spacer(Modifier.width(8.dp))
                        Text("Graphics Quality: ${graphicsQuality.label}", color = FloodlightWhite)
                    }
                    OutlinedButton(
                        onClick = { toggleSound() },
                        modifier = Modifier.fillMaxWidth().height(48.dp)
                    ) {
                        Icon(if (soundMuted) Icons.AutoMirrored.Filled.VolumeOff else Icons.AutoMirrored.Filled.VolumeUp, contentDescription = null, tint = TurfEmerald)
                        Spacer(Modifier.width(8.dp))
                        Text(if (soundMuted) "Sound: OFF (Tap to Enable)" else "Sound: ON (Tap to Mute)", color = FloodlightWhite)
                    }
                    TextButton(
                        onClick = { isPaused = false; showKeyHelp = true },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Controls Guide", color = FloodlightCyan)
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = { isPaused = false },
                    colors = ButtonDefaults.buttonColors(containerColor = TrophyGold, contentColor = StadiumMidnight),
                    modifier = Modifier.testTag("resume_match_button")
                ) {
                    Text("Resume")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        if (isMatchMode && !isMatchComplete && ballsBowled > 0) {
                            onSaveMatchSnapshot(
                                SavedMatchSnapshot(
                                    fixtureId = matchFixture.id,
                                    runs = runs,
                                    wickets = wickets,
                                    ballsBowled = ballsBowled,
                                    targetScore = targetScore,
                                    strikerIdx = strikerIdx,
                                    nonStrikerIdx = nonStrikerIdx,
                                    bowlerRuns = bowlerRuns,
                                    bowlerWickets = bowlerWickets,
                                    arenaRole = arenaRole.name,
                                    stadiumTime = stadiumTime.name,
                                    lastSixBalls = lastSixBalls.toList(),
                                    strikerRunsMap = strikerStats.mapValues { it.value.first },
                                    strikerBallsMap = strikerStats.mapValues { it.value.second }
                                )
                            )
                        }
                        isPaused = false
                        onExit()
                    },
                    modifier = Modifier.testTag("quit_match_button")
                ) {
                    Text("Save & Exit", color = BoundaryCrimson)
                }
            }
        )
    }

    // Match Complete Summary Dialog
    if (isMatchComplete && isMatchMode) {
        val won = runs >= targetScore
        AlertDialog(
            onDismissRequest = {},
            containerColor = CardSurface,
            title = {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Default.EmojiEvents, contentDescription = null, tint = if (won) TrophyGold else BoundaryCrimson)
                    Text(
                        text = if (won) "VICTORY!" else "INNINGS COMPLETE",
                        style = MaterialTheme.typography.headlineLarge,
                        color = if (won) TrophyGold else FloodlightWhite
                    )
                }
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("${userTeam?.name}: $runs/$wickets (${SimulationEngine.formatOvers(ballsBowled)})", style = MaterialTheme.typography.titleMedium, color = FloodlightWhite)
                    Text("${oppTeam?.name}: ${targetScore - 1}/$oppWicketsSeed ($maxOvers.0)", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = if (won) "Points & Net Run Rate updated in the IPL Standings!" else "Better luck next fixture — result saved to Points Table.",
                        style = MaterialTheme.typography.bodySmall,
                        color = if (won) TurfEmerald else FloodlightCyan
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = onExit,
                    colors = ButtonDefaults.buttonColors(containerColor = TrophyGold, contentColor = StadiumMidnight),
                    modifier = Modifier.testTag("match_summary_done_button")
                ) {
                    Text("Back to Tournament")
                }
            }
        )
    }

    // 360° Wagon Wheel Dialog
    if (showWagonWheel) {
        AlertDialog(
            onDismissRequest = { showWagonWheel = false },
            containerColor = CardSurface,
            title = { Text("360° Wagon Wheel", style = MaterialTheme.typography.headlineMedium, color = TrophyGold) },
            text = {
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Canvas(modifier = Modifier.size(220.dp).clip(CircleShape).background(TurfEmeraldDeep)) {
                        val c = Offset(size.width / 2f, size.height / 2f)
                        val r = size.width * 0.46f
                        drawCircle(TurfEmerald.copy(alpha = 0.25f), r, c, style = Stroke(2f))
                        drawCircle(FloodlightWhite.copy(alpha = 0.35f), r * 0.48f, c, style = Stroke(1.5f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 6f))))
                        drawRect(TurfPitchTan, Offset(c.x - 6f, c.y - 18f), Size(12f, 36f))
                        state.wagonWheel.forEach { shot ->
                            val rad = shot.angleDeg * PI.toFloat() / 180f
                            val distRatio = (shot.distanceMeters / 72f).coerceIn(0.15f, 1.0f)
                            val end = Offset(c.x + sin(rad) * r * distRatio, c.y - cos(rad) * r * distRatio)
                            val col = when (shot.runs) {
                                6 -> TrophyGold
                                4 -> FloodlightCyan
                                0 -> BoundaryCrimson.copy(alpha = 0.6f)
                                else -> TurfEmerald
                            }
                            drawLine(col, c, end, if (shot.runs >= 4) 4f else 2f, cap = StrokeCap.Round)
                            drawCircle(col, if (shot.runs == 6) 5f else 3f, end)
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                        Text("6s: Gold", style = MaterialTheme.typography.labelSmall, color = TrophyGold)
                        Text("4s: Cyan", style = MaterialTheme.typography.labelSmall, color = FloodlightCyan)
                        Text("1-3: Green", style = MaterialTheme.typography.labelSmall, color = TurfEmerald)
                    }
                    Text(
                        text = "Shots logged: ${state.wagonWheel.size} • Runs: ${state.netTotalRuns} • Sixes: ${state.netTotalSixes}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = { showWagonWheel = false }) { Text("Close", color = TrophyGold) }
            }
        )
    }

    // Controls Guide Dialog
    if (showKeyHelp) {
        AlertDialog(
            onDismissRequest = { showKeyHelp = false },
            containerColor = CardSurface,
            title = { Text("Touch & Keyboard Controls", style = MaterialTheme.typography.headlineMedium, color = FloodlightWhite) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("MOBILE CONTROLS", style = MaterialTheme.typography.labelSmall, color = TrophyGold)
                    Text("• Left Joystick: Aim 360° shot angle & crease alignment.", style = MaterialTheme.typography.bodySmall, color = FloodlightWhite)
                    Text("• Right Cluster: Select PUSH / STROKE / LOFT and footwork (BACK, ADV, FRONT, LEAVE).", style = MaterialTheme.typography.bodySmall, color = FloodlightWhite)
                    Text("• Top-Right: Timing bar, Day/Night toggle, Camera (TV/ZOOM/HIGH), Replay & Pause.", style = MaterialTheme.typography.bodySmall, color = FloodlightWhite)
                    Spacer(Modifier.height(6.dp))
                    Text("KEYBOARD CONTROLS", style = MaterialTheme.typography.labelSmall, color = FloodlightCyan)
                    Text("• A/D or ←/→: Aim & guard • W/S: Advance/Back foot", style = MaterialTheme.typography.bodySmall, color = FloodlightWhite)
                    Text("• Space/Enter: Swing • Shift/L: Power mode • C: Camera • R: Replay", style = MaterialTheme.typography.bodySmall, color = FloodlightWhite)
                }
            },
            confirmButton = {
                TextButton(onClick = { showKeyHelp = false }) { Text("Got It", color = TrophyGold) }
            }
        )
    }
}

private fun DrawScope.drawBroadcastOutfield(
    w: Float, h: Float,
    timeMode: StadiumTime,
    camPos: Vec3, camTargetY: Float, camTargetZ: Float,
    shakeX: Float, shakeY: Float
) {
    val horizonY = h * 0.375f
    val colors = if (timeMode == StadiumTime.DAY) {
        listOf(Color(0xFF15803D), Color(0xFF22A04A), Color(0xFF166534))
    } else {
        listOf(Color(0xFF0E4D29), Color(0xFF157A3D), Color(0xFF0D4A26))
    }
    drawRect(
        brush = Brush.verticalGradient(0f to colors[0], 0.45f to colors[1], 1f to colors[2]),
        topLeft = Offset(0f, horizonY),
        size = Size(w, h - horizonY)
    )

    // Alternating mowed turf stripes
    for (band in 0 until 8) {
        val z0 = -4f + band * 8.5f
        val z1 = z0 + 4.2f
        val p0 = BattingPhysics.project(Vec3(-48f, 0f, z0), w, h, camPos, camTargetY, camTargetZ, shakeX, shakeY)
        val p1 = BattingPhysics.project(Vec3(48f, 0f, z0), w, h, camPos, camTargetY, camTargetZ, shakeX, shakeY)
        val p2 = BattingPhysics.project(Vec3(48f, 0f, z1), w, h, camPos, camTargetY, camTargetZ, shakeX, shakeY)
        val p3 = BattingPhysics.project(Vec3(-48f, 0f, z1), w, h, camPos, camTargetY, camTargetZ, shakeX, shakeY)
        if (p0.visible && p2.visible) {
            val path = Path().apply { moveTo(p0.x, p0.y); lineTo(p1.x, p1.y); lineTo(p2.x, p2.y); lineTo(p3.x, p3.y); close() }
            drawPath(path, color = Color(0xFF4ADE80).copy(alpha = if (timeMode == StadiumTime.DAY) 0.14f else 0.08f))
        }
    }

    // 30-yard circle
    val circlePts = (0..36).map { i ->
        val a = i * (2f * PI.toFloat() / 36f)
        BattingPhysics.project(Vec3(sin(a) * 26f, 0.01f, 10f + cos(a) * 26f), w, h, camPos, camTargetY, camTargetZ, shakeX, shakeY)
    }.filter { it.visible }
    for (i in 1 until circlePts.size) {
        drawLine(FloodlightWhite.copy(alpha = 0.34f), Offset(circlePts[i - 1].x, circlePts[i - 1].y), Offset(circlePts[i].x, circlePts[i].y), 2.2f)
    }

    // Boundary rope oval
    val boundPts = (0..40).map { i ->
        val a = i * (2f * PI.toFloat() / 40f)
        BattingPhysics.project(Vec3(sin(a) * 58f, 0.02f, 10f + cos(a) * 52f), w, h, camPos, camTargetY, camTargetZ, shakeX, shakeY)
    }.filter { it.visible }
    for (i in 1 until boundPts.size) {
        drawLine(Color.White.copy(alpha = 0.55f), Offset(boundPts[i - 1].x, boundPts[i - 1].y), Offset(boundPts[i].x, boundPts[i].y), 3.4f)
    }
}

private fun DrawScope.drawBroadcastPitch(
    w: Float, h: Float,
    camPos: Vec3, camTargetY: Float, camTargetZ: Float,
    shakeX: Float, shakeY: Float
) {
    val hw = 1.52f
    val bl = BattingPhysics.project(Vec3(-hw, 0f, -1.6f), w, h, camPos, camTargetY, camTargetZ, shakeX, shakeY)
    val br = BattingPhysics.project(Vec3(hw, 0f, -1.6f), w, h, camPos, camTargetY, camTargetZ, shakeX, shakeY)
    val tr = BattingPhysics.project(Vec3(hw, 0f, BattingPhysics.PITCH_LENGTH + 1.5f), w, h, camPos, camTargetY, camTargetZ, shakeX, shakeY)
    val tl = BattingPhysics.project(Vec3(-hw, 0f, BattingPhysics.PITCH_LENGTH + 1.5f), w, h, camPos, camTargetY, camTargetZ, shakeX, shakeY)

    if (bl.visible && br.visible && tr.visible && tl.visible) {
        val path = Path().apply { moveTo(bl.x, bl.y); lineTo(br.x, br.y); lineTo(tr.x, tr.y); lineTo(tl.x, tl.y); close() }
        drawPath(
            path = path,
            brush = Brush.verticalGradient(listOf(TurfPitchEdge, TurfPitchTan, Color(0xFFBFA16E)), startY = tl.y, endY = bl.y)
        )
        drawPath(path, Color(0xFF8C7248), style = Stroke(2f))
    }

    // Subtle worn batting patches
    listOf(3.8f, 16.5f).forEach { pz ->
        val p = BattingPhysics.project(Vec3(0f, 0.01f, pz), w, h, camPos, camTargetY, camTargetZ, shakeX, shakeY)
        if (p.visible) {
            drawOval(Color(0xFF9C7E52).copy(alpha = 0.25f), Offset(p.x - p.scale * 0.4f, p.y - p.scale * 0.16f), Size(p.scale * 0.8f, p.scale * 0.32f))
        }
    }

    // Popping creases & return creases
    listOf(BattingPhysics.CREASE_Z, BattingPhysics.PITCH_LENGTH - 1.22f).forEach { cz ->
        val l = BattingPhysics.project(Vec3(-1.82f, 0.01f, cz), w, h, camPos, camTargetY, camTargetZ, shakeX, shakeY)
        val r = BattingPhysics.project(Vec3(1.82f, 0.01f, cz), w, h, camPos, camTargetY, camTargetZ, shakeX, shakeY)
        if (l.visible && r.visible) {
            drawLine(FloodlightWhite.copy(alpha = 0.88f), Offset(l.x, l.y), Offset(r.x, r.y), 3f)
        }
    }
    listOf(-1.32f, 1.32f).forEach { rx ->
        val n0 = BattingPhysics.project(Vec3(rx, 0.01f, 0f), w, h, camPos, camTargetY, camTargetZ, shakeX, shakeY)
        val n1 = BattingPhysics.project(Vec3(rx, 0.01f, BattingPhysics.CREASE_Z), w, h, camPos, camTargetY, camTargetZ, shakeX, shakeY)
        if (n0.visible && n1.visible) drawLine(FloodlightWhite.copy(alpha = 0.72f), Offset(n0.x, n0.y), Offset(n1.x, n1.y), 2.2f)
    }
}

private fun DrawScope.drawStumps(
    base: Vec3,
    debris: List<StumpDebris>,
    w: Float, h: Float,
    camPos: Vec3, camTargetY: Float, camTargetZ: Float,
    shakeX: Float, shakeY: Float
) {
    if (debris.isNotEmpty()) {
        debris.forEach { d ->
            val p = BattingPhysics.project(d.pos, w, h, camPos, camTargetY, camTargetZ, shakeX, shakeY)
            if (p.visible) {
                val len = (p.scale * if (d.isBail) 0.16f else 0.72f).coerceIn(8f, 90f)
                rotate(degrees = d.angle * 57.3f, pivot = Offset(p.x, p.y)) {
                    drawLine(
                        color = if (d.isBail) BoundaryCrimson else Color(0xFFFDE68A),
                        start = Offset(p.x, p.y - len * 0.5f),
                        end = Offset(p.x, p.y + len * 0.5f),
                        strokeWidth = (p.scale * 0.045f).coerceIn(3f, 9f),
                        cap = StrokeCap.Round
                    )
                }
            }
        }
        return
    }

    listOf(-0.115f, 0f, 0.115f).forEach { sx ->
        val bot = BattingPhysics.project(Vec3(base.x + sx, 0f, base.z), w, h, camPos, camTargetY, camTargetZ, shakeX, shakeY)
        val top = BattingPhysics.project(Vec3(base.x + sx, 0.72f, base.z), w, h, camPos, camTargetY, camTargetZ, shakeX, shakeY)
        if (bot.visible && top.visible) {
            drawLine(
                color = Color(0xFFFDE68A),
                start = Offset(bot.x, bot.y),
                end = Offset(top.x, top.y),
                strokeWidth = (bot.scale * 0.045f).coerceIn(2.5f, 9f),
                cap = StrokeCap.Round
            )
        }
    }
    val bl = BattingPhysics.project(Vec3(base.x - 0.12f, 0.74f, base.z), w, h, camPos, camTargetY, camTargetZ, shakeX, shakeY)
    val br = BattingPhysics.project(Vec3(base.x + 0.12f, 0.74f, base.z), w, h, camPos, camTargetY, camTargetZ, shakeX, shakeY)
    if (bl.visible && br.visible) {
        drawLine(BoundaryCrimson, Offset(bl.x, bl.y), Offset(br.x, br.y), 4f)
    }
}
