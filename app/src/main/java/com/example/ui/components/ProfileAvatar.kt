package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.domain.frog.EquippedAccessories
import com.example.domain.frog.FrogAppearance

/**
 * Renders any Froggy Blitz modular frog character (including legacy avatar keys)
 * inside a bright sunlit pond medallion, optionally wearing its equipped accessories.
 */
@Composable
fun ProfileAvatar(
    avatarKey: String,
    size: Dp,
    modifier: Modifier = Modifier,
    equippedAccessories: EquippedAccessories = EquippedAccessories.EMPTY,
    borderColor: Color = Color.White,
    borderWidth: Dp = 3.dp,
    animateIdle: Boolean = false
) {
    val appearance = remember(avatarKey) { FrogAppearance.fromKey(avatarKey) }
    ProfileAvatar(
        appearance = appearance,
        size = size,
        modifier = modifier,
        equippedAccessories = equippedAccessories,
        borderColor = borderColor,
        borderWidth = borderWidth,
        animateIdle = animateIdle
    )
}

@Composable
fun ProfileAvatar(
    appearance: FrogAppearance,
    size: Dp,
    modifier: Modifier = Modifier,
    equippedAccessories: EquippedAccessories = EquippedAccessories.EMPTY,
    borderColor: Color = Color.White,
    borderWidth: Dp = 3.dp,
    animateIdle: Boolean = false
) {
    val badgeBg = Color(appearance.color.badgeBgHex)
    val bgBrush = Brush.radialGradient(
        colors = listOf(Color.White.copy(alpha = 0.85f), badgeBg)
    )

    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(bgBrush)
            .border(borderWidth, borderColor, CircleShape),
        contentAlignment = Alignment.Center
    ) {
        ModularFrogCanvas(
            appearance = appearance,
            equipped = equippedAccessories,
            showLilyPad = true,
            animateIdle = animateIdle,
            modifier = Modifier
                .fillMaxSize()
                .padding(size * 0.04f)
        )
    }
}
