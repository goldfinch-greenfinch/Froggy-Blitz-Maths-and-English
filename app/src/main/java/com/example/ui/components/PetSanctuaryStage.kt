package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import android.os.SystemClock
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import com.example.domain.gamification.CritterMotion
import com.example.domain.gamification.PetCareAction
import com.example.domain.gamification.PetCareEngine
import com.example.domain.gamification.PetCareInteraction
import com.example.domain.gamification.PetCareMode
import com.example.domain.gamification.PetTreatInfo
import com.example.domain.gamification.PetWashProgress
import com.example.domain.gamification.PondBiome
import com.example.domain.gamification.PondCritter
import com.example.domain.gamification.WashTool
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin
import kotlin.random.Random

data class PetStageEffectEvent(
    val id: Long,
    val action: PetCareAction,
    val reactionText: String,
    val treat: PetTreatInfo? = null
)

private enum class StageParticleKind {
    HEART,
    BUBBLE,
    WATER_SPLASH
}

private data class StageParticle(
    val kind: StageParticleKind,
    val x: Float,
    val y: Float,
    val vx: Float,
    val vy: Float,
    val sizePx: Float,
    val color: Color,
    val ageSec: Float = 0f,
    val maxAgeSec: Float = 1.0f,
    val phaseSeed: Float = 0f
)

/**
 * Interactive close-up pond habitat for a single pet supporting three hands-on tactile modes:
 * - [PetCareMode.PET]: Rub fingers directly on the pet to cuddle it and spawn floating love hearts.
 * - [PetCareMode.FEED]: Drag the selected food treat from its dish to the pet so it eagerly chomps it.
 * - [PetCareMode.WASH]: Move both a soapy bath sponge (builds fluffy foam suds) and a flexible
 *   shower hose (sprays water jets to rinse suds off until sparkling clean).
 */
@Composable
fun PetSanctuaryStage(
    critter: PondCritter,
    biome: PondBiome,
    cleanliness: Int,
    careMode: PetCareMode,
    selectedTreat: PetTreatInfo,
    effectEvent: PetStageEffectEvent?,
    onFeedCompleted: () -> Unit,
    onPetRubCompleted: () -> Unit,
    onWashCompleted: () -> Unit,
    onScrubSound: () -> Unit = {},
    onShowerSpraySound: () -> Unit = {},
    onHeartPopSound: () -> Unit = {},
    onStageInteractionChanged: (Boolean) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val defaultTreat = remember(critter.id) { PetCareEngine.treatFor(critter.id) }
    val activeTreat = effectEvent?.treat ?: selectedTreat.ifDefault(defaultTreat)
    val density = LocalDensity.current
    val scope = rememberCoroutineScope()
    val haptics = rememberFroggyHaptics()

    val latestCareMode by rememberUpdatedState(careMode)
    val latestOnFeedCompleted by rememberUpdatedState(onFeedCompleted)
    val latestOnPetRubCompleted by rememberUpdatedState(onPetRubCompleted)
    val latestOnWashCompleted by rememberUpdatedState(onWashCompleted)
    val latestOnScrubSound by rememberUpdatedState(onScrubSound)
    val latestOnShowerSpraySound by rememberUpdatedState(onShowerSpraySound)
    val latestOnHeartPopSound by rememberUpdatedState(onHeartPopSound)
    val latestOnInteractionChanged by rememberUpdatedState(onStageInteractionChanged)

    val infinite = rememberInfiniteTransition(label = "sanctuary_pet_idle")
    val idlePhaseState = infinite.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(tween(4600, easing = LinearEasing), RepeatMode.Restart),
        label = "sanctuary_phase"
    )
    val wingFlutterState = infinite.animateFloat(
        initialValue = -1f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(220, easing = LinearEasing), RepeatMode.Reverse),
        label = "sanctuary_flutter"
    )
    val wanderPhaseState = infinite.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(tween(6800, easing = LinearEasing), RepeatMode.Restart),
        label = "sanctuary_wander"
    )

    // Choreographed celebration animatables (when a feed, cuddle, or wash finishes)
    val petOffsetX = remember { Animatable(0f) }
    val petOffsetY = remember { Animatable(0f) }
    val petScaleX = remember { Animatable(1f) }
    val petScaleY = remember { Animatable(1f) }
    val petRotation = remember { Animatable(0f) }
    val effectProgress = remember { Animatable(1f) }
    val foodRespawnScale = remember { Animatable(1f) }

    // Live interactive stage state
    var stageSize by remember { mutableStateOf(IntSize.Zero) }
    var currentPetCenter by remember { mutableStateOf(Offset.Zero) }

    // Pet-rubbing state
    var petRubProgress by remember(critter.id) { mutableFloatStateOf(0f) }
    var isRubbingPet by remember(critter.id) { mutableStateOf(false) }
    var lastHeartSoundMs by remember { mutableLongStateOf(0L) }

    // Drag-to-feed state
    var isDraggingFood by remember(critter.id) { mutableStateOf(false) }
    var draggedFoodPos by remember(critter.id) { mutableStateOf(Offset.Zero) }
    var foodEagerness by remember(critter.id) { mutableFloatStateOf(0f) }
    var foodRespawning by remember(critter.id) { mutableStateOf(false) }

    // Two-tool bath state (sponge + flexible shower hose)
    var washProgress by remember(critter.id) { mutableStateOf(PetWashProgress()) }
    var activeWashTool by remember(critter.id) { mutableStateOf<WashTool?>(null) }
    var spongeDragPos by remember(critter.id) { mutableStateOf<Offset?>(null) }
    var showerDragPos by remember(critter.id) { mutableStateOf<Offset?>(null) }
    var spongeTiltDeg by remember(critter.id) { mutableFloatStateOf(0f) }
    var isScrubbingPet by remember(critter.id) { mutableStateOf(false) }
    var isShowerHittingPet by remember(critter.id) { mutableStateOf(false) }
    var lastScrubSoundMs by remember { mutableLongStateOf(0L) }
    var lastShowerSoundMs by remember { mutableLongStateOf(0L) }

    // Plain mutable particle list + single draw-phase tick avoids per-particle snapshot churn (#29)
    val particles = remember(critter.id) { ArrayList<StageParticle>(48) }
    var particleTick by remember(critter.id) { mutableIntStateOf(0) }
    var hasActiveParticles by remember(critter.id) { mutableStateOf(false) }

    fun spawnHeart(pos: Offset, extraPop: Boolean = false) {
        val px = with(density) { 1.dp.toPx() }
        val colors = listOf(Color(0xFFFF4D8D), Color(0xFFFF75A0), Color(0xFFFB7185), Color(0xFFF43F5E))
        particles.add(
            StageParticle(
                kind = StageParticleKind.HEART,
                x = pos.x + Random.nextFloat() * 18f * px - 9f * px,
                y = pos.y + Random.nextFloat() * 10f * px - 5f * px,
                vx = (Random.nextFloat() - 0.5f) * 28f * px,
                vy = -(52f + Random.nextFloat() * (if (extraPop) 46f else 28f)) * px,
                sizePx = (if (extraPop) 11.5f + Random.nextFloat() * 5f else 9.5f + Random.nextFloat() * 4.5f) * px,
                color = colors[Random.nextInt(colors.size)],
                maxAgeSec = if (extraPop) 1.25f else 1.05f,
                phaseSeed = Random.nextFloat() * 6.28f
            )
        )
        if (particles.size > 46) particles.removeAt(0)
        hasActiveParticles = true
    }

    fun spawnSoapBubble(pos: Offset) {
        val px = with(density) { 1.dp.toPx() }
        particles.add(
            StageParticle(
                kind = StageParticleKind.BUBBLE,
                x = pos.x + (Random.nextFloat() - 0.5f) * 24f * px,
                y = pos.y + (Random.nextFloat() - 0.5f) * 18f * px,
                vx = (Random.nextFloat() - 0.5f) * 24f * px,
                vy = -(36f + Random.nextFloat() * 34f) * px,
                sizePx = (5.5f + Random.nextFloat() * 6.5f) * px,
                color = Color(0xFF90E0EF),
                maxAgeSec = 1.15f,
                phaseSeed = Random.nextFloat() * 6.28f
            )
        )
        if (particles.size > 46) particles.removeAt(0)
        hasActiveParticles = true
    }

    fun spawnWaterSplash(petPos: Offset) {
        val px = with(density) { 1.dp.toPx() }
        val ang = -PI.toFloat() * (0.15f + Random.nextFloat() * 0.70f)
        val spd = (46f + Random.nextFloat() * 54f) * px
        particles.add(
            StageParticle(
                kind = StageParticleKind.WATER_SPLASH,
                x = petPos.x + (Random.nextFloat() - 0.5f) * 34f * px,
                y = petPos.y + (Random.nextFloat() - 0.5f) * 24f * px,
                vx = cos(ang) * spd,
                vy = sin(ang) * spd,
                sizePx = (3.2f + Random.nextFloat() * 2.4f) * px,
                color = if (Random.nextBoolean()) Color(0xFF38BDF8) else Color.White,
                maxAgeSec = 0.55f,
                phaseSeed = Random.nextFloat() * 6.28f
            )
        )
        if (particles.size > 46) particles.removeAt(0)
        hasActiveParticles = true
    }

    // Clear active drag tools cleanly when switching modes
    LaunchedEffect(careMode) {
        isDraggingFood = false
        foodEagerness = 0f
        isRubbingPet = false
        activeWashTool = null
        spongeDragPos = null
        showerDragPos = null
        isScrubbingPet = false
        isShowerHittingPet = false
        spongeTiltDeg = 0f
    }

    // 60fps simulation loop for live particles AND continuous shower-hose spraying/rinsing
    LaunchedEffect(hasActiveParticles, activeWashTool == WashTool.SHOWER_HOSE) {
        if (!hasActiveParticles && activeWashTool != WashTool.SHOWER_HOSE) return@LaunchedEffect
        var lastNanos = 0L
        var splashAccumSec = 0f
        val petRadiusPx = with(density) { 46.dp.toPx() }
        val sprayLenPx = with(density) { 112.dp.toPx() }

        while (particles.isNotEmpty() || activeWashTool == WashTool.SHOWER_HOSE) {
            withFrameNanos { frameNanos ->
                val dt = if (lastNanos == 0L) 0.016f
                else ((frameNanos - lastNanos) / 1_000_000_000f).coerceIn(0.001f, 0.05f)
                lastNanos = frameNanos

                // Advance live particles
                var idx = particles.size - 1
                while (idx >= 0) {
                    val pt = particles[idx]
                    val nextAge = pt.ageSec + dt
                    if (nextAge >= pt.maxAgeSec) {
                        particles.removeAt(idx)
                    } else {
                        val sway = when (pt.kind) {
                            StageParticleKind.HEART -> sin(nextAge * 6.5f + pt.phaseSeed) * 24f
                            StageParticleKind.BUBBLE -> sin(nextAge * 5.0f + pt.phaseSeed) * 18f
                            StageParticleKind.WATER_SPLASH -> 0f
                        }
                        val gravity = if (pt.kind == StageParticleKind.WATER_SPLASH) 240f else 0f
                        particles[idx] = pt.copy(
                            x = pt.x + (pt.vx + sway) * dt,
                            y = pt.y + pt.vy * dt,
                            vy = pt.vy + gravity * dt,
                            ageSec = nextAge
                        )
                    }
                    idx--
                }
                hasActiveParticles = particles.isNotEmpty()
                particleTick++

                // Live shower hose water stream hit detection & rinsing
                val headPos = showerDragPos
                if (activeWashTool == WashTool.SHOWER_HOSE && headPos != null && currentPetCenter != Offset.Zero) {
                    val sprayDir = computeShowerSprayDirection(headPos, currentPetCenter)
                    val hitting = PetCareInteraction.isShowerSprayHittingPet(
                        nozzleX = headPos.x,
                        nozzleY = headPos.y,
                        sprayDirX = sprayDir.x,
                        sprayDirY = sprayDir.y,
                        sprayLengthPx = sprayLenPx,
                        petCenterX = currentPetCenter.x,
                        petCenterY = currentPetCenter.y,
                        petRadiusPx = petRadiusPx
                    )
                    isShowerHittingPet = hitting
                    if (hitting) {
                        val nextWash = PetCareInteraction.applyShowerRinse(washProgress, dt)
                        washProgress = nextWash

                        splashAccumSec += dt
                        if (splashAccumSec >= 0.065f) {
                            splashAccumSec = 0f
                            spawnWaterSplash(currentPetCenter)
                            if (nextWash.sudsAmount > 0.08f) {
                                spawnSoapBubble(currentPetCenter)
                            }
                        }

                        val nowMs = SystemClock.elapsedRealtime()
                        if (nowMs - lastShowerSoundMs >= 340L) {
                            lastShowerSoundMs = nowMs
                            haptics.tap()
                            latestOnShowerSpraySound()
                        }

                        if (nextWash.isBathComplete) {
                            haptics.rewardSlam()
                            washProgress = PetWashProgress()
                            activeWashTool = null
                            showerDragPos = null
                            isShowerHittingPet = false
                            latestOnInteractionChanged(false)
                            latestOnWashCompleted()
                        }
                    }
                } else {
                    isShowerHittingPet = false
                }
            }
        }
    }

    // Play joyful celebration choreography whenever a care action completes
    LaunchedEffect(effectEvent?.id) {
        if (effectEvent == null) return@LaunchedEffect
        effectProgress.snapTo(0f)
        petOffsetX.snapTo(0f)
        petOffsetY.snapTo(0f)
        petScaleX.snapTo(1f)
        petScaleY.snapTo(1f)
        petRotation.snapTo(0f)

        when (effectEvent.action) {
            PetCareAction.FEED -> {
                // Crunchy catch & 3 happy chomps right where the food reached the pet!
                launch { effectProgress.animateTo(1f, tween(1050, easing = FastOutSlowInEasing)) }
                launch {
                    petOffsetY.animateTo(-14f, tween(130, easing = FastOutSlowInEasing))
                    petOffsetY.animateTo(3f, tween(110))
                    repeat(3) {
                        petOffsetY.animateTo(-5f, tween(75))
                        petOffsetY.animateTo(3f, tween(85))
                    }
                    petOffsetY.animateTo(0f, spring(dampingRatio = 0.65f, stiffness = 420f))
                }
                launch {
                    petScaleX.animateTo(0.90f, tween(130))
                    petScaleX.animateTo(1.08f, tween(100))
                    repeat(3) {
                        petScaleX.animateTo(1.20f, tween(75))
                        petScaleX.animateTo(0.92f, tween(85))
                    }
                    petScaleX.animateTo(1.08f, tween(120))
                    petScaleX.animateTo(1f, spring(dampingRatio = 0.6f, stiffness = 360f))
                }
                launch {
                    petScaleY.animateTo(1.14f, tween(130))
                    petScaleY.animateTo(0.93f, tween(100))
                    repeat(3) {
                        petScaleY.animateTo(0.82f, tween(75))
                        petScaleY.animateTo(1.10f, tween(85))
                    }
                    petScaleY.animateTo(1.05f, tween(120))
                    petScaleY.animateTo(1f, spring(dampingRatio = 0.6f, stiffness = 360f))
                }
                launch {
                    petRotation.animateTo(10f, tween(130))
                    repeat(3) {
                        petRotation.animateTo(-7f, tween(75))
                        petRotation.animateTo(7f, tween(85))
                    }
                    petRotation.animateTo(0f, spring(dampingRatio = 0.65f, stiffness = 400f))
                }
            }

            PetCareAction.PET -> {
                launch { effectProgress.animateTo(1f, tween(1150, easing = FastOutSlowInEasing)) }
                launch {
                    petOffsetY.animateTo(8f, tween(220, easing = FastOutSlowInEasing))
                    petOffsetY.animateTo(5f, tween(240))
                    petOffsetY.animateTo(-9f, tween(260, easing = FastOutSlowInEasing))
                    petOffsetY.animateTo(0f, spring(dampingRatio = 0.72f, stiffness = 300f))
                }
                launch {
                    petScaleX.animateTo(1.18f, tween(230, easing = FastOutSlowInEasing))
                    petScaleX.animateTo(1.10f, tween(250))
                    petScaleX.animateTo(0.96f, tween(240))
                    petScaleX.animateTo(1f, spring(dampingRatio = 0.7f, stiffness = 320f))
                }
                launch {
                    petScaleY.animateTo(0.82f, tween(230, easing = FastOutSlowInEasing))
                    petScaleY.animateTo(0.90f, tween(250))
                    petScaleY.animateTo(1.08f, tween(240))
                    petScaleY.animateTo(1f, spring(dampingRatio = 0.7f, stiffness = 320f))
                }
                launch {
                    petRotation.animateTo(14f, tween(220, easing = FastOutSlowInEasing))
                    petRotation.animateTo(-14f, tween(260, easing = FastOutSlowInEasing))
                    petRotation.animateTo(10f, tween(230, easing = FastOutSlowInEasing))
                    petRotation.animateTo(-6f, tween(190, easing = FastOutSlowInEasing))
                    petRotation.animateTo(0f, spring(dampingRatio = 0.72f, stiffness = 320f))
                }
                launch {
                    petOffsetX.animateTo(7f, tween(220))
                    petOffsetX.animateTo(-7f, tween(260))
                    petOffsetX.animateTo(4f, tween(230))
                    petOffsetX.animateTo(0f, spring(dampingRatio = 0.7f, stiffness = 340f))
                }
            }

            PetCareAction.CLEAN -> {
                // Joyful 360° bubbly spin -> rapid wet-pet shake-off -> sparkling stretch!
                launch { effectProgress.animateTo(1f, tween(1260, easing = FastOutSlowInEasing)) }
                launch {
                    petOffsetY.animateTo(3f, tween(150))
                    petOffsetY.animateTo(-18f, tween(240, easing = FastOutSlowInEasing))
                    petOffsetY.animateTo(2f, tween(180))
                    petOffsetY.animateTo(0f, spring(dampingRatio = 0.65f, stiffness = 420f))
                }
                launch {
                    delay(340L)
                    repeat(4) {
                        petOffsetX.animateTo(-6f, tween(45))
                        petOffsetX.animateTo(6f, tween(45))
                    }
                    petOffsetX.animateTo(0f, tween(100))
                }
                launch {
                    petRotation.animateTo(360f, tween(390, easing = FastOutSlowInEasing))
                    petRotation.snapTo(0f)
                    repeat(4) {
                        petRotation.animateTo(-12f, tween(45))
                        petRotation.animateTo(12f, tween(45))
                    }
                    petRotation.animateTo(0f, spring(dampingRatio = 0.62f, stiffness = 420f))
                }
                launch {
                    petScaleX.animateTo(0.90f, tween(220))
                    petScaleX.animateTo(1.08f, tween(180))
                    repeat(3) {
                        petScaleX.animateTo(1.11f, tween(55))
                        petScaleX.animateTo(0.92f, tween(55))
                    }
                    petScaleX.animateTo(0.94f, tween(110))
                    petScaleX.animateTo(1f, spring(dampingRatio = 0.65f, stiffness = 360f))
                }
                launch {
                    petScaleY.animateTo(1.10f, tween(220))
                    petScaleY.animateTo(0.93f, tween(180))
                    repeat(3) {
                        petScaleY.animateTo(0.91f, tween(55))
                        petScaleY.animateTo(1.07f, tween(55))
                    }
                    petScaleY.animateTo(1.13f, tween(110))
                    petScaleY.animateTo(1f, spring(dampingRatio = 0.65f, stiffness = 360f))
                }
            }
        }
    }

    val rarityColor = Color(critter.rarity.borderHex)
    val accentColor = Color(biome.accentHex)

    Surface(
        shape = RoundedCornerShape(30.dp),
        color = if (biome.isDarkBackdrop) Color(0xFF0E2534) else Color(0xFFF6FDF8),
        border = BorderStroke(2.2.dp, rarityColor.copy(alpha = 0.68f)),
        shadowElevation = 6.dp,
        modifier = modifier
            .fillMaxWidth()
            .height(276.dp)
            .clip(RoundedCornerShape(30.dp))
            .testTag("pet_sanctuary_stage")
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .onSizeChanged { stageSize = it }
                    .pointerInput(critter.id) {
                        val pxPerDp = density.density
                        awaitEachGesture {
                            val down = awaitFirstDown(requireUnconsumed = false)
                            down.consume()
                            latestOnInteractionChanged(true)

                            val w = size.width.toFloat().coerceAtLeast(1f)
                            val h = size.height.toFloat().coerceAtLeast(1f)
                            val foodDock = Offset(w * 0.21f, h * 0.79f)
                            val spongeDock = Offset(w * 0.16f, h * 0.77f)
                            val showerDock = Offset(w * 0.82f, h * 0.30f)
                            val petHitRadius = 64f * pxPerDp
                            val eatRadius = 56f * pxPerDp
                            val awarenessRadius = 135f * pxPerDp

                            try {
                                when (latestCareMode) {
                                    PetCareMode.PET -> {
                                        var lastPos = down.position
                                        var heartSpawnAccumDp = 0f
                                        var totalTravelDp = 0f

                                        val startNearPet = PetCareInteraction.isPointNearPet(
                                            down.position.x, down.position.y,
                                            currentPetCenter.x, currentPetCenter.y,
                                            petHitRadius
                                        )
                                        if (startNearPet) {
                                            isRubbingPet = true
                                            spawnHeart(down.position)
                                        }

                                        while (true) {
                                            val event = awaitPointerEvent()
                                            val change = event.changes.firstOrNull { it.id == down.id }
                                                ?: event.changes.firstOrNull()
                                                ?: break
                                            if (!change.pressed) {
                                                change.consume()
                                                break
                                            }
                                            change.consume()
                                            val pos = change.position
                                            val deltaPx = hypot(pos.x - lastPos.x, pos.y - lastPos.y)
                                            val deltaDp = deltaPx / pxPerDp
                                            totalTravelDp += deltaDp
                                            lastPos = pos

                                            val overPet = PetCareInteraction.isPointNearPet(
                                                pos.x, pos.y,
                                                currentPetCenter.x, currentPetCenter.y,
                                                petHitRadius
                                            )
                                            isRubbingPet = overPet
                                            if (overPet && deltaDp > 0.5f) {
                                                heartSpawnAccumDp += deltaDp
                                                if (heartSpawnAccumDp >= 16f) {
                                                    heartSpawnAccumDp = 0f
                                                    spawnHeart(pos)
                                                    val nowMs = SystemClock.elapsedRealtime()
                                                    if (nowMs - lastHeartSoundMs >= 340L) {
                                                        lastHeartSoundMs = nowMs
                                                        haptics.tap()
                                                        latestOnHeartPopSound()
                                                    }
                                                }
                                                val (nextProgress, completed) = PetCareInteraction.advancePetRub(
                                                    petRubProgress,
                                                    deltaDp
                                                )
                                                petRubProgress = nextProgress
                                                if (completed) {
                                                    haptics.success()
                                                    repeat(6) { spawnHeart(currentPetCenter, extraPop = true) }
                                                    latestOnPetRubCompleted()
                                                }
                                            }
                                        }

                                        // Quick tap directly on pet still feels rewarding & spawns love hearts!
                                        if (totalTravelDp < 10f && startNearPet) {
                                            repeat(3) { spawnHeart(down.position, extraPop = true) }
                                            val (nextProgress, completed) = PetCareInteraction.advancePetRub(
                                                petRubProgress,
                                                PetCareInteraction.PET_RUB_TARGET_DP * 0.40f
                                            )
                                            petRubProgress = nextProgress
                                            if (completed) {
                                                repeat(5) { spawnHeart(currentPetCenter, extraPop = true) }
                                                latestOnPetRubCompleted()
                                            } else {
                                                latestOnHeartPopSound()
                                            }
                                        }
                                        isRubbingPet = false
                                    }

                                    PetCareMode.FEED -> {
                                        if (!foodRespawning) {
                                            val distToDish = hypot(
                                                down.position.x - foodDock.x,
                                                down.position.y - foodDock.y
                                            )
                                            // Generous grab radius around food dish (or anywhere on lower-left half)
                                            if (distToDish <= 88f * pxPerDp || down.position.y >= h * 0.56f) {
                                                isDraggingFood = true
                                                draggedFoodPos = Offset(
                                                    down.position.x.coerceIn(22f * pxPerDp, w - 22f * pxPerDp),
                                                    (down.position.y - 14f * pxPerDp).coerceIn(22f * pxPerDp, h - 22f * pxPerDp)
                                                )
                                                foodEagerness = PetCareInteraction.foodEagerness(
                                                    draggedFoodPos.x, draggedFoodPos.y,
                                                    currentPetCenter.x, currentPetCenter.y,
                                                    eatRadius, awarenessRadius
                                                )

                                                var eaten = false
                                                while (true) {
                                                    val event = awaitPointerEvent()
                                                    val change = event.changes.firstOrNull { it.id == down.id }
                                                        ?: event.changes.firstOrNull()
                                                        ?: break
                                                    if (!change.pressed) {
                                                        change.consume()
                                                        break
                                                    }
                                                    change.consume()
                                                    if (!eaten) {
                                                        val fx = change.position.x.coerceIn(22f * pxPerDp, w - 22f * pxPerDp)
                                                        val fy = (change.position.y - 16f * pxPerDp).coerceIn(22f * pxPerDp, h - 22f * pxPerDp)
                                                        draggedFoodPos = Offset(fx, fy)
                                                        foodEagerness = PetCareInteraction.foodEagerness(
                                                            fx, fy,
                                                            currentPetCenter.x, currentPetCenter.y,
                                                            eatRadius, awarenessRadius
                                                        )
                                                        if (PetCareInteraction.shouldEatFood(
                                                                fx, fy,
                                                                currentPetCenter.x, currentPetCenter.y,
                                                                eatRadius
                                                            )
                                                        ) {
                                                            eaten = true
                                                            isDraggingFood = false
                                                            foodEagerness = 0f
                                                            foodRespawning = true
                                                            haptics.rewardSlam()
                                                            latestOnFeedCompleted()
                                                            scope.launch {
                                                                foodRespawnScale.snapTo(0f)
                                                                delay(650L)
                                                                foodRespawning = false
                                                                foodRespawnScale.animateTo(
                                                                    1f,
                                                                    spring(dampingRatio = 0.55f, stiffness = 420f)
                                                                )
                                                            }
                                                        }
                                                    }
                                                }
                                                isDraggingFood = false
                                                foodEagerness = 0f
                                            }
                                        }
                                    }

                                    PetCareMode.WASH -> {
                                        val spongeCurrent = spongeDragPos ?: spongeDock
                                        val showerCurrent = showerDragPos ?: showerDock
                                        val distSponge = hypot(
                                            down.position.x - spongeCurrent.x,
                                            down.position.y - spongeCurrent.y
                                        )
                                        val distShower = hypot(
                                            down.position.x - showerCurrent.x,
                                            down.position.y - showerCurrent.y
                                        )
                                        val pickedTool = when {
                                            distSponge <= distShower && distSponge <= 92f * pxPerDp -> WashTool.SPONGE
                                            distShower < distSponge && distShower <= 92f * pxPerDp -> WashTool.SHOWER_HOSE
                                            // If they tap directly on the pet, pick whichever step is most helpful!
                                            washProgress.readyToRinse -> WashTool.SHOWER_HOSE
                                            else -> WashTool.SPONGE
                                        }
                                        activeWashTool = pickedTool
                                        var lastPos = down.position
                                        var bubbleAccumDp = 0f

                                        if (pickedTool == WashTool.SPONGE) {
                                            spongeDragPos = Offset(
                                                down.position.x.coerceIn(26f * pxPerDp, w - 26f * pxPerDp),
                                                down.position.y.coerceIn(24f * pxPerDp, h - 24f * pxPerDp)
                                            )
                                        } else {
                                            showerDragPos = Offset(
                                                down.position.x.coerceIn(26f * pxPerDp, w - 26f * pxPerDp),
                                                down.position.y.coerceIn(24f * pxPerDp, h - 24f * pxPerDp)
                                            )
                                        }

                                        while (true) {
                                            val event = awaitPointerEvent()
                                            val change = event.changes.firstOrNull { it.id == down.id }
                                                ?: event.changes.firstOrNull()
                                                ?: break
                                            if (!change.pressed) {
                                                change.consume()
                                                break
                                            }
                                            change.consume()
                                            if (activeWashTool == null) break

                                            val clampedPos = Offset(
                                                change.position.x.coerceIn(26f * pxPerDp, w - 26f * pxPerDp),
                                                change.position.y.coerceIn(24f * pxPerDp, h - 24f * pxPerDp)
                                            )
                                            val dx = clampedPos.x - lastPos.x
                                            val dy = clampedPos.y - lastPos.y
                                            val deltaDp = hypot(dx, dy) / pxPerDp
                                            lastPos = clampedPos

                                            when (activeWashTool) {
                                                WashTool.SPONGE -> {
                                                    spongeDragPos = clampedPos
                                                    spongeTiltDeg = (dx * 0.7f).coerceIn(-22f, 22f)
                                                    val overPet = PetCareInteraction.isPointNearPet(
                                                        clampedPos.x, clampedPos.y,
                                                        currentPetCenter.x, currentPetCenter.y,
                                                        petHitRadius
                                                    )
                                                    isScrubbingPet = overPet
                                                    if (overPet && deltaDp > 0.5f) {
                                                        washProgress = PetCareInteraction.applySpongeScrub(
                                                            washProgress,
                                                            deltaDp
                                                        )
                                                        bubbleAccumDp += deltaDp
                                                        if (bubbleAccumDp >= 13f) {
                                                            bubbleAccumDp = 0f
                                                            spawnSoapBubble(clampedPos)
                                                            if (Random.nextFloat() < 0.45f) {
                                                                spawnSoapBubble(currentPetCenter)
                                                            }
                                                            val nowMs = SystemClock.elapsedRealtime()
                                                            if (nowMs - lastScrubSoundMs >= 380L) {
                                                                lastScrubSoundMs = nowMs
                                                                haptics.tap()
                                                                latestOnScrubSound()
                                                            }
                                                        }
                                                    }
                                                }

                                                WashTool.SHOWER_HOSE -> {
                                                    showerDragPos = clampedPos
                                                }

                                                null -> Unit
                                            }
                                        }

                                        activeWashTool = null
                                        spongeDragPos = null
                                        showerDragPos = null
                                        isScrubbingPet = false
                                        isShowerHittingPet = false
                                        spongeTiltDeg = 0f
                                    }
                                }
                            } finally {
                                latestOnInteractionChanged(false)
                            }
                        }
                    }
            ) {
                val idlePhase = idlePhaseState.value
                val wingFlutter = wingFlutterState.value
                val wanderPhase = wanderPhaseState.value
                val w = size.width
                val h = size.height

                // Cozy miniature pond sky-to-water backdrop
                drawRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            Color(biome.topBgHex).copy(alpha = 0.92f),
                            Color(biome.midBgHex).copy(alpha = 0.95f),
                            Color(biome.bottomBgHex).copy(alpha = 0.96f)
                        )
                    )
                )

                // Soft glowing sunbeam / moonlight halo behind pet
                val glowCenter = Offset(w * 0.5f, h * 0.45f)
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            Color(critter.accentHex).copy(alpha = 0.30f),
                            rarityColor.copy(alpha = 0.14f),
                            Color.Transparent
                        ),
                        center = glowCenter,
                        radius = h * 0.50f
                    ),
                    radius = h * 0.50f,
                    center = glowCenter
                )

                // Pond water surface band + gentle ripples
                val padCenterY = h * 0.77f
                drawOval(
                    color = accentColor.copy(alpha = if (biome.isDarkBackdrop) 0.24f else 0.16f),
                    topLeft = Offset(w * 0.06f, h * 0.64f),
                    size = Size(w * 0.88f, h * 0.28f)
                )
                val rippleGrow = 1f + 0.05f * sin(idlePhase)
                val mainPadRx = (w * 0.30f).coerceIn(82.dp.toPx(), 112.dp.toPx())
                val mainPadRy = mainPadRx * 0.33f
                drawOval(
                    color = accentColor.copy(alpha = 0.28f),
                    topLeft = Offset(
                        w * 0.5f - mainPadRx * 1.18f * rippleGrow,
                        padCenterY - mainPadRy * 1.24f * rippleGrow
                    ),
                    size = Size(mainPadRx * 2.36f * rippleGrow, mainPadRy * 2.48f * rippleGrow),
                    style = Stroke(1.8.dp.toPx())
                )

                // Distant accent lily pads for pond depth
                val padTopColor = if (biome.isDarkBackdrop) Color(0xFF34D399) else Color(0xFF52E06B)
                val padBottomColor = if (biome.isDarkBackdrop) Color(0xFF0F766E) else Color(0xFF1EA84B)
                val padRimColor = if (biome.isDarkBackdrop) Color(0xFF0B4F4A) else Color(0xFF147A38)
                drawFloatingLilyPad(
                    center = Offset(w * 0.16f, h * 0.71f),
                    radiusX = 32.dp.toPx(),
                    radiusY = 11.dp.toPx(),
                    notchAngleDeg = 155f,
                    topColor = padTopColor.copy(alpha = 0.72f),
                    bottomColor = padBottomColor.copy(alpha = 0.72f),
                    rimColor = padRimColor.copy(alpha = 0.72f),
                    shadowAlpha = 0.14f
                )
                drawFloatingLilyPad(
                    center = Offset(w * 0.85f, h * 0.72f),
                    radiusX = 28.dp.toPx(),
                    radiusY = 10.dp.toPx(),
                    notchAngleDeg = -25f,
                    topColor = padTopColor.copy(alpha = 0.68f),
                    bottomColor = padBottomColor.copy(alpha = 0.68f),
                    rimColor = padRimColor.copy(alpha = 0.68f),
                    shadowAlpha = 0.14f
                )

                // Hero flat horizontal lily pad resting on the sanctuary pond
                drawFloatingLilyPad(
                    center = Offset(w * 0.5f, padCenterY),
                    radiusX = mainPadRx,
                    radiusY = mainPadRy,
                    notchAngleDeg = 18f,
                    topColor = padTopColor,
                    bottomColor = padBottomColor,
                    rimColor = padRimColor
                )
                drawMiniLotusBloom(
                    center = Offset(w * 0.5f + mainPadRx * 0.68f, padCenterY - mainPadRy * 0.48f),
                    radius = 10.dp.toPx(),
                    petalColor = Color(0xFFFF85A2).copy(alpha = 0.92f),
                    coreColor = Color(0xFFFFE66D)
                )

                // Pet gentle wandering — slows/centers calmly when actively being petted, fed, or washed!
                val p = effectProgress.value
                val interactingWithPet = isRubbingPet || isDraggingFood || activeWashTool != null
                val wanderDamp = when {
                    interactingWithPet -> 0.12f
                    effectEvent != null && p < 0.95f -> 0.30f
                    else -> 1f
                }
                val wanderX = sin(wanderPhase) * 24.dp.toPx() * wanderDamp
                val baseY = when (critter.motion) {
                    CritterMotion.HOVER -> h * 0.47f + sin(idlePhase * 1.5f) * 7.dp.toPx()
                    CritterMotion.SWIM -> h * 0.56f + cos(idlePhase * 1.4f) * 4.5.dp.toPx()
                    CritterMotion.PERCH -> h * 0.58f - abs(sin(idlePhase * 1.2f)) * 3.5.dp.toPx()
                }

                // Live tactile micro-reactions while finger/tools are interacting!
                val rubWiggleX = if (isRubbingPet) sin(idlePhase * 7f) * 4.dp.toPx() else 0f
                val scrubWiggleX = if (isScrubbingPet) sin(idlePhase * 13f) * 4.5.dp.toPx() else 0f
                val showerBobY = if (isShowerHittingPet) sin(idlePhase * 10f) * 3.5.dp.toPx() else 0f
                val feedLeanX = if (isDraggingFood && foodEagerness > 0.05f) {
                    ((draggedFoodPos.x - w * 0.5f).coerceIn(-60f, 60f)) * 0.18f * foodEagerness
                } else 0f
                val feedLeanY = if (isDraggingFood && foodEagerness > 0.05f) {
                    -6.dp.toPx() * foodEagerness
                } else 0f

                val actionDx = petOffsetX.value.dp.toPx() + rubWiggleX + scrubWiggleX + feedLeanX
                val actionDy = petOffsetY.value.dp.toPx() + showerBobY + feedLeanY
                val petCenter = Offset(w * 0.5f + wanderX + actionDx, baseY + actionDy)
                currentPetCenter = petCenter
                val petScale = 46.dp.toPx()

                val facingRight = when {
                    isDraggingFood -> draggedFoodPos.x >= petCenter.x
                    else -> cos(wanderPhase) >= -0.05f
                }

                // Warm rosy cuddle aura while rubbing or celebrating PET
                val showCuddleAura = isRubbingPet || (effectEvent?.action == PetCareAction.PET && p < 0.98f)
                if (showCuddleAura) {
                    val auraAlpha = if (isRubbingPet) 0.40f
                    else sin(p * PI).toFloat().coerceIn(0f, 1f) * 0.44f
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                Color(0xFFFF85A2).copy(alpha = auraAlpha),
                                Color(0xFFFFD166).copy(alpha = auraAlpha * 0.45f),
                                Color.Transparent
                            ),
                            center = petCenter,
                            radius = petScale * 2.15f
                        ),
                        radius = petScale * 2.15f,
                        center = petCenter
                    )
                }

                // Subtle yum target shimmer ring when dragging food close to pet!
                if (isDraggingFood && foodEagerness > 0.15f) {
                    drawCircle(
                        color = Color(0xFFFFD166).copy(alpha = 0.22f + foodEagerness * 0.36f),
                        radius = petScale * (1.28f - foodEagerness * 0.14f),
                        center = petCenter,
                        style = Stroke(width = 2.6.dp.toPx())
                    )
                }

                // Soft shadow grounded directly on the flat lily pad surface
                val liftFactor = ((-petOffsetY.value) / 24f).coerceIn(-0.15f, 1f)
                val shadowScale = (1f - liftFactor * 0.28f).coerceIn(0.58f, 1.12f)
                drawOval(
                    color = Color(0xFF0A4726).copy(alpha = 0.22f),
                    topLeft = Offset(
                        petCenter.x - petScale * 0.72f * shadowScale,
                        padCenterY - 4.dp.toPx()
                    ),
                    size = Size(petScale * 1.44f * shadowScale, 11.dp.toPx() * shadowScale)
                )

                // Compute live squash/stretch & tilt combining celebration + active touch
                val liveScaleX = petScaleX.value * when {
                    isRubbingPet -> 1.07f + 0.04f * sin(idlePhase * 8f)
                    isDraggingFood && foodEagerness > 0.2f -> 1f - 0.06f * foodEagerness
                    else -> 1f
                }
                val liveScaleY = petScaleY.value * when {
                    isRubbingPet -> 0.93f - 0.03f * sin(idlePhase * 8f)
                    isDraggingFood && foodEagerness > 0.2f -> 1f + 0.09f * foodEagerness
                    else -> 1f
                }
                val liveRotation = petRotation.value + when {
                    isRubbingPet -> sin(idlePhase * 6f) * 7f
                    isScrubbingPet -> sin(idlePhase * 12f) * 6f
                    isShowerHittingPet -> sin(idlePhase * 9f) * 5f
                    else -> 0f
                }

                // Draw the star pet!
                val flipX = if (facingRight) liveScaleX else -liveScaleX
                rotate(degrees = liveRotation, pivot = petCenter) {
                    scale(scaleX = flipX, scaleY = liveScaleY, pivot = petCenter) {
                        drawCritterSprite(
                            critter = critter,
                            center = petCenter,
                            scalePx = petScale,
                            phase = idlePhase,
                            wingFlutter = wingFlutter
                        )
                    }
                }

                // Rosy happy cheeks while rubbing pet!
                if (isRubbingPet) {
                    drawCircle(
                        color = Color(0xFFFF5D8F).copy(alpha = 0.56f),
                        radius = 7.5.dp.toPx(),
                        center = Offset(petCenter.x - 18.dp.toPx(), petCenter.y + 5.dp.toPx())
                    )
                    drawCircle(
                        color = Color(0xFFFF5D8F).copy(alpha = 0.56f),
                        radius = 7.5.dp.toPx(),
                        center = Offset(petCenter.x + 18.dp.toPx(), petCenter.y + 5.dp.toPx())
                    )
                }

                // Playful pond-mud speckles when cleanliness is low (visibly fades as you scrub & rinse!)
                val mudAlpha = PetCareInteraction.effectiveMudAlpha(cleanliness, washProgress)
                if (mudAlpha > 0.02f) {
                    val spots = listOf(
                        Offset(-20f, 8f) to 5.5f,
                        Offset(16f, -6f) to 4.5f,
                        Offset(-6f, -14f) to 3.8f,
                        Offset(24f, 12f) to 5.0f
                    )
                    spots.forEach { (delta, rDp) ->
                        drawCircle(
                            color = Color(0xFF795548).copy(alpha = mudAlpha),
                            radius = rDp.dp.toPx(),
                            center = Offset(petCenter.x + delta.x.dp.toPx(), petCenter.y + delta.y.dp.toPx())
                        )
                    }
                }

                // Clinging fluffy foam suds on the pet during Wash mode!
                if (washProgress.sudsAmount > 0.02f) {
                    drawPetFoamSuds(
                        petCenter = petCenter,
                        petScalePx = petScale,
                        sudsAmount = washProgress.sudsAmount,
                        idlePhase = idlePhase
                    )
                }

                // Sparkling sheen when pet is extra clean!
                if (cleanliness >= 90 && washProgress.sudsAmount < 0.1f) {
                    for (sIdx in 0..3) {
                        val a = idlePhase + sIdx * (PI.toFloat() / 2f)
                        val sx = petCenter.x + cos(a) * (petScale * 1.25f)
                        val sy = petCenter.y + sin(a) * (petScale * 0.85f)
                        val starA = (0.45f + 0.45f * sin(idlePhase * 2f + sIdx)).coerceIn(0f, 1f)
                        drawSparkleStar(Offset(sx, sy), 6.dp.toPx(), Color.White.copy(alpha = starA))
                    }
                }

                // === MODE-SPECIFIC INTERACTIVE TOOLS ===
                when (careMode) {
                    PetCareMode.FEED -> {
                        val dishCenter = Offset(w * 0.21f, h * 0.81f)
                        drawFoodServingDish(
                            dishCenter = dishCenter,
                            petCenter = petCenter,
                            isFoodResting = !isDraggingFood && !foodRespawning,
                            animPhase = idlePhase
                        )
                        if (!foodRespawning) {
                            val bobY = if (!isDraggingFood) sin(idlePhase * 2.6f) * 3.dp.toPx() else 0f
                            val treatPos = if (isDraggingFood) {
                                draggedFoodPos
                            } else {
                                Offset(dishCenter.x, dishCenter.y - 13.dp.toPx() + bobY)
                            }
                            val treatRadius = (if (isDraggingFood) 25.dp.toPx() else 22.dp.toPx()) * foodRespawnScale.value
                            if (treatRadius > 1f) {
                                if (isDraggingFood) {
                                    // Soft glow behind held food
                                    drawCircle(
                                        color = Color(activeTreat.accentHex).copy(alpha = 0.36f),
                                        radius = treatRadius * 1.35f,
                                        center = treatPos
                                    )
                                }
                                rotate(
                                    degrees = if (isDraggingFood) sin(idlePhase * 5f) * 8f else 0f,
                                    pivot = treatPos
                                ) {
                                    drawPetTreat(
                                        treat = activeTreat,
                                        center = treatPos,
                                        radiusPx = treatRadius
                                    )
                                }
                            }
                        }
                    }

                    PetCareMode.WASH -> {
                        val spongeCenter = spongeDragPos ?: Offset(w * 0.16f, h * 0.77f)
                        val showerCenter = showerDragPos ?: Offset(w * 0.82f, h * 0.30f)
                        val wallAnchor = Offset(w - 14.dp.toPx(), 24.dp.toPx())

                        // Draw the resting tool behind the actively grabbed tool
                        if (activeWashTool == WashTool.SHOWER_HOSE) {
                            drawBathSponge(
                                center = spongeCenter,
                                isGrabbed = false,
                                tiltDeg = 0f,
                                pulsePhase = idlePhase,
                                showPulseHint = !washProgress.readyToRinse
                            )
                            drawShowerHoseAndHead(
                                wallAnchor = wallAnchor,
                                headCenter = showerCenter,
                                petCenter = petCenter,
                                isSpraying = true,
                                animPhase = idlePhase,
                                showPulseHint = false
                            )
                        } else {
                            drawShowerHoseAndHead(
                                wallAnchor = wallAnchor,
                                headCenter = showerCenter,
                                petCenter = petCenter,
                                isSpraying = false,
                                animPhase = idlePhase,
                                showPulseHint = washProgress.readyToRinse
                            )
                            drawBathSponge(
                                center = spongeCenter,
                                isGrabbed = activeWashTool == WashTool.SPONGE,
                                tiltDeg = spongeTiltDeg,
                                pulsePhase = idlePhase,
                                showPulseHint = !washProgress.readyToRinse && activeWashTool == null
                            )
                        }
                    }

                    PetCareMode.PET -> {
                        // Subtle floating heart indicator near pet when idle in Pet mode
                        if (!isRubbingPet && particles.isEmpty() && effectEvent == null) {
                            val hintY = petCenter.y - petScale * 1.15f + sin(idlePhase * 2.2f) * 4.dp.toPx()
                            drawLoveHeart(
                                center = Offset(petCenter.x + petScale * 0.82f, hintY),
                                sizePx = 9.dp.toPx(),
                                color = Color(0xFFFF75A0),
                                alpha = 0.55f + 0.30f * sin(idlePhase * 2.2f)
                            )
                        }
                    }
                }

                // === LIVE FLOATING PARTICLES (Love hearts, soap bubbles, shower splashes) ===
                val drawParticleTick = particleTick
                if (drawParticleTick >= 0) {
                    particles.forEach { pt ->
                        val lifeFrac = (pt.ageSec / pt.maxAgeSec).coerceIn(0f, 1f)
                        val popScale = if (lifeFrac < 0.18f) lifeFrac / 0.18f else 1f
                        val alpha = (1f - lifeFrac * lifeFrac).coerceIn(0f, 1f)
                        when (pt.kind) {
                            StageParticleKind.HEART -> drawLoveHeart(
                                center = Offset(pt.x, pt.y),
                                sizePx = pt.sizePx * (0.75f + 0.35f * popScale),
                                color = pt.color,
                                alpha = alpha
                            )
                            StageParticleKind.BUBBLE -> drawSoapBubble(
                                center = Offset(pt.x, pt.y),
                                radiusPx = pt.sizePx * popScale,
                                alpha = alpha
                            )
                            StageParticleKind.WATER_SPLASH -> drawCircle(
                                color = pt.color.copy(alpha = alpha * 0.92f),
                                radius = pt.sizePx * (1f - lifeFrac * 0.35f),
                                center = Offset(pt.x, pt.y)
                            )
                        }
                    }
                }

                // === CELEBRATION BURST OVERLAYS (on Feed chomp, Cuddle boost, Wash finish) ===
                if (effectEvent != null && p < 0.99f) {
                    when (effectEvent.action) {
                        PetCareAction.FEED -> {
                            val a = (1f - p).coerceIn(0f, 1f)
                            val cheekAlpha = sin(p * PI).toFloat().coerceIn(0f, 1f) * 0.58f
                            drawCircle(
                                color = Color(0xFFFF85A2).copy(alpha = cheekAlpha),
                                radius = 7.dp.toPx(),
                                center = Offset(petCenter.x - 16.dp.toPx(), petCenter.y + 4.dp.toPx())
                            )
                            drawCircle(
                                color = Color(0xFFFF85A2).copy(alpha = cheekAlpha),
                                radius = 7.dp.toPx(),
                                center = Offset(petCenter.x + 16.dp.toPx(), petCenter.y + 4.dp.toPx())
                            )
                            for (i in 0 until 12) {
                                val ang = i * (2f * PI.toFloat() / 12f) + 0.22f
                                val dist = (14f + p * 66f).dp.toPx()
                                val gravityDrop = p * p * 28.dp.toPx()
                                val sx = petCenter.x + cos(ang) * dist
                                val sy = petCenter.y + sin(ang) * dist + gravityDrop
                                if (i % 2 == 0) {
                                    val crumbR = (4.2f * a + 1.6f).dp.toPx()
                                    drawCircle(
                                        color = Color(if (i % 4 == 0) activeTreat.primaryHex else activeTreat.accentHex).copy(alpha = a),
                                        radius = crumbR,
                                        center = Offset(sx, sy)
                                    )
                                } else {
                                    drawSparkleStar(
                                        center = Offset(sx, sy - gravityDrop * 0.55f),
                                        radius = (6.8f * a + 2f).dp.toPx(),
                                        color = Color(0xFFFFD166).copy(alpha = a)
                                    )
                                }
                            }
                        }

                        PetCareAction.PET -> {
                            val cheekAlpha = sin(p * PI).toFloat().coerceIn(0f, 1f) * 0.65f
                            drawCircle(
                                color = Color(0xFFFF5D8F).copy(alpha = cheekAlpha),
                                radius = 8.dp.toPx(),
                                center = Offset(petCenter.x - 18.dp.toPx(), petCenter.y + 5.dp.toPx())
                            )
                            drawCircle(
                                color = Color(0xFFFF5D8F).copy(alpha = cheekAlpha),
                                radius = 8.dp.toPx(),
                                center = Offset(petCenter.x + 18.dp.toPx(), petCenter.y + 5.dp.toPx())
                            )
                            val a = (1f - p * 0.85f).coerceIn(0f, 1f)
                            for (i in 0 until 8) {
                                val spreadX = ((i - 3.5f) * 19f).dp.toPx() + sin(p * 6.5f + i) * 7.dp.toPx()
                                val riseY = -(16f + p * 82f + (i % 3) * 12f).dp.toPx()
                                val heartSize = (9.5f + (i % 3) * 3.2f).dp.toPx() * (0.72f + 0.28f * sin(p * PI).toFloat())
                                drawLoveHeart(
                                    center = Offset(petCenter.x + spreadX, petCenter.y + riseY),
                                    sizePx = heartSize,
                                    color = if (i % 2 == 0) Color(0xFFFF5D8F) else Color(0xFFFF85A2),
                                    alpha = a
                                )
                            }
                        }

                        PetCareAction.CLEAN -> {
                            val a = (1f - p * 0.72f).coerceIn(0f, 1f)
                            drawCircle(
                                color = Color(0xFF72EFDD).copy(alpha = a * 0.68f),
                                radius = (26f + p * 76f).dp.toPx(),
                                center = petCenter,
                                style = Stroke(width = (3.6f * a).dp.toPx())
                            )
                            for (i in 0 until 10) {
                                val ang = i * (2f * PI.toFloat() / 10f) + p * 3.2f
                                val dist = (20f + (i % 3) * 15f + p * 38f).dp.toPx()
                                val bx = petCenter.x + cos(ang) * dist
                                val by = petCenter.y + sin(ang) * dist - p * 34.dp.toPx()
                                val br = (6f + (i % 4) * 2.8f).dp.toPx()
                                drawSoapBubble(Offset(bx, by), br, a)
                            }
                            if (p >= 0.45f) {
                                val sprayT = ((p - 0.45f) / 0.55f).coerceIn(0f, 1f)
                                val dropAlpha = (1f - sprayT).coerceIn(0f, 1f)
                                for (d in 0 until 12) {
                                    val ang = d * (2f * PI.toFloat() / 12f) + 0.15f
                                    val dist = (22f + sprayT * 74f).dp.toPx()
                                    val dx = petCenter.x + cos(ang) * dist
                                    val dy = petCenter.y + sin(ang) * dist + sprayT * sprayT * 18.dp.toPx()
                                    drawCircle(
                                        color = Color(0xFF48CAE4).copy(alpha = dropAlpha * 0.9f),
                                        radius = (3.4f * dropAlpha + 1.5f).dp.toPx(),
                                        center = Offset(dx, dy)
                                    )
                                    if (d % 3 == 0) {
                                        drawSparkleStar(
                                            center = Offset(dx, dy - 6.dp.toPx()),
                                            radius = (7f * dropAlpha + 2f).dp.toPx(),
                                            color = Color.White.copy(alpha = dropAlpha)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Top overlay: Celebration reaction bubble OR live bath/cuddle progress pill
            AnimatedVisibility(
                visible = effectEvent != null,
                enter = fadeIn(tween(180)) + scaleIn(spring(dampingRatio = 0.68f)),
                exit = fadeOut(tween(240)),
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 10.dp)
            ) {
                effectEvent?.let { ev ->
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = Color.White.copy(alpha = 0.95f),
                        border = BorderStroke(1.5.dp, rarityColor),
                        shadowElevation = 3.dp
                    ) {
                        Text(
                            text = ev.reactionText,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color(0xFF1F2937),
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                        )
                    }
                }
            }

            // Live Wash progress banner while in WASH mode (when no celebration bubble is covering it)
            if (effectEvent == null && careMode == PetCareMode.WASH) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = Color.White.copy(alpha = 0.92f),
                    border = BorderStroke(
                        1.3.dp,
                        if (washProgress.readyToRinse) Color(0xFF0EA5E9) else Color(0xFFF59E0B)
                    ),
                    shadowElevation = 2.dp,
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(start = 12.dp, top = 10.dp)
                        .testTag("pet_wash_status_pill")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 11.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.WaterDrop,
                            contentDescription = null,
                            tint = if (washProgress.readyToRinse) Color(0xFF0284C7) else Color(0xFFD97706),
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = when {
                                washProgress.readyToRinse -> "Rinse with shower hose!"
                                washProgress.scrubAmount > 0.05f -> "Keep scrubbing suds!"
                                else -> "Scrub sponge, then rinse!"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color(0xFF1F2937)
                        )
                        if (washProgress.overallProgress > 0.02f) {
                            Box(modifier = Modifier.width(44.dp)) {
                                WaterRippleProgressBar(
                                    progress = washProgress.overallProgress,
                                    fillColor = Color(0xFF0EA5E9),
                                    secondaryFillColor = Color(0xFF72EFDD),
                                    trackColor = Color(0xFFE2E8F0),
                                    height = 6.dp
                                )
                            }
                        }
                    }
                }
            }

            // Live Cuddle rub progress pill while stroking pet
            if (effectEvent == null && careMode == PetCareMode.PET && petRubProgress > 0.04f) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = Color.White.copy(alpha = 0.92f),
                    border = BorderStroke(1.3.dp, Color(0xFFFF5D8F)),
                    shadowElevation = 2.dp,
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .padding(top = 10.dp)
                        .testTag("pet_cuddle_progress_pill")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Favorite,
                            contentDescription = null,
                            tint = Color(0xFFE0578A),
                            modifier = Modifier.size(14.dp)
                        )
                        Box(modifier = Modifier.width(68.dp)) {
                            WaterRippleProgressBar(
                                progress = petRubProgress,
                                fillColor = Color(0xFFE0578A),
                                secondaryFillColor = Color(0xFFFF85A2),
                                trackColor = Color(0xFFFCE7F3),
                                height = 6.dp
                            )
                        }
                    }
                }
            }

            // Mode-aware hands-on cue pill in bottom-right corner
            Surface(
                shape = RoundedCornerShape(50),
                color = Color.Black.copy(alpha = 0.30f),
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(10.dp)
                    .testTag("pet_stage_mode_hint")
            ) {
                Text(
                    text = when (careMode) {
                        PetCareMode.PET -> "Rub pet for love hearts!"
                        PetCareMode.FEED -> "Drag food to your pet!"
                        PetCareMode.WASH -> "Move sponge & shower hose!"
                    },
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                )
            }
        }
    }
}

private fun PetTreatInfo.ifDefault(fallback: PetTreatInfo): PetTreatInfo =
    if (treatName.isBlank()) fallback else this
