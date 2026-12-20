package com.example.domain.generator.english

import com.example.domain.generator.DifficultyPhasing
import com.example.domain.generator.english.EnglishGenHelpers.audioSpellingQuestion
import com.example.domain.generator.english.EnglishGenHelpers.letterScrambleQuestion
import com.example.domain.generator.english.EnglishGenHelpers.missingLettersQuestion
import com.example.domain.generator.english.EnglishGenHelpers.nextId
import com.example.domain.generator.english.EnglishGenHelpers.pick
import com.example.domain.generator.english.EnglishGenHelpers.pickPhased
import com.example.domain.generator.english.EnglishGenHelpers.sentenceBuilderQuestion
import com.example.domain.generator.english.EnglishGenHelpers.tapWordQuestion
import com.example.domain.generator.english.EnglishGenHelpers.uniqueChoices
import com.example.domain.model.EnglishVisual
import com.example.domain.model.InputMode
import com.example.domain.model.MathQuestion
import kotlin.random.Random

/**
 * Strand 1: Phonics & Word Reading (Categories 1–5, EYFS to KS1/Lower KS2).
 * Sequenced to follow authentic UK Letters & Sounds phonics progression:
 * - Phase 2 Sets 1–2 (s, a, t, p, i, n, m, d)
 * - Phase 2 Sets 3–4 (g, o, c, k, ck, e, u, r)
 * - Phase 2 Set 5 & early Phase 3 (h, b, f, ff, l, ll, ss, j, v, w, x, y, z)
 * - Phase 3 Consonant Digraphs (sh, ch, th -> ng, qu, zz)
 * - Phase 3 Vowel Digraphs (ai, ee, oo -> oa, ar, or -> ur, ow, oi, er)
 * - Phase 3 Trigraphs (igh, ear -> air, ure, tch)
 * - Phase 4 Blends (CVCC end blends -> CCVC initial blends)
 * - Phase 5 Split Digraphs (a_e, i_e -> o_e, u_e, e_e) & Alternative Spellings
 */
object EnglishPhonicsGenerators {

    // 1. Letter Sounds & CVC Words (EYFS–Y1, UK Phase 2 -> Phase 4 progression)
    private data class CvcItem(
        val word: String,
        val vowel: String,
        val clue: String,
        val rhyme: String,
        val nonRhymes: List<String>,
        val phonicsTier: Int // 1 = Phase 2 Sets 1-2, 2 = Phase 2 Sets 3-4, 3 = Phase 2 Set 5 / Phase 3 letters
    )

    private val cvcItems = listOf(
        // Tier 1: Phase 2 Sets 1–2 (s, a, t, p, i, n, m, d)
        CvcItem("sat", "a", "Rested down on a chair", "mat", listOf("pin", "tip", "dim"), 1),
        CvcItem("tap", "a", "Water pours out of this in the sink", "nap", listOf("sit", "pin", "mad"), 1),
        CvcItem("pin", "i", "Small and sharp for sewing", "tin", listOf("sat", "map", "pad"), 1),
        CvcItem("pan", "a", "Used for cooking pancakes", "man", listOf("sit", "dip", "tip"), 1),
        CvcItem("mat", "a", "Wipe your muddy shoes on this", "pat", listOf("pin", "sip", "din"), 1),
        CvcItem("sit", "i", "Take a seat on the bench", "pit", listOf("pan", "map", "sad"), 1),
        CvcItem("nap", "a", "A short cosy afternoon sleep", "map", listOf("tin", "sit", "dip"), 1),
        CvcItem("dad", "a", "Another word for father", "sad", listOf("pin", "tip", "mat"), 1),
        CvcItem("tin", "i", "A metal can of baked beans", "pin", listOf("mat", "pan", "sap"), 1),
        CvcItem("tip", "i", "The very top end of a pencil", "sip", listOf("man", "pad", "sat"), 1),
        CvcItem("map", "a", "Shows roads, rivers, and treasure", "tap", listOf("pin", "sit", "sad"), 1),
        CvcItem("pad", "a", "A thick block of paper for drawing", "mad", listOf("tin", "tip", "pan"), 1),

        // Tier 2: Phase 2 Sets 3–4 (g, o, c, k, e, u, r)
        CvcItem("cat", "a", "A furry pet that purrs", "hat", listOf("dog", "sun", "pin"), 2),
        CvcItem("dog", "o", "A friendly pet that barks", "frog", listOf("cat", "cup", "red"), 2),
        CvcItem("pig", "i", "A pink farm animal", "dig", listOf("cat", "cup", "pot"), 2),
        CvcItem("sun", "u", "Shines bright in the sky", "run", listOf("pig", "mat", "cot"), 2),
        CvcItem("cup", "u", "You drink tea or milk from this", "pup", listOf("dog", "pan", "net"), 2),
        CvcItem("red", "e", "The colour of a London bus", "bed", listOf("cup", "pig", "pot"), 2),
        CvcItem("pot", "o", "Used to boil soup on the stove", "cot", listOf("sun", "pen", "rug"), 2),
        CvcItem("net", "e", "Catches fish or football goals", "pet", listOf("dog", "cap", "mud"), 2),
        CvcItem("pen", "e", "Used for writing neatly in ink", "ten", listOf("cup", "cot", "rug"), 2),
        CvcItem("rug", "u", "A soft mat on the living room floor", "mug", listOf("cat", "net", "pot"), 2),
        CvcItem("cap", "a", "A sporty hat with a peak", "gap", listOf("dog", "pen", "mud"), 2),
        CvcItem("mud", "u", "Squishy brown earth after rain", "bud", listOf("cat", "pot", "ten"), 2),

        // Tier 3: Phase 2 Set 5 + Phase 3 single letters (h, b, f, l, j, v, w, x, y, z)
        CvcItem("hat", "a", "You wear this on your head", "bat", listOf("cup", "log", "net"), 3),
        CvcItem("bed", "e", "You sleep in this at night", "red", listOf("hat", "pig", "mug"), 3),
        CvcItem("fox", "o", "A clever orange woodland animal", "box", listOf("hen", "jam", "lid"), 3),
        CvcItem("hen", "e", "A farm bird that lays eggs", "pen", listOf("rug", "bat", "mop"), 3),
        CvcItem("bus", "u", "A big red London vehicle", "fuss", listOf("cat", "net", "pot"), 3),
        CvcItem("jam", "a", "Sweet fruity spread on toast", "ham", listOf("fox", "peg", "zip"), 3),
        CvcItem("peg", "e", "Hang your coat on this at school", "leg", listOf("sun", "pot", "fin"), 3),
        CvcItem("mop", "o", "Used to clean a wet floor", "hop", listOf("pen", "bug", "cap"), 3),
        CvcItem("bug", "u", "A tiny garden insect", "rug", listOf("hat", "fin", "bed"), 3),
        CvcItem("van", "a", "A vehicle for carrying parcels", "pan", listOf("pig", "dot", "cub"), 3),
        CvcItem("box", "o", "A cardboard cube for toys", "fox", listOf("hat", "peg", "zip"), 3),
        CvcItem("zip", "i", "Fastens up your warm coat", "pip", listOf("bus", "log", "jam"), 3),
        CvcItem("jet", "e", "A super-fast plane in the sky", "pet", listOf("box", "jam", "bug"), 3),
        CvcItem("log", "o", "A fallen wooden tree trunk", "frog", listOf("hat", "pen", "zip"), 3)
    )

    private data class BlendItem(
        val word: String,
        val blend: String,
        val clue: String,
        val wrongBlends: List<String>,
        val phonicsTier: Int // 1 = Phase 2 double consonants (ck/ll/ff/ss), 2 = Phase 4 CVCC end blends, 3 = Phase 4 CCVC blends
    )

    private val blendItems = listOf(
        // Tier 1: Phase 2 Set 5 double consonants
        BlendItem("duck", "ck", "Quacks and swims on the pond", listOf("ll", "ss", "ff"), 1),
        BlendItem("bell", "ll", "Rings loudly at school", listOf("ck", "ss", "ff"), 1),
        BlendItem("hill", "ll", "A grassy slope to climb up", listOf("ck", "ff", "ss"), 1),
        BlendItem("puff", "ff", "A gentle blow of wind", listOf("ll", "ck", "ss"), 1),
        BlendItem("moss", "ss", "Soft green plants on damp stones", listOf("ll", "ff", "ck"), 1),
        BlendItem("sock", "ck", "Keeps your foot warm inside a shoe", listOf("ll", "ss", "ff"), 1),
        BlendItem("doll", "ll", "A toy figure you can dress up", listOf("ck", "ss", "ff"), 1),
        BlendItem("kiss", "ss", "A gentle peck on the cheek", listOf("ll", "ck", "ff"), 1),
        BlendItem("lock", "ck", "Opens when you turn the key", listOf("ll", "ss", "ff"), 1),

        // Tier 2: Phase 4 CVCC end consonant blends
        BlendItem("pond", "nd", "Where frogs love to swim", listOf("mp", "nt", "nk"), 2),
        BlendItem("lamp", "mp", "Lights up your bedside table", listOf("nd", "nt", "st"), 2),
        BlendItem("tent", "nt", "You sleep in this when camping", listOf("nd", "mp", "st"), 2),
        BlendItem("nest", "st", "A cosy home built by a bird", listOf("nd", "nt", "mp"), 2),
        BlendItem("hand", "nd", "Has five fingers for waving", listOf("mp", "nt", "st"), 2),
        BlendItem("milk", "lk", "A cold white drink from cows", listOf("nd", "mp", "lt"), 2),
        BlendItem("jump", "mp", "Leap high into the air", listOf("nd", "nt", "st"), 2),
        BlendItem("wind", "nd", "Blows autumn leaves across the park", listOf("mp", "nt", "lk"), 2),
        BlendItem("belt", "lt", "Fastens neatly around your waist", listOf("nd", "mp", "nk"), 2),
        BlendItem("sink", "nk", "Basin where you wash your hands", listOf("nd", "mp", "st"), 2),

        // Tier 3: Phase 4 CCVC initial consonant blends
        BlendItem("frog", "fr", "A green pond jumper", listOf("fl", "tr", "st"), 3),
        BlendItem("star", "st", "Twinkles in the night sky", listOf("sp", "br", "cl"), 3),
        BlendItem("clap", "cl", "Tap your hands together", listOf("cr", "gl", "pl"), 3),
        BlendItem("plum", "pl", "A sweet purple fruit", listOf("pr", "bl", "dr"), 3),
        BlendItem("drum", "dr", "A musical instrument you beat", listOf("tr", "br", "gr"), 3),
        BlendItem("swim", "sw", "Move through water", listOf("sn", "sp", "sl"), 3),
        BlendItem("crab", "cr", "Walks sideways on the beach", listOf("cl", "gr", "tr"), 3),
        BlendItem("flag", "fl", "Flutters at the top of a pole", listOf("fr", "gl", "sl"), 3),
        BlendItem("twig", "tw", "A thin little stick from a tree", listOf("tr", "sw", "cl"), 3),
        BlendItem("step", "st", "One stair on a staircase", listOf("sp", "sl", "fr"), 3),
        BlendItem("grin", "gr", "A wide, happy smile", listOf("gl", "cr", "tr"), 3),
        BlendItem("snap", "sn", "Break a crisp biscuit in half", listOf("sl", "sp", "sw"), 3)
    )

    private fun <T> selectByPhonicsTier(items: List<T>, scale: Double, tierOf: (T) -> Int): List<T> {
        val maxTier = items.maxOfOrNull(tierOf) ?: 1
        val filtered = when {
            maxTier <= 1 -> items
            maxTier == 2 -> when {
                scale < 0.38 -> items.filter { tierOf(it) == 1 }
                scale < 0.68 -> items
                else -> items.filter { tierOf(it) == 2 }
            }
            else -> when {
                scale < 0.38 -> items.filter { tierOf(it) == 1 }
                scale < 0.68 -> items.filter { tierOf(it) <= 2 }
                else -> items.filter { tierOf(it) == maxTier }
            }
        }
        return filtered.ifEmpty { items }
    }

    private fun phonicsScale(tier: Int, maxTier: Int, baseScale: Double): Double {
        val tierFraction = if (maxTier <= 1) 0.5 else (tier - 1).toDouble() / (maxTier - 1).toDouble()
        return (0.18 + tierFraction * 0.56 + baseScale * 0.22).coerceIn(0.15, 0.96)
    }

    fun generateLetterSounds(level: Int, scale: Double, rng: Random): MathQuestion = when (level) {
        1 -> {
            val pool = selectByPhonicsTier(cvcItems, scale) { it.phonicsTier }
            val item = pick(pool, rng)
            val first = item.word.first().toString()
            val tierLetters = when (item.phonicsTier) {
                1 -> listOf("s", "t", "p", "n", "m", "d")
                2 -> listOf("c", "d", "g", "m", "n", "p", "r", "s", "t")
                else -> listOf("b", "c", "d", "f", "h", "j", "l", "m", "p", "s", "v", "w", "z")
            }.filter { it != first }
            missingLettersQuestion(
                categoryId = "eng_letter_sounds", level = 1, scale = phonicsScale(item.phonicsTier, 3, scale),
                word = item.word, missingChunk = first, distractorChunks = tierLetters,
                clue = item.clue, sentence = "The word is ${item.word}.",
                explanation = "'${item.word}' starts with the sound '$first'.",
                autoSpeak = true, missingIndex = 0, rng = rng
            )
        }
        2 -> {
            val pool = selectByPhonicsTier(cvcItems, scale) { it.phonicsTier }
            val item = pick(pool, rng)
            val vowelDistractors = if (item.phonicsTier == 1 && scale < 0.35) {
                listOf("a", "i", "o", "e").filter { it != item.vowel }
            } else {
                listOf("a", "e", "i", "o", "u").filter { it != item.vowel }
            }
            missingLettersQuestion(
                categoryId = "eng_letter_sounds", level = 2, scale = phonicsScale(item.phonicsTier, 3, scale),
                word = item.word, missingChunk = item.vowel,
                distractorChunks = vowelDistractors,
                clue = item.clue, sentence = "Listen for the middle vowel in ${item.word}.",
                explanation = "'${item.word}' has the short vowel '${item.vowel}' in the middle.",
                autoSpeak = true, missingIndex = 1, rng = rng
            )
        }
        3 -> {
            val pool = selectByPhonicsTier(cvcItems, scale) { it.phonicsTier }
            val item = pick(pool, rng)
            MathQuestion(
                id = nextId("eng_letter_sounds"),
                categoryId = "eng_letter_sounds",
                level = 3,
                relativeScale = phonicsScale(item.phonicsTier, 3, scale),
                prompt = "Which word rhymes with '${item.word}'?",
                englishVisual = EnglishVisual.PhonicsSoundButtons(
                    segments = item.word.map { it.toString() },
                    clueText = "Listen for the same ending sound!"
                ),
                inputMode = InputMode.MULTIPLE_CHOICE,
                correctAnswer = item.rhyme,
                choices = uniqueChoices(item.rhyme, item.nonRhymes, 4, rng),
                explanation = "'${item.word}' and '${item.rhyme}' share the same rhyming ending sound!",
                speechText = item.word,
                autoSpeak = true,
                actionCue = "Find RHYMING word"
            )
        }
        4 -> {
            val pool = selectByPhonicsTier(cvcItems, scale) { it.phonicsTier }
            val item = pick(pool, rng)
            letterScrambleQuestion(
                categoryId = "eng_letter_sounds", level = 4, scale = phonicsScale(item.phonicsTier, 3, scale),
                word = item.word, clue = item.clue, sentence = "Spell the word ${item.word}.",
                explanation = "The letters blend together to spell '${item.word}'.",
                autoSpeak = true, rng = rng
            )
        }
        else -> {
            val pool = selectByPhonicsTier(blendItems, scale) { it.phonicsTier }
            val item = pick(pool, rng)
            val adjScale = phonicsScale(item.phonicsTier, 3, scale)
            val useScramble = when {
                item.phonicsTier == 1 -> false
                scale >= 0.68 -> rng.nextDouble() < 0.65
                else -> rng.nextBoolean()
            }
            if (!useScramble) {
                missingLettersQuestion(
                    categoryId = "eng_letter_sounds", level = 5, scale = adjScale,
                    word = item.word, missingChunk = item.blend, distractorChunks = item.wrongBlends,
                    clue = item.clue, sentence = "Listen to the sound in ${item.word}.",
                    explanation = if (item.phonicsTier == 1) {
                        "'${item.word}' ends with the double-letter sound '${item.blend}'."
                    } else {
                        "'${item.word}' uses the consonant blend '${item.blend}'."
                    },
                    autoSpeak = true, rng = rng
                )
            } else {
                letterScrambleQuestion(
                    categoryId = "eng_letter_sounds", level = 5, scale = adjScale,
                    word = item.word, clue = item.clue, sentence = "Spell ${item.word}.",
                    explanation = "Blend the sounds carefully to spell '${item.word}'.",
                    autoSpeak = true, rng = rng
                )
            }
        }
    }

    // 2. Digraphs, Trigraphs & Split Digraphs (UK Phase 3 -> Phase 5)
    private data class PhonicsWord(
        val word: String,
        val segments: List<String>,
        val targetSound: String,
        val distractors: List<String>,
        val clue: String,
        val phonicsTier: Int = 1,
        val isSplit: Boolean = false
    )

    private val consonantDigraphs = listOf(
        // Tier 1: Phase 3 early consonant digraphs (sh, ch, th)
        PhonicsWord("ship", listOf("sh", "i", "p"), "sh", listOf("ch", "th", "ng"), "Sails across the sea", 1),
        PhonicsWord("shop", listOf("sh", "o", "p"), "sh", listOf("ch", "th", "qu"), "A place where you buy things", 1),
        PhonicsWord("fish", listOf("f", "i", "sh"), "sh", listOf("ch", "th", "ck"), "Swims underwater with fins", 1),
        PhonicsWord("shell", listOf("sh", "e", "ll"), "sh", listOf("ch", "th", "wh"), "Found on a sandy beach", 1),
        PhonicsWord("chip", listOf("ch", "i", "p"), "ch", listOf("sh", "th", "qu"), "A crispy potato treat", 1),
        PhonicsWord("chin", listOf("ch", "i", "n"), "ch", listOf("sh", "th", "ng"), "Just below your mouth", 1),
        PhonicsWord("chat", listOf("ch", "a", "t"), "ch", listOf("sh", "th", "wh"), "A friendly talk with a friend", 1),
        PhonicsWord("chop", listOf("ch", "o", "p"), "ch", listOf("sh", "th", "qu"), "Cut vegetables with care", 1),
        PhonicsWord("moth", listOf("m", "o", "th"), "th", listOf("sh", "ch", "ng"), "Flutters near a light at night", 1),
        PhonicsWord("bath", listOf("b", "a", "th"), "th", listOf("sh", "ch", "ck"), "A warm tub for washing", 1),
        PhonicsWord("path", listOf("p", "a", "th"), "th", listOf("sh", "ch", "ng"), "A narrow track to walk along", 1),
        PhonicsWord("thin", listOf("th", "i", "n"), "th", listOf("sh", "ch", "qu"), "Opposite of thick", 1),
        // Tier 2: Phase 3 later consonant digraphs (ng, qu, zz)
        PhonicsWord("ring", listOf("r", "i", "ng"), "ng", listOf("nk", "sh", "ch"), "Worn on a finger", 2),
        PhonicsWord("king", listOf("k", "i", "ng"), "ng", listOf("sh", "ch", "th"), "Wears a shiny golden crown", 2),
        PhonicsWord("song", listOf("s", "o", "ng"), "ng", listOf("sh", "th", "ck"), "Music you sing out loud", 2),
        PhonicsWord("wing", listOf("w", "i", "ng"), "ng", listOf("sh", "ch", "th"), "Helps a bird fly through the sky", 2),
        PhonicsWord("quiz", listOf("qu", "i", "z"), "qu", listOf("ch", "sh", "th"), "A fun game of questions", 2),
        PhonicsWord("quit", listOf("qu", "i", "t"), "qu", listOf("ch", "sh", "ng"), "To stop doing something", 2),
        PhonicsWord("quack", listOf("qu", "a", "ck"), "qu", listOf("sh", "ch", "th"), "The sound a duck makes", 2),
        PhonicsWord("buzz", listOf("b", "u", "zz"), "zz", listOf("ss", "ll", "ck"), "The humming sound a bee makes", 2),
        PhonicsWord("fizz", listOf("f", "i", "zz"), "zz", listOf("ss", "ll", "sh"), "Bubbles rising in lemonade", 2)
    )

    private val vowelDigraphs = listOf(
        // Tier 1: Phase 3 first vowel digraphs (ai, ee, oo)
        PhonicsWord("rain", listOf("r", "ai", "n"), "ai", listOf("ee", "oa", "oo"), "Drops falling from grey clouds", 1),
        PhonicsWord("tail", listOf("t", "ai", "l"), "ai", listOf("oa", "ee", "oo"), "A dog wags this when happy", 1),
        PhonicsWord("sail", listOf("s", "ai", "l"), "ai", listOf("ee", "oa", "or"), "Catches wind on a boat", 1),
        PhonicsWord("snail", listOf("s", "n", "ai", "l"), "ai", listOf("ee", "oa", "oo"), "Carries a spiral shell slowly", 1),
        PhonicsWord("tree", listOf("t", "r", "ee"), "ee", listOf("ai", "oa", "or"), "Tall plant with green leaves", 1),
        PhonicsWord("feet", listOf("f", "ee", "t"), "ee", listOf("ai", "oo", "oa"), "You wear socks and shoes on these", 1),
        PhonicsWord("sheep", listOf("sh", "ee", "p"), "ee", listOf("ai", "oa", "oo"), "A woolly white farm animal", 1),
        PhonicsWord("moon", listOf("m", "oo", "n"), "oo", listOf("oa", "ee", "ar"), "Glows in the dark night sky", 1),
        PhonicsWord("boot", listOf("b", "oo", "t"), "oo", listOf("oa", "ai", "ee"), "A sturdy shoe for muddy puddles", 1),
        PhonicsWord("spoon", listOf("s", "p", "oo", "n"), "oo", listOf("oa", "ee", "ai"), "Used for eating cereal or soup", 1),
        // Tier 2: Phase 3 mid vowel digraphs (oa, ar, or)
        PhonicsWord("boat", listOf("b", "oa", "t"), "oa", listOf("ai", "ee", "oo"), "Floats gently on the pond", 2),
        PhonicsWord("goat", listOf("g", "oa", "t"), "oa", listOf("ai", "ee", "ar"), "A farm animal with horns", 2),
        PhonicsWord("coat", listOf("c", "oa", "t"), "oa", listOf("ai", "oo", "or"), "Keeps you warm on chilly days", 2),
        PhonicsWord("toast", listOf("t", "oa", "s", "t"), "oa", listOf("ai", "ee", "oo"), "Warm crispy bread for breakfast", 2),
        PhonicsWord("star", listOf("s", "t", "ar"), "ar", listOf("or", "er", "ee"), "Shines far out in space", 2),
        PhonicsWord("park", listOf("p", "ar", "k"), "ar", listOf("or", "oa", "ee"), "A green place with swings and slides", 2),
        PhonicsWord("barn", listOf("b", "ar", "n"), "ar", listOf("or", "ur", "oa"), "A big farm building for hay", 2),
        PhonicsWord("fork", listOf("f", "or", "k"), "or", listOf("ar", "oo", "ai"), "Used with a knife at dinner", 2),
        PhonicsWord("horn", listOf("h", "or", "n"), "or", listOf("ar", "oa", "ur"), "Makes a loud beep on a car", 2),
        PhonicsWord("storm", listOf("s", "t", "or", "m"), "or", listOf("ar", "oo", "ur"), "Thunder, lightning, and heavy rain", 2),
        // Tier 3: Phase 3 later vowel digraphs (ur, ow, oi, er)
        PhonicsWord("turn", listOf("t", "ur", "n"), "ur", listOf("or", "ar", "oi"), "Spin round to face another way", 3),
        PhonicsWord("surf", listOf("s", "ur", "f"), "ur", listOf("or", "ar", "er"), "Ride across ocean waves on a board", 3),
        PhonicsWord("coin", listOf("c", "oi", "n"), "oi", listOf("oa", "ow", "oo"), "A shiny round piece of money", 3),
        PhonicsWord("soil", listOf("s", "oi", "l"), "oi", listOf("oa", "oo", "ur"), "Brown earth where flowers grow", 3),
        PhonicsWord("boil", listOf("b", "oi", "l"), "oi", listOf("oa", "ow", "or"), "Heat water until it bubbles", 3),
        PhonicsWord("fern", listOf("f", "er", "n"), "er", listOf("ar", "or", "oi"), "A leafy woodland plant", 3),
        PhonicsWord("owl", listOf("ow", "l"), "ow", listOf("oi", "oa", "ar"), "A wise bird that hoots at night", 3),
        PhonicsWord("town", listOf("t", "ow", "n"), "ow", listOf("oi", "oa", "oo"), "A place with shops and streets", 3)
    )

    private val trigraphWords = listOf(
        // Tier 1: Phase 3 core trigraphs (igh, ear)
        PhonicsWord("night", listOf("n", "igh", "t"), "igh", listOf("air", "ear", "ure"), "When the stars come out", 1),
        PhonicsWord("light", listOf("l", "igh", "t"), "igh", listOf("air", "ear", "tch"), "Helps you see in the dark", 1),
        PhonicsWord("sight", listOf("s", "igh", "t"), "igh", listOf("ear", "air", "ure"), "Using your eyes to see", 1),
        PhonicsWord("high", listOf("h", "igh"), "igh", listOf("air", "ear", "ure"), "Far up in the sky", 1),
        PhonicsWord("bright", listOf("b", "r", "igh", "t"), "igh", listOf("air", "ear", "ure"), "Shining very strongly", 1),
        PhonicsWord("hear", listOf("h", "ear"), "ear", listOf("air", "igh", "ure"), "Listen to sounds with your ears", 1),
        PhonicsWord("beard", listOf("b", "ear", "d"), "ear", listOf("air", "igh", "ure"), "Hair growing on a chin", 1),
        PhonicsWord("near", listOf("n", "ear"), "ear", listOf("air", "igh", "ure"), "Close by, not far away", 1),
        // Tier 2: Phase 3 harder trigraphs (air, ure, tch)
        PhonicsWord("chair", listOf("ch", "air"), "air", listOf("ear", "igh", "ure"), "You sit down on this", 2),
        PhonicsWord("stair", listOf("s", "t", "air"), "air", listOf("ear", "igh", "tch"), "A step going up to bed", 2),
        PhonicsWord("pair", listOf("p", "air"), "air", listOf("ear", "igh", "ure"), "Two matching things together", 2),
        PhonicsWord("fairy", listOf("f", "air", "y"), "air", listOf("ear", "igh", "ure"), "A tiny magical storybook creature", 2),
        PhonicsWord("pure", listOf("p", "ure"), "ure", listOf("air", "ear", "igh"), "Completely clean and clear", 2),
        PhonicsWord("cure", listOf("c", "ure"), "ure", listOf("air", "ear", "igh"), "Medicine that makes you well again", 2),
        PhonicsWord("catch", listOf("c", "a", "tch"), "tch", listOf("igh", "air", "ear"), "Grab a ball in the air", 2),
        PhonicsWord("match", listOf("m", "a", "tch"), "tch", listOf("igh", "air", "ear"), "Two things that go together", 2),
        PhonicsWord("patch", listOf("p", "a", "tch"), "tch", listOf("igh", "air", "ear"), "A small piece sewn over a hole", 2)
    )

    private val splitDigraphWords = listOf(
        // Tier 1: Phase 5 a_e & i_e
        PhonicsWord("cake", listOf("c", "a", "k", "e"), "a_e", listOf("i_e", "o_e", "u_e"), "A sweet birthday treat", 1, true),
        PhonicsWord("snake", listOf("s", "n", "a", "k", "e"), "a_e", listOf("i_e", "o_e", "u_e"), "A long slithery reptile", 1, true),
        PhonicsWord("gate", listOf("g", "a", "t", "e"), "a_e", listOf("i_e", "o_e", "u_e"), "Opens into a garden or field", 1, true),
        PhonicsWord("lake", listOf("l", "a", "k", "e"), "a_e", listOf("i_e", "o_e", "u_e"), "A big stretch of calm water", 1, true),
        PhonicsWord("whale", listOf("wh", "a", "l", "e"), "a_e", listOf("i_e", "o_e", "u_e"), "A giant ocean mammal", 1, true),
        PhonicsWord("kite", listOf("k", "i", "t", "e"), "i_e", listOf("a_e", "o_e", "u_e"), "Flies high on a windy day", 1, true),
        PhonicsWord("bike", listOf("b", "i", "k", "e"), "i_e", listOf("a_e", "o_e", "u_e"), "Has two wheels and pedals", 1, true),
        PhonicsWord("five", listOf("f", "i", "v", "e"), "i_e", listOf("a_e", "o_e", "u_e"), "The number of fingers on one hand", 1, true),
        PhonicsWord("smile", listOf("s", "m", "i", "l", "e"), "i_e", listOf("a_e", "o_e", "u_e"), "A happy curve on your face", 1, true),
        PhonicsWord("prize", listOf("p", "r", "i", "z", "e"), "i_e", listOf("a_e", "o_e", "u_e"), "A reward for winning a game", 1, true),
        // Tier 2: Phase 5 o_e, u_e & e_e
        PhonicsWord("bone", listOf("b", "o", "n", "e"), "o_e", listOf("a_e", "i_e", "u_e"), "A dog loves to chew this", 2, true),
        PhonicsWord("home", listOf("h", "o", "m", "e"), "o_e", listOf("a_e", "i_e", "u_e"), "The cosy place where you live", 2, true),
        PhonicsWord("rope", listOf("r", "o", "p", "e"), "o_e", listOf("a_e", "i_e", "u_e"), "Thick twisted cord for climbing", 2, true),
        PhonicsWord("stone", listOf("s", "t", "o", "n", "e"), "o_e", listOf("a_e", "i_e", "u_e"), "A smooth grey pebble on the ground", 2, true),
        PhonicsWord("cube", listOf("c", "u", "b", "e"), "u_e", listOf("a_e", "i_e", "o_e"), "A 3D box shape like a dice", 2, true),
        PhonicsWord("flute", listOf("f", "l", "u", "t", "e"), "u_e", listOf("a_e", "i_e", "o_e"), "A silver musical instrument", 2, true),
        PhonicsWord("tube", listOf("t", "u", "b", "e"), "u_e", listOf("a_e", "i_e", "o_e"), "A hollow cylinder for toothpaste", 2, true),
        PhonicsWord("theme", listOf("th", "e", "m", "e"), "e_e", listOf("a_e", "i_e", "o_e"), "The main topic of a party or story", 2, true),
        PhonicsWord("these", listOf("th", "e", "s", "e"), "e_e", listOf("a_e", "i_e", "o_e"), "Points to things close by", 2, true)
    )

    private data class AltSpellingItem(
        val word: String,
        val chunk: String,
        val distractors: List<String>,
        val clue: String,
        val phonicsTier: Int, // 1 = ay/ou/ea/oy, 2 = ie/ir/ue/aw, 3 = ph/ey/soft c/soft g
        val missingIndex: Int? = null
    )

    private val altSpellingWords = listOf(
        // Tier 1: Phase 5 early alternative graphemes (ay, ou, ea, oy)
        AltSpellingItem("play", "ay", listOf("ai", "ey", "oy"), "Have fun with games and friends", 1),
        AltSpellingItem("tray", "ay", listOf("ai", "ey", "ee"), "Flat dish for carrying cups", 1),
        AltSpellingItem("spray", "ay", listOf("ai", "ey", "oy"), "Fine mist of water drops", 1),
        AltSpellingItem("cloud", "ou", listOf("ow", "oa", "oo"), "Fluffy white shape floating in the sky", 1),
        AltSpellingItem("shout", "ou", listOf("ow", "oa", "oo"), "Call out in a very loud voice", 1),
        AltSpellingItem("beach", "ea", listOf("ee", "ie", "ey"), "Sandy place by the UK seaside", 1),
        AltSpellingItem("leaf", "ea", listOf("ee", "ie", "ey"), "Grows green on tree branches", 1),
        AltSpellingItem("boy", "oy", listOf("oi", "ay", "ow"), "A young lad", 1),
        AltSpellingItem("toy", "oy", listOf("oi", "ay", "ey"), "Something fun to play with", 1),
        // Tier 2: Phase 5 mid alternative graphemes (ie, ir, ue, aw, ow)
        AltSpellingItem("field", "ie", listOf("ee", "ea", "ey"), "A grassy meadow for sheep", 2),
        AltSpellingItem("chief", "ie", listOf("ee", "ea", "ei"), "The leader of a group", 2),
        AltSpellingItem("bird", "ir", listOf("ur", "er", "or"), "Feathered animal with wings", 2),
        AltSpellingItem("skirt", "ir", listOf("ur", "er", "or"), "An item of clothing worn round the waist", 2),
        AltSpellingItem("blue", "ue", listOf("oo", "ew", "oa"), "The colour of a clear summer sky", 2),
        AltSpellingItem("glue", "ue", listOf("oo", "ew", "ow"), "Sticky paste for crafts", 2),
        AltSpellingItem("claw", "aw", listOf("or", "au", "ow"), "Sharp curved nail on a crab or lion", 2),
        AltSpellingItem("draw", "aw", listOf("or", "au", "ow"), "Make a picture with pencils", 2),
        AltSpellingItem("clown", "ow", listOf("ou", "oa", "aw"), "A funny circus performer", 2),
        // Tier 3: Phase 5 advanced alternative spellings (ph, ey, soft c/g, wh, ew)
        AltSpellingItem("phone", "ph", listOf("f", "gh", "th"), "Used to call someone", 3),
        AltSpellingItem("dolphin", "ph", listOf("f", "gh", "th"), "A clever ocean mammal that leaps", 3),
        AltSpellingItem("donkey", "ey", listOf("ee", "ea", "ie"), "A gentle animal on the seaside beach", 3),
        AltSpellingItem("chimney", "ey", listOf("ee", "ea", "ie"), "Smoke rises out of this on a roof", 3),
        AltSpellingItem("giant", "g", listOf("j", "c", "s"), "A huge storybook person", 3, missingIndex = 0),
        AltSpellingItem("city", "c", listOf("s", "k", "z"), "A very large town like London", 3, missingIndex = 0),
        AltSpellingItem("wheel", "wh", listOf("w", "h", "th"), "Round part that spins on a bike", 3, missingIndex = 0),
        AltSpellingItem("chew", "ew", listOf("oo", "ue", "ow"), "Bite food slowly with your teeth", 3),
        // Missing Year 1 DfE Appendix 1 graphemes: ea (/ɛ/), oe, ore, au, are, nk
        AltSpellingItem("bread", "ea", listOf("e", "ee", "ai"), "Sliced and toasted for breakfast", 2),
        AltSpellingItem("head", "ea", listOf("e", "ee", "ai"), "Where you wear a woolly hat", 2),
        AltSpellingItem("toe", "oe", listOf("oa", "ow", "oo"), "One of five digits on your foot", 2),
        AltSpellingItem("more", "ore", listOf("or", "aw", "au"), "A greater amount than before", 2),
        AltSpellingItem("score", "ore", listOf("or", "aw", "au"), "Win a goal in football", 2),
        AltSpellingItem("author", "au", listOf("aw", "or", "ou"), "A writer of books and stories", 3, missingIndex = 0),
        AltSpellingItem("haunt", "au", listOf("aw", "or", "ou"), "A spooky castle tale", 3),
        AltSpellingItem("care", "are", listOf("air", "ear", "er"), "Look after someone kindly", 3),
        AltSpellingItem("share", "are", listOf("air", "ear", "er"), "Split snacks fairly with friends", 3),
        AltSpellingItem("bank", "nk", listOf("ng", "ck", "nt"), "Grassy slope beside a river", 1),
        AltSpellingItem("think", "nk", listOf("ng", "ck", "nt"), "Use your clever brain to solve a puzzle", 1)
    )

    fun generateDigraphsTrigraphs(level: Int, scale: Double, rng: Random): MathQuestion = when (level) {
        1 -> {
            val pool = selectByPhonicsTier(consonantDigraphs, scale) { it.phonicsTier }
            val item = pick(pool, rng)
            missingLettersQuestion(
                categoryId = "eng_digraphs_trigraphs", level = 1, scale = phonicsScale(item.phonicsTier, 2, scale),
                word = item.word, missingChunk = item.targetSound, distractorChunks = item.distractors,
                clue = item.clue, sentence = "Listen to the sound in ${item.word}.",
                explanation = "'${item.word}' contains the consonant digraph '${item.targetSound}'.",
                autoSpeak = true, rng = rng
            )
        }
        2 -> {
            val pool = selectByPhonicsTier(vowelDigraphs, scale) { it.phonicsTier }
            val item = pick(pool, rng)
            val adjScale = phonicsScale(item.phonicsTier, 3, scale)
            if (rng.nextBoolean()) {
                missingLettersQuestion(
                    categoryId = "eng_digraphs_trigraphs", level = 2, scale = adjScale,
                    word = item.word, missingChunk = item.targetSound, distractorChunks = item.distractors,
                    clue = item.clue, sentence = "The word is ${item.word}.",
                    explanation = "'${item.word}' uses the vowel digraph '${item.targetSound}'.",
                    autoSpeak = true, rng = rng
                )
            } else {
                val targetIdx = item.segments.indexOf(item.targetSound).coerceAtLeast(0)
                val maskedSegments = item.segments.mapIndexed { idx, seg ->
                    if (idx == targetIdx) "?" else seg
                }
                MathQuestion(
                    id = nextId("eng_digraphs_trigraphs"),
                    categoryId = "eng_digraphs_trigraphs",
                    level = 2,
                    relativeScale = adjScale,
                    prompt = "Listen! Which digraph completes the '?' sound in this word?",
                    englishVisual = EnglishVisual.PhonicsSoundButtons(
                        segments = maskedSegments,
                        highlightIndex = targetIdx,
                        clueText = item.clue,
                        barIndices = setOf(targetIdx)
                    ),
                    inputMode = InputMode.MULTIPLE_CHOICE,
                    correctAnswer = item.targetSound,
                    choices = uniqueChoices(item.targetSound, item.distractors, 4, rng),
                    explanation = "Two letters make one sound: '${item.targetSound}' in '${item.word}'.",
                    speechText = item.word,
                    autoSpeak = true,
                    actionCue = "Find MISSING sound"
                )
            }
        }
        3 -> {
            val pool = selectByPhonicsTier(trigraphWords, scale) { it.phonicsTier }
            val item = pick(pool, rng)
            missingLettersQuestion(
                categoryId = "eng_digraphs_trigraphs", level = 3, scale = phonicsScale(item.phonicsTier, 2, scale),
                word = item.word, missingChunk = item.targetSound, distractorChunks = item.distractors,
                clue = item.clue, sentence = "Listen for the 3-letter trigraph in ${item.word}.",
                explanation = "'${item.word}' uses the trigraph '${item.targetSound}' (3 letters, 1 sound).",
                autoSpeak = true, rng = rng
            )
        }
        4 -> {
            val pool = selectByPhonicsTier(splitDigraphWords, scale) { it.phonicsTier }
            val item = pick(pool, rng)
            val adjScale = phonicsScale(item.phonicsTier, 2, scale)
            if (rng.nextBoolean()) {
                val vowelIdx = (item.segments.size - 3).coerceAtLeast(0)
                val lastIdx = item.segments.lastIndex
                val maskedSegments = item.segments.mapIndexed { idx, seg ->
                    if (idx == vowelIdx || idx == lastIdx) "?" else seg
                }
                MathQuestion(
                    id = nextId("eng_digraphs_trigraphs"),
                    categoryId = "eng_digraphs_trigraphs",
                    level = 4,
                    relativeScale = adjScale,
                    prompt = "Listen! Which split digraph makes the long vowel sound in this word?",
                    englishVisual = EnglishVisual.PhonicsSoundButtons(
                        segments = maskedSegments,
                        isSplitDigraph = true,
                        highlightIndex = vowelIdx,
                        clueText = item.clue,
                        barIndices = setOf(vowelIdx, lastIdx)
                    ),
                    inputMode = InputMode.MULTIPLE_CHOICE,
                    correctAnswer = item.targetSound,
                    choices = uniqueChoices(item.targetSound, item.distractors, 4, rng),
                    explanation = "The magic 'e' stretches the vowel, making the split digraph '${item.targetSound}' in '${item.word}'.",
                    speechText = item.word,
                    autoSpeak = true,
                    actionCue = "Find SPLIT DIGRAPH"
                )
            } else {
                letterScrambleQuestion(
                    categoryId = "eng_digraphs_trigraphs", level = 4, scale = adjScale,
                    word = item.word, clue = item.clue,
                    sentence = "Spell the split-digraph word ${item.word}.",
                    explanation = "'${item.word}' uses the split digraph '${item.targetSound}'.",
                    autoSpeak = true, rng = rng
                )
            }
        }
        else -> {
            val pool = selectByPhonicsTier(altSpellingWords, scale) { it.phonicsTier }
            val item = pick(pool, rng)
            missingLettersQuestion(
                categoryId = "eng_digraphs_trigraphs", level = 5, scale = phonicsScale(item.phonicsTier, 3, scale),
                word = item.word, missingChunk = item.chunk, distractorChunks = item.distractors,
                clue = item.clue, sentence = "Listen carefully and choose the right spelling for ${item.word}.",
                explanation = "'${item.word}' is spelled with '${item.chunk}'.",
                autoSpeak = true, missingIndex = item.missingIndex, rng = rng
            )
        }
    }

    // 3. Syllables & Compound Words (Y1–Y2) — developmentally ordered easy -> harder
    private val syllableOneTwo = listOf(
        "cat" to 1, "dog" to 1, "sun" to 1, "hat" to 1, "bus" to 1, "book" to 1,
        "frog" to 1, "pond" to 1, "cloud" to 1, "train" to 1, "splash" to 1,
        "lily" to 2, "apple" to 2, "panda" to 2, "happy" to 2, "sunny" to 2, "puppy" to 2,
        "garden" to 2, "rabbit" to 2, "pencil" to 2, "rocket" to 2, "sunset" to 2,
        "monkey" to 2, "window" to 2, "basket" to 2, "dragon" to 2, "carpet" to 2
    )
    private val syllableThreeFour = listOf(
        "banana" to 3, "potato" to 3, "umbrella" to 3, "elephant" to 3, "dinosaur" to 3,
        "butterfly" to 3, "kangaroo" to 3, "October" to 3, "tomorrow" to 3, "wonderful" to 3,
        "watermelon" to 4, "alligator" to 4, "caterpillar" to 4, "helicopter" to 4,
        "cauliflower" to 4, "television" to 4
    )
    private val syllableChallenge = listOf(
        "watermelon" to 4, "alligator" to 4, "helicopter" to 4, "caterpillar" to 4,
        "hippopotamus" to 5, "university" to 5, "electricity" to 5, "imagination" to 5,
        "unbelievable" to 5, "refrigerator" to 5, "opportunity" to 5, "anniversary" to 5
    )

    private data class CompoundItem(
        val first: String,
        val second: String,
        val full: String,
        val clue: String,
        val wrongSeconds: List<String> // Guaranteed NOT to form another valid compound word with `first`
    )

    // Ordered from short high-frequency transparent compounds -> longer multi-syllable compounds
    private val compoundWords = listOf(
        CompoundItem("sun", "flower", "sunflower", "A tall yellow garden plant", listOf("brush", "shelf", "fish")),
        CompoundItem("foot", "ball", "football", "A round ball kicked on a pitch", listOf("fly", "cake", "berry")),
        CompoundItem("rain", "bow", "rainbow", "A colourful arch in the sky", listOf("cake", "shelf", "brush")),
        CompoundItem("cup", "cake", "cupcake", "A small frosted sweet treat", listOf("fish", "fly", "ground")),
        CompoundItem("snow", "man", "snowman", "A winter figure with a carrot nose", listOf("cake", "shelf", "bird")),
        CompoundItem("pop", "corn", "popcorn", "A crunchy cinema snack", listOf("shelf", "bird", "ground")),
        CompoundItem("bed", "room", "bedroom", "The cosy room where you sleep", listOf("fly", "bow", "berry")),
        CompoundItem("pan", "cake", "pancake", "A flat breakfast treat with syrup", listOf("fish", "bird", "brush")),
        CompoundItem("star", "fish", "starfish", "A five-armed sea creature", listOf("brush", "berry", "room")),
        CompoundItem("lady", "bird", "ladybird", "A tiny red beetle with black spots", listOf("shelf", "cake", "bow")),
        CompoundItem("book", "shelf", "bookshelf", "Holds rows of stories on a wall", listOf("fly", "berry", "bow")),
        CompoundItem("moon", "light", "moonlight", "The silvery glow at night", listOf("berry", "brush", "shelf")),
        CompoundItem("tooth", "brush", "toothbrush", "Keeps your teeth sparkling clean", listOf("flower", "bow", "bird")),
        CompoundItem("butter", "fly", "butterfly", "An insect with patterned wings", listOf("man", "shelf", "room")),
        CompoundItem("jelly", "fish", "jellyfish", "A wobbly glowing sea creature", listOf("room", "ground", "brush")),
        CompoundItem("play", "ground", "playground", "Where children run at breaktime", listOf("berry", "fish", "brush")),
        CompoundItem("black", "berry", "blackberry", "A dark purple hedgerow fruit", listOf("shelf", "cake", "ground")),
        CompoundItem("fire", "fighter", "firefighter", "A brave hero who puts out flames", listOf("berry", "cake", "fish"))
    )

    // Ordered from short concrete sentences -> slightly longer/inflected sentences
    private val compoundTapSentences = listOf(
        Triple("We built a huge snowman in the garden.", "snowman", "'snowman' is made from 'snow' + 'man'."),
        Triple("Sam kicked the football across the field.", "football", "'football' is made from 'foot' + 'ball'."),
        Triple("A bright rainbow arched over the hills.", "rainbow", "'rainbow' is a compound word made from 'rain' + 'bow'."),
        Triple("Maya planted a tall sunflower by the fence.", "sunflower", "'sunflower' is made from 'sun' + 'flower'."),
        Triple("A spotted ladybird landed on my sleeve.", "ladybird", "'ladybird' is made from 'lady' + 'bird'."),
        Triple("The silver moonlight shone on the lake.", "moonlight", "'moonlight' is made from 'moon' + 'light'."),
        Triple("Remember to pack your toothbrush for camp.", "toothbrush", "'toothbrush' is made from 'tooth' + 'brush'."),
        Triple("Dad arranged the novels on the bookshelf.", "bookshelf", "'bookshelf' is made from 'book' + 'shelf'."),
        Triple("An orange butterfly fluttered past the rose.", "butterfly", "'butterfly' is made from 'butter' + 'fly'."),
        Triple("We spotted a purple starfish in the rockpool.", "starfish", "'starfish' is made from 'star' + 'fish'."),
        Triple("Everyone shared warm popcorn during the film.", "popcorn", "'popcorn' is made from 'pop' + 'corn'."),
        Triple("Fresh pancakes smelled lovely at breakfast.", "pancakes", "'pancakes' comes from the compound word 'pan' + 'cake'.")
    )

    private fun buildWrongCompoundSplits(item: CompoundItem): List<String> {
        val full = item.full
        val correct = "${item.first} + ${item.second}"
        val splitIdx = item.first.length
        val candidates = linkedSetOf<String>()
        for (offset in listOf(-1, 1, -2, 2)) {
            val cut = splitIdx + offset
            if (cut in 2..(full.length - 2)) {
                val pair = "${full.substring(0, cut)} + ${full.substring(cut)}"
                if (pair != correct) candidates += pair
            }
        }
        candidates += "${item.first} + ${item.second}s"
        candidates += "${item.first}s + ${item.second}"
        return candidates.filter { it != correct }
    }

    fun generateSyllablesCompounds(level: Int, scale: Double, rng: Random): MathQuestion = when (level) {
        1 -> {
            val picked = pickPhased(syllableOneTwo, scale, rng)
            val (word, count) = picked.value
            MathQuestion(
                id = nextId("eng_syllables_compounds"),
                categoryId = "eng_syllables_compounds",
                level = 1,
                relativeScale = picked.scale,
                prompt = "Clap the beats! How many syllables are in this word?",
                englishVisual = EnglishVisual.SyllableBeatsDiagram(word = word),
                inputMode = InputMode.MULTIPLE_CHOICE,
                correctAnswer = count.toString(),
                choices = if (scale < 0.40) listOf("1", "2", "3") else listOf("1", "2", "3", "4"),
                explanation = "'$word' has $count syllable beat${if (count == 1) "" else "s"}!",
                speechText = word,
                autoSpeak = true,
                actionCue = "Count SYLLABLES"
            )
        }
        2 -> {
            val picked = pickPhased(syllableThreeFour, scale, rng)
            val (word, count) = picked.value
            MathQuestion(
                id = nextId("eng_syllables_compounds"),
                categoryId = "eng_syllables_compounds",
                level = 2,
                relativeScale = picked.scale,
                prompt = "How many syllable beats are in this longer word?",
                englishVisual = EnglishVisual.SyllableBeatsDiagram(word = word),
                inputMode = InputMode.MULTIPLE_CHOICE,
                correctAnswer = count.toString(),
                choices = listOf("2", "3", "4", "5"),
                explanation = "Clap it slowly: '$word' has $count syllables!",
                speechText = word,
                autoSpeak = true,
                actionCue = "Count SYLLABLES"
            )
        }
        3 -> {
            val picked = pickPhased(compoundWords, scale, rng)
            val item = picked.value
            MathQuestion(
                id = nextId("eng_syllables_compounds"),
                categoryId = "eng_syllables_compounds",
                level = 3,
                relativeScale = picked.scale,
                prompt = "Join two words to make a compound word!",
                englishVisual = EnglishVisual.WordPartsDiagram(
                    parts = listOf(item.first to "Word 1", "?" to "Word 2"),
                    resultPreview = item.clue
                ),
                inputMode = InputMode.MULTIPLE_CHOICE,
                correctAnswer = item.second,
                choices = uniqueChoices(item.second, item.wrongSeconds, 4, rng),
                explanation = "'${item.first}' + '${item.second}' joins together to make '${item.full}'!",
                actionCue = "JOIN compound word"
            )
        }
        4 -> {
            val picked = pickPhased(compoundWords, scale, rng)
            val item = picked.value
            val correct = "${item.first} + ${item.second}"
            val wrongPairs = buildWrongCompoundSplits(item)
            MathQuestion(
                id = nextId("eng_syllables_compounds"),
                categoryId = "eng_syllables_compounds",
                level = 4,
                relativeScale = picked.scale,
                prompt = "Which two root words make the compound word '${item.full}'?",
                englishVisual = EnglishVisual.HighlightQuoteCard(text = item.full, badgeLabel = "SPLIT compound word"),
                inputMode = InputMode.MULTIPLE_CHOICE,
                correctAnswer = correct,
                choices = uniqueChoices(correct, wrongPairs, 4, rng),
                explanation = "'${item.full}' is made from the two smaller words '${item.first}' and '${item.second}'.",
                speechText = item.full,
                actionCue = "SPLIT compound word"
            )
        }
        else -> {
            if (DifficultyPhasing.pickTier2(scale, rng) == 0) {
                val picked = pickPhased(compoundTapSentences, scale, rng)
                val (sentence, target, exp) = picked.value
                tapWordQuestion(
                    categoryId = "eng_syllables_compounds",
                    level = 5,
                    scale = DifficultyPhasing.calibratedScale(0.20 + picked.index.toDouble() / compoundTapSentences.size * 0.30, scale),
                    prompt = "Tap the COMPOUND WORD in this sentence!",
                    sentence = sentence,
                    targetWord = target,
                    explanation = exp,
                    actionCue = "Tap the COMPOUND WORD"
                )
            } else {
                val picked = pickPhased(syllableChallenge, scale, rng)
                val (word, count) = picked.value
                MathQuestion(
                    id = nextId("eng_syllables_compounds"),
                    categoryId = "eng_syllables_compounds",
                    level = 5,
                    relativeScale = DifficultyPhasing.calibratedScale(0.55 + picked.index.toDouble() / syllableChallenge.size * 0.42, scale),
                    prompt = "Challenge word! How many syllables are in '$word'?",
                    englishVisual = EnglishVisual.SyllableBeatsDiagram(word = word),
                    inputMode = InputMode.MULTIPLE_CHOICE,
                    correctAnswer = count.toString(),
                    choices = listOf("3", "4", "5", "6"),
                    explanation = "Clap carefully: '$word' has $count syllable beats!",
                    speechText = word,
                    autoSpeak = true,
                    actionCue = "Count SYLLABLES"
                )
            }
        }
    }

    // 4. KS1 Tricky & Common Exception Words (Official DfE Year 1 & Year 2 lists)
    private data class TrickyWord(
        val word: String,
        val missing: String,
        val wrongChunks: List<String>,
        val clue: String,
        val sentence: String,
        val missingIndex: Int? = null
    )

    // Ordered short high-frequency -> longer/more irregular tricky words
    private val y1HighFreq = listOf(
        TrickyWord("the", "th", listOf("f", "d", "sh"), "Points to a specific thing", "The pond sparkled in the sunshine."),
        TrickyWord("do", "o", listOf("oo", "u", "ew"), "Carry out an action", "What shall we do after lunch?"),
        TrickyWord("of", "f", listOf("v", "ff", "ve"), "Belonging to or made from", "A cup of warm cocoa tastes lovely."),
        TrickyWord("she", "e", listOf("ee", "ea", "y"), "Refers to a girl or woman", "She painted a cheerful rainbow."),
        TrickyWord("his", "s", listOf("z", "ss", "ce"), "Belonging to a boy or man", "Sam hung his scarf on the peg."),
        TrickyWord("has", "s", listOf("z", "ss", "ce"), "Owns or holds something", "That frog has bright golden eyes."),
        TrickyWord("was", "a", listOf("o", "u", "e"), "Past tense of 'is'", "It was a sunny morning."),
        TrickyWord("you", "ou", listOf("oo", "ew", "u"), "Talking directly to a friend", "Are you ready to hop?"),
        TrickyWord("are", "ar", listOf("or", "er", "ir"), "Used with 'we' or 'they'", "We are going to school."),
        TrickyWord("ask", "a", listOf("ar", "o", "u"), "Put a question to someone", "Ask your teacher if you need help.", missingIndex = 0),
        TrickyWord("one", "o", listOf("w", "u", "a"), "The number 1", "I have one bright green frog.", missingIndex = 0),
        TrickyWord("said", "ai", listOf("e", "ay", "ea"), "Past tense of 'say'", "Mum said dinner is ready."),
        TrickyWord("says", "ay", listOf("e", "ai", "ey"), "Speaks out loud", "The sign says keep left."),
        TrickyWord("come", "o", listOf("u", "a", "e"), "Move towards someone", "Please come inside now."),
        TrickyWord("some", "o", listOf("u", "a", "e"), "A few of something", "Would you like some grapes?"),
        TrickyWord("they", "ey", listOf("ay", "ai", "ee"), "More than one person", "They played in the park."),
        TrickyWord("here", "ere", listOf("ear", "air", "eer"), "In this very spot", "Put your coat right here."),
        TrickyWord("were", "ere", listOf("ur", "ir", "ear"), "Past tense of 'are'", "We were excited for playtime."),
        TrickyWord("your", "our", listOf("or", "ore", "ur"), "Belonging to you", "Don't forget your reading book."),
        TrickyWord("there", "ere", listOf("air", "ear", "are"), "Over in that place", "Look over there by the tree.")
    )

    private val y1Exceptions = listOf(
        TrickyWord("by", "y", listOf("i", "ie", "igh"), "Next to or beside", "Sit by the cosy fire."),
        TrickyWord("my", "y", listOf("i", "ie", "igh"), "Belonging to me", "That is my favourite storybook."),
        TrickyWord("our", "ou", listOf("ow", "aw", "oo"), "Belonging to us", "Our class grew tall sunflowers."),
        TrickyWord("put", "u", listOf("oo", "o", "ou"), "Place something down", "Put your boots by the mat."),
        TrickyWord("full", "u", listOf("oo", "o", "ou"), "Holding as much as possible", "The jug is full of cold water."),
        TrickyWord("pull", "u", listOf("oo", "o", "ou"), "Tug something towards you", "Pull the red ribbon carefully."),
        TrickyWord("push", "u", listOf("oo", "o", "ou"), "Opposite of pull", "Push the swing gently."),
        TrickyWord("love", "o", listOf("u", "a", "e"), "Care deeply for someone", "I love reading storybooks."),
        TrickyWord("today", "to", listOf("tu", "too", "ta"), "This very day", "Today is sports day at school."),
        TrickyWord("house", "ou", listOf("ow", "oo", "aw"), "A building people live in", "Our house has a green door."),
        TrickyWord("once", "ce", listOf("se", "s", "ss"), "Just one single time", "Once upon a time, a frog leaped."),
        TrickyWord("where", "wh", listOf("w", "h", "th"), "Question word for a place", "Where did my shoe go?"),
        TrickyWord("school", "ch", listOf("k", "ck", "sh"), "Where we learn every day", "We walk to school together."),
        TrickyWord("friend", "ie", listOf("ei", "ee", "ea"), "Someone you love playing with", "Sam is my best friend.")
    )

    private val y2CoreExceptions = listOf(
        TrickyWord("find", "i", listOf("igh", "ie", "y"), "Discover something lost", "Help me find my green pencil."),
        TrickyWord("kind", "i", listOf("igh", "ie", "y"), "Friendly and caring", "It is kind to share your toys."),
        TrickyWord("wild", "i", listOf("igh", "ie", "y"), "Living free in nature", "Wild poppies grew beside the footpath."),
        TrickyWord("door", "oo", listOf("or", "aw", "oa"), "Opens to let you into a room", "Please shut the classroom door gently."),
        TrickyWord("floor", "oo", listOf("or", "aw", "oa"), "The surface you walk on indoors", "Sit criss-cross on the carpet floor."),
        TrickyWord("poor", "oo", listOf("or", "aw", "oa"), "Having very little money or unlucky", "The poor hedgehog lost its cosy nest."),
        TrickyWord("most", "o", listOf("oa", "ow", "oe"), "Nearly all of something", "Most pupils brought their wellies."),
        TrickyWord("both", "o", listOf("oa", "ow", "oe"), "The two of them together", "Both twins wore matching blue coats."),
        TrickyWord("only", "o", listOf("oa", "ow", "oe"), "Just one and no more", "There is only one biscuit left!", missingIndex = 0),
        TrickyWord("grass", "ss", listOf("s", "ce", "se"), "Green blades covering a lawn", "Dew sparkled on the morning grass."),
        TrickyWord("plant", "a", listOf("ar", "o", "u"), "A living flower, bush, or tree", "Water the classroom plant every Friday."),
        TrickyWord("after", "a", listOf("ar", "o", "u"), "Following later in time", "We read stories after lunch.", missingIndex = 0),
        TrickyWord("water", "a", listOf("o", "aw", "or"), "Clear drink from the tap", "Frogs love splashing in cool water."),
        TrickyWord("again", "ai", listOf("e", "ay", "ea"), "One more time", "Let's play that game again!"),
        TrickyWord("great", "ea", listOf("ay", "ai", "ee"), "Wonderful or very big", "We had a great afternoon at the park."),
        TrickyWord("break", "ea", listOf("ay", "ai", "ee"), "A short rest or to snap", "Playtime is our morning break."),
        TrickyWord("every", "er", listOf("r", "ar", "ir"), "Each and every one", "Every frog hopped onto a lily pad."),
        TrickyWord("father", "a", listOf("ar", "o", "u"), "A dad", "My father baked warm cheese scones."),
        TrickyWord("behind", "i", listOf("igh", "ie", "y"), "At the back of something", "The cat hid behind the sofa."),
        TrickyWord("would", "oul", listOf("oo", "ow", "ul"), "Polite word: 'I ___ like...'", "Would you like a biscuit?"),
        TrickyWord("could", "oul", listOf("oo", "ow", "ul"), "Past tense of 'can'", "We could see the rainbow clearly."),
        TrickyWord("should", "oul", listOf("oo", "ow", "ul"), "What is best to do", "You should brush your teeth."),
        TrickyWord("people", "eo", listOf("ee", "ea", "ie"), "Men, women, and children", "Lots of people visited the zoo."),
        TrickyWord("because", "au", listOf("o", "aw", "ou"), "Gives a reason why", "We took umbrellas because it rained."),
        TrickyWord("children", "dr", listOf("jr", "tr", "ch"), "Young boys and girls", "The children sang in assembly.")
    )

    private val y2TrickyExceptions = listOf(
        TrickyWord("who", "wh", listOf("h", "w", "ho"), "Question word for a person", "Who left their green jumper in the hall?"),
        TrickyWord("eye", "ye", listOf("igh", "ie", "i"), "Organ you use to see", "A robin kept a sharp eye on the worm."),
        TrickyWord("any", "a", listOf("e", "ai", "ea"), "One or some at all", "Are there any strawberries left?", missingIndex = 0),
        TrickyWord("many", "a", listOf("e", "ai", "ea"), "A large number of things", "Many birds nest in the tall hedgerow."),
        TrickyWord("even", "e", listOf("ee", "ea", "ie"), "Level, or used for emphasis", "Even the smallest frog cleared the log.", missingIndex = 0),
        TrickyWord("half", "lf", listOf("f", "ff", "rf"), "One of two equal parts", "Cut the orange in half."),
        TrickyWord("hour", "ho", listOf("o", "ow", "ou"), "Sixty minutes of time", "The train journey took one hour."),
        TrickyWord("move", "o", listOf("oo", "u", "ou"), "Change position or place", "Watch the bright frog move swiftly!"),
        TrickyWord("sure", "s", listOf("sh", "ch", "ss"), "Completely certain", "Are you sure you packed your PE kit?", missingIndex = 0),
        TrickyWord("busy", "u", listOf("i", "e", "o"), "Having lots to do", "Bees are very busy in summer."),
        TrickyWord("prove", "o", listOf("oo", "u", "ou"), "Show that something is true", "Can you prove your answer is right?"),
        TrickyWord("climb", "mb", listOf("m", "mp", "mn"), "Go up a ladder or tree", "Squirrels climb high into oak trees."),
        TrickyWord("sugar", "s", listOf("sh", "ch", "ss"), "Sweet white grains for baking", "Add a spoonful of sugar to the cake.", missingIndex = 0),
        TrickyWord("whole", "wh", listOf("h", "w", "ho"), "All of something, not a part", "We ate the whole apple pie."),
        TrickyWord("money", "ey", listOf("y", "ee", "ay"), "Coins and notes in a purse", "Save your pocket money carefully."),
        TrickyWord("steak", "ea", listOf("ay", "ai", "ee"), "A slice of meat or fish", "Dad grilled a tasty salmon steak."),
        TrickyWord("pretty", "e", listOf("i", "ee", "ea"), "Nice and pleasant to see", "Daisies look pretty in the grass."),
        TrickyWord("parents", "ar", listOf("air", "ear", "er"), "Mum and Dad", "Parents came to watch the school play."),
        TrickyWord("improve", "o", listOf("oo", "u", "ou"), "Make something even better", "Practice helps you improve every day."),
        TrickyWord("clothes", "th", listOf("s", "z", "d"), "What you wear each day", "Pack warm clothes for the trip."),
        TrickyWord("everybody", "er", listOf("r", "ar", "ir"), "Every single person", "Everybody cheered at the finish line."),
        TrickyWord("Christmas", "Ch", listOf("K", "C", "Sh"), "A winter festival in December", "We sang festive carols at Christmas.", missingIndex = 0),
        TrickyWord("beautiful", "eau", listOf("eu", "ew", "oo"), "Very lovely to look at", "What a beautiful sunset over the pond!")
    )

    fun generateCommonExceptions(level: Int, scale: Double, rng: Random): MathQuestion {
        val pool = when (level) {
            1 -> y1HighFreq
            2 -> y1Exceptions
            3 -> y2CoreExceptions
            4 -> y2TrickyExceptions
            else -> y1Exceptions + y2CoreExceptions + y2TrickyExceptions
        }
        val picked = pickPhased(pool, scale, rng)
        val item = picked.value
        val modeTier = DifficultyPhasing.pickTier3(scale, rng)
        return when {
            level == 5 && modeTier == 2 && item.word.length <= 8 -> audioSpellingQuestion(
                categoryId = "eng_common_exceptions", level = level, scale = picked.scale,
                word = item.word, clue = item.clue, sentence = item.sentence,
                explanation = "Common exception word: '${item.word}' (${item.clue}).",
                extraTiles = 2, rng = rng
            )
            modeTier >= 1 && item.word.length in 3..7 -> letterScrambleQuestion(
                categoryId = "eng_common_exceptions", level = level, scale = picked.scale,
                word = item.word, clue = item.clue, sentence = item.sentence,
                explanation = "Well spotted! It is spelled '${item.word}'.",
                autoSpeak = true, rng = rng
            )
            else -> missingLettersQuestion(
                categoryId = "eng_common_exceptions", level = level, scale = picked.scale,
                word = item.word, missingChunk = item.missing, distractorChunks = item.wrongChunks,
                clue = item.clue, sentence = item.sentence,
                explanation = "Tricky word rule: '${item.word}' is spelled with '${item.missing}'.",
                autoSpeak = true, missingIndex = item.missingIndex, rng = rng
            )
        }
    }

    // 5. Alphabetical Order & Dictionary Skills (EYFS–Y3, progressive from early A–F letters & dynamic sorting)
    private val firstLetterWordBank = listOf(
        "acorn", "apple", "ant", "badge", "ball", "bear", "berry", "cake", "camel", "cat",
        "cloud", "cup", "daisy", "dog", "duck", "egg", "fox", "frog", "goat", "hat",
        "igloo", "jam", "kite", "leaf", "mango", "melon", "nest", "otter", "owl", "pear",
        "plum", "pond", "quilt", "river", "robin", "snail", "sun", "tiger", "umbrella",
        "violin", "whale", "wolf", "yak", "zebra"
    )

    // Strictly same 1st letter, distinct 2nd letters
    private val secondLetterGroups = listOf(
        listOf("bad", "bed", "bin", "box", "bug"),
        listOf("cat", "cent", "city", "coat", "cup"),
        listOf("dad", "desk", "dig", "dog", "duck"),
        listOf("fan", "fern", "fin", "fox", "fun"),
        listOf("gap", "gem", "gift", "goat", "gum"),
        listOf("hat", "hen", "hill", "hop", "hut"),
        listOf("jam", "jet", "jig", "jog", "jug"),
        listOf("lamp", "leaf", "lily", "log", "lunch"),
        listOf("man", "men", "milk", "mop", "mud"),
        listOf("pan", "pen", "pig", "pot", "pup"),
        listOf("rain", "red", "ring", "rock", "rug"),
        listOf("sand", "seed", "ship", "sock", "sun"),
        listOf("tap", "tent", "tin", "top", "tub")
    )

    // Strictly same 1st AND 2nd letters, distinct 3rd letters
    private val thirdLetterGroups = listOf(
        listOf("band", "bank", "barn", "bath"),
        listOf("bear", "beef", "bell", "best"),
        listOf("cake", "calm", "camp", "card"),
        listOf("clap", "clip", "clot", "club"),
        listOf("crab", "crew", "crib", "crop"),
        listOf("drag", "draw", "drip", "drop", "drum"),
        listOf("flag", "flew", "flip", "flop"),
        listOf("grab", "grey", "grin", "grow"),
        listOf("hand", "harp", "hash", "hawk"),
        listOf("plan", "play", "plod", "plum"),
        listOf("sand", "sank", "sash", "save"),
        listOf("ship", "shop", "shun", "shut"),
        listOf("star", "stem", "stir", "stop"),
        listOf("trap", "tree", "trim", "trot")
    ).filter { it.size >= 4 }

    private data class GuideWordItem(
        val guideStart: String,
        val guideEnd: String,
        val answer: String,
        val distractors: List<String>
    )

    // Ordered from wide 1st/2nd-letter spans -> tight 2nd/3rd-letter spans
    private val dictionaryGuides = listOf(
        GuideWordItem("island", "jacket", "ivy", listOf("igloo", "jelly", "jungle")),
        GuideWordItem("noodle", "otter", "oak", listOf("needle", "owl", "panda")),
        GuideWordItem("acorn", "apple", "ant", listOf("abacus", "apron", "badge")),
        GuideWordItem("garden", "goat", "giant", listOf("frog", "goose", "grape")),
        GuideWordItem("forest", "frog", "fox", listOf("feather", "garden", "flower")),
        GuideWordItem("magnet", "melon", "map", listOf("magic", "mirror", "mouse")),
        GuideWordItem("planet", "pond", "plum", listOf("pencil", "prince", "puppy")),
        GuideWordItem("dragon", "duck", "dream", listOf("daisy", "eagle", "dance")),
        GuideWordItem("table", "tiger", "teapot", listOf("syrup", "toast", "train")),
        GuideWordItem("rabbit", "river", "rainbow", listOf("quilt", "robin", "rocket")),
        GuideWordItem("kettle", "koala", "kite", listOf("kayak", "ladder", "lemon")),
        GuideWordItem("hammer", "honey", "hedgehog", listOf("habit", "horse", "house")),
        GuideWordItem("baker", "berry", "bench", listOf("bagel", "bicycle", "boat")),
        GuideWordItem("ladder", "lemon", "lantern", listOf("label", "leopard", "lizard")),
        GuideWordItem("sandal", "shell", "scarf", listOf("salad", "ship", "snake")),
        GuideWordItem("candle", "chest", "carrot", listOf("camel", "cloud", "crown")),
        GuideWordItem("castle", "cloud", "cheek", listOf("camel", "crown", "daisy")),
        GuideWordItem("bridge", "butter", "brush", listOf("apple", "castle", "banana"))
    )

    private fun pickDistinctFirstLetterWords(count: Int, rng: Random): List<String> {
        val byFirst = firstLetterWordBank.groupBy { it.first() }
        val chosenLetters = byFirst.keys.shuffled(rng).take(count)
        return chosenLetters.map { letter ->
            val options = byFirst.getValue(letter)
            options[rng.nextInt(options.size)]
        }.sorted()
    }

    fun generateAlphabetOrder(level: Int, scale: Double, rng: Random): MathQuestion = when (level) {
        1 -> {
            val letters = "abcdefghijklmnopqrstuvwxyz"
            val (idx, askAfter, adjustedScale) = when {
                scale < 0.38 -> {
                    val i = rng.nextInt(0, 6) // A..F -> B..G
                    Triple(i, true, (0.16 + i * 0.03).coerceIn(0.15, 0.36))
                }
                scale < 0.65 -> {
                    val i = rng.nextInt(0, 13) // A..M
                    val after = i == 0 || rng.nextDouble() < 0.72
                    Triple(i, after, (0.40 + (i / 12.0) * 0.22 + if (after) 0.0 else 0.06).coerceIn(0.38, 0.68))
                }
                scale < 0.85 -> {
                    val i = rng.nextInt(1, 20) // B..T
                    val after = rng.nextBoolean()
                    Triple(i, after, (0.64 + (i / 20.0) * 0.18 + if (after) 0.0 else 0.05).coerceIn(0.62, 0.86))
                }
                else -> {
                    val i = rng.nextInt(1, 25) // B..Y
                    val after = rng.nextBoolean()
                    Triple(i, after, (0.78 + (i / 24.0) * 0.16).coerceIn(0.76, 0.96))
                }
            }
            val anchor = letters[idx].uppercase()
            val answer = if (askAfter) letters[idx + 1].uppercase() else letters[idx - 1].uppercase()
            val nearbyIndices = listOf(idx - 3, idx - 2, idx - 1, idx + 1, idx + 2, idx + 3, idx + 4)
                .filter { it in 0..25 && it != idx }
                .map { letters[it].uppercase() }
                .filter { it != answer }
                .distinct()
            val seqPreview = ((idx - 1).coerceAtLeast(0)..(idx + 1).coerceAtMost(25))
                .joinToString(", ") { letters[it].uppercase() }
            val alphabetCue = if (askAfter) "Letter AFTER" else "Letter BEFORE"
            MathQuestion(
                id = nextId("eng_alphabet_order"),
                categoryId = "eng_alphabet_order",
                level = 1,
                relativeScale = adjustedScale,
                prompt = if (askAfter) "Which letter comes right AFTER '$anchor'?" else "Which letter comes right BEFORE '$anchor'?",
                englishVisual = EnglishVisual.HighlightQuoteCard(
                    text = if (askAfter) "$anchor  →  ?" else "?  →  $anchor",
                    badgeLabel = alphabetCue
                ),
                inputMode = InputMode.MULTIPLE_CHOICE,
                correctAnswer = answer,
                choices = uniqueChoices(answer, nearbyIndices, 4, rng),
                explanation = "In the alphabet: $seqPreview.",
                actionCue = alphabetCue
            )
        }
        2 -> {
            val (count, adjScale) = when {
                scale < 0.38 -> 2 to 0.24
                scale < 0.74 -> 3 to 0.56
                else -> 4 to 0.86
            }
            val words = pickDistinctFirstLetterWords(count, rng)
            sentenceBuilderQuestion(
                categoryId = "eng_alphabet_order", level = 2, scale = adjScale,
                prompt = "Tap the ${words.size} words in A to Z alphabetical order!",
                orderedTokens = words,
                joinWithArrow = true,
                explanation = "Check the first letters: ${words.joinToString(" → ")}.",
                badgeHint = "Compare the 1st letter of each word",
                rng = rng
            )
        }
        3 -> {
            val (count, adjScale) = when {
                scale < 0.38 -> 2 to 0.26
                scale < 0.74 -> 3 to 0.58
                else -> 4 to 0.86
            }
            val group = pick(secondLetterGroups, rng)
            val words = group.shuffled(rng).take(count).sorted()
            sentenceBuilderQuestion(
                categoryId = "eng_alphabet_order", level = 3, scale = adjScale,
                prompt = "Same first letter! Tap these ${words.size} words in alphabetical order.",
                orderedTokens = words,
                joinWithArrow = true,
                explanation = "Look at the 2nd letter: ${words.joinToString(" → ")}.",
                badgeHint = "Compare the 2nd letter of each word",
                rng = rng
            )
        }
        4 -> {
            val (count, adjScale) = when {
                scale < 0.38 -> 2 to 0.28
                scale < 0.74 -> 3 to 0.60
                else -> 4 to 0.88
            }
            val group = pick(thirdLetterGroups, rng)
            val words = group.shuffled(rng).take(count).sorted()
            sentenceBuilderQuestion(
                categoryId = "eng_alphabet_order", level = 4, scale = adjScale,
                prompt = "Same first two letters! Put these ${words.size} words in alphabetical order.",
                orderedTokens = words,
                joinWithArrow = true,
                explanation = "Look at the 3rd letter: ${words.joinToString(" → ")}.",
                badgeHint = "Compare the 3rd letter of each word",
                rng = rng
            )
        }
        else -> {
            val picked = pickPhased(dictionaryGuides, scale, rng)
            val g = picked.value
            MathQuestion(
                id = nextId("eng_alphabet_order"),
                categoryId = "eng_alphabet_order",
                level = 5,
                relativeScale = picked.scale,
                prompt = "Which word belongs on this dictionary page?",
                englishVisual = EnglishVisual.HighlightQuoteCard(
                    text = "${g.guideStart}  —  ${g.guideEnd}",
                    badgeLabel = "Find word BETWEEN"
                ),
                inputMode = InputMode.MULTIPLE_CHOICE,
                correctAnswer = g.answer,
                choices = uniqueChoices(g.answer, g.distractors, 4, rng),
                explanation = "'${g.answer}' comes alphabetically between '${g.guideStart}' and '${g.guideEnd}'.",
                actionCue = "Find word BETWEEN"
            )
        }
    }
}
