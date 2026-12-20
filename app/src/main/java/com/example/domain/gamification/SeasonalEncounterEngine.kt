package com.example.domain.gamification

import com.example.domain.frog.AccessoryCatalog
import com.example.domain.frog.FrogAccessory
import kotlin.random.Random

/**
 * Guaranteed festive reward tucked inside a seasonal pond encounter
 * (Christmas Cracker, Easter Egg, Valentine's Love Letter, Heart-aversary Keepsake Box,
 * or Halloween Trick-or-Treat Pumpkin).
 */
sealed interface SeasonalEncounterPrize {
    data class GoldStars(val amount: Int) : SeasonalEncounterPrize
    data class Key(val count: Int = 1) : SeasonalEncounterPrize
    data class Accessory(val accessory: FrogAccessory) : SeasonalEncounterPrize
    data class PetFood(val food: PetFoodItem) : SeasonalEncounterPrize
    data class Stamp(
        val stamp: FrogStamp,
        val isDuplicate: Boolean,
        val duplicateBonusStars: Int
    ) : SeasonalEncounterPrize
}

/**
 * Copy, theme palette, and festive jokes/notes for each UK holiday's interactive encounter.
 */
data class SeasonalEncounterSpec(
    val season: SeasonalEvent,
    val gameTitle: String,
    val badgeLabel: String,
    val closedTitle: String,
    val closedSubtitle: String,
    val openButtonLabel: String,
    val openedTitle: String,
    val backdropScrimHex: Long,
    val cardGlowHex: Long,
    val festiveNotes: List<String>
)

object SeasonalEncounterEngine {

    /**
     * Exact probability weight (out of 100) for a seasonal encounter during an active UK holiday.
     * Kept at 10% while every standard encounter is 11%–12%, so seasonal encounters are never
     * more common than any regular encounter.
     */
    const val SEASONAL_ENCOUNTER_WEIGHT_PERCENT: Int = 10

    fun specFor(season: SeasonalEvent): SeasonalEncounterSpec = when (season) {
        SeasonalEvent.VALENTINES -> SeasonalEncounterSpec(
            season = SeasonalEvent.VALENTINES,
            gameTitle = "Valentine's Love Letter",
            badgeLabel = "VALENTINE'S SURPRISE!",
            closedTitle = "Unseal the Love Letter!",
            closedSubtitle = "Tap the rosy wax heart seal to open your Valentine's pond note & prize!",
            openButtonLabel = "Unseal Love Letter!",
            openedTitle = "Love Letter Opened!",
            backdropScrimHex = 0xFF2B0A1A,
            cardGlowHex = 0xFFFFD6E7,
            festiveNotes = listOf(
                "Roses are red, lily pads are green — you're the cleverest frog we've ever seen!",
                "Hoppily ever after! Sending warm rosy pond wishes your way!",
                "You're toad-ally brilliant — happy Valentine's Day from the pond!"
            )
        )
        SeasonalEvent.EASTER -> SeasonalEncounterSpec(
            season = SeasonalEvent.EASTER,
            gameTitle = "Easter Surprise Egg",
            badgeLabel = "EASTER SURPRISE!",
            closedTitle = "Crack Open the Easter Egg!",
            closedSubtitle = "Tap the painted spring egg to crack it open and find a meadow surprise!",
            openButtonLabel = "Crack Open Egg!",
            openedTitle = "Easter Egg Hatched!",
            backdropScrimHex = 0xFF1A1330,
            cardGlowHex = 0xFFF2E8FF,
            festiveNotes = listOf(
                "Why did the Easter frog hop so high? To reach the top-shelf chocolate flies!",
                "Egg-cellent work! Spring daffodils and sunny surprises for your frog!",
                "Hoppy Easter! Something egg-stra special was tucked in the meadow!"
            )
        )
        SeasonalEvent.HEART_AVERSARY -> SeasonalEncounterSpec(
            season = SeasonalEvent.HEART_AVERSARY,
            gameTitle = "Heart-aversary Keepsake Box",
            badgeLabel = "HEART-AVERSARY SURPRISE!",
            closedTitle = "Open the Keepsake Box!",
            closedSubtitle = "Untie the golden ribbon and lift the twin-heart lid for a June surprise!",
            openButtonLabel = "Open Keepsake Box!",
            openedTitle = "Keepsake Box Opened!",
            backdropScrimHex = 0xFF2B0E1E,
            cardGlowHex = 0xFFFFE5B8,
            festiveNotes = listOf(
                "Two hearts, one pond — celebrating all your brilliant leaps!",
                "Golden June sunshine and double-heart cheer for a super pond explorer!",
                "A sparkling Heart-aversary treasure made specially for your frog!"
            )
        )
        SeasonalEvent.HALLOWEEN -> SeasonalEncounterSpec(
            season = SeasonalEvent.HALLOWEEN,
            gameTitle = "Trick-or-Treat Pumpkin",
            badgeLabel = "HALLOWEEN SURPRISE!",
            closedTitle = "Open the Glowing Pumpkin!",
            closedSubtitle = "Lift the friendly jack-o'-lantern lid to uncover a spooky pond treat!",
            openButtonLabel = "Open Pumpkin Lid!",
            openedTitle = "Spooky Treat Found!",
            backdropScrimHex = 0xFF160B29,
            cardGlowHex = 0xFFFFE0B5,
            festiveNotes = listOf(
                "What's a frog's favourite Halloween treat? Croak-olate!",
                "Boo! No tricks here — just a glowing pumpkin packed with pond treats!",
                "Spook-tacular hopping beneath the bright harvest moon!"
            )
        )
        SeasonalEvent.CHRISTMAS, SeasonalEvent.NONE -> SeasonalEncounterSpec(
            season = SeasonalEvent.CHRISTMAS,
            gameTitle = "Christmas Cracker",
            badgeLabel = "CHRISTMAS SURPRISE!",
            closedTitle = "Pull the Christmas Cracker!",
            closedSubtitle = "Give the festive cracker a big tug for a BANG, a frog joke, and a prize!",
            openButtonLabel = "Pull Cracker!",
            openedTitle = "BANG! Cracker Snapped!",
            backdropScrimHex = 0xFF0A2033,
            cardGlowHex = 0xFFFFE0E0,
            festiveNotes = listOf(
                "What does a frog put on its Christmas tree? Ribbit-ing tinsel!",
                "What do snowmen and frogs have in common? They both love a chilly leap!",
                "Why did Santa bring a lily pad? For his froggy elves to hop on!"
            )
        )
    }

    fun pickFestiveNote(season: SeasonalEvent, rng: Random = Random.Default): String {
        val notes = specFor(season).festiveNotes
        return notes[rng.nextInt(notes.size)]
    }

    /**
     * Rolls a balanced festive reward for an active holiday seasonal encounter.
     * Offers a real chance to unwrap one of that season's unowned festive accessories,
     * plus Gold Stars, Pond Keys, Specialty Pet Food, or a Frog Stamp.
     */
    fun rollSeasonalPrize(
        season: SeasonalEvent,
        ownedAccessoryIds: Set<String> = emptySet(),
        ownedStampIds: Set<String> = emptySet(),
        ownedFoodIds: Set<String> = emptySet(),
        ownedCritterIds: Set<String> = emptySet(),
        rng: Random = Random.Default
    ): SeasonalEncounterPrize {
        val unownedSeasonalGear = AccessoryCatalog
            .seasonalAccessoriesFor(season)
            .filter { it.id !in ownedAccessoryIds }

        val roll = rng.nextInt(100)
        return if (unownedSeasonalGear.isNotEmpty()) {
            when {
                roll < 24 -> SeasonalEncounterPrize.Accessory(
                    unownedSeasonalGear[rng.nextInt(unownedSeasonalGear.size)]
                )
                roll < 62 -> SeasonalEncounterPrize.GoldStars(
                    WorldEncounterEngine.rollWeightedGold(min = 16, max = 38, rng = rng)
                )
                roll < 78 -> SeasonalEncounterPrize.Key(
                    count = if (rng.nextInt(4) == 0) 2 else 1
                )
                roll < 90 -> {
                    val food = PetFoodCatalog.rollUnownedFood(
                        ownedFoodIds = ownedFoodIds,
                        ownedCritterIds = ownedCritterIds,
                        maxRarity = CollectibleRarity.EPIC,
                        rng = rng
                    )
                    if (food != null) {
                        SeasonalEncounterPrize.PetFood(food)
                    } else {
                        SeasonalEncounterPrize.GoldStars(
                            WorldEncounterEngine.rollWeightedGold(min = 20, max = 34, rng = rng)
                        )
                    }
                }
                else -> rollSeasonalStamp(ownedStampIds, rng)
            }
        } else {
            when {
                roll < 52 -> SeasonalEncounterPrize.GoldStars(
                    WorldEncounterEngine.rollWeightedGold(min = 18, max = 42, rng = rng)
                )
                roll < 72 -> SeasonalEncounterPrize.Key(
                    count = if (rng.nextInt(4) == 0) 2 else 1
                )
                roll < 88 -> {
                    val food = PetFoodCatalog.rollUnownedFood(
                        ownedFoodIds = ownedFoodIds,
                        ownedCritterIds = ownedCritterIds,
                        maxRarity = CollectibleRarity.EPIC,
                        rng = rng
                    )
                    if (food != null) {
                        SeasonalEncounterPrize.PetFood(food)
                    } else {
                        SeasonalEncounterPrize.GoldStars(
                            WorldEncounterEngine.rollWeightedGold(min = 22, max = 36, rng = rng)
                        )
                    }
                }
                else -> rollSeasonalStamp(ownedStampIds, rng)
            }
        }
    }

    private fun rollSeasonalStamp(
        ownedStampIds: Set<String>,
        rng: Random
    ): SeasonalEncounterPrize.Stamp {
        val canonicalOwned = ownedStampIds.map(FrogStampCatalog::canonicalId).toSet()
        val stamp = FrogStampCatalog.rollStamp(
            ownedStampIds = canonicalOwned,
            boostedRarity = false,
            rng = rng
        )
        val isDup = stamp.id in canonicalOwned
        return SeasonalEncounterPrize.Stamp(
            stamp = stamp,
            isDuplicate = isDup,
            duplicateBonusStars = if (isDup) stamp.rarity.duplicateBonusStars else 0
        )
    }
}
