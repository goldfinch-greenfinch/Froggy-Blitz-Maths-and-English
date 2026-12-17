package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationVector1D
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.sin

/**
 * Unified multi-channel animation state driving both the frog's living body language
 * (breathing, throat vocal sac, blinking, eye glance, tail wag, tongue wiggle, equip hop)
 * and secondary motion across all 30 accessories (wing beats, cape billows, flames, sparkles).
 */
data class FrogAnimationState(
    val bobOffsetFrac: Float = 0f,
    val breathScaleX: Float = 1f,
    val breathScaleY: Float = 1f,
    val throatPulse: Float = 0f,
    val headTiltDeg: Float = 0f,
    val blinkAmount: Float = 0f,
    val pupilLookX: Float = 0f,
    val pupilLookY: Float = 0f,
    val tailWagDeg: Float = 0f,
    val tongueWiggle: Float = 0f,
    val wingFlap: Float = 0f,
    val capeWave: Float = 0f,
    val sparklePhase: Float = 0f,
    val ripplePhase: Float = 0f,
    val equipBounceY: Float = 0f,
    val equipScale: Float = 1f,
    val equipSparkle: Float = 0f,
    val isAnimated: Boolean = false
) {
    companion object {
        val STATIC = FrogAnimationState()
    }
}

/**
 * Defers reading animated [State] values until the draw phase (`Canvas { driver.currentState() }`),
 * avoiding 60fps recomposition of every composable hosting an animated frog or accessory.
 */
@Stable
class FrogAnimationDriver internal constructor(
    private val isAnimated: Boolean,
    private val phaseFastState: State<Float>?,
    private val breathCycleState: State<Float>?,
    private val lifeClockState: State<Float>?,
    private val popBounce: Animatable<Float, AnimationVector1D>?,
    private val popScale: Animatable<Float, AnimationVector1D>?,
    private val sparkleBurst: Animatable<Float, AnimationVector1D>?
) {
    fun currentState(): FrogAnimationState {
        if (!isAnimated || phaseFastState == null || breathCycleState == null || lifeClockState == null) {
            return FrogAnimationState.STATIC
        }

        val phaseFast = phaseFastState.value
        val breathCycle = breathCycleState.value
        val lifeClock = lifeClockState.value
        val fastRad = (phaseFast * 2.0 * PI).toFloat()
        val lifeRad = (lifeClock * 2.0 * PI).toFloat()

        // Crisp, natural frog blink (eyes open ~88% of the time, swift smooth blink near end of cycle)
        val blinkAmount = when {
            lifeClock in 0.78f..0.82f -> ((lifeClock - 0.78f) / 0.04f).coerceIn(0f, 1f)
            lifeClock in 0.82f..0.86f -> (1f - (lifeClock - 0.82f) / 0.04f).coerceIn(0f, 1f)
            else -> 0f
        }

        // Subtle curious glance: look slightly left, center, slightly right, center
        val pupilLookX = when {
            lifeClock < 0.22f -> 0f
            lifeClock < 0.36f -> sin(((lifeClock - 0.22f) / 0.14f) * PI).toFloat() * 0.65f
            lifeClock < 0.56f -> 0f
            lifeClock < 0.70f -> -sin(((lifeClock - 0.56f) / 0.14f) * PI).toFloat() * 0.65f
            else -> 0f
        }
        val pupilLookY = -sin(lifeRad) * 0.22f

        // Vocal throat sac pulses at double breath tempo (authentic frog breathing!)
        val throatPulse = ((sin(fastRad * 1.5f) + 1f) * 0.5f)

        return FrogAnimationState(
            bobOffsetFrac = -0.024f * breathCycle,
            breathScaleX = 1f + 0.026f * (1f - breathCycle),
            breathScaleY = 1f + 0.032f * breathCycle,
            throatPulse = throatPulse,
            headTiltDeg = sin(lifeRad) * 2.4f,
            blinkAmount = blinkAmount,
            pupilLookX = pupilLookX,
            pupilLookY = pupilLookY,
            tailWagDeg = sin(fastRad) * 14f,
            tongueWiggle = sin(fastRad * 2f),
            wingFlap = sin(fastRad * 2f),
            capeWave = fastRad,
            sparklePhase = phaseFast,
            ripplePhase = lifeClock,
            equipBounceY = popBounce?.value ?: 0f,
            equipScale = popScale?.value ?: 1f,
            equipSparkle = sparkleBurst?.value ?: 0f,
            isAnimated = true
        )
    }

    companion object {
        val STATIC = FrogAnimationDriver(
            isAnimated = false,
            phaseFastState = null,
            breathCycleState = null,
            lifeClockState = null,
            popBounce = null,
            popScale = null,
            sparkleBurst = null
        )
    }
}

@Composable
fun rememberFrogAnimationDriver(
    animateIdle: Boolean,
    reactionKey: Any? = null
): FrogAnimationDriver {
    if (!animateIdle) return FrogAnimationDriver.STATIC

    val transition = rememberInfiniteTransition(label = "frog_living_motion")

    // Continuous 0..1 linear phase for sparkles, ripples, flames, bubbles, and waves
    val phaseFastState = transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1600, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "frog_phase_fast"
    )

    // Smooth breathing & idle bob cycle
    val breathCycleState = transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1450, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "frog_breath_cycle"
    )

    // Slow character life cycle (blinking, curious eye glance, head tilt, ripples)
    val lifeClockState = transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 4400, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "frog_life_clock"
    )

    // Joyful hop + sparkle pop whenever appearance/equipment changes or user taps the frog
    val popBounce = remember { Animatable(0f) }
    val popScale = remember { Animatable(1f) }
    val sparkleBurst = remember { Animatable(0f) }
    var hasMounted by remember { mutableStateOf(false) }

    LaunchedEffect(reactionKey) {
        if (!hasMounted) {
            hasMounted = true
            return@LaunchedEffect
        }
        if (reactionKey == null) return@LaunchedEffect

        // Quick squash, joyful hop, spring settle + sparkle burst
        val bounceJob = launch {
            popBounce.snapTo(0f)
            popBounce.animateTo(-0.075f, tween(135, easing = FastOutSlowInEasing))
            popBounce.animateTo(
                0f,
                spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium)
            )
        }
        val scaleJob = launch {
            popScale.snapTo(0.92f)
            popScale.animateTo(1.07f, tween(130, easing = FastOutSlowInEasing))
            popScale.animateTo(
                1f,
                spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMediumLow)
            )
        }
        val sparkleJob = launch {
            sparkleBurst.snapTo(0.01f)
            sparkleBurst.animateTo(1f, tween(560, easing = FastOutSlowInEasing))
            sparkleBurst.snapTo(0f)
        }
        bounceJob.join()
        scaleJob.join()
        sparkleJob.join()
    }

    return remember(phaseFastState, breathCycleState, lifeClockState, popBounce, popScale, sparkleBurst) {
        FrogAnimationDriver(
            isAnimated = true,
            phaseFastState = phaseFastState,
            breathCycleState = breathCycleState,
            lifeClockState = lifeClockState,
            popBounce = popBounce,
            popScale = popScale,
            sparkleBurst = sparkleBurst
        )
    }
}

@Composable
fun rememberFrogAnimationState(
    animateIdle: Boolean,
    reactionKey: Any? = null
): FrogAnimationState = rememberFrogAnimationDriver(
    animateIdle = animateIdle,
    reactionKey = reactionKey
).currentState()
