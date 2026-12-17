package com.example.ui.components

import androidx.compose.ui.geometry.Rect
import com.example.domain.frog.FrogAppearance
import com.example.domain.frog.FrogBodyStyle
import com.example.domain.frog.FrogHeadStyle

/**
 * Single source of truth for anatomical dimensions and accessory attachment anchors
 * across all combinations of Head, Body, Leg, Eye, Mouth, and Texture styles.
 *
 * Keeps headgear seated cleanly atop the brow/eye domes, eyewear centered and sized
 * to the eye spread without nose-bridge overlap, neckwear scaled to torso width,
 * back gear anchored flush to the shoulder edge, and held items gripped by the front hand.
 */
internal data class FrogAnatomyMetrics(
    val headRect: Rect,
    val bodyRect: Rect,
    val outerEyeR: Float,
    val anchors: FrogAnchors
)

internal object FrogAnatomyRig {

    fun compute(
        appearance: FrogAppearance,
        ox: Float,
        oyShifted: Float,
        s: Float
    ): FrogAnatomyMetrics {
        val cx = ox + 0.50f * s

        val eyeYNorm = when (appearance.head) {
            FrogHeadStyle.BIG_EYED_TREE -> 0.282f
            FrogHeadStyle.ROUND_RAIN -> 0.386f
            FrogHeadStyle.SLEEPY_CHILL -> 0.340f
            FrogHeadStyle.HORNED_PACMAN -> 0.326f
            FrogHeadStyle.MOSSY_CREST -> 0.316f
            FrogHeadStyle.AXOLOTL_GILL -> 0.332f
            FrogHeadStyle.LONG_SNOUT -> 0.304f
            FrogHeadStyle.CROWNED_TOAD -> 0.318f
            FrogHeadStyle.CHEEKY_DART -> 0.314f
            FrogHeadStyle.CLASSIC_DOME -> 0.315f
            FrogHeadStyle.LOTUS_BLOOM -> 0.322f
            FrogHeadStyle.DRAGON_CREST -> 0.310f
            FrogHeadStyle.CELESTIAL_HALO -> 0.320f
        }

        val eyeSpreadNorm = when (appearance.head) {
            FrogHeadStyle.ROUND_RAIN -> 0.114f
            FrogHeadStyle.BIG_EYED_TREE -> 0.150f
            FrogHeadStyle.HORNED_PACMAN -> 0.148f
            FrogHeadStyle.CROWNED_TOAD -> 0.144f
            FrogHeadStyle.MOSSY_CREST -> 0.140f
            FrogHeadStyle.LONG_SNOUT -> 0.124f
            FrogHeadStyle.AXOLOTL_GILL -> 0.132f
            FrogHeadStyle.SLEEPY_CHILL -> 0.146f
            FrogHeadStyle.CHEEKY_DART -> 0.130f
            FrogHeadStyle.CLASSIC_DOME -> 0.136f
            FrogHeadStyle.LOTUS_BLOOM -> 0.134f
            FrogHeadStyle.DRAGON_CREST -> 0.142f
            FrogHeadStyle.CELESTIAL_HALO -> 0.138f
        }

        val outerEyeRNorm = when (appearance.head) {
            FrogHeadStyle.BIG_EYED_TREE -> 0.106f
            FrogHeadStyle.ROUND_RAIN -> 0f
            FrogHeadStyle.SLEEPY_CHILL -> 0.080f
            FrogHeadStyle.LONG_SNOUT -> 0.088f
            FrogHeadStyle.AXOLOTL_GILL -> 0.078f
            FrogHeadStyle.CHEEKY_DART -> 0.084f
            FrogHeadStyle.HORNED_PACMAN -> 0.092f
            FrogHeadStyle.CROWNED_TOAD -> 0.090f
            FrogHeadStyle.MOSSY_CREST -> 0.086f
            FrogHeadStyle.CLASSIC_DOME -> 0.088f
            FrogHeadStyle.LOTUS_BLOOM -> 0.082f
            FrogHeadStyle.DRAGON_CREST -> 0.094f
            FrogHeadStyle.CELESTIAL_HALO -> 0.087f
        }

        val headTopYNorm = when (appearance.head) {
            FrogHeadStyle.BIG_EYED_TREE -> 0.188f
            FrogHeadStyle.HORNED_PACMAN -> 0.236f
            FrogHeadStyle.SLEEPY_CHILL -> 0.252f
            FrogHeadStyle.ROUND_RAIN -> 0.292f
            FrogHeadStyle.MOSSY_CREST -> 0.228f
            FrogHeadStyle.AXOLOTL_GILL -> 0.244f
            FrogHeadStyle.LONG_SNOUT -> 0.214f
            FrogHeadStyle.CROWNED_TOAD -> 0.224f
            FrogHeadStyle.CHEEKY_DART -> 0.228f
            FrogHeadStyle.CLASSIC_DOME -> 0.226f
            FrogHeadStyle.LOTUS_BLOOM -> 0.232f
            FrogHeadStyle.DRAGON_CREST -> 0.218f
            FrogHeadStyle.CELESTIAL_HALO -> 0.230f
        }

        val headWidthScale = when (appearance.head) {
            FrogHeadStyle.HORNED_PACMAN -> 1.07f
            FrogHeadStyle.CROWNED_TOAD -> 1.05f
            FrogHeadStyle.SLEEPY_CHILL -> 1.06f
            FrogHeadStyle.MOSSY_CREST -> 1.02f
            FrogHeadStyle.CHEEKY_DART -> 1.01f
            FrogHeadStyle.CLASSIC_DOME -> 1.00f
            FrogHeadStyle.AXOLOTL_GILL -> 0.97f
            FrogHeadStyle.BIG_EYED_TREE -> 0.95f
            FrogHeadStyle.ROUND_RAIN -> 0.96f
            FrogHeadStyle.LONG_SNOUT -> 0.93f
            FrogHeadStyle.LOTUS_BLOOM -> 0.99f
            FrogHeadStyle.DRAGON_CREST -> 1.04f
            FrogHeadStyle.CELESTIAL_HALO -> 0.98f
        }

        val headRect = when (appearance.head) {
            FrogHeadStyle.ROUND_RAIN -> Rect(cx - 0.250f * s, oyShifted + 0.292f * s, cx + 0.250f * s, oyShifted + 0.560f * s)
            FrogHeadStyle.HORNED_PACMAN -> Rect(cx - 0.292f * s, oyShifted + 0.308f * s, cx + 0.292f * s, oyShifted + 0.556f * s)
            FrogHeadStyle.BIG_EYED_TREE -> Rect(cx - 0.236f * s, oyShifted + 0.306f * s, cx + 0.236f * s, oyShifted + 0.542f * s)
            FrogHeadStyle.MOSSY_CREST -> Rect(cx - 0.268f * s, oyShifted + 0.294f * s, cx + 0.268f * s, oyShifted + 0.552f * s)
            FrogHeadStyle.AXOLOTL_GILL -> Rect(cx - 0.254f * s, oyShifted + 0.304f * s, cx + 0.254f * s, oyShifted + 0.548f * s)
            FrogHeadStyle.LONG_SNOUT -> Rect(cx - 0.238f * s, oyShifted + 0.288f * s, cx + 0.238f * s, oyShifted + 0.556f * s)
            FrogHeadStyle.CROWNED_TOAD -> Rect(cx - 0.278f * s, oyShifted + 0.294f * s, cx + 0.278f * s, oyShifted + 0.554f * s)
            FrogHeadStyle.SLEEPY_CHILL -> Rect(cx - 0.286f * s, oyShifted + 0.316f * s, cx + 0.286f * s, oyShifted + 0.552f * s)
            FrogHeadStyle.CHEEKY_DART -> Rect(cx - 0.272f * s, oyShifted + 0.298f * s, cx + 0.272f * s, oyShifted + 0.554f * s)
            FrogHeadStyle.CLASSIC_DOME -> Rect(cx - 0.260f * s, oyShifted + 0.298f * s, cx + 0.260f * s, oyShifted + 0.550f * s)
            FrogHeadStyle.LOTUS_BLOOM -> Rect(cx - 0.258f * s, oyShifted + 0.300f * s, cx + 0.258f * s, oyShifted + 0.546f * s)
            FrogHeadStyle.DRAGON_CREST -> Rect(cx - 0.274f * s, oyShifted + 0.290f * s, cx + 0.274f * s, oyShifted + 0.558f * s)
            FrogHeadStyle.CELESTIAL_HALO -> Rect(cx - 0.252f * s, oyShifted + 0.296f * s, cx + 0.252f * s, oyShifted + 0.546f * s)
        }

        val bodyRect = bodyBoundsFor(ox, oyShifted, s, appearance.body)

        val neckWidthScale = when (appearance.body) {
            FrogBodyStyle.WIDE_BULLFROG -> 1.12f
            FrogBodyStyle.MOSSY_HUNCH -> 1.10f
            FrogBodyStyle.ROUND_CHUBBY -> 1.08f
            FrogBodyStyle.CRYSTAL_SHELL -> 1.06f
            FrogBodyStyle.BUBBLE_SAC -> 1.05f
            FrogBodyStyle.ROYAL_PUFF -> 1.04f
            FrogBodyStyle.PLUMP_PEAR -> 1.00f
            FrogBodyStyle.ASTRAL_CLOAK -> 0.94f
            FrogBodyStyle.SLEEK_ATHLETIC -> 0.90f
            FrogBodyStyle.TINY_TADPOLE -> 0.85f
            FrogBodyStyle.LONG_DART -> 0.86f
        }

        val backSpreadOffsetNorm = when (appearance.body) {
            FrogBodyStyle.MOSSY_HUNCH -> 0.036f
            FrogBodyStyle.WIDE_BULLFROG -> 0.034f
            FrogBodyStyle.ROUND_CHUBBY -> 0.028f
            FrogBodyStyle.CRYSTAL_SHELL -> 0.024f
            FrogBodyStyle.BUBBLE_SAC -> 0.014f
            FrogBodyStyle.ROYAL_PUFF -> 0.012f
            FrogBodyStyle.PLUMP_PEAR -> 0.0f
            FrogBodyStyle.ASTRAL_CLOAK -> -0.010f
            FrogBodyStyle.SLEEK_ATHLETIC -> -0.020f
            FrogBodyStyle.TINY_TADPOLE -> -0.026f
            FrogBodyStyle.LONG_DART -> -0.024f
        }

        val heldHandXNorm = when (appearance.body) {
            FrogBodyStyle.MOSSY_HUNCH -> 0.752f
            FrogBodyStyle.WIDE_BULLFROG -> 0.754f
            FrogBodyStyle.ROUND_CHUBBY -> 0.748f
            FrogBodyStyle.CRYSTAL_SHELL -> 0.740f
            FrogBodyStyle.BUBBLE_SAC -> 0.730f
            FrogBodyStyle.ROYAL_PUFF -> 0.726f
            FrogBodyStyle.PLUMP_PEAR -> 0.716f
            FrogBodyStyle.ASTRAL_CLOAK -> 0.706f
            FrogBodyStyle.SLEEK_ATHLETIC -> 0.694f
            FrogBodyStyle.TINY_TADPOLE -> 0.684f
            FrogBodyStyle.LONG_DART -> 0.688f
        }

        val heldHandYNorm = when (appearance.body) {
            FrogBodyStyle.TINY_TADPOLE -> 0.748f
            FrogBodyStyle.ASTRAL_CLOAK -> 0.750f
            else -> 0.758f
        }

        val neckY = oyShifted + 0.515f * s

        val anchors = FrogAnchors(
            ox = ox,
            oy = oyShifted,
            s = s,
            headTopY = oyShifted + headTopYNorm * s,
            eyeY = oyShifted + eyeYNorm * s,
            eyeSpreadX = eyeSpreadNorm * s,
            neckY = neckY,
            backCenterY = oyShifted + 0.635f * s,
            heldHandX = ox + heldHandXNorm * s,
            heldHandY = oyShifted + heldHandYNorm * s,
            headWidthScale = headWidthScale,
            neckWidthScale = neckWidthScale,
            backSpreadOffset = backSpreadOffsetNorm * s
        )

        return FrogAnatomyMetrics(
            headRect = headRect,
            bodyRect = bodyRect,
            outerEyeR = outerEyeRNorm * s,
            anchors = anchors
        )
    }

    fun bodyBoundsFor(ox: Float, oy: Float, s: Float, style: FrogBodyStyle): Rect {
        val cx = ox + 0.50f * s
        return when (style) {
            FrogBodyStyle.PLUMP_PEAR -> Rect(cx - 0.222f * s, oy + 0.488f * s, cx + 0.222f * s, oy + 0.828f * s)
            FrogBodyStyle.ROUND_CHUBBY -> Rect(cx - 0.272f * s, oy + 0.480f * s, cx + 0.272f * s, oy + 0.840f * s)
            FrogBodyStyle.SLEEK_ATHLETIC -> Rect(cx - 0.194f * s, oy + 0.486f * s, cx + 0.194f * s, oy + 0.818f * s)
            FrogBodyStyle.WIDE_BULLFROG -> Rect(cx - 0.278f * s, oy + 0.490f * s, cx + 0.278f * s, oy + 0.826f * s)
            FrogBodyStyle.TINY_TADPOLE -> Rect(cx - 0.172f * s, oy + 0.502f * s, cx + 0.172f * s, oy + 0.798f * s)
            FrogBodyStyle.ROYAL_PUFF -> Rect(cx - 0.244f * s, oy + 0.482f * s, cx + 0.244f * s, oy + 0.834f * s)
            FrogBodyStyle.LONG_DART -> Rect(cx - 0.174f * s, oy + 0.482f * s, cx + 0.174f * s, oy + 0.826f * s)
            FrogBodyStyle.MOSSY_HUNCH -> Rect(cx - 0.276f * s, oy + 0.484f * s, cx + 0.276f * s, oy + 0.832f * s)
            FrogBodyStyle.BUBBLE_SAC -> Rect(cx - 0.240f * s, oy + 0.488f * s, cx + 0.240f * s, oy + 0.832f * s)
            FrogBodyStyle.CRYSTAL_SHELL -> Rect(cx - 0.256f * s, oy + 0.484f * s, cx + 0.256f * s, oy + 0.830f * s)
            FrogBodyStyle.ASTRAL_CLOAK -> Rect(cx - 0.206f * s, oy + 0.480f * s, cx + 0.206f * s, oy + 0.814f * s)
        }
    }
}
