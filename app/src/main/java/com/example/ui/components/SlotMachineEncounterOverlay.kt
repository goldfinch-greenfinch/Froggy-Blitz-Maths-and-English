package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.Casino
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.domain.gamification.SlotOutcome
import com.example.domain.gamification.SlotSymbol
import com.example.domain.gamification.WorldEncounter
import com.example.ui.theme.BerryPlum
import com.example.ui.theme.BerryPlumOnSoft
import com.example.ui.theme.FrogGold
import com.example.ui.theme.InkCharcoal
import com.example.ui.theme.InkMuted
import com.example.ui.theme.PondDeep
import com.example.ui.theme.PondMid
import com.example.ui.theme.SkyCerulean
import com.example.ui.theme.SkyCeruleanOnSoft
import com.example.ui.theme.SproutEmerald
import com.example.ui.theme.SproutEmeraldOnSoft
import com.example.ui.theme.SproutEmeraldSoft
import com.example.ui.theme.SunnyAmber
import com.example.ui.theme.SunnyAmberOnSoft
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private val SLOT_BURST_COLORS = listOf(FrogGold, Color(0xFFFF85A2), SkyCerulean, SproutEmerald)

@Composable
fun SlotMachineEncounterOverlay(
    encounter: WorldEncounter.SlotMachine,
    onPullLever: () -> Unit,
    onReelTick: () -> Unit,
    onRevealComplete: (SlotOutcome) -> Unit,
    onContinue: () -> Unit
) {
    val symbols = SlotSymbol.entries
    var reel0 by remember(encounter.hasSpun) { mutableStateOf(SlotSymbol.STAR) }
    var reel1 by remember(encounter.hasSpun) { mutableStateOf(SlotSymbol.KEY) }
    var reel2 by remember(encounter.hasSpun) { mutableStateOf(SlotSymbol.STAMP) }

    var spinning by remember(encounter.hasSpun) { mutableStateOf(false) }
    var revealDone by remember(encounter.hasSpun) { mutableStateOf(false) }
    var nearMissAnticipation by remember(encounter.hasSpun) { mutableStateOf(false) }
    var skipSpin by remember(encounter.hasSpun) { mutableStateOf(false) }
    val haptics = rememberFroggyHaptics()
    val biome = LocalActivePondBiome.current
    val leftTriPath = remember { Path() }
    val rightTriPath = remember { Path() }

    val leverOffset = remember { Animatable(0f) }
    val reelScales = remember { List(3) { Animatable(1f) } }
    val reelSlideY = remember { List(3) { Animatable(0f) } }
    val winBurst = remember { Animatable(0f) }
    var spinTick by remember { mutableIntStateOf(0) }

    val currentOnReelTick by rememberUpdatedState(onReelTick)
    val currentOnRevealComplete by rememberUpdatedState(onRevealComplete)

    val infinite = rememberInfiniteTransition(label = "slot_ambient")
    val marqueePhaseState = infinite.animateFloat(
        initialValue = 0f,
        targetValue = 7f,
        animationSpec = infiniteRepeatable(tween(1150, easing = LinearEasing), RepeatMode.Restart),
        label = "marquee_phase"
    )
    val leverIdleBobState = infinite.animateFloat(
        initialValue = -3f,
        targetValue = 3f,
        animationSpec = infiniteRepeatable(tween(900, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "lever_bob"
    )
    val glowPulseState = infinite.animateFloat(
        initialValue = 0.45f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(420, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "glow_pulse"
    )

    // Animate the 3 reels whenever outcome arrives from the ViewModel
    LaunchedEffect(encounter.outcome, skipSpin) {
        val outcome = encounter.outcome ?: return@LaunchedEffect
        if (revealDone) return@LaunchedEffect
        if (skipSpin) {
            reel0 = outcome.reels[0]
            reel1 = outcome.reels[1]
            reel2 = outcome.reels[2]
            nearMissAnticipation = false
            leverOffset.snapTo(0f)
            reelSlideY.forEach { it.snapTo(0f) }
            reelScales.forEach { it.snapTo(1f) }
            spinning = false
            revealDone = true
            haptics.rewardSlam()
            if (outcome !is SlotOutcome.Nothing) {
                launch { winBurst.animateTo(1f, tween(450, easing = FastOutSlowInEasing)) }
            }
            currentOnRevealComplete(outcome)
            return@LaunchedEffect
        }
        spinning = true
        revealDone = false
        nearMissAnticipation = false
        winBurst.snapTo(0f)

        // Lever pull down & springy snap-back
        leverOffset.animateTo(28f, tween(130, easing = FastOutSlowInEasing))
        launch {
            leverOffset.animateTo(0f, spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium))
        }

        // Reel 0 spins fast with downward roll motion & locks
        repeat(8) { step ->
            reel0 = symbols[(step + 1) % symbols.size]
            reel1 = symbols[(step + 2) % symbols.size]
            reel2 = symbols[(step + 3) % symbols.size]
            spinTick++
            reelSlideY.forEach { it.snapTo(-14f) }
            reelSlideY.forEach { launch { it.animateTo(0f, tween(52)) } }
            if (step % 2 == 0) currentOnReelTick()
            delay(62L)
        }
        reel0 = outcome.reels[0]
        currentOnReelTick()
        haptics.tap()
        reelSlideY[0].snapTo(-18f)
        launch { reelSlideY[0].animateTo(0f, spring(dampingRatio = 0.55f, stiffness = Spring.StiffnessMedium)) }
        reelScales[0].snapTo(1.22f)
        launch { reelScales[0].animateTo(1f, spring(dampingRatio = 0.50f, stiffness = Spring.StiffnessMedium)) }

        // Reel 1 spins & locks
        repeat(7) { step ->
            reel1 = symbols[(step + 2) % symbols.size]
            reel2 = symbols[(step + 1) % symbols.size]
            spinTick++
            reelSlideY[1].snapTo(-14f)
            reelSlideY[2].snapTo(-14f)
            launch { reelSlideY[1].animateTo(0f, tween(60)) }
            launch { reelSlideY[2].animateTo(0f, tween(60)) }
            if (step % 2 == 0) currentOnReelTick()
            delay(76L)
        }
        reel1 = outcome.reels[1]
        currentOnReelTick()
        haptics.tap()
        reelSlideY[1].snapTo(-18f)
        launch { reelSlideY[1].animateTo(0f, spring(dampingRatio = 0.55f, stiffness = Spring.StiffnessMedium)) }
        reelScales[1].snapTo(1.22f)
        launch { reelScales[1].animateTo(1f, spring(dampingRatio = 0.50f, stiffness = Spring.StiffnessMedium)) }

        // Turn on thrilling golden anticipation glow on Reel 2 if Reels 0 & 1 already match!
        val twoMatched = outcome.reels[0] == outcome.reels[1] && outcome.reels[0] != SlotSymbol.SPLASH
        nearMissAnticipation = twoMatched

        // Reel 2 suspenseful slowdown & lock!
        val suspenseDelays = if (twoMatched) {
            listOf(75L, 90L, 110L, 135L, 165L, 200L, 240L)
        } else {
            listOf(75L, 90L, 110L, 135L, 165L, 205L)
        }
        suspenseDelays.forEachIndexed { idx, ms ->
            reel2 = symbols[(idx + 1) % symbols.size]
            spinTick++
            reelSlideY[2].snapTo(-16f)
            launch { reelSlideY[2].animateTo(0f, tween((ms * 0.72f).toInt().coerceAtLeast(45))) }
            currentOnReelTick()
            delay(ms)
        }
        reel2 = outcome.reels[2]
        nearMissAnticipation = false
        reelSlideY[2].snapTo(-20f)
        launch { reelSlideY[2].animateTo(0f, spring(dampingRatio = 0.48f, stiffness = Spring.StiffnessMedium)) }
        reelScales[2].snapTo(1.28f)
        reelScales[2].animateTo(1f, spring(dampingRatio = 0.48f, stiffness = Spring.StiffnessMedium))

        spinning = false
        revealDone = true
        if (outcome !is SlotOutcome.Nothing) {
            haptics.rewardSlam()
            launch { winBurst.animateTo(1f, tween(780, easing = FastOutSlowInEasing)) }
        } else {
            haptics.tap()
        }
        currentOnRevealComplete(outcome)
    }

    val outcome = encounter.outcome
    val isWinReveal = revealDone && outcome != null && outcome !is SlotOutcome.Nothing

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF072318).copy(alpha = 0.76f))
            .clickable(enabled = spinning) { skipSpin = true }
            .safeDrawingPadding()
            .testTag("slot_machine_encounter_overlay"),
        contentAlignment = Alignment.Center
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 420.dp)
                .padding(horizontal = 18.dp, vertical = 14.dp),
            shape = RoundedCornerShape(32.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(3.dp, if (isWinReveal) FrogGold else SproutEmerald),
            elevation = CardDefaults.cardElevation(defaultElevation = 14.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color(biome.midBgHex).copy(alpha = 0.22f),
                                MaterialTheme.colorScheme.surface,
                                FrogGold.copy(alpha = 0.12f)
                            )
                        )
                    )
                    .padding(horizontal = 20.dp, vertical = 20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // High-contrast Encounter Header Badge (legible in both Light & Dark Mode)
                Surface(
                    shape = RoundedCornerShape(50),
                    color = SproutEmeraldSoft,
                    border = BorderStroke(1.3.dp, FrogGold)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Casino,
                            contentDescription = null,
                            tint = SproutEmeraldOnSoft,
                            modifier = Modifier.size(17.dp)
                        )
                        Text(
                            text = "POND SURPRISE • SLOT MACHINE!",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.ExtraBold,
                            color = SproutEmeraldOnSoft,
                            textAlign = TextAlign.Center
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    MiniGameFrogPilotBadge(size = 34.dp)
                    Text(
                        text = "Lily-Pad Spinner",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.onSurface,
                        textAlign = TextAlign.Center
                    )
                }
                Text(
                    text = "Match 3 to win Gold Stars, Pond Keys, or a Rare Frog Stamp!",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(6.dp))
                // Compact paytable legend (#25)
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.72f),
                    border = BorderStroke(1.dp, FrogGold.copy(alpha = 0.35f))
                ) {
                    Text(
                        text = stringResource(R.string.slot_paytable_title),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Arcade Machine Housing + Win Sparkle Burst + 3 Spinning Reels + Clickable Lever Arm
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    if (isWinReveal) {
                        Canvas(
                            modifier = Modifier
                                .matchParentSize()
                                .graphicsLayer { clip = false }
                        ) {
                            val p = winBurst.value
                            if (p >= 0.99f) return@Canvas
                            val alpha = (1f - p).coerceIn(0f, 1f)
                            val cx = size.width * 0.46f
                            val cy = size.height * 0.36f
                            for (i in 0 until 18) {
                                val angle = (i * (360.0 / 18.0)) * PI / 180.0
                                val radius = (size.minDimension * 0.25f) + (size.width * 0.56f * p)
                                val pos = Offset(
                                    cx + (cos(angle) * radius).toFloat(),
                                    cy + (sin(angle) * radius * 0.88f).toFloat()
                                )
                                val col = SLOT_BURST_COLORS[i % SLOT_BURST_COLORS.size].copy(alpha = alpha * 0.95f)
                                if (i % 2 == 0) {
                                    drawFourPointSparkle(
                                        center = pos,
                                        r = (8.0f * alpha + 2.2f).dp.toPx(),
                                        color = col
                                    )
                                } else {
                                    drawCircle(
                                        color = col,
                                        radius = (4.8f * alpha + 1.4f).dp.toPx(),
                                        center = pos
                                    )
                                }
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Surface(
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(24.dp),
                            color = PondDeep,
                            border = BorderStroke(
                                width = if (isWinReveal || nearMissAnticipation) 3.5.dp else 3.dp,
                                color = if (isWinReveal) Color(0xFFFFE57F) else FrogGold
                            ),
                            shadowElevation = 6.dp
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                // Chasing top marquee lights with warm bulb glow halos
                                Canvas(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(12.dp)
                                ) {
                                    val phaseIdx = if (spinning) spinTick else marqueePhaseState.value.toInt()
                                    val glowPulse = glowPulseState.value
                                    val count = 7
                                    val step = size.width / (count + 1)
                                    val cy = size.height * 0.5f
                                    for (idx in 0 until count) {
                                        val lit = when {
                                            isWinReveal -> glowPulse > 0.65f || idx % 2 == 0
                                            else -> (idx + phaseIdx) % 2 == 0
                                        }
                                        val center = Offset(step * (idx + 1), cy)
                                        if (lit) {
                                            drawCircle(
                                                color = Color(0xFFFFE57F).copy(alpha = 0.34f),
                                                radius = 7.5.dp.toPx(),
                                                center = center
                                            )
                                        }
                                        drawCircle(
                                            color = if (lit) Color(0xFFFFF0A8) else FrogGold.copy(alpha = 0.26f),
                                            radius = (if (lit) 4.2f else 3.4f).dp.toPx(),
                                            center = center
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(8.dp))

                                // Three Reels framed with golden center payline pointer triangles
                                Box(
                                    modifier = Modifier.fillMaxWidth(),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 4.dp),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        SlotReelWindow(
                                            symbol = reel0,
                                            isSpinning = spinning,
                                            scaleProvider = { reelScales[0].value },
                                            slideOffsetYProvider = { reelSlideY[0].value },
                                            highlightWin = isWinReveal,
                                            anticipationGlow = false,
                                            glowPulseProvider = { glowPulseState.value },
                                            modifier = Modifier.weight(1f)
                                        )
                                        SlotReelWindow(
                                            symbol = reel1,
                                            isSpinning = spinning,
                                            scaleProvider = { reelScales[1].value },
                                            slideOffsetYProvider = { reelSlideY[1].value },
                                            highlightWin = isWinReveal,
                                            anticipationGlow = false,
                                            glowPulseProvider = { glowPulseState.value },
                                            modifier = Modifier.weight(1f)
                                        )
                                        SlotReelWindow(
                                            symbol = reel2,
                                            isSpinning = spinning,
                                            scaleProvider = { reelScales[2].value },
                                            slideOffsetYProvider = { reelSlideY[2].value },
                                            highlightWin = isWinReveal,
                                            anticipationGlow = nearMissAnticipation,
                                            glowPulseProvider = { glowPulseState.value },
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                    // Left & right golden center payline indicator arrows (hoisted Paths #34)
                                    Canvas(modifier = Modifier.matchParentSize()) {
                                        val midY = size.height * 0.5f
                                        val arrowH = 6.dp.toPx()
                                        val arrowW = 6.5.dp.toPx()
                                        val arrowColor = if (isWinReveal) Color(0xFFFFF0A8) else FrogGold
                                        leftTriPath.reset()
                                        leftTriPath.moveTo(0f, midY - arrowH)
                                        leftTriPath.lineTo(arrowW, midY)
                                        leftTriPath.lineTo(0f, midY + arrowH)
                                        leftTriPath.close()
                                        rightTriPath.reset()
                                        rightTriPath.moveTo(size.width, midY - arrowH)
                                        rightTriPath.lineTo(size.width - arrowW, midY)
                                        rightTriPath.lineTo(size.width, midY + arrowH)
                                        rightTriPath.close()
                                        drawPath(leftTriPath, arrowColor)
                                        drawPath(rightTriPath, arrowColor)
                                    }
                                }

                                Spacer(modifier = Modifier.height(8.dp))

                                // Matching bottom chasing marquee lights (counter-phased!)
                                Canvas(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(10.dp)
                                ) {
                                    val phaseIdx = if (spinning) spinTick else marqueePhaseState.value.toInt()
                                    val glowPulse = glowPulseState.value
                                    val count = 7
                                    val step = size.width / (count + 1)
                                    val cy = size.height * 0.5f
                                    for (idx in 0 until count) {
                                        val lit = when {
                                            isWinReveal -> glowPulse > 0.65f || idx % 2 == 1
                                            else -> (idx + phaseIdx + 1) % 2 == 0
                                        }
                                        val center = Offset(step * (idx + 1), cy)
                                        if (lit) {
                                            drawCircle(
                                                color = Color(0xFFFFE57F).copy(alpha = 0.28f),
                                                radius = 6.5.dp.toPx(),
                                                center = center
                                            )
                                        }
                                        drawCircle(
                                            color = if (lit) Color(0xFFFFF0A8) else FrogGold.copy(alpha = 0.24f),
                                            radius = (if (lit) 3.8f else 3.0f).dp.toPx(),
                                            center = center
                                        )
                                    }
                                }
                            }
                        }

                        // Interactive Animated Lever Arm on right with glossy knob & chrome shaft
                        Spacer(modifier = Modifier.width(6.dp))
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .widthIn(min = 48.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .clickable(enabled = !encounter.hasSpun, onClick = onPullLever)
                                .padding(horizontal = 4.dp, vertical = 6.dp)
                                .graphicsLayer {
                                    translationY = leverOffset.value + if (!encounter.hasSpun) leverIdleBobState.value else 0f
                                }
                                .miniGameActionSemantics(stringResource(R.string.slot_pull_lever_cd))
                                .testTag("slot_lever_handle")
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(28.dp)
                                    .background(
                                        Brush.radialGradient(
                                            listOf(Color(0xFFFF9B8E), Color(0xFFE04838), Color(0xFF9F1D14))
                                        ),
                                        CircleShape
                                    )
                            ) {
                                Box(
                                    modifier = Modifier
                                        .padding(top = 4.dp, start = 5.dp)
                                        .size(width = 8.dp, height = 5.dp)
                                        .background(Color.White.copy(alpha = 0.68f), CircleShape)
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .width(7.dp)
                                    .height(48.dp)
                                    .background(
                                        Brush.horizontalGradient(
                                            listOf(Color(0xFF9FB0A7), Color(0xFFF5FAF7), Color(0xFFB4C4BC))
                                        ),
                                        RoundedCornerShape(4.dp)
                                    )
                            )
                            Box(
                                modifier = Modifier
                                    .size(width = 20.dp, height = 14.dp)
                                    .background(
                                        Brush.verticalGradient(
                                            listOf(Color(0xFFFFF0A8), FrogGold, Color(0xFFB45309))
                                        ),
                                        RoundedCornerShape(5.dp)
                                    )
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Outcome Banner after reels lock
                AnimatedVisibility(
                    visible = revealDone && outcome != null,
                    enter = fadeIn(tween(220)) + scaleIn(spring(dampingRatio = 0.65f))
                ) {
                    outcome?.let { res ->
                        SlotOutcomeBanner(outcome = res)
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Primary Action Button
                when {
                    !encounter.hasSpun -> {
                        Button(
                            onClick = onPullLever,
                            shape = RoundedCornerShape(20.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = SproutEmerald),
                            contentPadding = PaddingValues(horizontal = 18.dp, vertical = 14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 56.dp)
                                .testTag("slot_spin_button")
                        ) {
                            Icon(Icons.Filled.Casino, contentDescription = null, tint = Color.White)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Pull Lever & Spin!",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.White,
                                textAlign = TextAlign.Center
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedButton(
                            onClick = onContinue,
                            shape = RoundedCornerShape(18.dp),
                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .testTag("slot_skip_button")
                        ) {
                            Text(
                                text = "Skip & Keep Hopping",
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                    spinning -> {
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 54.dp)
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
                            ) {
                                Text(
                                    text = if (nearMissAnticipation) "Two matched! Come on third reel…" else "Spinning the lily reels…",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }
                    else -> {
                        val isStampWin = outcome is SlotOutcome.Stamp
                        Button(
                            onClick = onContinue,
                            shape = RoundedCornerShape(20.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isStampWin) BerryPlum else SproutEmerald
                            ),
                            contentPadding = PaddingValues(horizontal = 18.dp, vertical = 14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 56.dp)
                                .testTag("slot_continue_button")
                        ) {
                            if (isStampWin) {
                                Icon(Icons.Filled.Book, contentDescription = null, tint = Color.White)
                                Spacer(modifier = Modifier.width(8.dp))
                            }
                            Text(
                                text = if (isStampWin) "Press Into Stamp Book!" else "Keep Hopping",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.White,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SlotReelWindow(
    symbol: SlotSymbol,
    isSpinning: Boolean = false,
    scaleProvider: () -> Float,
    slideOffsetYProvider: () -> Float,
    highlightWin: Boolean,
    anticipationGlow: Boolean,
    glowPulseProvider: () -> Float,
    modifier: Modifier = Modifier
) {
    val allSymbols = SlotSymbol.entries
    val symIdx = allSymbols.indexOf(symbol).coerceAtLeast(0)
    val prevSymbol = allSymbols[(symIdx - 1 + allSymbols.size) % allSymbols.size]
    val nextSymbol = allSymbols[(symIdx + 1) % allSymbols.size]

    val (labelColor, bgTop, bgMid, bgBot) = when (symbol) {
        SlotSymbol.STAR -> Quad(SunnyAmberOnSoft, Color(0xFFFFF0BF), Color(0xFFFFFBF0), Color(0xFFFDE6A2))
        SlotSymbol.KEY -> Quad(SkyCeruleanOnSoft, Color(0xFFD5F1FA), Color(0xFFF2FBFF), Color(0xFFC9EAF6))
        SlotSymbol.STAMP -> Quad(BerryPlumOnSoft, Color(0xFFE7DEFF), Color(0xFFF9F6FF), Color(0xFFDFD2FF))
        SlotSymbol.SPLASH -> Quad(Color(0xFF33594C), Color(0xFFE1EFEA), Color(0xFFF7FBF9), Color(0xFFD6E8E1))
    }

    val borderColor = if (highlightWin || anticipationGlow) FrogGold else Color(0xFFD0DDD5)

    Surface(
        modifier = modifier
            .height(98.dp)
            .graphicsLayer {
                val sc = scaleProvider()
                scaleX = sc
                scaleY = sc
                if (anticipationGlow) {
                    alpha = 0.85f + 0.15f * glowPulseProvider()
                }
            },
        shape = RoundedCornerShape(16.dp),
        color = bgMid,
        border = BorderStroke(
            width = if (highlightWin || anticipationGlow) 2.8.dp else 1.5.dp,
            color = borderColor
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clip(RoundedCornerShape(16.dp))
                .background(
                    Brush.verticalGradient(
                        colors = listOf(bgTop, bgMid, bgMid, bgBot)
                    )
                ),
            contentAlignment = Alignment.Center
        ) {
            // Continuous scrolling vertical strip with neighboring symbols passing behind glass (#24)
            if (isSpinning) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer { translationY = slideOffsetYProvider() - 62.dp.toPx() * density / density }
                        .graphicsLayer { alpha = 0.36f },
                    contentAlignment = Alignment.TopCenter
                ) {
                    SlotSymbolGlyph(prevSymbol, size = 34.dp)
                }
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer { translationY = slideOffsetYProvider() + 62.dp.toPx() }
                        .graphicsLayer { alpha = 0.36f },
                    contentAlignment = Alignment.BottomCenter
                ) {
                    SlotSymbolGlyph(nextSymbol, size = 34.dp)
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        translationY = slideOffsetYProvider()
                    }
                    .padding(horizontal = 4.dp, vertical = 6.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                SlotSymbolGlyph(symbol = symbol, size = 44.dp)
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = when (symbol) {
                        SlotSymbol.STAR -> "GOLD"
                        SlotSymbol.KEY -> "KEY"
                        SlotSymbol.STAMP -> "STAMP"
                        SlotSymbol.SPLASH -> "SPLASH"
                    },
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.ExtraBold,
                    color = labelColor,
                    maxLines = 1
                )
            }

            // Cylindrical drum inner shadow + subtle curved arcade glass sheen
            Canvas(modifier = Modifier.matchParentSize()) {
                drawRect(
                    brush = Brush.verticalGradient(
                        0.0f to Color.Black.copy(alpha = 0.16f),
                        0.18f to Color.Transparent,
                        0.82f to Color.Transparent,
                        1.0f to Color.Black.copy(alpha = 0.18f)
                    )
                )
                drawRect(
                    brush = Brush.linearGradient(
                        colors = listOf(
                            Color.White.copy(alpha = 0.24f),
                            Color.Transparent
                        ),
                        start = Offset(0f, 0f),
                        end = Offset(size.width * 0.62f, size.height * 0.45f)
                    ),
                    size = Size(size.width, size.height * 0.48f)
                )
            }
        }
    }
}

@Composable
private fun SlotOutcomeBanner(outcome: SlotOutcome) {
    val (bg, border, titleColor, title) = when (outcome) {
        is SlotOutcome.Nothing -> Quad(
            Color(0xFFF0F5F2),
            Color(0xFFC2D4C8),
            InkCharcoal,
            "Splash! No Prize"
        )
        is SlotOutcome.GoldStars -> Quad(
            Color(0xFFFFF3D1),
            FrogGold,
            SunnyAmberOnSoft,
            if (outcome.isJackpot) "MEGA GOLD JACKPOT! +${outcome.amount} ★" else "Gold Win! +${outcome.amount} ★"
        )
        is SlotOutcome.Key -> Quad(
            Color(0xFFDDF4FC),
            SkyCerulean,
            SkyCeruleanOnSoft,
            "Pond Key Found! +1 Key"
        )
        is SlotOutcome.Stamp -> Quad(
            Color(outcome.stamp.rarity.badgeBgHex),
            Color(outcome.stamp.rarity.borderHex),
            Color(outcome.stamp.rarity.badgeTextHex),
            "${outcome.stamp.rarity.label.uppercase()} FROG STAMP!"
        )
    }

    val subtitle = when (outcome) {
        is SlotOutcome.Nothing -> outcome.funnyMessage
        is SlotOutcome.GoldStars -> "Added straight to your Star Vault!"
        is SlotOutcome.Key -> "Use keys to unlock Sunken Treasure Chests!"
        is SlotOutcome.Stamp -> "You won ${outcome.stamp.name}! Tap below to press it into your Stamp Book!"
    }

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = bg,
        border = BorderStroke(1.8.dp, border),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("slot_outcome_banner")
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.ExtraBold,
                color = titleColor,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(3.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = InkMuted,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun SlotSymbolGlyph(symbol: SlotSymbol, size: androidx.compose.ui.unit.Dp) {
    when (symbol) {
        SlotSymbol.STAR -> GoldStarTreasureEmblem(size = size)
        SlotSymbol.KEY -> OrnatePondKeyEmblem(size = size)
        SlotSymbol.STAMP -> FrogStampSealEmblem(size = size)
        SlotSymbol.SPLASH -> WaterSplashEmblem(size = size)
    }
}

private data class Quad<A, B, C, D>(val a: A, val b: B, val c: C, val d: D)
