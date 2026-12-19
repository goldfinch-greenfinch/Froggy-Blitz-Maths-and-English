package com.example.domain.gamification

import kotlin.math.hypot

/**
 * Active interactive care mode on the Pet Sanctuary stage.
 */
enum class PetCareMode {
    /** Default mode: rub fingers directly on the pet to cuddle & float love hearts. */
    PET,

    /** Drag the selected food treat toward the pet's mouth so it eagerly chomps it. */
    FEED,

    /** Interactive bath with both a draggable soapy sponge and a flexible shower hose. */
    WASH
}

/**
 * Active bath tool currently grabbed by the player in [PetCareMode.WASH].
 */
enum class WashTool {
    SPONGE,
    SHOWER_HOSE
}

/**
 * Pure, deterministic state snapshot for the two-tool interactive pet bath
 * (scrubbing soap suds with the sponge, then rinsing clean with the shower hose).
 */
data class PetWashProgress(
    val scrubAmount: Float = 0f,
    val sudsAmount: Float = 0f,
    val rinseAmount: Float = 0f
) {
    /** True once the pet has been lathered enough that rinsing with the shower hose is ready. */
    val readyToRinse: Boolean
        get() = sudsAmount >= PetCareInteraction.SUDS_READY_THRESHOLD

    /**
     * Combined 0..1 wash completion progress shown in the bath progress pill:
     * - If the player scrubs with the sponge, scrubbing fills the first 50% and rinsing the suds fills the remaining 50%.
     * - If the player goes straight to the shower hose without soap, rinsing alone can also progress smoothly to 100%.
     */
    val overallProgress: Float
        get() = if (scrubAmount > 0.05f) {
            ((scrubAmount.coerceIn(0f, 1f) * 0.5f) + (rinseAmount.coerceIn(0f, 1f) * 0.5f)).coerceIn(0f, 1f)
        } else {
            rinseAmount.coerceIn(0f, 1f)
        }

    /** True when the pet is freshly washed and ready to trigger a full Clean reward & shake-off! */
    val isBathComplete: Boolean
        get() = if (scrubAmount >= 0.25f) {
            rinseAmount >= 1f && sudsAmount <= 0.12f
        } else {
            rinseAmount >= 1f
        }
}

/**
 * Pure geometry and progression rules for interactive Pet Sanctuary gestures:
 * - Rubbing on the pet to accumulate cuddle warmth and emit love hearts
 * - Moving food close to the pet so it anticipates and eats the treat
 * - Scrubbing with the sponge to build soap suds, and aiming the shower hose spray to rinse suds off
 */
object PetCareInteraction {
    /** Total finger travel (in dp) over the pet required to complete one full cuddle reward. */
    const val PET_RUB_TARGET_DP = 145f

    /** Total sponge rub travel (in dp) over the pet to build a full coat of fluffy soap suds. */
    const val SPONGE_SCRUB_TARGET_DP = 175f

    /** Total shower-spray contact time (in seconds) over the pet to rinse off soap suds & sparkle. */
    const val SHOWER_RINSE_TARGET_SEC = 1.35f

    /** Shower-only wash duration (in seconds) if player skips sponge and just showers directly. */
    const val SHOWER_ONLY_TARGET_SEC = 1.95f

    /** Suds fraction at which the UI nudges the player to grab the shower hose and rinse. */
    const val SUDS_READY_THRESHOLD = 0.65f

    /**
     * Returns true when a touch/tool point lies within [hitRadiusPx] of the pet's center.
     */
    fun isPointNearPet(
        pointX: Float,
        pointY: Float,
        petCenterX: Float,
        petCenterY: Float,
        hitRadiusPx: Float
    ): Boolean {
        return hypot(pointX - petCenterX, pointY - petCenterY) <= hitRadiusPx
    }

    /**
     * Returns a 0..1 anticipation eagerness value as dragged food approaches the pet.
     * Returns 0 when farther than [awarenessRadiusPx], rising smoothly to 1 inside [eatRadiusPx].
     */
    fun foodEagerness(
        foodX: Float,
        foodY: Float,
        petCenterX: Float,
        petCenterY: Float,
        eatRadiusPx: Float,
        awarenessRadiusPx: Float
    ): Float {
        if (awarenessRadiusPx <= eatRadiusPx) return 0f
        val dist = hypot(foodX - petCenterX, foodY - petCenterY)
        return ((awarenessRadiusPx - dist) / (awarenessRadiusPx - eatRadiusPx)).coerceIn(0f, 1f)
    }

    /**
     * Returns true when the dragged food has entered the pet's eating zone.
     */
    fun shouldEatFood(
        foodX: Float,
        foodY: Float,
        petCenterX: Float,
        petCenterY: Float,
        eatRadiusPx: Float
    ): Boolean {
        return hypot(foodX - petCenterX, foodY - petCenterY) <= eatRadiusPx
    }

    /**
     * Advances rub-to-pet progress given finger travel [deltaDp] over the pet.
     * Returns a pair of (newProgress in 0..1, triggeredCuddle).
     */
    fun advancePetRub(currentProgress: Float, deltaDp: Float): Pair<Float, Boolean> {
        if (deltaDp <= 0f) return currentProgress.coerceIn(0f, 1f) to false
        val next = currentProgress.coerceIn(0f, 1f) + (deltaDp / PET_RUB_TARGET_DP)
        return if (next >= 1f) {
            0f to true
        } else {
            next to false
        }
    }

    /**
     * Advances sponge scrubbing progress given sponge travel [deltaDp] over the pet.
     * Builds both [PetWashProgress.scrubAmount] and clinging [PetWashProgress.sudsAmount].
     */
    fun applySpongeScrub(current: PetWashProgress, deltaDp: Float): PetWashProgress {
        if (deltaDp <= 0f) return current
        val gain = deltaDp / SPONGE_SCRUB_TARGET_DP
        return current.copy(
            scrubAmount = (current.scrubAmount + gain).coerceIn(0f, 1f),
            sudsAmount = (current.sudsAmount + gain * 1.15f).coerceIn(0f, 1f),
            // Scrubbing fresh soap onto a partially rinsed pet resets rinse slightly so rinsing feels real
            rinseAmount = (current.rinseAmount - gain * 0.35f).coerceIn(0f, 1f)
        )
    }

    /**
     * Checks whether the angled shower hose spray jet starting from the nozzle
     * hits the pet's body circle.
     *
     * The shower spray shoots downward and slightly left/right depending on [sprayDirX], [sprayDirY]
     * up to [sprayLengthPx] with a widening cone radius.
     */
    fun isShowerSprayHittingPet(
        nozzleX: Float,
        nozzleY: Float,
        sprayDirX: Float,
        sprayDirY: Float,
        sprayLengthPx: Float,
        petCenterX: Float,
        petCenterY: Float,
        petRadiusPx: Float
    ): Boolean {
        // Direct proximity to nozzle also counts as hitting the pet
        if (hypot(nozzleX - petCenterX, nozzleY - petCenterY) <= petRadiusPx * 1.15f) {
            return true
        }
        val dirLen = hypot(sprayDirX, sprayDirY)
        if (dirLen <= 0.001f || sprayLengthPx <= 0f) return false
        val ux = sprayDirX / dirLen
        val uy = sprayDirY / dirLen

        val relX = petCenterX - nozzleX
        val relY = petCenterY - nozzleY
        val along = relX * ux + relY * uy
        if (along < -petRadiusPx * 0.35f || along > sprayLengthPx + petRadiusPx * 0.55f) {
            return false
        }
        val clampedAlong = along.coerceIn(0f, sprayLengthPx)
        val closestX = nozzleX + ux * clampedAlong
        val closestY = nozzleY + uy * clampedAlong
        val perpDist = hypot(petCenterX - closestX, petCenterY - closestY)
        val coneHalfWidth = (clampedAlong / sprayLengthPx).coerceIn(0f, 1f) * (petRadiusPx * 0.65f)
        return perpDist <= (petRadiusPx * 1.05f + coneHalfWidth)
    }

    /**
     * Advances shower rinsing for [deltaSec] while the shower spray is hitting the pet.
     * Washes away clinging soap suds and fills [PetWashProgress.rinseAmount].
     */
    fun applyShowerRinse(current: PetWashProgress, deltaSec: Float): PetWashProgress {
        if (deltaSec <= 0f) return current
        val hasSoap = current.scrubAmount >= 0.25f
        val rinseRate = if (hasSoap) 1f / SHOWER_RINSE_TARGET_SEC else 1f / SHOWER_ONLY_TARGET_SEC
        val nextSuds = (current.sudsAmount - deltaSec * (1.25f / SHOWER_RINSE_TARGET_SEC)).coerceIn(0f, 1f)
        val nextRinse = (current.rinseAmount + deltaSec * rinseRate).coerceIn(0f, 1f)
        return current.copy(
            sudsAmount = nextSuds,
            rinseAmount = nextRinse
        )
    }

    /**
     * Computes visual mud visibility alpha (0..0.78) taking into account both base cleanliness
     * and live scrubbing/rinsing progress so dirt visibly washes away mid-bath!
     */
    fun effectiveMudAlpha(cleanliness: Int, washProgress: PetWashProgress): Float {
        if (cleanliness >= 68) return 0f
        val baseAlpha = ((68 - cleanliness) / 40f).coerceIn(0.18f, 0.78f)
        val washReduction = (washProgress.scrubAmount * 0.55f + washProgress.rinseAmount * 0.65f).coerceIn(0f, 1f)
        return (baseAlpha * (1f - washReduction)).coerceIn(0f, 0.78f)
    }
}
