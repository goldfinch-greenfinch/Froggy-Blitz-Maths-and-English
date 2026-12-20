package com.example.domain.gamification

import com.example.domain.frog.AccessoryCatalog
import com.example.domain.frog.FrogAccessory
import kotlin.random.Random

/**
 * A guaranteed free gift inside one of the floating mystery birthday balloons/presents
 * in the Frog Birthday Gift Game!
 */
sealed interface FrogBirthdayGift {
    val giftId: String
    val title: String
    val subtitle: String
    val categoryLabel: String
    val rarityLabel: String
    val accentHex: Long
    val badgeBgHex: Long
    val badgeTextHex: Long

    data class Accessory(val accessory: FrogAccessory) : FrogBirthdayGift {
        override val giftId: String get() = "acc:${accessory.id}"
        override val title: String get() = accessory.name
        override val subtitle: String get() = accessory.description
        override val categoryLabel: String get() = "Free Frog Outfit"
        override val rarityLabel: String get() = accessory.rarity.label
        override val accentHex: Long get() = accessory.rarity.borderHex
        override val badgeBgHex: Long get() = accessory.rarity.badgeColorHex
        override val badgeTextHex: Long get() = accessory.rarity.textColorHex
    }

    data class Collectible(val item: PondCollectibleItem) : FrogBirthdayGift {
        override val giftId: String get() = "col:${item.id}"
        override val title: String get() = item.name
        override val subtitle: String get() = item.description
        override val categoryLabel: String
            get() = when (item) {
                is PondCritter -> "Free Pond Pet"
                is FrogSkin -> "Free Rare Frog Skin"
                is PondBiome -> "Free Pond World"
            }
        override val rarityLabel: String get() = item.rarity.label
        override val accentHex: Long get() = item.rarity.borderHex
        override val badgeBgHex: Long get() = item.rarity.badgeBgHex
        override val badgeTextHex: Long get() = item.rarity.badgeTextHex
    }

    data class PetFood(val food: PetFoodItem) : FrogBirthdayGift {
        override val giftId: String get() = "food:${food.id}"
        override val title: String get() = food.name
        override val subtitle: String get() = food.description
        override val categoryLabel: String get() = "Free Pet Treat"
        override val rarityLabel: String get() = food.rarity.label
        override val accentHex: Long get() = food.rarity.borderHex
        override val badgeBgHex: Long get() = food.rarity.badgeBgHex
        override val badgeTextHex: Long get() = food.rarity.badgeTextHex
    }

    data class Stamp(
        val stamp: FrogStamp,
        val isDuplicate: Boolean,
        val duplicateBonusStars: Int
    ) : FrogBirthdayGift {
        override val giftId: String get() = "stamp:${stamp.id}"
        override val title: String get() = stamp.name
        override val subtitle: String
            get() = if (isDuplicate) {
                "Shiny Foil Stamp + $duplicateBonusStars Bonus Stars!"
            } else {
                "${stamp.amphibianGroup} • ${stamp.habitat}"
            }
        override val categoryLabel: String get() = "Free Frog Stamp"
        override val rarityLabel: String get() = stamp.rarity.label
        override val accentHex: Long get() = stamp.rarity.borderHex
        override val badgeBgHex: Long get() = stamp.rarity.badgeBgHex
        override val badgeTextHex: Long get() = stamp.rarity.badgeTextHex
    }

    data class BonusBundle(
        val stars: Int,
        val keys: Int
    ) : FrogBirthdayGift {
        override val giftId: String get() = "bundle:${stars}_${keys}"
        override val title: String get() = "+$stars ★ & +$keys Keys"
        override val subtitle: String get() = "A sparkling birthday treasure bundle for your frog's pond!"
        override val categoryLabel: String get() = "Birthday Treasure"
        override val rarityLabel: String get() = "Festive"
        override val accentHex: Long get() = 0xFFFFB703
        override val badgeBgHex: Long get() = 0xFFFFF0C2
        override val badgeTextHex: Long get() = 0xFF8A4B00
    }
}

/**
 * Active Frog Birthday celebration & interactive random gift mini-game state.
 */
data class PendingFrogBirthday(
    val ageYears: Int,
    val milestoneTitle: String,
    val milestoneSubtitle: String,
    val birthdayStarsBonus: Int,
    val giftOptions: List<FrogBirthdayGift>,
    val pickedIndex: Int? = null,
    val isClaimed: Boolean = false
) {
    val pickedGift: FrogBirthdayGift?
        get() = pickedIndex?.let { giftOptions.getOrNull(it) }
}

/**
 * Pure domain engine powering Frog Learning Age birthdays, birthday bonus stars,
 * and the Birthday Balloon Pop random free-gift mini-game.
 */
object FrogBirthdayEngine {

    val BIRTHDAY_YEARS: IntRange = 5..11
    const val BIRTHDAY_GIFT_OPTIONS_COUNT: Int = 5
    const val BIRTHDAY_BONUS_STARS: Int = 15

    fun milestoneTitleFor(ageYears: Int): String {
        val clamped = ageYears.coerceIn(BIRTHDAY_YEARS.first, BIRTHDAY_YEARS.last)
        return "${ordinalAge(clamped)} Frog Birthday!"
    }

    fun milestoneSubtitleFor(ageYears: Int): String {
        val clamped = ageYears.coerceIn(BIRTHDAY_YEARS.first, BIRTHDAY_YEARS.last)
        return when (clamped) {
            10 -> "Double digits! Your frog's learning age hit 10!"
            11 -> "Grand Lagoon Legend! Your frog turned 11!"
            else -> "Your frog's learning age turned $clamped years old!"
        }
    }

    fun ordinalAge(ageYears: Int): String = when {
        ageYears % 100 in 11..13 -> "${ageYears}th"
        ageYears % 10 == 1 -> "${ageYears}st"
        ageYears % 10 == 2 -> "${ageYears}nd"
        ageYears % 10 == 3 -> "${ageYears}rd"
        else -> "${ageYears}th"
    }

    fun birthdayWish(ageYears: Int, frogName: String): String {
        val cleanName = frogName.trim().ifEmpty { "Your Frog" }
        return when (ageYears) {
            5 -> "$cleanName is a bright 5-year-old pond explorer!"
            6 -> "$cleanName leaped all the way to age 6!"
            7 -> "Super clever! $cleanName just turned 7!"
            8 -> "Big pond brain! $cleanName is 8 years old today!"
            9 -> "Brilliant leaps! $cleanName celebrates age 9!"
            10 -> "Double digits! $cleanName reached age 10!"
            11 -> "Grand Lagoon Legend! $cleanName turned 11!"
            else -> "Happy ${ordinalAge(ageYears)} birthday, $cleanName!"
        }
    }

    /**
     * Rolls [BIRTHDAY_GIFT_OPTIONS_COUNT] (5) distinct, guaranteed FREE birthday gifts for the
     * Birthday Balloon Pop mini-game. Every balloon hides a real prize — never an empty splash —
     * prioritizing exciting unowned frog outfits, pond pets/skins/worlds, specialty pet treats,
     * boosted-rarity frog stamps, and a festive Star + Key Birthday Bundle.
     */
    fun rollBirthdayGiftOptions(
        ageYears: Int,
        ownedAccessoryIds: Set<String>,
        ownedStampIds: Set<String>,
        ownedCollectibleIds: Set<String>,
        ownedFoodIds: Set<String>,
        levelsCompleted: Int = Int.MAX_VALUE,
        rng: Random = Random.Default,
        activeSeason: SeasonalEvent = SeasonalCalendar.currentSeason()
    ): List<FrogBirthdayGift> {
        val options = mutableListOf<FrogBirthdayGift>()
        val usedIds = mutableSetOf<String>()

        fun addUnique(gift: FrogBirthdayGift) {
            if (usedIds.add(gift.giftId)) {
                options.add(gift)
            }
        }

        // 1. Free Frog Outfit / Accessory (unowned, boosted toward nicer items)
        val rolledAccessories = AccessoryCatalog.rollShopItems(
            ownedIds = ownedAccessoryIds,
            count = 3,
            levelsCompleted = maxOf(levelsCompleted, ageYears * 120),
            rng = rng,
            activeSeason = activeSeason
        )
        val chosenAccessory = rolledAccessories
            .sortedByDescending { it.rarity.tier }
            .firstOrNull()
        if (chosenAccessory != null) {
            addUnique(FrogBirthdayGift.Accessory(chosenAccessory))
        } else {
            addUnique(FrogBirthdayGift.BonusBundle(stars = 30 + ageYears * 4, keys = 1))
        }

        // 2. Free Pond Collectible (Pet Critter, Rare Frog Skin, or Pond World)
        val chosenCollectible = PondCollectibleCatalog.rollUnownedCollectible(
            ownedIds = ownedCollectibleIds,
            allowedTypes = PondCollectibleType.entries.toSet(),
            maxRarity = CollectibleRarity.MYTHIC,
            levelsCompleted = maxOf(levelsCompleted, ageYears * 200),
            rng = rng,
            activeSeason = activeSeason
        )
        if (chosenCollectible != null) {
            addUnique(FrogBirthdayGift.Collectible(chosenCollectible))
        } else {
            addUnique(FrogBirthdayGift.BonusBundle(stars = 35 + ageYears * 4, keys = 2))
        }

        // 3. Free Boosted-Rarity Amphibian Stamp (favors unowned)
        val canonicalOwnedStamps = ownedStampIds.map(FrogStampCatalog::canonicalId).toSet()
        val chosenStamp = FrogStampCatalog.rollStamp(
            ownedStampIds = canonicalOwnedStamps,
            boostedRarity = true,
            rng = rng
        )
        val stampIsDup = chosenStamp.id in canonicalOwnedStamps
        addUnique(
            FrogBirthdayGift.Stamp(
                stamp = chosenStamp,
                isDuplicate = stampIsDup,
                duplicateBonusStars = if (stampIsDup) chosenStamp.rarity.duplicateBonusStars else 0
            )
        )

        // 4. Free Specialty Pet Treat (or second distinct accessory if all treats owned)
        val unownedFoods = PetFoodCatalog.unlockableFoods.filter { it.id !in ownedFoodIds }
        val chosenFood = if (unownedFoods.isNotEmpty()) {
            val preferredForOwnedPets = unownedFoods.filter { food ->
                food.compatibleCritterIds.any { it in ownedCollectibleIds }
            }
            val pool = if (preferredForOwnedPets.isNotEmpty()) preferredForOwnedPets else unownedFoods
            pool[rng.nextInt(pool.size)]
        } else {
            null
        }
        if (chosenFood != null) {
            addUnique(FrogBirthdayGift.PetFood(chosenFood))
        } else {
            val spareAcc = rolledAccessories.firstOrNull { "acc:${it.id}" !in usedIds }
            if (spareAcc != null) {
                addUnique(FrogBirthdayGift.Accessory(spareAcc))
            } else {
                addUnique(FrogBirthdayGift.BonusBundle(stars = 25 + ageYears * 3, keys = 2))
            }
        }

        // 5. Festive Birthday Star & Key Treasure Bundle (scales with the frog's birthday year!)
        addUnique(
            FrogBirthdayGift.BonusBundle(
                stars = 25 + ageYears * 5,
                keys = 2
            )
        )

        // Guarantee exactly BIRTHDAY_GIFT_OPTIONS_COUNT entries even in edge cases
        var fallbackBoost = 1
        while (options.size < BIRTHDAY_GIFT_OPTIONS_COUNT) {
            addUnique(
                FrogBirthdayGift.BonusBundle(
                    stars = 20 + ageYears * 4 + fallbackBoost * 5,
                    keys = 1 + (fallbackBoost % 2)
                )
            )
            fallbackBoost++
        }

        return options.take(BIRTHDAY_GIFT_OPTIONS_COUNT).shuffled(rng)
    }

    fun createPendingBirthday(
        ageYears: Int,
        ownedAccessoryIds: Set<String>,
        ownedStampIds: Set<String>,
        ownedCollectibleIds: Set<String>,
        ownedFoodIds: Set<String>,
        levelsCompleted: Int = Int.MAX_VALUE,
        rng: Random = Random.Default,
        activeSeason: SeasonalEvent = SeasonalCalendar.currentSeason()
    ): PendingFrogBirthday {
        val clampedAge = ageYears.coerceIn(BIRTHDAY_YEARS.first, BIRTHDAY_YEARS.last)
        return PendingFrogBirthday(
            ageYears = clampedAge,
            milestoneTitle = milestoneTitleFor(clampedAge),
            milestoneSubtitle = milestoneSubtitleFor(clampedAge),
            birthdayStarsBonus = BIRTHDAY_BONUS_STARS,
            giftOptions = rollBirthdayGiftOptions(
                ageYears = clampedAge,
                ownedAccessoryIds = ownedAccessoryIds,
                ownedStampIds = ownedStampIds,
                ownedCollectibleIds = ownedCollectibleIds,
                ownedFoodIds = ownedFoodIds,
                levelsCompleted = levelsCompleted,
                rng = rng,
                activeSeason = activeSeason
            )
        )
    }
}
