package com.example.ui.components

import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Live measured width of the persistent top-right Star/Key HUD pill.
 * Screens use this instead of hardcoded `padding(end = 152–196.dp)` so headers
 * always stay cleanly beside the HUD on every screen width and font scale.
 */
val LocalTopRightHudWidth = compositionLocalOf<Dp> { 0.dp }
