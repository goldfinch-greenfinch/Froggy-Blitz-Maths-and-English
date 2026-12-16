package com.example.domain.generator.english

import com.example.domain.generator.english.EnglishGenHelpers.clozeMcqQuestion
import com.example.domain.generator.english.EnglishGenHelpers.nextId
import com.example.domain.generator.english.EnglishGenHelpers.pick
import com.example.domain.generator.english.EnglishGenHelpers.tapWordQuestion
import com.example.domain.generator.english.EnglishGenHelpers.uniqueChoices
import com.example.domain.model.EnglishVisual
import com.example.domain.model.InputMode
import com.example.domain.model.MathQuestion
import kotlin.random.Random

/**
 * Strand 3: Word Classes & Vocabulary (Categories 13–19, DfE Appendix 2, Years 1–6).
 */
object EnglishVocabularyGenerators {

    // 13. Nouns, Verbs & Adjectives (Y1–Y2+)
    private val nounSentencesEasy = listOf(
        Triple("A frog hops.", "frog", "'frog' is a noun — a naming word for an animal."),
        Triple("The dog barks.", "dog", "'dog' is a noun — a naming word for an animal."),
        Triple("The sun shines.", "sun", "'sun' is a noun — a naming word for a thing."),
        Triple("My cat sleeps.", "cat", "'cat' is a noun — a naming word for an animal."),
        Triple("A red bus.", "bus", "'bus' is a noun — a naming word for a thing.")
    )
    private val nounSentences = listOf(
        Triple("The green frog leaped quickly.", "frog", "'frog' is a noun — a naming word for an animal."),
        Triple("A bright red bus stopped.", "bus", "'bus' is a noun — a naming word for a thing."),
        Triple("My happy puppy ran fast.", "puppy", "'puppy' is a noun — a naming word for an animal."),
        Triple("Cold rain fell gently.", "rain", "'rain' is a noun — a naming word for a thing."),
        Triple("The tall castle stood high.", "castle", "'castle' is a noun — a naming word for a place/building."),
        Triple("Fresh bread smelled lovely.", "bread", "'bread' is a noun — a naming word for a food.")
    )
    private val verbSentencesEasy = listOf(
        Triple("Frogs hop.", "hop", "'hop' is a verb — a doing word!"),
        Triple("Dogs bark.", "bark", "'bark' is a verb — an action word!"),
        Triple("The cat ran.", "ran", "'ran' is a verb — a doing word!"),
        Triple("Birds sing.", "sing", "'sing' is a verb — an action word!"),
        Triple("Fish swim.", "swim", "'swim' is a verb — a doing word!")
    )
    private val verbSentences = listOf(
        Triple("The speckled frog jumped high.", "jumped", "'jumped' is a verb — an action/doing word!"),
        Triple("Two robins sang sweetly.", "sang", "'sang' is a verb — an action word."),
        Triple("Little Ava painted a rainbow.", "painted", "'painted' is a verb — it tells what Ava did."),
        Triple("The silver stream sparkled brightly.", "sparkled", "'sparkled' is a verb — an action word."),
        Triple("Hungry squirrels gathered acorns.", "gathered", "'gathered' is a verb — a doing word."),
        Triple("The old clock ticked slowly.", "ticked", "'ticked' is a verb — an action word.")
    )
    private val adjSentencesEasy = listOf(
        Triple("A big dog.", "big", "'big' is an adjective — it describes the dog."),
        Triple("The red bus.", "red", "'red' is an adjective — it describes the bus."),
        Triple("A green frog.", "green", "'green' is an adjective — it describes the frog."),
        Triple("Hot soup.", "Hot", "'Hot' is an adjective — it describes the soup."),
        Triple("Soft snow.", "Soft", "'Soft' is an adjective — it describes the snow.")
    )
    private val adjSentences = listOf(
        Triple("The spotted frog sat calmly.", "spotted", "'spotted' is an adjective — it describes the noun 'frog'."),
        Triple("We drank warm cocoa.", "warm", "'warm' is an adjective — it describes the cocoa."),
        Triple("A fluffy rabbit hopped past.", "fluffy", "'fluffy' is an adjective — it describes the rabbit."),
        Triple("She wore shiny boots.", "shiny", "'shiny' is an adjective — it describes the boots."),
        Triple("An enormous whale surfaced.", "enormous", "'enormous' is an adjective — it describes the whale."),
        Triple("The crispy apple crunched.", "crispy", "'crispy' is an adjective — it describes the apple.")
    )
    private val properNounItems = listOf(
        Triple("Last Friday we visited London.", "London", "Proper nouns name specific people, places, or days (like London or Friday)."),
        Triple("My cousin Priya loves reading.", "Priya", "'Priya' is a proper noun — a specific person's name."),
        Triple("The River Thames flows swiftly.", "Thames", "'Thames' is a proper noun — the name of a specific river."),
        Triple("We go camping in Wales.", "Wales", "'Wales' is a proper noun — a specific country name."),
        Triple("Our hamster Barnaby eats carrots.", "Barnaby", "'Barnaby' is a proper noun — a pet's specific name.")
    )
    private val nounOrVerbContext = listOf(
        Triple("Let's race to the big oak tree!", "race", "Verb"),
        Triple("Maya won the egg-and-spoon race.", "race", "Noun"),
        Triple("Please water the thirsty tulips.", "water", "Verb"),
        Triple("The cold pond water shimmered.", "water", "Noun"),
        Triple("We will camp beside the river.", "camp", "Verb"),
        Triple("Our muddy camp was cosy.", "camp", "Noun"),
        Triple("Always brush your teeth cleanly.", "brush", "Verb"),
        Triple("Hand me the wide paint brush.", "brush", "Noun")
    )

    fun generateNounsVerbsAdj(level: Int, scale: Double, rng: Random): MathQuestion = when (level) {
        1 -> {
            val (s, target, exp) = pick(if (scale < 0.45) nounSentencesEasy else nounSentences, rng)
            tapWordQuestion("eng_nouns_verbs_adj", 1, scale, "Tap the NOUN (naming word) in this sentence!", s, target, exp)
        }
        2 -> {
            val (s, target, exp) = pick(if (scale < 0.45) verbSentencesEasy else verbSentences, rng)
            tapWordQuestion("eng_nouns_verbs_adj", 2, scale, "Tap the VERB (doing word) in this sentence!", s, target, exp)
        }
        3 -> {
            val (s, target, exp) = pick(if (scale < 0.45) adjSentencesEasy else adjSentences, rng)
            tapWordQuestion("eng_nouns_verbs_adj", 3, scale, "Tap the ADJECTIVE (describing word)!", s, target, exp)
        }
        4 -> {
            val (s, target, exp) = pick(properNounItems, rng)
            tapWordQuestion("eng_nouns_verbs_adj", 4, scale, "Tap the PROPER NOUN (specific name with a capital)!", s, target, exp)
        }
        else -> {
            val (s, word, wordClass) = pick(nounOrVerbContext, rng)
            MathQuestion(
                id = nextId("eng_nouns_verbs_adj"),
                categoryId = "eng_nouns_verbs_adj",
                level = 5,
                relativeScale = scale,
                prompt = "In this sentence, how is '$word' used?",
                englishVisual = EnglishVisual.HighlightQuoteCard(text = s, highlightedSubstring = word, badgeLabel = "Word in Context"),
                inputMode = InputMode.MULTIPLE_CHOICE,
                correctAnswer = wordClass,
                choices = listOf("Noun", "Verb", "Adjective", "Adverb"),
                explanation = if (wordClass == "Verb") "Here, '$word' is an action being done, so it is a Verb!" else "Here, '$word' names a thing, so it is a Noun!"
            )
        }
    }

    // 14. Adverbs & Prepositions (Y2–Y4)
    private val lyAdverbs = listOf(
        Triple("The fox crept quietly through the hedge.", "quietly", "'quietly' is an adverb — it tells us HOW the fox crept."),
        Triple("Poppy smiled cheerfully at her friend.", "cheerfully", "'cheerfully' is an adverb describing how she smiled."),
        Triple("The train slowed smoothly at the station.", "smoothly", "'smoothly' is an adverb describing how it slowed."),
        Triple("Rain tapped gently on the window.", "gently", "'gently' is an adverb of manner."),
        Triple("The knight fought bravely in the tale.", "bravely", "'bravely' is an adverb telling us how the knight fought.")
    )
    private val timePlaceAdverbs = listOf(
        Triple("We visited the seaside yesterday.", "yesterday", "'yesterday' is an adverb of time (tells us WHEN)."),
        Triple("The children played happily outside.", "outside", "'outside' is an adverb of place (tells us WHERE)."),
        Triple("Grandma always bakes scones on Sunday.", "always", "'always' is an adverb of frequency (HOW OFTEN)."),
        Triple("Our bus will arrive soon.", "soon", "'soon' is an adverb of time."),
        Triple("The balloon floated upwards.", "upwards", "'upwards' is an adverb of direction/place.")
    )
    private val prepPlace = listOf(
        Triple("The sleepy cat hid under the sofa.", "under", "'under' is a preposition showing position."),
        Triple("A squirrel ran across the lawn.", "across", "'across' is a preposition of movement/place."),
        Triple("The bench stands between two oaks.", "between", "'between' is a preposition of place."),
        Triple("We walked beside the canal.", "beside", "'beside' is a preposition of place."),
        Triple("The kite soared above the rooftops.", "above", "'above' is a preposition of place.")
    )
    private val prepTimeCause = listOf(
        Triple("Wash your hands", "dinner is served.", "before" to listOf("under", "between", "beside")),
        Triple("Everyone stayed quiet", "the assembly.", "during" to listOf("above", "underneath", "behind")),
        Triple("The match was cancelled", "the heavy snow.", "because of" to listOf("above", "inside", "between")),
        Triple("We read a chapter", "bedtime.", "before" to listOf("inside", "under", "across")),
        Triple("The bridge closed", "high winds.", "due to" to listOf("under", "behind", "beside"))
    )
    private val frontedAdverbials = listOf(
        Triple("Without a sound, the owl swooped down.", "Without a sound", "Manner (how)"),
        Triple("Before sunrise, the baker lit the ovens.", "Before sunrise", "Time (when)"),
        Triple("Deep inside the cave, crystals glittered.", "Deep inside the cave", "Place (where)"),
        Triple("Every Saturday morning, we visit the market.", "Every Saturday morning", "Frequency (how often)"),
        Triple("As quick as a flash, the frog snapped a fly.", "As quick as a flash", "Manner (how)")
    )

    fun generateAdverbsPrepositions(level: Int, scale: Double, rng: Random): MathQuestion = when (level) {
        1 -> {
            val (s, target, exp) = pick(lyAdverbs, rng)
            tapWordQuestion("eng_adverbs_prepositions", 1, scale, "Tap the ADVERB telling us HOW the action happened!", s, target, exp)
        }
        2 -> {
            val (s, target, exp) = pick(timePlaceAdverbs, rng)
            tapWordQuestion("eng_adverbs_prepositions", 2, scale, "Tap the ADVERB of time, place, or frequency!", s, target, exp)
        }
        3 -> {
            val (s, target, exp) = pick(prepPlace, rng)
            tapWordQuestion("eng_adverbs_prepositions", 3, scale, "Tap the PREPOSITION showing where something is!", s, target, exp)
        }
        4 -> {
            val (before, after, ansPair) = pick(prepTimeCause, rng)
            val (ans, dist) = ansPair
            clozeMcqQuestion(
                "eng_adverbs_prepositions", 4, scale,
                "Choose the preposition of time or cause!",
                before, after, ans, dist,
                "'$ans' links the noun phrase to show time or cause.",
                "$before $ans $after", rng
            )
        }
        else -> {
            val (s, fronted, kind) = pick(frontedAdverbials, rng)
            MathQuestion(
                id = nextId("eng_adverbs_prepositions"),
                categoryId = "eng_adverbs_prepositions",
                level = 5,
                relativeScale = scale,
                prompt = "What type of fronted adverbial starts this sentence?",
                englishVisual = EnglishVisual.HighlightQuoteCard(text = s, highlightedSubstring = fronted, badgeLabel = "Fronted Adverbial"),
                inputMode = InputMode.MULTIPLE_CHOICE,
                correctAnswer = kind,
                choices = listOf("Manner (how)", "Time (when)", "Place (where)", "Frequency (how often)"),
                explanation = "'$fronted' is a fronted adverbial of $kind."
            )
        }
    }

    // 15. Pronouns & Determiners (Y3–Y5)
    private val personalPronouns = listOf(
        Triple("Mia dropped her scarf, so", "picked it up.", "she" to listOf("he", "they", "it")),
        Triple("Tom and Leo raced until", "reached the gate.", "they" to listOf("he", "she", "it")),
        Triple("The puppy wagged its tail when", "saw dinner.", "it" to listOf("they", "we", "she")),
        Triple("Dad invited", "all to play rounders.", "us" to listOf("we", "they", "he"))
    )
    private val aVsAnItems = listOf(
        Triple("umbrella", "an", "Use 'an' before a vowel sound: an umbrella."),
        Triple("elephant", "an", "Use 'an' before a vowel sound: an elephant."),
        Triple("octopus", "an", "Use 'an' before a vowel sound: an octopus."),
        Triple("hour", "an", "Silent 'h'! 'hour' begins with a vowel sound, so use 'an'."),
        Triple("honest friend", "an", "Silent 'h'! 'honest' starts with an 'o' sound, so use 'an'."),
        Triple("unicorn", "a", "Tricky! 'unicorn' starts with a 'yoo' consonant sound, so use 'a'!"),
        Triple("university", "a", "'university' begins with a 'yoo' consonant sound, so use 'a'!"),
        Triple("bicycle", "a", "'bicycle' starts with a consonant sound, so use 'a'.")
    )
    private val possessiveItems = listOf(
        Triple("That blue rucksack belongs to me — it is", ".", "mine" to listOf("my", "me", "I")),
        Triple("These football boots belong to us — they are", ".", "ours" to listOf("our", "us", "we")),
        Triple("This drawing belongs to Chloe — it is", ".", "hers" to listOf("her", "she", "his")),
        Triple("The treehouse belongs to the twins — it is", ".", "theirs" to listOf("their", "they", "them"))
    )
    private val determinerSentences = listOf(
        Triple("Several eager ducks paddled past.", "Several", "'Several' is a quantifying determiner telling how many ducks."),
        Triple("Those colourful kites soared high.", "Those", "'Those' is a demonstrative determiner specifying which kites."),
        Triple("Every pupil wore a warm jumper.", "Every", "'Every' is a determiner introducing the noun 'pupil'."),
        Triple("Three tiny tadpoles swam nearby.", "Three", "Numbers before nouns ('Three') act as determiners!"),
        Triple("This ancient map shows buried gold.", "This", "'This' is a demonstrative determiner.")
    )
    private val relativePronouns = listOf(
        Triple("The scientist", "invented the telescope changed astronomy.", "who" to listOf("which", "where", "what")),
        Triple("The castle,", "stands on a rocky cliff, is 800 years old.", "which" to listOf("who", "whose", "where")),
        Triple("That is the boy", "brother plays violin in the orchestra.", "whose" to listOf("who", "which", "whom")),
        Triple("This is the cottage", "Beatrix Potter wrote her stories.", "where" to listOf("who", "which", "whose"))
    )

    fun generatePronounsDeterminers(level: Int, scale: Double, rng: Random): MathQuestion = when (level) {
        1 -> {
            val (b, a, pair) = pick(personalPronouns, rng)
            clozeMcqQuestion("eng_pronouns_determiners", 1, scale, "Choose the right pronoun to replace the noun!", b, a, pair.first, pair.second, "'${pair.first}' agrees with the noun it replaces.", "$b ${pair.first} $a", rng)
        }
        2 -> {
            val (noun, article, rule) = pick(aVsAnItems, rng)
            clozeMcqQuestion("eng_pronouns_determiners", 2, scale, "Should this phrase use 'a' or 'an'?", "I spotted", "$noun.", article, listOf("a", "an", "the", "some"), rule, "I spotted $article $noun.", rng)
        }
        3 -> {
            val (b, a, pair) = pick(possessiveItems, rng)
            clozeMcqQuestion("eng_pronouns_determiners", 3, scale, "Choose the possessive pronoun!", b, a, pair.first, pair.second, "'${pair.first}' stands alone as a possessive pronoun.", "$b ${pair.first}$a", rng)
        }
        4 -> {
            val (s, target, exp) = pick(determinerSentences, rng)
            tapWordQuestion("eng_pronouns_determiners", 4, scale, "Tap the DETERMINER that introduces the noun!", s, target, exp)
        }
        else -> {
            val (b, a, pair) = pick(relativePronouns, rng)
            clozeMcqQuestion("eng_pronouns_determiners", 5, scale, "Complete the relative clause with the right relative pronoun!", b, a, pair.first, pair.second, "'${pair.first}' introduces this relative clause accurately.", "$b ${pair.first} $a", rng)
        }
    }

    // 16. Synonyms & Antonyms (Y2–Y6)
    private val antonymsEasy = listOf(
        Triple("huge", "tiny", listOf("giant", "large", "tall")),
        Triple("brave", "scared", listOf("bold", "strong", "kind")),
        Triple("ancient", "modern", listOf("old", "dusty", "rusty")),
        Triple("noisy", "silent", listOf("loud", "busy", "bright")),
        Triple("rough", "smooth", listOf("bumpy", "sharp", "hard")),
        Triple("empty", "full", listOf("hollow", "blank", "bare"))
    )
    private val synonymsEasy = listOf(
        Triple("happy", "joyful", listOf("gloomy", "grumpy", "sleepy")),
        Triple("fast", "rapid", listOf("sluggish", "gentle", "quiet")),
        Triple("clever", "bright", listOf("silly", "sleepy", "slow")),
        Triple("scared", "frightened", listOf("bold", "cheerful", "relaxed")),
        Triple("cold", "chilly", listOf("boiling", "warm", "sunny")),
        Triple("pretty", "lovely", listOf("ugly", "plain", "muddy"))
    )
    private val upgradeWords = listOf(
        Triple("The explorer walked slowly up the steep mountain.", "walked slowly", "trudged" to listOf("sprinted", "whispered", "giggled")),
        Triple("“Watch out for the puddle!” said Mum loudly.", "said Mum loudly", "warned Mum" to listOf("mumbled Mum", "tiptoed Mum", "slept Mum")),
        Triple("A very big wave crashed over the harbour wall.", "very big", "colossal" to listOf("minute", "delicate", "fragile")),
        Triple("The hungry fox looked closely at the chickens.", "looked closely", "peered" to listOf("ignored", "boasted", "wandered"))
    )
    private val academicPairs = listOf(
        Triple("generous (antonym)", "selfish", listOf("kind", "helpful", "charitable")),
        Triple("abundant (antonym)", "scarce", listOf("plentiful", "rich", "overflowing")),
        Triple("cautious (synonym)", "careful", listOf("reckless", "bold", "hasty")),
        Triple("peculiar (synonym)", "unusual", listOf("ordinary", "common", "familiar")),
        Triple("reluctant (synonym)", "unwilling", listOf("eager", "keen", "excited")),
        Triple("fragile (antonym)", "sturdy", listOf("delicate", "brittle", "weak"))
    )
    private val nuanceTriples = listOf(
        Triple("warm → hot → ?", "scorching", listOf("chilly", "tepid", "breezy")),
        Triple("annoyed → angry → ?", "furious", listOf("pleased", "calm", "bored")),
        Triple("whisper → speak → ?", "bellow", listOf("mutter", "murmur", "sigh")),
        Triple("damp → wet → ?", "drenched", listOf("arid", "parched", "dusty")),
        Triple("cool → cold → ?", "freezing", listOf("mild", "balmy", "cosy"))
    )

    fun generateSynonymsAntonyms(level: Int, scale: Double, rng: Random): MathQuestion = when (level) {
        1 -> {
            val (w, ans, dist) = pick(antonymsEasy, rng)
            MathQuestion(
                id = nextId("eng_synonyms_antonyms"), categoryId = "eng_synonyms_antonyms", level = 1, relativeScale = scale,
                prompt = "Pick the ANTONYM (opposite) of '$w'!",
                englishVisual = EnglishVisual.HighlightQuoteCard(text = w, badgeLabel = "Find the Opposite"),
                inputMode = InputMode.MULTIPLE_CHOICE, correctAnswer = ans, choices = uniqueChoices(ans, dist, 4, rng),
                explanation = "'$ans' is the opposite (antonym) of '$w'."
            )
        }
        2 -> {
            val (w, ans, dist) = pick(synonymsEasy, rng)
            MathQuestion(
                id = nextId("eng_synonyms_antonyms"), categoryId = "eng_synonyms_antonyms", level = 2, relativeScale = scale,
                prompt = "Pick a SYNONYM (similar meaning) for '$w'!",
                englishVisual = EnglishVisual.HighlightQuoteCard(text = w, badgeLabel = "Find a Synonym"),
                inputMode = InputMode.MULTIPLE_CHOICE, correctAnswer = ans, choices = uniqueChoices(ans, dist, 4, rng),
                explanation = "'$ans' has a very similar meaning to '$w'."
            )
        }
        3 -> {
            val (s, boring, pair) = pick(upgradeWords, rng)
            MathQuestion(
                id = nextId("eng_synonyms_antonyms"), categoryId = "eng_synonyms_antonyms", level = 3, relativeScale = scale,
                prompt = "Upgrade '$boring' with a more vivid word!",
                englishVisual = EnglishVisual.HighlightQuoteCard(text = s, highlightedSubstring = boring, badgeLabel = "Power Vocabulary"),
                inputMode = InputMode.MULTIPLE_CHOICE, correctAnswer = pair.first, choices = uniqueChoices(pair.first, pair.second, 4, rng),
                explanation = "'${pair.first}' is a stronger, more vivid way to say '$boring'!"
            )
        }
        4 -> {
            val (cue, ans, dist) = pick(academicPairs, rng)
            val isAnt = cue.contains("antonym")
            val word = cue.substringBefore(" (")
            MathQuestion(
                id = nextId("eng_synonyms_antonyms"), categoryId = "eng_synonyms_antonyms", level = 4, relativeScale = scale,
                prompt = if (isAnt) "Choose the ANTONYM (opposite) of '$word'!" else "Choose the SYNONYM (same meaning) of '$word'!",
                englishVisual = EnglishVisual.HighlightQuoteCard(text = word, badgeLabel = if (isAnt) "KS2 Antonym" else "KS2 Synonym"),
                inputMode = InputMode.MULTIPLE_CHOICE, correctAnswer = ans, choices = uniqueChoices(ans, dist, 4, rng),
                explanation = if (isAnt) "'$ans' is an antonym (opposite) of '$word'." else "'$ans' is a synonym of '$word'."
            )
        }
        else -> {
            val (scaleText, ans, dist) = pick(nuanceTriples, rng)
            MathQuestion(
                id = nextId("eng_synonyms_antonyms"), categoryId = "eng_synonyms_antonyms", level = 5, relativeScale = scale,
                prompt = "Complete the shade-of-meaning ladder with the strongest word!",
                englishVisual = EnglishVisual.HighlightQuoteCard(text = scaleText, badgeLabel = "Shades of Meaning"),
                inputMode = InputMode.MULTIPLE_CHOICE, correctAnswer = ans, choices = uniqueChoices(ans, dist, 4, rng),
                explanation = "'$ans' is the strongest intensity on this vocabulary ladder!"
            )
        }
    }

    // 17. Word Families & Etymology (Y3–Y6)
    private val sharedRoots = listOf(
        Triple("solve, solution, dissolve, insoluble", "solve", listOf("solid", "sole", "silver")),
        Triple("sign, signal, signature, design", "sign", listOf("sing", "sight", "sink")),
        Triple("act, action, actor, reaction", "act", listOf("ache", "acre", "arch")),
        Triple("play, playful, replay, display", "play", listOf("plan", "plate", "plough")),
        Triple("friend, friendly, friendship, unfriendly", "friend", listOf("fry", "fridge", "front"))
    )
    private val oddWordOut = listOf(
        Triple("Which word does NOT belong to the 'port' (carry) family?", "porridge", listOf("transport", "portable", "export")),
        Triple("Which word does NOT belong to the 'sign' family?", "singing", listOf("signature", "signal", "design")),
        Triple("Which word does NOT belong to the 'press' family?", "present", listOf("pressure", "express", "compress")),
        Triple("Which word does NOT belong to the 'struct' (build) family?", "string", listOf("structure", "construct", "instruct"))
    )
    private val latinGreekRoots = listOf(
        Triple("aqua (aquarium, aquatic)", "water", listOf("fire", "light", "sound")),
        Triple("tele (telephone, telescope)", "far away", listOf("tiny", "inside", "fast")),
        Triple("bio (biology, biography)", "life", listOf("earth", "star", "stone")),
        Triple("port (transport, portable)", "carry", listOf("write", "look", "heat")),
        Triple("scrib / script (describe, postscript)", "write", listOf("speak", "swim", "cut")),
        Triple("chron (chronological, synchronise)", "time", listOf("colour", "shape", "sound"))
    )
    private val wordClassShifts = listOf(
        Triple("Turn the verb 'create' into a NOUN:", "creation", listOf("creative", "creatively", "created")),
        Triple("Turn the noun 'beauty' into an ADJECTIVE:", "beautiful", listOf("beautify", "beautifully", "beauties")),
        Triple("Turn the adjective 'active' into a VERB:", "activate", listOf("activity", "actively", "action")),
        Triple("Turn the verb 'decide' into a NOUN:", "decision", listOf("decisive", "decided", "deciding"))
    )
    private val decodeFromRoots = listOf(
        Triple("Using 'auto' (self) + 'graph' (write), what is an 'autograph'?", "Someone's own handwritten signature", listOf("A picture of a car", "A tall bar chart", "A fast train")),
        Triple("Using 'micro' (tiny) + 'scope' (look), what is a 'microscope'?", "A tool for looking at tiny things", listOf("A tiny radio", "A map of stars", "A loud speaker")),
        Triple("Using 'sub' (under) + 'terr' (earth), what does 'subterranean' mean?", "Underground", listOf("Above the clouds", "Inside a river", "Very ancient")),
        Triple("Using 'bi' (two) + 'cycle' (wheel), what does 'tricycle' mean?", "A vehicle with three wheels", listOf("A race on water", "Two bicycles joined", "A unicycle"))
    )

    fun generateWordFamilies(level: Int, scale: Double, rng: Random): MathQuestion = when (level) {
        1 -> {
            val (family, root, dist) = pick(sharedRoots, rng)
            MathQuestion(
                id = nextId("eng_word_families"), categoryId = "eng_word_families", level = 1, relativeScale = scale,
                prompt = "What is the shared root word in this word family?",
                englishVisual = EnglishVisual.HighlightQuoteCard(text = family, badgeLabel = "Word Family"),
                inputMode = InputMode.MULTIPLE_CHOICE, correctAnswer = root, choices = uniqueChoices(root, dist, 4, rng),
                explanation = "All four words grow from the root word '$root'."
            )
        }
        2 -> {
            val (prompt, odd, siblings) = pick(oddWordOut, rng)
            MathQuestion(
                id = nextId("eng_word_families"), categoryId = "eng_word_families", level = 2, relativeScale = scale,
                prompt = prompt,
                inputMode = InputMode.MULTIPLE_CHOICE, correctAnswer = odd, choices = uniqueChoices(odd, siblings, 4, rng),
                explanation = "'$odd' looks similar at the start, but does not share the same root meaning!"
            )
        }
        3 -> {
            val (rootHint, meaning, dist) = pick(latinGreekRoots, rng)
            MathQuestion(
                id = nextId("eng_word_families"), categoryId = "eng_word_families", level = 3, relativeScale = scale,
                prompt = "What does this Latin or Greek root mean?",
                englishVisual = EnglishVisual.HighlightQuoteCard(text = rootHint, badgeLabel = "Word Roots"),
                inputMode = InputMode.MULTIPLE_CHOICE, correctAnswer = meaning, choices = uniqueChoices(meaning, dist, 4, rng),
                explanation = "The root in '$rootHint' means '$meaning'!"
            )
        }
        4 -> {
            val (prompt, ans, dist) = pick(wordClassShifts, rng)
            MathQuestion(
                id = nextId("eng_word_families"), categoryId = "eng_word_families", level = 4, relativeScale = scale,
                prompt = prompt,
                inputMode = InputMode.MULTIPLE_CHOICE, correctAnswer = ans, choices = uniqueChoices(ans, dist, 4, rng),
                explanation = "'$ans' is formed by adding a suffix to shift the word class."
            )
        }
        else -> {
            val (prompt, ans, dist) = pick(decodeFromRoots, rng)
            MathQuestion(
                id = nextId("eng_word_families"), categoryId = "eng_word_families", level = 5, relativeScale = scale,
                prompt = prompt,
                inputMode = InputMode.MULTIPLE_CHOICE, correctAnswer = ans, choices = uniqueChoices(ans, dist, 4, rng),
                explanation = "Breaking unfamiliar words into Greek/Latin roots unlocks their meaning!"
            )
        }
    }

    // 18. Similes, Metaphors & Figurative Language (Y4–Y6)
    private val similes = listOf(
        Triple("As brave as a", ".", "lion" to listOf("feather", "pebble", "cloud")),
        Triple("She swam like a", "through the pool.", "dolphin" to listOf("brick", "tree", "cushion")),
        Triple("The fresh snow sparkled like", ".", "diamonds" to listOf("mud", "thunder", "coal")),
        Triple("He was as quiet as a", "in the library.", "mouse" to listOf("trumpet", "drum", "storm"))
    )
    private val metaphors = listOf(
        Triple("The classroom was a bustling beehive.", "Metaphor", "Says the classroom WAS a beehive directly (no 'like' or 'as')."),
        Triple("A thick white blanket of snow covered the hills.", "Metaphor", "Calls the snow a 'blanket' directly — that's a metaphor!"),
        Triple("His heart was a pounding drum before the race.", "Metaphor", "Compares heart to drum directly without 'like' or 'as'."),
        Triple("The moon was a glowing silver coin in the sky.", "Metaphor", "Directly calls the moon a silver coin — a metaphor!")
    )
    private val personifAllit = listOf(
        Triple("The angry wind howled and rattled the shutters.", "Personification", "Gives the wind human feelings ('angry') and actions."),
        Triple("Silver snakes slithered silently through the sand.", "Alliteration", "Repeats the 's' sound at the start of nearby words."),
        Triple("The daffodils danced happily in the spring breeze.", "Personification", "Daffodils cannot literally dance — that's personification!"),
        Triple("Busy bumblebees buzzed beside the bluebells.", "Alliteration", "Repeats the 'b' sound at the start of words.")
    )
    private val idioms = listOf(
        Triple("Once in a blue moon", "Very rarely", listOf("Every Monday morning", "Only in winter", "Under the sea")),
        Triple("Break a leg!", "Good luck!", listOf("Run very slowly", "Be careful on ice", "Take a long nap")),
        Triple("Raining cats and dogs", "Raining very heavily", listOf("Pets playing outside", "A sunny afternoon", "Light misty drizzle")),
        Triple("Piece of cake", "Very easy to do", listOf("Time for a birthday", "Very difficult", "Missing a slice")),
        Triple("Under the weather", "Feeling slightly unwell", listOf("Standing without a coat", "Watching clouds", "Flying a kite"))
    )
    private val literaryEffects = listOf(
        Triple("The fireworks went BANG and WHOOSH in the sky!", "Onomatopoeia", "Words that imitate real sounds (bang, whoosh, splash)."),
        Triple("I have a million tonnes of homework tonight!", "Hyperbole", "Deliberate wild exaggeration for dramatic effect."),
        Triple("Her smile was as warm as summer sunshine.", "Simile", "Compares two things using 'as ... as' or 'like'."),
        Triple("Time is a thief that steals the afternoon.", "Metaphor", "Directly calls time a thief without 'like' or 'as'.")
    )

    fun generateFigurativeLanguage(level: Int, scale: Double, rng: Random): MathQuestion = when (level) {
        1 -> {
            val (b, a, pair) = pick(similes, rng)
            clozeMcqQuestion("eng_figurative_language", 1, scale, "Complete the simile!", b, a, pair.first, pair.second, "Similes compare two things using 'like' or 'as'.", "$b ${pair.first} $a", rng)
        }
        2 -> {
            val (quote, ans, exp) = pick(metaphors, rng)
            MathQuestion(
                id = nextId("eng_figurative_language"), categoryId = "eng_figurative_language", level = 2, relativeScale = scale,
                prompt = "Which figurative device is used in this line?",
                englishVisual = EnglishVisual.HighlightQuoteCard(text = quote, badgeLabel = "Figurative Language"),
                inputMode = InputMode.MULTIPLE_CHOICE, correctAnswer = ans,
                choices = listOf("Metaphor", "Simile", "Alliteration", "Onomatopoeia"),
                explanation = exp
            )
        }
        3 -> {
            val (quote, ans, exp) = pick(personifAllit, rng)
            MathQuestion(
                id = nextId("eng_figurative_language"), categoryId = "eng_figurative_language", level = 3, relativeScale = scale,
                prompt = "Spot the figurative technique!",
                englishVisual = EnglishVisual.HighlightQuoteCard(text = quote, badgeLabel = "Poetic Device"),
                inputMode = InputMode.MULTIPLE_CHOICE, correctAnswer = ans,
                choices = listOf("Personification", "Alliteration", "Simile", "Metaphor"),
                explanation = exp
            )
        }
        4 -> {
            val (idiom, meaning, dist) = pick(idioms, rng)
            MathQuestion(
                id = nextId("eng_figurative_language"), categoryId = "eng_figurative_language", level = 4, relativeScale = scale,
                prompt = "What does this British idiom actually mean?",
                englishVisual = EnglishVisual.HighlightQuoteCard(text = "“$idiom”", badgeLabel = "Idiom"),
                inputMode = InputMode.MULTIPLE_CHOICE, correctAnswer = meaning, choices = uniqueChoices(meaning, dist, 4, rng),
                explanation = "The idiom '$idiom' means '$meaning'."
            )
        }
        else -> {
            val (quote, ans, exp) = pick(literaryEffects, rng)
            MathQuestion(
                id = nextId("eng_figurative_language"), categoryId = "eng_figurative_language", level = 5, relativeScale = scale,
                prompt = "Identify the literary device used by the author!",
                englishVisual = EnglishVisual.HighlightQuoteCard(text = quote, badgeLabel = "SATs Literary Device"),
                inputMode = InputMode.MULTIPLE_CHOICE, correctAnswer = ans,
                choices = listOf("Onomatopoeia", "Hyperbole", "Simile", "Metaphor"),
                explanation = exp
            )
        }
    }

    // 19. Formal vs Informal & Standard English (Y4–Y6)
    private val standardVerbs = listOf(
        Triple("We", "excited about the school trip.", "were" to listOf("was", "is", "be")),
        Triple("I", "all of my maths homework already.", "did" to listOf("done", "doed", "doing")),
        Triple("She has", "a wonderful dragon in art.", "drawn" to listOf("drew", "drawed", "drawing")),
        Triple("They", "to the museum last week.", "went" to listOf("gone", "goed", "going")),
        Triple("You", "brilliant in the play!", "were" to listOf("was", "am", "be"))
    )
    private val doubleNegatives = listOf(
        Triple("Choose the Standard English sentence:", "I haven't got any stickers left.", listOf("I haven't got no stickers left.", "I ain't got no stickers left.", "I don't have none stickers.")),
        Triple("Choose the Standard English sentence:", "Nobody saw anything in the fog.", listOf("Nobody didn't see nothing in the fog.", "Nobody saw nothing in the fog.", "Anybody didn't see nothing.")),
        Triple("Choose the Standard English sentence:", "She could hardly hear the whisper.", listOf("She couldn't hardly hear nothing.", "She didn't never hear nothing.", "She can't never hear no whisper."))
    )
    private val formalVocab = listOf(
        Triple("find out", "discover", listOf("chill out", "hang on", "bump into")),
        Triple("ask for", "request", listOf("nag for", "bug for", "grab")),
        Triple("tell", "inform", listOf("chat", "gossip", "blab")),
        Triple("put off", "postpone", listOf("bin it", "skip", "chuck")),
        Triple("get better", "recover", listOf("perk up", "bounce back", "chill"))
    )
    private val formalToneSentences = listOf(
        Triple("Which sentence is written in the most FORMAL register?", "We would be most grateful if you could attend.", listOf("Come along if you fancy it!", "You're coming to the party, aren't you?", "Pop in later, it'll be awesome!")),
        Triple("Which sentence is the most INFORMAL?", "Hang on — you're not leaving already, are you?", listOf("Please remain seated until the bell rings.", "Visitors are kindly requested to sign in.", "The headteacher will address the hall shortly.")),
        Triple("Which closing suits a formal letter to the Mayor?", "Yours faithfully,", listOf("See ya soon!", "Lots of love,", "Catch you later,"))
    )
    private val subjunctiveItems = listOf(
        Triple("If I", "the headteacher, I would add a pond.", "were" to listOf("was", "am", "be")),
        Triple("The council insists that every cyclist", "a helmet.", "wear" to listOf("wears", "wearing", "wore")),
        Triple("If she", "to arrive early, please welcome her.", "were" to listOf("was", "is", "are")),
        Triple("It is essential that he", "on time for the concert.", "be" to listOf("is", "was", "are"))
    )

    fun generateFormalInformal(level: Int, scale: Double, rng: Random): MathQuestion = when (level) {
        1 -> {
            val (b, a, pair) = pick(standardVerbs, rng)
            clozeMcqQuestion("eng_formal_informal", 1, scale, "Choose the Standard English verb!", b, a, pair.first, pair.second, "Standard English uses '${pair.first}' here.", "$b ${pair.first} $a", rng)
        }
        2 -> {
            val (prompt, ans, dist) = pick(doubleNegatives, rng)
            MathQuestion(
                id = nextId("eng_formal_informal"), categoryId = "eng_formal_informal", level = 2, relativeScale = scale,
                prompt = prompt, inputMode = InputMode.MULTIPLE_CHOICE,
                correctAnswer = ans, choices = uniqueChoices(ans, dist, 4, rng),
                explanation = "Avoid double negatives (like 'haven't got no') in Standard English!"
            )
        }
        3 -> {
            val (informal, formal, dist) = pick(formalVocab, rng)
            MathQuestion(
                id = nextId("eng_formal_informal"), categoryId = "eng_formal_informal", level = 3, relativeScale = scale,
                prompt = "Pick the FORMAL equivalent of '$informal'!",
                englishVisual = EnglishVisual.HighlightQuoteCard(text = informal, badgeLabel = "Formal Upgrade"),
                inputMode = InputMode.MULTIPLE_CHOICE, correctAnswer = formal, choices = uniqueChoices(formal, dist, 4, rng),
                explanation = "'$formal' is the formal verb equivalent of '$informal'."
            )
        }
        4 -> {
            val (prompt, ans, dist) = pick(formalToneSentences, rng)
            MathQuestion(
                id = nextId("eng_formal_informal"), categoryId = "eng_formal_informal", level = 4, relativeScale = scale,
                prompt = prompt, inputMode = InputMode.MULTIPLE_CHOICE,
                correctAnswer = ans, choices = uniqueChoices(ans, dist, 4, rng),
                explanation = "Formal tone avoids contractions, slang, and casual question tags."
            )
        }
        else -> {
            val (b, a, pair) = pick(subjunctiveItems, rng)
            clozeMcqQuestion("eng_formal_informal", 5, scale, "Complete the formal SUBJUNCTIVE verb form (Year 6 SATs)!", b, a, pair.first, pair.second, "The formal subjunctive uses 'were' (for wishes/if) or the base verb ('be', 'wear').", "$b ${pair.first} $a", rng)
        }
    }
}
