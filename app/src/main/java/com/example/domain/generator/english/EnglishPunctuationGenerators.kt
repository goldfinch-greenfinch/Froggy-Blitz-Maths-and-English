package com.example.domain.generator.english

import com.example.domain.generator.english.EnglishGenHelpers.clozeMcqQuestion
import com.example.domain.generator.english.EnglishGenHelpers.nextId
import com.example.domain.generator.english.EnglishGenHelpers.pick
import com.example.domain.generator.english.EnglishGenHelpers.punctuationGapQuestion
import com.example.domain.generator.english.EnglishGenHelpers.tapWordQuestion
import com.example.domain.generator.english.EnglishGenHelpers.uniqueChoices
import com.example.domain.model.EnglishVisual
import com.example.domain.model.InputMode
import com.example.domain.model.MathQuestion
import kotlin.random.Random

/**
 * Strand 5: Punctuation (Categories 26–30, DfE Appendix 2, Years 1–6 SATs).
 */
object EnglishPunctuationGenerators {

    // 26. Capital Letters & End Punctuation (Y1–Y2)
    private val capitalNamesIEasy = listOf(
        Triple("Look at sam.", "sam", "People's names always start with a capital letter: Sam!"),
        Triple("Here i am!", "i", "The word 'I' is ALWAYS a capital letter!"),
        Triple("My dog max.", "max", "Pet names always start with a capital letter: Max!"),
        Triple("Can i play?", "i", "Always write 'I' as a capital letter!"),
        Triple("Hello ben!", "ben", "Names like 'Ben' always start with a capital letter."),
        Triple("Run with mia.", "mia", "Names like 'Mia' always start with a capital letter.")
    )
    private val capitalNamesI = listOf(
        Triple("My friend oliver has a pet frog.", "oliver", "People's names always start with a capital letter: Oliver!"),
        Triple("Yesterday i jumped over a huge puddle.", "i", "The pronoun 'I' is ALWAYS written as a capital letter!"),
        Triple("My sister lily loves baking scones.", "lily", "Names like 'Lily' always need a capital letter."),
        Triple("When i grow up, I want to fly.", "i", "Always capitalise the word 'I' on its own!")
    )
    private val endMarks = listOf(
        Triple("What time does the bus leave", "?", "This asks a question, so it needs a question mark '?'."),
        Triple("The plump frog sat on a lily pad", ".", "This is a statement, so it ends with a full stop '.'."),
        Triple("What a gigantic rainbow that is", "!", "This is an exclamation, so it ends with an exclamation mark '!'."),
        Triple("Have you seen my woolly hat", "?", "Questions end with a question mark '?'."),
        Triple("Our puppy sleeps in a cosy basket", ".", "Statements end with a full stop '.'."),
        Triple("Is that your green frog", "?", "Questions always end with a question mark '?'.")
    )
    private val capitalDaysPlaces = listOf(
        Triple("We go swimming every tuesday morning.", "tuesday", "Days of the week always start with a capital letter: Tuesday!"),
        Triple("My birthday is in october.", "october", "Months of the year always need a capital letter: October!"),
        Triple("We took the train to york.", "york", "Names of cities and towns (York) always start with a capital letter!"),
        Triple("In december we sing festive songs.", "december", "Months like 'December' always begin with a capital letter!")
    )
    private val fixBoundarySentences = listOf(
        Triple("Choose the correctly punctuated sentence:", "The robin sang. Then it flew away.", listOf("the robin sang then it flew away.", "The robin sang then it flew away", "the Robin sang. then it flew away.")),
        Triple("Choose the correctly punctuated sentence:", "Did Sam find his book? Yes, he did.", listOf("Did sam find his book. Yes he did.", "did Sam find his book? yes, he did.", "Did Sam find his book, yes he did.")),
        Triple("Choose the correctly punctuated sentence:", "On Saturday I visited London.", listOf("on saturday i visited london.", "On saturday I visited London.", "On Saturday i visited london."))
    )

    fun generateCapitalsStops(level: Int, scale: Double, rng: Random): MathQuestion = when (level) {
        1 -> {
            val pool = if (scale < 0.45) capitalNamesIEasy else capitalNamesI
            val (s, word, exp) = pick(pool, rng)
            tapWordQuestion("eng_capitals_stops", 1, scale, "Tap the word that needs a CAPITAL LETTER!", s, word, exp)
        }
        2 -> {
            val (s, mark, exp) = pick(endMarks, rng)
            clozeMcqQuestion("eng_capitals_stops", 2, scale, "Pick the missing end punctuation mark!", s, "", mark, listOf(".", "?", "!", ","), exp, s, rng)
        }
        3 -> {
            val (s, word, exp) = pick(capitalDaysPlaces, rng)
            tapWordQuestion("eng_capitals_stops", 3, scale, "Tap the day, month, or place that needs a CAPITAL LETTER!", s, word, exp)
        }
        4 -> {
            val (prompt, ans, dist) = pick(fixBoundarySentences, rng)
            MathQuestion(
                id = nextId("eng_capitals_stops"), categoryId = "eng_capitals_stops", level = 4, relativeScale = scale,
                prompt = prompt, inputMode = InputMode.MULTIPLE_CHOICE,
                correctAnswer = ans, choices = uniqueChoices(ans, dist, 4, rng),
                explanation = "Every sentence starts with a capital letter, ends with . / ? / !, and capitalises proper nouns and 'I'."
            )
        }
        else -> {
            if (rng.nextBoolean()) {
                val (s, mark, exp) = pick(endMarks, rng)
                clozeMcqQuestion("eng_capitals_stops", 5, scale, "Choose the exact punctuation to finish the sentence!", s, "", mark, listOf(".", "?", "!", ","), exp, s, rng)
            } else {
                val (s, word, exp) = pick(capitalDaysPlaces + capitalNamesI, rng)
                tapWordQuestion("eng_capitals_stops", 5, scale, "Spot the missing capital letter! Tap the word.", s, word, exp)
            }
        }
    }

    // 27. Commas for Lists, Fronted Adverbials & Clauses (Y2–Y6)
    private val listCommaGaps = listOf(
        Triple(listOf("We", "packed", "apples", "pears", "and", "plums."), 2, "Use a comma between items in a list: 'apples, pears and plums.'"),
        Triple(listOf("The", "flag", "was", "red", "white", "and", "blue."), 3, "Separate list items with a comma: 'red, white and blue.'"),
        Triple(listOf("I", "saw", "frogs", "newts", "and", "ducks."), 2, "Put a comma between 'frogs' and 'newts' in the list!"),
        Triple(listOf("She", "bought", "flour", "eggs", "and", "milk."), 2, "Place a comma after 'flour' to separate the list items.")
    )
    private val frontedCommaGaps = listOf(
        Triple(listOf("Later", "that", "evening", "the", "owl", "hooted."), 2, "Always put a comma right after a fronted adverbial: 'Later that evening,'."),
        Triple(listOf("Without", "warning", "a", "frog", "leaped", "out."), 1, "Put a comma after the fronted adverbial 'Without warning,'!"),
        Triple(listOf("Before", "breakfast", "Maya", "fed", "the", "cat."), 1, "Place a comma after the fronted adverbial 'Before breakfast,'."),
        Triple(listOf("Suddenly", "the", "lights", "flickered", "on."), 0, "Put a comma right after the fronted adverbial 'Suddenly,'!")
    )
    private val subClauseCommaGaps = listOf(
        Triple(listOf("Although", "it", "rained", "we", "enjoyed", "sports", "day."), 2, "When a subordinate clause comes first, put a comma after it: 'Although it rained,'."),
        Triple(listOf("When", "the", "bell", "rang", "everyone", "lined", "up."), 3, "Place a comma after the opening clause 'When the bell rang,'."),
        Triple(listOf("If", "you", "hurry", "we", "will", "catch", "the", "bus."), 2, "Use a comma after 'If you hurry,' before the main clause."),
        Triple(listOf("Because", "she", "practised", "Lily", "won", "the", "race."), 2, "Put a comma after the opening clause 'Because she practised,'.")
    )
    private val clarifyCommas = listOf(
        Triple("Which sentence invites Grandma to dinner (instead of eating her!)?", "Let's eat, Grandma!", listOf("Let's eat Grandma!", "Let's, eat Grandma!", "Let's eat Grandma,!")),
        Triple("Which sentence shows Tom has THREE separate hobbies?", "Tom likes baking, dogs, and swimming.", listOf("Tom likes baking dogs and swimming.", "Tom, likes baking dogs and swimming.", "Tom likes baking dogs, and swimming.")),
        Triple("Which sentence clearly means we stopped to help the duck?", "Slow down, duck crossing ahead!", listOf("Slow down duck, crossing ahead!", "Slow, down duck crossing ahead!", "Slow down duck crossing, ahead!"))
    )
    private val parenthesisCommas = listOf(
        Triple("Choose the sentence with correct commas around the extra detail:", "My dog, who is very fluffy, loves snow.", listOf("My dog who is very fluffy, loves snow.", "My dog, who is very fluffy loves snow.", "My, dog who is very fluffy, loves snow.")),
        Triple("Choose the sentence with correct parenthesis commas:", "Edinburgh, the capital of Scotland, has a famous castle.", listOf("Edinburgh the capital of Scotland, has a famous castle.", "Edinburgh, the capital of Scotland has a famous castle.", "Edinburgh the capital, of Scotland, has a famous castle."))
    )

    fun generateCommas(level: Int, scale: Double, rng: Random): MathQuestion = when (level) {
        1 -> {
            val (tokens, gapIdx, exp) = pick(listCommaGaps, rng)
            punctuationGapQuestion("eng_commas", 1, scale, "Tap the gap where the COMMA ( , ) belongs in this list!", tokens, ",", gapIdx, exp)
        }
        2 -> {
            val (tokens, gapIdx, exp) = pick(frontedCommaGaps, rng)
            punctuationGapQuestion("eng_commas", 2, scale, "Tap where the COMMA ( , ) goes after the fronted adverbial!", tokens, ",", gapIdx, exp)
        }
        3 -> {
            val (tokens, gapIdx, exp) = pick(subClauseCommaGaps, rng)
            punctuationGapQuestion("eng_commas", 3, scale, "Tap where the COMMA ( , ) separates the subordinate clause!", tokens, ",", gapIdx, exp)
        }
        4 -> {
            val (prompt, ans, dist) = pick(clarifyCommas, rng)
            MathQuestion(
                id = nextId("eng_commas"), categoryId = "eng_commas", level = 4, relativeScale = scale,
                prompt = prompt, inputMode = InputMode.MULTIPLE_CHOICE,
                correctAnswer = ans, choices = uniqueChoices(ans, dist, 4, rng),
                explanation = "A single comma can completely change the meaning of a sentence!"
            )
        }
        else -> {
            val (prompt, ans, dist) = pick(parenthesisCommas, rng)
            MathQuestion(
                id = nextId("eng_commas"), categoryId = "eng_commas", level = 5, relativeScale = scale,
                prompt = prompt, inputMode = InputMode.MULTIPLE_CHOICE,
                correctAnswer = ans, choices = uniqueChoices(ans, dist, 4, rng),
                explanation = "Parenthesis commas always come in a matching pair around the extra information!"
            )
        }
    }

    // 28. Apostrophes (Contractions & Possession, Y2–Y5)
    private val contractions = listOf(
        Triple("do not", "don't", listOf("do'nt", "dont'", "d'not")),
        Triple("will not", "won't", listOf("willn't", "wo'nt", "wont'")),
        Triple("could not", "couldn't", listOf("could'nt", "couldnt'", "cou'dnt")),
        Triple("I am", "I'm", listOf("Im'", "I'am", "'Im")),
        Triple("they are", "they're", listOf("theyre'", "the'yre", "they'r")),
        Triple("we have", "we've", listOf("wev'e", "w'eve", "we'v"))
    )
    private val expandContractions = listOf(
        Triple("they've", "they have", listOf("they were", "they will", "they had")),
        Triple("she'll", "she will", listOf("she would", "she is", "she all")),
        Triple("wasn't", "was not", listOf("were not", "was never", "is not")),
        Triple("you're", "you are", listOf("you were", "your", "you have")),
        Triple("doesn't", "does not", listOf("do not", "did not", "done not"))
    )
    private val singularPossession = listOf(
        Triple("The", "muddy collar was hanging on the hook.", "dog's" to listOf("dogs", "dogs'", "dog'")),
        Triple("We borrowed", "colourful umbrella.", "Maya's" to listOf("Mayas", "Mayas'", "Maya'")),
        Triple("The", "mane shone in the morning sun.", "lion's" to listOf("lions", "lions'", "lion'")),
        Triple("I fixed my", "wobbly bicycle chain.", "brother's" to listOf("brothers", "brothers'", "brother'"))
    )
    private val pluralPossession = listOf(
        Triple("All the", "coats were neatly hung up. (more than one girl)", "girls'" to listOf("girl's", "girls", "girl'")),
        Triple("The", "playground had a new climbing frame. (plural irregular)", "children's" to listOf("childrens'", "childrens", "child's")),
        Triple("Both", "nests sat high in the hedge. (two robins)", "robins'" to listOf("robin's", "robins", "robin'")),
        Triple("The", "den was hidden in the woods. (more than one fox)", "foxes'" to listOf("fox's", "foxes", "foxe's"))
    )
    private val itsTraps = listOf(
        Triple("The hedgehog curled up to protect", "soft tummy.", "its" to listOf("it's", "its'", "it")),
        Triple("Grab a jumper —", "getting chilly outside!", "it's" to listOf("its", "its'", "is")),
        Triple("Choose the sentence with NO apostrophe mistake:", "The baker sells warm scones and cakes.", listOf("The baker sell's warm scones and cake's.", "The baker sells warm scone's and cakes.", "The baker's sells warm scones."))
    )

    fun generateApostrophes(level: Int, scale: Double, rng: Random): MathQuestion = when (level) {
        1 -> {
            val (full, short, dist) = pick(contractions, rng)
            MathQuestion(
                id = nextId("eng_apostrophes"), categoryId = "eng_apostrophes", level = 1, relativeScale = scale,
                prompt = "Contract '$full' using an apostrophe for the missing letters!",
                englishVisual = EnglishVisual.HighlightQuoteCard(text = full, badgeLabel = "Contraction"),
                inputMode = InputMode.MULTIPLE_CHOICE, correctAnswer = short, choices = uniqueChoices(short, dist, 4, rng),
                explanation = "The apostrophe goes exactly where the missing letter(s) were removed: '$short'."
            )
        }
        2 -> {
            val (short, full, dist) = pick(expandContractions, rng)
            MathQuestion(
                id = nextId("eng_apostrophes"), categoryId = "eng_apostrophes", level = 2, relativeScale = scale,
                prompt = "What two words is '$short' short for?",
                englishVisual = EnglishVisual.HighlightQuoteCard(text = short, badgeLabel = "Expand Contraction"),
                inputMode = InputMode.MULTIPLE_CHOICE, correctAnswer = full, choices = uniqueChoices(full, dist, 4, rng),
                explanation = "'$short' is the contracted form of '$full'."
            )
        }
        3 -> {
            val (b, a, pair) = pick(singularPossession, rng)
            clozeMcqQuestion("eng_apostrophes", 3, scale, "Show SINGULAR possession (belonging to one)!", b, a, pair.first, pair.second, "Add 's to show something belongs to one person or animal.", "$b ${pair.first} $a", rng)
        }
        4 -> {
            val (b, a, pair) = pick(pluralPossession, rng)
            clozeMcqQuestion("eng_apostrophes", 4, scale, "Show PLURAL possession carefully!", b, a, pair.first, pair.second, "Plurals ending in -s take s' (girls'); irregular plurals take 's (children's)!", "$b ${pair.first} $a", rng)
        }
        else -> {
            val item = pick(itsTraps, rng)
            if (item.first.startsWith("Choose")) {
                @Suppress("UNCHECKED_CAST")
                val dist = item.third as List<String>
                MathQuestion(
                    id = nextId("eng_apostrophes"), categoryId = "eng_apostrophes", level = 5, relativeScale = scale,
                    prompt = item.first, inputMode = InputMode.MULTIPLE_CHOICE,
                    correctAnswer = item.second, choices = uniqueChoices(item.second, dist, 4, rng),
                    explanation = "Never use an apostrophe just to make an ordinary plural (scones, cakes)!"
                )
            } else {
                @Suppress("UNCHECKED_CAST")
                val pair = item.third as Pair<String, List<String>>
                clozeMcqQuestion("eng_apostrophes", 5, scale, "Tricky trap: 'its' (belonging) or 'it's' (it is)?", item.first, item.second, pair.first, pair.second, "'it's' = 'it is'; 'its' (no apostrophe!) means belonging to it.", "${item.first} ${pair.first} ${item.second}", rng)
            }
        }
    }

    // 29. Inverted Commas & Direct Speech (Y3–Y5)
    private val speechL1 = listOf(
        Triple("Which words are actually SPOKEN aloud?\n\"Watch out for the mud!\" shouted Sam.", "Watch out for the mud!", listOf("shouted Sam", "Watch out shouted", "for the mud shouted")),
        Triple("Where do inverted commas go in direct speech?", "Around only the words spoken aloud", listOf("Around the whole sentence", "Around the speaker's name only", "After the full stop only")),
        Triple("Spot the spoken words:\nLily whispered, \"I found a shiny pebble.\"", "I found a shiny pebble.", listOf("Lily whispered", "whispered I found", "Lily found a pebble"))
    )
    private val speechL2 = listOf(
        Triple("Choose the correctly punctuated direct speech:", "\"Look at that rainbow!\" cheered Priya.", listOf("\"Look at that rainbow\"! cheered Priya.", "\"Look at that rainbow!\" Cheered Priya.", "Look at that rainbow! \"cheered Priya.\"")),
        Triple("Choose the correctly punctuated direct speech:", "\"Can we play outside?\" asked Leo.", listOf("\"Can we play outside\"? asked Leo.", "\"Can we play outside?\" Asked Leo.", "\"Can we play outside,\" asked Leo?")),
        Triple("Choose the correctly punctuated direct speech:", "\"I love scones,\" smiled Grandad.", listOf("\"I love scones\", smiled Grandad.", "\"I love scones.\" smiled Grandad.", "\"I love scones,\" Smiled Grandad."))
    )
    private val speechL3 = listOf(
        Triple("Reporting clause FIRST — choose the exact punctuation:", "Sam whispered, \"Follow me quietly.\"", listOf("Sam whispered \"Follow me quietly.\"", "Sam whispered, \"follow me quietly.\"", "Sam whispered. \"Follow me quietly\"")),
        Triple("Reporting clause FIRST — choose the exact punctuation:", "Mum called, \"Tea is on the table!\"", listOf("Mum called \"Tea is on the table!\"", "Mum called, \"tea is on the table!\"", "Mum called, \"Tea is on the table\"!"))
    )
    private val speechL4 = listOf(
        Triple("Split speech! Choose the correct punctuation:", "\"Wait,\" cried Ali, \"the path is icy!\"", listOf("\"Wait,\" cried Ali. \"the path is icy!\"", "\"Wait\", cried Ali, \"The path is icy!\"", "\"Wait\" cried Ali \"the path is icy!\"")),
        Triple("Split speech! Choose the correct punctuation:", "\"First,\" said the chef, \"whisk the eggs.\"", listOf("\"First\", said the chef, \"Whisk the eggs.\"", "\"First\" said the chef, \"whisk the eggs.\"", "\"First,\" said the chef. \"whisk the eggs.\""))
    )
    private val speechL5 = listOf(
        Triple("Which sentence uses REPORTED (indirect) speech (no inverted commas)?", "Maya said that she had finished her painting.", listOf("Maya said, \"I have finished my painting.\"", "\"I have finished!\" cheered Maya.", "Maya asked, \"Have you finished?\"")),
        Triple("Turn into REPORTED speech:\nSam said, \"I am ready.\"", "Sam said that he was ready.", listOf("Sam said, \"he was ready.\"", "Sam said \"I am ready.\"", "Sam said that I am ready!"))
    )

    fun generateDirectSpeech(level: Int, scale: Double, rng: Random): MathQuestion {
        val (prompt, ans, dist) = pick(
            when (level) {
                1 -> speechL1
                2 -> speechL2
                3 -> speechL3
                4 -> speechL4
                else -> speechL5
            },
            rng
        )
        return MathQuestion(
            id = nextId("eng_direct_speech"),
            categoryId = "eng_direct_speech",
            level = level,
            relativeScale = scale,
            prompt = prompt,
            inputMode = InputMode.MULTIPLE_CHOICE,
            correctAnswer = ans,
            choices = uniqueChoices(ans, dist, 4, rng),
            explanation = "UK Direct Speech rule: put punctuation (, ! ?) INSIDE the closing inverted commas, and use a comma after a reporting clause."
        )
    }

    // 30. Colons, Semicolons, Brackets, Dashes & Hyphens (Y5–Y6 SATs)
    private val bracketsDashes = listOf(
        Triple("Choose the sentence using BRACKETS for parenthesis accurately:", "My cousin (who lives in Cardiff) plays rugby.", listOf("My cousin (who lives in Cardiff plays rugby).", "(My cousin who lives in Cardiff) plays rugby.", "My cousin who (lives in Cardiff) plays rugby.")),
        Triple("Choose the sentence using DASHES for parenthesis accurately:", "The giant oak — over 300 years old — shaded the green.", listOf("The giant oak — over 300 years old shaded the green.", "The giant — oak over 300 years old — shaded the green.", "The giant oak over 300 — years old — shaded the green."))
    )
    private val hyphensClarity = listOf(
        Triple("A shark that eats people is a...", "man-eating shark", listOf("man eating shark", "man eating-shark", "man-eating-shark")),
        Triple("A person who is 10 years old is a...", "ten-year-old child", listOf("ten year old-child", "ten-year old child", "ten year-old child")),
        Triple("Which phrase means to put a new cover on a chair (not get better)?", "re-cover the sofa", listOf("recover the sofa", "re cover-the sofa", "recov-er the sofa")),
        Triple("A recipe that uses no sugar is...", "sugar-free jam", listOf("sugar free jam", "sugar free-jam", "sug-ar free jam"))
    )
    private val colonGaps = listOf(
        Triple(listOf("We", "need", "three", "items", "rope,", "a", "torch", "and", "a", "map."), 3, "Use a colon ( : ) after a full clause to introduce a list: 'three items:'."),
        Triple(listOf("One", "thing", "was", "clear", "the", "treasure", "had", "vanished."), 3, "Use a colon ( : ) to introduce an explanation: 'was clear:'."),
        Triple(listOf("Pack", "your", "kit", "boots,", "shin", "pads", "and", "water."), 2, "Place a colon ( : ) after 'kit' to introduce the list.")
    )
    private val semicolonGaps = listOf(
        Triple(listOf("The", "sun", "set", "behind", "the", "hills", "the", "owls", "began", "to", "call."), 5, "A semicolon ( ; ) joins two closely linked main clauses without a conjunction!"),
        Triple(listOf("Rain", "drummed", "on", "the", "roof", "inside,", "the", "fire", "crackled."), 4, "Place a semicolon ( ; ) between the two closely related main clauses."),
        Triple(listOf("Oliver", "loves", "chess", "his", "sister", "prefers", "cricket."), 2, "Use a semicolon ( ; ) after 'chess' to link the two balanced clauses.")
    )
    private val satsPunctMix = listOf(
        Triple("Which punctuation mark joins two closely related main clauses WITHOUT 'and'?", "Semicolon ( ; )", listOf("Comma ( , )", "Hyphen ( - )", "Apostrophe ( ' )")),
        Triple("Which mark shows suspense or trailing off at the end of a story?", "Ellipsis ( ... )", listOf("Colon ( : )", "Brackets ( () )", "Hyphen ( - )")),
        Triple("Which sentence uses a COLON correctly?", "She had one ambition: to sail around Britain.", listOf("She wanted: to sail around Britain.", "She had: one ambition to sail.", "To sail: around Britain was fun."))
    )

    fun generateAdvancedPunctuation(level: Int, scale: Double, rng: Random): MathQuestion = when (level) {
        1 -> {
            val (prompt, ans, dist) = pick(bracketsDashes, rng)
            MathQuestion(
                id = nextId("eng_advanced_punctuation"), categoryId = "eng_advanced_punctuation", level = 1, relativeScale = scale,
                prompt = prompt, inputMode = InputMode.MULTIPLE_CHOICE,
                correctAnswer = ans, choices = uniqueChoices(ans, dist, 4, rng),
                explanation = "Parenthesis (brackets, dashes, or commas) wraps around extra info that could be removed without breaking the sentence."
            )
        }
        2 -> {
            val (prompt, ans, dist) = pick(hyphensClarity, rng)
            MathQuestion(
                id = nextId("eng_advanced_punctuation"), categoryId = "eng_advanced_punctuation", level = 2, relativeScale = scale,
                prompt = prompt, inputMode = InputMode.MULTIPLE_CHOICE,
                correctAnswer = ans, choices = uniqueChoices(ans, dist, 4, rng),
                explanation = "Hyphens join compound adjectives before a noun to prevent ambiguity!"
            )
        }
        3 -> {
            val (tokens, gapIdx, exp) = pick(colonGaps, rng)
            punctuationGapQuestion("eng_advanced_punctuation", 3, scale, "Tap the gap where the COLON ( : ) belongs!", tokens, ":", gapIdx, exp)
        }
        4 -> {
            val (tokens, gapIdx, exp) = pick(semicolonGaps, rng)
            punctuationGapQuestion("eng_advanced_punctuation", 4, scale, "Tap the gap where the SEMICOLON ( ; ) joins the two clauses!", tokens, ";", gapIdx, exp)
        }
        else -> {
            val (prompt, ans, dist) = pick(satsPunctMix, rng)
            MathQuestion(
                id = nextId("eng_advanced_punctuation"), categoryId = "eng_advanced_punctuation", level = 5, relativeScale = scale,
                prompt = prompt, inputMode = InputMode.MULTIPLE_CHOICE,
                correctAnswer = ans, choices = uniqueChoices(ans, dist, 4, rng),
                explanation = "Year 6 SATs punctuation: colons introduce lists/explanations, semicolons join linked main clauses, ellipses create suspense."
            )
        }
    }
}
