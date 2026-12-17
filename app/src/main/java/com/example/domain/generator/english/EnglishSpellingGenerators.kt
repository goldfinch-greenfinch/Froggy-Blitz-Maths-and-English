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
        InflectItem("glass", "glasses", listOf("glasss", "glasies", "glassies"), "Words ending in -ss add -es."),
        InflectItem("dish", "dishes", listOf("dishs", "dishies", "dishess"), "Words ending in -sh add -es."),
        InflectItem("watch", "watches", listOf("watchs", "watchies", "watchess"), "Words ending in -ch add -es."),
        InflectItem("book", "books", listOf("bookes", "bookies", "bookss"), "Most nouns just add -s.")
    )
    private val pluralIes = listOf(
        InflectItem("baby", "babies", listOf("babys", "babyes", "babeys"), "Consonant + y changes to -ies."),
        InflectItem("story", "stories", listOf("storys", "storyes", "storeis"), "Consonant + y changes to -ies."),
        InflectItem("puppy", "puppies", listOf("puppys", "puppyes", "pupies"), "Consonant + y changes to -ies."),
        InflectItem("city", "cities", listOf("citys", "cityes", "citties"), "Consonant + y changes to -ies."),
        InflectItem("berry", "berries", listOf("berrys", "berryes", "beries"), "Consonant + y changes to -ies."),
        InflectItem("monkey", "monkeys", listOf("monkies", "monkeyes", "monkeies"), "Vowel + y just adds -s!"),
        InflectItem("penny", "pennies", listOf("pennys", "pennyes", "penies"), "Consonant + y changes to -ies."),
        InflectItem("donkey", "donkeys", listOf("donkies", "donkeyes", "donkeies"), "Vowel + y just adds -s!"),
        InflectItem("butterfly", "butterflies", listOf("butterflys", "butterflyes", "butterfleis"), "Consonant + y changes to -ies."),
        InflectItem("key", "keys", listOf("keies", "keyes", "kies"), "Vowel + y just adds -s!")
    )
    private val dropEIngEd = listOf(
        InflectItem("bake + ing", "baking", listOf("bakeing", "bakking", "bakng"), "Drop the silent 'e' before adding -ing."),
        InflectItem("smile + ing", "smiling", listOf("smileing", "smilling", "smyleing"), "Drop the silent 'e' before adding -ing."),
        InflectItem("dance + ed", "danced", listOf("danceed", "dancced", "dancd"), "Just add -d when a word ends in silent 'e'."),
        InflectItem("make + ing", "making", listOf("makeing", "makking", "makng"), "Drop the silent 'e' before adding -ing."),
        InflectItem("hope + ed", "hoped", listOf("hopeed", "hopped", "hopd"), "Drop the silent 'e' and add -ed (not hopped!)."),
        InflectItem("ride + ing", "riding", listOf("rideing", "ridding", "ryding"), "Drop the silent 'e' before adding -ing."),
        InflectItem("shine + ing", "shining", listOf("shineing", "shinning", "shynning"), "Drop the silent 'e' before adding -ing."),
        InflectItem("wave + ed", "waved", listOf("waveed", "wavved", "wavd"), "Drop the silent 'e' and add -ed: waved."),
        InflectItem("write + ing", "writing", listOf("writeing", "writting", "writng"), "Drop the silent 'e' before adding -ing."),
        InflectItem("race + ed", "raced", listOf("raceed", "racced", "racd"), "Just add -d to verbs ending in silent 'e'.")
    )
    private val doubleConsonant = listOf(
        InflectItem("hop + ing", "hopping", listOf("hoping", "hopeing", "hoppng"), "Short vowel + 1 consonant: double the p!"),
        InflectItem("run + ing", "running", listOf("runing", "runng", "runneing"), "Short vowel + 1 consonant: double the n!"),
        InflectItem("stop + ed", "stopped", listOf("stoped", "stopt", "stopeed"), "Short vowel + 1 consonant: double the p!"),
        InflectItem("clap + ed", "clapped", listOf("claped", "clapt", "clapeed"), "Short vowel + 1 consonant: double the p!"),
        InflectItem("swim + ing", "swimming", listOf("swiming", "swimeing", "swimmng"), "Short vowel + 1 consonant: double the m!"),
        InflectItem("plan + ed", "planned", listOf("planed", "plant", "plannd"), "Short vowel + 1 consonant: double the n!"),
        InflectItem("skip + ing", "skipping", listOf("skiping", "skipeing", "skippng"), "Short vowel + 1 consonant: double the p!"),
        InflectItem("drop + ed", "dropped", listOf("droped", "dropt", "dropeed"), "Short vowel + 1 consonant: double the p!"),
        InflectItem("pat + ed", "patted", listOf("pated", "patd", "pateed"), "Short vowel + 1 consonant: double the t!"),
        InflectItem("dig + ing", "digging", listOf("diging", "digeing", "diggng"), "Short vowel + 1 consonant: double the g!")
    )
    private val irregularPlurals = listOf(
        InflectItem("child", "children", listOf("childs", "childes", "childrens"), "'child' has the irregular plural 'children'."),
        InflectItem("mouse", "mice", listOf("mouses", "mices", "mousies"), "'mouse' becomes 'mice' in the plural."),
        InflectItem("wolf", "wolves", listOf("wolfs", "wolfes", "wolvies"), "Words ending in -f often change to -ves."),
        InflectItem("leaf", "leaves", listOf("leafs", "leafes", "leavs"), "Change -f to -ves: leaf → leaves."),
        InflectItem("tooth", "teeth", listOf("tooths", "toothes", "teeths"), "'tooth' has the irregular plural 'teeth'."),
        InflectItem("sheep", "sheep", listOf("sheeps", "sheepes", "shoop"), "'sheep' stays the same in the plural!"),
        InflectItem("knife", "knives", listOf("knifes", "knifves", "knive"), "Change -fe to -ves: knife → knives."),
        InflectItem("foot", "feet", listOf("foots", "footes", "feets"), "'foot' has the irregular plural 'feet'."),
        InflectItem("goose", "geese", listOf("gooses", "geeses", "goosies"), "'goose' becomes 'geese' in the plural."),
        InflectItem("loaf", "loaves", listOf("loafs", "loafes", "loavs"), "Change -f to -ves: loaf → loaves.")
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
        val cue = if (level in 3..4) "Add VERB ENDING" else "Make PLURAL"
        return MathQuestion(
            id = nextId("eng_plurals_inflections"),
            categoryId = "eng_plurals_inflections",
            level = level,
            relativeScale = scale,
            prompt = prompt,
            englishVisual = EnglishVisual.HighlightQuoteCard(
                text = item.base,
                badgeLabel = cue
            ),
            inputMode = InputMode.MULTIPLE_CHOICE,
            correctAnswer = item.form,
            choices = uniqueChoices(item.form, item.distractors, 4, rng),
            explanation = item.rule,
            speechText = item.form,
            actionCue = cue
        )
    }

    // 7. Prefixes & Root Words (Y1–Y4)
    private data class PrefixItem(
        val prefix: String,
        val root: String,
        val result: String,
        val meaning: String,
        val wrongPrefixes: List<String>,
        val wrongMeanings: List<String>,
        val ruleNote: String = ""
    )
    private val prefixL1 = listOf(
        PrefixItem("un", "happy", "unhappy", "not happy", listOf("dis", "re", "pre"), listOf("happy again", "very happy", "before being happy")),
        PrefixItem("un", "kind", "unkind", "not kind", listOf("dis", "mis", "sub"), listOf("kind again", "under kind", "between kind")),
        PrefixItem("un", "lock", "unlock", "open a lock", listOf("dis", "re", "in"), listOf("lock twice", "lock wrongly", "lock beforehand")),
        PrefixItem("un", "tie", "untie", "undo a knot", listOf("dis", "re", "mis"), listOf("tie again", "tie too tightly", "tie beforehand")),
        PrefixItem("dis", "agree", "disagree", "not agree", listOf("un", "re", "pre"), listOf("agree again", "agree before", "agree quietly")),
        PrefixItem("dis", "appear", "disappear", "vanish from sight", listOf("un", "mis", "im"), listOf("appear again", "appear slowly", "appear underneath")),
        PrefixItem("dis", "obey", "disobey", "refuse to obey", listOf("un", "re", "il"), listOf("obey again", "obey quickly", "obey before")),
        PrefixItem("dis", "honest", "dishonest", "not truthful", listOf("un", "re", "pre"), listOf("very honest", "honest again", "honest before"))
    )
    private val prefixL2 = listOf(
        PrefixItem("mis", "behave", "misbehave", "behave badly", listOf("re", "pre", "un"), listOf("behave again", "behave beforehand", "behave underneath")),
        PrefixItem("mis", "spell", "misspell", "spell wrongly", listOf("dis", "pre", "sub"), listOf("spell again", "spell beforehand", "spell loudly")),
        PrefixItem("mis", "place", "misplace", "put in the wrong place", listOf("re", "pre", "sub"), listOf("place neatly again", "place underneath", "place beforehand")),
        PrefixItem("re", "build", "rebuild", "build again", listOf("mis", "dis", "un"), listOf("build wrongly", "tear down", "build underneath")),
        PrefixItem("re", "play", "replay", "play again", listOf("mis", "un", "in"), listOf("play badly", "stop playing", "play beforehand")),
        PrefixItem("re", "write", "rewrite", "write again", listOf("mis", "dis", "pre"), listOf("write wrongly", "write before", "stop writing")),
        PrefixItem("pre", "heat", "preheat", "heat before baking", listOf("re", "mis", "dis"), listOf("heat again later", "cool down", "heat wrongly")),
        PrefixItem("pre", "view", "preview", "see before it opens", listOf("mis", "un", "dis"), listOf("see wrongly", "see again", "hide from view"))
    )
    private val prefixL3 = listOf(
        PrefixItem("im", "possible", "impossible", "not possible", listOf("in", "il", "ir"), listOf("possible again", "beforehand", "underneath"), "Use im- before roots starting with p or m."),
        PrefixItem("im", "patient", "impatient", "not patient", listOf("in", "il", "ir"), listOf("patient again", "very patient", "between patients"), "Use im- before roots starting with p."),
        PrefixItem("im", "mature", "immature", "not fully grown or mature", listOf("in", "il", "ir"), listOf("grown again", "written by yourself", "under the ground"), "Use im- before roots starting with m."),
        PrefixItem("il", "legal", "illegal", "against the law", listOf("in", "im", "ir"), listOf("legal again", "before the law", "under the law"), "Use il- before roots starting with l."),
        PrefixItem("il", "logical", "illogical", "not making logical sense", listOf("in", "im", "ir"), listOf("logical again", "between logic", "before logic"), "Use il- before roots starting with l."),
        PrefixItem("ir", "regular", "irregular", "not following a regular pattern", listOf("in", "im", "il"), listOf("regular again", "under a pattern", "before a pattern"), "Use ir- before roots starting with r."),
        PrefixItem("ir", "responsible", "irresponsible", "not acting responsibly", listOf("in", "im", "il"), listOf("responsible again", "between people", "beforehand"), "Use ir- before roots starting with r."),
        PrefixItem("in", "correct", "incorrect", "not correct", listOf("im", "il", "ir"), listOf("correct again", "before correcting", "underneath"), "Use in- before most other consonants.")
    )
    private val prefixL4 = listOf(
        PrefixItem("sub", "marine", "submarine", "a vessel that goes under the sea", listOf("super", "inter", "auto"), listOf("above the clouds", "between two seas", "driving by itself")),
        PrefixItem("inter", "national", "international", "between different nations", listOf("sub", "auto", "anti"), listOf("under a nation", "written by yourself", "against a nation")),
        PrefixItem("super", "market", "supermarket", "an extra-large food shop", listOf("sub", "anti", "inter"), listOf("under a market", "against a market", "before a market")),
        PrefixItem("auto", "biography", "autobiography", "a life story written by yourself", listOf("sub", "inter", "anti"), listOf("written under the sea", "between two stories", "against a story")),
        PrefixItem("anti", "clockwise", "anticlockwise", "turning the opposite way to clock hands", listOf("auto", "sub", "super"), listOf("turning under a clock", "turning by itself", "between two clocks")),
        PrefixItem("sub", "heading", "subheading", "a smaller title beneath a main heading", listOf("inter", "auto", "anti"), listOf("a title written by yourself", "against a heading", "above every heading")),
        PrefixItem("inter", "act", "interact", "act or communicate with each other", listOf("sub", "auto", "anti"), listOf("act underneath", "refuse to act", "act before")),
        PrefixItem("super", "hero", "superhero", "a hero with extraordinary powers", listOf("sub", "anti", "inter"), listOf("under a hero", "against a hero", "between heroes"))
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
        val noteSuffix = if (item.ruleNote.isNotBlank()) " ${item.ruleNote}" else ""
        return if (level == 5 && rng.nextBoolean()) {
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
                choices = uniqueChoices(item.meaning, item.wrongMeanings, 4, rng),
                explanation = "Adding '${item.prefix}-' to '${item.root}' gives '${item.result}' (${item.meaning}).$noteSuffix",
                speechText = item.result,
                actionCue = "Find MEANING"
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
                explanation = "'${item.prefix}-' + '${item.root}' = '${item.result}' (${item.meaning}).$noteSuffix",
                speechText = item.result,
                actionCue = "Add PREFIX"
            )
        }
    }

    // 8. Suffixes & Word Building (Y2–Y6)
    private data class SuffixItem(
        val root: String,
        val suffix: String,
        val result: String,
        val wrongForms: List<String>,
        val clue: String,
        val rule: String,
        val hideSuffixInVisual: Boolean = true
    )
    private val suffixL1 = listOf(
        SuffixItem("care", "ful", "careful", listOf("carefull", "carful", "carefel"), "Full of care", "The suffix -ful only has one 'l'!"),
        SuffixItem("kind", "ness", "kindness", listOf("kindnes", "kindniss", "kindnass"), "Being kind", "Add -ness directly to the root 'kind'."),
        SuffixItem("enjoy", "ment", "enjoyment", listOf("enjoymant", "enjoiment", "enjoymnt"), "Feeling of fun", "Add -ment directly to 'enjoy'."),
        SuffixItem("hope", "less", "hopeless", listOf("hopless", "hopeles", "hopeliss"), "Without hope", "Keep the silent 'e' before a consonant suffix (-less)."),
        SuffixItem("play", "ful", "playful", listOf("playfull", "plaiful", "playfel"), "Full of play", "The suffix -ful always has one 'l'."),
        SuffixItem("help", "ful", "helpful", listOf("helpfull", "helphul", "helpfel"), "Ready to help", "The suffix -ful always has just one 'l'."),
        SuffixItem("dark", "ness", "darkness", listOf("darknes", "darkniss", "darknass"), "No light at all", "Add -ness directly to 'dark'."),
        SuffixItem("amaze", "ment", "amazement", listOf("amazment", "amazemant", "amaisment"), "Great wonder", "Keep the silent 'e' before consonant suffix -ment.")
    )
    private val suffixL2 = listOf(
        SuffixItem("happy", "ly", "happily", listOf("happyly", "happilly", "hapily"), "In a happy way", "Change 'y' to 'i' before adding -ly!", hideSuffixInVisual = false),
        SuffixItem("big", "est", "biggest", listOf("bigest", "biggist", "biggst"), "The most big", "Double the 'g' after a short vowel: biggest.", hideSuffixInVisual = false),
        SuffixItem("gentle", "ly", "gently", listOf("gentlely", "gentlly", "gentlyy"), "In a gentle way", "Drop -le and add -ly: gentle → gently.", hideSuffixInVisual = false),
        SuffixItem("brave", "er", "braver", listOf("braveer", "bravver", "bravir"), "More brave", "Drop silent 'e' before adding -er.", hideSuffixInVisual = false),
        SuffixItem("angry", "ly", "angrily", listOf("angryly", "angrilly", "angrely"), "In an angry way", "Change 'y' to 'i' before adding -ly.", hideSuffixInVisual = false),
        SuffixItem("hot", "est", "hottest", listOf("hotest", "hottist", "hotst"), "The most hot", "Short vowel + 1 consonant: double the 't' in hottest!", hideSuffixInVisual = false),
        SuffixItem("sunny", "er", "sunnier", listOf("sunnyer", "sunner", "sunyier"), "More sunny", "Change 'y' to 'i' before adding -er: sunnier.", hideSuffixInVisual = false),
        SuffixItem("simple", "ly", "simply", listOf("simplely", "simplly", "simpley"), "In a simple way", "Drop -le and add -ly: simple → simply.", hideSuffixInVisual = false)
    )
    private val suffixL3 = listOf(
        SuffixItem("invent", "tion", "invention", listOf("invension", "invencian", "invenssion"), "Something newly invented", "Root ends in 't', so use -tion!"),
        SuffixItem("magic", "cian", "magician", listOf("magition", "magision", "magission"), "Performs magic tricks", "Jobs & roots ending in 'c' use -cian!"),
        SuffixItem("music", "cian", "musician", listOf("musition", "musision", "musission"), "Plays musical instruments", "Jobs & roots ending in 'c' use -cian!"),
        SuffixItem("explode", "sion", "explosion", listOf("explotion", "explocian", "explossion"), "A loud blast", "Root ends in 'd'/'de', so use -sion!"),
        SuffixItem("discuss", "ssion", "discussion", listOf("discution", "discucian", "discusion"), "A thoughtful talk", "Root ends in 'ss', so use -ssion!"),
        SuffixItem("educate", "tion", "education", listOf("educasion", "educacian", "educassion"), "Learning at school", "Root ends in 'te', so use -tion!"),
        SuffixItem("electric", "cian", "electrician", listOf("electrition", "electrision", "electrission"), "Fixes electrical wiring", "Job ending in 'c' uses -cian!"),
        SuffixItem("divide", "sion", "division", listOf("divition", "divician", "divission"), "Sharing into equal parts", "Root ends in 'de', so use -sion!")
    )
    private val suffixL4 = listOf(
        SuffixItem("fame", "ous", "famous", listOf("fameous", "famious", "famuss"), "Well known by many", "Drop silent 'e' before adding -ous."),
        SuffixItem("danger", "ous", "dangerous", listOf("dangerus", "dangerious", "dangeros"), "Full of danger", "Add -ous to turn 'danger' into an adjective."),
        SuffixItem("courage", "ous", "courageous", listOf("couragous", "couragious", "courageus"), "Very brave", "Keep the 'e' after soft 'g' so it stays soft!"),
        SuffixItem("space", "ious", "spacious", listOf("spatious", "spaceous", "spacus"), "With lots of room", "Root 'space' takes -cious!"),
        SuffixItem("caution", "tious", "cautious", listOf("caucious", "cautous", "cauteous"), "Very careful", "Linked to 'caution', so use -tious!"),
        SuffixItem("poison", "ous", "poisonous", listOf("poisonus", "poisonious", "poisenous"), "Containing poison", "Add -ous directly to 'poison'."),
        SuffixItem("mystery", "ious", "mysterious", listOf("mysteryous", "mysterous", "mystereous"), "Full of mystery", "Change 'y' to 'i' before adding -ous: mysterious."),
        SuffixItem("ambition", "tious", "ambitious", listOf("ambicious", "ambitous", "ambiteous"), "Keen to achieve big goals", "Linked to 'ambition', so use -tious!")
    )
    private val suffixL5 = listOf(
        SuffixItem("adore", "able", "adorable", listOf("adorible", "adoreable", "adorabal"), "Easy to love", "We can say 'adoration', so it uses -able!"),
        SuffixItem("possib-", "ible", "possible", listOf("possable", "posible", "possibel"), "Able to happen", "'possible' takes -ible (no standalone root word)."),
        SuffixItem("depend", "able", "dependable", listOf("dependible", "dependabal", "dependebel"), "Reliable and trustworthy", "Full root word 'depend' takes -able."),
        SuffixItem("differ", "ence", "difference", listOf("differance", "diference", "differense"), "How things differ", "Linked to 'different', so use -ence!"),
        SuffixItem("assist", "ance", "assistance", listOf("assistence", "asistance", "assistans"), "Helpful support", "Linked to 'assistant', so use -ance!"),
        SuffixItem("incred-", "ible", "incredible", listOf("incredable", "incredibel", "incredibul"), "Hard to believe", "'incredible' takes -ible."),
        SuffixItem("comfort", "able", "comfortable", listOf("comfortible", "comfertable", "comfortabal"), "Cosy and relaxing", "Full root word 'comfort' takes -able."),
        SuffixItem("confident", "ence", "confidence", listOf("confidance", "confidense", "confedence"), "Believing in yourself", "Linked to 'confident', so use -ence!")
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
        val suffixTile = if (item.hideSuffixInVisual) "-?" else "-${item.suffix}"
        return MathQuestion(
            id = nextId("eng_suffixes"),
            categoryId = "eng_suffixes",
            level = level,
            relativeScale = scale,
            prompt = "Choose the correctly spelled word with its suffix!",
            englishVisual = EnglishVisual.WordPartsDiagram(
                parts = listOf(item.root to "Root", suffixTile to "Suffix"),
                resultPreview = item.clue
            ),
            inputMode = InputMode.MULTIPLE_CHOICE,
            correctAnswer = item.result,
            choices = uniqueChoices(item.result, item.wrongForms, 4, rng),
            explanation = item.rule,
            speechText = item.result,
            actionCue = "Add SUFFIX"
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
        HomophoneItem("Mia has", "pet rabbits in the hutch.", "two", listOf("to", "too", "tow"), "'two' is the number 2."),
        HomophoneItem("Is", "any rain in the forecast today?", "there", listOf("their", "they're", "theirs"), "'there' is used in 'is there / there are'."),
        HomophoneItem("Can I come to the park", "?", "too", listOf("to", "two", "tow"), "'too' means 'as well'!")
    )
    private val homophonesL2 = listOf(
        HomophoneItem("Can you", "the robins singing outside?", "hear", listOf("here", "hare", "hair"), "'hear' has the word 'ear' inside it!"),
        HomophoneItem("Leave your muddy boots right", "by the door.", "here", listOf("hear", "hair", "hare"), "'here' means in this place."),
        HomophoneItem("The sailing boat crossed the choppy", ".", "sea", listOf("see", "c", "seed"), "'sea' is the salty ocean."),
        HomophoneItem("The bright", "warmed the whole playground.", "sun", listOf("son", "some", "sum"), "'sun' is the star in our sky."),
        HomophoneItem("A chilly wind", "the autumn leaves away.", "blew", listOf("blue", "brew", "bloom"), "'blew' is the past tense of 'blow'."),
        HomophoneItem("Dad bought a bag of white", "for baking scones.", "flour", listOf("flower", "floor", "flow"), "'flour' is used in baking; 'flower' grows in a garden."),
        HomophoneItem("The brave", "rode across the stone bridge.", "knight", listOf("night", "knit", "kite"), "'knight' (silent k) is a medieval warrior."),
        HomophoneItem("Please", "your name neatly at the top.", "write", listOf("right", "ride", "white"), "'write' (silent w) means putting words on paper.")
    )
    private val homophonesL3 = listOf(
        HomophoneItem("I wasn't sure", "to pack a raincoat or sunhat.", "whether", listOf("weather", "wether", "where"), "'whether' expresses a choice; 'weather' is rain/sun."),
        HomophoneItem("Everyone came to the party", "Oliver, who had a cold.", "except", listOf("accept", "expect", "accent"), "'except' means 'not including'."),
        HomophoneItem("May I have a small", "of lemon cake, please?", "piece", listOf("peace", "peas", "pierce"), "Remember: a 'pie'ce of pie!"),
        HomophoneItem("Squeeze the bicycle", "gently at the kerb.", "brake", listOf("break", "brick", "brook"), "'brake' stops a bike or car; 'break' means snap or rest."),
        HomophoneItem("The farmer's horse had a glossy brown", ".", "mane", listOf("main", "mean", "mine"), "'mane' is the hair on a horse or lion's neck."),
        HomophoneItem("She felt delighted to", "the gold medal.", "accept", listOf("except", "expect", "access"), "'accept' means to receive willingly."),
        HomophoneItem("The stormy", "cancelled our ferry crossing.", "weather", listOf("whether", "wether", "water"), "'weather' describes rain, wind, and sunshine."),
        HomophoneItem("The museum was full of calm and", ".", "peace", listOf("piece", "peas", "pace"), "'peace' means calm and quiet.")
    )
    private val homophonesL4 = listOf(
        HomophoneItem("I need to", "my piano scales every evening.", "practise", listOf("practice", "practis", "practiced"), "UK rule: 'practise' with an 's' is the verb!"),
        HomophoneItem("Football", "starts at four o'clock on Tuesday.", "practice", listOf("practise", "practising", "practical"), "UK rule: 'practice' with a 'c' is the noun!"),
        HomophoneItem("Grandad gave me some very wise", ".", "advice", listOf("advise", "advised", "advising"), "'advice' (c) is the noun; 'advise' (s) is the verb."),
        HomophoneItem("Heavy rain can", "the pitch before kick-off.", "affect", listOf("effect", "infect", "effort"), "'affect' is usually the verb (to influence)."),
        HomophoneItem("The dazzling fireworks had a magical", "on the crowd.", "effect", listOf("affect", "effective", "effort"), "'effect' is usually the noun (the result)."),
        HomophoneItem("My older sister passed her test and got a driving", ".", "licence", listOf("license", "licenced", "likeness"), "UK rule: 'licence' (c) is the noun; 'license' (s) is the verb."),
        HomophoneItem("The coach will", "us on warm-up stretches.", "advise", listOf("advice", "advisable", "device"), "UK rule: 'advise' with an 's' is the verb!"),
        HomophoneItem("That pocket", "measures the temperature accurately.", "device", listOf("devise", "divide", "advice"), "'device' (c) is the noun; 'devise' (s) is the verb to invent.")
    )
    private val homophonesL5 = listOf(
        HomophoneItem("The train remained", "at the platform for five minutes.", "stationary", listOf("stationery", "stationer", "stature"), "'stationary' (with 'ar' like 'car') means not moving!"),
        HomophoneItem("We bought rulers and notebooks from the", "shop.", "stationery", listOf("stationary", "station", "statue"), "'stationery' (with 'er' like 'paper') means pens & paper!"),
        HomophoneItem("What a kind", "about my watercolour painting!", "compliment", listOf("complement", "complete", "compliant"), "'compliment' (i) means praise; 'complement' (e) completes."),
        HomophoneItem("The headteacher spoke about the school's", "aims.", "principal", listOf("principle", "prince", "principals"), "'principal' means main/most important (or head)."),
        HomophoneItem("Honesty is an important moral", "to live by.", "principle", listOf("principal", "prince", "print"), "'principle' (ends in -le like 'rule') means a guiding rule."),
        HomophoneItem("Those green cushions", "the yellow curtains beautifully.", "complement", listOf("compliment", "complete", "comply"), "'complement' (with 'e' like 'complete') means to go well with!"),
        HomophoneItem("The hikers crossed the vast sandy", "at dawn.", "desert", listOf("dessert", "decent", "descent"), "'desert' (1 s) is dry sand; 'dessert' (2 s's) is sweet pudding!"),
        HomophoneItem("We had warm apple crumble for", "on Sunday.", "dessert", listOf("desert", "descent", "deserve"), "Remember: you want TWO scoops of 'dessert' (ss)!")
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
            rng = rng,
            actionCue = "Pick HOMOPHONE"
        )
    }

    // 10. Silent Letters & Tricky Patterns (Y3–Y6)
    private data class SilentItem(
        val word: String,
        val missing: String,
        val wrong: List<String>,
        val clue: String,
        val rule: String,
        val missingIndex: Int? = null
    )
    private val silentL1 = listOf(
        SilentItem("knight", "kn", listOf("n", "gn", "wr"), "A medieval warrior in shining armour", "Silent 'k' before 'n': knight.", 0),
        SilentItem("write", "wr", listOf("r", "kn", "wh"), "Put words on paper with a pen", "Silent 'w' before 'r': write.", 0),
        SilentItem("gnome", "gn", listOf("n", "kn", "mn"), "A tiny bearded garden statue", "Silent 'g' before 'n': gnome.", 0),
        SilentItem("wrist", "wr", listOf("r", "wh", "kn"), "Joint between your hand and arm", "Silent 'w' before 'r': wrist.", 0),
        SilentItem("knock", "kn", listOf("n", "gn", "ck"), "Tap on a front door", "Silent 'k' before 'n': knock.", 0),
        SilentItem("knife", "kn", listOf("n", "gn", "wr"), "Used to spread butter on toast", "Silent 'k' before 'n': knife.", 0),
        SilentItem("knee", "kn", listOf("n", "gn", "wr"), "The joint in the middle of your leg", "Silent 'k' before 'n': knee.", 0),
        SilentItem("wrap", "wr", listOf("r", "kn", "wh"), "Cover a birthday present in paper", "Silent 'w' before 'r': wrap.", 0),
        SilentItem("gnat", "gn", listOf("n", "kn", "wr"), "A tiny buzzing flying insect", "Silent 'g' before 'n': gnat.", 0)
    )
    private val silentL2 = listOf(
        SilentItem("lamb", "mb", listOf("m", "mp", "mn"), "A baby sheep in spring", "Silent 'b' after 'm': lamb."),
        SilentItem("thumb", "mb", listOf("m", "mp", "mn"), "Short wide digit on your hand", "Silent 'b' after 'm': thumb."),
        SilentItem("castle", "st", listOf("s", "ss", "sc"), "A stone fortress with turrets", "Silent 't' in '-stle': castle."),
        SilentItem("whistle", "st", listOf("s", "ss", "zt"), "The referee blows this", "Silent 't' in '-stle': whistle."),
        SilentItem("island", "sl", listOf("l", "ll", "zl"), "Land completely surrounded by sea", "Silent 's' in 'island'."),
        SilentItem("autumn", "mn", listOf("m", "n", "mb"), "The season when leaves turn golden", "Silent 'n' after 'm': autumn."),
        SilentItem("crumb", "mb", listOf("m", "mp", "mn"), "A tiny piece of fallen toast", "Silent 'b' after 'm': crumb."),
        SilentItem("listen", "st", listOf("s", "ss", "zt"), "Pay close attention with your ears", "Silent 't' in 'listen'."),
        SilentItem("chalk", "lk", listOf("k", "ck", "rk"), "White stick used on a blackboard", "Silent 'l' before 'k' in 'chalk'.")
    )
    private val ieEiRule = listOf(
        SilentItem("receive", "ei", listOf("ie", "ee", "ea"), "Be given a parcel or letter", "'i' before 'e' except after 'c' (when sound is 'ee'): receive."),
        SilentItem("ceiling", "ei", listOf("ie", "ee", "ea"), "The top inside surface of a room", "'i' before 'e' except after 'c': ceiling."),
        SilentItem("believe", "ie", listOf("ei", "ee", "ea"), "Think that something is true", "'i' before 'e' (no 'c' before it): believe."),
        SilentItem("deceive", "ei", listOf("ie", "ee", "ea"), "Trick someone into believing a lie", "After 'c', use 'ei': deceive."),
        SilentItem("chief", "ie", listOf("ei", "ee", "ea"), "The leader of a group", "'i' before 'e': chief."),
        SilentItem("shield", "ie", listOf("ei", "ee", "ea"), "Held by a knight for protection", "'i' before 'e': shield."),
        SilentItem("receipt", "ei", listOf("ie", "ee", "ea"), "Paper slip showing what you paid", "After 'c', use 'ei': receipt."),
        SilentItem("thief", "ie", listOf("ei", "ee", "ea"), "Someone who steals things", "'i' before 'e' (no 'c' before it): thief.")
    )
    private val oughPatterns = listOf(
        Triple("tough", "rhymes with 'puff'", listOf("rhymes with 'go'", "rhymes with 'blue'", "rhymes with 'off'")),
        Triple("though", "rhymes with 'go'", listOf("rhymes with 'puff'", "rhymes with 'blue'", "rhymes with 'off'")),
        Triple("through", "rhymes with 'blue'", listOf("rhymes with 'go'", "rhymes with 'puff'", "rhymes with 'caught'")),
        Triple("cough", "rhymes with 'off'", listOf("rhymes with 'go'", "rhymes with 'blue'", "rhymes with 'puff'")),
        Triple("bought", "rhymes with 'caught'", listOf("rhymes with 'go'", "rhymes with 'blue'", "rhymes with 'puff'")),
        Triple("plough", "rhymes with 'cow'", listOf("rhymes with 'go'", "rhymes with 'off'", "rhymes with 'blue'")),
        Triple("enough", "rhymes with 'puff'", listOf("rhymes with 'go'", "rhymes with 'blue'", "rhymes with 'cow'")),
        Triple("dough", "rhymes with 'go'", listOf("rhymes with 'off'", "rhymes with 'puff'", "rhymes with 'cow'"))
    )
    private val unstressedVowels = listOf(
        SilentItem("library", "ra", listOf("er", "re", "ru"), "A quiet building full of books", "Say 'lib-ra-ry' clearly to remember the 'a'!"),
        SilentItem("separate", "ar", listOf("er", "ir", "ur"), "Keep two things apart", "Remember: there is 'a rat' inside sep-a-rat-e!"),
        SilentItem("different", "er", listOf("r", "ar", "ir"), "Not the same as another", "Remember the unstressed 'e' in diff-er-ent."),
        SilentItem("chocolate", "o", listOf("u", "a", "e"), "A delicious cocoa treat", "Say 'choc-o-late' to remember the middle 'o'!", missingIndex = 4),
        SilentItem("vegetable", "e", listOf("a", "i", "u"), "Carrots, peas, and broccoli", "Remember: veg-e-table has a middle 'e'!", missingIndex = 3),
        SilentItem("interest", "er", listOf("r", "ar", "or"), "Curiosity about a topic", "Remember the unstressed 'e' in in-ter-est."),
        SilentItem("family", "i", listOf("e", "a", "u"), "Parents, siblings, and relatives", "Say 'fam-i-ly' to remember the middle 'i'!", missingIndex = 3),
        SilentItem("memory", "o", listOf("e", "a", "u"), "Something you remember from the past", "Say 'mem-o-ry' to remember the middle 'o'!", missingIndex = 3)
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
                explanation = item.rule, autoSpeak = true, missingIndex = item.missingIndex, rng = rng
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
                    badgeLabel = "Match SOUND"
                ),
                inputMode = InputMode.MULTIPLE_CHOICE,
                correctAnswer = correctRhyme,
                choices = uniqueChoices(correctRhyme, wrongRhymes, 4, rng),
                explanation = "In British English, '$word' $correctRhyme!",
                speechText = word,
                autoSpeak = true,
                actionCue = "Match SOUND"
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
        val sentence: String,
        val missingIndex: Int? = null
    )

    private val y34L1 = listOf(
        StatutoryWord("believe", "ie", listOf("ei", "ee", "ea"), listOf("beleive", "beleeve", "belive"), "Think something is true", "I believe we can win the match."),
        StatutoryWord("calendar", "ar", listOf("er", "or", "ur"), listOf("calender", "calandar", "callendar"), "Shows all the months and dates", "Mark your birthday on the calendar."),
        StatutoryWord("early", "ear", listOf("er", "ir", "ur"), listOf("erly", "irly", "eerly"), "Before the usual time", "We arrived early for assembly."),
        StatutoryWord("earth", "ear", listOf("er", "ur", "ir"), listOf("erth", "urth", "aerth"), "The planet we live on", "Planet Earth orbits the Sun."),
        StatutoryWord("heart", "ear", listOf("ar", "er", "air"), listOf("hart", "hert", "haert"), "Pumps blood around your body", "Exercise keeps your heart healthy."),
        StatutoryWord("island", "sl", listOf("l", "ll", "zl"), listOf("iland", "iseland", "illand"), "Land surrounded by water", "We took a ferry to the island."),
        StatutoryWord("build", "ui", listOf("i", "iu", "ie"), listOf("bild", "biuld", "bield"), "Construct something piece by piece", "Let's build a sturdy bridge from twigs."),
        StatutoryWord("caught", "augh", listOf("ough", "aw", "or"), listOf("cought", "cawt", "caugh"), "Grabbed something in the air", "She caught the cricket ball cleanly."),
        StatutoryWord("guard", "ua", listOf("a", "au", "ar"), listOf("gard", "gaurd", "gward"), "Keep watch and protect", "Two soldiers stood on guard by the gate."),
        StatutoryWord("guide", "ui", listOf("i", "iu", "ie"), listOf("gide", "giude", "gyde"), "Show someone the right way", "The park ranger was our friendly guide.")
    )
    private val y34L2 = listOf(
        StatutoryWord("address", "dd", listOf("d", "tt", "ss"), listOf("adress", "addres", "adres"), "Where a house is located", "Write the postcode and address clearly."),
        StatutoryWord("appear", "pp", listOf("p", "bb", "pe"), listOf("apear", "appeer", "appere"), "Come into view", "Stars appear as dusk falls."),
        StatutoryWord("bicycle", "yc", listOf("ic", "yk", "ec"), listOf("bycicle", "bicicle", "bicycel"), "Two-wheeled pedal transport", "She rode her bicycle along the path."),
        StatutoryWord("centre", "re", listOf("er", "ar", "or"), listOf("center", "sentre", "centra"), "The exact middle (UK spelling!)", "Stand in the centre of the playground."),
        StatutoryWord("circle", "ir", listOf("ur", "er", "ar"), listOf("sircle", "curcle", "circel"), "A round 2D shape", "Draw a neat circle with a compass."),
        StatutoryWord("different", "ff", listOf("f", "ph", "v"), listOf("diferent", "diffrent", "differant"), "Not the same", "Every snowflake has a different pattern."),
        StatutoryWord("grammar", "mm", listOf("m", "mn", "mb"), listOf("gramar", "grammer", "gramer"), "How sentences are structured", "Good grammar makes writing crystal clear."),
        StatutoryWord("opposite", "pp", listOf("p", "pb", "bb"), listOf("oposite", "oppositte", "oppersite"), "Completely different or facing across", "The bakery is opposite the post office."),
        StatutoryWord("possible", "ss", listOf("s", "c", "sc"), listOf("posible", "possable", "possibel"), "Able to be done", "Anything is possible with steady practice."),
        StatutoryWord("suppose", "pp", listOf("p", "pb", "bb"), listOf("supose", "suposse", "supoze"), "Think or guess something is likely", "I suppose we should bring umbrellas.")
    )
    private val y34L3 = listOf(
        StatutoryWord("favourite", "our", listOf("or", "er", "ar"), listOf("favorite", "faverite", "favouret"), "Most loved (UK spelling!)", "My favourite subject is English."),
        StatutoryWord("library", "ra", listOf("er", "re", "ar"), listOf("libary", "librery", "liberry"), "Room full of books to borrow", "We chose adventure books from the library."),
        StatutoryWord("medicine", "ci", listOf("si", "se", "ce"), listOf("medisine", "medecine", "medicin"), "Helps you feel better when ill", "The doctor prescribed some medicine."),
        StatutoryWord("minute", "nu", listOf("ni", "ne", "no"), listOf("minite", "minit", "minuet"), "Sixty seconds", "Wait just one minute, please!"),
        StatutoryWord("quarter", "qu", listOf("kw", "k", "cw"), listOf("kwarter", "quater", "quorter"), "One of four equal parts", "Cut the orange into quarters."),
        StatutoryWord("question", "ti", listOf("ch", "sh", "si"), listOf("queschun", "queshion", "qestion"), "A sentence that asks something", "Put up your hand to ask a question."),
        StatutoryWord("peculiar", "ar", listOf("er", "or", "ur"), listOf("peculier", "peculyar", "piculiar"), "Strange or unusual", "We spotted a peculiar purple mushroom."),
        StatutoryWord("popular", "ar", listOf("er", "or", "ur"), listOf("populer", "popylar", "popullar"), "Liked by lots of people", "Rounders is a popular summer game."),
        StatutoryWord("regular", "ar", listOf("er", "or", "ur"), listOf("reguler", "regylar", "regullar"), "Happening at steady intervals", "Take regular breaks while reading."),
        StatutoryWord("special", "ci", listOf("sh", "ti", "si"), listOf("speshal", "spetial", "speshial"), "Extra important or unique", "We baked a special cake for Gran.")
    )
    private val y34L4 = listOf(
        StatutoryWord("disappear", "pp", listOf("p", "sp", "ss"), listOf("dissappear", "disapear", "dissapear"), "Vanish from sight", "The magician made the coin disappear."),
        StatutoryWord("experience", "ie", listOf("ei", "ea", "ee"), listOf("expirience", "experiance", "expeirence"), "Something you live through", "Camping in Wales was a great experience."),
        StatutoryWord("knowledge", "dg", listOf("j", "g", "ge"), listOf("knowlege", "noledge", "knowledg"), "Facts and skills you have learned", "Reading builds your knowledge every day."),
        StatutoryWord("separate", "ar", listOf("er", "ur", "ir"), listOf("seperate", "seprate", "separat"), "Keep apart into groups", "Sort the plastic into separate bins."),
        StatutoryWord("February", "ru", listOf("u", "er", "ro"), listOf("Febuary", "Febrary", "Februry"), "The shortest month of the year", "February has twenty-eight days most years."),
        StatutoryWord("surprise", "ur", listOf("er", "ir", "or"), listOf("suprise", "surprize", "serprise"), "An unexpected happy event", "We planned a surprise birthday tea."),
        StatutoryWord("accident", "cc", listOf("c", "ck", "k"), listOf("acident", "accidant", "acksident"), "Something unplanned that happens", "The cup fell off the table by accident."),
        StatutoryWord("exercise", "ci", listOf("si", "s", "se"), listOf("exersise", "exersize", "excercise"), "Active movement to stay fit", "Daily exercise keeps your body strong."),
        StatutoryWord("important", "an", listOf("en", "in", "on"), listOf("importent", "importint", "inportant"), "Of great value or meaning", "Kindness is the most important rule."),
        StatutoryWord("remember", "em", listOf("im", "am", "um"), listOf("remmember", "remamber", "remembr"), "Keep something in your mind", "Remember to pack your reading folder.", missingIndex = 3)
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
                autoSpeak = true, missingIndex = item.missingIndex, rng = rng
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
                    badgeLabel = "Pick CORRECT spelling"
                ),
                inputMode = InputMode.MULTIPLE_CHOICE,
                correctAnswer = item.word,
                choices = uniqueChoices(item.word, item.wrongSpellings, 4, rng),
                explanation = "The correct UK spelling is '${item.word}'.",
                speechText = item.word,
                speechSentence = item.sentence,
                autoSpeak = true,
                actionCue = "Pick CORRECT spelling"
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
        StatutoryWord("definite", "ni", listOf("na", "ne", "no"), listOf("definate", "defenite", "definit"), "Certain and clear (remember: finite!)", "We have a definite date for the concert."),
        StatutoryWord("achieve", "ie", listOf("ei", "ee", "ea"), listOf("acheive", "acheeve", "achive"), "Succeed in reaching a goal", "Hard work helps you achieve your goals."),
        StatutoryWord("curiosity", "io", listOf("eo", "ia", "iu"), listOf("curiousity", "cureosity", "curiosety"), "Strong eagerness to learn", "Curiosity led the scientist to a discovery."),
        StatutoryWord("equip", "qu", listOf("kw", "k", "cw"), listOf("ekwipp", "equipp", "ecwip"), "Supply with needed tools", "We must equip the tent with torches."),
        StatutoryWord("shoulder", "ou", listOf("o", "ow", "oa"), listOf("sholder", "showlder", "sholdor"), "Joint between your neck and arm", "She slung the rucksack over her shoulder.")
    )
    private val y56L2 = listOf(
        StatutoryWord("accommodate", "cc", listOf("c", "ck", "k"), listOf("acommodate", "accomodate", "acomodate"), "Provide room for (2 c's, 2 m's!)", "The hostel can accommodate fifty pupils."),
        StatutoryWord("aggressive", "gg", listOf("g", "c", "dg"), listOf("agressive", "aggresive", "agresive"), "Forceful or ready to attack", "Keep calm around aggressive geese."),
        StatutoryWord("committee", "mm", listOf("m", "mn", "mb"), listOf("comittee", "commitee", "committe"), "Group that makes decisions (2 m's, 2 t's, 2 e's!)", "The eco-committee planted oak saplings."),
        StatutoryWord("embarrass", "rr", listOf("r", "rs", "rh"), listOf("embarass", "embaras", "embarraas"), "Make someone feel shy (2 r's, 2 s's!)", "Don't let a tiny slip embarrass you."),
        StatutoryWord("exaggerate", "gg", listOf("g", "j", "dg"), listOf("exagerate", "exagerrate", "exajerate"), "Make something sound bigger than it is", "Try not to exaggerate the size of the fish!"),
        StatutoryWord("necessary", "ss", listOf("s", "c", "cc"), listOf("neccessary", "necesary", "neccesary"), "Essential (1 collar 'c', 2 sleeves 'ss'!)", "A waterproof coat is necessary in Scotland."),
        StatutoryWord("apparent", "pp", listOf("p", "pb", "bb"), listOf("aparent", "apparant", "aperent"), "Clearly visible or obvious", "It soon became apparent that rain was coming."),
        StatutoryWord("recommend", "mm", listOf("m", "mn", "mb"), listOf("recomend", "reccommend", "reccomend"), "Suggest something as very good", "I highly recommend that adventure novel."),
        StatutoryWord("communicate", "mm", listOf("m", "mn", "nm"), listOf("comunicate", "communiccate", "communeicate"), "Share ideas with others", "Dolphins communicate using clicks and whistles."),
        StatutoryWord("community", "mm", listOf("m", "mn", "nm"), listOf("comunity", "communnity", "comunitty"), "People living in the same area", "Our whole community helped tidy the park.")
    )
    private val y56L3 = listOf(
        StatutoryWord("environment", "nm", listOf("m", "n", "mn"), listOf("enviroment", "enviranment", "enviornment"), "The natural world around us", "Recycling helps protect our environment."),
        StatutoryWord("government", "nm", listOf("m", "n", "mn"), listOf("goverment", "governmant", "guvernment"), "Group that runs a country", "The UK government meets in Westminster."),
        StatutoryWord("parliament", "ia", listOf("a", "e", "ai"), listOf("parlament", "parliment", "parliamant"), "Where UK laws are debated", "Big Ben stands beside the Houses of Parliament."),
        StatutoryWord("rhythm", "hy", listOf("i", "y", "hi"), listOf("rythm", "rithm", "rhythym"), "A steady musical beat", "Clap in time with the drum's rhythm."),
        StatutoryWord("yacht", "ch", listOf("t", "sh", "gh"), listOf("yot", "yatch", "yaht"), "A sleek sailing boat", "A white yacht glided across the harbour."),
        StatutoryWord("queue", "ue", listOf("ew", "oo", "eu"), listOf("que", "qeue", "cueue"), "A neat line of people waiting", "We joined the queue for fish and chips.", missingIndex = 3),
        StatutoryWord("muscle", "sc", listOf("s", "c", "ss"), listOf("mussle", "musel", "muscel"), "Body tissue that moves your bones", "Stretching keeps every muscle healthy."),
        StatutoryWord("soldier", "di", listOf("j", "g", "ge"), listOf("soljer", "solder", "soilder"), "Member of an army", "The Roman soldier marched along Hadrian's Wall."),
        StatutoryWord("stomach", "ch", listOf("k", "ck", "c"), listOf("stomack", "stomak", "stummach"), "Organ that digests your food", "My stomach rumbled right before lunchtime."),
        StatutoryWord("twelfth", "lf", listOf("f", "v", "lv"), listOf("twelth", "twelvth", "twelf"), "Number 12 in order", "Her birthday is on the twelfth of May.")
    )
    private val y56L4 = listOf(
        StatutoryWord("conscience", "sc", listOf("s", "c", "sh"), listOf("concience", "consience", "conshience"), "Inner sense of right and wrong (con + science!)", "Her conscience told her to return the coin."),
        StatutoryWord("mischievous", "ie", listOf("ei", "ee", "i"), listOf("mischevious", "mischievious", "mischevous"), "Playfully naughty (3 syllables!)", "The mischievous puppy hid Dad's slippers."),
        StatutoryWord("lightning", "tn", listOf("ten", "ton", "tin"), listOf("lightening", "litening", "lightining"), "Flash of electricity in a storm (no 'e'!)", "A bright fork of lightning lit the hills."),
        StatutoryWord("privilege", "le", listOf("la", "li", "el"), listOf("privilage", "priviledge", "privelege"), "A special honour or advantage", "It was a privilege to meet the author."),
        StatutoryWord("sincerely", "ce", listOf("se", "si", "s"), listOf("sinserely", "sincerly", "sinceerly"), "Used to end a formal letter", "Yours sincerely, Year 6 Class."),
        StatutoryWord("thorough", "ou", listOf("o", "ow", "oo"), listOf("thorow", "thurough", "thorogh"), "Careful and complete", "The detective did a thorough search."),
        StatutoryWord("guarantee", "ua", listOf("a", "au", "ar"), listOf("garantee", "gaurantee", "guarantie"), "A firm promise or assurance", "The coat comes with a five-year guarantee."),
        StatutoryWord("restaurant", "au", listOf("o", "ou", "a"), listOf("resturant", "resteraunt", "restorant"), "A place where meals are served", "We celebrated Nan's birthday at a cosy restaurant."),
        StatutoryWord("temperature", "er", listOf("r", "ar", "ur"), listOf("temprature", "temperture", "temparature"), "How hot or cold something is", "The thermometer recorded a chilly temperature."),
        StatutoryWord("pronunciation", "nu", listOf("nou", "na", "no"), listOf("pronounciation", "pronunciasion", "pronunsation"), "How a word is spoken aloud", "Practise the clear pronunciation of new words.")
    )

    private val satsErrorSentences = listOf(
        Triple("It is neccessary to bring a pencil.", "neccessary", "Spell 'necessary' with 1 'c' and 2 's's (1 collar, 2 sleeves)."),
        Triple("We must protect our local enviroment.", "enviroment", "'environment' has a silent 'n' before 'm': environ-ment."),
        Triple("A bright flash of lightening struck.", "lightening", "Storm flash is 'lightning' (without an 'e')."),
        Triple("We joined the long que for tickets.", "que", "'queue' ends in u-e-u-e!"),
        Triple("My freind won the spelling trophy.", "freind", "'friend' is spelled with 'ie': fri-end."),
        Triple("The cheeky fox was very mischevious.", "mischevious", "'mischievous' has 3 syllables: mis-chie-vous (no extra 'i')."),
        Triple("We have a definate date for sports day.", "definate", "'definite' has 'finite' inside it — never '-ate'!"),
        Triple("The hostel can accomodate forty pupils.", "accomodate", "'accommodate' has double 'c' AND double 'm'!"),
        Triple("Clap steadily to the drum's rythm.", "rythm", "'rhythm' has two 'h's: r-h-y-t-h-m!"),
        Triple("The goverment announced a new park.", "goverment", "'government' keeps the 'n' from 'govern': govern-ment.")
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
                explanation = rule,
                actionCue = "Tap MISSPELLED word"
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
                autoSpeak = true, missingIndex = item.missingIndex, rng = rng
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
                    badgeLabel = "Pick CORRECT spelling"
                ),
                inputMode = InputMode.MULTIPLE_CHOICE,
                correctAnswer = item.word,
                choices = uniqueChoices(item.word, item.wrongSpellings, 4, rng),
                explanation = "Correct spelling: '${item.word}'.",
                speechText = item.word,
                speechSentence = item.sentence,
                autoSpeak = true,
                actionCue = "Pick CORRECT spelling"
            )
        }
    }
}
