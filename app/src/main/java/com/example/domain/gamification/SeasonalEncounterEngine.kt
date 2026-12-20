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
        SeasonalEvent.NEW_YEAR -> SeasonalEncounterSpec(
            season = SeasonalEvent.NEW_YEAR,
            gameTitle = "New Year's Party Popper",
            badgeLabel = "NEW YEAR SURPRISE!",
            closedTitle = "Pop the New Year's Popper!",
            closedSubtitle = "Pull the golden string to blast midnight confetti and a sparkling pond prize!",
            openButtonLabel = "Pop Party Popper!",
            openedTitle = "Happy New Year! POP!",
            backdropScrimHex = 0xFF0A1438,
            cardGlowHex = 0xFFFFE599,
            festiveNotes = listOf(
                "3... 2... 1... RIBBIT! Wishing you a leap-tastic brand-new year!",
                "What's a frog's New Year's resolution? To jump to even bigger challenges!",
                "Midnight fireworks and golden stars — cheers to a brilliant year ahead!"
            )
        )
        SeasonalEvent.CHINESE_NEW_YEAR -> SeasonalEncounterSpec(
            season = SeasonalEvent.CHINESE_NEW_YEAR,
            gameTitle = "Lucky Red Envelope",
            badgeLabel = "LUNAR NEW YEAR SURPRISE!",
            closedTitle = "Open the Lucky Red Envelope!",
            closedSubtitle = "Unfasten the golden seal on your festive red envelope for good fortune!",
            openButtonLabel = "Open Red Envelope!",
            openedTitle = "Lucky Fortune Revealed!",
            backdropScrimHex = 0xFF2E0808,
            cardGlowHex = 0xFFFFD699,
            festiveNotes = listOf(
                "Gong Xi Fa Cai! May golden lanterns light every hop you take!",
                "Why did the frog cheer at the dragon dance? It loved the leaping rhythm!",
                "Red lanterns glowing bright — wishing you joy, wisdom, and lucky leaps!"
            )
        )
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
        SeasonalEvent.RAMADAN -> SeasonalEncounterSpec(
            season = SeasonalEvent.RAMADAN,
            gameTitle = "Glowing Ramadan Lantern",
            badgeLabel = "RAMADAN SURPRISE!",
            closedTitle = "Light the Fanoos Lantern!",
            closedSubtitle = "Tap the brass lantern door to fill the moonlit pond with warm starlight!",
            openButtonLabel = "Light the Lantern!",
            openedTitle = "Lantern Shining Bright!",
            backdropScrimHex = 0xFF0A1636,
            cardGlowHex = 0xFFFFE6A3,
            festiveNotes = listOf(
                "Ramadan Mubarak! May crescent moonlight and kind wishes brighten your pond!",
                "Beneath a sky of twinkling stars, every thoughtful leap shines like gold!",
                "Warm lantern light and sweet crescent wishes for a peaceful evening!"
            )
        )
        SeasonalEvent.ST_PATRICKS -> SeasonalEncounterSpec(
            season = SeasonalEvent.ST_PATRICKS,
            gameTitle = "Lucky Pot of Gold",
            badgeLabel = "ST. PATRICK'S SURPRISE!",
            closedTitle = "Peek in the Pot of Gold!",
            closedSubtitle = "Tap the shamrock cauldron at rainbow's end to shower the pond in luck!",
            openButtonLabel = "Open Pot of Gold!",
            openedTitle = "Rainbow Gold Found!",
            backdropScrimHex = 0xFF072916,
            cardGlowHex = 0xFFC8F7D6,
            festiveNotes = listOf(
                "Why are frogs so lucky on St. Patrick's Day? They're already wearing green!",
                "At the end of the rainbow sits a clever frog with a pot of shiny stars!",
                "Top o' the lily pad to you! Four-leaf clover luck for every question!"
            )
        )
        SeasonalEvent.HOLI -> SeasonalEncounterSpec(
            season = SeasonalEvent.HOLI,
            gameTitle = "Holi Colour Powder Pot",
            badgeLabel = "HOLI SURPRISE!",
            closedTitle = "Burst the Colour Pot!",
            closedSubtitle = "Tap the festival pot to splash bright spring colours across the pond!",
            openButtonLabel = "Splash the Colours!",
            openedTitle = "Happy Holi! Colour Splash!",
            backdropScrimHex = 0xFF2B0A2B,
            cardGlowHex = 0xFFFFCCF2,
            festiveNotes = listOf(
                "Happy Holi! Pink, turquoise, and sunny yellow make the brightest frog splash!",
                "What's a frog's favourite festival colour? Every colour of the spring rainbow!",
                "Spring has bloomed with joyful colour — hop right into the celebration!"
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
        SeasonalEvent.SUMMER_SOLSTICE -> SeasonalEncounterSpec(
            season = SeasonalEvent.SUMMER_SOLSTICE,
            gameTitle = "Midsummer Sunburst Dial",
            badgeLabel = "SUMMER SOLSTICE SURPRISE!",
            closedTitle = "Awaken the Sunburst Dial!",
            closedSubtitle = "Spin the golden midsummer sundial to release the brightest day's treasure!",
            openButtonLabel = "Awaken Sundial!",
            openedTitle = "Midsummer Sun Shining!",
            backdropScrimHex = 0xFF2E1A04,
            cardGlowHex = 0xFFFFEA99,
            festiveNotes = listOf(
                "Happy Summer Solstice! The longest, sunniest day for mega frog hops!",
                "Golden rays and blooming sunflowers — soak up that midsummer magic!",
                "Why do frogs love the Summer Solstice? Extra hours of sunny lily-pad lounging!"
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
        SeasonalEvent.SUMMER_CARNIVAL -> SeasonalEncounterSpec(
            season = SeasonalEvent.SUMMER_CARNIVAL,
            gameTitle = "Beach Treasure Shell",
            badgeLabel = "SUMMER CARNIVAL SURPRISE!",
            closedTitle = "Open the Treasure Shell!",
            closedSubtitle = "Tap the sparkling coral seashell to discover a sunny seaside prize!",
            openButtonLabel = "Open Seashell!",
            openedTitle = "Seaside Pearl Found!",
            backdropScrimHex = 0xFF062936,
            cardGlowHex = 0xFFB8F2FF,
            festiveNotes = listOf(
                "Splish, splash! What did the ocean say to the frog? Nothing, it just waved!",
                "Sunny skies, warm sand, and cool ice lollies — summer carnival fun!",
                "Shell-ebrate good times! A shining seaside treasure just washed ashore!"
            )
        )
        SeasonalEvent.MID_AUTUMN -> SeasonalEncounterSpec(
            season = SeasonalEvent.MID_AUTUMN,
            gameTitle = "Golden Mooncake Tin",
            badgeLabel = "MID-AUTUMN SURPRISE!",
            closedTitle = "Lift the Mooncake Tin Lid!",
            closedSubtitle = "Open the jade & gold mooncake tin beneath the bright harvest moon!",
            openButtonLabel = "Open Mooncake Tin!",
            openedTitle = "Harvest Moon Treat Found!",
            backdropScrimHex = 0xFF141236,
            cardGlowHex = 0xFFFFE5A8,
            festiveNotes = listOf(
                "Happy Mid-Autumn Festival! The full harvest moon is smiling down on your pond!",
                "Why did the frog gaze at the autumn moon? To wave at the Jade Rabbit!",
                "Glowing paper lanterns and sweet golden mooncakes for a super learner!"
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
        SeasonalEvent.BONFIRE_NIGHT -> SeasonalEncounterSpec(
            season = SeasonalEvent.BONFIRE_NIGHT,
            gameTitle = "Bonfire Crackle Rocket",
            badgeLabel = "BONFIRE NIGHT SURPRISE!",
            closedTitle = "Launch the Pond Rocket!",
            closedSubtitle = "Tap the sparkling firework rocket for a dazzling sky burst and prize!",
            openButtonLabel = "Launch Rocket!",
            openedTitle = "WHOOSH! Sky Burst!",
            backdropScrimHex = 0xFF120C2B,
            cardGlowHex = 0xFFFFCC99,
            festiveNotes = listOf(
                "Remember, remember the fifth of November — frog fireworks and cosy sparklers!",
                "Ooh! Aah! Your brilliant answers light up the sky brighter than any rocket!",
                "Crackling bonfires and starry sparks — wrap up warm and hop on!"
            )
        )
        SeasonalEvent.DIWALI -> SeasonalEncounterSpec(
            season = SeasonalEvent.DIWALI,
            gameTitle = "Glowing Diwali Diya",
            badgeLabel = "DIWALI SURPRISE!",
            closedTitle = "Light the Diwali Diya!",
            closedSubtitle = "Tap the painted clay lamp to kindle a golden Diwali flame and prize!",
            openButtonLabel = "Light the Diya!",
            openedTitle = "Happy Diwali! Flame Lit!",
            backdropScrimHex = 0xFF2E1208,
            cardGlowHex = 0xFFFFDF99,
            festiveNotes = listOf(
                "Happy Diwali! May glowing diyas and marigold garlands fill your pond with light!",
                "Bright rangoli colours and sparkling golden lamps celebrate your clever leaps!",
                "Festival of Lights magic — your learning shines brighter every single day!"
            )
        )
        SeasonalEvent.THANKSGIVING -> SeasonalEncounterSpec(
            season = SeasonalEvent.THANKSGIVING,
            gameTitle = "Harvest Cornucopia Basket",
            badgeLabel = "THANKSGIVING SURPRISE!",
            closedTitle = "Open the Harvest Basket!",
            closedSubtitle = "Tap the golden cornucopia to spill out autumn treats and a festive reward!",
            openButtonLabel = "Open Harvest Basket!",
            openedTitle = "Harvest Bounty Shared!",
            backdropScrimHex = 0xFF2B1408,
            cardGlowHex = 0xFFFFDFB5,
            festiveNotes = listOf(
                "Happy Thanksgiving! We're toad-ally thankful for a curious learner like you!",
                "Crisp maple leaves, rosy apples, and cosy autumn cheer across the pond!",
                "A basket brimming with autumn gratitude and sparkling golden stars!"
            )
        )
        SeasonalEvent.WINTER_SOLSTICE -> SeasonalEncounterSpec(
            season = SeasonalEvent.WINTER_SOLSTICE,
            gameTitle = "Aurora Crystal Snow Globe",
            badgeLabel = "WINTER SOLSTICE SURPRISE!",
            closedTitle = "Shake the Aurora Snow Globe!",
            closedSubtitle = "Tap the frosted crystal globe to summon shimmering northern lights!",
            openButtonLabel = "Shake Snow Globe!",
            openedTitle = "Northern Lights Aglow!",
            backdropScrimHex = 0xFF071B2E,
            cardGlowHex = 0xFFB8F5EA,
            festiveNotes = listOf(
                "Happy Winter Solstice! Beneath dancing aurora ribbons, brighter days begin!",
                "Frosted pines and crystal snow — your frog's spirit keeps the pond cosy!",
                "Shimmering northern lights shine down to celebrate your winter wisdom!"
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
                roll < 56 -> SeasonalEncounterPrize.GoldStars(
                    WorldEncounterEngine.rollWeightedGold(min = 16, max = 38, rng = rng)
                )
                roll < 70 -> SeasonalEncounterPrize.Key(
                    count = if (rng.nextInt(4) == 0) 2 else 1
                )
                roll < 80 -> {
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
                roll < 44 -> SeasonalEncounterPrize.GoldStars(
                    WorldEncounterEngine.rollWeightedGold(min = 18, max = 42, rng = rng)
                )
                roll < 64 -> SeasonalEncounterPrize.Key(
                    count = if (rng.nextInt(4) == 0) 2 else 1
                )
                roll < 80 -> {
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
            boostedRarity = true,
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
