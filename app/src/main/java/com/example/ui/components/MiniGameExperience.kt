package com.example.ui.components

import android.animation.ValueAnimator
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.BoxWithConstraintsScope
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
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.R
import com.example.domain.frog.EquippedAccessories
import com.example.domain.frog.FrogAppearance
import com.example.domain.gamification.PondBiome
import com.example.domain.gamification.PondCollectibleCatalog
import com.example.ui.theme.FrogGold
import com.example.ui.theme.SproutEmerald
import com.example.ui.theme.SunnyAmber
import kotlin.math.cos
import kotlin.math.sin

/**
 * Shared frog visual context passed implicitly into every mini-game overlay so the player's
 * customized frog and equipped accessories carry across the whole app.
 */
@Immutable
data class MiniGameFrogContext(
    val appearance: FrogAppearance = FrogAppearance.starterPresets.first().second,
    val equippedAccessories: EquippedAccessories = EquippedAccessories.EMPTY
)

val LocalMiniGameFrog = compositionLocalOf { MiniGameFrogContext() }

/**
 * Active / seasonal PondBiome so every mini-game harmonizes its backdrop colors and ambient
 * particles with the player's equipped pond or current seasonal event.
 */
val LocalActivePondBiome = compositionLocalOf<PondBiome> {
    PondCollectibleCatalog.biomes.first()
}

/**
 * Shared audio callback bundle so previously silent mini-game overlays (Hop, Lucky Lily Pads,
 * Treasure Chest, Seasonal Surprise, Birthday Balloons) play real synthesized SFX without breaking
 * existing composable signatures.
 */
@Immutable
data class MiniGameSoundHooks(
    val onUiTap: () -> Unit = {},
    val onHopSafe: (Int) -> Unit = {},
    val onHopSplash: () -> Unit = {},
    val onLilyFlip: () -> Unit = {},
    val onLilyWin: () -> Unit = {},
    val onChestUnlock: () -> Unit = {},
    val onChestLocked: () -> Unit = {},
    val onSeasonalOpen: () -> Unit = {},
    val onSeasonalTap: () -> Unit = {},
    val onBalloonPop: () -> Unit = {},
    val onCountdownTick: (Boolean) -> Unit = {}
)

val LocalMiniGameSounds = compositionLocalOf { MiniGameSoundHooks() }

/**
 * Global reduced-motion flag sourced safely from system animator duration scale so ambient loops,
 * particles, and heavy reveals tone down when reduced motion is preferred.
 */
val LocalReducedMotion = compositionLocalOf { false }

@Composable
fun rememberSystemReducedMotion(): Boolean {
    return remember {
        runCatching {
            !ValueAnimator.areAnimatorsEnabled()
        }.getOrDefault(false)
    }
}

/**
 * Triggers [onPause] automatically whenever the host lifecycle enters ON_PAUSE/ON_STOP so timed
 * mini-games never burn down in the background.
 */
@Composable
fun MiniGameLifecycleAutoPause(
    enabled: Boolean,
    onPause: () -> Unit
) {
    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner, enabled) {
        if (!enabled) return@DisposableEffect onDispose {}
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_PAUSE || event == Lifecycle.Event.ON_STOP) {
                onPause()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }
}

/**
 * Biome-harmonized pond backdrop painted behind mini-game canvases (#31).
 */
@Composable
fun MiniGameBiomeBackdrop(
    biome: PondBiome = LocalActivePondBiome.current,
    modifier: Modifier = Modifier,
    darkenFactor: Float = 0.25f,
    ambientPhase: Float = 0f
) {
    val reducedMotion = LocalReducedMotion.current
    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        val topColor = blendColor(Color(biome.topBgHex), Color(0xFF0A2430), darkenFactor)
        val midColor = blendColor(Color(biome.midBgHex), Color(0xFF0E3A42), darkenFactor * 0.6f)
        val bottomColor = blendColor(Color(biome.bottomBgHex), Color(0xFF062028), darkenFactor * 0.8f)
        drawRect(
            brush = Brush.verticalGradient(listOf(topColor, midColor, bottomColor))
        )

        val accent = Color(biome.accentHex)
        val glowAlpha = if (biome.isDarkBackdrop) 0.24f else 0.14f
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(accent.copy(alpha = glowAlpha), Color.Transparent),
                center = Offset(w * 0.82f, h * 0.16f),
                radius = w * 0.36f
            ),
            radius = w * 0.36f,
            center = Offset(w * 0.82f, h * 0.16f)
        )

        val shimmerCount = if (reducedMotion) 4 else 8
        for (i in 0 until shimmerCount) {
            val seed = i * 1.37f
            val px = ((seed * 0.29f + if (reducedMotion) 0f else sin(ambientPhase + seed) * 0.04f) % 1f)
                .let { if (it < 0f) it + 1f else it } * w
            val py = ((i * 0.19f + 0.08f + if (reducedMotion) 0f else cos(ambientPhase * 0.8f + seed) * 0.03f) % 0.88f)
                .let { if (it < 0f) it + 0.88f else it } * h
            val r = (2.2f + (i % 3) * 1.4f).dp.toPx()
            val alpha = 0.16f + 0.14f * (0.5f + 0.5f * sin(ambientPhase * 2f + i))
            drawCircle(
                color = accent.copy(alpha = alpha),
                radius = r,
                center = Offset(px, py)
            )
        }
    }
}

private fun blendColor(a: Color, b: Color, t: Float): Color {
    val k = t.coerceIn(0f, 1f)
    return Color(
        red = a.red + (b.red - a.red) * k,
        green = a.green + (b.green - a.green) * k,
        blue = a.blue + (b.blue - a.blue) * k,
        alpha = 1f
    )
}

/**
 * Compact 48.dp touch-target Pause button shared across timed mini-games (#8).
 */
@Composable
fun MiniGamePauseButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    tint: Color = Color.White
) {
    IconButton(
        onClick = onClick,
        modifier = modifier
            .clip(CircleShape)
            .background(Color.Black.copy(alpha = 0.28f))
            .testTag("mini_game_pause_button")
            .semantics {
                role = Role.Button
                contentDescription = "Pause mini-game"
            }
    ) {
        Icon(
            imageVector = Icons.Rounded.Pause,
            contentDescription = null,
            tint = tint,
            modifier = Modifier.size(22.dp)
        )
    }
}

/**
 * Animated 3-2-1-GO! countdown scrim drawn right over the mini-game arena (#9).
 */
@Composable
fun MiniGameCountdownOverlay(
    countdownValue: Int,
    modifier: Modifier = Modifier
) {
    if (countdownValue < 0) return
    val label = if (countdownValue == 0) stringResource(R.string.mini_game_go) else countdownValue.toString()
    val badgeColor = if (countdownValue == 0) SproutEmerald else SunnyAmber

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.34f))
            .testTag("mini_game_countdown_overlay"),
        contentAlignment = Alignment.Center
    ) {
        AnimatedContent(
            targetState = label,
            transitionSpec = {
                (scaleIn(spring(dampingRatio = 0.52f, stiffness = Spring.StiffnessMediumLow)) + fadeIn(tween(110))) togetherWith
                    (scaleOut(tween(120)) + fadeOut(tween(120)))
            },
            label = "countdown_number"
        ) { text ->
            Surface(
                shape = CircleShape,
                color = badgeColor,
                shadowElevation = 10.dp,
                border = BorderStroke(3.dp, Color.White.copy(alpha = 0.85f))
            ) {
                Box(
                    modifier = Modifier.size(96.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = text,
                        fontSize = if (text.length > 1) 30.sp else 46.sp,
                        fontWeight = FontWeight.Black,
                        color = Color(0xFF1A1E1C)
                    )
                }
            }
        }
    }
}

/**
 * Shared Pause modal overlay for timed mini-games with BackHandler resume/quit support (#8).
 */
@Composable
fun MiniGamePauseOverlay(
    gameTitle: String,
    onResume: () -> Unit,
    onFinishEarly: () -> Unit
) {
    BackHandler(onBack = onResume)
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.58f))
            .clickable(enabled = true, onClick = {})
            .testTag("mini_game_pause_overlay"),
        contentAlignment = Alignment.Center
    ) {
        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 10.dp),
            modifier = Modifier
                .padding(horizontal = 24.dp)
                .fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Surface(
                    shape = CircleShape,
                    color = SproutEmerald.copy(alpha = 0.16f)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Pause,
                        contentDescription = null,
                        tint = SproutEmerald,
                        modifier = Modifier
                            .padding(12.dp)
                            .size(28.dp)
                    )
                }
                Text(
                    text = stringResource(R.string.mini_game_paused_title),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = gameTitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
                Button(
                    onClick = onResume,
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = SproutEmerald),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("mini_game_resume_button")
                ) {
                    Icon(Icons.Rounded.PlayArrow, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = stringResource(R.string.mini_game_resume),
                        fontWeight = FontWeight.Bold
                    )
                }
                OutlinedButton(
                    onClick = onFinishEarly,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("mini_game_finish_early_button")
                ) {
                    Text(
                        text = stringResource(R.string.mini_game_finish_now),
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}

/**
 * Mastery medal tier & progress bar toward personal best (#32).
 */
enum class MiniGameMedal(
    val label: String,
    val color: Color,
    val badgeBg: Color
) {
    NONE("Starter", Color(0xFF6B7D78), Color(0x226B7D78)),
    BRONZE("Bronze", Color(0xFFB46B34), Color(0x28CD7F32)),
    SILVER("Silver", Color(0xFF6D7F8C), Color(0x2890A4AE)),
    GOLD("Gold", Color(0xFFC48600), Color(0x33FFD166)),
    CROWN("Crown", Color(0xFF7B4FE0), Color(0x309B5DE5))
}

fun resolveMiniGameMedal(
    score: Int,
    bronze: Int,
    silver: Int,
    gold: Int,
    crown: Int
): MiniGameMedal = when {
    score >= crown -> MiniGameMedal.CROWN
    score >= gold -> MiniGameMedal.GOLD
    score >= silver -> MiniGameMedal.SILVER
    score >= bronze -> MiniGameMedal.BRONZE
    else -> MiniGameMedal.NONE
}

@Composable
fun MiniGameMedalBanner(
    score: Int,
    previousBest: Int,
    isNewHighScore: Boolean,
    unitSuffix: String,
    bronze: Int,
    silver: Int,
    gold: Int,
    crown: Int,
    modifier: Modifier = Modifier
) {
    val medal = resolveMiniGameMedal(score, bronze, silver, gold, crown)
    val nextThreshold = when (medal) {
        MiniGameMedal.NONE -> bronze to "Bronze"
        MiniGameMedal.BRONZE -> silver to "Silver"
        MiniGameMedal.SILVER -> gold to "Gold"
        MiniGameMedal.GOLD -> crown to "Crown"
        MiniGameMedal.CROWN -> null
    }
    val distanceToRecord = if (!isNewHighScore && previousBest > score) previousBest - score else 0
    val targetProgress = when {
        distanceToRecord > 0 -> (score.toFloat() / previousBest.coerceAtLeast(1)).coerceIn(0f, 0.99f)
        nextThreshold != null -> (score.toFloat() / nextThreshold.first.coerceAtLeast(1)).coerceIn(0f, 0.99f)
        else -> 1f
    }

    Surface(
        shape = RoundedCornerShape(14.dp),
        color = medal.badgeBg,
        border = BorderStroke(1.dp, medal.color.copy(alpha = 0.45f)),
        modifier = modifier
            .fillMaxWidth()
            .testTag("mini_game_medal_banner")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 9.dp),
            verticalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = if (medal == MiniGameMedal.CROWN) Icons.Rounded.WorkspacePremium else Icons.Rounded.EmojiEvents,
                    contentDescription = null,
                    tint = medal.color,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = "${medal.label} Medal",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.ExtraBold,
                    color = medal.color
                )
                Spacer(Modifier.weight(1f))
                val goalText = when {
                    distanceToRecord > 0 -> "$distanceToRecord$unitSuffix away from record!"
                    isNewHighScore -> "Record Broken!"
                    nextThreshold != null -> "${(nextThreshold.first - score).coerceAtLeast(0)}$unitSuffix to ${nextThreshold.second}"
                    else -> "Top Mastery!"
                }
                Text(
                    text = goalText,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            LinearProgressIndicator(
                progress = { targetProgress },
                color = medal.color,
                trackColor = medal.color.copy(alpha = 0.16f),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(4.dp))
            )
        }
    }
}

/**
 * Responsive mini-game card width & arena height helper so tablets/foldables get roomy arenas
 * rather than narrow phone-sized boxes (#36).
 */
@Composable
fun MiniGameResponsiveShell(
    modifier: Modifier = Modifier,
    content: @Composable BoxWithConstraintsScope.(arenaHeight: Dp, cardMaxWidth: Dp) -> Unit
) {
    BoxWithConstraints(modifier = modifier.fillMaxWidth()) {
        val isWide = maxWidth >= 600.dp
        val cardMax = if (isWide) 640.dp else 460.dp
        val arenaHeight = when {
            maxHeight >= 760.dp -> 340.dp
            maxHeight >= 600.dp -> 296.dp
            else -> 252.dp
        }
        content(arenaHeight, cardMax)
    }
}

/**
 * Small custom frog avatar badge rendered inside mini-games to reinforce ownership (#30).
 */
@Composable
fun MiniGameFrogPilotBadge(
    modifier: Modifier = Modifier,
    size: Dp = 36.dp,
    animateIdle: Boolean = false
) {
    val frog = LocalMiniGameFrog.current
    Surface(
        shape = CircleShape,
        color = Color.White.copy(alpha = 0.16f),
        border = BorderStroke(1.5.dp, Color.White.copy(alpha = 0.45f)),
        modifier = modifier
            .size(size)
            .semantics { contentDescription = "Your frog" }
    ) {
        ModularFrogCanvas(
            appearance = frog.appearance,
            equipped = frog.equippedAccessories,
            modifier = Modifier.fillMaxSize().padding(2.dp),
            showLilyPad = false,
            animateIdle = animateIdle
        )
    }
}

/**
 * Convenience helper for clickable elements needing explicit accessibility button semantics (#37).
 */
fun Modifier.miniGameActionSemantics(label: String): Modifier = this.semantics {
    role = Role.Button
    contentDescription = label
    onClick(label = label, action = null)
}
