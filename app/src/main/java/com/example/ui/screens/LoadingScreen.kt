package com.example.ui.screens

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
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.components.LilyPadEmblemIcon
import com.example.ui.components.drawMiniLotusBloom
import com.example.ui.components.drawNotchedLilyPad
import com.example.ui.theme.FrogGold
import com.example.ui.theme.LotusPink
import com.example.ui.theme.PondCream
import com.example.ui.theme.PondDeep
import com.example.ui.theme.PondLilyBright
import com.example.ui.theme.PondMid
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private val LOADING_STREAK_POSITIONS = listOf(0.16f, 0.30f, 0.52f, 0.70f, 0.84f)

@Composable
fun LoadingScreen(
    isReady: Boolean = true,
    onFinished: () -> Unit
) {
    var hasNavigated by remember { mutableStateOf(false) }
    var wantsToFinish by remember { mutableStateOf(false) }

    val logoScale = remember { Animatable(0.55f) }
    val logoAlpha = remember { Animatable(0f) }
    val titleAlpha = remember { Animatable(0f) }
    val progress = remember { Animatable(0f) }

    val infiniteTransition = rememberInfiniteTransition(label = "froggy_loading_fx")
    val hopOffsetYState = infiniteTransition.animateFloat(
        initialValue = -7f,
        targetValue = 5f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1100, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "froggy_hop"
    )
    val ripplePhaseState = infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2400, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "pond_ripples"
    )

    fun finishOnce() {
        wantsToFinish = true
    }

    LaunchedEffect(wantsToFinish, isReady) {
        if (wantsToFinish && isReady && !hasNavigated) {
            hasNavigated = true
            onFinished()
        }
    }

    LaunchedEffect(Unit) {
        launch {
            logoAlpha.animateTo(1f, animationSpec = tween(durationMillis = 320))
        }
        launch {
            logoScale.animateTo(
                targetValue = 1f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessMediumLow
                )
            )
        }
        launch {
            delay(180L)
            titleAlpha.animateTo(1f, animationSpec = tween(durationMillis = 380))
        }
        progress.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 1650, easing = FastOutSlowInEasing)
        )
        delay(220L)
        finishOnce()
    }

    val backgroundBrush = Brush.verticalGradient(
        colors = listOf(
            Color(0xFF053D2C),
            PondMid,
            PondDeep
        )
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(backgroundBrush)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = { finishOnce() }
            )
            .testTag("loading_screen_root"),
        contentAlignment = Alignment.Center
    ) {
        // Botanical pond ripples, corner lily pads, lotus blooms, and sunlit glow behind the frog hero
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val center = Offset(w * 0.5f, h * 0.41f)
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        FrogGold.copy(alpha = 0.24f),
                        PondLilyBright.copy(alpha = 0.16f),
                        Color.Transparent
                    ),
                    center = center,
                    radius = size.minDimension * 0.60f
                ),
                radius = size.minDimension * 0.60f,
                center = center
            )

            // Subtle botanical lily pads framing corners
            drawNotchedLilyPad(
                center = Offset(w * 0.08f, h * 0.14f),
                radius = w * 0.18f,
                notchAngleDeg = 35f,
                fill = PondLilyBright.copy(alpha = 0.12f),
                veinColor = PondCream.copy(alpha = 0.12f)
            )
            drawNotchedLilyPad(
                center = Offset(w * 0.92f, h * 0.84f),
                radius = w * 0.22f,
                notchAngleDeg = 210f,
                fill = PondLilyBright.copy(alpha = 0.13f),
                veinColor = PondCream.copy(alpha = 0.13f)
            )
            drawNotchedLilyPad(
                center = Offset(w * 0.10f, h * 0.86f),
                radius = w * 0.14f,
                notchAngleDeg = -35f,
                fill = PondCream.copy(alpha = 0.08f),
                veinColor = PondCream.copy(alpha = 0.10f)
            )
            drawMiniLotusBloom(
                center = Offset(w * 0.84f, h * 0.80f),
                radius = 18.dp.toPx(),
                petalColor = LotusPink.copy(alpha = 0.42f),
                coreColor = FrogGold.copy(alpha = 0.65f)
            )

            // Expanding pond water ripple rings
            val ripplePhase = ripplePhaseState.value
            for (rIdx in 0..2) {
                val p = (ripplePhase + rIdx * 0.33f) % 1f
                val ringRadius = size.minDimension * (0.20f + p * 0.42f)
                val ringAlpha = (1f - p) * 0.22f
                drawCircle(
                    color = PondCream.copy(alpha = ringAlpha),
                    radius = ringRadius,
                    center = center,
                    style = Stroke(width = 2.5.dp.toPx())
                )
            }

            // Soft diagonal sunlit firefly glints
            LOADING_STREAK_POSITIONS.forEachIndexed { index, yFrac ->
                val phase = (ripplePhase + index * 0.21f) % 1f
                val startX = -w * 0.2f + phase * (w * 1.4f)
                val y = h * yFrac
                val length = w * (0.12f + (index % 3) * 0.045f)
                val alpha = (1f - kotlin.math.abs(phase - 0.5f) * 2f).coerceIn(0f, 1f) * 0.20f
                drawLine(
                    color = if (index % 2 == 0) FrogGold.copy(alpha = alpha) else PondLilyBright.copy(alpha = alpha),
                    start = Offset(startX, y),
                    end = Offset(startX + length, y - length * 0.22f),
                    strokeWidth = if (index % 2 == 0) 4.5f else 3f,
                    cap = StrokeCap.Round
                )
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .widthIn(max = 520.dp)
                .padding(horizontal = 32.dp, vertical = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Spacer(modifier = Modifier.height(16.dp))

            Column(
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Hero Froggy Blitz Medallion with layered luminous rim
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .graphicsLayer {
                            translationY = hopOffsetYState.value * density
                            val s = logoScale.value
                            scaleX = s
                            scaleY = s
                            alpha = logoAlpha.value
                        }
                ) {
                    Surface(
                        shape = CircleShape,
                        color = Color.White.copy(alpha = 0.10f),
                        modifier = Modifier.size(214.dp)
                    ) {}

                    Surface(
                        shape = CircleShape,
                        color = PondDeep,
                        shadowElevation = 20.dp,
                        modifier = Modifier
                            .size(194.dp)
                            .border(
                                width = 4.dp,
                                brush = Brush.linearGradient(
                                    colors = listOf(FrogGold, PondLilyBright, FrogGold)
                                ),
                                shape = CircleShape
                            )
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_froggy_logo),
                            contentDescription = stringResource(R.string.profiles_emblem_description),
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxSize()
                                .clip(CircleShape)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(26.dp))

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.graphicsLayer { alpha = titleAlpha.value }
                ) {
                    Text(
                        text = stringResource(R.string.app_name).uppercase(),
                        style = MaterialTheme.typography.displayMedium.copy(
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 2.2.sp
                        ),
                        color = PondCream,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.testTag("loading_app_title")
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Surface(
                        shape = RoundedCornerShape(50),
                        color = Color.White.copy(alpha = 0.15f),
                        border = androidx.compose.foundation.BorderStroke(1.dp, PondCream.copy(alpha = 0.30f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Bolt,
                                contentDescription = null,
                                tint = FrogGold,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = stringResource(R.string.loading_tagline),
                                style = MaterialTheme.typography.titleSmall,
                                color = PondCream
                            )
                        }
                    }
                }
            }

            // Animated Lily-Pad Gloss Loading Bar
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 320.dp)
                    .graphicsLayer { alpha = titleAlpha.value },
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(13.dp)
                        .clip(RoundedCornerShape(50))
                        .background(Color.White.copy(alpha = 0.16f))
                        .border(1.dp, PondCream.copy(alpha = 0.22f), RoundedCornerShape(50))
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxHeight()
                            .fillMaxWidth()
                            .graphicsLayer {
                                transformOrigin = androidx.compose.ui.graphics.TransformOrigin(0f, 0.5f)
                                scaleX = progress.value.coerceIn(0.06f, 1f)
                            }
                            .clip(RoundedCornerShape(50))
                            .background(
                                Brush.horizontalGradient(
                                    colors = listOf(PondLilyBright, FrogGold)
                                )
                            )
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(5.dp)
                                .background(Color.White.copy(alpha = 0.32f))
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    LilyPadEmblemIcon(size = 15.dp, tint = PondLilyBright, showBloom = true)
                    Text(
                        text = stringResource(R.string.loading_status),
                        style = MaterialTheme.typography.labelLarge,
                        color = PondCream.copy(alpha = 0.90f),
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}
