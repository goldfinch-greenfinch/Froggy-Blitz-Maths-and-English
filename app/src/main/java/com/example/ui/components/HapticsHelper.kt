package com.example.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.hapticfeedback.HapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback

/**
 * Lightweight, child-friendly tactile feedback wrapper across keypads, encounters,
 * stamp slams, and pet care. Uses Compose's built-in HapticFeedback (no VIBRATE permission required).
 */
class FroggyHaptics(private val haptic: HapticFeedback) {
    fun tap() = haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
    fun confirm() = haptic.performHapticFeedback(HapticFeedbackType.LongPress)
    fun errorBump() = haptic.performHapticFeedback(HapticFeedbackType.LongPress)
    fun tileSnap() = haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
    fun rewardSlam() = haptic.performHapticFeedback(HapticFeedbackType.LongPress)
    fun success() = confirm()
    fun wrong() = errorBump()
}

@Composable
fun rememberFroggyHaptics(): FroggyHaptics {
    val haptic = LocalHapticFeedback.current
    return remember(haptic) { FroggyHaptics(haptic) }
}
