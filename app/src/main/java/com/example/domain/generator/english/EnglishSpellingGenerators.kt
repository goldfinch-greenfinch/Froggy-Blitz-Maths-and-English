package com.example.domain.generator.english

import com.example.domain.generator.english.EnglishGenHelpers.audioSpellingQuestion
import com.example.domain.generator.english.EnglishGenHelpers.clozeMcqQuestion
import com.example.domain.generator.english.EnglishGenHelpers.letterScrambleQuestion
import com.example.domain.generator.english.EnglishGenHelpers.missingLettersQuestion
import com.example.domain.generator.english.EnglishGenHelpers.nextId
import com.example.domain.generator.english.EnglishGenHelpers.pick
import com.example.domain.generator.english.EnglishGenHelpers.tapWordQuestion
import com.example.domain.generator.english.EnglishGenHelpers.uniqueChoices
import com.example.domain.model.EnglishVisual
import com.example.domain.model.InputMode
import com.example.domain.model.MathQuestion
import kotlin.random.Random

/**
 * Strand 2: Spelling Rules & Statutory Word Lists (Categories 6–12, DfE Appendix 1, Years 1–6).
 */
object EnglishSpellingGenerators {

    // 6. Plurals & Verb Endings (-s, -es, -ies, -ed, -ing)
    private data class InflectItem(val base: String, val form: String, val distractors: List<String>, val rule: String)
    private val pluralSEs = listOf(
        InflectItem("box", "boxes", listOf("boxs", "boxies", "boxses"), "Words ending in -x add -es."),
        InflectItem("bush", "bushes", listOf("bushs", "bushies", "bushess"), "Words ending in -sh add -es."),
        InflectItem("bench", "benches", listOf("benchs", "benchies", "benchess"), "Words ending in -ch add -es."),
        InflectItem("bus", "buses", listOf("buss", "busies", "busess"), "Words ending in -s add -es."),
        InflectItem("fox", "foxes", listOf("foxs", "foxies", "foxses"), "Words ending in -x add -es."),
        InflectItem("frog", "frogs", listOf("froges", "frogies", "froggs"), "Most nouns just add -s."),
        InflectItem("glass", "glasses", listOf("glasss", "glasies", "glassies"), "Words ending in -ss add -es.")
    )
    private val pluralIes = listOf(
        InflectItem("baby", "babies", listOf("babys", "babyes", "babeys"), "Consonant + y changes to -ies."),
        InflectItem("story", "stories", listOf("storys", "storyes", "storeis"), "Consonant + y changes to -ies."),
        InflectItem("puppy", "puppies", listOf("puppys", "puppyes", "pupies"), "Consonant + y changes to -ies."),
        InflectItem("city", "cities", listOf("citys", "cityes", "citties"), "Consonant + y changes to -ies."),
        InflectItem("berry", "berries", listOf("berrys", "berryes", "beries"), "Consonant + y changes to -ies."),
        InflectItem("monkey", "monkeys", listOf("monkies", "monkeyes", "monkeies"), "Vowel + y just adds -s!")
    )
    private val dropEIngEd = listOf(
        InflectItem("bake + ing", "baking", listOf("bakeing", "bakking", "bakeed"), "Drop the silent 'e' before adding -ing."),
        InflectItem("smile + ing", "smiling", listOf("smileing", "smilling", "smyleing"), "Drop the silent 'e' before adding -ing."),
        InflectItem("dance + ed", "danced", listOf("danceed", "dancced", "dancd"), "Just add -d when a word ends in silent 'e'."),
        InflectItem("make + ing", "making", listOf("makeing", "makking", "makng"), "Drop the silent 'e' before adding -ing."),
        InflectItem("hope + ed", "hoped", listOf("hopeed", "hopped", "hopd"), "Drop the silent 'e' and add -ed (not hopped!)."),
        InflectItem("ride + ing", "riding", listOf("rideing", "ridding", "ryding"), "Drop the silent 'e' before adding -ing.")
    )
    private val doubleConsonant = listOf(
        InflectItem("hop + ing", "hopping", listOf("hoping", "hopeing", "hoppng"), "Short vowel + 1 consonant: double the p!"),
        InflectItem("run + ing", "running", listOf("runing", "runng", "runneing"), "Short vowel + 1 consonant: double the n!"),
        InflectItem("stop + ed", "stopped", listOf("stoped", "stopt", "stopeed"), "Short vowel + 1 consonant: double the p!"),
        InflectItem("clap + ed", "clapped", listOf("claped", "clapt", "clapeed"), "Short vowel + 1 consonant: double the p!"),
        InflectItem("swim + ing", "swimming", listOf("swiming", "swimeing", "swimmng"), "Short vowel + 1 consonant: double the m!"),
        InflectItem("plan + ed", "planned", listOf("planed", "plant", "plannd"), "Short vowel + 1 consonant: double the n!")
    )
    private val irregularPlurals = listOf(
        InflectItem("child", "children", listOf("childs", "childes", "childrens"), "'child' has the irregular plural 'children'."),
        InflectItem("mouse", "mice", listOf("mouses", "mices", "mousies"), "'mouse' becomes 'mice' in the plural."),
        InflectItem("wolf", "wolves", listOf("wolfs", "wolfes", "wolvies"), "Words ending in -f often change to -ves."),
        InflectItem("leaf", "leaves", listOf("leafs", "leafes", "leavs"), "Change -f to -ves: leaf → leaves."),
        InflectItem("tooth", "teeth", listOf("tooths", "toothes", "teeths"), "'tooth' has the irregular plural 'teeth'."),
        InflectItem("sheep", "sheep", listOf("sheeps", "sheepes", "shoop"), "'sheep' stays the same in the plural!"),
        InflectItem("knife", "knives", listOf("knifes", "knifves", "knive"), "Change -fe to -ves: knife → knives.")
    )

    fun generatePluralsInflections(level: Int, scale: Double, rng: Random): MathQuestion {
        val (prompt, list) = when (level) {
            1 -> "What is the correct plural?" to pluralSEs
            2 -> "Turn this noun into its plural!" to pluralIes
            3 -> "Build the verb ending carefully!" to dropEIngEd
            4 -> "Watch the short vowel! Choose the right spelling:" to doubleConsonant
            else -> "Choose the correct plural for this tricky noun!" to irregularPlurals
        }
        val item = pick(list, rng)
        return MathQuestion(
            id = nextId("eng_plurals_inflections"),
            categoryId = "eng_plurals_inflections",
            level = level,
            relativeScale = scale,
            prompt = prompt,
            englishVisual = EnglishVisual.HighlightQuoteCard(
                text = item.base,
                badgeLabel = if (level in 3..4) "Verb Ending" else "Plural Rule"
            ),
            inputMode = InputMode.MULTIPLE_CHOICE,
            correctAnswer = item.form,
            choices = uniqueChoices(item.form, item.distractors, 4, rng),
            explanation = item.rule,
            speechText = item.form
        )
    }

    // 7. Prefixes & Root Words (Y1–Y4)
    private data class PrefixItem(val prefix: String, val root: String, val result: String, val meaning: String, val wrongPrefixes: List<String>)
    private val prefixL1 = listOf(
        PrefixItem("un", "happy", "unhappy", "not happy", listOf("dis", "re", "pre")),
        PrefixItem("un", "kind", "unkind", "not kind", listOf("dis", "mis", "sub")),
        PrefixItem("un", "lock", "unlock", "open a lock", listOf("dis", "re", "in")),
        PrefixItem("dis", "agree", "disagree", "not agree", listOf("un", "re", "pre")),
        PrefixItem("dis", "appear", "disappear", "vanish from sight", listOf("un", "mis", "im")),
        PrefixItem("dis", "obey", "disobey", "refuse to obey", listOf("un", "re", "il"))
    )
    private val prefixL2 = listOf(
        PrefixItem("mis", "behave", "misbehave", "behave badly", listOf("re", "pre", "un")),
        PrefixItem("mis", "spell", "misspell", "spell wrongly", listOf("dis", "pre", "sub")),
        PrefixItem("re", "build", "rebuild", "build again", listOf("mis", "dis", "un")),
        PrefixItem("re", "play", "replay", "play again", listOf("mis", "un", "in")),
        PrefixItem("pre", "heat", "preheat", "heat before baking", listOf("re", "mis", "dis")),
        PrefixItem("pre", "view", "preview", "see before it opens", listOf("mis", "un", "dis"))
    )
    private val prefixL3 = listOf(
        PrefixItem("im", "possible", "impossible", "not possible (before p/m)", listOf("in", "il", "ir")),
        PrefixItem("im", "patient", "impatient", "not patient (before p)", listOf("in", "il", "ir")),
        PrefixItem("il", "legal", "illegal", "against the law (before l)", listOf("in", "im", "ir")),
        PrefixItem("il", "logical", "illogical", "not logical (before l)", listOf("in", "im", "ir")),
        PrefixItem("ir", "regular", "irregular", "not regular (before r)", listOf("in", "im", "il")),
        PrefixItem("ir", "responsible", "irresponsible", "not responsible (before r)", listOf("in", "im", "il")),
        PrefixItem("in", "correct", "incorrect", "not correct", listOf("im", "il", "ir"))
    )
    private val prefixL4 = listOf(
        PrefixItem("sub", "marine", "submarine", "under the sea", listOf("super", "inter", "auto")),
        PrefixItem("inter", "national", "international", "between nations", listOf("sub", "auto", "anti")),
        PrefixItem("super", "market", "supermarket", "huge food shop", listOf("sub", "anti", "inter")),
        PrefixItem("auto", "biography", "autobiography", "life story written by yourself", listOf("sub", "inter", "anti")),
        PrefixItem("anti", "clockwise", "anticlockwise", "opposite to clock hands", listOf("auto", "sub", "super")),
        PrefixItem("sub", "heading", "subheading", "smaller title under a main heading", listOf("inter", "auto", "anti"))
    )

    fun generatePrefixes(level: Int, scale: Double, rng: Random): MathQuestion {
        val pool = when (level) {
            1 -> prefixL1
            2 -> prefixL2
            3 -> prefixL3
            4 -> prefixL4
            else -> prefixL2 + prefixL3 + prefixL4
        }
        val item = pick(pool, rng)
        return if (level == 5 && rng.nextBoolean()) {
            val meaningDistractors = listOf("do it again", "underneath", "between two things", "written by yourself", "beforehand", "opposite / not")
                .filter { !it.equals(item.meaning, ignoreCase = true) }
            MathQuestion(
                id = nextId("eng_prefixes"),
                categoryId = "eng_prefixes",
                level = 5,
                relativeScale = scale,
                prompt = "What does '${item.result}' mean?",
                englishVisual = EnglishVisual.WordPartsDiagram(
                    parts = listOf("${item.prefix}-" to "Prefix", item.root to "Root")
                ),
                inputMode = InputMode.MULTIPLE_CHOICE,
                correctAnswer = item.meaning,
                choices = uniqueChoices(item.meaning, meaningDistractors, 4, rng),
                explanation = "Adding '${item.prefix}-' to '${item.root}' gives '${item.result}' (${item.meaning}).",
                speechText = item.result
            )
        } else {
            MathQuestion(
                id = nextId("eng_prefixes"),
                categoryId = "eng_prefixes",
                level = level,
                relativeScale = scale,
                prompt = "Add the right prefix to mean '${item.meaning}'!",
                englishVisual = EnglishVisual.WordPartsDiagram(
                    parts = listOf("?-" to "Prefix", item.root to "Root"),
                    resultPreview = "Meaning: ${item.meaning}"
                ),
                inputMode = InputMode.MULTIPLE_CHOICE,
                correctAnswer = "${item.prefix}-",
                choices = uniqueChoices("${item.prefix}-", item.wrongPrefixes.map { "$it-" }, 4, rng),
                explanation = "'${item.prefix}-' + '${item.root}' = '${item.result}' (${item.meaning}).",
                speechText = item.result
            )
        }
    }

    // 8. Suffixes & Word Building (Y2–Y6)
    private data class SuffixItem(val root: String, val suffix: String, val result: String, val wrongForms: List<String>, val rule: String)
    private val suffixL1 = listOf(
        SuffixItem("care", "ful", "careful", listOf("carefull", "carful", "carefel"), "The suffix -ful only has one 'l'!"),
        SuffixItem("kind", "ness", "kindness", listOf("kindnes", "kindniss", "kindnass"), "Add -ness directly to the root 'kind'."),
        SuffixItem("enjoy", "ment", "enjoyment", listOf("enjoymant", "enjoiment", "enjoymnt"), "Add -ment directly to 'enjoy'."),
        SuffixItem("hope", "less", "hopeless", listOf("hopless", "hopeles", "hopeliss"), "Keep the silent 'e' before a consonant suffix (-less)."),
        SuffixItem("play", "ful", "playful", listOf("playfull", "plaiful", "playfel"), "The suffix -ful always has one 'l'.")
    )
    private val suffixL2 = listOf(
        SuffixItem("happy", "ly", "happily", listOf("happyly", "happilly", "hapily"), "Change 'y' to 'i' before adding -ly!"),
        SuffixItem("big", "est", "biggest", listOf("bigest", "biggist", "biggst"), "Double the 'g' after a short vowel: biggest."),
        SuffixItem("gentle", "ly", "gently", listOf("gentlely", "gentlly", "gentlyy"), "Drop -le and add -ly: gentle → gently."),
        SuffixItem("brave", "er", "braver", listOf("braveer", "bravver", "bravir"), "Drop silent 'e' before adding -er."),
        SuffixItem("angry", "ly", "angrily", listOf("angryly", "angrilly", "angrely"), "Change 'y' to 'i' before adding -ly.")
    )
    private val suffixL3 = listOf(
        SuffixItem("invent", "tion", "invention", listOf("invension", "invencian", "invenssion"), "Root ends in 't', so use -tion!"),
        SuffixItem("magic", "cian", "magician", listOf("magition", "magision", "magission"), "Jobs & roots ending in 'c' use -cian!"),
        SuffixItem("music", "cian", "musician", listOf("musition", "musision", "musission"), "Jobs & roots ending in 'c' use -cian!"),
        SuffixItem("explode", "sion", "explosion", listOf("explotion", "explocian", "explossion"), "Root ends in 'd'/'de', so use -sion!"),
        SuffixItem("discuss", "ssion", "discussion", listOf("discution", "discucian", "discusion"), "Root ends in 'ss', so use -ssion!"),
        SuffixItem("educate", "tion", "education", listOf("educasion", "educacian", "educassion"), "Root ends in 'te', so use -tion!")
    )
    private val suffixL4 = listOf(
        SuffixItem("fame", "ous", "famous", listOf("fameous", "famious", "famuss"), "Drop silent 'e' before adding -ous."),
        SuffixItem("danger", "ous", "dangerous", listOf("dangerus", "dangerious", "dangeros"), "Add -ous to turn 'danger' into an adjective."),
        SuffixItem("courage", "ous", "courageous", listOf("couragous", "couragious", "courageus"), "Keep the 'e' after soft 'g' so it stays soft!"),
        SuffixItem("space", "ious", "spacious", listOf("spatious", "spaceous", "spacus"), "Root 'space' takes -cious!"),
        SuffixItem("caution", "tious", "cautious", listOf("caucious", "cautous", "cauteous"), "Linked to 'caution', so use -tious!")
    )
    private val suffixL5 = listOf(
        SuffixItem("adore", "able", "adorable", listOf("adorible", "adoreable", "adorabal"), "We can say 'adoration', so it uses -able!"),
        SuffixItem("possib-", "ible", "possible", listOf("possable", "posible", "possibel"), "'possible' takes -ible (no standalone root word)."),
        SuffixItem("depend", "able", "dependable", listOf("dependible", "dependabal", "dependebel"), "Full root word 'depend' takes -able."),
        SuffixItem("differ", "ence", "difference", listOf("differance", "diference", "differense"), "Linked to 'different', so use -ence!"),
        SuffixItem("assist", "ance", "assistance", listOf("assistence", "asistance", "assistans"), "Linked to 'assistant', so use -ance!"),
        SuffixItem("incred-", "ible", "incredible", listOf("incredable", "incredibel", "incredibul"), "'incredible' takes -ible.")
    )

    fun generateSuffixes(level: Int, scale: Double, rng: Random): MathQuestion {
        val pool = when (level) {
            1 -> suffixL1
            2 -> suffixL2
            3 -> suffixL3
            4 -> suffixL4
            else -> suffixL5
        }
        val item = pick(pool, rng)
        return MathQuestion(
            id = nextId("eng_suffixes"),
            categoryId = "eng_suffixes",
            level = level,
            relativeScale = scale,
            prompt = "Choose the correctly spelled word with its suffix!",
            englishVisual = EnglishVisual.WordPartsDiagram(
                parts = listOf(item.root to "Root", "-${item.suffix}" to "Suffix")
            ),
            inputMode = InputMode.MULTIPLE_CHOICE,
            correctAnswer = item.result,
            choices = uniqueChoices(item.result, item.wrongForms, 4, rng),
            explanation = item.rule,
            speechText = item.result
        )
    }

    // 9. Homophones & Near-Homophones (Y2–Y6 UK Curriculum)
    private data class HomophoneItem(val before: String, val after: String, val answer: String, val options: List<String>, val rule: String)
    private val homophonesL1 = listOf(
        HomophoneItem("The children hung up", "coats in the cloakroom.", "their", listOf("there", "they're", "theirs"), "'their' shows belonging (their coats)."),
        HomophoneItem("Look over", "by the lily pond!", "there", listOf("their", "they're", "they"), "'there' points to a place (has 'here' inside it!)."),
        HomophoneItem("Hurry up,", "waiting at the gate!", "they're", listOf("their", "there", "them"), "'they're' is short for 'they are'."),
        HomophoneItem("I ate", "many biscuits after lunch.", "too", listOf("to", "two", "toe"), "'too' means 'as well' or 'more than enough'."),
        HomophoneItem("We walked", "the library after school.", "to", listOf("too", "two", "toe"), "'to' shows direction or links to a verb."),
        HomophoneItem("Mia has", "pet rabbits in the hutch.", "two", listOf("to", "too", "tow"), "'two' is the number 2.")
    )
    private val homophonesL2 = listOf(
        HomophoneItem("Can you", "the robins singing outside?", "hear", listOf("here", "hare", "hair"), "'hear' has the word 'ear' inside it!"),
        HomophoneItem("Leave your muddy boots right", "by the door.", "here", listOf("hear", "hair", "hare"), "'here' means in this place."),
        HomophoneItem("The sailing boat crossed the choppy", ".", "sea", listOf("see", "c", "seed"), "'sea' is the salty ocean."),
        HomophoneItem("The bright", "warmed the whole playground.", "sun", listOf("son", "some", "sum"), "'sun' is the star in our sky."),
        HomophoneItem("A chilly wind", "the autumn leaves away.", "blew", listOf("blue", "brew", "bloom"), "'blew' is the past tense of 'blow'."),
        HomophoneItem("Dad bought a bag of white", "for baking scones.", "flour", listOf("flower", "floor", "flow"), "'flour' is used in baking; 'flower' grows in a garden.")
    )
    private val homophonesL3 = listOf(
        HomophoneItem("I wasn't sure", "to pack a raincoat or sunhat.", "whether", listOf("weather", "wether", "where"), "'whether' expresses a choice; 'weather' is rain/sun."),
        HomophoneItem("Everyone came to the party", "Oliver, who had a cold.", "except", listOf("accept", "expect", "accent"), "'except' means 'not including'."),
        HomophoneItem("May I have a small", "of lemon cake, please?", "piece", listOf("peace", "peas", "pierce"), "Remember: a 'pie'ce of pie!"),
        HomophoneItem("Squeeze the bicycle", "gently at the kerb.", "brake", listOf("break", "brick", "brook"), "'brake' stops a bike or car; 'break' means snap or rest."),
        HomophoneItem("The farmer's horse had a glossy brown", ".", "mane", listOf("main", "mean", "mine"), "'mane' is the hair on a horse or lion's neck."),
        HomophoneItem("She felt delighted to", "the gold medal.", "accept", listOf("except", "expect", "access"), "'accept' means to receive willingly.")
    )
    private val homophonesL4 = listOf(
        HomophoneItem("I need to", "my piano scales every evening.", "practise", listOf("practice", "practis", "practiced"), "UK rule: 'practise' with an 's' is the verb!"),
        HomophoneItem("Football", "starts at four o'clock on Tuesday.", "practice", listOf("practise", "practising", "practical"), "UK rule: 'practice' with a 'c' is the noun!"),
        HomophoneItem("Grandad gave me some very wise", ".", "advice", listOf("advise", "advised", "advising"), "'advice' (c) is the noun; 'advise' (s) is the verb."),
        HomophoneItem("Heavy rain can", "the pitch before kick-off.", "affect", listOf("effect", "infect", "effort"), "'affect' is usually the verb (to influence)."),
        HomophoneItem("The dazzling fireworks had a magical", "on the crowd.", "effect", listOf("affect", "effective", "effort"), "'effect' is usually the noun (the result)."),
        HomophoneItem("My older sister passed her test and got a driving", ".", "licence", listOf("license", "licenced", "likeness"), "UK rule: 'licence' (c) is the noun; 'license' (s) is the verb.")
    )
    private val homophonesL5 = listOf(
        HomophoneItem("The train remained", "at the platform for five minutes.", "stationary", listOf("stationery", "stationer", "stature"), "'stationary' (with 'ar' like 'car') means not moving!"),
        HomophoneItem("We bought rulers and notebooks from the", "shop.", "stationery", listOf("stationary", "station", "statue"), "'stationery' (with 'er' like 'paper') means pens & paper!"),
        HomophoneItem("What a kind", "about my watercolour painting!", "compliment", listOf("complement", "complete", "compliant"), "'compliment' (i) means praise; 'complement' (e) completes."),
        HomophoneItem("The headteacher spoke about the school's", "aims.", "principal", listOf("principle", "prince", "principals"), "'principal' means main/most important (or head)."),
        HomophoneItem("Honesty is an important moral", "to live by.", "principle", listOf("principal", "prince", "print"), "'principle' (ends in -le like 'rule') means a guiding rule.")
    )

    fun generateHomophones(level: Int, scale: Double, rng: Random): MathQuestion {
        val pool = when (level) {
            1 -> homophonesL1
            2 -> homophonesL2
            3 -> homophonesL3
            4 -> homophonesL4
            else -> homophonesL5
        }
        val item = pick(pool, rng)
        return clozeMcqQuestion(
            categoryId = "eng_homophones",
            level = level,
            scale = scale,
            prompt = "Choose the right homophone to fit the sentence!",
            beforeBlank = item.before,
            afterBlank = item.after,
            correct = item.answer,
            distractors = item.options,
            explanation = item.rule,
            speechSentence = "${item.before} ${item.answer} ${item.after}",
            rng = rng
        )
    }

    // 10. Silent Letters & Tricky Patterns (Y3–Y6)
    private data class SilentItem(val word: String, val missing: String, val wrong: List<String>, val clue: String, val rule: String)
    private val silentL1 = listOf(
        SilentItem("knight", "kn", listOf("n", "gn", "wr"), "A medieval warrior in shining armour", "Silent 'k' before 'n': knight."),
        SilentItem("write", "wr", listOf("r", "kn", "wh"), "Put words on paper with a pen", "Silent 'w' before 'r': write."),
        SilentItem("gnome", "gn", listOf("n", "kn", "mn"), "A tiny bearded garden statue", "Silent 'g' before 'n': gnome."),
        SilentItem("wrist", "wr", listOf("r", "wh", "kn"), "Joint between your hand and arm", "Silent 'w' before 'r': wrist."),
        SilentItem("knock", "kn", listOf("n", "gn", "ck"), "Tap on a front door", "Silent 'k' before 'n': knock."),
        SilentItem("knife", "kn", listOf("n", "gn", "wr"), "Used to spread butter on toast", "Silent 'k' before 'n': knife.")
    )
    private val silentL2 = listOf(
        SilentItem("lamb", "mb", listOf("m", "mp", "mn"), "A baby sheep in spring", "Silent 'b' after 'm': lamb."),
        SilentItem("thumb", "mb", listOf("m", "mp", "mn"), "Short wide digit on your hand", "Silent 'b' after 'm': thumb."),
        SilentItem("castle", "st", listOf("s", "ss", "sc"), "A stone fortress with turrets", "Silent 't' in '-stle': castle."),
        SilentItem("whistle", "st", listOf("s", "ss", "zt"), "The referee blows this", "Silent 't' in '-stle': whistle."),
        SilentItem("island", "sl", listOf("l", "ll", "zl"), "Land completely surrounded by sea", "Silent 's' in 'island'."),
        SilentItem("autumn", "mn", listOf("m", "n", "mb"), "The season when leaves turn golden", "Silent 'n' after 'm': autumn.")
    )
    private val ieEiRule = listOf(
        SilentItem("receive", "ei", listOf("ie", "ee", "ea"), "Be given a parcel or letter", "'i' before 'e' except after 'c' (when sound is 'ee'): receive."),
        SilentItem("ceiling", "ei", listOf("ie", "ee", "ea"), "The top inside surface of a room", "'i' before 'e' except after 'c': ceiling."),
        SilentItem("believe", "ie", listOf("ei", "ee", "ea"), "Think that something is true", "'i' before 'e' (no 'c' before it): believe."),
        SilentItem("deceive", "ei", listOf("ie", "ee", "ea"), "Trick someone into believing a lie", "After 'c', use 'ei': deceive."),
        SilentItem("chief", "ie", listOf("ei", "ee", "ea"), "The leader of a group", "'i' before 'e': chief."),
        SilentItem("shield", "ie", listOf("ei", "ee", "ea"), "Held by a knight for protection", "'i' before 'e': shield.")
    )
    private val oughPatterns = listOf(
        Triple("tough", "rhymes with 'puff'", listOf("rhymes with 'go'", "rhymes with 'blue'", "rhymes with 'off'")),
        Triple("though", "rhymes with 'go'", listOf("rhymes with 'puff'", "rhymes with 'blue'", "rhymes with 'off'")),
        Triple("through", "rhymes with 'blue'", listOf("rhymes with 'go'", "rhymes with 'puff'", "rhymes with 'caught'")),
        Triple("cough", "rhymes with 'off'", listOf("rhymes with 'go'", "rhymes with 'blue'", "rhymes with 'puff'")),
        Triple("bought", "rhymes with 'caught'", listOf("rhymes with 'go'", "rhymes with 'blue'", "rhymes with 'puff'")),
        Triple("plough", "rhymes with 'cow'", listOf("rhymes with 'go'", "rhymes with 'off'", "rhymes with 'blue'"))
    )
    private val unstressedVowels = listOf(
        SilentItem("library", "ra", listOf("er", "re", "ru"), "A quiet building full of books", "Say 'lib-ra-ry' clearly to remember the 'a'!"),
        SilentItem("separate", "ar", listOf("er", "ir", "ur"), "Keep two things apart", "Remember: there is 'a rat' inside sep-a-rat-e!"),
        SilentItem("different", "er", listOf("r", "ar", "ir"), "Not the same as another", "Remember the unstressed 'e' in diff-er-ent."),
        SilentItem("chocolate", "o", listOf("u", "a", "e"), "A delicious cocoa treat", "Say 'choc-o-late' to remember the middle 'o'!"),
        SilentItem("vegetable", "e", listOf("a", "i", "u"), "Carrots, peas, and broccoli", "Remember: veg-e-table has a middle 'e'!")
    )

    fun generateSilentLetters(level: Int, scale: Double, rng: Random): MathQuestion = when (level) {
        1, 2, 3, 5 -> {
            val item = pick(
                when (level) {
                    1 -> silentL1
                    2 -> silentL2
                    3 -> ieEiRule
                    else -> unstressedVowels
                },
                rng
            )
            missingLettersQuestion(
                categoryId = "eng_silent_letters", level = level, scale = scale,
                word = item.word, missingChunk = item.missing, distractorChunks = item.wrong,
                clue = item.clue, sentence = "Listen to the word ${item.word}.",
                explanation = item.rule, autoSpeak = true, rng = rng
            )
        }
        else -> {
            val (word, correctRhyme, wrongRhymes) = pick(oughPatterns, rng)
            MathQuestion(
                id = nextId("eng_silent_letters"),
                categoryId = "eng_silent_letters",
                level = 4,
                relativeScale = scale,
                prompt = "'-ough' makes many sounds! How does '$word' sound?",
                englishVisual = EnglishVisual.HighlightQuoteCard(
                    text = word,
                    highlightedSubstring = "ough",
                    badgeLabel = "-ough Pattern"
                ),
                inputMode = InputMode.MULTIPLE_CHOICE,
                correctAnswer = correctRhyme,
                choices = uniqueChoices(correctRhyme, wrongRhymes, 4, rng),
                explanation = "In British English, '$word' $correctRhyme!",
                speechText = word,
                autoSpeak = true
            )
        }
    }

    // 11. Year 3 & 4 Statutory Spellings (Official DfE List)
    private data class StatutoryWord(
        val word: String,
        val missing: String,
        val wrongChunks: List<String>,
        val wrongSpellings: List<String>,
        val clue: String,
        val sentence: String
    )

    private val y34L1 = listOf(
        StatutoryWord("believe", "ie", listOf("ei", "ee", "ea"), listOf("beleive", "beleeve", "belive"), "Think something is true", "I believe we can win the match."),
        StatutoryWord("calendar", "ar", listOf("er", "or", "ur"), listOf("calender", "calandar", "callendar"), "Shows all the months and dates", "Mark your birthday on the calendar."),
        StatutoryWord("early", "ear", listOf("er", "ir", "ur"), listOf("erly", "irly", "eerly"), "Before the usual time", "We arrived early for assembly."),
        StatutoryWord("earth", "ear", listOf("er", "ur", "ir"), listOf("erth", "urth", "aerth"), "The planet we live on", "Planet Earth orbits the Sun."),
        StatutoryWord("heart", "ear", listOf("ar", "er", "air"), listOf("hart", "hert", "haert"), "Pumps blood around your body", "Exercise keeps your heart healthy."),
        StatutoryWord("island", "sl", listOf("l", "ll", "zl"), listOf("iland", "iseland", "illand"), "Land surrounded by water", "We took a ferry to the island.")
    )
    private val y34L2 = listOf(
        StatutoryWord("address", "dd", listOf("d", "tt", "ss"), listOf("adress", "addres", "adres"), "Where a house is located", "Write the postcode and address clearly."),
        StatutoryWord("appear", "pp", listOf("p", "bb", "pe"), listOf("apear", "appeer", "appere"), "Come into view", "Stars appear as dusk falls."),
        StatutoryWord("bicycle", "yc", listOf("ic", "yk", "ec"), listOf("bycicle", "bicicle", "bicycel"), "Two-wheeled pedal transport", "She rode her bicycle along the path."),
        StatutoryWord("centre", "re", listOf("er", "ar", "or"), listOf("center", "sentre", "centra"), "The exact middle (UK spelling!)", "Stand in the centre of the playground."),
        StatutoryWord("circle", "ir", listOf("ur", "er", "ar"), listOf("sircle", "curcle", "circel"), "A round 2D shape", "Draw a neat circle with a compass."),
        StatutoryWord("different", "ff", listOf("f", "ph", "v"), listOf("diferent", "diffrent", "differant"), "Not the same", "Every snowflake has a different pattern.")
    )
    private val y34L3 = listOf(
        StatutoryWord("favourite", "our", listOf("or", "er", "ar"), listOf("favorite", "faverite", "favouret"), "Most loved (UK spelling!)", "My favourite subject is English."),
        StatutoryWord("library", "ra", listOf("er", "re", "ar"), listOf("libary", "librery", "liberry"), "Room full of books to borrow", "We chose adventure books from the library."),
        StatutoryWord("medicine", "ci", listOf("si", "se", "ce"), listOf("medisine", "medecine", "medicin"), "Helps you feel better when ill", "The doctor prescribed some medicine."),
        StatutoryWord("minute", "nu", listOf("ni", "ne", "no"), listOf("minite", "minit", "minuet"), "Sixty seconds", "Wait just one minute, please!"),
        StatutoryWord("quarter", "qu", listOf("kw", "k", "cw"), listOf("kwarter", "quater", "quorter"), "One of four equal parts", "Cut the orange into quarters."),
        StatutoryWord("question", "ti", listOf("ch", "sh", "si"), listOf("queschun", "queshion", "qestion"), "A sentence that asks something", "Put up your hand to ask a question.")
    )
    private val y34L4 = listOf(
        StatutoryWord("disappear", "pp", listOf("p", "sp", "ss"), listOf("dissappear", "disapear", "dissapear"), "Vanish from sight", "The magician made the coin disappear."),
        StatutoryWord("experience", "ie", listOf("ei", "ea", "ee"), listOf("expirience", "experiance", "expeirence"), "Something you live through", "Camping in Wales was a great experience."),
        StatutoryWord("knowledge", "dg", listOf("j", "g", "ge"), listOf("knowlege", "noledge", "knowledg"), "Facts and skills you have learned", "Reading builds your knowledge every day."),
        StatutoryWord("separate", "ar", listOf("er", "ur", "ir"), listOf("seperate", "seprate", "separat"), "Keep apart into groups", "Sort the plastic into separate bins."),
        StatutoryWord("February", "ru", listOf("u", "er", "ro"), listOf("Febuary", "Febrary", "Februry"), "The shortest month of the year", "February has twenty-eight days most years."),
        StatutoryWord("surprise", "ur", listOf("er", "ir", "or"), listOf("suprise", "surprize", "serprise"), "An unexpected happy event", "We planned a surprise birthday tea.")
    )

    fun generateStatutoryY34(level: Int, scale: Double, rng: Random): MathQuestion {
        val pool = when (level) {
            1 -> y34L1
            2 -> y34L2
            3 -> y34L3
            4 -> y34L4
            else -> y34L1 + y34L2 + y34L3 + y34L4
        }
        val item = pick(pool, rng)
        val roll = rng.nextInt(4)
        return when {
            roll == 0 -> missingLettersQuestion(
                categoryId = "eng_statutory_y34", level = level, scale = scale,
                word = item.word, missingChunk = item.missing, distractorChunks = item.wrongChunks,
                clue = item.clue, sentence = item.sentence,
                explanation = "Year 3/4 statutory word: '${item.word}'.",
                autoSpeak = true, rng = rng
            )
            roll == 1 && item.word.length <= 8 -> letterScrambleQuestion(
                categoryId = "eng_statutory_y34", level = level, scale = scale,
                word = item.word, clue = item.clue, sentence = item.sentence,
                explanation = "Year 3/4 spelling: '${item.word}'.",
                autoSpeak = true, rng = rng
            )
            roll == 2 && item.word.length <= 8 -> audioSpellingQuestion(
                categoryId = "eng_statutory_y34", level = level, scale = scale,
                word = item.word, clue = item.clue, sentence = item.sentence,
                explanation = "Year 3/4 statutory word: '${item.word}'.",
                extraTiles = 2, rng = rng
            )
            else -> MathQuestion(
                id = nextId("eng_statutory_y34"),
                categoryId = "eng_statutory_y34",
                level = level,
                relativeScale = scale,
                prompt = "Spot the correctly spelled Year 3/4 word!",
                englishVisual = EnglishVisual.HighlightQuoteCard(
                    text = item.clue,
                    badgeLabel = "Y3/4 Spelling Check"
                ),
                inputMode = InputMode.MULTIPLE_CHOICE,
                correctAnswer = item.word,
                choices = uniqueChoices(item.word, item.wrongSpellings, 4, rng),
                explanation = "The correct UK spelling is '${item.word}'.",
                speechText = item.word,
                speechSentence = item.sentence,
                autoSpeak = true
            )
        }
    }

    // 12. Year 5 & 6 Statutory Spellings (Official DfE List)
    private val y56L1 = listOf(
        StatutoryWord("ancient", "ci", listOf("sh", "ti", "si"), listOf("anshent", "aincient", "anceint"), "Very old, from long ago", "We studied Ancient Egypt in history."),
        StatutoryWord("average", "er", listOf("ar", "or", "r"), listOf("avrage", "averige", "avarage"), "Typical or mean amount", "The average temperature in May was 16°C."),
        StatutoryWord("bargain", "ai", listOf("a", "e", "ei"), listOf("bargin", "bargan", "bargen"), "Something bought for a great price", "That second-hand bike was a real bargain."),
        StatutoryWord("bruise", "ui", listOf("oo", "ew", "iu"), listOf("bruse", "brueze", "briuse"), "Purple mark from a bump", "He got a small bruise on his shin."),
        StatutoryWord("category", "eg", listOf("ag", "ig", "g"), listOf("catagory", "catigory", "categry"), "A group of similar things", "Put each animal into the right category."),
        StatutoryWord("definite", "ni", listOf("na", "ne", "no"), listOf("definate", "defenite", "definit"), "Certain and clear (remember: finite!)", "We have a definite date for the concert.")
    )
    private val y56L2 = listOf(
        StatutoryWord("accommodate", "cc", listOf("c", "ck", "k"), listOf("acommodate", "accomodate", "acomodate"), "Provide room for (2 c's, 2 m's!)", "The hostel can accommodate fifty pupils."),
        StatutoryWord("aggressive", "gg", listOf("g", "c", "dg"), listOf("agressive", "aggresive", "agresive"), "Forceful or ready to attack", "Keep calm around aggressive geese."),
        StatutoryWord("committee", "mm", listOf("m", "mn", "mb"), listOf("comittee", "commitee", "committe"), "Group that makes decisions (2 m's, 2 t's, 2 e's!)", "The eco-committee planted oak saplings."),
        StatutoryWord("embarrass", "rr", listOf("r", "rs", "rh"), listOf("embarass", "embaras", "embarraas"), "Make someone feel shy (2 r's, 2 s's!)", "Don't let a tiny slip embarrass you."),
        StatutoryWord("exaggerate", "gg", listOf("g", "j", "dg"), listOf("exagerate", "exagerrate", "exajerate"), "Make something sound bigger than it is", "Try not to exaggerate the size of the fish!"),
        StatutoryWord("necessary", "ss", listOf("s", "c", "cc"), listOf("neccessary", "necesary", "neccesary"), "Essential (1 collar 'c', 2 sleeves 'ss'!)", "A waterproof coat is necessary in Scotland.")
    )
    private val y56L3 = listOf(
        StatutoryWord("environment", "nm", listOf("m", "n", "mn"), listOf("enviroment", "enviranment", "enviornment"), "The natural world around us", "Recycling helps protect our environment."),
        StatutoryWord("government", "nm", listOf("m", "n", "mn"), listOf("goverment", "governmant", "guvernment"), "Group that runs a country", "The UK government meets in Westminster."),
        StatutoryWord("parliament", "ia", listOf("a", "e", "ai"), listOf("parlament", "parliment", "parliamant"), "Where UK laws are debated", "Big Ben stands beside the Houses of Parliament."),
        StatutoryWord("rhythm", "hy", listOf("i", "y", "hi"), listOf("rythm", "rithm", "rhythym"), "A steady musical beat", "Clap in time with the drum's rhythm."),
        StatutoryWord("yacht", "ch", listOf("t", "sh", "gh"), listOf("yot", "yatch", "yaht"), "A sleek sailing boat", "A white yacht glided across the harbour."),
        StatutoryWord("queue", "ue", listOf("ew", "oo", "eu"), listOf("que", "qeue", "cueue"), "A neat line of people waiting", "We joined the queue for fish and chips.")
    )
    private val y56L4 = listOf(
        StatutoryWord("conscience", "sc", listOf("s", "c", "sh"), listOf("concience", "consience", "conshience"), "Inner sense of right and wrong (con + science!)", "Her conscience told her to return the coin."),
        StatutoryWord("mischievous", "ie", listOf("ei", "ee", "i"), listOf("mischevious", "mischievious", "mischevous"), "Playfully naughty (3 syllables!)", "The mischievous puppy hid Dad's slippers."),
        StatutoryWord("lightning", "tn", listOf("ten", "ton", "tin"), listOf("lightening", "litening", "lightining"), "Flash of electricity in a storm (no 'e'!)", "A bright fork of lightning lit the hills."),
        StatutoryWord("privilege", "le", listOf("la", "li", "el"), listOf("privilage", "priviledge", "privelege"), "A special honour or advantage", "It was a privilege to meet the author."),
        StatutoryWord("sincerely", "ce", listOf("se", "si", "s"), listOf("sinserely", "sincerly", "sinceerly"), "Used to end a formal letter", "Yours sincerely, Year 6 Class."),
        StatutoryWord("thorough", "ou", listOf("o", "ow", "oo"), listOf("thorow", "thurough", "thorogh"), "Careful and complete", "The detective did a thorough search.")
    )

    private val satsErrorSentences = listOf(
        Triple("It is neccessary to bring a pencil.", "neccessary", "Spell 'necessary' with 1 'c' and 2 's's (1 collar, 2 sleeves)."),
        Triple("We must protect our local enviroment.", "enviroment", "'environment' has a silent 'n' before 'm': environ-ment."),
        Triple("A bright flash of lightening struck.", "lightening", "Storm flash is 'lightning' (without an 'e')."),
        Triple("We joined the long que for tickets.", "que", "'queue' ends in u-e-u-e!"),
        Triple("My freind won the spelling trophy.", "freind", "'friend' is spelled with 'ie': fri-end."),
        Triple("The cheeky fox was very mischevious.", "mischevious", "'mischievous' has 3 syllables: mis-chie-vous (no extra 'i').")
    )

    fun generateStatutoryY56(level: Int, scale: Double, rng: Random): MathQuestion {
        if (level == 5 && rng.nextInt(3) == 0) {
            val (sentence, mistake, rule) = pick(satsErrorSentences, rng)
            return tapWordQuestion(
                categoryId = "eng_statutory_y56",
                level = 5,
                scale = scale,
                prompt = "SATs Proofread! Tap the misspelled word in this sentence.",
                sentence = sentence,
                targetWord = mistake,
                explanation = rule
            )
        }
        val pool = when (level) {
            1 -> y56L1
            2 -> y56L2
            3 -> y56L3
            4 -> y56L4
            else -> y56L1 + y56L2 + y56L3 + y56L4
        }
        val item = pick(pool, rng)
        val roll = rng.nextInt(3)
        return when {
            roll == 0 -> missingLettersQuestion(
                categoryId = "eng_statutory_y56", level = level, scale = scale,
                word = item.word, missingChunk = item.missing, distractorChunks = item.wrongChunks,
                clue = item.clue, sentence = item.sentence,
                explanation = "Year 5/6 statutory word: '${item.word}' — ${item.clue}.",
                autoSpeak = true, rng = rng
            )
            roll == 1 && item.word.length <= 8 -> audioSpellingQuestion(
                categoryId = "eng_statutory_y56", level = level, scale = scale,
                word = item.word, clue = item.clue, sentence = item.sentence,
                explanation = "Year 5/6 spelling: '${item.word}'.",
                extraTiles = 2, rng = rng
            )
            else -> MathQuestion(
                id = nextId("eng_statutory_y56"),
                categoryId = "eng_statutory_y56",
                level = level,
                relativeScale = scale,
                prompt = "Choose the exact Year 5/6 UK spelling!",
                englishVisual = EnglishVisual.HighlightQuoteCard(
                    text = item.clue,
                    badgeLabel = "Y5/6 Statutory List"
                ),
                inputMode = InputMode.MULTIPLE_CHOICE,
                correctAnswer = item.word,
                choices = uniqueChoices(item.word, item.wrongSpellings, 4, rng),
                explanation = "Correct spelling: '${item.word}'.",
                speechText = item.word,
                speechSentence = item.sentence,
                autoSpeak = true
            )
        }
    }
}
