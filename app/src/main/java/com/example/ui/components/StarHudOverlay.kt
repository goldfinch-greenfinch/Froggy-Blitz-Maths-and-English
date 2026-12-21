package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.domain.frog.EquippedAccessories
import com.example.domain.frog.FrogAppearance
import com.example.ui.theme.FrogGold
import com.example.ui.theme.SproutEmerald
import com.example.ui.theme.SunnyAmber
import com.example.ui.viewmodel.StarBurstEvent
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Always-visible top-right Current Level + Star Counter + Key Counter + Optional Frog Icon HUD
 * with Flying Star Collection Overlay.
 */
@Composable
fun PersistentStarHudOverlay(
    starCount: Int,
    visible: Boolean,
    starBurstEvent: StarBurstEvent?,
    onBurstConsumed: (Long) -> Unit,
    modifier: Modifier = Modifier,
    currentLevel: Int? = null,
    keyCount: Int = 0,
    frogAppearance: FrogAppearance? = null,
    equippedAccessories: EquippedAccessories = EquippedAccessories.EMPTY,
    labelPrefix: String? = null,
    onHudWidthMeasured: (Dp) -> Unit = {}
) {
    val density = LocalDensity.current
    val currentOnHudWidthMeasured by rememberUpdatedState(onHudWidthMeasured)
    val currentOnBurstConsumed by rememberUpdatedState(onBurstConsumed)

    val pillScale = remember { Animatable(1f) }
    val levelPillScale = remember { Animatable(1f) }
    val keyPillScale = remember { Animatable(1f) }
    val glowAlpha = remember { Animatable(0f) }

    // Active flying star particles (up to 6 stars per burst)
    var activeBurst by remember { mutableStateOf<StarBurstEvent?>(null) }
    val progressValues = remember { List(6) { Animatable(0f) } }
    val labelProgress = remember { Animatable(0f) }
    val starPath = remember { Path() }

    LaunchedEffect(visible, starBurstEvent?.id) {
        val event = starBurstEvent ?: return@LaunchedEffect
        if (!visible) {
            activeBurst = null
            currentOnBurstConsumed(event.id)
            return@LaunchedEffect
        }
        activeBurst = event
        val particleCount = event.amount.coerceIn(1, 6)
        progressValues.forEach { it.snapTo(0f) }
        labelProgress.snapTo(0f)

        // Floating "+1 ★" / "+5 ★" label rise
        launch {
            labelProgress.animateTo(1f, tween(950, easing = FastOutSlowInEasing))
        }

        // Launch curved flying stars staggered neatly
        for (i in 0 until particleCount) {
            launch {
                delay(i * 65L)
                progressValues[i].animateTo(1f, tween(620, easing = FastOutSlowInEasing))
                // Pop the top-right star counter as each star lands!
                launch {
                    pillScale.snapTo(1.26f)
                    pillScale.animateTo(
                        1f,
                        spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium)
                    )
                }
                launch {
                    glowAlpha.snapTo(0.85f)
                    glowAlpha.animateTo(0f, tween(340))
                }
            }
        }

        delay((particleCount - 1) * 65L + 980L)
        if (activeBurst?.id == event.id) {
            activeBurst = null
        }
        currentOnBurstConsumed(event.id)
    }

    LaunchedEffect(visible) {
        if (!visible) {
            currentOnHudWidthMeasured(0.dp)
        }
    }

    if (!visible) return

    var targetCenter by remember { mutableStateOf(Offset.Zero) }
    val animatedStars by animateIntAsState(
        targetValue = starCount,
        animationSpec = tween(durationMillis = 360),
        label = "star_count_tick"
    )

    var prevKeyCount by remember { mutableStateOf(keyCount) }
    LaunchedEffect(keyCount) {
        if (keyCount > prevKeyCount) {
            keyPillScale.snapTo(1.30f)
            keyPillScale.animateTo(
                1f,
                spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium)
            )
        }
        prevKeyCount = keyCount
    }

    val safeLevel = currentLevel?.coerceAtLeast(1)
    val animatedLevel by animateIntAsState(
        targetValue = safeLevel ?: 1,
        animationSpec = tween(durationMillis = 280),
        label = "level_count_tick"
    )
    var prevLevel by remember { mutableStateOf(safeLevel) }
    LaunchedEffect(safeLevel) {
        if (safeLevel != null && prevLevel != null && safeLevel > prevLevel!!) {
            levelPillScale.snapTo(1.24f)
            levelPillScale.animateTo(
                1f,
                spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium)
            )
        }
        prevLevel = safeLevel
    }

    Box(modifier = modifier.fillMaxSize()) {
        // Flying Golden Stars Canvas (purely visual, never blocks touches)
        val burst = activeBurst
        if (burst != null) {
            val count = burst.amount.coerceIn(1, 6)
            Canvas(modifier = Modifier.fillMaxSize()) {
                val startBase = Offset(size.width * 0.50f, size.height * 0.56f)
                val endPos = if (targetCenter != Offset.Zero) {
                    targetCenter
                } else {
                    Offset(size.width - 70f, 90f)
                }

                // Golden landing glow around top-right star pill
                val gAlpha = glowAlpha.value
                if (gAlpha > 0.01f) {
                    drawCircle(
                        color = FrogGold.copy(alpha = gAlpha * 0.45f),
                        radius = 48.dp.toPx() * (1f + (1f - gAlpha) * 0.4f),
                        center = endPos
                    )
                }

                for (i in 0 until count) {
                    val t = progressValues[i].value
                    if (t > 0.01f && t < 0.995f) {
                        val spreadX = ((i - (count - 1) / 2f) * 34.dp.toPx())
                        val spreadY = ((i % 2) * 18.dp.toPx() - 9.dp.toPx())
                        val p0 = Offset(startBase.x + spreadX, startBase.y + spreadY)
                        val ctrl = Offset(
                            x = (p0.x + endPos.x) * 0.5f + spreadX * 0.65f,
                            y = minOf(p0.y, endPos.y) - 90.dp.toPx()
                        )
                        // Quadratic Bezier interpolation
                        val inv = 1f - t
                        val pos = Offset(
                            x = inv * inv * p0.x + 2f * inv * t * ctrl.x + t * t * endPos.x,
                            y = inv * inv * p0.y + 2f * inv * t * ctrl.y + t * t * endPos.y
                        )
                        val scale = if (t < 0.25f) 0.5f + (t / 0.25f) * 0.8f else 1.3f - (t - 0.25f) * 0.6f
                        val radius = 15.dp.toPx() * scale
                        val alpha = if (t > 0.85f) ((1f - t) / 0.15f).coerceIn(0f, 1f) else 1f

                        // Soft golden halo
                        drawCircle(
                            color = FrogGold.copy(alpha = 0.35f * alpha),
                            radius = radius * 1.45f,
                            center = pos
                        )
                        drawGoldenStar(
                            path = starPath,
                            cx = pos.x,
                            cy = pos.y,
                            r = radius,
                            fill = FrogGold.copy(alpha = alpha),
                            core = Color(0xFFFFF8DC).copy(alpha = alpha)
                        )
                    }
                }
            }

            // Floating "+1 ★" or "+5 ★ Trophy!" toast floating smoothly near top-center-right
            Surface(
                shape = RoundedCornerShape(50),
                color = FrogGold,
                border = BorderStroke(1.5.dp, Color.White),
                shadowElevation = 6.dp,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .statusBarsPadding()
                    .padding(top = 56.dp, end = 16.dp)
                    .graphicsLayer {
                        val lp = labelProgress.value
                        val labelAlpha = when {
                            lp <= 0.01f || lp >= 0.99f -> 0f
                            lp < 0.18f -> lp / 0.18f
                            lp > 0.72f -> ((1f - lp) / 0.28f).coerceIn(0f, 1f)
                            else -> 1f
                        }
                        alpha = labelAlpha
                        translationY = -lp * 28f
                        scaleX = 0.9f + (1f - lp) * 0.18f
                        scaleY = 0.9f + (1f - lp) * 0.18f
                    }
            ) {
                Text(
                    text = burst.label,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color(0xFF4A2E00),
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                )
            }
        }

        // Always-Visible Top-Right Optional Frog Badge + Level Pill + Star Counter Pill + Key Pill
        Row(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .statusBarsPadding()
                .padding(top = 10.dp, end = 10.dp)
                .onSizeChanged { size ->
                    val widthDp = with(density) { size.width.toDp() } + 18.dp
                    currentOnHudWidthMeasured(widthDp)
                },
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (!labelPrefix.isNullOrBlank()) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.94f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Text(
                        text = labelPrefix,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 4.dp)
                    )
                }
            }
            if (frogAppearance != null) {
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.94f),
                    border = BorderStroke(1.5.dp, FrogGold.copy(alpha = 0.85f)),
                    shadowElevation = 6.dp,
                    modifier = Modifier
                        .graphicsLayer {
                            val frogPop = 1f + (pillScale.value - 1f) * 0.55f
                            scaleX = frogPop
                            scaleY = frogPop
                        }
                        .semantics { contentDescription = "Current frog character" }
                        .testTag("corner_frog_icon")
                ) {
                    ProfileAvatar(
                        appearance = frogAppearance,
                        size = 32.dp,
                        equippedAccessories = equippedAccessories,
                        borderColor = FrogGold,
                        borderWidth = 1.6.dp,
                        animateIdle = false
                    )
                }
            }

            if (safeLevel != null) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.94f),
                    border = BorderStroke(1.6.dp, SproutEmerald),
                    shadowElevation = 6.dp,
                    modifier = Modifier
                        .graphicsLayer {
                            scaleX = levelPillScale.value
                            scaleY = levelPillScale.value
                        }
                        .semantics { contentDescription = "Current level $animatedLevel" }
                        .testTag("top_right_level_counter")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        LilyPadEmblemIcon(
                            size = 13.dp,
                            tint = SproutEmerald
                        )
                        Text(
                            text = "Lvl $animatedLevel",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            modifier = Modifier.testTag("level_count_value")
                        )
                    }
                }
            }

            Surface(
                shape = RoundedCornerShape(50),
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.94f),
                border = BorderStroke(1.6.dp, FrogGold),
                shadowElevation = 6.dp,
                modifier = Modifier
                    .graphicsLayer {
                        scaleX = pillScale.value
                        scaleY = pillScale.value
                    }
                    .onGloballyPositioned { coords ->
                        val nextCenter = coords.boundsInRoot().center
                        if (nextCenter != targetCenter) {
                            targetCenter = nextCenter
                        }
                    }
                    .testTag("top_right_star_counter")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Star,
                        contentDescription = "Stars collected",
                        tint = SunnyAmber,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "$animatedStars",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        modifier = Modifier.testTag("star_count_value")
                    )
                }
            }

            if (keyCount > 0) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.94f),
                    border = BorderStroke(1.6.dp, Color(0xFF168AAD)),
                    shadowElevation = 6.dp,
                    modifier = Modifier
                        .graphicsLayer {
                            scaleX = keyPillScale.value
                            scaleY = keyPillScale.value
                        }
                        .semantics { contentDescription = "Pond keys collected" }
                        .testTag("top_right_key_counter")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        OrnatePondKeyEmblem(size = 15.dp)
                        Text(
                            text = "$keyCount",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            modifier = Modifier.testTag("key_count_value")
                        )
                    }
                }
            }
        }
    }
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawGoldenStar(
    path: Path,
    cx: Float,
    cy: Float,
    r: Float,
    fill: Color,
    core: Color
) {
    path.reset()
    for (i in 0 until 10) {
        val angle = (-90.0 + i * 36.0) * PI / 180.0
        val rad = if (i % 2 == 0) r else r * 0.46f
        val px = cx + (cos(angle) * rad).toFloat()
        val py = cy + (sin(angle) * rad).toFloat()
        if (i == 0) path.moveTo(px, py) else path.lineTo(px, py)
    }
    path.close()
    drawPath(path, fill)
    drawCircle(core, r * 0.25f, Offset(cx, cy))
}
