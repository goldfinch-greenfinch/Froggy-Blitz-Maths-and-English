package com.example.domain.generator.english

import com.example.domain.generator.english.EnglishGenHelpers.letterScrambleQuestion
import com.example.domain.generator.english.EnglishGenHelpers.missingLettersQuestion
import com.example.domain.generator.english.EnglishGenHelpers.nextId
import com.example.domain.generator.english.EnglishGenHelpers.pickPhased
import com.example.domain.generator.english.EnglishGenHelpers.uniqueChoices
import com.example.domain.model.EnglishVisual
import com.example.domain.model.InputMode
import com.example.domain.model.MathQuestion
import kotlin.random.Random

/**
 * Extended UK Primary Phonics & Spelling generators covering:
 * - Year 1 Phonics Screening Check (alien/pseudo words, blends, split digraphs, 2-syllable decodables)
 * - KS1 (Years 1–2) DfE Appendix 1 spelling patterns (-dge/-ge, -le/-el/-al/-il, -y/-ve, wa/wor/war, o/s/k)
 * - KS2 (Years 3–6) DfE Appendix 1 spelling patterns (-sure/-ture, y/ou, ch/sc, -gue/-que/eigh/-cial/-tial, -fer)
 */
object EnglishExtendedPhonicsSpellingGenerators {

    // =========================================================================
    // NEW CATEGORY A: Year 1 Phonics Screening Check & Alien Words (KS1)
    // =========================================================================

    private data class AlienWordItem(
        val alienWord: String,
        val segments: List<String>,
        val barIndices: Set<Int>,
        val rhymingRealWord: String,
        val distractors: List<String>,
        val explanation: String,
        val isSplit: Boolean = false
    )

    // Ordered easy -> hard: consonant digraphs -> vowel digraphs -> trigraphs
    private val phase3Aliens = listOf(
        AlienWordItem("shup", listOf("sh", "u", "p"), setOf(0), "cup", listOf("ship", "shop", "chap"), "Sound it out: sh-u-p! It ends with '-up', so it rhymes with 'cup'."),
        AlienWordItem("thog", listOf("th", "o", "g"), setOf(0), "frog", listOf("thin", "that", "hug"), "Sound it out: th-o-g! It ends with '-og', rhyming with 'frog'."),
        AlienWordItem("vash", listOf("v", "a", "sh"), setOf(2), "flash", listOf("fish", "van", "moth"), "Blend v-a-sh: it rhymes with 'flash' and 'splash'!"),
        AlienWordItem("quig", listOf("qu", "i", "g"), setOf(0), "twig", listOf("quiz", "jam", "plum"), "Sound out qu-i-g: it rhymes with 'twig'."),
        AlienWordItem("fong", listOf("f", "o", "ng"), setOf(2), "song", listOf("fox", "ring", "fang"), "Blend f-o-ng: it ends with '-ong', rhyming with 'song'."),
        AlienWordItem("chee", listOf("ch", "ee"), setOf(0, 1), "tree", listOf("chin", "boat", "car"), "Two digraphs: ch-ee! It ends with the long 'ee' sound like 'tree'."),
        AlienWordItem("zain", listOf("z", "ai", "n"), setOf(1), "rain", listOf("zip", "moon", "fern"), "Sound out z-ai-n: the 'ai' digraph makes it rhyme with 'rain'."),
        AlienWordItem("zoat", listOf("z", "oa", "t"), setOf(1), "boat", listOf("zoo", "mat", "moth"), "Blend z-oa-t: the 'oa' vowel digraph rhymes with 'boat'."),
        AlienWordItem("jark", listOf("j", "ar", "k"), setOf(1), "park", listOf("jam", "fork", "jerk"), "Sound out j-ar-k: the 'ar' digraph rhymes with 'park'."),
        AlienWordItem("sporn", listOf("s", "p", "or", "n"), setOf(2), "horn", listOf("spin", "star", "spoon"), "Sound out s-p-or-n: the 'or' digraph rhymes with 'horn'."),
        AlienWordItem("zigh", listOf("z", "igh"), setOf(1), "high", listOf("zip", "zoo", "ring"), "Blend z-igh: the 'igh' trigraph rhymes with 'high'."),
        AlienWordItem("bair", listOf("b", "air"), setOf(1), "chair", listOf("barn", "boot", "bell"), "Blend b-air: the 'air' trigraph makes it rhyme with 'chair'.")
    )

    // Ordered easy -> hard: 4-letter CVCC -> 5-letter CCVCC -> 3-consonant onset CCCVC
    private val phase4BlendAliens = listOf(
        AlienWordItem("fusk", listOf("f", "u", "s", "k"), emptySet(), "dusk", listOf("fish", "desk", "mask"), "Sound out f-u-s-k: it rhymes with 'dusk'."),
        AlienWordItem("blint", listOf("b", "l", "i", "n", "t"), emptySet(), "mint", listOf("bell", "tent", "lamp"), "Blend b-l-i-n-t carefully: it rhymes with 'mint'."),
        AlienWordItem("plond", listOf("p", "l", "o", "n", "d"), emptySet(), "pond", listOf("plum", "land", "sand"), "Blend p-l-o-n-d: it ends with '-ond', rhyming with 'pond'."),
        AlienWordItem("slamp", listOf("s", "l", "a", "m", "p"), emptySet(), "lamp", listOf("skip", "jump", "bump"), "Blend s-l-a-m-p: it rhymes with 'lamp' and 'camp'!"),
        AlienWordItem("flent", listOf("f", "l", "e", "n", "t"), emptySet(), "tent", listOf("flag", "mint", "hunt"), "Blend f-l-e-n-t: it ends with '-ent', rhyming with 'tent'."),
        AlienWordItem("grest", listOf("g", "r", "e", "s", "t"), emptySet(), "nest", listOf("grin", "dust", "list"), "Sound out g-r-e-s-t: it rhymes with 'nest' and 'best'!"),
        AlienWordItem("drump", listOf("d", "r", "u", "m", "p"), emptySet(), "jump", listOf("drum", "lamp", "damp"), "Blend d-r-u-m-p: it ends with '-ump', rhyming with 'jump'!"),
        AlienWordItem("trink", listOf("t", "r", "i", "n", "k"), emptySet(), "sink", listOf("tree", "tank", "trunk"), "Blend t-r-i-n-k: it rhymes with 'sink' and 'pink'!"),
        AlienWordItem("splad", listOf("s", "p", "l", "a", "d"), emptySet(), "glad", listOf("sled", "spot", "clap"), "Blend s-p-l-a-d: it ends with '-ad', rhyming with 'glad'."),
        AlienWordItem("stram", listOf("s", "t", "r", "a", "m"), emptySet(), "jam", listOf("star", "drum", "swim"), "Blend every consonant: s-t-r-a-m rhymes with 'jam'!")
    )

    // Ordered easy -> hard: CVCe -> CCVCe -> CCCVCe
    private val phase5SplitAliens = listOf(
        AlienWordItem("fape", listOf("f", "a", "p", "e"), setOf(1, 3), "cape", listOf("cap", "pipe", "rope"), "Split digraph 'a_e' stretches the 'a', so 'fape' rhymes with 'cape'!", true),
        AlienWordItem("shote", listOf("sh", "o", "t", "e"), setOf(0, 1, 3), "note", listOf("shot", "kite", "gate"), "Split digraph 'o_e' stretches 'o': 'shote' rhymes with 'note'!", true),
        AlienWordItem("bline", listOf("b", "l", "i", "n", "e"), setOf(2, 4), "shine", listOf("bin", "bone", "lane"), "Split digraph 'i_e' makes a long 'i' sound: 'bline' rhymes with 'shine'!", true),
        AlienWordItem("plake", listOf("p", "l", "a", "k", "e"), setOf(2, 4), "cake", listOf("plan", "bike", "flute"), "Split digraph 'a_e' makes 'plake' rhyme with 'cake'!", true),
        AlienWordItem("tride", listOf("t", "r", "i", "d", "e"), setOf(2, 4), "slide", listOf("trim", "made", "rode"), "Split digraph 'i_e' makes 'tride' rhyme with 'slide'!", true),
        AlienWordItem("slone", listOf("s", "l", "o", "n", "e"), setOf(2, 4), "stone", listOf("slot", "line", "lane"), "Split digraph 'o_e' makes 'slone' rhyme with 'stone'!", true),
        AlienWordItem("plaze", listOf("p", "l", "a", "z", "e"), setOf(2, 4), "maze", listOf("plan", "prize", "nose"), "Split digraph 'a_e' makes 'plaze' rhyme with 'maze'!", true),
        AlienWordItem("prube", listOf("p", "r", "u", "b", "e"), setOf(2, 4), "cube", listOf("plum", "rope", "bike"), "Split digraph 'u_e' gives a long 'u' sound: 'prube' rhymes with 'cube'!", true),
        AlienWordItem("strabe", listOf("s", "t", "r", "a", "b", "e"), setOf(3, 5), "babe", listOf("crab", "cube", "tribe"), "The magic 'e' makes 'a_e' say its name: 'strabe' rhymes with 'babe'!", true),
        AlienWordItem("splube", listOf("s", "p", "l", "u", "b", "e"), setOf(3, 5), "cube", listOf("spin", "home", "time"), "Split digraph 'u_e' makes 'splube' rhyme with 'cube'!", true)
    )

    private data class TwoSyllableCheckItem(
        val word: String,
        val missing: String,
        val distractors: List<String>,
        val clue: String,
        val splitDisplay: String,
        val missingIndex: Int? = null
    )

    // Ordered easy -> hard: familiar compounds -> consonant clusters -> trigraph/longer compounds
    private val twoSyllableDecodables = listOf(
        TwoSyllableCheckItem("rooftop", "oo", listOf("oa", "ai", "ee"), "The very top of a house", "roof + top", 1),
        TwoSyllableCheckItem("cobweb", "ob", listOf("ab", "ib", "ub"), "Silky pattern spun by a spider", "cob + web", 1),
        TwoSyllableCheckItem("sandpit", "nd", listOf("nt", "mp", "nk"), "A wooden box filled with golden grains for digging", "sand + pit", 2),
        TwoSyllableCheckItem("rockpool", "ck", listOf("ll", "ss", "ng"), "A tiny seawater puddle among coastal stones", "rock + pool", 2),
        TwoSyllableCheckItem("windmill", "ll", listOf("ck", "ss", "ff"), "Tall sails that spin in the breeze", "wind + mill", 6),
        TwoSyllableCheckItem("lunchbox", "ch", listOf("sh", "th", "ng"), "Holds your sandwiches at school", "lunch + box", 3),
        TwoSyllableCheckItem("desktop", "sk", listOf("st", "sp", "nd"), "The flat surface of a work table", "desk + top", 2),
        TwoSyllableCheckItem("tadpole", "ad", listOf("ed", "od", "ud"), "A baby frog swimming with a tail", "tad + pole", 1),
        TwoSyllableCheckItem("turnip", "ur", listOf("ar", "or", "oi"), "A purple-and-white root vegetable", "tur + nip", 1),
        TwoSyllableCheckItem("reptile", "ep", listOf("ap", "op", "up"), "A scaly creature like a lizard", "rep + tile", 1),
        TwoSyllableCheckItem("starlight", "igh", listOf("air", "ear", "ure"), "Gentle glow shining down from space after dusk", "star + light", 5),
        TwoSyllableCheckItem("driftwood", "oo", listOf("ai", "oa", "ee"), "Pale branches washed onto a sandy beach", "drift + wood", 6)
    )

    // Interleaved REAL & ALIEN ordered from simpler digraphs -> harder blends/trigraphs/split digraphs
    private val realOrAlienQuiz = listOf(
        Triple("Which word is a REAL English word (not an alien word)?", "torch", listOf("torf", "shup", "glabe")),
        Triple("Which word is an ALIEN (made-up) word?", "quemp", listOf("quack", "quilt", "quick")),
        Triple("Which word is a REAL English word (not an alien word)?", "chime", listOf("chobe", "zairp", "plint")),
        Triple("Which word is an ALIEN (made-up) word?", "thazz", listOf("thick", "thank", "thorn")),
        Triple("Which word is a REAL English word (not an alien word)?", "bright", listOf("brighp", "thazz", "snope")),
        Triple("Which word is an ALIEN (made-up) word?", "blint", listOf("blink", "blend", "blank")),
        Triple("Which word is a REAL English word (not an alien word)?", "scorch", listOf("scorb", "vash", "plond")),
        Triple("Which word is an ALIEN (made-up) word?", "chigh", listOf("child", "chimp", "chair")),
        Triple("Which word is a REAL English word (not an alien word)?", "sprout", listOf("sproin", "flarp", "quemp")),
        Triple("Which word is an ALIEN (made-up) word?", "strabe", listOf("stripe", "stroke", "stream"))
    )

    fun generatePhonicsScreening(level: Int, scale: Double, rng: Random): MathQuestion = when (level) {
        1 -> {
            val picked = pickPhased(phase3Aliens, scale, rng)
            val item = picked.value
            MathQuestion(
                id = nextId("eng_phonics_screening"),
                categoryId = "eng_phonics_screening",
                level = 1,
                relativeScale = picked.scale,
                prompt = "Sound out the alien word and find the real word that rhymes",
                englishVisual = EnglishVisual.PhonicsSoundButtons(
                    segments = item.segments,
                    clueText = "Use the sound buttons to blend this alien word!",
                    barIndices = item.barIndices,
                    isAlienWord = true
                ),
                inputMode = InputMode.MULTIPLE_CHOICE,
                correctAnswer = item.rhymingRealWord,
                choices = uniqueChoices(item.rhymingRealWord, item.distractors, 4, rng),
                explanation = item.explanation,
                actionCue = "Decode ALIEN word"
            )
        }
        2 -> {
            val picked = pickPhased(phase4BlendAliens, scale, rng)
            val item = picked.value
            MathQuestion(
                id = nextId("eng_phonics_screening"),
                categoryId = "eng_phonics_screening",
                level = 2,
                relativeScale = picked.scale,
                prompt = "Blend every sound and find the real word that rhymes",
                englishVisual = EnglishVisual.PhonicsSoundButtons(
                    segments = item.segments,
                    clueText = "Say each consonant blend clearly!",
                    barIndices = item.barIndices,
                    isAlienWord = true
                ),
                inputMode = InputMode.MULTIPLE_CHOICE,
                correctAnswer = item.rhymingRealWord,
                choices = uniqueChoices(item.rhymingRealWord, item.distractors, 4, rng),
                explanation = item.explanation,
                actionCue = "Blend ALIEN word"
            )
        }
        3 -> {
            val picked = pickPhased(phase5SplitAliens, scale, rng)
            val item = picked.value
            MathQuestion(
                id = nextId("eng_phonics_screening"),
                categoryId = "eng_phonics_screening",
                level = 3,
                relativeScale = picked.scale,
                prompt = "Watch for the split digraph and find the real word that rhymes",
                englishVisual = EnglishVisual.PhonicsSoundButtons(
                    segments = item.segments,
                    isSplitDigraph = item.isSplit,
                    clueText = "The final 'e' stretches the vowel sound!",
                    barIndices = item.barIndices,
                    isAlienWord = true
                ),
                inputMode = InputMode.MULTIPLE_CHOICE,
                correctAnswer = item.rhymingRealWord,
                choices = uniqueChoices(item.rhymingRealWord, item.distractors, 4, rng),
                explanation = item.explanation,
                actionCue = "Decode SPLIT digraph"
            )
        }
        4 -> {
            val picked = pickPhased(twoSyllableDecodables, scale, rng)
            val item = picked.value
            if (scale >= 0.55 && item.word.length <= 7) {
                letterScrambleQuestion(
                    categoryId = "eng_phonics_screening",
                    level = 4,
                    scale = picked.scale,
                    word = item.word,
                    clue = item.clue,
                    sentence = "Sound out both syllables: ${item.word}.",
                    explanation = "Break into two syllables (${item.splitDisplay}) to spell '${item.word}'!",
                    autoSpeak = true,
                    rng = rng
                )
            } else {
                missingLettersQuestion(
                    categoryId = "eng_phonics_screening",
                    level = 4,
                    scale = picked.scale,
                    word = item.word,
                    missingChunk = item.missing,
                    distractorChunks = item.distractors,
                    clue = item.clue,
                    sentence = "Listen and decode both parts of ${item.word}.",
                    explanation = "Break '${item.word}' into '${item.splitDisplay}' — it uses '${item.missing}'.",
                    autoSpeak = true,
                    missingIndex = item.missingIndex,
                    rng = rng
                )
            }
        }
        else -> {
            val picked = pickPhased(realOrAlienQuiz, scale, rng)
            val (itemPrompt, ans, dist) = picked.value
            val isAlienTarget = itemPrompt.contains("ALIEN")
            MathQuestion(
                id = nextId("eng_phonics_screening"),
                categoryId = "eng_phonics_screening",
                level = 5,
                relativeScale = picked.scale,
                prompt = "Phonics Screening Check: real or alien word",
                englishVisual = EnglishVisual.HighlightQuoteCard(
                    text = itemPrompt,
                    badgeLabel = if (isAlienTarget) "Spot ALIEN word" else "Spot REAL word"
                ),
                inputMode = InputMode.MULTIPLE_CHOICE,
                correctAnswer = ans,
                choices = uniqueChoices(ans, dist, 4, rng),
                explanation = if (isAlienTarget) "'$ans' is a made-up Phonics Screening pseudo-word you decode using sounds!" else "'$ans' is a real English word!",
                actionCue = if (isAlienTarget) "Spot ALIEN word" else "Spot REAL word"
            )
        }
    }

    // =========================================================================
    // NEW CATEGORY B: KS1 Spelling Rules & Endings (DfE Appendix 1, Years 1–2)
    // =========================================================================

    private data class PatternSpellItem(
        val word: String,
        val missing: String,
        val distractors: List<String>,
        val clue: String,
        val rule: String,
        val missingIndex: Int? = null
    )

    // Ordered easy -> hard: -dge after short vowel -> -ge -> soft g/c
    private val ks1DgeGeSoftCG = listOf(
        PatternSpellItem("badge", "dge", listOf("ge", "j", "je"), "A pin worn on a school jumper", "After a short vowel ('a'), spell /j/ as -dge: badge."),
        PatternSpellItem("fudge", "dge", listOf("ge", "j", "je"), "A sweet creamy square treat", "After a short vowel ('u'), use -dge: fudge."),
        PatternSpellItem("dodge", "dge", listOf("ge", "j", "je"), "Step quickly out of the way", "After a short vowel ('o'), use -dge: dodge."),
        PatternSpellItem("hedge", "dge", listOf("ge", "j", "je"), "A row of green bushes by a garden", "After a short vowel ('e'), use -dge: hedge."),
        PatternSpellItem("bridge", "dge", listOf("ge", "j", "je"), "Carries a path across a river", "After a short vowel ('i'), use -dge: bridge."),
        PatternSpellItem("change", "ge", listOf("dge", "j", "je"), "Swap into something different", "After a consonant ('n'), spell /j/ as -ge: change."),
        PatternSpellItem("charge", "ge", listOf("dge", "j", "je"), "Rush forward or fill a battery", "After 'ar', spell /j/ as -ge: charge."),
        PatternSpellItem("village", "ge", listOf("dge", "j", "je"), "A small countryside community", "After an unstressed syllable, use -ge: village."),
        PatternSpellItem("magic", "g", listOf("j", "c", "d"), "Clever tricks performed with a wand", "Before 'i', 'g' makes a soft /j/ sound: magic.", 2),
        PatternSpellItem("giant", "g", listOf("j", "c", "s"), "An enormous storybook person", "Before 'i', 'g' can make a soft /j/ sound: giant.", 0),
        PatternSpellItem("city", "c", listOf("s", "k", "z"), "A large place with a cathedral", "Before 'e', 'i', or 'y', 'c' makes a soft /s/ sound: city.", 0),
        PatternSpellItem("fancy", "c", listOf("s", "k", "ss"), "Smart, decorative, or special", "Before 'y', 'c' makes a soft /s/ sound: fancy.", 3)
    )

    // Ordered easy -> hard: most common -le -> -el -> -al -> rarest -il
    private val ks1LeElAlIl = listOf(
        PatternSpellItem("apple", "le", listOf("el", "al", "il"), "A crunchy orchard fruit", "'-le' is the most common spelling for the /l/ ending: apple."),
        PatternSpellItem("table", "le", listOf("el", "al", "il"), "Flat furniture with four legs", "'-le' is the most common /l/ ending: table."),
        PatternSpellItem("bottle", "le", listOf("el", "al", "il"), "Holds water in your school bag", "'-le' is the most common /l/ ending: bottle."),
        PatternSpellItem("middle", "le", listOf("el", "al", "il"), "Right in the centre", "Double consonant + '-le': middle."),
        PatternSpellItem("camel", "el", listOf("le", "al", "il"), "A desert animal with humps", "After 'm', 'n', 'r', 'v', 'w', use '-el': camel."),
        PatternSpellItem("towel", "el", listOf("le", "al", "il"), "Dries you after swimming", "After 'w', use '-el': towel."),
        PatternSpellItem("tunnel", "el", listOf("le", "al", "il"), "A passage dug under a hill", "After 'n', use '-el': tunnel."),
        PatternSpellItem("squirrel", "el", listOf("le", "al", "il"), "A bushy-tailed woodland climber", "After 'r', use '-el': squirrel."),
        PatternSpellItem("metal", "al", listOf("le", "el", "il"), "Shiny strong material like iron or gold", "Spell the ending '-al': metal."),
        PatternSpellItem("animal", "al", listOf("le", "el", "il"), "Any living creature like a fox or frog", "Many nouns and adjectives end in '-al': animal."),
        PatternSpellItem("hospital", "al", listOf("le", "el", "il"), "Where doctors care for patients", "Spell the ending '-al': hospital."),
        PatternSpellItem("pencil", "il", listOf("le", "el", "al"), "Used for sketching and writing", "A small Year 2 group uses '-il': pencil!"),
        PatternSpellItem("fossil", "il", listOf("le", "el", "al"), "Ancient shape preserved in stone", "Remember the Year 2 '-il' ending: fossil!"),
        PatternSpellItem("nostril", "il", listOf("le", "el", "al"), "Opening on each side of your nose", "Remember the rare '-il' ending: nostril!")
    )

    // Ordered easy -> hard: short -y -> 2-syllable -y -> -ve ending rule
    private val ks1YAndVeEndings = listOf(
        PatternSpellItem("fly", "y", listOf("igh", "ie", "i"), "Soar through the sky with wings", "At the end of short words, /igh/ is spelt '-y': fly.", 2),
        PatternSpellItem("cry", "y", listOf("igh", "ie", "i"), "Shed tears when upset", "At the end of words, /igh/ is spelt '-y': cry.", 2),
        PatternSpellItem("July", "y", listOf("igh", "ie", "i"), "The seventh month of the year", "Spell the ending /igh/ sound with '-y': July.", 3),
        PatternSpellItem("happy", "y", listOf("ee", "ea", "i"), "Feeling cheerful and glad", "In Year 1, the /ee/ sound at the end of words is spelt '-y': happy.", 4),
        PatternSpellItem("funny", "y", listOf("ee", "ea", "i"), "Makes everyone giggle", "The /ee/ ending is spelt '-y': funny.", 4),
        PatternSpellItem("party", "y", listOf("ee", "ea", "ey"), "A fun birthday celebration", "The /ee/ ending is spelt '-y': party.", 4),
        PatternSpellItem("reply", "y", listOf("igh", "ie", "i"), "Answer someone's message or question", "At the end of words, the long /igh/ sound is usually spelt '-y': reply.", 4),
        PatternSpellItem("have", "ve", listOf("v", "f", "fe"), "Own or hold something", "English words hardly ever end in 'v' alone — add 'e': have!"),
        PatternSpellItem("give", "ve", listOf("v", "f", "fe"), "Hand a present to a friend", "Use '-ve' for the /v/ sound at the end of a word: give!"),
        PatternSpellItem("live", "ve", listOf("v", "f", "fe"), "Make your home in a place", "Use '-ve' for the /v/ sound at the end of a word: live!"),
        PatternSpellItem("glove", "ve", listOf("v", "f", "fe"), "Keeps your hand cosy in winter", "Words ending in the /v/ sound take '-ve': glove!"),
        PatternSpellItem("solve", "ve", listOf("v", "f", "fe"), "Work out the answer to a puzzle", "Use '-ve' for the /v/ sound at the end of a word: solve!")
    )

    // Ordered easy -> hard: familiar al/wa -> wor/war -> qua words
    private val ks1WQuAlRules = listOf(
        PatternSpellItem("walk", "al", listOf("or", "ol", "aw"), "Move along on foot", "Before 'l', the /or/ sound is often spelt 'a': walk!", 1),
        PatternSpellItem("always", "al", listOf("or", "ol", "aw"), "Every single time without fail", "Before 'l', the /or/ sound is often spelt 'a': always!", 0),
        PatternSpellItem("want", "a", listOf("o", "u", "au"), "Wish to have something", "After 'w', the /o/ sound is spelt 'a': want!", 1),
        PatternSpellItem("watch", "a", listOf("o", "u", "au"), "Look closely or tell time on your wrist", "After 'w', the /o/ sound is spelt with 'a': watch!", 1),
        PatternSpellItem("wander", "a", listOf("o", "u", "au"), "Stroll slowly without hurrying", "After 'w', the /o/ sound is spelt 'a': wander!", 1),
        PatternSpellItem("word", "or", listOf("er", "ir", "ur"), "Letters joined together with meaning", "After 'w', the /er/ sound is spelt 'or': word!", 1),
        PatternSpellItem("worm", "or", listOf("er", "ir", "ur"), "Wriggles through garden soil", "After 'w', the /er/ sound is spelt 'or': worm!", 1),
        PatternSpellItem("world", "or", listOf("er", "ir", "ur"), "Planet Earth and everyone on it", "After 'w', the /er/ sound is usually spelt 'or': world!", 1),
        PatternSpellItem("warm", "ar", listOf("or", "aw", "au"), "Pleasantly hot, not chilly", "After 'w', the /or/ sound is spelt 'ar': warm!", 1),
        PatternSpellItem("towards", "ar", listOf("or", "aw", "er"), "Moving in the direction of something", "After 'w', the /or/ sound is spelt 'ar': towards!", 3),
        PatternSpellItem("squash", "a", listOf("o", "u", "au"), "Squeeze flat or a fruity drink", "After 'qu', the /o/ sound is spelt 'a': squash!", 3),
        PatternSpellItem("quantity", "a", listOf("o", "u", "au"), "How much or how many of something", "After 'qu', the /o/ sound is spelt 'a': quantity!", 2)
    )

    // Ordered easy -> hard: o for /u/ -> k before e/i/y -> rare s for /zh/
    private val ks1TrickyOSK = listOf(
        PatternSpellItem("other", "o", listOf("u", "a", "e"), "Different from the first one", "The /u/ sound is spelt 'o' in 'other'!", 0),
        PatternSpellItem("mother", "o", listOf("u", "a", "e"), "Another word for mum", "Year 2 rule: the /u/ sound is spelt 'o' in 'mother'!", 1),
        PatternSpellItem("brother", "o", listOf("u", "a", "e"), "A boy who shares your parents", "The /u/ sound is spelt 'o' in 'brother'!", 2),
        PatternSpellItem("Monday", "o", listOf("u", "a", "e"), "The first day of the school week", "The /u/ sound is spelt 'o' in 'Monday'!", 1),
        PatternSpellItem("nothing", "o", listOf("u", "a", "e"), "Zero, not a single thing", "The /u/ sound is spelt 'o' in 'nothing'!", 1),
        PatternSpellItem("kettle", "k", listOf("c", "ck", "q"), "Boils water for a cup of tea", "Use 'k' before 'e' for the /k/ sound: kettle!", 0),
        PatternSpellItem("kitchen", "k", listOf("c", "ck", "q"), "Room where meals are cooked", "Use 'k' before 'i' for the /k/ sound: kitchen!", 0),
        PatternSpellItem("sketch", "k", listOf("c", "ck", "q"), "Make a quick pencil drawing", "Year 1 rule: use 'k' (not 'c') before e, i, or y: sketch!", 1),
        PatternSpellItem("frisky", "k", listOf("c", "ck", "q"), "Lively, bouncy, and playful", "Use 'k' before 'y' for the /k/ sound: frisky!", 4),
        PatternSpellItem("usual", "s", listOf("z", "j", "sh"), "Normal and happening most days", "The /zh/ sound in 'usual' is spelt with 's'!", 1),
        PatternSpellItem("treasure", "s", listOf("z", "j", "sh"), "A chest of gold coins and jewels", "In Year 2, the /zh/ sound in 'treasure' is spelt 's'!", 4),
        PatternSpellItem("television", "s", listOf("z", "sh", "ti"), "Screen for watching programmes", "The /zh/ sound in 'television' is spelt with 's'!", 6)
    )

    fun generateKs1SpellingPatterns(level: Int, scale: Double, rng: Random): MathQuestion {
        val pool = when (level) {
            1 -> ks1DgeGeSoftCG
            2 -> ks1LeElAlIl
            3 -> ks1YAndVeEndings
            4 -> ks1WQuAlRules
            else -> ks1TrickyOSK
        }
        val picked = pickPhased(pool, scale, rng)
        val item = picked.value
        return missingLettersQuestion(
            categoryId = "eng_ks1_spelling_patterns",
            level = level,
            scale = picked.scale,
            word = item.word,
            missingChunk = item.missing,
            distractorChunks = item.distractors,
            clue = item.clue,
            sentence = "Listen carefully to spell ${item.word}.",
            explanation = item.rule,
            autoSpeak = true,
            missingIndex = item.missingIndex,
            rng = rng
        )
    }

    // =========================================================================
    // NEW CATEGORY C: KS2 Tricky Spelling Patterns (DfE Appendix 1, Years 3–6)
    // =========================================================================

    // Ordered easy -> hard: high-frequency -ture/-sure -> longer/less common words
    private val ks2SureTure = listOf(
        PatternSpellItem("picture", "ture", listOf("cher", "sure", "tchur"), "A painting, sketch, or photograph", "Spell the /chuh/ ending as '-ture': picture!"),
        PatternSpellItem("nature", "ture", listOf("cher", "sure", "tchur"), "Trees, wildlife, and the outdoors", "Spell the /chuh/ ending as '-ture': nature!"),
        PatternSpellItem("treasure", "sure", listOf("ture", "sher", "zhur"), "Precious jewels hidden in a chest", "Use '-sure' for the /zhuh/ ending: treasure."),
        PatternSpellItem("measure", "sure", listOf("ture", "sher", "zhur"), "Find the length, mass, or volume", "Words ending in the /zhuh/ sound use '-sure': measure."),
        PatternSpellItem("creature", "ture", listOf("cher", "sure", "tchur"), "Any living animal or being", "The /chuh/ ending (without a -ch root) uses '-ture': creature!"),
        PatternSpellItem("mixture", "ture", listOf("cher", "sure", "tchur"), "Ingredients stirred together", "Spell the /chuh/ ending as '-ture': mixture!"),
        PatternSpellItem("adventure", "ture", listOf("cher", "sure", "tchur"), "An exciting, daring journey", "Spell the /chuh/ ending as '-ture': adventure!"),
        PatternSpellItem("pleasure", "sure", listOf("ture", "sher", "zhur"), "A feeling of happy enjoyment", "Use '-sure' for the /zhuh/ ending: pleasure."),
        PatternSpellItem("furniture", "ture", listOf("cher", "sure", "tchur"), "Chairs, tables, and wardrobes", "Spell the /chuh/ ending as '-ture': furniture!"),
        PatternSpellItem("sculpture", "ture", listOf("cher", "sure", "tchur"), "A 3D artwork carved in stone or clay", "Spell the /chuh/ ending as '-ture': sculpture!"),
        PatternSpellItem("leisure", "sure", listOf("ture", "sher", "zhur"), "Free time for hobbies and sports", "Spell the /zhuh/ ending as '-sure': leisure."),
        PatternSpellItem("enclosure", "sure", listOf("ture", "sher", "zhur"), "A fenced area for zoo animals", "Root 'enclose' takes '-sure': enclosure.")
    )

    // Ordered easy -> hard: short high-frequency y/ou -> longer Greek/multi-syllable words
    private val ks2YAndOu = listOf(
        PatternSpellItem("gym", "y", listOf("i", "e", "u"), "A hall with mats and sports equipment", "Spell the short /i/ sound with 'y': gym!", 1),
        PatternSpellItem("myth", "y", listOf("i", "e", "ee"), "An ancient legend about gods or heroes", "Greek-origin words spell the short /i/ sound with 'y': myth!", 1),
        PatternSpellItem("young", "ou", listOf("u", "o", "oo"), "Not old; still growing", "Year 3/4 rule: the /u/ sound is spelt 'ou' in 'young'!", 1),
        PatternSpellItem("touch", "ou", listOf("u", "o", "oo"), "Feel something gently with your fingers", "The /u/ sound is spelt 'ou' in 'touch'!", 1),
        PatternSpellItem("double", "ou", listOf("u", "o", "oo"), "Twice as much as one", "The /u/ sound is spelt 'ou' in 'double'!", 1),
        PatternSpellItem("Egypt", "y", listOf("i", "e", "ee"), "Land of the Nile and ancient pharaohs", "The middle /i/ sound in 'Egypt' is spelt with 'y'!", 2),
        PatternSpellItem("country", "ou", listOf("u", "o", "oo"), "A nation such as Wales or Scotland", "The /u/ sound is spelt 'ou' in 'country'!", 1),
        PatternSpellItem("cousin", "ou", listOf("u", "o", "oo"), "The child of your aunt or uncle", "The /u/ sound is spelt 'ou' in 'cousin'!", 1),
        PatternSpellItem("trouble", "ou", listOf("u", "o", "oo"), "A tricky problem or difficulty", "The /u/ sound is spelt 'ou' in 'trouble'!", 2),
        PatternSpellItem("crystal", "y", listOf("i", "e", "u"), "A clear, sparkling mineral shape", "Greek-origin 'crystal' uses 'y' for the /i/ sound!", 2),
        PatternSpellItem("pyramid", "y", listOf("i", "e", "u"), "Ancient triangular stone tomb", "First vowel is 'y', second is 'i': py-ra-mid!", 1),
        PatternSpellItem("mystery", "y", listOf("i", "e", "u"), "A puzzling secret waiting to be solved", "The short /i/ sound in 'mystery' is spelt 'y'!", 1)
    )

    // Ordered easy -> hard: familiar short words -> trickier Greek/French/Latin spellings
    private val ks2ChAndSc = listOf(
        PatternSpellItem("chef", "ch", listOf("sh", "s", "ss"), "A skilled professional cook", "French-origin words spell /sh/ as 'ch': chef!", 0),
        PatternSpellItem("echo", "ch", listOf("k", "ck", "c"), "A sound bouncing back off cave walls", "Greek-origin 'echo' spells /k/ as 'ch'!", 1),
        PatternSpellItem("scene", "sc", listOf("s", "c", "ss"), "A setting or part of a play", "Latin-origin 'scene' spells /s/ as 'sc'!", 0),
        PatternSpellItem("chorus", "ch", listOf("k", "ck", "c"), "The repeated singing part of a song", "Greek-origin words spell /k/ as 'ch': chorus!", 0),
        PatternSpellItem("machine", "ch", listOf("sh", "s", "ss"), "A device with moving parts", "French-origin 'machine' spells /sh/ as 'ch'!", 2),
        PatternSpellItem("science", "sc", listOf("s", "c", "ss"), "Studying how the natural world works", "Latin-origin words spell /s/ as 'sc': science!", 0),
        PatternSpellItem("chemist", "ch", listOf("k", "ck", "c"), "Scientist or shop for medicines", "Greek-origin 'chemist' spells /k/ as 'ch'!", 0),
        PatternSpellItem("scheme", "ch", listOf("k", "ck", "c"), "A carefully organised plan", "Greek-origin 'scheme' spells /k/ as 'ch'!", 1),
        PatternSpellItem("chalet", "ch", listOf("sh", "s", "ss"), "A wooden mountain cabin", "French-origin 'chalet' spells /sh/ as 'ch'!", 0),
        PatternSpellItem("character", "ch", listOf("k", "ck", "c"), "A person or creature in a story", "Greek-origin 'character' spells /k/ as 'ch'!", 0),
        PatternSpellItem("brochure", "ch", listOf("sh", "s", "ss"), "A small booklet with holiday info", "French-origin 'brochure' spells /sh/ as 'ch'!", 3),
        PatternSpellItem("crescent", "sc", listOf("s", "c", "ss"), "The curved shape of a slim moon", "Latin-origin 'crescent' uses 'sc' for /s/!", 3),
        PatternSpellItem("fascinate", "sc", listOf("s", "c", "ss"), "Capture someone's total interest", "Latin-origin 'fascinate' uses 'sc' for /s/!", 2)
    )

    // Ordered easy -> hard: shorter ey/ei/eigh -> -gue/-que -> Year 5/6 -cial/-tial
    private val ks2GueQueEighCial = listOf(
        PatternSpellItem("obey", "ey", listOf("ay", "ai", "eigh"), "Follow instructions carefully", "Spell the /ay/ ending as 'ey' in 'obey'!"),
        PatternSpellItem("vein", "ei", listOf("ay", "ai", "ie"), "Carries blood back towards the heart", "Spell the /ay/ sound as 'ei' in 'vein'!", 1),
        PatternSpellItem("weigh", "eigh", listOf("ay", "ai", "ey"), "Find how heavy something is in grams", "Spell the long /ay/ sound with 'eigh': weigh!"),
        PatternSpellItem("league", "gue", listOf("g", "ge", "gh"), "A group of sports teams competing", "French-origin words end in '-gue' for /g/: league!"),
        PatternSpellItem("tongue", "gue", listOf("g", "ge", "gh"), "Helps you taste food and speak", "French-origin 'tongue' ends in '-gue'!"),
        PatternSpellItem("unique", "que", listOf("k", "ck", "ke"), "One of a kind; completely special", "French-origin 'unique' ends in '-que'!"),
        PatternSpellItem("antique", "que", listOf("k", "ck", "ke"), "A precious object from long ago", "French-origin words end in '-que' for /k/: antique!"),
        PatternSpellItem("neighbour", "eigh", listOf("ay", "ai", "ey"), "Someone who lives right next door", "UK spelling uses 'eigh' (and '-our'): neighbour!"),
        PatternSpellItem("partial", "tial", listOf("cial", "shal", "sial"), "Only a part, not the whole", "After the consonant 'r', use '-tial': partial!"),
        PatternSpellItem("official", "cial", listOf("tial", "shal", "sial"), "Approved by people in charge", "Year 5/6 rule: '-cial' is common after a vowel letter: official!"),
        PatternSpellItem("essential", "tial", listOf("cial", "shal", "sial"), "Absolutely needed and vital", "Year 5/6 rule: '-tial' is common after a consonant letter: essential!"),
        PatternSpellItem("artificial", "cial", listOf("tial", "shal", "sial"), "Made by humans rather than nature", "After the vowel 'i', use '-cial': artificial!"),
        PatternSpellItem("confidential", "tial", listOf("cial", "shal", "sial"), "Private and meant to stay secret", "After the consonant 'n', use '-tial': confidential!")
    )

    private data class StressFerItem(
        val basePrompt: String,
        val correct: String,
        val distractors: List<String>,
        val rule: String
    )

    // Ordered easy -> hard: basic stress doubling -> vowel-clash hyphens -> -fer stress-shift pairs
    private val ks2FerAndStress = listOf(
        StressFerItem("garden + ing", "gardening", listOf("gardenning", "gardning", "garddening"), "Final syllable 'den' is UNSTRESSED, so do NOT double the 'n': gardening!"),
        StressFerItem("limit + ed", "limited", listOf("limitted", "limmited", "limted"), "Final syllable 'mit' is UNSTRESSED in 'LIM-it', so keep one 't': limited!"),
        StressFerItem("begin + ing", "beginning", listOf("begining", "beggining", "begginning"), "Final syllable 'gin' is stressed, so double the 'n': beginning!"),
        StressFerItem("forget + en", "forgotten", listOf("forgoten", "forggotten", "forgetten"), "Final syllable 'get/got' is stressed, so double the 't': forgotten!"),
        StressFerItem("co + operate (vowel meets vowel)", "co-operate", listOf("cooperate-e", "co-opperate", "coperate"), "Year 5/6 rule: a hyphen can join a prefix ending in a vowel to a root starting with the same vowel: co-operate!"),
        StressFerItem("re + enter (vowel meets vowel)", "re-enter", listOf("reenterr", "re-entter", "renter"), "A hyphen avoids 'ee' clashing when adding 're-' to 'enter': re-enter!"),
        StressFerItem("refer + ing", "referring", listOf("refering", "reffering", "referringg"), "The 'fer' is STILL stressed in 're-FER-ring', so double the 'r'!"),
        StressFerItem("refer + ence", "reference", listOf("referrence", "reffrence", "referance"), "The 'fer' is NO LONGER stressed in 'REF-er-ence', so keep one 'r'!"),
        StressFerItem("prefer + ed", "preferred", listOf("prefered", "preffered", "preferrd"), "The 'fer' is STILL stressed in 'pre-FERRED', so double the 'r'!"),
        StressFerItem("prefer + ence", "preference", listOf("preferrence", "prefference", "preferance"), "Stress moves to 'PREF-er-ence', so use only ONE 'r'!"),
        StressFerItem("transfer + ed", "transferred", listOf("transfered", "transffered", "transferd"), "The 'fer' is STILL stressed in 'trans-FERRED', so double the 'r'!"),
        StressFerItem("transfer + ence", "transference", listOf("transferrence", "transfference", "transferance"), "The 'fer' is unstressed in 'TRANS-fer-ence', so keep one 'r'!")
    )

    fun generateKs2SpellingPatterns(level: Int, scale: Double, rng: Random): MathQuestion = when (level) {
        1, 2, 3, 4 -> {
            val pool = when (level) {
                1 -> ks2SureTure
                2 -> ks2YAndOu
                3 -> ks2ChAndSc
                else -> ks2GueQueEighCial
            }
            val picked = pickPhased(pool, scale, rng)
            val item = picked.value
            missingLettersQuestion(
                categoryId = "eng_ks2_spelling_patterns",
                level = level,
                scale = picked.scale,
                word = item.word,
                missingChunk = item.missing,
                distractorChunks = item.distractors,
                clue = item.clue,
                sentence = "Listen carefully and spell ${item.word}.",
                explanation = item.rule,
                autoSpeak = true,
                missingIndex = item.missingIndex,
                rng = rng
            )
        }
        else -> {
            val picked = pickPhased(ks2FerAndStress, scale, rng)
            val item = picked.value
            MathQuestion(
                id = nextId("eng_ks2_spelling_patterns"),
                categoryId = "eng_ks2_spelling_patterns",
                level = 5,
                relativeScale = picked.scale,
                prompt = "Apply the KS2 suffix or prefix rule carefully!",
                englishVisual = EnglishVisual.HighlightQuoteCard(
                    text = item.basePrompt,
                    badgeLabel = "Spell KS2 RULE"
                ),
                inputMode = InputMode.MULTIPLE_CHOICE,
                correctAnswer = item.correct,
                choices = uniqueChoices(item.correct, item.distractors, 4, rng),
                explanation = item.rule,
                speechText = item.correct,
                actionCue = "Spell KS2 RULE"
            )
        }
    }
}
