package com.example.domain.gamification

/**
 * Identifies every score-tracked interactive amphibian mini-game in Froggy Blitz.
 */
enum class MiniGameId(
    val id: String,
    val displayName: String,
    val shortTitle: String,
    val scoreUnit: String,
    val detailUnitSingular: String,
    val detailUnitPlural: String,
    val accentHex: Long,
    val softBgHex: Long,
    val onSoftTextHex: Long
) {
    FLY_FRENZY(
        id = "fly_frenzy",
        displayName = "Fly Frenzy",
        shortTitle = "Fly Frenzy",
        scoreUnit = "★",
        detailUnitSingular = "fly",
        detailUnitPlural = "flies",
        accentHex = 0xFF169859,
        softBgHex = 0xFFD9F7E8,
        onSoftTextHex = 0xFF0A5C34
    ),
    FROGSPAWN_DEFENCE(
        id = "frogspawn_defence",
        displayName = "Pond Frogspawn Defence",
        shortTitle = "Pond Defence",
        scoreUnit = "Gold",
        detailUnitSingular = "egg saved",
        detailUnitPlural = "eggs saved",
        accentHex = 0xFF2196D3,
        softBgHex = 0xFFDCF2FC,
        onSoftTextHex = 0xFF0B4F78
    ),
    TADPOLE_DASH(
        id = "tadpole_dash",
        displayName = "Tadpole Dash",
        shortTitle = "Tadpole Dash",
        scoreUnit = "★",
        detailUnitSingular = "gem",
        detailUnitPlural = "gems",
        accentHex = 0xFF009688,
        softBgHex = 0xFFD8F5F0,
        onSoftTextHex = 0xFF06544D
    ),
    CROAK_CHORUS(
        id = "croak_chorus",
        displayName = "Croak Chorus",
        shortTitle = "Croak Chorus",
        scoreUnit = "★",
        detailUnitSingular = "round",
        detailUnitPlural = "rounds",
        accentHex = 0xFF7B4FD6,
        softBgHex = 0xFFEDE6FC,
        onSoftTextHex = 0xFF47218C
    ),
    LILY_PAD_LEAP(
        id = "lily_pad_leap",
        displayName = "Lily Pad Leap",
        shortTitle = "Lily Leap",
        scoreUnit = "★",
        detailUnitSingular = "pad",
        detailUnitPlural = "pads",
        accentHex = 0xFF2EA44F,
        softBgHex = 0xFFDCF7E3,
        onSoftTextHex = 0xFF0E5A27
    ),
    PEBBLE_SKIM(
        id = "pebble_skim",
        displayName = "Pebble Skim",
        shortTitle = "Pebble Skim",
        scoreUnit = "★",
        detailUnitSingular = "skip",
        detailUnitPlural = "skips",
        accentHex = 0xFF0288D1,
        softBgHex = 0xFFD9F1FC,
        onSoftTextHex = 0xFF064C78
    ),
    FIREFLY_CONNECT(
        id = "firefly_connect",
        displayName = "Firefly Connect",
        shortTitle = "Fireflies",
        scoreUnit = "★",
        detailUnitSingular = "chain",
        detailUnitPlural = "chains",
        accentHex = 0xFFD99000,
        softBgHex = 0xFFFFF2CC,
        onSoftTextHex = 0xFF6B4600
    );

    fun formatScore(score: Int): String =
        if (scoreUnit == "★") "$score ★" else "$score $scoreUnit"

    fun formatDetail(value: Int): String =
        "$value ${if (value == 1) detailUnitSingular else detailUnitPlural}"

    companion object {
        fun fromId(raw: String): MiniGameId? =
            entries.firstOrNull { it.id.equals(raw.trim(), ignoreCase = true) }
    }
}

data class MiniGameStatSnapshot(
    val gameId: MiniGameId,
    val highScore: Int = 0,
    val lastScore: Int = 0,
    val totalPlays: Int = 0,
    val totalStarsEarned: Int = 0,
    val bestDetailValue: Int = 0,
    val lastPlayedAt: Long = 0L,
    val highScoreAchievedAt: Long = 0L
)

data class MiniGameRecordOutcome(
    val updated: MiniGameStatSnapshot,
    val isNewHighScore: Boolean,
    val previousHighScore: Int
)

/**
 * Pure domain logic for computing updated high-score records every time a player
 * finishes an amphibian mini-game.
 */
object MiniGameStatsEngine {

    fun recordPlay(
        existing: MiniGameStatSnapshot?,
        gameId: MiniGameId,
        score: Int,
        starsEarned: Int,
        detailValue: Int,
        nowMs: Long = System.currentTimeMillis()
    ): MiniGameRecordOutcome {
        val safeScore = score.coerceAtLeast(0)
        val safeStars = starsEarned.coerceAtLeast(0)
        val safeDetail = detailValue.coerceAtLeast(0)

        val previousHigh = existing?.highScore ?: 0
        val isNewHigh = safeScore > 0 && (existing == null || safeScore > previousHigh)
        val nextHigh = maxOf(previousHigh, safeScore)
        val nextHighAt = if (isNewHigh) nowMs else (existing?.highScoreAchievedAt ?: 0L)
        val nextBestDetail = maxOf(existing?.bestDetailValue ?: 0, safeDetail)

        val updated = MiniGameStatSnapshot(
            gameId = gameId,
            highScore = nextHigh,
            lastScore = safeScore,
            totalPlays = (existing?.totalPlays ?: 0) + 1,
            totalStarsEarned = (existing?.totalStarsEarned ?: 0) + safeStars,
            bestDetailValue = nextBestDetail,
            lastPlayedAt = nowMs,
            highScoreAchievedAt = nextHighAt
        )
        return MiniGameRecordOutcome(
            updated = updated,
            isNewHighScore = isNewHigh,
            previousHighScore = previousHigh
        )
    }
}
