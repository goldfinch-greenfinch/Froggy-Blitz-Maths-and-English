package com.example.domain.generator.english

import com.example.domain.generator.english.EnglishGenHelpers.clozeMcqQuestion
import com.example.domain.generator.english.EnglishGenHelpers.nextId
import com.example.domain.generator.english.EnglishGenHelpers.pickPhased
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
        Triple("A red bus stops.", "bus", "'bus' is a noun — a naming word for a thing."),
        Triple("One blue hat fell.", "hat", "'hat' is a noun — a naming word for a thing."),
        Triple("Big ducks swim.", "ducks", "'ducks' is a noun — a naming word for animals."),
        Triple("Warm soup steams.", "soup", "'soup' is a noun — a naming word for a food.")
    )
    private val nounSentences = listOf(
        Triple("The green frog leaped quickly.", "frog", "'frog' is a noun — a naming word for an animal."),
        Triple("A bright red bus stopped.", "bus", "'bus' is a noun — a naming word for a thing."),
        Triple("My happy puppy ran fast.", "puppy", "'puppy' is a noun — a naming word for an animal."),
        Triple("Cold rain fell gently.", "rain", "'rain' is a noun — a naming word for a thing."),
        Triple("The tall castle stood high.", "castle", "'castle' is a noun — a naming word for a building."),
        Triple("Fresh bread smelled lovely.", "bread", "'bread' is a noun — a naming word for a food."),
        Triple("Our little robin sang sweetly.", "robin", "'robin' is a noun — a naming word for a bird."),
        Triple("The silver river sparkled brightly.", "river", "'river' is a noun — a naming word for a place/thing.")
    )
    private val verbSentencesEasy = listOf(
        Triple("Frogs hop.", "hop", "'hop' is a verb — a doing word!"),
        Triple("Dogs bark.", "bark", "'bark' is a verb — an action word!"),
        Triple("The cat ran.", "ran", "'ran' is a verb — a doing word!"),
        Triple("Birds sing.", "sing", "'sing' is a verb — an action word!"),
        Triple("Fish swim.", "swim", "'swim' is a verb — a doing word!"),
        Triple("Bees buzz.", "buzz", "'buzz' is a verb — an action word!"),
        Triple("Stars shine.", "shine", "'shine' is a verb — a doing word!"),
        Triple("Ducks quack.", "quack", "'quack' is a verb — an action word!")
    )
    private val verbSentences = listOf(
        Triple("The speckled frog jumped high.", "jumped", "'jumped' is a verb — an action/doing word!"),
        Triple("Two robins sang sweetly.", "sang", "'sang' is a verb — an action word."),
        Triple("Little Ava painted a rainbow.", "painted", "'painted' is a verb — it tells what Ava did."),
        Triple("The silver stream sparkled brightly.", "sparkled", "'sparkled' is a verb — an action word."),
        Triple("Hungry squirrels gathered acorns.", "gathered", "'gathered' is a verb — a doing word."),
        Triple("The old clock ticked slowly.", "ticked", "'ticked' is a verb — an action word."),
        Triple("Clever foxes crept quietly.", "crept", "'crept' is a verb — an action word."),
        Triple("The warm bread cooled quickly.", "cooled", "'cooled' is a verb — an action word.")
    )
    private val adjSentencesEasy = listOf(
        Triple("A big dog.", "big", "'big' is an adjective — it describes the dog."),
        Triple("The red bus.", "red", "'red' is an adjective — it describes the bus."),
        Triple("A green frog.", "green", "'green' is an adjective — it describes the frog."),
        Triple("Hot soup.", "Hot", "'Hot' is an adjective — it describes the soup."),
        Triple("Soft snow.", "Soft", "'Soft' is an adjective — it describes the snow."),
        Triple("Tall trees.", "Tall", "'Tall' is an adjective — it describes the trees."),
        Triple("Sweet jam.", "Sweet", "'Sweet' is an adjective — it describes the jam."),
        Triple("Cold rain.", "Cold", "'Cold' is an adjective — it describes the rain.")
    )
    private val adjSentences = listOf(
        Triple("The spotted frog sat calmly.", "spotted", "'spotted' is an adjective — it describes the noun 'frog'."),
        Triple("We drank warm cocoa.", "warm", "'warm' is an adjective — it describes the cocoa."),
        Triple("A fluffy rabbit hopped past.", "fluffy", "'fluffy' is an adjective — it describes the rabbit."),
        Triple("She wore shiny boots.", "shiny", "'shiny' is an adjective — it describes the boots."),
        Triple("An enormous whale surfaced.", "enormous", "'enormous' is an adjective — it describes the whale."),
        Triple("The crispy apple crunched.", "crispy", "'crispy' is an adjective — it describes the apple."),
        Triple("They climbed a steep hill.", "steep", "'steep' is an adjective — it describes the hill."),
        Triple("A cheerful robin sang.", "cheerful", "'cheerful' is an adjective — it describes the robin.")
    )
    // Strictly ONE proper noun per sentence, never at index 0; ordered people/cities -> days/months -> rivers/mountains
    private val properNounItems = listOf(
        Triple("My cousin Priya loves reading.", "Priya", "'Priya' is a proper noun — a specific person's name."),
        Triple("My best friend Noah enjoys chess.", "Noah", "'Noah' is a proper noun — a specific person's name."),
        Triple("Our hamster Barnaby eats carrots.", "Barnaby", "'Barnaby' is a proper noun — a pet's specific name."),
        Triple("Yesterday we visited London.", "London", "'London' is a proper noun — the specific name of a city."),
        Triple("A wide river flows past York.", "York", "'York' is a proper noun — the name of a specific city."),
        Triple("We go camping in Wales.", "Wales", "'Wales' is a proper noun — a specific country name."),
        Triple("My kind aunt lives in Cardiff.", "Cardiff", "'Cardiff' is a proper noun — the name of a specific city."),
        Triple("We practise swimming every Tuesday.", "Tuesday", "'Tuesday' is a proper noun — the name of a specific day."),
        Triple("Her birthday falls in October.", "October", "'October' is a proper noun — the name of a specific month."),
        Triple("Our class celebrates harvest in September.", "September", "'September' is the specific name of a month."),
        Triple("We watched swans glide down the Thames.", "Thames", "'Thames' is a proper noun — the specific name of a river."),
        Triple("The hikers climbed high up Snowdon.", "Snowdon", "'Snowdon' is a proper noun — the specific name of a mountain.")
    )
    private val nounOrVerbContext = listOf(
        Triple("Let's race to the big oak tree!", "race", "Verb"),
        Triple("Maya won the egg-and-spoon race.", "race", "Noun"),
        Triple("Always brush your teeth cleanly.", "brush", "Verb"),
        Triple("Hand me the wide paint brush.", "brush", "Noun"),
        Triple("Please lock the garden gate.", "lock", "Verb"),
        Triple("The rusty lock clicked shut.", "lock", "Noun"),
        Triple("Please water the thirsty tulips.", "water", "Verb"),
        Triple("The cold pond water shimmered.", "water", "Noun"),
        Triple("We will camp beside the river.", "camp", "Verb"),
        Triple("Our muddy camp was cosy.", "camp", "Noun"),
        Triple("We will plant lavender beside the path.", "plant", "Verb"),
        Triple("That potted plant needs fresh sunshine.", "plant", "Noun"),
        Triple("Please cook the soup on a gentle heat.", "cook", "Verb"),
        Triple("The cheerful cook served warm scones.", "cook", "Noun")
    )

    fun generateNounsVerbsAdj(level: Int, scale: Double, rng: Random): MathQuestion = when (level) {
        1 -> {
            val picked = pickPhased(nounSentencesEasy + nounSentences, scale, rng)
            val (s, target, exp) = picked.value
            tapWordQuestion("eng_nouns_verbs_adj", 1, picked.scale, "Tap the NOUN (naming word) in this sentence!", s, target, exp, actionCue = "Tap the NOUN")
        }
        2 -> {
            val picked = pickPhased(verbSentencesEasy + verbSentences, scale, rng)
            val (s, target, exp) = picked.value
            tapWordQuestion("eng_nouns_verbs_adj", 2, picked.scale, "Tap the VERB (doing word) in this sentence!", s, target, exp, actionCue = "Tap the VERB")
        }
        3 -> {
            val picked = pickPhased(adjSentencesEasy + adjSentences, scale, rng)
            val (s, target, exp) = picked.value
            tapWordQuestion("eng_nouns_verbs_adj", 3, picked.scale, "Tap the ADJECTIVE (describing word)!", s, target, exp, actionCue = "Tap the ADJECTIVE")
        }
        4 -> {
            val picked = pickPhased(properNounItems, scale, rng)
            val (s, target, exp) = picked.value
            tapWordQuestion("eng_nouns_verbs_adj", 4, picked.scale, "Tap the PROPER NOUN (specific name with a capital)!", s, target, exp, actionCue = "Tap the PROPER NOUN")
        }
        else -> {
            val picked = pickPhased(nounOrVerbContext, scale, rng)
            val (s, word, wordClass) = picked.value
            MathQuestion(
                id = nextId("eng_nouns_verbs_adj"),
                categoryId = "eng_nouns_verbs_adj",
                level = 5,
                relativeScale = picked.scale,
                prompt = "Identify how the highlighted word is used",
                englishVisual = EnglishVisual.HighlightQuoteCard(text = s, highlightedSubstring = word, badgeLabel = "WORD CLASS"),
                inputMode = InputMode.MULTIPLE_CHOICE,
                correctAnswer = wordClass,
                choices = listOf("Noun", "Verb", "Adjective", "Adverb"),
                explanation = if (wordClass == "Verb") "Here, '$word' is an action being done, so it is a Verb!" else "Here, '$word' names a thing, so it is a Noun!",
                actionCue = "Identify WORD CLASS"
            )
        }
    }

    // 14. Adverbs & Prepositions (Y2–Y4)
    private val lyAdverbs = listOf(
        Triple("The fox crept quietly through the hedge.", "quietly", "'quietly' is an adverb — it tells us HOW the fox crept."),
        Triple("Poppy smiled cheerfully at her friend.", "cheerfully", "'cheerfully' is an adverb describing how she smiled."),
        Triple("The train slowed smoothly at the station.", "smoothly", "'smoothly' is an adverb describing how it slowed."),
        Triple("Rain tapped gently on the window.", "gently", "'gently' is an adverb of manner."),
        Triple("The knight fought bravely in the tale.", "bravely", "'bravely' is an adverb telling us how the knight fought."),
        Triple("Sam balanced the tray carefully.", "carefully", "'carefully' is an adverb telling us how Sam balanced the tray."),
        Triple("The bright moon shone softly.", "softly", "'softly' is an adverb describing how the moon shone."),
        Triple("She folded the paper neatly.", "neatly", "'neatly' is an adverb of manner."),
        Triple("The puppy waited patiently by the bowl.", "patiently", "'patiently' is an adverb telling us HOW the puppy waited."),
        Triple("Lightning flashed brightly across the moor.", "brightly", "'brightly' is an adverb describing how the lightning flashed.")
    )
    // Strictly ONE adverb per sentence (no competing -ly adverbs)
    private val timePlaceAdverbs = listOf(
        Triple("We visited the seaside yesterday.", "yesterday", "'yesterday' is an adverb of time (tells us WHEN)."),
        Triple("The children played games outside.", "outside", "'outside' is an adverb of place (tells us WHERE)."),
        Triple("Grandma always bakes scones on Sunday.", "always", "'always' is an adverb of frequency (HOW OFTEN)."),
        Triple("Our bus will arrive soon.", "soon", "'soon' is an adverb of time."),
        Triple("The balloon floated upwards.", "upwards", "'upwards' is an adverb of direction/place."),
        Triple("Please leave your muddy boots downstairs.", "downstairs", "'downstairs' is an adverb of place (WHERE)."),
        Triple("We often walk beside the canal.", "often", "'often' is an adverb of frequency (HOW OFTEN)."),
        Triple("The library opens tomorrow.", "tomorrow", "'tomorrow' is an adverb of time (WHEN)."),
        Triple("A flock of geese flew nearby.", "nearby", "'nearby' is an adverb of place (WHERE)."),
        Triple("The choir seldom misses a rehearsal.", "seldom", "'seldom' is an adverb of frequency (HOW OFTEN).")
    )
    // Strictly ONE preposition per sentence
    private val prepPlace = listOf(
        Triple("The sleepy cat hid under the sofa.", "under", "'under' is a preposition showing position."),
        Triple("A squirrel ran across the lawn.", "across", "'across' is a preposition of movement/place."),
        Triple("The bench stands between two oaks.", "between", "'between' is a preposition of place."),
        Triple("We walked beside the canal.", "beside", "'beside' is a preposition of place."),
        Triple("The kite soared above the rooftops.", "above", "'above' is a preposition of place."),
        Triple("The puppy slept behind the armchair.", "behind", "'behind' is a preposition showing position."),
        Triple("A robin perched inside the greenhouse.", "inside", "'inside' is a preposition of place."),
        Triple("The bridge stretches over the stream.", "over", "'over' is a preposition of place."),
        Triple("A narrow footpath winds through the bluebells.", "through", "'through' is a preposition showing movement/place."),
        Triple("The boat drifted beneath the stone arch.", "beneath", "'beneath' is a preposition showing position.")
    )
    // Every preposition strictly precedes a noun phrase (not a clause); ordered before/after -> during/until -> cause/throughout
    private val prepTimeCause = listOf(
        Triple("Wash your hands", "dinner.", "before" to listOf("under", "between", "beside")),
        Triple("We read a chapter", "bedtime.", "before" to listOf("inside", "under", "across")),
        Triple("We tidied the art room", "lunchtime.", "after" to listOf("under", "between", "above")),
        Triple("Everyone stayed quiet", "the assembly.", "during" to listOf("above", "underneath", "behind")),
        Triple("The owl stayed awake", "midnight.", "until" to listOf("beside", "inside", "underneath")),
        Triple("The bakery has stood here", "1952.", "since" to listOf("under", "between", "above")),
        Triple("The match was cancelled", "the heavy snow.", "because of" to listOf("above", "inside", "between")),
        Triple("The picnic moved indoors", "the sudden downpour.", "because of" to listOf("behind", "between", "above")),
        Triple("The bridge closed", "high winds.", "due to" to listOf("under", "behind", "beside")),
        Triple("We stayed cosy indoors", "the whole winter storm.", "throughout" to listOf("behind", "underneath", "beside"))
    )
    private val frontedAdverbials = listOf(
        Triple("Before sunrise, the baker lit the ovens.", "Before sunrise", "Time (when)"),
        Triple("After the match, the players shook hands.", "After the match", "Time (when)"),
        Triple("Once a week, our class visits the library.", "Once a week", "Frequency (how often)"),
        Triple("Without a sound, the owl swooped down.", "Without a sound", "Manner (how)"),
        Triple("Every Saturday morning, we visit the market.", "Every Saturday morning", "Frequency (how often)"),
        Triple("Deep inside the cave, crystals glittered.", "Deep inside the cave", "Place (where)"),
        Triple("With tremendous care, Maya painted the miniature.", "With tremendous care", "Manner (how)"),
        Triple("At the top of the hill, a windmill turned.", "At the top of the hill", "Place (where)"),
        Triple("As quick as a flash, the frog snapped a fly.", "As quick as a flash", "Manner (how)"),
        Triple("Beneath the crumbling pier, crabs scuttled sideways.", "Beneath the crumbling pier", "Place (where)")
    )

    fun generateAdverbsPrepositions(level: Int, scale: Double, rng: Random): MathQuestion = when (level) {
        1 -> {
            val picked = pickPhased(lyAdverbs, scale, rng)
            val (s, target, exp) = picked.value
            tapWordQuestion("eng_adverbs_prepositions", 1, picked.scale, "Tap the ADVERB telling us HOW the action happened!", s, target, exp, actionCue = "Tap the ADVERB")
        }
        2 -> {
            val picked = pickPhased(timePlaceAdverbs, scale, rng)
            val (s, target, exp) = picked.value
            tapWordQuestion("eng_adverbs_prepositions", 2, picked.scale, "Tap the ADVERB of time, place, or frequency!", s, target, exp, actionCue = "Tap the ADVERB")
        }
        3 -> {
            val picked = pickPhased(prepPlace, scale, rng)
            val (s, target, exp) = picked.value
            tapWordQuestion("eng_adverbs_prepositions", 3, picked.scale, "Tap the PREPOSITION showing where something is!", s, target, exp, actionCue = "Tap the PREPOSITION")
        }
        4 -> {
            val picked = pickPhased(prepTimeCause, scale, rng)
            val (before, after, ansPair) = picked.value
            val (ans, dist) = ansPair
            clozeMcqQuestion(
                "eng_adverbs_prepositions", 4, picked.scale,
                "Choose the preposition of time or cause!",
                before, after, ans, dist,
                "'$ans' links the noun phrase to show time or cause.",
                "$before $ans $after", rng,
                actionCue = "Pick PREPOSITION"
            )
        }
        else -> {
            val picked = pickPhased(frontedAdverbials, scale, rng)
            val (s, fronted, kind) = picked.value
            MathQuestion(
                id = nextId("eng_adverbs_prepositions"),
                categoryId = "eng_adverbs_prepositions",
                level = 5,
                relativeScale = picked.scale,
                prompt = "What type of fronted adverbial starts this sentence?",
                englishVisual = EnglishVisual.HighlightQuoteCard(text = s, highlightedSubstring = fronted, badgeLabel = "Adverbial TYPE"),
                inputMode = InputMode.MULTIPLE_CHOICE,
                correctAnswer = kind,
                choices = listOf("Manner (how)", "Time (when)", "Place (where)", "Frequency (how often)"),
                explanation = "'$fronted' is a fronted adverbial of $kind.",
                actionCue = "Adverbial TYPE"
            )
        }
    }

    // 15. Pronouns & Determiners (Y3–Y5)
    // Ordered subject pronouns -> object pronouns (us/them)
    private val personalPronouns = listOf(
        Triple("Mia dropped her scarf, so", "picked it up.", "she" to listOf("he", "they", "it")),
        Triple("Oliver forgot his coat, so", "borrowed a spare.", "he" to listOf("she", "they", "it")),
        Triple("The puppy wagged its tail when", "saw dinner.", "it" to listOf("they", "we", "she")),
        Triple("The robin saw the crumbs and", "hopped closer.", "it" to listOf("they", "we", "us")),
        Triple("Tom and Leo raced until", "reached the gate.", "they" to listOf("he", "she", "it")),
        Triple("My sister and I baked pies and", "shared them.", "we" to listOf("us", "they", "he")),
        Triple("Priya lent her umbrella because", "carried two.", "she" to listOf("her", "they", "it")),
        Triple("Dad invited", "all to play rounders.", "us" to listOf("we", "they", "he")),
        Triple("Grandad waved at", "from the train window.", "them" to listOf("they", "we", "he")),
        Triple("Our team trained hard, so the coach praised", ".", "us" to listOf("we", "they", "she"))
    )
    private data class ArticleItem(val before: String, val after: String, val article: String, val rule: String)
    // Ordered developmentally: clear vowel/consonant sounds -> silent-'h' & 'yoo'-sound exceptions
    private val aVsAnItems = listOf(
        ArticleItem("Dad fixed", "bicycle in the shed.", "a", "'bicycle' starts with a consonant sound, so use 'a'."),
        ArticleItem("I ate", "orange after football.", "an", "Use 'an' before a vowel sound: an orange."),
        ArticleItem("She carried", "umbrella in the rain.", "an", "Use 'an' before a vowel sound: an umbrella."),
        ArticleItem("We sketched", "elephant at the safari park.", "an", "Use 'an' before a vowel sound: an elephant."),
        ArticleItem("A diver spotted", "octopus near the reef.", "an", "Use 'an' before a vowel sound: an octopus."),
        ArticleItem("The journey took", "hour by train.", "an", "Silent 'h'! 'hour' begins with a vowel sound, so use 'an'."),
        ArticleItem("Sam is", "honest friend to everyone.", "an", "Silent 'h'! 'honest' starts with an 'o' sound, so use 'an'."),
        ArticleItem("The story featured", "unicorn in a forest.", "a", "Tricky! 'unicorn' starts with a 'yoo' consonant sound, so use 'a'!"),
        ArticleItem("A compass is", "useful tool for hikers.", "a", "'useful' begins with a 'yoo' consonant sound, so use 'a'!"),
        ArticleItem("Her brother visits", "university in York.", "a", "'university' begins with a 'yoo' consonant sound, so use 'a'!")
    )
    private val possessiveItems = listOf(
        Triple("That blue rucksack belongs to me — it is", ".", "mine" to listOf("my", "me", "I")),
        Triple("That shiny medal belongs to me — it is", ".", "mine" to listOf("my", "me", "ours")),
        Triple("That library book belongs to you — it is", ".", "yours" to listOf("your", "you", "you're")),
        Triple("The green cricket bat belongs to Leo — it is", ".", "his" to listOf("him", "he", "her")),
        Triple("This drawing belongs to Chloe — it is", ".", "hers" to listOf("her", "she", "his")),
        Triple("This yellow raincoat belongs to Maya — it is", ".", "hers" to listOf("her", "she", "theirs")),
        Triple("These football boots belong to us — they are", ".", "ours" to listOf("our", "us", "we")),
        Triple("These cosy scarves belong to us — they are", ".", "ours" to listOf("our", "us", "theirs")),
        Triple("The treehouse belongs to the twins — it is", ".", "theirs" to listOf("their", "they", "them")),
        Triple("Those muddy wellies belong to the campers — they are", ".", "theirs" to listOf("their", "they", "ours"))
    )
    // Strictly ONE determiner per sentence; ordered possessive/number/demonstrative -> quantifiers
    private val determinerSentences = listOf(
        Triple("My fluffy puppy bounded home.", "My", "'My' is a possessive determiner introducing 'puppy'."),
        Triple("Robins visited our cosy garden.", "our", "'our' is a possessive determiner introducing 'garden'."),
        Triple("Three tiny tadpoles swam nearby.", "Three", "Numbers before nouns ('Three') act as determiners!"),
        Triple("Foxes hid inside this hollow oak.", "this", "'this' is a demonstrative determiner introducing 'oak'."),
        Triple("Swimmers crossed those chilly waves.", "those", "'those' is a demonstrative determiner specifying which waves."),
        Triple("Their wooden raft floated smoothly.", "Their", "'Their' is a possessive determiner introducing 'raft'."),
        Triple("Some crisp leaves tumbled down.", "Some", "'Some' is a quantifying determiner introducing 'leaves'."),
        Triple("Both tall oaks swayed gently.", "Both", "'Both' is a determiner specifying the two oaks."),
        Triple("Many cheerful robins sang sweetly.", "Many", "'Many' is a quantifying determiner introducing 'robins'."),
        Triple("Frogs leaped onto every green pad.", "every", "'every' is a determiner introducing the noun 'pad'."),
        Triple("Squirrels gathered several shiny acorns.", "several", "'several' is a quantifying determiner telling how many acorns.")
    )
    // Ordered developmentally: who/which/that -> whose/where/when
    private val relativePronouns = listOf(
        Triple("The baker", "made those warm scones won a prize.", "who" to listOf("which", "whose", "what")),
        Triple("The scientist", "invented the telescope changed astronomy.", "who" to listOf("which", "whose", "what")),
        Triple("The book", "I borrowed from school was thrilling.", "that" to listOf("who", "whose", "whom")),
        Triple("My coat,", "has deep pockets, keeps out the wind.", "which" to listOf("who", "whose", "whom")),
        Triple("The castle,", "stands on a rocky cliff, is 800 years old.", "which" to listOf("who", "whose", "whom")),
        Triple("Our coach,", "trained in Wales, taught us new skills.", "who" to listOf("which", "whose", "what")),
        Triple("That is the boy", "brother plays violin in the orchestra.", "whose" to listOf("who", "which", "whom")),
        Triple("We thanked the neighbour", "dog found our missing ball.", "whose" to listOf("who", "which", "that")),
        Triple("We returned to the cove", "we discovered fossil shells.", "where" to listOf("who", "whose", "which")),
        Triple("I still remember the afternoon", "it snowed in May.", "when" to listOf("who", "whose", "which"))
    )

    fun generatePronounsDeterminers(level: Int, scale: Double, rng: Random): MathQuestion = when (level) {
        1 -> {
            val picked = pickPhased(personalPronouns, scale, rng)
            val (b, a, pair) = picked.value
            clozeMcqQuestion("eng_pronouns_determiners", 1, picked.scale, "Choose the right pronoun to replace the noun!", b, a, pair.first, pair.second, "'${pair.first}' agrees with the noun it replaces.", "$b ${pair.first} $a", rng, actionCue = "Pick PRONOUN")
        }
        2 -> {
            val picked = pickPhased(aVsAnItems, scale, rng)
            val item = picked.value
            MathQuestion(
                id = nextId("eng_pronouns_determiners"),
                categoryId = "eng_pronouns_determiners",
                level = 2,
                relativeScale = picked.scale,
                prompt = "Should this sentence use 'a' or 'an'?",
                englishVisual = EnglishVisual.ClozeSentenceCard(
                    beforeBlank = item.before,
                    afterBlank = item.after
                ),
                inputMode = InputMode.MULTIPLE_CHOICE,
                correctAnswer = item.article,
                choices = listOf("a", "an"),
                explanation = item.rule,
                speechSentence = "${item.before} ${item.article} ${item.after}",
                actionCue = "Pick 'a' or 'an'"
            )
        }
        3 -> {
            val picked = pickPhased(possessiveItems, scale, rng)
            val (b, a, pair) = picked.value
            clozeMcqQuestion("eng_pronouns_determiners", 3, picked.scale, "Choose the possessive pronoun!", b, a, pair.first, pair.second, "'${pair.first}' stands alone as a possessive pronoun.", "$b ${pair.first}$a", rng, actionCue = "Pick PRONOUN")
        }
        4 -> {
            val picked = pickPhased(determinerSentences, scale, rng)
            val (s, target, exp) = picked.value
            tapWordQuestion("eng_pronouns_determiners", 4, picked.scale, "Tap the DETERMINER that introduces the noun!", s, target, exp, actionCue = "Tap the DETERMINER")
        }
        else -> {
            val picked = pickPhased(relativePronouns, scale, rng)
            val (b, a, pair) = picked.value
            clozeMcqQuestion("eng_pronouns_determiners", 5, picked.scale, "Complete the relative clause with the right relative pronoun!", b, a, pair.first, pair.second, "'${pair.first}' introduces this relative clause accurately.", "$b ${pair.first} $a", rng, actionCue = "Pick RELATIVE pronoun")
        }
    }

    // 16. Synonyms & Antonyms (Y2–Y6) — ordered everyday concrete -> Tier-2 academic vocabulary
    private val antonymsEasy = listOf(
        Triple("huge", "tiny", listOf("giant", "large", "tall")),
        Triple("empty", "full", listOf("hollow", "blank", "bare")),
        Triple("noisy", "silent", listOf("loud", "busy", "bright")),
        Triple("rough", "smooth", listOf("bumpy", "sharp", "hard")),
        Triple("brave", "scared", listOf("bold", "strong", "kind")),
        Triple("polite", "rude", listOf("kind", "gentle", "friendly")),
        Triple("shallow", "deep", listOf("low", "flat", "narrow")),
        Triple("ancient", "modern", listOf("old", "dusty", "rusty"))
    )
    private val synonymsEasy = listOf(
        Triple("begin", "start", listOf("finish", "stop", "close")),
        Triple("cold", "chilly", listOf("boiling", "warm", "sunny")),
        Triple("pretty", "lovely", listOf("ugly", "plain", "muddy")),
        Triple("happy", "joyful", listOf("gloomy", "grumpy", "sleepy")),
        Triple("huge", "enormous", listOf("tiny", "short", "narrow")),
        Triple("scared", "frightened", listOf("bold", "cheerful", "relaxed")),
        Triple("clever", "bright", listOf("silly", "sleepy", "slow")),
        Triple("fast", "rapid", listOf("sluggish", "gentle", "quiet"))
    )
    private val upgradeWords = listOf(
        Triple("Sam ran very fast across the muddy pitch.", "ran very fast", "sprinted" to listOf("strolled", "crawled", "dawdled")),
        Triple("Mia felt very happy after winning the badge.", "very happy", "delighted" to listOf("miserable", "anxious", "weary")),
        Triple("“Watch out for the puddle!” said Mum loudly.", "said Mum loudly", "warned Mum" to listOf("mumbled Mum", "whispered Mum", "sighed Mum")),
        Triple("The old floorboards made a loud noise.", "made a loud noise", "creaked" to listOf("gleamed", "melted", "whispered")),
        Triple("The hungry fox looked closely at the chickens.", "looked closely", "peered" to listOf("ignored", "boasted", "wandered")),
        Triple("The puppy ate its dinner very quickly.", "ate its dinner very quickly", "devoured its dinner" to listOf("nibbled its dinner", "ignored its dinner", "spilled its dinner")),
        Triple("The explorer walked slowly up the steep mountain.", "walked slowly", "trudged" to listOf("sprinted", "whispered", "giggled")),
        Triple("A very big wave crashed over the harbour wall.", "very big", "colossal" to listOf("minute", "delicate", "fragile"))
    )
    private val academicPairs = listOf(
        Triple("cautious (synonym)", "careful", listOf("reckless", "bold", "hasty")),
        Triple("generous (antonym)", "selfish", listOf("kind", "helpful", "charitable")),
        Triple("fragile (antonym)", "sturdy", listOf("delicate", "brittle", "weak")),
        Triple("vivid (synonym)", "bright", listOf("dull", "faded", "pale")),
        Triple("peculiar (synonym)", "unusual", listOf("ordinary", "common", "familiar")),
        Triple("reluctant (synonym)", "unwilling", listOf("eager", "keen", "excited")),
        Triple("abundant (antonym)", "scarce", listOf("plentiful", "rich", "overflowing")),
        Triple("opaque (antonym)", "transparent", listOf("cloudy", "muddy", "shadowy"))
    )
    private val nuanceTriples = listOf(
        Triple("cool → cold → ?", "freezing", listOf("mild", "balmy", "cosy")),
        Triple("walk → jog → ?", "sprint", listOf("amble", "stroll", "tiptoe")),
        Triple("annoyed → angry → ?", "furious", listOf("pleased", "peaceful", "relaxed")),
        Triple("warm → hot → ?", "scorching", listOf("freezing", "refreshing", "blustery")),
        Triple("damp → wet → ?", "drenched", listOf("parched", "sunbaked", "cloudless")),
        Triple("whisper → speak → ?", "bellow", listOf("mutter", "murmur", "mumble")),
        Triple("pleased → happy → ?", "ecstatic", listOf("miserable", "exhausted", "uncertain")),
        Triple("small → tiny → ?", "microscopic", listOf("astronomical", "monumental", "colossal"))
    )

    fun generateSynonymsAntonyms(level: Int, scale: Double, rng: Random): MathQuestion = when (level) {
        1 -> {
            val picked = pickPhased(antonymsEasy, scale, rng)
            val (w, ans, dist) = picked.value
            MathQuestion(
                id = nextId("eng_synonyms_antonyms"), categoryId = "eng_synonyms_antonyms", level = 1, relativeScale = picked.scale,
                prompt = "Pick the antonym (opposite)",
                englishVisual = EnglishVisual.HighlightQuoteCard(text = w, badgeLabel = "Find OPPOSITE"),
                inputMode = InputMode.MULTIPLE_CHOICE, correctAnswer = ans, choices = uniqueChoices(ans, dist, 4, rng),
                explanation = "'$ans' is the opposite (antonym) of '$w'.",
                actionCue = "Find OPPOSITE"
            )
        }
        2 -> {
            val picked = pickPhased(synonymsEasy, scale, rng)
            val (w, ans, dist) = picked.value
            MathQuestion(
                id = nextId("eng_synonyms_antonyms"), categoryId = "eng_synonyms_antonyms", level = 2, relativeScale = picked.scale,
                prompt = "Pick a synonym (similar meaning)",
                englishVisual = EnglishVisual.HighlightQuoteCard(text = w, badgeLabel = "Find SYNONYM"),
                inputMode = InputMode.MULTIPLE_CHOICE, correctAnswer = ans, choices = uniqueChoices(ans, dist, 4, rng),
                explanation = "'$ans' has a very similar meaning to '$w'.",
                actionCue = "Find SYNONYM"
            )
        }
        3 -> {
            val picked = pickPhased(upgradeWords, scale, rng)
            val (s, boring, pair) = picked.value
            MathQuestion(
                id = nextId("eng_synonyms_antonyms"), categoryId = "eng_synonyms_antonyms", level = 3, relativeScale = picked.scale,
                prompt = "Upgrade the highlighted words with a more vivid choice",
                englishVisual = EnglishVisual.HighlightQuoteCard(text = s, highlightedSubstring = boring, badgeLabel = "UPGRADE phrase"),
                inputMode = InputMode.MULTIPLE_CHOICE, correctAnswer = pair.first, choices = uniqueChoices(pair.first, pair.second, 4, rng),
                explanation = "'${pair.first}' is a stronger, more vivid way to say '$boring'!",
                actionCue = "UPGRADE phrase"
            )
        }
        4 -> {
            val picked = pickPhased(academicPairs, scale, rng)
            val (cue, ans, dist) = picked.value
            val isAnt = cue.contains("antonym")
            val word = cue.substringBefore(" (")
            val label = if (isAnt) "Find OPPOSITE" else "Find SYNONYM"
            MathQuestion(
                id = nextId("eng_synonyms_antonyms"), categoryId = "eng_synonyms_antonyms", level = 4, relativeScale = picked.scale,
                prompt = "Match the synonym or antonym",
                focusText = if (isAnt) "Choose the ANTONYM (opposite)" else "Choose the SYNONYM (same meaning)",
                englishVisual = EnglishVisual.HighlightQuoteCard(text = word, badgeLabel = label),
                inputMode = InputMode.MULTIPLE_CHOICE, correctAnswer = ans, choices = uniqueChoices(ans, dist, 4, rng),
                explanation = if (isAnt) "'$ans' is an antonym (opposite) of '$word'." else "'$ans' is a synonym of '$word'.",
                actionCue = label
            )
        }
        else -> {
            val picked = pickPhased(nuanceTriples, scale, rng)
            val (scaleText, ans, dist) = picked.value
            val ladderSteps = scaleText.removeSuffix(" → ?").split(" → ").map { it.trim() }
            MathQuestion(
                id = nextId("eng_synonyms_antonyms"), categoryId = "eng_synonyms_antonyms", level = 5, relativeScale = picked.scale,
                prompt = "Complete the shade-of-meaning ladder with the strongest word!",
                englishVisual = EnglishVisual.IntensityScaleCard(
                    stepOne = ladderSteps.getOrElse(0) { "" },
                    stepTwo = ladderSteps.getOrElse(1) { "" },
                    label = "Pick STRONGEST word"
                ),
                inputMode = InputMode.MULTIPLE_CHOICE, correctAnswer = ans, choices = uniqueChoices(ans, dist, 4, rng),
                explanation = "'$ans' is the strongest intensity on this vocabulary ladder!",
                actionCue = "Pick STRONGEST word"
            )
        }
    }

    // 17. Word Families & Etymology (Y3–Y6) — ordered transparent English roots -> Latin/Greek roots
    private val sharedRoots = listOf(
        Triple("play, playful, replay, display", "play", listOf("plan", "plate", "plough")),
        Triple("help, helpful, helpless, helper", "help", listOf("held", "helmet", "hill")),
        Triple("care, careful, careless, caring", "care", listOf("cart", "card", "carve")),
        Triple("friend, friendly, friendship, unfriendly", "friend", listOf("fry", "fridge", "front")),
        Triple("cover, discover, uncover, recovery", "cover", listOf("cough", "corner", "clover")),
        Triple("act, action, actor, reaction", "act", listOf("ache", "acre", "arch")),
        Triple("sign, signal, signature, design", "sign", listOf("sing", "sight", "sink")),
        Triple("solve, solution, dissolve, insoluble", "solve", listOf("solid", "sole", "silver"))
    )
    private val oddWordOut = listOf(
        Triple("Which word does NOT belong to the 'act' family?", "acorn", listOf("action", "actor", "active")),
        Triple("Which word does NOT belong to the 'form' (shape) family?", "forest", listOf("transform", "uniform", "reform")),
        Triple("Which word does NOT belong to the 'sign' family?", "singing", listOf("signature", "signal", "design")),
        Triple("Which word does NOT belong to the 'press' family?", "present", listOf("pressure", "express", "compress")),
        Triple("Which word does NOT belong to the 'port' (carry) family?", "porridge", listOf("transport", "portable", "export")),
        Triple("Which word does NOT belong to the 'vis' (see) family?", "violin", listOf("visible", "vision", "visitor")),
        Triple("Which word does NOT belong to the 'spect' (look) family?", "spider", listOf("inspect", "spectator", "respect")),
        Triple("Which word does NOT belong to the 'struct' (build) family?", "string", listOf("structure", "construct", "instruct"))
    )
    private val latinGreekRoots = listOf(
        Triple("cent (century, centimetre)", "hundred", listOf("ten", "thousand", "three")),
        Triple("aqua (aquarium, aquatic)", "water", listOf("fire", "light", "sound")),
        Triple("tele (telephone, telescope)", "far away", listOf("tiny", "inside", "fast")),
        Triple("photo (photograph, photosynthesis)", "light", listOf("water", "sound", "heat")),
        Triple("bio (biology, biography)", "life", listOf("earth", "star", "stone")),
        Triple("geo (geography, geology)", "earth", listOf("sky", "water", "wind")),
        Triple("phon (telephone, phonics)", "sound", listOf("light", "time", "shape")),
        Triple("port (transport, portable)", "carry", listOf("write", "look", "heat")),
        Triple("scrib / script (describe, postscript)", "write", listOf("speak", "swim", "cut")),
        Triple("chron (chronological, synchronise)", "time", listOf("colour", "shape", "sound"))
    )
    private val wordClassShifts = listOf(
        Triple("Turn the noun 'friend' into an ADJECTIVE:", "friendly", listOf("friendship", "befriend", "friends")),
        Triple("Turn the adjective 'dark' into a NOUN:", "darkness", listOf("darken", "darkly", "darker")),
        Triple("Turn the noun 'danger' into an ADJECTIVE:", "dangerous", listOf("endanger", "dangerously", "dangers")),
        Triple("Turn the noun 'beauty' into an ADJECTIVE:", "beautiful", listOf("beautify", "beautifully", "beauties")),
        Triple("Turn the verb 'invent' into a NOUN:", "invention", listOf("inventive", "invented", "inventing")),
        Triple("Turn the verb 'create' into a NOUN:", "creation", listOf("creative", "creatively", "created")),
        Triple("Turn the verb 'decide' into a NOUN:", "decision", listOf("decisive", "decided", "deciding")),
        Triple("Turn the adjective 'active' into a VERB:", "activate", listOf("activity", "actively", "action")),
        // Year 5 DfE Appendix 2: converting nouns/adjectives into verbs using -ate, -ise, -ify
        Triple("Turn the noun 'fossil' into a VERB:", "fossilise", listOf("fossils", "fossilised", "fossiling")),
        Triple("Turn the adjective 'solid' into a VERB:", "solidify", listOf("solidly", "solidity", "solids")),
        Triple("Turn the noun 'pollen' into a VERB:", "pollinate", listOf("polleny", "pollens", "pollenish")),
        Triple("Turn the noun 'glory' into a VERB:", "glorify", listOf("glorious", "gloriously", "glories"))
    )
    private val decodeFromRoots = listOf(
        Triple("Using 'tri' (three) + 'cycle' (wheel), what does 'tricycle' mean?", "A vehicle with three wheels", listOf("A fast sailboat on open water", "Two tall bicycles joined together", "A circus bike with one wheel")),
        Triple("Using 'tele' (far) + 'scope' (look), what is a 'telescope'?", "An instrument for viewing distant stars", listOf("A small magnifying lens for tiny insects", "A loud brass musical instrument for bands", "A pocket compass for reading paper maps")),
        Triple("Using 'micro' (tiny) + 'scope' (look), what is a 'microscope'?", "A tool for looking at tiny things", listOf("A tiny portable battery-powered radio", "A rolled map showing bright night stars", "A tall wooden speaker for loud music")),
        Triple("Using 'therm' (heat) + 'meter' (measure), what is a 'thermometer'?", "A tool that measures temperature", listOf("A tall clock that chimes each hour", "A kitchen scale for weighing flour", "A wooden ruler for drawing straight lines")),
        Triple("Using 'auto' (self) + 'graph' (write), what is an 'autograph'?", "Someone's own handwritten signature", listOf("A bright picture of a fast racing car", "A tall colourful bar chart for maths", "A sleek passenger train on new tracks")),
        Triple("Using 'bio' (life) + 'graph' (write), what is a 'biography'?", "A written account of someone's life", listOf("A detailed drawing of garden plants", "A neat numbered list of British rivers", "A rhyming poem about stormy weather")),
        Triple("Using 'aqua' (water) + 'duct' (lead), what is an 'aqueduct'?", "A channel built to carry water", listOf("A tall wooden bridge for trains", "A heavy diving helmet for divers", "A spinning brass weather vane")),
        Triple("Using 'sub' (under) + 'terr' (earth), what does 'subterranean' mean?", "Underground", listOf("Floating high", "Inside rivers", "Ancient stone"))
    )

    fun generateWordFamilies(level: Int, scale: Double, rng: Random): MathQuestion = when (level) {
        1 -> {
            val picked = pickPhased(sharedRoots, scale, rng)
            val (family, root, dist) = picked.value
            MathQuestion(
                id = nextId("eng_word_families"), categoryId = "eng_word_families", level = 1, relativeScale = picked.scale,
                prompt = "What is the shared root word in this word family?",
                englishVisual = EnglishVisual.HighlightQuoteCard(text = family, badgeLabel = "Find ROOT word"),
                inputMode = InputMode.MULTIPLE_CHOICE, correctAnswer = root, choices = uniqueChoices(root, dist, 4, rng),
                explanation = "All four words grow from the root word '$root'.",
                actionCue = "Find ROOT word"
            )
        }
        2 -> {
            val picked = pickPhased(oddWordOut, scale, rng)
            val (itemPrompt, odd, siblings) = picked.value
            MathQuestion(
                id = nextId("eng_word_families"), categoryId = "eng_word_families", level = 2, relativeScale = picked.scale,
                prompt = "Find the odd word out of the word family",
                focusText = itemPrompt,
                inputMode = InputMode.MULTIPLE_CHOICE, correctAnswer = odd, choices = uniqueChoices(odd, siblings, 4, rng),
                explanation = "'$odd' looks similar at the start, but does not share the same root meaning!"
            )
        }
        3 -> {
            val picked = pickPhased(latinGreekRoots, scale, rng)
            val (rootHint, meaning, dist) = picked.value
            MathQuestion(
                id = nextId("eng_word_families"), categoryId = "eng_word_families", level = 3, relativeScale = picked.scale,
                prompt = "What does this Latin or Greek root mean?",
                englishVisual = EnglishVisual.HighlightQuoteCard(text = rootHint, badgeLabel = "Root MEANING"),
                inputMode = InputMode.MULTIPLE_CHOICE, correctAnswer = meaning, choices = uniqueChoices(meaning, dist, 4, rng),
                explanation = "The root in '$rootHint' means '$meaning'!",
                actionCue = "Root MEANING"
            )
        }
        4 -> {
            val picked = pickPhased(wordClassShifts, scale, rng)
            val (itemPrompt, ans, dist) = picked.value
            MathQuestion(
                id = nextId("eng_word_families"), categoryId = "eng_word_families", level = 4, relativeScale = picked.scale,
                prompt = "Change the word class using a suffix",
                focusText = itemPrompt,
                inputMode = InputMode.MULTIPLE_CHOICE, correctAnswer = ans, choices = uniqueChoices(ans, dist, 4, rng),
                explanation = "'$ans' is formed by adding a suffix to shift the word class."
            )
        }
        else -> {
            val picked = pickPhased(decodeFromRoots, scale, rng)
            val (itemPrompt, ans, dist) = picked.value
            MathQuestion(
                id = nextId("eng_word_families"), categoryId = "eng_word_families", level = 5, relativeScale = picked.scale,
                prompt = "Decode the word meaning from its roots",
                focusText = itemPrompt,
                inputMode = InputMode.MULTIPLE_CHOICE, correctAnswer = ans, choices = uniqueChoices(ans, dist, 4, rng),
                explanation = "Breaking unfamiliar words into Greek/Latin roots unlocks their meaning!"
            )
        }
    }

    // 18. Similes, Metaphors & Figurative Language (Y4–Y6)
    private val similes = listOf(
        Triple("As brave as a", ".", "lion" to listOf("feather", "pebble", "cloud")),
        Triple("Her hands were as cold as", ".", "ice" to listOf("toast", "sunshine", "lava")),
        Triple("He was as quiet as a", "in the library.", "mouse" to listOf("trumpet", "drum", "storm")),
        Triple("The gymnast was as light as a", ".", "feather" to listOf("boulder", "tractor", "whale")),
        Triple("The sprinter shot off like a", ".", "rocket" to listOf("snail", "anchor", "pillow")),
        Triple("She swam like a", "through the pool.", "dolphin" to listOf("brick", "tree", "cushion")),
        Triple("The fresh snow sparkled like", ".", "diamonds" to listOf("mud", "thunder", "coal")),
        Triple("The baby's cheek was as soft as", ".", "velvet" to listOf("gravel", "iron", "cactus"))
    )
    // Balanced interleaved mix of Similes & Metaphors (simple -> poetic) so every difficulty band includes both
    private val metaphorsVsSimiles = listOf(
        Triple("The kitten was as playful as a bouncing rubber ball.", "Simile", "Uses 'as ... as' — a classic simile!"),
        Triple("A thick white blanket of snow covered the hills.", "Metaphor", "Calls the snow a 'blanket' directly — that's a metaphor!"),
        Triple("The frosty grass crunched like crisp biscuits.", "Simile", "Uses 'like' to compare frosty grass to biscuits — a simile!"),
        Triple("The classroom was a bustling beehive.", "Metaphor", "Says the classroom WAS a beehive directly (no 'like' or 'as')."),
        Triple("Her laughter was as bright as morning bells.", "Simile", "Uses 'as ... as' to make a comparison — that's a simile!"),
        Triple("His heart was a pounding drum before the race.", "Metaphor", "Compares heart to drum directly without 'like' or 'as'."),
        Triple("The river wound through the valley like a silver ribbon.", "Simile", "Uses 'like' to compare the river to a silver ribbon — a simile!"),
        Triple("The moon was a glowing silver coin in the sky.", "Metaphor", "Directly calls the moon a silver coin — a metaphor!"),
        Triple("The golden leaves drifted down like tiny parachutes.", "Simile", "Uses 'like' to compare leaves to parachutes — a simile!"),
        Triple("Her voice was velvet in the quiet theatre.", "Metaphor", "Directly calls her voice 'velvet' without 'like' or 'as' — a metaphor!")
    )
    private val personifAllit = listOf(
        Triple("The daffodils danced happily in the spring breeze.", "Personification", "Daffodils cannot literally dance — that's personification!"),
        Triple("Silver snakes slithered silently through the sand.", "Alliteration", "Repeats the 's' sound at the start of nearby words."),
        Triple("The angry wind howled and rattled the shutters.", "Personification", "Gives the wind human feelings ('angry') and actions."),
        Triple("Busy bumblebees buzzed beside the bluebells.", "Alliteration", "Repeats the 'b' sound at the start of words."),
        Triple("The tired old engine coughed and groaned up the hill.", "Personification", "Gives the engine human actions ('coughed', 'groaned')."),
        Triple("Clever crabs crept carefully across the cove.", "Alliteration", "Repeats the 'c' sound across nearby words."),
        Triple("The mischievous waves tugged at our boots.", "Personification", "Describes waves as 'mischievous' and tugging like a person."),
        Triple("Wide wooden wagons wobbled down the way.", "Alliteration", "Repeats the 'w' sound at the start of nearby words."),
        Triple("The stubborn sun refused to peek behind the clouds.", "Personification", "Gives the sun a human attitude ('stubborn', 'refused')."),
        Triple("Plump puffins perched peacefully on the peak.", "Alliteration", "Repeats the 'p' sound at the start of nearby words.")
    )
    private val idioms = listOf(
        Triple("Piece of cake", "Very easy to do", listOf("Time for a birthday", "Very difficult", "Missing a slice")),
        Triple("Raining cats and dogs", "Raining very heavily", listOf("Pets playing outside", "A sunny afternoon", "Light misty drizzle")),
        Triple("Break a leg!", "Good luck!", listOf("Run very slowly", "Be careful on ice", "Take a long nap")),
        Triple("Spill the beans", "Give away a secret", listOf("Drop your dinner", "Plant a garden", "Cook some soup")),
        Triple("Cost an arm and a leg", "Be very expensive", listOf("Be completely free", "Need a plaster", "Fit inside a pocket")),
        Triple("Let the cat out of the bag", "Reveal a surprise by mistake", listOf("Feed a hungry kitten", "Unpack a rucksack", "Open the front door")),
        Triple("Hit the sack", "Go to bed and sleep", listOf("Tidy the shed", "Play football", "Carry a heavy bag")),
        Triple("Under the weather", "Feeling slightly unwell", listOf("Standing without a coat", "Watching clouds", "Flying a kite")),
        Triple("Once in a blue moon", "Very rarely", listOf("Every Monday morning", "Only in winter", "Under the sea")),
        Triple("Bite the bullet", "Face a tricky task bravely", listOf("Eat crunchy toast", "Drop a pebble", "Run away quickly"))
    )
    private val literaryEffects = listOf(
        Triple("The fireworks went BANG and WHOOSH in the sky!", "Onomatopoeia", "Words that imitate real sounds (bang, whoosh, splash)."),
        Triple("Her smile was as warm as summer sunshine.", "Simile", "Compares two things using 'as ... as' or 'like'."),
        Triple("I have a million tonnes of homework tonight!", "Hyperbole", "Deliberate wild exaggeration for dramatic effect."),
        Triple("The sausages SIZZLED and POPPED in the pan.", "Onomatopoeia", "'Sizzled' and 'popped' imitate real sounds."),
        Triple("The icy road shone like polished glass.", "Simile", "Uses 'like' to compare the road to polished glass."),
        Triple("The calm lake was a giant mirror beneath the peaks.", "Metaphor", "Directly calls the lake a mirror — a metaphor!"),
        Triple("My rucksack weighed a thousand kilograms!", "Hyperbole", "Extreme exaggeration for effect — that's hyperbole!"),
        Triple("Dry twigs CRACKLED and SNAPPED underfoot.", "Onomatopoeia", "'Crackled' and 'snapped' imitate the real sound of twigs."),
        Triple("I have told you a billion times to tie your laces!", "Hyperbole", "Wild exaggeration ('a billion times') for comic emphasis."),
        Triple("Time is a thief that steals the afternoon.", "Metaphor", "Directly calls time a thief without 'like' or 'as'.")
    )

    fun generateFigurativeLanguage(level: Int, scale: Double, rng: Random): MathQuestion = when (level) {
        1 -> {
            val picked = pickPhased(similes, scale, rng)
            val (b, a, pair) = picked.value
            clozeMcqQuestion("eng_figurative_language", 1, picked.scale, "Complete the simile!", b, a, pair.first, pair.second, "Similes compare two things using 'like' or 'as'.", "$b ${pair.first} $a", rng, actionCue = "Complete SIMILE")
        }
        2 -> {
            val picked = pickPhased(metaphorsVsSimiles, scale, rng)
            val (quote, ans, exp) = picked.value
            MathQuestion(
                id = nextId("eng_figurative_language"), categoryId = "eng_figurative_language", level = 2, relativeScale = picked.scale,
                prompt = "Is this line a METAPHOR or a SIMILE?",
                englishVisual = EnglishVisual.HighlightQuoteCard(text = quote, badgeLabel = "METAPHOR or SIMILE?"),
                inputMode = InputMode.MULTIPLE_CHOICE, correctAnswer = ans,
                choices = listOf("Metaphor", "Simile"),
                explanation = exp,
                actionCue = "METAPHOR or SIMILE?"
            )
        }
        3 -> {
            val picked = pickPhased(personifAllit, scale, rng)
            val (quote, ans, exp) = picked.value
            MathQuestion(
                id = nextId("eng_figurative_language"), categoryId = "eng_figurative_language", level = 3, relativeScale = picked.scale,
                prompt = "Spot the figurative technique!",
                englishVisual = EnglishVisual.HighlightQuoteCard(text = quote, badgeLabel = "Spot TECHNIQUE"),
                inputMode = InputMode.MULTIPLE_CHOICE, correctAnswer = ans,
                choices = listOf("Personification", "Alliteration", "Simile", "Metaphor"),
                explanation = exp,
                actionCue = "Spot TECHNIQUE"
            )
        }
        4 -> {
            val picked = pickPhased(idioms, scale, rng)
            val (idiom, meaning, dist) = picked.value
            MathQuestion(
                id = nextId("eng_figurative_language"), categoryId = "eng_figurative_language", level = 4, relativeScale = picked.scale,
                prompt = "What does this British idiom actually mean?",
                englishVisual = EnglishVisual.HighlightQuoteCard(text = "“$idiom”", badgeLabel = "Idiom MEANING"),
                inputMode = InputMode.MULTIPLE_CHOICE, correctAnswer = meaning, choices = uniqueChoices(meaning, dist, 4, rng),
                explanation = "The idiom '$idiom' means '$meaning'.",
                actionCue = "Idiom MEANING"
            )
        }
        else -> {
            val picked = pickPhased(literaryEffects, scale, rng)
            val (quote, ans, exp) = picked.value
            MathQuestion(
                id = nextId("eng_figurative_language"), categoryId = "eng_figurative_language", level = 5, relativeScale = picked.scale,
                prompt = "Identify the literary device used by the author!",
                englishVisual = EnglishVisual.HighlightQuoteCard(text = quote, badgeLabel = "Spot DEVICE"),
                inputMode = InputMode.MULTIPLE_CHOICE, correctAnswer = ans,
                choices = listOf("Onomatopoeia", "Hyperbole", "Simile", "Metaphor"),
                explanation = exp,
                actionCue = "Spot DEVICE"
            )
        }
    }

    // 19. Formal vs Informal & Standard English (Y4–Y6)
    private val standardVerbs = listOf(
        Triple("We", "excited about the school trip.", "were" to listOf("was", "is", "be")),
        Triple("You", "brilliant in the play!", "were" to listOf("was", "am", "be")),
        Triple("Those puppies", "chasing autumn leaves.", "were" to listOf("was", "is", "be")),
        Triple("I", "all of my maths homework already.", "did" to listOf("done", "doed", "doing")),
        Triple("They", "to the museum last week.", "went" to listOf("gone", "goed", "going")),
        Triple("He", "a huge rainbow over the hill.", "saw" to listOf("seen", "seed", "seeing")),
        Triple("She has", "a wonderful dragon in art.", "drawn" to listOf("drew", "drawed", "drawing")),
        Triple("We have", "three chapters of the novel.", "written" to listOf("wrote", "writ", "writing"))
    )
    private val doubleNegatives = listOf(
        Triple("Choose the Standard English sentence:", "I haven't got any stickers left.", listOf("I haven't got no stickers left.", "I ain't got no stickers left.", "I don't have none stickers.")),
        Triple("Choose the Standard English sentence:", "We didn't go anywhere on Sunday.", listOf("We didn't go nowhere on Sunday.", "We never went nowhere on Sunday.", "We didn't never go nowhere.")),
        Triple("Choose the Standard English sentence:", "I didn't tell anybody the secret.", listOf("I didn't tell nobody the secret.", "I never told nobody nothing.", "I ain't told nobody the secret.")),
        Triple("Choose the Standard English sentence:", "She couldn't find her umbrella anywhere.", listOf("She couldn't find her umbrella nowhere.", "She couldn't never find no umbrella.", "She didn't find no umbrella nowhere.")),
        Triple("Choose the Standard English sentence:", "There wasn't anyone waiting at the gate.", listOf("There wasn't nobody waiting at the gate.", "There weren't nobody waiting at the gate.", "There wasn't no one not waiting.")),
        Triple("Choose the Standard English sentence:", "Nobody saw anything in the fog.", listOf("Nobody didn't see nothing in the fog.", "Nobody saw nothing in the fog.", "Anybody didn't see nothing.")),
        Triple("Choose the Standard English sentence:", "He has never broken any rules.", listOf("He hasn't never broken no rules.", "He never broke no rules.", "He ain't broken no rules.")),
        Triple("Choose the Standard English sentence:", "Nothing can stop our team today.", listOf("Nothing can't stop our team today.", "Nothing won't never stop our team.", "Not nothing can't stop our team.")),
        Triple("Choose the Standard English sentence:", "She could hardly hear the whisper.", listOf("She couldn't hardly hear nothing.", "She didn't never hear nothing.", "She can't never hear no whisper.")),
        Triple("Choose the Standard English sentence:", "We have scarcely any paint left.", listOf("We haven't scarcely got no paint left.", "We don't have no paint scarcely.", "We haven't got none paint left."))
    )
    private val formalVocab = listOf(
        Triple("say sorry", "apologise", listOf("shrug", "mumble", "dodge")),
        Triple("give back", "return", listOf("chuck back", "swap", "drop")),
        Triple("help out", "assist", listOf("pitch in", "chip in", "tag along")),
        Triple("tell", "inform", listOf("chat", "gossip", "blab")),
        Triple("ask for", "request", listOf("nag for", "bug for", "grab")),
        Triple("find out", "discover", listOf("chill out", "hang on", "bump into")),
        Triple("get better", "recover", listOf("perk up", "bounce back", "chill")),
        Triple("check out", "examine", listOf("peek at", "glance", "pop by")),
        Triple("look into", "investigate", listOf("nose around", "snoop", "peek")),
        Triple("put off", "postpone", listOf("bin it", "skip", "chuck"))
    )
    private val formalToneSentences = listOf(
        Triple("Which greeting is most appropriate for a formal letter to Mrs Patel?", "Dear Mrs Patel,", listOf("Heya Patel!", "Hiya mate,", "What's up Mrs P,")),
        Triple("Which sentence is written in the most FORMAL register?", "We would be most grateful if you could attend.", listOf("Come along if you fancy it!", "You're coming to the party, aren't you?", "Pop in later, it'll be awesome!")),
        Triple("Which sentence is the most INFORMAL?", "Fancy grabbing a quick snack after footie?", listOf("Refreshments will be served following the match.", "Pupils may collect their lunchboxes at noon.", "Please ensure water bottles are labelled clearly.")),
        Triple("Which sentence is written in the most FORMAL register?", "Passengers are kindly advised to stand clear of the doors.", listOf("Oi, step back from the doors right now!", "You'll move back from the doors, won't you?", "Don't lean on the doors, alright?")),
        Triple("Which sentence uses Standard English (formal) rather than slang?", "We observed several remarkable specimens in the pond.", listOf("We spotted loads of wicked pond creatures.", "There were bare cool bugs in the water.", "Me and Sam saw tons of ace stuff.")),
        Triple("Which sentence uses the most FORMAL tone for a school report?", "The experiment demonstrated a clear increase in speed.", listOf("The test totally showed it went way faster!", "Loads of stuff sped up like crazy, didn't it?", "It zoomed super quick in the end.")),
        Triple("Which sentence is the most INFORMAL?", "Hang on — you're not leaving already, are you?", listOf("Please remain seated until the bell rings.", "Visitors are kindly requested to sign in.", "The headteacher will address the hall shortly.")),
        Triple("Which sentence uses an INFORMAL question tag?", "That match was exciting, wasn't it?", listOf("The match concluded at four o'clock.", "Spectators applauded the winning team.", "Both squads demonstrated admirable sportsmanship.")),
        Triple("Which closing suits a formal letter beginning 'Dear Sir or Madam'?", "Yours faithfully,", listOf("See ya soon!", "Lots of love,", "Catch you later,")),
        Triple("Which closing suits a formal letter addressed to 'Dear Mr Evans'?", "Yours sincerely,", listOf("Yours faithfully,", "Cheers mate,", "Speak soon,"))
    )
    private val subjunctiveItems = listOf(
        Triple("If I", "the headteacher, I would add a pond.", "were" to listOf("was", "am", "be")),
        Triple("I wish it", "sunny enough for a picnic today.", "were" to listOf("was", "is", "be")),
        Triple("If the weather", "calmer, we would sail across.", "were" to listOf("was", "is", "are")),
        Triple("If she", "to arrive early, please welcome her.", "were" to listOf("was", "is", "are")),
        Triple("It is essential that he", "on time for the concert.", "be" to listOf("is", "was", "are")),
        Triple("The council insists that every cyclist", "a helmet.", "wear" to listOf("wears", "wearing", "wore")),
        Triple("The captain demanded that the crew", "silent.", "remain" to listOf("remains", "remaining", "remained")),
        Triple("The judge recommended that the winner", "a trophy.", "receive" to listOf("receives", "receiving", "received")),
        Triple("The committee requested that she", "the opening speech.", "deliver" to listOf("delivers", "delivering", "delivered")),
        Triple("Were they", "arrive before dusk, light the lantern.", "to" to listOf("for", "at", "by"))
    )

    fun generateFormalInformal(level: Int, scale: Double, rng: Random): MathQuestion = when (level) {
        1 -> {
            val picked = pickPhased(standardVerbs, scale, rng)
            val (b, a, pair) = picked.value
            clozeMcqQuestion("eng_formal_informal", 1, picked.scale, "Choose the Standard English verb!", b, a, pair.first, pair.second, "Standard English uses '${pair.first}' here.", "$b ${pair.first} $a", rng, actionCue = "Pick STANDARD verb")
        }
        2 -> {
            val picked = pickPhased(doubleNegatives, scale, rng)
            val (itemPrompt, ans, dist) = picked.value
            MathQuestion(
                id = nextId("eng_formal_informal"), categoryId = "eng_formal_informal", level = 2, relativeScale = picked.scale,
                prompt = "Check for Standard English",
                focusText = itemPrompt,
                inputMode = InputMode.MULTIPLE_CHOICE,
                correctAnswer = ans, choices = uniqueChoices(ans, dist, 4, rng),
                explanation = "Avoid double negatives (like 'haven't got no') in Standard English!"
            )
        }
        3 -> {
            val picked = pickPhased(formalVocab, scale, rng)
            val (informal, formal, dist) = picked.value
            MathQuestion(
                id = nextId("eng_formal_informal"), categoryId = "eng_formal_informal", level = 3, relativeScale = picked.scale,
                prompt = "Pick the formal equivalent",
                englishVisual = EnglishVisual.HighlightQuoteCard(text = informal, badgeLabel = "Pick FORMAL word"),
                inputMode = InputMode.MULTIPLE_CHOICE, correctAnswer = formal, choices = uniqueChoices(formal, dist, 4, rng),
                explanation = "'$formal' is the formal verb equivalent of '$informal'.",
                actionCue = "Pick FORMAL word"
            )
        }
        4 -> {
            val picked = pickPhased(formalToneSentences, scale, rng)
            val (itemPrompt, ans, dist) = picked.value
            MathQuestion(
                id = nextId("eng_formal_informal"), categoryId = "eng_formal_informal", level = 4, relativeScale = picked.scale,
                prompt = "Match the formal or informal tone",
                focusText = itemPrompt,
                inputMode = InputMode.MULTIPLE_CHOICE,
                correctAnswer = ans, choices = uniqueChoices(ans, dist, 4, rng),
                explanation = "Formal tone avoids contractions, slang, and casual question tags."
            )
        }
        else -> {
            val picked = pickPhased(subjunctiveItems, scale, rng)
            val (b, a, pair) = picked.value
            clozeMcqQuestion("eng_formal_informal", 5, picked.scale, "Complete the formal subjunctive verb form!", b, a, pair.first, pair.second, "The formal subjunctive uses 'were' (for wishes/if) or the base verb ('be', 'wear').", "$b ${pair.first} $a", rng, actionCue = "Pick SUBJUNCTIVE")
        }
    }
}
