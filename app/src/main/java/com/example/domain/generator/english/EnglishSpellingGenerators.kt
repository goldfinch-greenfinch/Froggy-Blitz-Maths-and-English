package com.example.domain.generator.english

import com.example.domain.generator.DifficultyPhasing
import com.example.domain.generator.english.EnglishGenHelpers.audioSpellingQuestion
import com.example.domain.generator.english.EnglishGenHelpers.clozeMcqQuestion
import com.example.domain.generator.english.EnglishGenHelpers.letterScrambleQuestion
import com.example.domain.generator.english.EnglishGenHelpers.missingLettersQuestion
import com.example.domain.generator.english.EnglishGenHelpers.nextId
import com.example.domain.generator.english.EnglishGenHelpers.pick
import com.example.domain.generator.english.EnglishGenHelpers.pickPhased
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
    // Ordered developmentally: simple -s -> familiar -es -> 3rd-person verb -es
    private val pluralSEs = listOf(
        InflectItem("frog", "frogs", listOf("froges", "frogies", "froggs"), "Most nouns just add -s."),
        InflectItem("book", "books", listOf("bookes", "bookies", "bookss"), "Most nouns just add -s."),
        InflectItem("box", "boxes", listOf("boxs", "boxies", "boxses"), "Words ending in -x add -es."),
        InflectItem("bus", "buses", listOf("buss", "busies", "busess"), "Words ending in -s add -es."),
        InflectItem("fox", "foxes", listOf("foxs", "foxies", "foxses"), "Words ending in -x add -es."),
        InflectItem("bush", "bushes", listOf("bushs", "bushies", "bushess"), "Words ending in -sh add -es."),
        InflectItem("dish", "dishes", listOf("dishs", "dishies", "dishess"), "Words ending in -sh add -es."),
        InflectItem("bench", "benches", listOf("benchs", "benchies", "benchess"), "Words ending in -ch add -es."),
        InflectItem("watch", "watches", listOf("watchs", "watchies", "watchess"), "Words ending in -ch add -es."),
        InflectItem("glass", "glasses", listOf("glasss", "glasies", "glassies"), "Words ending in -ss add -es."),
        InflectItem("catch (with 'he')", "catches", listOf("catchs", "catchies", "catchess"), "3rd-person verbs ending in -ch add -es!"),
        InflectItem("wash (with 'she')", "washes", listOf("washs", "washies", "washess"), "3rd-person verbs ending in -sh add -es!"),
        InflectItem("buzz (with 'it')", "buzzes", listOf("buzzs", "buzies", "buzzess"), "3rd-person verbs ending in -zz add -es!")
    )
    // Ordered consonant+y (-ies) -> vowel+y contrast (-s)
    private val pluralIes = listOf(
        InflectItem("baby", "babies", listOf("babys", "babyes", "babeys"), "Consonant + y changes to -ies."),
        InflectItem("puppy", "puppies", listOf("puppys", "puppyes", "pupies"), "Consonant + y changes to -ies."),
        InflectItem("berry", "berries", listOf("berrys", "berryes", "beries"), "Consonant + y changes to -ies."),
        InflectItem("story", "stories", listOf("storys", "storyes", "storeis"), "Consonant + y changes to -ies."),
        InflectItem("city", "cities", listOf("citys", "cityes", "citties"), "Consonant + y changes to -ies."),
        InflectItem("penny", "pennies", listOf("pennys", "pennyes", "penies"), "Consonant + y changes to -ies."),
        InflectItem("butterfly", "butterflies", listOf("butterflys", "butterflyes", "butterfleis"), "Consonant + y changes to -ies."),
        InflectItem("key", "keys", listOf("keies", "keyes", "kies"), "Vowel + y just adds -s!"),
        InflectItem("monkey", "monkeys", listOf("monkies", "monkeyes", "monkeies"), "Vowel + y just adds -s!"),
        InflectItem("donkey", "donkeys", listOf("donkies", "donkeyes", "donkeies"), "Vowel + y just adds -s!")
    )
    // Ordered simple -d -> clear drop-e -ing -> confusable pairs (hoped/hopped, shining/shinning)
    private val dropEIngEd = listOf(
        InflectItem("wave + ed", "waved", listOf("waveed", "wavved", "wavd"), "Drop the silent 'e' and add -ed: waved."),
        InflectItem("race + ed", "raced", listOf("raceed", "racced", "racd"), "Just add -d to verbs ending in silent 'e'."),
        InflectItem("dance + ed", "danced", listOf("danceed", "dancced", "dancd"), "Just add -d when a word ends in silent 'e'."),
        InflectItem("make + ing", "making", listOf("makeing", "makking", "makng"), "Drop the silent 'e' before adding -ing."),
        InflectItem("bake + ing", "baking", listOf("bakeing", "bakking", "bakng"), "Drop the silent 'e' before adding -ing."),
        InflectItem("smile + ing", "smiling", listOf("smileing", "smilling", "smyleing"), "Drop the silent 'e' before adding -ing."),
        InflectItem("ride + ing", "riding", listOf("rideing", "ridding", "ryding"), "Drop the silent 'e' before adding -ing."),
        InflectItem("hope + ed", "hoped", listOf("hopeed", "hopped", "hopd"), "Drop the silent 'e' and add -ed (not hopped!)."),
        InflectItem("shine + ing", "shining", listOf("shineing", "shinning", "shynning"), "Drop the silent 'e' before adding -ing."),
        InflectItem("write + ing", "writing", listOf("writeing", "writting", "writng"), "Drop the silent 'e' before adding -ing.")
    )
    // Ordered simple CVC doubling -> CCVC blend doubling
    private val doubleConsonant = listOf(
        InflectItem("hop + ing", "hopping", listOf("hoping", "hopeing", "hoppng"), "Short vowel + 1 consonant: double the p!"),
        InflectItem("run + ing", "running", listOf("runing", "runng", "runneing"), "Short vowel + 1 consonant: double the n!"),
        InflectItem("pat + ed", "patted", listOf("pated", "patd", "pateed"), "Short vowel + 1 consonant: double the t!"),
        InflectItem("dig + ing", "digging", listOf("diging", "digeing", "diggng"), "Short vowel + 1 consonant: double the g!"),
        InflectItem("stop + ed", "stopped", listOf("stoped", "stopt", "stopeed"), "Short vowel + 1 consonant: double the p!"),
        InflectItem("clap + ed", "clapped", listOf("claped", "clapt", "clapeed"), "Short vowel + 1 consonant: double the p!"),
        InflectItem("swim + ing", "swimming", listOf("swiming", "swimeing", "swimmng"), "Short vowel + 1 consonant: double the m!"),
        InflectItem("skip + ing", "skipping", listOf("skiping", "skipeing", "skippng"), "Short vowel + 1 consonant: double the p!"),
        InflectItem("drop + ed", "dropped", listOf("droped", "dropt", "dropeed"), "Short vowel + 1 consonant: double the p!"),
        InflectItem("plan + ed", "planned", listOf("planed", "plant", "plannd"), "Short vowel + 1 consonant: double the n!")
    )
    // Ordered -f/-fe -> -ves -> vowel-change irregulars -> zero/irregular plurals
    private val irregularPlurals = listOf(
        InflectItem("leaf", "leaves", listOf("leafs", "leafes", "leavs"), "Change -f to -ves: leaf → leaves."),
        InflectItem("wolf", "wolves", listOf("wolfs", "wolfes", "wolvies"), "Words ending in -f often change to -ves."),
        InflectItem("loaf", "loaves", listOf("loafs", "loafes", "loavs"), "Change -f to -ves: loaf → loaves."),
        InflectItem("shelf", "shelves", listOf("shelfs", "shelfes", "shelvs"), "Change -f to -ves: shelf → shelves."),
        InflectItem("knife", "knives", listOf("knifes", "knifves", "knive"), "Change -fe to -ves: knife → knives."),
        InflectItem("foot", "feet", listOf("foots", "footes", "feets"), "'foot' has the irregular plural 'feet'."),
        InflectItem("tooth", "teeth", listOf("tooths", "toothes", "teeths"), "'tooth' has the irregular plural 'teeth'."),
        InflectItem("goose", "geese", listOf("gooses", "geeses", "goosies"), "'goose' becomes 'geese' in the plural."),
        InflectItem("mouse", "mice", listOf("mouses", "mices", "mousies"), "'mouse' becomes 'mice' in the plural."),
        InflectItem("child", "children", listOf("childs", "childes", "childrens"), "'child' has the irregular plural 'children'."),
        InflectItem("person", "people", listOf("persons", "peoples", "persones"), "'person' usually becomes 'people' in the plural."),
        InflectItem("sheep", "sheep", listOf("sheeps", "sheepes", "shoop"), "'sheep' stays the same in the plural!")
    )

    fun generatePluralsInflections(level: Int, scale: Double, rng: Random): MathQuestion {
        val (basePrompt, list) = when (level) {
            1 -> "What is the correct plural?" to pluralSEs
            2 -> "Turn this noun into its plural!" to pluralIes
            3 -> "Build the verb ending carefully!" to dropEIngEd
            4 -> "Watch the short vowel! Choose the right spelling:" to doubleConsonant
            else -> "Choose the correct plural for this tricky noun!" to irregularPlurals
        }
        val picked = pickPhased(list, scale, rng)
        val item = picked.value
        val isVerbForm = level in 3..4 || item.base.contains(" + ") || item.base.contains("(with ")
        val prompt = if (level == 1 && isVerbForm) "What is the correct verb ending?" else basePrompt
        val cue = if (isVerbForm) "Add VERB ENDING" else "Make PLURAL"
        return MathQuestion(
            id = nextId("eng_plurals_inflections"),
            categoryId = "eng_plurals_inflections",
            level = level,
            relativeScale = picked.scale,
            prompt = prompt,
            englishVisual = EnglishVisual.HighlightQuoteCard(
                text = item.base,
                badgeLabel = cue
            ),
            inputMode = InputMode.MULTIPLE_CHOICE,
            correctAnswer = item.form,
            choices = uniqueChoices(item.form, item.distractors, 4, rng),
            explanation = item.rule,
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
    // Ordered developmentally: transparent un- -> dis-
    private val prefixL1 = listOf(
        PrefixItem("un", "happy", "unhappy", "not happy", listOf("dis", "re", "pre"), listOf("happy again", "very happy", "before being happy")),
        PrefixItem("un", "kind", "unkind", "not kind", listOf("dis", "mis", "sub"), listOf("kind again", "under kind", "between kind")),
        PrefixItem("un", "fair", "unfair", "not fair", listOf("dis", "re", "mis"), listOf("fair again", "fair beforehand", "very fair")),
        PrefixItem("un", "lock", "unlock", "open a lock", listOf("dis", "re", "in"), listOf("lock twice", "lock wrongly", "lock beforehand")),
        PrefixItem("un", "tie", "untie", "undo a knot", listOf("dis", "re", "mis"), listOf("tie again", "tie too tightly", "tie beforehand")),
        PrefixItem("dis", "like", "dislike", "not like something", listOf("un", "re", "pre"), listOf("like again", "like beforehand", "like deeply")),
        PrefixItem("dis", "agree", "disagree", "not agree", listOf("un", "re", "pre"), listOf("agree again", "agree before", "agree quietly")),
        PrefixItem("dis", "obey", "disobey", "refuse to obey", listOf("un", "re", "il"), listOf("obey again", "obey quickly", "obey before")),
        PrefixItem("dis", "appear", "disappear", "vanish from sight", listOf("un", "mis", "im"), listOf("appear again", "appear slowly", "appear underneath")),
        PrefixItem("dis", "honest", "dishonest", "not truthful", listOf("un", "re", "pre"), listOf("very honest", "honest again", "honest before"))
    )
    // Ordered developmentally: re- -> pre- -> mis- -> de- (de- sits in indices 8..11 so mid scale hits it)
    private val prefixL2 = listOf(
        PrefixItem("re", "play", "replay", "play again", listOf("mis", "un", "in"), listOf("play badly", "stop playing", "play beforehand")),
        PrefixItem("re", "build", "rebuild", "build again", listOf("mis", "dis", "un"), listOf("build wrongly", "tear down", "build underneath")),
        PrefixItem("re", "write", "rewrite", "write again", listOf("mis", "dis", "pre"), listOf("write wrongly", "write before", "stop writing")),
        PrefixItem("pre", "heat", "preheat", "heat before baking", listOf("re", "mis", "dis"), listOf("heat again later", "cool down", "heat wrongly")),
        PrefixItem("pre", "view", "preview", "see before it opens", listOf("mis", "un", "dis"), listOf("see wrongly", "see again", "hide from view")),
        PrefixItem("mis", "place", "misplace", "put in the wrong place", listOf("re", "pre", "sub"), listOf("place neatly again", "place underneath", "place beforehand")),
        PrefixItem("mis", "spell", "misspell", "spell wrongly", listOf("dis", "pre", "sub"), listOf("spell again", "spell beforehand", "spell loudly")),
        PrefixItem("mis", "behave", "misbehave", "behave badly", listOf("re", "pre", "un"), listOf("behave again", "behave beforehand", "behave underneath")),
        // Year 5 statutory verb prefix: de-
        PrefixItem("de", "frost", "defrost", "remove frost or ice from frozen food", listOf("re", "mis", "pre"), listOf("freeze again", "freeze beforehand", "freeze wrongly")),
        PrefixItem("de", "mist", "demist", "clear mist from a chilly car window", listOf("re", "mis", "pre"), listOf("mist up again", "mist beforehand", "mist wrongly")),
        PrefixItem("de", "code", "decode", "crack a secret code into plain words", listOf("mis", "pre", "sub"), listOf("hide in code again", "write code wrongly", "code underneath")),
        PrefixItem("de", "compose", "decompose", "rot and break down naturally", listOf("re", "pre", "mis"), listOf("compose music again", "compose beforehand", "compose wrongly"))
    )
    // Ordered developmentally: in- -> im- -> il-/ir- assimilation rules
    private val prefixL3 = listOf(
        PrefixItem("in", "correct", "incorrect", "not correct", listOf("im", "il", "ir"), listOf("correct again", "before correcting", "underneath"), "Use in- before most other consonants."),
        PrefixItem("in", "visible", "invisible", "unable to be seen", listOf("im", "il", "ir"), listOf("seen again", "seen beforehand", "seen underneath"), "Use in- before roots starting with v."),
        PrefixItem("im", "polite", "impolite", "rude or not polite", listOf("in", "il", "ir"), listOf("polite again", "beforehand", "extra polite"), "Use im- before roots starting with p."),
        PrefixItem("im", "possible", "impossible", "not possible", listOf("in", "il", "ir"), listOf("possible again", "beforehand", "underneath"), "Use im- before roots starting with p or m."),
        PrefixItem("im", "patient", "impatient", "not patient", listOf("in", "il", "ir"), listOf("patient again", "very patient", "between patients"), "Use im- before roots starting with p."),
        PrefixItem("im", "mature", "immature", "not fully grown or mature", listOf("in", "il", "ir"), listOf("grown again", "written by yourself", "under the ground"), "Use im- before roots starting with m."),
        PrefixItem("il", "legal", "illegal", "against the law", listOf("in", "im", "ir"), listOf("legal again", "before the law", "under the law"), "Use il- before roots starting with l."),
        PrefixItem("il", "logical", "illogical", "not making logical sense", listOf("in", "im", "ir"), listOf("logical again", "between logic", "before logic"), "Use il- before roots starting with l."),
        PrefixItem("ir", "regular", "irregular", "not following a regular pattern", listOf("in", "im", "il"), listOf("regular again", "under a pattern", "before a pattern"), "Use ir- before roots starting with r."),
        PrefixItem("ir", "responsible", "irresponsible", "not acting responsibly", listOf("in", "im", "il"), listOf("responsible again", "between people", "beforehand"), "Use ir- before roots starting with r.")
    )
    // Ordered developmentally: super-/sub- -> over- -> inter-/anti-/auto-
    private val prefixL4 = listOf(
        PrefixItem("super", "hero", "superhero", "a hero with extraordinary powers", listOf("sub", "anti", "inter"), listOf("under a hero", "against a hero", "between heroes")),
        PrefixItem("super", "market", "supermarket", "an extra-large food shop", listOf("sub", "anti", "inter"), listOf("under a market", "against a market", "before a market")),
        PrefixItem("sub", "marine", "submarine", "a vessel that goes under the sea", listOf("super", "inter", "auto"), listOf("above the clouds", "between two seas", "driving by itself")),
        PrefixItem("sub", "heading", "subheading", "a smaller title beneath a main heading", listOf("inter", "auto", "anti"), listOf("a title written by yourself", "against a heading", "above every heading")),
        // Year 5 statutory verb prefix: over-
        PrefixItem("over", "cook", "overcook", "cook food for too long", listOf("sub", "inter", "anti"), listOf("cook underneath", "cook between meals", "cook against rules")),
        PrefixItem("over", "turn", "overturn", "tip or flip completely upside down", listOf("sub", "auto", "anti"), listOf("turn underneath", "turn by itself", "turn before")),
        PrefixItem("over", "hear", "overhear", "hear someone talking by chance", listOf("sub", "anti", "inter"), listOf("hear underneath", "refuse to hear", "hear by yourself")),
        PrefixItem("over", "react", "overreact", "react far too strongly to something", listOf("sub", "anti", "auto"), listOf("react underneath", "refuse to react", "react by itself")),
        PrefixItem("inter", "act", "interact", "act or communicate with each other", listOf("sub", "auto", "anti"), listOf("act underneath", "refuse to act", "act before")),
        PrefixItem("inter", "national", "international", "between different nations", listOf("sub", "auto", "anti"), listOf("under a nation", "written by yourself", "against a nation")),
        PrefixItem("anti", "clockwise", "anticlockwise", "turning the opposite way to clock hands", listOf("auto", "sub", "super"), listOf("turning under a clock", "turning by itself", "between two clocks")),
        PrefixItem("auto", "biography", "autobiography", "a life story written by yourself", listOf("sub", "inter", "anti"), listOf("written under the sea", "between two stories", "against a story"))
    )

    fun generatePrefixes(level: Int, scale: Double, rng: Random): MathQuestion {
        val pool = when (level) {
            1 -> prefixL1
            2 -> prefixL2
            3 -> prefixL3
            4 -> prefixL4
            else -> prefixL2 + prefixL3 + prefixL4
        }
        val picked = pickPhased(pool, scale, rng)
        val item = picked.value
        val noteSuffix = if (item.ruleNote.isNotBlank()) " ${item.ruleNote}" else ""
        return if (level == 5 && DifficultyPhasing.pickTier2(scale, rng) == 1) {
            MathQuestion(
                id = nextId("eng_prefixes"),
                categoryId = "eng_prefixes",
                level = 5,
                relativeScale = picked.scale,
                prompt = "Find the meaning of the word",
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
                relativeScale = picked.scale,
                prompt = "Add the right prefix to match the meaning",
                englishVisual = EnglishVisual.WordPartsDiagram(
                    parts = listOf("?-" to "Prefix", item.root to "Root"),
                    resultPreview = "Meaning: ${item.meaning}"
                ),
                inputMode = InputMode.MULTIPLE_CHOICE,
                correctAnswer = "${item.prefix}-",
                choices = uniqueChoices("${item.prefix}-", item.wrongPrefixes.map { "$it-" }, 4, rng),
                explanation = "'${item.prefix}-' + '${item.root}' = '${item.result}' (${item.meaning}).$noteSuffix",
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
        SuffixItem("play", "ful", "playful", listOf("playfull", "plaiful", "playfel"), "Full of play", "The suffix -ful always has one 'l'."),
        SuffixItem("help", "ful", "helpful", listOf("helpfull", "helphul", "helpfel"), "Ready to help", "The suffix -ful always has just one 'l'."),
        SuffixItem("kind", "ness", "kindness", listOf("kindnes", "kindniss", "kindnass"), "Being kind", "Add -ness directly to the root 'kind'."),
        SuffixItem("dark", "ness", "darkness", listOf("darknes", "darkniss", "darknass"), "No light at all", "Add -ness directly to 'dark'."),
        SuffixItem("fear", "less", "fearless", listOf("fearles", "fearliss", "feirless"), "Without any fear", "Add -less directly to the root 'fear'."),
        SuffixItem("enjoy", "ment", "enjoyment", listOf("enjoymant", "enjoiment", "enjoymnt"), "Feeling of fun", "Add -ment directly to 'enjoy'."),
        SuffixItem("care", "ful", "careful", listOf("carefull", "carful", "carefel"), "Full of care", "The suffix -ful only has one 'l'!"),
        SuffixItem("hope", "less", "hopeless", listOf("hopless", "hopeles", "hopeliss"), "Without hope", "Keep the silent 'e' before a consonant suffix (-less)."),
        SuffixItem("move", "ment", "movement", listOf("movment", "movemant", "moovment"), "The act of moving", "Keep the silent 'e' before consonant suffix -ment."),
        SuffixItem("amaze", "ment", "amazement", listOf("amazment", "amazemant", "amaisment"), "Great wonder", "Keep the silent 'e' before consonant suffix -ment.")
    )
    private val suffixL2 = listOf(
        SuffixItem("brave", "er", "braver", listOf("braveer", "bravver", "bravir"), "More brave", "Drop silent 'e' before adding -er.", hideSuffixInVisual = false),
        SuffixItem("big", "est", "biggest", listOf("bigest", "biggist", "biggst"), "Largest of all", "Double the 'g' after a short vowel: biggest.", hideSuffixInVisual = false),
        SuffixItem("hot", "est", "hottest", listOf("hotest", "hottist", "hotst"), "Warmest of all", "Short vowel + 1 consonant: double the 't' in hottest!", hideSuffixInVisual = false),
        SuffixItem("happy", "ly", "happily", listOf("happyly", "happilly", "hapily"), "In a happy way", "Change 'y' to 'i' before adding -ly!", hideSuffixInVisual = false),
        SuffixItem("sunny", "er", "sunnier", listOf("sunnyer", "sunner", "sunyier"), "More sunny", "Change 'y' to 'i' before adding -er: sunnier.", hideSuffixInVisual = false),
        SuffixItem("angry", "ly", "angrily", listOf("angryly", "angrilly", "angrely"), "In an angry way", "Change 'y' to 'i' before adding -ly.", hideSuffixInVisual = false),
        SuffixItem("heavy", "est", "heaviest", listOf("heavyest", "heavest", "hevyest"), "Weighing the very most", "Change 'y' to 'i' before adding -est: heaviest.", hideSuffixInVisual = false),
        SuffixItem("simple", "ly", "simply", listOf("simplely", "simplly", "simpley"), "In a simple way", "Drop -le and add -ly: simple → simply.", hideSuffixInVisual = false),
        SuffixItem("gentle", "ly", "gently", listOf("gentlely", "gentlly", "gentlyy"), "In a gentle way", "Drop -le and add -ly: gentle → gently.", hideSuffixInVisual = false),
        // Year 3/4 statutory -ic -> -ically pattern
        SuffixItem("basic", "ally", "basically", listOf("basicly", "basicaly", "baseically"), "In a simple, basic way", "Words ending in -ic add -ally: basic → basically!", hideSuffixInVisual = false),
        SuffixItem("frantic", "ally", "frantically", listOf("franticly", "franticaly", "frantickly"), "In a rushed, panicked way", "Words ending in -ic add -ally: frantic → frantically!", hideSuffixInVisual = false),
        SuffixItem("dramatic", "ally", "dramatically", listOf("dramaticly", "dramaticaly", "dramatickly"), "In a sudden, dramatic way", "Words ending in -ic add -ally: dramatic → dramatically!", hideSuffixInVisual = false)
    )
    private val suffixL3 = listOf(
        SuffixItem("invent", "tion", "invention", listOf("invension", "invencian", "invenssion"), "Something newly invented", "Root ends in 't', so use -tion!"),
        SuffixItem("educate", "tion", "education", listOf("educasion", "educacian", "educassion"), "Learning at school", "Root ends in 'te', so use -tion!"),
        SuffixItem("magic", "cian", "magician", listOf("magition", "magision", "magission"), "Performs magic tricks", "Jobs & roots ending in 'c' use -cian!"),
        SuffixItem("music", "cian", "musician", listOf("musition", "musision", "musission"), "Plays musical instruments", "Jobs & roots ending in 'c' use -cian!"),
        SuffixItem("electric", "cian", "electrician", listOf("electrition", "electrision", "electrission"), "Fixes electrical wiring", "Job ending in 'c' uses -cian!"),
        SuffixItem("explode", "sion", "explosion", listOf("explotion", "explocian", "explossion"), "A loud blast", "Root ends in 'd'/'de', so use -sion!"),
        SuffixItem("divide", "sion", "division", listOf("divition", "divician", "divission"), "Sharing into equal parts", "Root ends in 'de', so use -sion!"),
        SuffixItem("discuss", "ssion", "discussion", listOf("discution", "discucian", "discusion"), "A thoughtful talk", "Root ends in 'ss', so use -ssion!"),
        // Year 3/4 statutory -ation suffix (verb -> noun)
        SuffixItem("inform", "ation", "information", listOf("informasion", "informashion", "informetion"), "Useful facts about a topic", "Add -ation to turn the verb 'inform' into a noun!"),
        SuffixItem("adore", "ation", "adoration", listOf("adoreation", "adorasion", "adoratione"), "Deep love and admiration", "Drop silent 'e' before adding -ation: adore → adoration!"),
        SuffixItem("sense", "ation", "sensation", listOf("senseation", "sensasion", "sensatione"), "A physical feeling or huge excitement", "Drop silent 'e' and add -ation: sense → sensation!"),
        SuffixItem("prepare", "ation", "preparation", listOf("prepareation", "preparasion", "preperation"), "Getting ready in advance", "Drop silent 'e' and add -ation: prepare → preparation!")
    )
    private val suffixL4 = listOf(
        SuffixItem("danger", "ous", "dangerous", listOf("dangerus", "dangerious", "dangeros"), "Full of danger", "Add -ous to turn 'danger' into an adjective."),
        SuffixItem("poison", "ous", "poisonous", listOf("poisonus", "poisonious", "poisenous"), "Containing poison", "Add -ous directly to 'poison'."),
        SuffixItem("fame", "ous", "famous", listOf("fameous", "famious", "famuss"), "Well known by many", "Drop silent 'e' before adding -ous."),
        SuffixItem("mystery", "ious", "mysterious", listOf("mysteryous", "mysterous", "mystereous"), "Full of mystery", "Change 'y' to 'i' before adding -ous: mysterious."),
        SuffixItem("humour", "ous", "humorous", listOf("humourous", "humerous", "humorus"), "Funny and entertaining", "Drop the 'u' from 'humour' before adding -ous: humorous!"),
        SuffixItem("space", "ious", "spacious", listOf("spatious", "spaceous", "spacus"), "With lots of room", "Root 'space' takes -cious!"),
        SuffixItem("grace", "ious", "gracious", listOf("gratious", "graceous", "grasious"), "Kind, polite, and dignified", "Root 'grace' ends in 'ce', so use -cious: gracious!"),
        SuffixItem("caution", "tious", "cautious", listOf("caucious", "cautous", "cauteous"), "Very careful", "Linked to 'caution', so use -tious!"),
        SuffixItem("ambition", "tious", "ambitious", listOf("ambicious", "ambitous", "ambiteous"), "Keen to achieve big goals", "Linked to 'ambition', so use -tious!"),
        SuffixItem("courage", "ous", "courageous", listOf("couragous", "couragious", "courageus"), "Very brave", "Keep the 'e' after soft 'g' so it stays soft!")
    )
    private val suffixL5 = listOf(
        SuffixItem("comfort", "able", "comfortable", listOf("comfortible", "comfertable", "comfortabal"), "Cosy and relaxing", "Full root word 'comfort' takes -able."),
        SuffixItem("depend", "able", "dependable", listOf("dependible", "dependabal", "dependebel"), "Reliable and trustworthy", "Full root word 'depend' takes -able."),
        SuffixItem("adore", "able", "adorable", listOf("adorible", "adoreable", "adorabal"), "Easy to love", "We can say 'adoration', so it uses -able!"),
        SuffixItem("possib (stem)", "ible", "possible", listOf("possable", "posible", "possibel"), "Able to happen", "'possible' takes -ible (no standalone root word)."),
        SuffixItem("incred (stem)", "ible", "incredible", listOf("incredable", "incredibel", "incredibul"), "Hard to believe", "'incredible' takes -ible."),
        SuffixItem("assist", "ance", "assistance", listOf("assistence", "asistance", "assistans"), "Helpful support", "Linked to 'assistant', so use -ance!"),
        SuffixItem("differ", "ence", "difference", listOf("differance", "diference", "differense"), "How things differ", "Linked to 'different', so use -ence!"),
        SuffixItem("confident", "ence", "confidence", listOf("confidance", "confidense", "confedence"), "Believing in yourself", "Linked to 'confident', so use -ence!"),
        SuffixItem("obedient", "ence", "obedience", listOf("obediance", "obediense", "obedeance"), "Following instructions carefully", "Linked to 'obedient' (-ent), so use -ence: obedience!"),
        // Year 5/6 statutory -ably/-ibly and -ancy/-ency
        SuffixItem("adorable", "ably", "adorably", listOf("adoribly", "adorabley", "adorabely"), "In an adorable way", "Change -able to -ably: adorable → adorably!"),
        SuffixItem("sensible", "ibly", "sensibly", listOf("sensably", "sensiblely", "sensebly"), "In a wise, sensible way", "Change -ible to -ibly: sensible → sensibly!"),
        SuffixItem("hesitant", "ancy", "hesitancy", listOf("hesitency", "hesitansy", "hesitancey"), "Pausing because you feel unsure", "Linked to 'hesitant' (-ant), so use -ancy: hesitancy!"),
        SuffixItem("frequent", "ency", "frequency", listOf("frequancy", "frequensy", "frequencey"), "How often something happens", "Linked to 'frequent' (-ent), so use -ency: frequency!")
    )

    fun generateSuffixes(level: Int, scale: Double, rng: Random): MathQuestion {
        val pool = when (level) {
            1 -> suffixL1
            2 -> suffixL2
            3 -> suffixL3
            4 -> suffixL4
            else -> suffixL5
        }
        val picked = pickPhased(pool, scale, rng)
        val item = picked.value
        val suffixTile = if (item.hideSuffixInVisual) "-?" else "-${item.suffix}"
        return MathQuestion(
            id = nextId("eng_suffixes"),
            categoryId = "eng_suffixes",
            level = level,
            relativeScale = picked.scale,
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
        HomophoneItem("Can I come to the park", "?", "too", listOf("to", "two", "tow"), "'too' means 'as well'!"),
        HomophoneItem("The library stayed completely", "during silent reading.", "quiet", listOf("quite", "quit", "quilt"), "'quiet' means silent; 'quite' means fairly or completely."),
        HomophoneItem("Our school relay team", "the shiny silver cup!", "won", listOf("one", "once", "own"), "'won' is the past tense of 'win'; 'one' is the number 1."),
        HomophoneItem("A fuzzy golden", "landed on the purple lavender.", "bee", listOf("be", "bean", "beat"), "'bee' is the buzzing insect; 'be' is a verb."),
        HomophoneItem("It was", "chilly on the moor this morning.", "quite", listOf("quiet", "quit", "kite"), "'quite' means fairly/very; 'quiet' means making no noise.")
    )
    private val homophonesL2 = listOf(
        HomophoneItem("Can you", "the robins singing outside?", "hear", listOf("here", "hare", "hair"), "'hear' has the word 'ear' inside it!"),
        HomophoneItem("Leave your muddy boots right", "by the door.", "here", listOf("hear", "hair", "hare"), "'here' means in this place."),
        HomophoneItem("The sailing boat crossed the choppy", ".", "sea", listOf("see", "c", "seed"), "'sea' is the salty ocean."),
        HomophoneItem("The bright", "warmed the whole playground.", "sun", listOf("son", "some", "sum"), "'sun' is the star in our sky."),
        HomophoneItem("A chilly wind", "the autumn leaves away.", "blew", listOf("blue", "brew", "bloom"), "'blew' is the past tense of 'blow'."),
        HomophoneItem("Dad bought a bag of white", "for baking scones.", "flour", listOf("flower", "floor", "flow"), "'flour' is used in baking; 'flower' grows in a garden."),
        HomophoneItem("The brave", "rode across the stone bridge.", "knight", listOf("night", "knit", "kite"), "'knight' (silent k) is a medieval warrior."),
        HomophoneItem("Please", "your name neatly at the top.", "write", listOf("right", "ride", "white"), "'write' (silent w) means putting words on paper."),
        HomophoneItem("The oak tree stood completely", "in the middle of winter.", "bare", listOf("bear", "pear", "pair"), "'bare' means uncovered; 'bear' is the furry mammal."),
        HomophoneItem("That scraped knee will", "quickly if we keep it clean.", "heal", listOf("heel", "he'll", "hill"), "'heal' means get better; 'heel' is the back of your foot."),
        HomophoneItem("Have you", "the new exhibition at the museum?", "seen", listOf("scene", "seem", "seed"), "'seen' is a verb (participle of 'see'); 'scene' is a view or part of a play."),
        HomophoneItem("The squirrel ran off to", "an acorn beneath the hedge.", "bury", listOf("berry", "barely", "ferry"), "'bury' means hide underground; 'berry' is a small fruit.")
    )
    private val homophonesL3 = listOf(
        HomophoneItem("I wasn't sure", "to pack a raincoat or sunhat.", "whether", listOf("weather", "wether", "where"), "'whether' expresses a choice; 'weather' is rain/sun."),
        HomophoneItem("Everyone came to the party", "Oliver, who had a cold.", "except", listOf("accept", "expect", "accent"), "'except' means 'not including'."),
        HomophoneItem("May I have a small", "of lemon cake, please?", "piece", listOf("peace", "peas", "pierce"), "Remember: a 'pie'ce of pie!"),
        HomophoneItem("Squeeze the bicycle", "gently at the kerb.", "brake", listOf("break", "brick", "brook"), "'brake' stops a bike or car; 'break' means snap or rest."),
        HomophoneItem("The farmer's horse had a glossy brown", ".", "mane", listOf("main", "mean", "mine"), "'mane' is the hair on a horse or lion's neck."),
        HomophoneItem("She felt delighted to", "the gold medal.", "accept", listOf("except", "expect", "access"), "'accept' means to receive willingly."),
        HomophoneItem("The stormy", "cancelled our ferry crossing.", "weather", listOf("whether", "wether", "water"), "'weather' describes rain, wind, and sunshine."),
        HomophoneItem("The museum was full of calm and", ".", "peace", listOf("piece", "peas", "pace"), "'peace' means calm and quiet."),
        HomophoneItem("Queen Victoria's", "lasted over sixty-three years.", "reign", listOf("rain", "rein", "ring"), "'reign' is a monarch's rule; 'rain' falls from clouds; 'rein' steers a horse."),
        HomophoneItem("The swimmer proudly wore her gold", "around her neck.", "medal", listOf("meddle", "metal", "middle"), "'medal' is a prize; 'meddle' means interfere."),
        HomophoneItem("The sunflowers have", "taller than the garden shed!", "grown", listOf("groan", "groin", "grain"), "'grown' is from 'grow'; 'groan' is a low sound of complaint."),
        HomophoneItem("Coat pocket mystery:", "scarf was left on the bench?", "whose", listOf("who's", "who", "hose"), "'whose' shows possession; 'who's' is short for 'who is/has'.")
    )
    private val homophonesL4 = listOf(
        HomophoneItem("I need to", "my piano scales every evening.", "practise", listOf("practice", "practis", "practiced"), "UK rule: 'practise' with an 's' is the verb!"),
        HomophoneItem("Football", "starts at four o'clock on Tuesday.", "practice", listOf("practise", "practising", "practical"), "UK rule: 'practice' with a 'c' is the noun!"),
        HomophoneItem("Grandad gave me some very wise", ".", "advice", listOf("advise", "advised", "advising"), "'advice' (c) is the noun; 'advise' (s) is the verb."),
        HomophoneItem("Heavy rain can", "the pitch before kick-off.", "affect", listOf("effect", "infect", "effort"), "'affect' is usually the verb (to influence)."),
        HomophoneItem("The dazzling fireworks had a magical", "on the crowd.", "effect", listOf("affect", "effective", "effort"), "'effect' is usually the noun (the result)."),
        HomophoneItem("My older sister passed her test and got a driving", ".", "licence", listOf("license", "licenced", "likeness"), "UK rule: 'licence' (c) is the noun; 'license' (s) is the verb."),
        HomophoneItem("The coach will", "us on warm-up stretches.", "advise", listOf("advice", "advisable", "device"), "UK rule: 'advise' with an 's' is the verb!"),
        HomophoneItem("That pocket", "measures the temperature accurately.", "device", listOf("devise", "divide", "advice"), "'device' (c) is the noun; 'devise' (s) is the verb to invent."),
        HomophoneItem("Maya read her poem", "so the whole hall could hear.", "aloud", listOf("allowed", "cloud", "alowd"), "'aloud' means out loud; 'allowed' means permitted."),
        HomophoneItem("We walked", "the old red telephone box on our way home.", "past", listOf("passed", "paste", "part"), "'past' is a preposition/adverb here; 'passed' is the past tense verb."),
        HomophoneItem("The ancient", "foretold the return of a golden dragon.", "prophecy", listOf("prophesy", "profit", "prophet"), "UK rule: 'prophecy' (c) is the noun; 'prophesy' (s) is the verb!"),
        HomophoneItem("Our teacher", "the whole class safely across the footbridge.", "led", listOf("lead", "lid", "laid"), "'led' is the past tense of 'lead'; 'lead' is the heavy metal.")
    )
    private val homophonesL5 = listOf(
        HomophoneItem("The train remained", "at the platform for five minutes.", "stationary", listOf("stationery", "stationer", "stature"), "'stationary' (with 'ar' like 'car') means not moving!"),
        HomophoneItem("We bought rulers and notebooks from the", "shop.", "stationery", listOf("stationary", "station", "statue"), "'stationery' (with 'er' like 'paper') means pens & paper!"),
        HomophoneItem("What a kind", "about my watercolour painting!", "compliment", listOf("complement", "complete", "compliant"), "'compliment' (i) means praise; 'complement' (e) completes."),
        HomophoneItem("The headteacher spoke about the school's", "aims.", "principal", listOf("principle", "prince", "principals"), "'principal' means main/most important (or head)."),
        HomophoneItem("Honesty is an important moral", "to live by.", "principle", listOf("principal", "prince", "print"), "'principle' (ends in -le like 'rule') means a guiding rule."),
        HomophoneItem("Those green cushions", "the yellow curtains beautifully.", "complement", listOf("compliment", "complete", "comply"), "'complement' (with 'e' like 'complete') means to go well with!"),
        HomophoneItem("The hikers crossed the vast sandy", "at dawn.", "desert", listOf("dessert", "decent", "descent"), "'desert' (1 s) is dry sand; 'dessert' (2 s's) is sweet pudding!"),
        HomophoneItem("We had warm apple crumble for", "on Sunday.", "dessert", listOf("desert", "descent", "deserve"), "Remember: you want TWO scoops of 'dessert' (ss)!"),
        HomophoneItem("The passenger walked down the narrow", "to find seat 14B.", "aisle", listOf("isle", "I'll", "oil"), "'aisle' is a walkway between seats; 'isle' is a small island."),
        HomophoneItem("A", "of Highland cattle grazed peacefully beside the loch.", "herd", listOf("heard", "hard", "hurd"), "'herd' is a group of animals; 'heard' is the past tense of 'hear'."),
        HomophoneItem("I poured oat milk over my bowl of crunchy", ".", "cereal", listOf("serial", "real", "celery"), "'cereal' is breakfast grain; 'serial' is a story in episodes."),
        HomophoneItem("The frosty", "mist drifted softly across the valley.", "morning", listOf("mourning", "moaning", "mornings"), "'morning' is early in the day; 'mourning' means grieving a loss.")
    )

    fun generateHomophones(level: Int, scale: Double, rng: Random): MathQuestion {
        val pool = when (level) {
            1 -> homophonesL1
            2 -> homophonesL2
            3 -> homophonesL3
            4 -> homophonesL4
            else -> homophonesL5
        }
        val picked = pickPhased(pool, scale, rng)
        val item = picked.value
        return clozeMcqQuestion(
            categoryId = "eng_homophones",
            level = level,
            scale = picked.scale,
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
    // Ordered developmentally: common kn- -> wr- -> rarer gn-
    private val silentL1 = listOf(
        SilentItem("knee", "kn", listOf("n", "gn", "wr"), "The joint in the middle of your leg", "Silent 'k' before 'n': knee.", 0),
        SilentItem("knock", "kn", listOf("n", "gn", "ck"), "Tap on a front door", "Silent 'k' before 'n': knock.", 0),
        SilentItem("knife", "kn", listOf("n", "gn", "wr"), "Used to spread butter on toast", "Silent 'k' before 'n': knife.", 0),
        SilentItem("knight", "kn", listOf("n", "gn", "wr"), "A medieval warrior in shining armour", "Silent 'k' before 'n': knight.", 0),
        SilentItem("wrap", "wr", listOf("r", "kn", "wh"), "Cover a birthday present in paper", "Silent 'w' before 'r': wrap.", 0),
        SilentItem("write", "wr", listOf("r", "kn", "wh"), "Put words on paper with a pen", "Silent 'w' before 'r': write.", 0),
        SilentItem("wrist", "wr", listOf("r", "wh", "kn"), "Joint between your hand and arm", "Silent 'w' before 'r': wrist.", 0),
        SilentItem("gnat", "gn", listOf("n", "kn", "wr"), "A tiny buzzing flying insect", "Silent 'g' before 'n': gnat.", 0),
        SilentItem("gnome", "gn", listOf("n", "kn", "mn"), "A tiny bearded garden statue", "Silent 'g' before 'n': gnome.", 0)
    )
    // Ordered developmentally: final -mb -> -lk / -stle -> silent s/n (island, autumn)
    private val silentL2 = listOf(
        SilentItem("lamb", "mb", listOf("m", "mp", "mn"), "A baby sheep in spring", "Silent 'b' after 'm': lamb."),
        SilentItem("thumb", "mb", listOf("m", "mp", "mn"), "Short wide digit on your hand", "Silent 'b' after 'm': thumb."),
        SilentItem("crumb", "mb", listOf("m", "mp", "mn"), "A tiny piece of fallen toast", "Silent 'b' after 'm': crumb."),
        SilentItem("chalk", "lk", listOf("k", "ck", "rk"), "White stick used on a blackboard", "Silent 'l' before 'k' in 'chalk'."),
        SilentItem("listen", "st", listOf("s", "ss", "zt"), "Pay close attention with your ears", "Silent 't' in 'listen'."),
        SilentItem("castle", "st", listOf("s", "ss", "sc"), "A stone fortress with turrets", "Silent 't' in '-stle': castle."),
        SilentItem("whistle", "st", listOf("s", "ss", "zt"), "The referee blows this", "Silent 't' in '-stle': whistle."),
        SilentItem("island", "sl", listOf("l", "ll", "zl"), "Land completely surrounded by sea", "Silent 's' in 'island'."),
        SilentItem("autumn", "mn", listOf("m", "n", "mb"), "The season when leaves turn golden", "Silent 'n' after 'm': autumn.")
    )
    // Ordered developmentally: core 'ie' rule -> 'ei' after 'c' (ending with silent-p receipt)
    private val ieEiRule = listOf(
        SilentItem("thief", "ie", listOf("ei", "ee", "ea"), "Someone who steals things", "'i' before 'e' (no 'c' before it): thief."),
        SilentItem("chief", "ie", listOf("ei", "ee", "ea"), "The leader of a group", "'i' before 'e': chief."),
        SilentItem("shield", "ie", listOf("ei", "ee", "ea"), "Held by a knight for protection", "'i' before 'e': shield."),
        SilentItem("believe", "ie", listOf("ei", "ee", "ea"), "Think that something is true", "'i' before 'e' (no 'c' before it): believe."),
        SilentItem("ceiling", "ei", listOf("ie", "ee", "ea"), "The top inside surface of a room", "'i' before 'e' except after 'c': ceiling."),
        SilentItem("receive", "ei", listOf("ie", "ee", "ea"), "Be given a parcel or letter", "'i' before 'e' except after 'c' (when sound is 'ee'): receive."),
        SilentItem("deceive", "ei", listOf("ie", "ee", "ea"), "Trick someone into believing a lie", "After 'c', use 'ei': deceive."),
        SilentItem("receipt", "ei", listOf("ie", "ee", "ea"), "Paper slip showing what you paid", "After 'c', use 'ei': receipt.")
    )
    // Ordered developmentally: high-frequency bought/through/enough -> less frequent cough/dough/plough
    private val oughPatterns = listOf(
        Triple("bought", "rhymes with 'caught'", listOf("rhymes with 'go'", "rhymes with 'blue'", "rhymes with 'puff'")),
        Triple("through", "rhymes with 'blue'", listOf("rhymes with 'go'", "rhymes with 'puff'", "rhymes with 'caught'")),
        Triple("enough", "rhymes with 'puff'", listOf("rhymes with 'go'", "rhymes with 'blue'", "rhymes with 'cow'")),
        Triple("though", "rhymes with 'go'", listOf("rhymes with 'puff'", "rhymes with 'blue'", "rhymes with 'off'")),
        Triple("tough", "rhymes with 'puff'", listOf("rhymes with 'go'", "rhymes with 'blue'", "rhymes with 'off'")),
        Triple("cough", "rhymes with 'off'", listOf("rhymes with 'go'", "rhymes with 'blue'", "rhymes with 'puff'")),
        Triple("dough", "rhymes with 'go'", listOf("rhymes with 'off'", "rhymes with 'puff'", "rhymes with 'cow'")),
        Triple("plough", "rhymes with 'cow'", listOf("rhymes with 'go'", "rhymes with 'off'", "rhymes with 'blue'"))
    )
    // Ordered developmentally: shorter everyday words -> classic Y5-6 unstressed-vowel traps
    private val unstressedVowels = listOf(
        SilentItem("family", "i", listOf("e", "a", "u"), "Parents, siblings, and relatives", "Say 'fam-i-ly' to remember the middle 'i'!", missingIndex = 3),
        SilentItem("memory", "o", listOf("e", "a", "u"), "Something you remember from the past", "Say 'mem-o-ry' to remember the middle 'o'!", missingIndex = 3),
        SilentItem("library", "ra", listOf("er", "re", "ru"), "A quiet building full of books", "Say 'lib-ra-ry' clearly to remember the 'a'!"),
        SilentItem("interest", "er", listOf("r", "ar", "or"), "Curiosity about a topic", "Remember the unstressed 'e' in in-ter-est."),
        SilentItem("different", "er", listOf("r", "ar", "ir"), "Not the same as another", "Remember the unstressed 'e' in diff-er-ent."),
        SilentItem("chocolate", "o", listOf("u", "a", "e"), "A delicious cocoa treat", "Say 'choc-o-late' to remember the middle 'o'!", missingIndex = 4),
        SilentItem("vegetable", "e", listOf("a", "i", "u"), "Carrots, peas, and broccoli", "Remember: veg-e-table has a middle 'e'!", missingIndex = 3),
        SilentItem("separate", "ar", listOf("er", "ir", "ur"), "Keep two things apart", "Remember: there is 'a rat' inside sep-a-rat-e!")
    )

    fun generateSilentLetters(level: Int, scale: Double, rng: Random): MathQuestion = when (level) {
        1, 2, 3, 5 -> {
            val picked = pickPhased(
                when (level) {
                    1 -> silentL1
                    2 -> silentL2
                    3 -> ieEiRule
                    else -> unstressedVowels
                },
                scale,
                rng
            )
            val item = picked.value
            missingLettersQuestion(
                categoryId = "eng_silent_letters", level = level, scale = picked.scale,
                word = item.word, missingChunk = item.missing, distractorChunks = item.wrong,
                clue = item.clue, sentence = "${item.clue}. The word is ${item.word}.",
                explanation = item.rule, autoSpeak = true, missingIndex = item.missingIndex, rng = rng
            )
        }
        else -> {
            val picked = pickPhased(oughPatterns, scale, rng)
            val (word, correctRhyme, wrongRhymes) = picked.value
            MathQuestion(
                id = nextId("eng_silent_letters"),
                categoryId = "eng_silent_letters",
                level = 4,
                relativeScale = picked.scale,
                prompt = "Match the '-ough' sound",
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
        val missingIndex: Int? = null,
        val tip: String = ""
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
        StatutoryWord("guide", "ui", listOf("i", "iu", "ie"), listOf("gide", "giude", "gyde"), "Show someone the right way", "The park ranger was our friendly guide."),
        StatutoryWord("answer", "sw", listOf("s", "w", "ss"), listOf("anser", "awnser", "answar"), "A reply to a question", "Check your answer carefully before ticking."),
        StatutoryWord("breath", "ea", listOf("e", "ee", "ai"), listOf("breth", "breeth", "braeth"), "Air taken into your lungs", "Take a slow, deep breath before diving."),
        StatutoryWord("breathe", "ea", listOf("e", "ee", "ai"), listOf("brethe", "breethe", "breath"), "Take air in and out (verb)", "Remember to breathe calmly during yoga."),
        StatutoryWord("busy", "u", listOf("i", "e", "o"), listOf("bisy", "bussy", "bizzy"), "Having plenty of things to do", "The bees were busy collecting nectar."),
        StatutoryWord("century", "tu", listOf("ch", "te", "ti"), listOf("sentury", "centry", "cenchury"), "One hundred years", "That stone oak bridge is a century old."),
        StatutoryWord("certain", "ai", listOf("e", "a", "ei"), listOf("sertain", "certin", "certen"), "Completely sure about something", "I am certain I left my coat on the peg."),
        StatutoryWord("complete", "ete", listOf("eat", "eet", "eate"), listOf("compleat", "compleet", "complit"), "Finished with nothing missing", "We worked together to complete the puzzle."),
        StatutoryWord("consider", "si", listOf("ci", "se", "ce"), listOf("considar", "conseder", "cunsider"), "Think carefully about a choice", "Please consider all the clues carefully."),
        StatutoryWord("continue", "ue", listOf("ew", "oo", "u"), listOf("continew", "continou", "continiu"), "Keep going without stopping", "We will continue reading chapter four tomorrow."),
        StatutoryWord("decide", "ci", listOf("si", "se", "ce"), listOf("deside", "dicided", "decyde"), "Make up your mind", "Help us decide which game to play first."),
        StatutoryWord("describe", "sc", listOf("s", "c", "sk"), listOf("discribe", "desribe", "deskribe"), "Explain what something looks or feels like", "Use vivid adjectives to describe the forest."),
        StatutoryWord("eighth", "eigh", listOf("ai", "ay", "ei"), listOf("eigth", "eighht", "aighth"), "Number 8 in order", "Our team finished in eighth place overall."),
        StatutoryWord("enough", "ough", listOf("uff", "uf", "augh"), listOf("enuff", "enogh", "enouph"), "As much as is needed", "Make sure everyone has enough warm soup.")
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
        StatutoryWord("suppose", "pp", listOf("p", "pb", "bb"), listOf("supose", "suposse", "supoze"), "Think or guess something is likely", "I suppose we should bring umbrellas."),
        StatutoryWord("accidentally", "ll", listOf("l", "le", "ly"), listOf("accidentaly", "acidentally", "accidently"), "Happening by mistake", "I accidentally dropped my rubber on the floor."),
        StatutoryWord("actually", "ll", listOf("l", "le", "ly"), listOf("actualy", "actully", "actuallly"), "In truth or really", "A tomato is actually a fruit!"),
        StatutoryWord("arrive", "rr", listOf("r", "rh", "rw"), listOf("arive", "arrieve", "arrife"), "Reach your destination", "The coach will arrive outside school at nine."),
        StatutoryWord("business", "ui", listOf("i", "iu", "ie"), listOf("bisness", "busness", "buisness"), "Work or a company selling goods", "My aunt runs a thriving florist business."),
        StatutoryWord("difficult", "ff", listOf("f", "ph", "v"), listOf("dificult", "difficalt", "diffecult"), "Hard to do and needing effort", "That jigsaw puzzle was wonderfully difficult."),
        StatutoryWord("occasion", "cc", listOf("c", "ck", "k"), listOf("ocasion", "occassion", "ocassion"), "A special event or time", "Grandad's birthday was a joyful occasion."),
        StatutoryWord("occasionally", "ll", listOf("l", "le", "ly"), listOf("ocasionally", "occasionaly", "occassionally"), "Now and then, not often", "We occasionally spot a kingfisher by the weir."),
        StatutoryWord("possess", "ss", listOf("s", "c", "sc"), listOf("posess", "posses", "posesss"), "Own or have something", "Do you possess a spare green pencil?", missingIndex = 2),
        StatutoryWord("possession", "ss", listOf("s", "c", "sc"), listOf("posession", "possesion", "possestion"), "Something belonging to you", "The trophy was our team's proudest possession.", missingIndex = 2),
        StatutoryWord("pressure", "ss", listOf("s", "sh", "c"), listOf("presure", "preshure", "pressher"), "Steady force pushing on something", "Check the tyre pressure before cycling."),
        StatutoryWord("probably", "ba", listOf("be", "bu", "bo"), listOf("probly", "proberbly", "probabaly"), "Very likely to happen", "It will probably clear up by lunchtime."),
        StatutoryWord("promise", "mi", listOf("me", "ma", "my"), listOf("promice", "promiss", "promes"), "A firm word that you will do something", "I promise to return your comic tomorrow."),
        StatutoryWord("purpose", "ur", listOf("er", "ir", "or"), listOf("porpose", "perpose", "purpus"), "The reason something is made or done", "What is the purpose of that lever?")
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
        StatutoryWord("special", "ci", listOf("sh", "ti", "si"), listOf("speshal", "spetial", "speshial"), "Extra important or unique", "We baked a special cake for Gran."),
        StatutoryWord("famous", "ou", listOf("u", "o", "ow"), listOf("fameous", "famus", "famouse"), "Known by lots of people", "York is famous for its ancient city walls."),
        StatutoryWord("forward", "or", listOf("ar", "er", "ur"), listOf("foward", "forword", "forwerd"), "Towards the front", "Take one big step forward onto the mat."),
        StatutoryWord("fruit", "ui", listOf("oo", "ew", "iu"), listOf("frute", "froot", "friut"), "Sweet food like apples and berries", "A bowl of fresh fruit sat on the counter."),
        StatutoryWord("group", "ou", listOf("oo", "ew", "u"), listOf("groop", "grupe", "growp"), "A collection of people or things together", "Each group designed a bridge from paper."),
        StatutoryWord("heard", "ear", listOf("er", "ur", "ir"), listOf("herd", "heerd", "hurd"), "Listened to a sound in the past", "We heard a tawny owl hoot at dusk."),
        StatutoryWord("height", "eigh", listOf("igh", "ie", "ai"), listOf("hight", "heigth", "hieght"), "How tall something is", "Measure the height of the sunflower each week."),
        StatutoryWord("history", "or", listOf("er", "ar", "ur"), listOf("histry", "histery", "histary"), "The study of events from the past", "We learned about Tudor ships in history."),
        StatutoryWord("imagine", "gi", listOf("ji", "ge", "gy"), listOf("imajine", "imagen", "imagene"), "Picture something creative in your mind", "Imagine discovering a secret door in the oak."),
        StatutoryWord("increase", "ea", listOf("ee", "ie", "ey"), listOf("increese", "increse", "inkrease"), "Become larger in size or amount", "Warm sunshine helped the seeds increase in height."),
        StatutoryWord("interest", "er", listOf("r", "ar", "or"), listOf("intrest", "interist", "interast"), "Curiosity about a topic", "She has a keen interest in astronomy."),
        StatutoryWord("learn", "ear", listOf("er", "ur", "ir"), listOf("lern", "lurn", "lairn"), "Gain new skills or knowledge", "Every mistake helps us learn something new."),
        StatutoryWord("length", "ng", listOf("n", "nk", "gn"), listOf("lenth", "lenghth", "langth"), "Distance from one end to the other", "Use a metre stick to check the length."),
        StatutoryWord("material", "ia", listOf("ea", "ai", "ie"), listOf("materiel", "matirial", "materal"), "Stuff something is made from", "Wool is a warm, cosy material for scarves.")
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
        StatutoryWord("remember", "em", listOf("im", "am", "um"), listOf("remmember", "remamber", "remembr"), "Keep something in your mind", "Remember to pack your reading folder.", missingIndex = 3),
        StatutoryWord("mention", "ti", listOf("sh", "si", "ci"), listOf("menshun", "mension", "menton"), "Speak briefly about something", "Did the teacher mention our pond trip?"),
        StatutoryWord("natural", "tu", listOf("ch", "te", "ti"), listOf("nachural", "natral", "natchural"), "Found in nature, not made by people", "Cotton and silk are natural fibres."),
        StatutoryWord("naughty", "augh", listOf("ough", "aw", "or"), listOf("noughty", "nawty", "norty"), "Playfully badly behaved", "The naughty terrier dug up the flowerbed."),
        StatutoryWord("notice", "ce", listOf("se", "ss", "s"), listOf("notise", "notiss", "notyce"), "Spot or pay attention to", "Did you notice the robin on the fence?"),
        StatutoryWord("often", "ft", listOf("f", "ff", "ph"), listOf("ofen", "offen", "ofton"), "Happening many times", "We often walk along the canal towpath."),
        StatutoryWord("ordinary", "ar", listOf("er", "or", "ur"), listOf("ordinery", "ordnary", "ordinry"), "Plain, usual, and everyday", "It seemed like an ordinary Tuesday morning."),
        StatutoryWord("particular", "ar", listOf("er", "or", "ur"), listOf("particuler", "particlar", "perticular"), "One specific thing", "Is there a particular book you want to borrow?"),
        StatutoryWord("perhaps", "er", listOf("ar", "ir", "ur"), listOf("prehaps", "parhaps", "purhaps"), "Maybe or possibly", "Perhaps the sun will come out after lunch."),
        StatutoryWord("position", "ti", listOf("sh", "si", "ci"), listOf("posishun", "posision", "pozition"), "The place where something is", "Everyone took their position on the pitch."),
        StatutoryWord("potatoes", "oe", listOf("o", "oa", "ow"), listOf("potatos", "patatoes", "pototoes"), "Starchy vegetables roasted or mashed", "Roast potatoes smelled wonderful from the oven."),
        StatutoryWord("reign", "ei", listOf("ai", "ay", "ea"), listOf("rain", "rein", "reighn"), "The time a king or queen rules", "During Queen Elizabeth's reign, railways grew."),
        StatutoryWord("sentence", "ce", listOf("se", "s", "ss"), listOf("sentense", "sentance", "sentince"), "A complete thought starting with a capital", "Check that every sentence ends cleanly."),
        StatutoryWord("straight", "aigh", listOf("ai", "ay", "eigh"), listOf("strait", "straite", "straght"), "Without a bend or curve", "Draw a straight line with your ruler."),
        StatutoryWord("strength", "ng", listOf("n", "nk", "gn"), listOf("strenth", "strenght", "strangth"), "Physical power and toughness", "It took real strength to lift the wet log."),
        StatutoryWord("therefore", "ere", listOf("air", "ear", "are"), listOf("therefor", "thairfore", "therfore"), "For that reason", "The path flooded; therefore, we took the bridge."),
        StatutoryWord("through", "ough", listOf("oo", "ew", "ue"), listOf("thru", "throo", "threw"), "Moving in one side and out the other", "The footpath wound through the bluebell wood."),
        StatutoryWord("weight", "eigh", listOf("ai", "ay", "ei"), listOf("wait", "wieght", "weigt"), "How heavy something is", "Check the weight of the flour on the scales.")
    )

    private fun List<StatutoryWord>.orderedByComplexity(): List<StatutoryWord> =
        sortedBy { it.word.length * 2 + it.missing.length + if (it.tip.isNotBlank()) 2 else 0 }

    fun generateStatutoryY34(level: Int, scale: Double, rng: Random): MathQuestion {
        val pool = when (level) {
            1 -> y34L1
            2 -> y34L2
            3 -> y34L3
            4 -> y34L4
            else -> y34L1 + y34L2 + y34L3 + y34L4
        }.orderedByComplexity()
        val picked = pickPhased(pool, scale, rng)
        val item = picked.value
        val modeTier = DifficultyPhasing.pickTier3(scale, rng)
        return when {
            modeTier == 0 && rng.nextDouble() < 0.72 -> missingLettersQuestion(
                categoryId = "eng_statutory_y34", level = level, scale = picked.scale,
                word = item.word, missingChunk = item.missing, distractorChunks = item.wrongChunks,
                clue = item.clue, sentence = item.sentence,
                explanation = "Year 3/4 statutory word: '${item.word}'.",
                autoSpeak = true, missingIndex = item.missingIndex, rng = rng
            )
            modeTier == 1 && item.word.length <= 8 && rng.nextBoolean() -> letterScrambleQuestion(
                categoryId = "eng_statutory_y34", level = level, scale = picked.scale,
                word = item.word, clue = item.clue, sentence = item.sentence,
                explanation = "Year 3/4 spelling: '${item.word}'.",
                autoSpeak = true, rng = rng
            )
            modeTier == 2 && item.word.length <= 8 && rng.nextDouble() < 0.65 -> audioSpellingQuestion(
                categoryId = "eng_statutory_y34", level = level, scale = picked.scale,
                word = item.word, clue = item.clue, sentence = item.sentence,
                explanation = "Year 3/4 statutory word: '${item.word}'.",
                extraTiles = 2, rng = rng
            )
            else -> MathQuestion(
                id = nextId("eng_statutory_y34"),
                categoryId = "eng_statutory_y34",
                level = level,
                relativeScale = picked.scale,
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
        StatutoryWord("definite", "ni", listOf("na", "ne", "no"), listOf("definate", "defenite", "definit"), "Certain and clear", "We have a definite date for the concert.", tip = "Remember: 'finite' is inside 'definite'!"),
        StatutoryWord("achieve", "ie", listOf("ei", "ee", "ea"), listOf("acheive", "acheeve", "achive"), "Succeed in reaching a goal", "Hard work helps you achieve your goals."),
        StatutoryWord("curiosity", "io", listOf("eo", "ia", "iu"), listOf("curiousity", "cureosity", "curiosety"), "Strong eagerness to learn", "Curiosity led the scientist to a discovery."),
        StatutoryWord("equip", "qu", listOf("kw", "k", "cw"), listOf("ekwipp", "equipp", "ecwip"), "Supply with needed tools", "We must equip the tent with torches."),
        StatutoryWord("shoulder", "ou", listOf("o", "ow", "oa"), listOf("sholder", "showlder", "sholdor"), "Joint between your neck and arm", "She slung the rucksack over her shoulder."),
        StatutoryWord("amateur", "eu", listOf("er", "ur", "or"), listOf("amature", "amater", "amatuer"), "Someone who does a hobby for enjoyment, not pay", "He plays violin in an amateur orchestra."),
        StatutoryWord("appreciate", "ci", listOf("sh", "ti", "si"), listOf("apreciate", "appreshiate", "apprecciate"), "Be truly grateful for something", "We really appreciate your generous help."),
        StatutoryWord("attached", "tt", listOf("t", "td", "dd"), listOf("atached", "attatched", "attacheed"), "Fastened or joined onto something", "She attached a bright label to her suitcase."),
        StatutoryWord("available", "ai", listOf("a", "e", "ei"), listOf("avalable", "availible", "avaiable"), "Ready and free to be used", "Are there any spare copies available?"),
        StatutoryWord("awkward", "kw", listOf("k", "ck", "qu"), listOf("akward", "awkword", "awckward"), "Clumsy or tricky to handle", "Carrying the huge cello was quite awkward."),
        StatutoryWord("cemetery", "et", listOf("at", "it", "ot"), listOf("cemetary", "semetery", "cemetry"), "A quiet graveyard with headstones", "Old yew trees shaded the village cemetery."),
        StatutoryWord("competition", "ti", listOf("sh", "si", "ci"), listOf("compitition", "competision", "compettition"), "A contest to see who wins", "Our choir won the county music competition."),
        StatutoryWord("controversy", "ov", listOf("av", "uv", "iv"), listOf("contraversy", "controversey", "contreversy"), "A heated public disagreement", "Closing the library sparked huge controversy."),
        StatutoryWord("convenience", "ie", listOf("ei", "ee", "ea"), listOf("conveneince", "conveniance", "convinience"), "Something that makes life easier", "The shop stayed open for commuters' convenience."),
        StatutoryWord("criticise", "ci", listOf("si", "se", "ce"), listOf("critisise", "critisize", "critacise"), "Point out faults (UK spelling!)", "Try to help friends rather than criticise them.", tip = "UK English uses -ise: criticise."),
        StatutoryWord("desperate", "er", listOf("ar", "or", "r"), listOf("desparate", "desprate", "desperete"), "Needing something urgently", "The parched flowers were desperate for rain."),
        StatutoryWord("determined", "mi", listOf("me", "ma", "my"), listOf("determind", "determinned", "ditermind"), "Firmly set on achieving a goal", "She was determined to climb the final ridge."),
        StatutoryWord("dictionary", "ti", listOf("sh", "si", "ci"), listOf("dicshonary", "dictionery", "dicsionary"), "Book that explains words in A–Z order", "Look up any unfamiliar word in the dictionary.")
    )
    private val y56L2 = listOf(
        StatutoryWord("accommodate", "cc", listOf("c", "ck", "k"), listOf("acommodate", "accomodate", "acomodate"), "Provide room for someone to stay", "The hostel can accommodate fifty pupils.", tip = "Remember: 2 c's and 2 m's in 'accommodate'!"),
        StatutoryWord("aggressive", "gg", listOf("g", "c", "dg"), listOf("agressive", "aggresive", "agresive"), "Forceful or ready to attack", "Keep calm around aggressive geese."),
        StatutoryWord("committee", "mm", listOf("m", "mn", "mb"), listOf("comittee", "commitee", "committe"), "Group that meets to make decisions", "The eco-committee planted oak saplings.", tip = "Remember: 2 m's, 2 t's, and 2 e's in 'committee'!"),
        StatutoryWord("embarrass", "rr", listOf("r", "rs", "rh"), listOf("embarass", "embaras", "embarraas"), "Make someone feel shy or awkward", "Don't let a tiny slip embarrass you.", tip = "Remember: 2 r's and 2 s's in 'embarrass'!"),
        StatutoryWord("exaggerate", "gg", listOf("g", "j", "dg"), listOf("exagerate", "exagerrate", "exajerate"), "Make something sound bigger than it is", "Try not to exaggerate the size of the fish!"),
        StatutoryWord("necessary", "ss", listOf("s", "c", "cc"), listOf("neccessary", "necesary", "neccesary"), "Essential or needed", "A waterproof coat is necessary in Scotland.", tip = "Remember: 1 collar ('c') and 2 sleeves ('ss')!"),
        StatutoryWord("apparent", "pp", listOf("p", "pb", "bb"), listOf("aparent", "apparant", "aperent"), "Clearly visible or obvious", "It soon became apparent that rain was coming."),
        StatutoryWord("recommend", "mm", listOf("m", "mn", "mb"), listOf("recomend", "reccommend", "reccomend"), "Suggest something as very good", "I highly recommend that adventure novel."),
        StatutoryWord("communicate", "mm", listOf("m", "mn", "nm"), listOf("comunicate", "communiccate", "communeicate"), "Share ideas with others", "Dolphins communicate using clicks and whistles."),
        StatutoryWord("community", "mm", listOf("m", "mn", "nm"), listOf("comunity", "communnity", "comunitty"), "People living in the same area", "Our whole community helped tidy the park."),
        StatutoryWord("correspond", "rr", listOf("r", "rh", "rw"), listOf("corespond", "corrispond", "correspand"), "Match closely or exchange letters", "Our classes correspond with pen pals in France."),
        StatutoryWord("develop", "el", listOf("al", "il", "ul"), listOf("develope", "devellop", "divelop"), "Grow or improve over time", "Daily sketching helps you develop your style."),
        StatutoryWord("disastrous", "tr", listOf("ter", "tar", "tor"), listOf("disasterous", "disastros", "dissastrous"), "Causing great harm or failure", "Leaving the tent unzipped was a disastrous error.", tip = "Drop the 'e' from 'disaster' to make 'disastrous'!"),
        StatutoryWord("equipment", "qu", listOf("kw", "k", "cw"), listOf("equippment", "ecwipment", "equipmant"), "Tools needed for an activity", "Pack all the science equipment back in the tray."),
        StatutoryWord("especially", "ci", listOf("sh", "ti", "si"), listOf("espeshally", "especialy", "expecially"), "More than anything else", "I love autumn, especially crunchy red leaves."),
        StatutoryWord("excellent", "ll", listOf("l", "le", "ly"), listOf("excelent", "excellant", "exselent"), "Outstandingly good", "What an excellent persuasive speech!"),
        StatutoryWord("existence", "en", listOf("an", "in", "on"), listOf("existance", "exsistence", "existense"), "The state of being real or alive", "Fossils prove the ancient existence of ammonites."),
        StatutoryWord("explanation", "na", listOf("nai", "ne", "no"), listOf("explaination", "explanasion", "explination"), "Clear reasons that help someone understand", "Her explanation made the fraction rule click!"),
        StatutoryWord("familiar", "ia", listOf("ea", "ai", "ie"), listOf("familliar", "familar", "familier"), "Well known from before", "That cheerful melody sounded very familiar."),
        StatutoryWord("foreign", "ei", listOf("ie", "ai", "ea"), listOf("foriegn", "forign", "forein"), "Coming from another country", "Learning a foreign language opens new doors."),
        StatutoryWord("forty", "or", listOf("our", "ur", "ar"), listOf("fourty", "fortey", "fortee"), "The number 40", "Forty pupils travelled on the museum coach.", tip = "Remember: 'forty' drops the 'u' from 'four'!"),
        StatutoryWord("frequently", "qu", listOf("kw", "k", "cw"), listOf("frecuently", "frequantly", "frequentely"), "Happening often", "Kingfishers frequently perch above this stream."),
        StatutoryWord("harass", "ss", listOf("s", "c", "sc"), listOf("harrass", "haras", "harras"), "Bother persistently", "Seagulls sometimes harass picnickers for chips.", tip = "Remember: 1 'r' and 2 's's in 'harass'!")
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
        StatutoryWord("twelfth", "lf", listOf("f", "v", "lv"), listOf("twelth", "twelvth", "twelf"), "Number 12 in order", "Her birthday is on the twelfth of May."),
        StatutoryWord("hindrance", "dr", listOf("der", "dar", "tr"), listOf("hinderance", "hindrence", "hinderence"), "Something that slows you down", "Thick mud proved a hindrance on the trail.", tip = "Drop the 'e' from 'hinder' to spell 'hindrance'!"),
        StatutoryWord("identity", "ti", listOf("te", "ta", "ty"), listOf("identety", "identaty", "idantity"), "Who someone is", "The mystery author kept her identity secret."),
        StatutoryWord("immediate", "mm", listOf("m", "mn", "nm"), listOf("imediate", "immediete", "immediat"), "Happening right away", "The lifeguard gave immediate assistance."),
        StatutoryWord("individual", "ua", listOf("au", "eu", "ia"), listOf("individuel", "indivijual", "induvidual"), "Single and separate from a group", "Each pupil designed an individual bookmark."),
        StatutoryWord("interfere", "ere", listOf("ear", "air", "eer"), listOf("interfear", "interfeir", "interfeer"), "Get involved where you shouldn't", "Do not interfere with the nesting swans."),
        StatutoryWord("interrupt", "rr", listOf("r", "rh", "rw"), listOf("interupt", "interruppt", "intarrupt"), "Break in while someone is speaking", "Wait politely rather than interrupt your partner."),
        StatutoryWord("language", "ua", listOf("au", "eu", "ia"), listOf("langauge", "langwidge", "languige"), "Words used to speak and write", "Welsh is a rich Celtic language."),
        StatutoryWord("leisure", "ei", listOf("ie", "ee", "ea"), listOf("liesure", "lesure", "leishure"), "Free time for hobbies and rest", "We swim at the local leisure centre."),
        StatutoryWord("marvellous", "ll", listOf("l", "le", "ly"), listOf("marvelous", "marvellus", "marvilous"), "Wonderful (UK spelling!)", "What a marvellous view from the summit!", tip = "UK spelling of 'marvellous' uses double 'l'!"),
        StatutoryWord("neighbour", "eigh", listOf("ai", "ay", "ei"), listOf("nieghbour", "neighbor", "naybour"), "Someone living next door (UK spelling!)", "Our kind neighbour watered our tomatoes.", tip = "UK spelling uses 'eigh' and '-our': neighbour."),
        StatutoryWord("nuisance", "ui", listOf("oo", "ew", "iu"), listOf("neusance", "nuisence", "nusance"), "An annoying bother", "A dripping tap can be a real nuisance."),
        StatutoryWord("occupy", "cc", listOf("c", "ck", "k"), listOf("ocupy", "occcupy", "ockupy"), "Fill up space or keep busy", "Puzzles help occupy us on rainy journeys."),
        StatutoryWord("occur", "cc", listOf("c", "ck", "k"), listOf("ocur", "occurr", "ockur"), "Happen or take place", "Solar eclipses occur when the Moon blocks the Sun.")
    )
    private val y56L4 = listOf(
        StatutoryWord("conscience", "sc", listOf("s", "c", "sh"), listOf("concience", "consience", "conshience"), "Inner sense of right and wrong", "Her conscience told her to return the coin.", tip = "Remember: con + science = conscience!"),
        StatutoryWord("mischievous", "ie", listOf("ei", "ee", "i"), listOf("mischevious", "mischievious", "mischevous"), "Playfully naughty", "The mischievous puppy hid Dad's slippers.", tip = "Only 3 syllables: mis-chie-vous (no extra 'i')!"),
        StatutoryWord("lightning", "tn", listOf("ten", "ton", "tin"), listOf("lightening", "litening", "lightining"), "Flash of electricity in a storm", "A bright fork of lightning lit the hills.", tip = "Storm flash is 'lightning' with no 'e'!"),
        StatutoryWord("privilege", "le", listOf("la", "li", "el"), listOf("privilage", "priviledge", "privelege"), "A special honour or advantage", "It was a privilege to meet the author."),
        StatutoryWord("sincerely", "ce", listOf("se", "si", "s"), listOf("sinserely", "sincerly", "sinceerly"), "Used to end a formal letter", "Yours sincerely, Year 6 Class."),
        StatutoryWord("thorough", "ou", listOf("o", "ow", "oo"), listOf("thorow", "thurough", "thorogh"), "Careful and complete", "The detective did a thorough search."),
        StatutoryWord("guarantee", "ua", listOf("a", "au", "ar"), listOf("garantee", "gaurantee", "guarantie"), "A firm promise or assurance", "The coat comes with a five-year guarantee."),
        StatutoryWord("restaurant", "au", listOf("o", "ou", "a"), listOf("resturant", "resteraunt", "restorant"), "A place where meals are served", "We celebrated Nan's birthday at a cosy restaurant."),
        StatutoryWord("temperature", "er", listOf("r", "ar", "ur"), listOf("temprature", "temperture", "temparature"), "How hot or cold something is", "The thermometer recorded a chilly temperature."),
        StatutoryWord("pronunciation", "nu", listOf("nou", "na", "no"), listOf("pronounciation", "pronunciasion", "pronunsation"), "How a word is spoken aloud", "Practise the clear pronunciation of new words."),
        StatutoryWord("opportunity", "pp", listOf("p", "pb", "bb"), listOf("oportunity", "oppertunity", "oppotunity"), "A good chance to try something", "Every school play is a great opportunity."),
        StatutoryWord("persuade", "su", listOf("sw", "so", "sa"), listOf("perswade", "pursuade", "persuayd"), "Convince someone with strong reasons", "Can you persuade the council to plant trees?"),
        StatutoryWord("physical", "ph", listOf("f", "gh", "th"), listOf("fisical", "phyzical", "physicle"), "Relating to the body and movement", "Physical education keeps our hearts healthy."),
        StatutoryWord("prejudice", "di", listOf("ji", "de", "da"), listOf("predjudice", "prejudise", "prejodice"), "Unfair judgement made without knowing facts", "Great stories teach us to stand against prejudice."),
        StatutoryWord("profession", "ss", listOf("s", "sh", "c"), listOf("proffession", "profesion", "profeshion"), "A skilled career", "Teaching is a rewarding profession.", tip = "Remember: 1 'f' and 2 's's in 'profession'!"),
        StatutoryWord("programme", "mm", listOf("m", "mn", "nm"), listOf("programe", "program", "proggame"), "A TV show or concert booklet (UK spelling!)", "We watched a nature programme about puffins."),
        StatutoryWord("recognise", "gn", listOf("n", "ng", "kn"), listOf("reconise", "recognyse", "recagnise"), "Know someone or something from before (UK spelling!)", "Did you recognise that melody straight away?", tip = "UK English uses -ise: recognise."),
        StatutoryWord("relevant", "ev", listOf("av", "iv", "ov"), listOf("relavent", "relevent", "relivant"), "Closely connected to the topic", "Include only relevant facts in your report."),
        StatutoryWord("sacrifice", "fi", listOf("fe", "fa", "fy"), listOf("sacrafice", "sacrifise", "sacrefice"), "Give up something precious for others", "She made a kind sacrifice to share her umbrella."),
        StatutoryWord("secretary", "et", listOf("at", "it", "ot"), listOf("secratary", "secretery", "secetary"), "Person who organises office letters and records", "Hand the permission slip to the school secretary."),
        StatutoryWord("signature", "gn", listOf("n", "ng", "kn"), listOf("sinature", "signiture", "signechure"), "Your handwritten name on a document", "Ask a parent for their signature on the form."),
        StatutoryWord("sufficient", "ci", listOf("sh", "ti", "si"), listOf("suficient", "suffishent", "sufficiant"), "Enough for what is needed", "Check we have sufficient water for the hike."),
        StatutoryWord("suggest", "gg", listOf("g", "dg", "j"), listOf("sugest", "sujest", "suggist"), "Put forward a helpful idea", "May I suggest visiting the aquarium next?"),
        StatutoryWord("symbol", "ym", listOf("im", "em", "um"), listOf("simbol", "symbal", "symble"), "A sign or picture standing for an idea", "A dove is a peaceful symbol around the world."),
        StatutoryWord("variety", "ie", listOf("ei", "ee", "ea"), listOf("varity", "vareity", "variaty"), "A rich mix of different things", "The orchard grows a wonderful variety of apples."),
        StatutoryWord("vehicle", "hi", listOf("i", "he", "ha"), listOf("vehical", "veicle", "vehecle"), "Something with wheels used for transport", "Keep back until the emergency vehicle passes.")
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
        Triple("The goverment announced a new park.", "goverment", "'government' keeps the 'n' from 'govern': govern-ment."),
        Triple("Grandad gave a marvelus speech at tea.", "marvelus", "UK spelling of 'marvellous' has double 'l' and '-ous'!"),
        Triple("The old resturant serves warm scones.", "resturant", "'restaurant' has 'au' in the middle: rest-au-rant!"),
        Triple("All fourty pupils boarded the coach.", "fourty", "'forty' drops the 'u' from 'four' — never 'fourty'!"),
        Triple("Her explaination helped the whole group.", "explaination", "'explanation' drops the 'i' from 'explain': ex-pla-na-tion!"),
        Triple("Please hand the slip to the secratary.", "secratary", "Remember: a 'secret' is inside 'secret-ary'!"),
        Triple("Our kind nieghbour lent us a ladder.", "nieghbour", "'neighbour' uses 'eigh' (and UK '-our'): n-eigh-bour!")
    )

    fun generateStatutoryY56(level: Int, scale: Double, rng: Random): MathQuestion {
        val satsChance = when {
            level != 5 -> 0.0
            scale < 0.36 -> 0.0
            scale < 0.68 -> 0.30
            else -> 0.50
        }
        if (satsChance > 0.0 && rng.nextDouble() < satsChance) {
            val pickedErr = pickPhased(satsErrorSentences, scale, rng)
            val (sentence, mistake, rule) = pickedErr.value
            return tapWordQuestion(
                categoryId = "eng_statutory_y56",
                level = 5,
                scale = pickedErr.scale,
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
        }.orderedByComplexity()
        val picked = pickPhased(pool, scale, rng)
        val item = picked.value
        val tipSuffix = if (item.tip.isNotBlank()) " ${item.tip}" else ""
        val modeTier = DifficultyPhasing.pickTier3(scale, rng)
        return when {
            modeTier == 0 && rng.nextDouble() < 0.75 -> missingLettersQuestion(
                categoryId = "eng_statutory_y56", level = level, scale = picked.scale,
                word = item.word, missingChunk = item.missing, distractorChunks = item.wrongChunks,
                clue = item.clue, sentence = item.sentence,
                explanation = "Year 5/6 statutory word: '${item.word}' — ${item.clue}.$tipSuffix",
                autoSpeak = true, missingIndex = item.missingIndex, rng = rng
            )
            modeTier == 2 && item.word.length <= 8 && rng.nextDouble() < 0.60 -> audioSpellingQuestion(
                categoryId = "eng_statutory_y56", level = level, scale = picked.scale,
                word = item.word, clue = item.clue, sentence = item.sentence,
                explanation = "Year 5/6 spelling: '${item.word}'.$tipSuffix",
                extraTiles = 2, rng = rng
            )
            else -> MathQuestion(
                id = nextId("eng_statutory_y56"),
                categoryId = "eng_statutory_y56",
                level = level,
                relativeScale = picked.scale,
                prompt = "Choose the exact Year 5/6 UK spelling!",
                englishVisual = EnglishVisual.HighlightQuoteCard(
                    text = item.clue,
                    badgeLabel = "Pick CORRECT spelling"
                ),
                inputMode = InputMode.MULTIPLE_CHOICE,
                correctAnswer = item.word,
                choices = uniqueChoices(item.word, item.wrongSpellings, 4, rng),
                explanation = "Correct spelling: '${item.word}'.$tipSuffix",
                speechText = item.word,
                speechSentence = item.sentence,
                autoSpeak = true,
                actionCue = "Pick CORRECT spelling"
            )
        }
    }
}
