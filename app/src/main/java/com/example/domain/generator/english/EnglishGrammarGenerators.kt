package com.example.domain.generator.english

import com.example.domain.generator.english.EnglishGenHelpers.clozeMcqQuestion
import com.example.domain.generator.english.EnglishGenHelpers.nextId
import com.example.domain.generator.english.EnglishGenHelpers.pick
import com.example.domain.generator.english.EnglishGenHelpers.sentenceBuilderQuestion
import com.example.domain.generator.english.EnglishGenHelpers.tapWordQuestion
import com.example.domain.generator.english.EnglishGenHelpers.uniqueChoices
import com.example.domain.model.EnglishVisual
import com.example.domain.model.InputMode
import com.example.domain.model.MathQuestion
import kotlin.random.Random

/**
 * Strand 4: Grammar & Sentence Structure (Categories 20–25, DfE Appendix 2, Years 1–6).
 */
object EnglishGrammarGenerators {

    // 20. Sentence Types & Building (Y1–Y2+)
    private val buildSentencesEasy = listOf(
        listOf("Frogs", "hop."),
        listOf("Dogs", "bark."),
        listOf("Cats", "purr."),
        listOf("Birds", "sing."),
        listOf("Fish", "swim."),
        listOf("Bees", "buzz."),
        listOf("Ducks", "quack."),
        listOf("Stars", "shine.")
    )
    private val buildSentencesMedium = listOf(
        listOf("The", "sun", "shines."),
        listOf("My", "cat", "sleeps."),
        listOf("A", "frog", "jumped."),
        listOf("Green", "frogs", "leap."),
        listOf("Red", "buses", "stop."),
        listOf("Warm", "rain", "fell."),
        listOf("Big", "dogs", "run."),
        listOf("Small", "birds", "fly.")
    )
    private val buildSentences = listOf(
        listOf("The", "green", "frog", "jumped."),
        listOf("My", "puppy", "loves", "muddy", "puddles."),
        listOf("Two", "robins", "sang", "in", "the", "oak."),
        listOf("We", "baked", "warm", "lemon", "scones."),
        listOf("A", "red", "bus", "stopped", "outside."),
        listOf("Sam", "read", "an", "exciting", "book."),
        listOf("The", "clever", "fox", "crossed", "the", "lane."),
        listOf("Our", "class", "planted", "tall", "sunflowers.")
    )
    private val stmtVsQuestion = listOf(
        Triple("Where did the badger hide?", "Question", "It asks something and ends with a question mark '?'."),
        Triple("The owl perched on the fence.", "Statement", "It tells us a fact and ends with a full stop '.'."),
        Triple("Can you hear the church bells?", "Question", "It asks a question and ends with '?'."),
        Triple("Our class grew tall sunflowers.", "Statement", "It gives information and ends with a full stop."),
        Triple("When does the next train arrive?", "Question", "It asks for information and ends with '?'."),
        Triple("The lighthouse shines across the bay.", "Statement", "It states a fact and ends with a full stop."),
        Triple("Have you packed your swimming kit?", "Question", "It asks a question and ends with '?'."),
        Triple("Autumn leaves floated across the pond.", "Statement", "It tells us what happened and ends with a full stop."),
        Triple("Who left this bright yellow umbrella here?", "Question", "It asks a question starting with 'Who' and ends with '?'."),
        Triple("Twelve frogs rested on the warm stones.", "Statement", "It gives information and ends with a full stop.")
    )
    private val cmdVsExclaim = listOf(
        Triple("Put your coat on the peg.", "Command", "Starts with an imperative ('bossy') verb telling you to do something!"),
        Triple("What a brilliant goal that was!", "Exclamation", "UK KS1/KS2 rule: starts with 'What' or 'How' and has a verb + '!'."),
        Triple("Mix the flour and butter gently.", "Command", "Starts with the imperative verb 'Mix' — it gives an instruction."),
        Triple("How tall that ancient oak is!", "Exclamation", "Starts with 'How', includes a verb ('is'), and ends with '!'."),
        Triple("Close the garden gate behind you.", "Command", "Starts with the imperative verb 'Close' to give an instruction."),
        Triple("What a noisy storm we had!", "Exclamation", "Starts with 'What', includes a verb ('had'), and ends with '!'."),
        Triple("Fold the green paper neatly in half.", "Command", "Starts with the imperative verb 'Fold' — it is a command."),
        Triple("How swiftly the fox leaped the wall!", "Exclamation", "Starts with 'How', includes a verb ('leaped'), and ends with '!'."),
        Triple("Pass the watering can to Grandad.", "Command", "Starts with the imperative verb 'Pass' — it gives an instruction."),
        Triple("What a dazzling sunset painted the bay!", "Exclamation", "Starts with 'What', includes a verb ('painted'), and ends with '!'.")
    )
    private val allFourTypes = listOf(
        Triple("Please close the classroom window.", "Command", "Gives an instruction using the imperative verb 'close'."),
        Triple("Have you finished your drawing?", "Question", "Asks a question and ends with '?'."),
        Triple("What an enormous splash the frog made!", "Exclamation", "Starts with 'What', contains a verb ('made'), and ends with '!'."),
        Triple("Autumn leaves drift down the lane.", "Statement", "States a fact and ends with a full stop."),
        Triple("How sparkling the pond looks today!", "Exclamation", "Starts with 'How', has a verb ('looks'), and ends with '!'."),
        Triple("Turn left at the red postbox.", "Command", "Gives a clear direction with the bossy verb 'Turn'."),
        Triple("Why do hedgehogs hibernate in winter?", "Question", "Asks a question and ends with '?'."),
        Triple("The baker arranged warm loaves on the tray.", "Statement", "Tells us a fact and ends with a full stop."),
        Triple("Check your compass before setting off.", "Command", "Gives an instruction starting with the imperative verb 'Check'."),
        Triple("What a peaceful meadow we discovered!", "Exclamation", "Starts with 'What', contains a verb ('discovered'), and ends with '!'.")
    )
    private val transformSentences = listOf(
        Triple("Turn this STATEMENT into a QUESTION:\n'You are coming to the park.'", "Are you coming to the park?", listOf("Come to the park now.", "What a nice park it is!", "You came to the park.")),
        Triple("Turn this QUESTION into a COMMAND:\n'Will you pass the ruler?'", "Pass the ruler, please.", listOf("You passed the ruler.", "What a long ruler!", "Is that a ruler?")),
        Triple("Which is a true UK SATs EXCLAMATION sentence?", "How brightly the stars shine!", listOf("Watch out for the steps!", "The stars shine brightly.", "Do the stars shine brightly?")),
        Triple("Turn this COMMAND into a QUESTION:\n'Tidy your art table.'", "Could you tidy your art table?", listOf("You tidied your art table.", "What a tidy art table that is!", "Tidy it right away!")),
        Triple("Turn this QUESTION into a STATEMENT:\n'Is the library open today?'", "The library is open today.", listOf("Open the library now.", "How open the library is!", "Was the library open?")),
        Triple("Which sentence is a COMMAND?", "Wash your muddy boots outside.", listOf("How muddy your boots are!", "Are your boots muddy?", "Your boots are very muddy.")),
        Triple("Turn this STATEMENT into a QUESTION:\n'She can swim twenty lengths.'", "Can she swim twenty lengths?", listOf("Swim twenty lengths now.", "How far she can swim!", "She swam twenty lengths.")),
        Triple("Which is a true UK SATs EXCLAMATION sentence?", "What a giant pumpkin you grew!", listOf("Stop running near the pond!", "Did you grow that pumpkin?", "You grew a giant pumpkin.")),
        Triple("Turn this STATEMENT into a QUESTION:\n'They have visited York Minster.'", "Have they visited York Minster?", listOf("Visit York Minster soon.", "What a huge minster it is!", "They visited York Minster.")),
        Triple("Turn this QUESTION into a COMMAND:\n'Could you lock the shed door?'", "Lock the shed door, please.", listOf("You locked the shed door.", "How sturdy the shed door is!", "Did you lock the door?"))
    )

    fun generateSentenceTypes(level: Int, scale: Double, rng: Random): MathQuestion = when (level) {
        1 -> {
            val (pool, adjustedScale) = when {
                scale < 0.38 -> buildSentencesEasy to (0.18 + scale * 0.40)
                scale < 0.72 -> buildSentencesMedium to (0.45 + (scale - 0.38) * 0.60)
                else -> buildSentences to (0.72 + (scale - 0.72) * 0.85)
            }
            val tokens = pick(pool, rng)
            sentenceBuilderQuestion(
                "eng_sentence_types", 1, adjustedScale.coerceIn(0.15, 0.96),
                "Tap the word tiles in order to build a complete sentence!",
                tokens, false,
                "Remember: sentences start with a capital letter and end with a full stop: '${tokens.joinToString(" ")}'",
                "Build a clear sentence", rng
            )
        }
        2 -> {
            val (s, type, exp) = pick(stmtVsQuestion, rng)
            MathQuestion(
                id = nextId("eng_sentence_types"), categoryId = "eng_sentence_types", level = 2, relativeScale = scale,
                prompt = "Is this a Statement or a Question?",
                englishVisual = EnglishVisual.HighlightQuoteCard(text = s, badgeLabel = "STATEMENT or QUESTION?"),
                inputMode = InputMode.MULTIPLE_CHOICE, correctAnswer = type,
                choices = listOf("Statement", "Question"),
                explanation = exp, speechText = s,
                actionCue = "STATEMENT or QUESTION?"
            )
        }
        3 -> {
            val (s, type, exp) = pick(cmdVsExclaim, rng)
            MathQuestion(
                id = nextId("eng_sentence_types"), categoryId = "eng_sentence_types", level = 3, relativeScale = scale,
                prompt = "Is this a Command or an Exclamation?",
                englishVisual = EnglishVisual.HighlightQuoteCard(text = s, badgeLabel = "COMMAND or EXCLAMATION?"),
                inputMode = InputMode.MULTIPLE_CHOICE, correctAnswer = type,
                choices = listOf("Command", "Exclamation"),
                explanation = exp, speechText = s,
                actionCue = "COMMAND or EXCLAMATION?"
            )
        }
        4 -> {
            val (s, type, exp) = pick(allFourTypes, rng)
            MathQuestion(
                id = nextId("eng_sentence_types"), categoryId = "eng_sentence_types", level = 4, relativeScale = scale,
                prompt = "Identify the sentence type!",
                englishVisual = EnglishVisual.HighlightQuoteCard(text = s, badgeLabel = "Identify SENTENCE type"),
                inputMode = InputMode.MULTIPLE_CHOICE, correctAnswer = type,
                choices = listOf("Statement", "Question", "Command", "Exclamation"),
                explanation = exp, speechText = s,
                actionCue = "Identify SENTENCE type"
            )
        }
        else -> {
            val (prompt, ans, dist) = pick(transformSentences, rng)
            MathQuestion(
                id = nextId("eng_sentence_types"), categoryId = "eng_sentence_types", level = 5, relativeScale = scale,
                prompt = prompt, inputMode = InputMode.MULTIPLE_CHOICE,
                correctAnswer = ans, choices = uniqueChoices(ans, dist, 4, rng),
                explanation = "'$ans' matches the target sentence function accurately."
            )
        }
    }

    // 21. Verb Tenses & Aspect (Y2–Y6)
    private val pastPresent = listOf(
        Triple("Yesterday, Mia", "her bike to the park.", "rode" to listOf("rides", "riding", "ride")),
        Triple("Every morning, the baker", "fresh crusty loaves.", "bakes" to listOf("baked", "baking", "bake")),
        Triple("Last night, the stars", "above the meadow.", "twinkled" to listOf("twinkles", "twinkling", "twinkle")),
        Triple("Right now, the pond", "calm and glassy.", "looks" to listOf("looked", "looking", "look")),
        Triple("Last Saturday, we", "sandcastles on the beach.", "built" to listOf("builds", "building", "build")),
        Triple("Every winter, robins", "our bird feeder.", "visit" to listOf("visited", "visiting", "visits")),
        Triple("Earlier today, Leo", "a tall tower of blocks.", "stacked" to listOf("stacks", "stacking", "stack")),
        Triple("Usually, the school bell", "at nine o'clock.", "rings" to listOf("rang", "ringing", "ring")),
        Triple("Last autumn, geese", "south over our village.", "flew" to listOf("fly", "flying", "flies")),
        Triple("Every Friday, our class", "for twenty minutes.", "swims" to listOf("swam", "swimming", "swum"))
    )
    private val irregularPast = listOf(
        Triple("catch (past tense)", "caught", listOf("catched", "catcht", "cought")),
        Triple("buy (past tense)", "bought", listOf("buyed", "brought", "baught")),
        Triple("swim (past tense)", "swam", listOf("swimmed", "swimed", "swum")),
        Triple("teach (past tense)", "taught", listOf("teached", "tought", "teacht")),
        Triple("write (past tense)", "wrote", listOf("writed", "wroted", "written")),
        Triple("bring (past tense)", "brought", listOf("bringed", "brang", "bought")),
        Triple("fly (past tense)", "flew", listOf("flied", "flowed", "flown")),
        Triple("draw (past tense)", "drew", listOf("drawed", "drawn", "drowed")),
        Triple("choose (past tense)", "chose", listOf("choosed", "chosen", "chosed")),
        Triple("speak (past tense)", "spoke", listOf("speaked", "spoken", "spake")),
        Triple("sing (past tense)", "sang", listOf("singed", "sung", "song"))
    )
    private val progressiveItems = listOf(
        Triple("The frogs were leaping across the lily pads.", "Past progressive", "'were + -ing' shows an ongoing action in the past."),
        Triple("Oliver is painting a watercolour castle.", "Present progressive", "'is + -ing' shows an action happening right now."),
        Triple("We are practising our choir song.", "Present progressive", "'are + -ing' is the present progressive tense."),
        Triple("Rain was tapping softly against the glass.", "Past progressive", "'was + -ing' is the past progressive tense."),
        Triple("The puppies are chasing yellow leaves.", "Present progressive", "'are + -ing' is happening right now — present progressive!"),
        Triple("Grandad was mending the wooden bench.", "Past progressive", "'was + -ing' shows an ongoing past action."),
        Triple("I am learning a new song on the recorder.", "Present progressive", "'am + -ing' is the present progressive tense."),
        Triple("Snowflakes were drifting onto the window sill.", "Past progressive", "'were + -ing' is the past progressive tense."),
        Triple("The baker is dusting the loaves with flour.", "Present progressive", "'is + -ing' shows an action happening right now."),
        Triple("Two otters were diving beneath the wooden pier.", "Past progressive", "'were + -ing' shows an ongoing past action.")
    )
    private val presentPerfect = listOf(
        Triple("She", "finished all three chapters already.", "has" to listOf("is", "was", "did")),
        Triple("We", "lived in Bristol since 2021.", "have" to listOf("has", "are", "were")),
        Triple("Have you ever", "a shooting star?", "seen" to listOf("saw", "see", "seeing")),
        Triple("Tom has", "his football boots at home.", "forgotten" to listOf("forgot", "forget", "forgetting")),
        Triple("The robins", "built a cosy nest in the ivy.", "have" to listOf("has", "are", "were")),
        Triple("Maya has", "two gold stars this morning.", "won" to listOf("win", "winning", "winned")),
        Triple("I", "never visited Snowdonia before.", "have" to listOf("has", "am", "was")),
        Triple("Dad has", "a delicious loaf of soda bread.", "baked" to listOf("bake", "baking", "bakes")),
        Triple("Our sunflowers have", "taller than the fence!", "grown" to listOf("grew", "grow", "growing")),
        Triple("Has Leo", "his thank-you letter yet?", "written" to listOf("wrote", "write", "writing"))
    )
    private val pastPerfectMix = listOf(
        Triple("By the time we arrived, the train had departed.", "Past perfect", "'had + past participle' shows an earlier past action."),
        Triple("Maya has visited Edinburgh twice.", "Present perfect", "'has + past participle' links past experience to the present."),
        Triple("The children were cheering loudly.", "Past progressive", "'were + -ing' is the past progressive tense."),
        Triple("Before lunch, he had already tidied his desk.", "Past perfect", "'had + tidied' is the past perfect tense."),
        Triple("We have learned ten new spellings this week.", "Present perfect", "'have + learned' is the present perfect tense."),
        Triple("The fox crept quietly across the lane.", "Simple past", "'crept' alone is the simple past tense."),
        Triple("Before the rain began, we had packed our tent.", "Past perfect", "'had + packed' shows an action finished before another past event."),
        Triple("The kettle was whistling in the kitchen.", "Past progressive", "'was + -ing' is the past progressive tense."),
        Triple("By dusk, the lighthouse keeper had lit the great lamp.", "Past perfect", "'had + lit' shows an action completed before dusk."),
        Triple("She has broken the school high-jump record!", "Present perfect", "'has + broken' connects a past achievement to now.")
    )

    fun generateTenses(level: Int, scale: Double, rng: Random): MathQuestion = when (level) {
        1 -> {
            val (b, a, pair) = pick(pastPresent, rng)
            clozeMcqQuestion("eng_tenses", 1, scale, "Pick the verb in the right tense!", b, a, pair.first, pair.second, "Match the time clue ('Yesterday', 'Every morning') with the verb tense.", "$b ${pair.first} $a", rng, actionCue = "Pick VERB tense")
        }
        2 -> {
            val (cue, ans, dist) = pick(irregularPast, rng)
            MathQuestion(
                id = nextId("eng_tenses"), categoryId = "eng_tenses", level = 2, relativeScale = scale,
                prompt = "What is the irregular past tense?",
                englishVisual = EnglishVisual.HighlightQuoteCard(text = cue, badgeLabel = "Find PAST tense"),
                inputMode = InputMode.MULTIPLE_CHOICE, correctAnswer = ans, choices = uniqueChoices(ans, dist, 4, rng),
                explanation = "This verb is irregular — its past tense is '$ans'.",
                actionCue = "Find PAST tense"
            )
        }
        3 -> {
            val (s, tense, exp) = pick(progressiveItems, rng)
            MathQuestion(
                id = nextId("eng_tenses"), categoryId = "eng_tenses", level = 3, relativeScale = scale,
                prompt = "Which progressive tense is used here?",
                englishVisual = EnglishVisual.HighlightQuoteCard(text = s, badgeLabel = "Identify TENSE"),
                inputMode = InputMode.MULTIPLE_CHOICE, correctAnswer = tense,
                choices = listOf("Present progressive", "Past progressive", "Simple past", "Simple present"),
                explanation = exp,
                actionCue = "Identify TENSE"
            )
        }
        4 -> {
            val (b, a, pair) = pick(presentPerfect, rng)
            clozeMcqQuestion("eng_tenses", 4, scale, "Complete the PRESENT PERFECT tense (has/have + past participle)!", b, a, pair.first, pair.second, "Present perfect uses 'has/have' + past participle to connect past to now.", "$b ${pair.first} $a", rng, actionCue = "PRESENT PERFECT verb")
        }
        else -> {
            val (s, tense, exp) = pick(pastPerfectMix, rng)
            MathQuestion(
                id = nextId("eng_tenses"), categoryId = "eng_tenses", level = 5, relativeScale = scale,
                prompt = "Name the exact verb tense used in this Year 6 sentence!",
                englishVisual = EnglishVisual.HighlightQuoteCard(text = s, badgeLabel = "Name VERB tense"),
                inputMode = InputMode.MULTIPLE_CHOICE, correctAnswer = tense,
                choices = listOf("Past perfect", "Present perfect", "Past progressive", "Simple past"),
                explanation = exp,
                actionCue = "Name VERB tense"
            )
        }
    }

    // 22. Conjunctions & Clauses (Y2–Y5)
    private val coordConj = listOf(
        Triple("I wanted to play outside,", "it started pouring with rain.", "but" to listOf("and", "or", "so")),
        Triple("Would you prefer strawberry jam", "marmalade on toast?", "or" to listOf("but", "so", "and")),
        Triple("It was freezing cold,", "we put on woolly scarves.", "so" to listOf("but", "or", "yet")),
        Triple("The duck quacked loudly", "paddled across the lake.", "and" to listOf("but", "or", "so")),
        Triple("Sam ran very fast,", "he still missed the bus.", "but" to listOf("and", "or", "so")),
        Triple("Do you want an apple", "a banana for your snack?", "or" to listOf("but", "so", "and")),
        Triple("The sun was shining,", "we walked to the park.", "so" to listOf("but", "or", "yet")),
        Triple("Maya opened her book", "began to read quietly.", "and" to listOf("but", "or", "so")),
        Triple("The cake looked plain,", "it tasted absolutely delicious.", "but" to listOf("and", "or", "so")),
        Triple("Shall we hike up the hill", "stroll beside the canal?", "or" to listOf("but", "so", "and"))
    )
    private val ks1SubConj = listOf(
        Triple("We cheered loudly", "our team scored a goal.", "when" to listOf("if", "unless", "or")),
        Triple("We wore our wellies", "the path was flooded.", "because" to listOf("if", "or", "but")),
        Triple("You can have a sticker", "you tidy your desk.", "if" to listOf("because", "but", "or")),
        Triple("Dad was proud", "she learned to ride her bike.", "that" to listOf("if", "or", "but")),
        Triple("The frogs hid in the reeds", "a heron landed nearby.", "when" to listOf("if", "or", "but")),
        Triple("We stayed inside at break", "hailstones started falling.", "because" to listOf("if", "or", "but")),
        Triple("Take a raincoat", "the sky turns dark later.", "if" to listOf("because", "or", "but")),
        Triple("Everyone smiled", "the puppy wagged its tail.", "when" to listOf("if", "unless", "or")),
        Triple("The robin sang louder", "the sun peeked through.", "when" to listOf("if", "or", "but")),
        Triple("We brought extra blankets", "the barn was chilly.", "because" to listOf("if", "or", "but"))
    )
    private val ks2SubConj = listOf(
        Triple("We continued our coastal walk", "the wind was howling.", "although" to listOf("unless", "until", "so")),
        Triple("Wait by the zebra crossing", "the green man lights up.", "until" to listOf("although", "since", "unless")),
        Triple("The plant will droop", "you remember to water it.", "unless" to listOf("although", "while", "since")),
        Triple("She sketched the robin", "it perched on the bird table.", "while" to listOf("unless", "until", "so")),
        Triple("Wash the paintbrushes", "the paint dries hard.", "before" to listOf("although", "unless", "since")),
        Triple("We have walked to school", "our new footpath opened.", "since" to listOf("unless", "until", "although")),
        Triple("He finished the puzzle", "it had five hundred pieces.", "even though" to listOf("unless", "until", "while")),
        Triple("We waited under the shelter", "the thunder stopped.", "until" to listOf("although", "unless", "because")),
        Triple("The squirrels hide acorns", "the winter frost arrives.", "before" to listOf("although", "unless", "since")),
        Triple("We cheered our rivals", "we had lost the final.", "although" to listOf("until", "unless", "while"))
    )
    private val mainVsSubClause = listOf(
        Triple("Although it was foggy, the ferry reached the pier.", "Although it was foggy", "Subordinate clause"),
        Triple("We spotted a kingfisher before it darted away.", "We spotted a kingfisher", "Main clause"),
        Triple("Because the bridge was icy, cars drove slowly.", "cars drove slowly", "Main clause"),
        Triple("The puppy barked whenever the postman arrived.", "whenever the postman arrived", "Subordinate clause"),
        Triple("Until the kettle boils, set out the mugs.", "Until the kettle boils", "Subordinate clause"),
        Triple("The stars gleamed brightly after the clouds cleared.", "The stars gleamed brightly", "Main clause"),
        Triple("Since you finished early, you may read quietly.", "Since you finished early", "Subordinate clause"),
        Triple("Oliver packed his torch before darkness fell.", "Oliver packed his torch", "Main clause"),
        Triple("While the orchestra tuned up, the audience settled down.", "While the orchestra tuned up", "Subordinate clause"),
        Triple("The lantern glowed warmly unless the breeze blew in.", "The lantern glowed warmly", "Main clause")
    )
    private data class RelativeClauseItem(
        val sentence: String,
        val clause: String,
        val distractors: List<String>,
        val explanation: String
    )
    private val relativeClauseSentences = listOf(
        RelativeClauseItem("The girl, who won the art prize, smiled proudly.", "who won the art prize", listOf("The girl", "smiled proudly", "The girl smiled"), "Relative clauses start with who/which/that/whose to add extra detail."),
        RelativeClauseItem("The castle that overlooks Edinburgh sits on volcanic rock.", "that overlooks Edinburgh", listOf("The castle", "sits on volcanic rock", "on volcanic rock"), "'that overlooks Edinburgh' is a relative clause describing the castle."),
        RelativeClauseItem("My bicycle, which has a silver bell, is parked outside.", "which has a silver bell", listOf("My bicycle", "is parked outside", "My bicycle is parked"), "'which has a silver bell' is an embedded relative clause."),
        RelativeClauseItem("The baker, whose scones won gold, opened early.", "whose scones won gold", listOf("The baker", "opened early", "The baker opened"), "'whose scones won gold' is a relative clause introduced by 'whose'."),
        RelativeClauseItem("We crossed the bridge that spans the narrow gorge.", "that spans the narrow gorge", listOf("We crossed", "the bridge", "We crossed the bridge"), "'that spans the narrow gorge' describes the bridge."),
        RelativeClauseItem("Our coach, who played for Wales, taught us passing.", "who played for Wales", listOf("Our coach", "taught us passing", "us passing"), "'who played for Wales' adds extra information about the coach."),
        RelativeClauseItem("The lantern, which glowed amber, lit the path.", "which glowed amber", listOf("The lantern", "lit the path", "The lantern lit"), "'which glowed amber' is an embedded relative clause."),
        RelativeClauseItem("I found the book that you recommended yesterday.", "that you recommended yesterday", listOf("I found", "the book", "I found the book"), "'that you recommended yesterday' is the relative clause."),
        // Year 5 DfE Appendix 2: relative clauses with where/when & omitted relative pronouns!
        RelativeClauseItem("We visited the village where Grandad grew up.", "where Grandad grew up", listOf("We visited", "the village", "We visited the village"), "'where Grandad grew up' is a relative clause introduced by 'where'."),
        RelativeClauseItem("The book I borrowed yesterday was thrilling.", "I borrowed yesterday", listOf("The book", "was thrilling", "The book was"), "Year 5 statutory skill: an omitted relative pronoun — 'The book (that) I borrowed yesterday'!"),
        RelativeClauseItem("The folk song we rehearsed all week won first prize.", "we rehearsed all week", listOf("The folk song", "won first prize", "The folk song won"), "Omitted relative pronoun: 'The folk song (that) we rehearsed all week'!")
    )

    fun generateConjunctions(level: Int, scale: Double, rng: Random): MathQuestion = when (level) {
        1 -> {
            val (b, a, pair) = pick(coordConj, rng)
            clozeMcqQuestion("eng_conjunctions", 1, scale, "Choose the best joining word (and, but, or, so)!", b, a, pair.first, pair.second, "'${pair.first}' is a coordinating conjunction that joins two equal ideas cleanly.", "$b ${pair.first} $a", rng, actionCue = "Pick JOINING word")
        }
        2 -> {
            val (b, a, pair) = pick(ks1SubConj, rng)
            clozeMcqQuestion("eng_conjunctions", 2, scale, "Choose the best SUBORDINATING conjunction!", b, a, pair.first, pair.second, "'${pair.first}' introduces the subordinate clause.", "$b ${pair.first} $a", rng, actionCue = "Pick CONJUNCTION")
        }
        3 -> {
            val (b, a, pair) = pick(ks2SubConj, rng)
            clozeMcqQuestion("eng_conjunctions", 3, scale, "Choose the exact KS2 subordinating conjunction!", b, a, pair.first, pair.second, "'${pair.first}' links the subordinate clause to the main clause.", "$b ${pair.first} $a", rng, actionCue = "Pick CONJUNCTION")
        }
        4 -> {
            val (s, highlighted, kind) = pick(mainVsSubClause, rng)
            MathQuestion(
                id = nextId("eng_conjunctions"), categoryId = "eng_conjunctions", level = 4, relativeScale = scale,
                prompt = "Is the highlighted part a MAIN clause or a SUBORDINATE clause?",
                englishVisual = EnglishVisual.HighlightQuoteCard(text = s, highlightedSubstring = highlighted, badgeLabel = "MAIN or SUBORDINATE?"),
                inputMode = InputMode.MULTIPLE_CHOICE, correctAnswer = kind,
                choices = listOf("Main clause", "Subordinate clause", "Noun phrase", "Fronted adverbial"),
                explanation = if (kind == "Main clause") "'$highlighted' makes complete sense on its own — it's a main clause!" else "'$highlighted' starts with a subordinating conjunction and depends on the main clause.",
                actionCue = "MAIN or SUBORDINATE?"
            )
        }
        else -> {
            val item = pick(relativeClauseSentences, rng)
            MathQuestion(
                id = nextId("eng_conjunctions"), categoryId = "eng_conjunctions", level = 5, relativeScale = scale,
                prompt = "Which part of this sentence is the RELATIVE CLAUSE?",
                englishVisual = EnglishVisual.HighlightQuoteCard(text = item.sentence, badgeLabel = "Find RELATIVE clause"),
                inputMode = InputMode.MULTIPLE_CHOICE, correctAnswer = item.clause,
                choices = uniqueChoices(item.clause, item.distractors, 4, rng),
                explanation = item.explanation,
                actionCue = "Find RELATIVE clause"
            )
        }
    }

    // 23. Modal Verbs & Possibility (Y5–Y6)
    private val spotModalSentences = listOf(
        Triple("We might visit the science museum tomorrow.", "might", "'might' is a modal verb showing possibility."),
        Triple("You should pack a warm fleece for the hike.", "should", "'should' is a modal verb giving advice."),
        Triple("Every swimmer must listen to the lifeguard.", "must", "'must' is a modal verb showing necessity."),
        Triple("Our class will perform the play on Friday.", "will", "'will' is a modal verb showing certainty."),
        Triple("That tiny frog can leap two metres!", "can", "'can' is a modal verb showing ability."),
        Triple("Stormy clouds could bring heavy rain later.", "could", "'could' is a modal verb showing possibility."),
        Triple("We shall begin the assembly at nine.", "shall", "'shall' is a modal verb showing future intention."),
        Triple("Grandma would read us stories by the fire.", "would", "'would' is a modal verb.")
    )
    private val certaintyItems = listOf(
        Triple("Which modal verb shows the HIGHEST certainty?", "will", listOf("might", "could", "may")),
        Triple("Which modal verb shows it is ONLY a small possibility?", "might", listOf("must", "will", "shall")),
        Triple("Which sentence shows the speaker is 100% certain?", "The train will arrive at 10:15.", listOf("The train might arrive at 10:15.", "The train could arrive at 10:15.", "The train may arrive at 10:15.")),
        Triple("Which sentence shows the LEAST certainty?", "It might snow on the moors tonight.", listOf("It will snow on the moors tonight.", "It must be snowing right now.", "It shall snow before dawn.")),
        Triple("Which modal verb shows strong obligation or certainty?", "must", listOf("might", "could", "may")),
        Triple("Which sentence is CERTAIN to happen?", "The Sun will rise in the east tomorrow.", listOf("The Sun might rise in the east.", "The Sun could rise in the east.", "The Sun may rise in the east.")),
        Triple("Which sentence shows POSSIBILITY rather than certainty?", "A red squirrel could appear in the pines.", listOf("A red squirrel will appear at noon.", "A red squirrel must be in that pine.", "A red squirrel shall appear soon.")),
        Triple("Which modal verb is strongest for a firm promise?", "shall", listOf("might", "could", "may")),
        Triple("Which sentence shows the HIGHEST certainty?", "The library will definitely open at nine.", listOf("The library might open at nine.", "The library could open at nine.", "The library may open at nine.")),
        Triple("Which modal verb shows lower certainty than 'will'?", "may", listOf("must", "shall", "won't"))
    )
    private val obligationItems = listOf(
        Triple("Drivers", "stop when the traffic light turns red.", "must" to listOf("might", "could", "may")),
        Triple("You", "drink plenty of water after PE.", "should" to listOf("might", "would", "could")),
        Triple("Excuse me,", "I borrow your pencil sharpener?", "may" to listOf("must", "will", "shall")),
        Triple("Swimmers", "never run on the wet poolside tiles.", "must" to listOf("might", "may", "would")),
        Triple("You", "check your spelling before handing work in.", "should" to listOf("might", "may", "would")),
        Triple("Every passenger", "wear a seatbelt during the journey.", "must" to listOf("might", "could", "may")),
        Triple("You", "rest your sprained ankle for a couple of days.", "ought to" to listOf("might", "will", "shall")),
        Triple("Excuse me,", "we open the hall window slightly?", "could" to listOf("must", "shall", "ought")),
        Triple("Cyclists", "use lights after dusk by law.", "must" to listOf("might", "may", "would")),
        Triple("We", "always thank volunteers who run our sports club.", "should" to listOf("might", "may", "would"))
    )
    private val possibilityAdverbs = listOf(
        Triple("Perhaps we will spot a red squirrel today.", "Perhaps", "'Perhaps' is an adverb of possibility."),
        Triple("Surely the parcel will arrive before tea!", "Surely", "'Surely' is an adverb indicating high possibility."),
        Triple("They will definitely remember their umbrellas.", "definitely", "'definitely' is an adverb showing certainty."),
        Triple("Possibly the fox crept through the gap.", "Possibly", "'Possibly' is an adverb of possibility."),
        Triple("Maybe the ferry will sail earlier today.", "Maybe", "'Maybe' is an adverb of possibility."),
        Triple("Certainly our team trained hard for the cup.", "Certainly", "'Certainly' is an adverb showing strong certainty."),
        Triple("Probably the bakery has sold out of scones.", "Probably", "'Probably' is an adverb showing likelihood."),
        Triple("Undoubtedly the castle view is magnificent.", "Undoubtedly", "'Undoubtedly' is an adverb showing complete certainty."),
        Triple("Clearly the badger dug that burrow last night.", "Clearly", "'Clearly' is an adverb showing strong certainty."),
        Triple("Likely the coach will arrive ten minutes early.", "Likely", "'Likely' is an adverb of possibility.")
    )
    private data class ModalDeductionItem(
        val prompt: String,
        val before: String,
        val after: String,
        val answer: String,
        val distractors: List<String>,
        val explanation: String
    )
    private val modalDeductionItems = listOf(
        ModalDeductionItem("Choose the modal verb that shows something is IMPOSSIBLE:", "The library lights are all off, so it", "be open right now.", "cannot", listOf("must", "might", "should"), "'cannot' (or 'can't') expresses logical impossibility."),
        ModalDeductionItem("Choose the modal verb showing STRONG LOGICAL CERTAINTY:", "Look at the puddles everywhere — it", "have rained heavily overnight!", "must", listOf("cannot", "might not", "would not"), "'must have' expresses a strong logical deduction from evidence."),
        ModalDeductionItem("Choose the modal verb showing UNCERTAINTY:", "Nobody answered the bell, so they", "be in the back garden.", "might", listOf("must not", "cannot", "shall"), "'might' expresses a reasonable guess without full certainty."),
        ModalDeductionItem("Choose the modal verb showing IMPOSSIBILITY:", "That parcel is feather-light, so it", "contain heavy bricks.", "cannot", listOf("must", "will", "should"), "'cannot' rules out an impossible conclusion."),
        ModalDeductionItem("Choose the modal verb giving HELPFUL ADVICE:", "The wind is icy today, so you", "wear your woolly hat.", "should", listOf("cannot", "might not", "won't"), "'should' gives clear advice or recommendation."),
        ModalDeductionItem("Choose the modal verb showing STRONG CERTAINTY:", "She practised every single day, so she", "know the piece well.", "must", listOf("cannot", "might not", "could not"), "'must' shows confident deduction based on evidence."),
        ModalDeductionItem("Choose the modal verb showing PAST ABILITY:", "When Grandad was young, he", "swim across the whole bay.", "could", listOf("must", "shall", "will"), "'could' expresses ability in the past."),
        ModalDeductionItem("Choose the modal verb showing REFUSAL or CERTAINTY NOT TO:", "The rusty key is bent, so it", "turn in the lock.", "will not", listOf("must", "should", "may"), "'will not' (won't) expresses definite failure or refusal.")
    )

    fun generateModalVerbs(level: Int, scale: Double, rng: Random): MathQuestion = when (level) {
        1 -> {
            val (s, target, exp) = pick(spotModalSentences, rng)
            tapWordQuestion("eng_modal_verbs", 1, scale, "Tap the MODAL VERB in this sentence!", s, target, exp, actionCue = "Tap the MODAL VERB")
        }
        2 -> {
            val (prompt, ans, dist) = pick(certaintyItems, rng)
            MathQuestion(
                id = nextId("eng_modal_verbs"), categoryId = "eng_modal_verbs", level = 2, relativeScale = scale,
                prompt = prompt, inputMode = InputMode.MULTIPLE_CHOICE,
                correctAnswer = ans, choices = uniqueChoices(ans, dist, 4, rng),
                explanation = "'will' and 'must' show strong certainty; 'might', 'may', and 'could' show uncertainty."
            )
        }
        3 -> {
            val (b, a, pair) = pick(obligationItems, rng)
            clozeMcqQuestion("eng_modal_verbs", 3, scale, "Pick the modal verb for obligation, advice, or polite permission!", b, a, pair.first, pair.second, "'${pair.first}' expresses the exact tone needed here.", "$b ${pair.first} $a", rng, actionCue = "Pick MODAL verb")
        }
        4 -> {
            val (s, target, exp) = pick(possibilityAdverbs, rng)
            tapWordQuestion("eng_modal_verbs", 4, scale, "Tap the ADVERB OF POSSIBILITY in this sentence!", s, target, exp, actionCue = "Tap the ADVERB")
        }
        else -> {
            val item = pick(modalDeductionItems, rng)
            clozeMcqQuestion(
                "eng_modal_verbs", 5, scale,
                item.prompt, item.before, item.after,
                item.answer, item.distractors, item.explanation,
                "${item.before} ${item.answer} ${item.after}", rng,
                actionCue = "Pick MODAL verb"
            )
        }
    }

    // 24. Subject, Object & Agreement (Y4–Y6)
    private val agreementItems = listOf(
        Triple("The cheeky squirrels", "acorns under the oak.", "bury" to listOf("buries", "burying", "is burying")),
        Triple("A bright kingfisher", "above the stream.", "hovers" to listOf("hover", "hovering", "were hovering")),
        Triple("The flock of starlings", "across the evening sky.", "swoops" to listOf("swoop", "are swooping", "were swoop")),
        Triple("My cousins from Leeds", "visiting this weekend.", "are" to listOf("is", "was", "be")),
        Triple("That little hedgehog", "for slugs after dusk.", "hunts" to listOf("hunt", "hunting", "are hunting")),
        Triple("Fresh strawberries", "sweet in July.", "taste" to listOf("tastes", "tasting", "is tasting")),
        Triple("The steam train", "slowly out of York station.", "glides" to listOf("glide", "gliding", "are gliding")),
        Triple("Two playful otters", "along the riverbank.", "splash" to listOf("splashes", "splashing", "is splashing")),
        Triple("Every runner in the relay", "the baton cleanly.", "passes" to listOf("pass", "passing", "were passing")),
        Triple("Golden daffodils", "beside the churchyard wall.", "bloom" to listOf("blooms", "blooming", "is blooming"))
    )
    private val compoundSubjectItems = listOf(
        Triple("Maya and Sam", "building a bug hotel.", "are" to listOf("is", "was", "am")),
        Triple("Neither the cat nor the dog", "in the kitchen.", "was" to listOf("were", "are", "be")),
        Triple("Both the bakery and the bookshop", "at nine o'clock.", "open" to listOf("opens", "opening", "is open")),
        Triple("Either Mum or Dad", "driving us to swimming.", "is" to listOf("are", "were", "be")),
        Triple("Wind and rain", "rattling the conservatory roof.", "were" to listOf("was", "is", "be")),
        Triple("Neither Leo nor Priya", "forgotten their map.", "has" to listOf("have", "are", "were")),
        Triple("Apples and pears", "well in this orchard.", "grow" to listOf("grows", "growing", "is growing")),
        Triple("Either the blue pen or the red pen", "missing.", "is" to listOf("are", "were", "be")),
        Triple("Both the library and the museum", "free entry on Sundays.", "offer" to listOf("offers", "offering", "is offering")),
        Triple("Neither the wind nor the mist", "stopped the ferry.", "has" to listOf("have", "are", "were"))
    )
    private val spotSubject = listOf(
        Triple("The nimble frog caught a buzzing fly.", "frog", "Who did the catching? The 'frog' is the subject!"),
        Triple("A sudden gust blew the umbrella inside out.", "gust", "What did the blowing? The 'gust' is the subject!"),
        Triple("Young Ava designed a colourful poster.", "Ava", "'Ava' is the person performing the verb 'designed' — the subject!"),
        Triple("The ancient lighthouse guided the ships safely.", "lighthouse", "'lighthouse' is performing the action 'guided' — the subject!"),
        Triple("Clever Oliver solved the tricky riddle.", "Oliver", "'Oliver' performed the action 'solved' — the subject!"),
        Triple("The hungry robin pecked the breadcrumbs.", "robin", "'robin' is doing the pecking — it is the subject!"),
        Triple("A heavy parcel arrived this morning.", "parcel", "'parcel' is what arrived — it is the subject!"),
        Triple("Our cheerful choir sang three folk songs.", "choir", "'choir' performed the singing — it is the subject!"),
        Triple("The eager scout lit a warm campfire.", "scout", "'scout' performed the action 'lit' — it is the subject!"),
        Triple("A bright dragonfly skimmed the calm pond.", "dragonfly", "'dragonfly' did the skimming — it is the subject!")
    )
    private val spotObject = listOf(
        Triple("The baker iced the sponge cake.", "cake", "What received the action of 'iced'? The 'cake' is the object!"),
        Triple("Leo kicked the muddy football.", "football", "'football' received the kick — it is the object!"),
        Triple("Our class planted three oak saplings.", "saplings", "'saplings' received the action 'planted' — the object!"),
        Triple("The squirrel cracked a crunchy hazelnut.", "hazelnut", "'hazelnut' is the object of the verb 'cracked'!"),
        Triple("Maya painted a dazzling rainbow.", "rainbow", "'rainbow' received the action 'painted' — the object!"),
        Triple("The lifeguard rescued the drifting kayak.", "kayak", "'kayak' received the action 'rescued' — the object!"),
        Triple("Grandad mended the wooden gate.", "gate", "'gate' received the action 'mended' — the object!"),
        Triple("The cheerful postman delivered a parcel.", "parcel", "'parcel' is the object of the verb 'delivered'!"),
        Triple("The violinist tuned her polished violin.", "violin", "'violin' received the action 'tuned' — it is the object!"),
        Triple("Two badgers dug a deep tunnel.", "tunnel", "'tunnel' received the action 'dug' — it is the object!")
    )
    private val complexAgreement = listOf(
        Triple("The box of shiny marbles", "on the top shelf.", "is" to listOf("are", "were", "be")),
        Triple("Each of the runners", "a yellow bib.", "wears" to listOf("wear", "wearing", "are wearing")),
        Triple("The players on the winning team", "proudly.", "cheer" to listOf("cheers", "is cheering", "was cheering")),
        Triple("A basket of freshly baked scones", "on the counter.", "sits" to listOf("sit", "are sitting", "were sitting")),
        Triple("Everyone in Year 6", "forward to camp.", "looks" to listOf("look", "are looking", "were looking")),
        Triple("The pages of this ancient atlas", "very fragile.", "are" to listOf("is", "was", "be")),
        Triple("One of the library books", "a torn cover.", "has" to listOf("have", "are having", "were having")),
        Triple("The puppies in the cosy kennel", "softly.", "sleep" to listOf("sleeps", "is sleeping", "was sleeping")),
        Triple("A flock of migrating swallows", "above the reed beds.", "wheels" to listOf("wheel", "are wheeling", "were wheeling")),
        Triple("The keys to the wooden shed", "hanging by the door.", "are" to listOf("is", "was", "be"))
    )

    fun generateSubjectObject(level: Int, scale: Double, rng: Random): MathQuestion = when (level) {
        1 -> {
            val (b, a, pair) = pick(agreementItems, rng)
            clozeMcqQuestion("eng_subject_object", 1, scale, "Match the verb to its subject!", b, a, pair.first, pair.second, "Singular subjects take singular verbs; plural subjects take plural verbs.", "$b ${pair.first} $a", rng, actionCue = "Match VERB")
        }
        2 -> {
            val (b, a, pair) = pick(compoundSubjectItems, rng)
            clozeMcqQuestion("eng_subject_object", 2, scale, "Choose the verb that agrees with the subject!", b, a, pair.first, pair.second, "'A and B' is plural ('are/open'); 'Neither...nor' / 'Either...or' with singular nouns takes singular.", "$b ${pair.first} $a", rng, actionCue = "Match VERB")
        }
        3 -> {
            val (s, target, exp) = pick(spotSubject, rng)
            tapWordQuestion("eng_subject_object", 3, scale, "Tap the SUBJECT (who or what does the action)!", s, target, exp, actionCue = "Tap the SUBJECT")
        }
        4 -> {
            val (s, target, exp) = pick(spotObject, rng)
            tapWordQuestion("eng_subject_object", 4, scale, "Tap the OBJECT (who or what receives the action)!", s, target, exp, actionCue = "Tap the OBJECT")
        }
        else -> {
            val (b, a, pair) = pick(complexAgreement, rng)
            clozeMcqQuestion("eng_subject_object", 5, scale, "Watch the true head noun of the subject!", b, a, pair.first, pair.second, "Don't be tricked by extra prepositional phrases: match the main subject noun!", "$b ${pair.first} $a", rng, actionCue = "Match VERB")
        }
    }

    // 25. Active & Passive Voice (Y6 SATs)
    private val activeOrPassive = listOf(
        Triple("The cake was baked by Grandad.", "Passive", "The subject ('The cake') receives the action 'was baked'."),
        Triple("Grandad baked a lemon drizzle cake.", "Active", "The subject ('Grandad') performs the action 'baked'."),
        Triple("The medieval castle was built in 1150.", "Passive", "'was built' is passive voice — the subject receives the action."),
        Triple("Lightning struck the tall oak tree.", "Active", "The subject ('Lightning') performs the action 'struck'."),
        Triple("The missing puppy was found by a neighbour.", "Passive", "'was found by...' is passive voice."),
        Triple("Our class planted twenty beech saplings.", "Active", "The subject ('Our class') performs the action 'planted'."),
        Triple("The ancient map was discovered in an attic.", "Passive", "'was discovered' is passive voice — the map received the action."),
        Triple("A swooping owl startled the field mouse.", "Active", "The subject ('A swooping owl') performs the action 'startled'.")
    )
    private val passiveAgents = listOf(
        Triple("The broken gate was mended by the carpenter.", "carpenter", "In passive sentences, the 'by ...' phrase names the doer (agent)!"),
        Triple("All the scones were eaten by the hungry scouts.", "scouts", "'scouts' is the agent who did the eating."),
        Triple("The mural was painted by Year 6 pupils.", "pupils", "'pupils' is the agent after 'by'."),
        Triple("The treasure map was discovered by Mia.", "Mia", "'Mia' is the agent who discovered the map."),
        Triple("The stray kitten was rescued by a firefighter.", "firefighter", "'firefighter' is the agent performing the rescue."),
        Triple("The winning poem was written by Priya.", "Priya", "'Priya' is the agent after 'by'."),
        Triple("The heavy branches were cleared by volunteers.", "volunteers", "'volunteers' is the agent who cleared the branches."),
        Triple("The wooden violin was carved by a craftsperson.", "craftsperson", "'craftsperson' is the agent after 'by'.")
    )
    private val passiveVerbFill = listOf(
        Triple("The ancient vase", "discovered by archaeologists.", "was" to listOf("were", "are", "have")),
        Triple("Hundreds of lanterns", "lit for the festival.", "were" to listOf("was", "is", "has")),
        Triple("The letter has been", "to the council.", "sent" to listOf("send", "sending", "sended")),
        Triple("Fresh loaves are", "here every dawn.", "baked" to listOf("bake", "baking", "bakes")),
        Triple("The library roof", "repaired last autumn.", "was" to listOf("were", "are", "have")),
        Triple("Both bridges were", "during the gale.", "closed" to listOf("close", "closing", "closes")),
        Triple("Three silver coins were", "in the meadow.", "found" to listOf("find", "finding", "finded")),
        Triple("The championship trophy has been", "by our school.", "won" to listOf("win", "winning", "winned"))
    )
    private val activeToPassive = listOf(
        Triple("Rewrite in PASSIVE voice:\n'The chef stirred the soup.'", "The soup was stirred by the chef.", listOf("The chef was stirring the soup.", "The soup stirred the chef.", "The chef had stirred the soup.")),
        Triple("Rewrite in PASSIVE voice:\n'A heron caught the silver fish.'", "The silver fish was caught by a heron.", listOf("A heron was catching the silver fish.", "The silver fish caught a heron.", "A heron had caught the fish.")),
        Triple("Rewrite in PASSIVE voice:\n'The wind blew down the fence.'", "The fence was blown down by the wind.", listOf("The wind was blowing the fence.", "The fence blew down the wind.", "The wind blows down the fence.")),
        Triple("Rewrite in PASSIVE voice:\n'Leo designed the wooden bridge.'", "The wooden bridge was designed by Leo.", listOf("Leo was designing the wooden bridge.", "The wooden bridge designed Leo.", "Leo had designed the wooden bridge.")),
        Triple("Rewrite in PASSIVE voice:\n'The choir sang the anthem.'", "The anthem was sung by the choir.", listOf("The choir was singing the anthem.", "The anthem sang the choir.", "The choir sings the anthem.")),
        Triple("Rewrite in PASSIVE voice:\n'The gardener watered the roses.'", "The roses were watered by the gardener.", listOf("The gardener was watering the roses.", "The roses watered the gardener.", "The gardener has watered the roses.")),
        Triple("Rewrite in PASSIVE voice:\n'The pupils built a bug hotel.'", "A bug hotel was built by the pupils.", listOf("The pupils were building a bug hotel.", "A bug hotel built the pupils.", "The pupils have built a bug hotel.")),
        Triple("Rewrite in PASSIVE voice:\n'The mechanic fixed both bicycles.'", "Both bicycles were fixed by the mechanic.", listOf("The mechanic was fixing both bicycles.", "Both bicycles fixed the mechanic.", "The mechanic fixes both bicycles.")),
        Triple("Rewrite in PASSIVE voice:\n'The author signed sixty books.'", "Sixty books were signed by the author.", listOf("The author was signing sixty books.", "Sixty books signed the author.", "The author has signed sixty books.")),
        Triple("Rewrite in PASSIVE voice:\n'The lifeguard spotted the kayaker.'", "The kayaker was spotted by the lifeguard.", listOf("The lifeguard was spotting the kayaker.", "The kayaker spotted the lifeguard.", "The lifeguard spots the kayaker."))
    )
    private val passiveToActive = listOf(
        Triple("Rewrite in ACTIVE voice:\n'The goal was scored by Zara.'", "Zara scored the goal.", listOf("The goal scored Zara.", "Zara was scored by the goal.", "The goal was scoring Zara.")),
        Triple("Rewrite in ACTIVE voice:\n'The bridge was designed by Brunel.'", "Brunel designed the bridge.", listOf("The bridge designed Brunel.", "Brunel was designed by the bridge.", "The bridge had designed Brunel.")),
        Triple("Which sentence is an AGENTLESS passive (doer not named)?", "The classroom window was shattered overnight.", listOf("Sam accidentally broke the window.", "The window was broken by a stray football.", "Someone threw a ball at the window.")),
        Triple("Rewrite in ACTIVE voice:\n'The cake was iced by Mum.'", "Mum iced the cake.", listOf("The cake iced Mum.", "Mum was iced by the cake.", "The cake was icing Mum.")),
        Triple("Rewrite in ACTIVE voice:\n'The parcel was delivered by Ali.'", "Ali delivered the parcel.", listOf("The parcel delivered Ali.", "Ali was delivered by the parcel.", "The parcel was delivering Ali.")),
        Triple("Which sentence is an AGENTLESS passive (doer not named)?", "Fifty oak trees were planted along the lane.", listOf("Volunteers planted fifty oak trees.", "Fifty oak trees were planted by pupils.", "Our mayor planted the first oak tree.")),
        Triple("Rewrite in ACTIVE voice:\n'The mural was painted by Year 6.'", "Year 6 painted the mural.", listOf("The mural painted Year 6.", "Year 6 was painted by the mural.", "The mural was painting Year 6.")),
        Triple("Rewrite in ACTIVE voice:\n'The lighthouse was built by engineers.'", "Engineers built the lighthouse.", listOf("The lighthouse built engineers.", "Engineers were built by the lighthouse.", "The lighthouse was building engineers.")),
        Triple("Which sentence is an AGENTLESS passive (doer not named)?", "The ancient coins were unearthed in a Yorkshire field.", listOf("A farmer unearthed the ancient coins.", "The coins were unearthed by a detectorist.", "Archaeologists carefully cleaned the coins.")),
        Triple("Rewrite in ACTIVE voice:\n'The violin was played by Priya.'", "Priya played the violin.", listOf("The violin played Priya.", "Priya was played by the violin.", "The violin was playing Priya."))
    )

    fun generateActivePassive(level: Int, scale: Double, rng: Random): MathQuestion = when (level) {
        1 -> {
            val (s, ans, exp) = pick(activeOrPassive, rng)
            MathQuestion(
                id = nextId("eng_active_passive"), categoryId = "eng_active_passive", level = 1, relativeScale = scale,
                prompt = "Is this sentence written in the ACTIVE or PASSIVE voice?",
                englishVisual = EnglishVisual.HighlightQuoteCard(text = s, badgeLabel = "ACTIVE or PASSIVE?"),
                inputMode = InputMode.MULTIPLE_CHOICE, correctAnswer = ans,
                choices = listOf("Active", "Passive"),
                explanation = exp,
                actionCue = "ACTIVE or PASSIVE?"
            )
        }
        2 -> {
            val (s, agent, exp) = pick(passiveAgents, rng)
            tapWordQuestion("eng_active_passive", 2, scale, "Passive voice! Tap the AGENT (who actually did the action).", s, agent, exp, actionCue = "Tap the AGENT")
        }
        3 -> {
            val (b, a, pair) = pick(passiveVerbFill, rng)
            clozeMcqQuestion("eng_active_passive", 3, scale, "Complete the passive verb form!", b, a, pair.first, pair.second, "Passive voice uses a form of 'be' (was/were/been) + past participle.", "$b ${pair.first} $a", rng, actionCue = "Pick PASSIVE verb")
        }
        4 -> {
            val (prompt, ans, dist) = pick(activeToPassive, rng)
            MathQuestion(
                id = nextId("eng_active_passive"), categoryId = "eng_active_passive", level = 4, relativeScale = scale,
                prompt = prompt, inputMode = InputMode.MULTIPLE_CHOICE,
                correctAnswer = ans, choices = uniqueChoices(ans, dist, 4, rng),
                explanation = "Move the object to the front and use 'was/were + past participle (+ by agent)'."
            )
        }
        else -> {
            val (prompt, ans, dist) = pick(passiveToActive, rng)
            MathQuestion(
                id = nextId("eng_active_passive"), categoryId = "eng_active_passive", level = 5, relativeScale = scale,
                prompt = prompt, inputMode = InputMode.MULTIPLE_CHOICE,
                correctAnswer = ans, choices = uniqueChoices(ans, dist, 4, rng),
                explanation = "In active voice, the doer becomes the subject right at the start!"
            )
        }
    }
}
