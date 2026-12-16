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
        listOf("Sam", "read", "an", "exciting", "book.")
    )
    private val stmtVsQuestion = listOf(
        Triple("Where did the badger hide?", "Question", "It asks something and ends with a question mark '?'."),
        Triple("The owl perched on the fence.", "Statement", "It tells us a fact and ends with a full stop '.'."),
        Triple("Can you hear the church bells?", "Question", "It asks a question and ends with '?'."),
        Triple("Our class grew tall sunflowers.", "Statement", "It gives information and ends with a full stop.")
    )
    private val cmdVsExclaim = listOf(
        Triple("Put your coat on the peg.", "Command", "Starts with an imperative ('bossy') verb telling you to do something!"),
        Triple("What a brilliant goal that was!", "Exclamation", "UK KS1/KS2 rule: starts with 'What' or 'How' and has a verb + '!'."),
        Triple("Mix the flour and butter gently.", "Command", "Starts with the imperative verb 'Mix' — it gives an instruction."),
        Triple("How tall that ancient oak is!", "Exclamation", "Starts with 'How', includes a verb ('is'), and ends with '!'.")
    )
    private val allFourTypes = listOf(
        Triple("Please close the classroom window.", "Command", "Gives an instruction using the imperative verb 'close'."),
        Triple("Have you finished your drawing?", "Question", "Asks a question and ends with '?'."),
        Triple("What an enormous splash the frog made!", "Exclamation", "Starts with 'What', contains a verb ('made'), and ends with '!'."),
        Triple("Autumn leaves drift down the lane.", "Statement", "States a fact and ends with a full stop."),
        Triple("How sparkling the pond looks today!", "Exclamation", "Starts with 'How', has a verb ('looks'), and ends with '!'."),
        Triple("Turn left at the red postbox.", "Command", "Gives a clear direction with the bossy verb 'Turn'.")
    )
    private val transformSentences = listOf(
        Triple("Turn this STATEMENT into a QUESTION:\n'You are coming to the park.'", "Are you coming to the park?", listOf("Come to the park now.", "What a nice park it is!", "You came to the park.")),
        Triple("Turn this QUESTION into a COMMAND:\n'Will you pass the ruler?'", "Pass the ruler, please.", listOf("You passed the ruler.", "What a long ruler!", "Is that a ruler?")),
        Triple("Which is a true UK SATs EXCLAMATION sentence?", "How brightly the stars shine!", listOf("Watch out for the steps!", "The stars shine brightly.", "Do the stars shine brightly?"))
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
                englishVisual = EnglishVisual.HighlightQuoteCard(text = s, badgeLabel = "Sentence Type"),
                inputMode = InputMode.MULTIPLE_CHOICE, correctAnswer = type,
                choices = listOf("Statement", "Question", "Command", "Exclamation"),
                explanation = exp, speechText = s
            )
        }
        3 -> {
            val (s, type, exp) = pick(cmdVsExclaim, rng)
            MathQuestion(
                id = nextId("eng_sentence_types"), categoryId = "eng_sentence_types", level = 3, relativeScale = scale,
                prompt = "Is this a Command or an Exclamation?",
                englishVisual = EnglishVisual.HighlightQuoteCard(text = s, badgeLabel = "Sentence Type"),
                inputMode = InputMode.MULTIPLE_CHOICE, correctAnswer = type,
                choices = listOf("Command", "Exclamation", "Statement", "Question"),
                explanation = exp, speechText = s
            )
        }
        4 -> {
            val (s, type, exp) = pick(allFourTypes, rng)
            MathQuestion(
                id = nextId("eng_sentence_types"), categoryId = "eng_sentence_types", level = 4, relativeScale = scale,
                prompt = "Identify the sentence type!",
                englishVisual = EnglishVisual.HighlightQuoteCard(text = s, badgeLabel = "4 Sentence Types"),
                inputMode = InputMode.MULTIPLE_CHOICE, correctAnswer = type,
                choices = listOf("Statement", "Question", "Command", "Exclamation"),
                explanation = exp, speechText = s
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
        Triple("Right now, the pond", "calm and glassy.", "looks" to listOf("looked", "looking", "look"))
    )
    private val irregularPast = listOf(
        Triple("catch (past tense)", "caught", listOf("catched", "catcht", "cought")),
        Triple("buy (past tense)", "bought", listOf("buyed", "brought", "baught")),
        Triple("swim (past tense)", "swam", listOf("swimmed", "swimed", "swum")),
        Triple("teach (past tense)", "taught", listOf("teached", "tought", "teacht")),
        Triple("write (past tense)", "wrote", listOf("writed", "wroted", "written")),
        Triple("bring (past tense)", "brought", listOf("bringed", "brang", "bought"))
    )
    private val progressiveItems = listOf(
        Triple("The frogs were leaping across the lily pads.", "Past progressive", "'were + -ing' shows an ongoing action in the past."),
        Triple("Oliver is painting a watercolour castle.", "Present progressive", "'is + -ing' shows an action happening right now."),
        Triple("We are practising our choir song.", "Present progressive", "'are + -ing' is the present progressive tense."),
        Triple("Rain was tapping softly against the glass.", "Past progressive", "'was + -ing' is the past progressive tense.")
    )
    private val presentPerfect = listOf(
        Triple("She", "finished all three chapters already.", "has" to listOf("is", "was", "did")),
        Triple("We", "lived in Bristol since 2021.", "have" to listOf("are", "were", "had")),
        Triple("Have you ever", "a shooting star?", "seen" to listOf("saw", "see", "seeing")),
        Triple("Tom has", "his football boots at home.", "forgotten" to listOf("forgot", "forget", "forgetting"))
    )
    private val pastPerfectMix = listOf(
        Triple("By the time we arrived, the train had departed.", "Past perfect", "'had + past participle' shows an earlier past action."),
        Triple("Maya has visited Edinburgh twice.", "Present perfect", "'has + past participle' links past experience to the present."),
        Triple("The children were cheering loudly.", "Past progressive", "'were + -ing' is the past progressive tense."),
        Triple("Before lunch, he had already tidied his desk.", "Past perfect", "'had + tidied' is the past perfect tense.")
    )

    fun generateTenses(level: Int, scale: Double, rng: Random): MathQuestion = when (level) {
        1 -> {
            val (b, a, pair) = pick(pastPresent, rng)
            clozeMcqQuestion("eng_tenses", 1, scale, "Pick the verb in the right tense!", b, a, pair.first, pair.second, "Match the time clue ('Yesterday', 'Every morning') with the verb tense.", "$b ${pair.first} $a", rng)
        }
        2 -> {
            val (cue, ans, dist) = pick(irregularPast, rng)
            MathQuestion(
                id = nextId("eng_tenses"), categoryId = "eng_tenses", level = 2, relativeScale = scale,
                prompt = "What is the irregular past tense?",
                englishVisual = EnglishVisual.HighlightQuoteCard(text = cue, badgeLabel = "Irregular Verb"),
                inputMode = InputMode.MULTIPLE_CHOICE, correctAnswer = ans, choices = uniqueChoices(ans, dist, 4, rng),
                explanation = "This verb is irregular — its past tense is '$ans'."
            )
        }
        3 -> {
            val (s, tense, exp) = pick(progressiveItems, rng)
            MathQuestion(
                id = nextId("eng_tenses"), categoryId = "eng_tenses", level = 3, relativeScale = scale,
                prompt = "Which progressive tense is used here?",
                englishVisual = EnglishVisual.HighlightQuoteCard(text = s, badgeLabel = "Progressive Form"),
                inputMode = InputMode.MULTIPLE_CHOICE, correctAnswer = tense,
                choices = listOf("Present progressive", "Past progressive", "Simple past", "Simple present"),
                explanation = exp
            )
        }
        4 -> {
            val (b, a, pair) = pick(presentPerfect, rng)
            clozeMcqQuestion("eng_tenses", 4, scale, "Complete the PRESENT PERFECT tense (has/have + past participle)!", b, a, pair.first, pair.second, "Present perfect uses 'has/have' + past participle to connect past to now.", "$b ${pair.first} $a", rng)
        }
        else -> {
            val (s, tense, exp) = pick(pastPerfectMix, rng)
            MathQuestion(
                id = nextId("eng_tenses"), categoryId = "eng_tenses", level = 5, relativeScale = scale,
                prompt = "Name the exact verb tense used in this Year 6 sentence!",
                englishVisual = EnglishVisual.HighlightQuoteCard(text = s, badgeLabel = "SATs Tenses"),
                inputMode = InputMode.MULTIPLE_CHOICE, correctAnswer = tense,
                choices = listOf("Past perfect", "Present perfect", "Past progressive", "Simple past"),
                explanation = exp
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
        Triple("Maya opened her book", "began to read quietly.", "and" to listOf("but", "or", "so"))
    )
    private val ks1SubConj = listOf(
        Triple("We cheered loudly", "our team scored a goal.", "when" to listOf("if", "unless", "or")),
        Triple("Put on your wellies", "the grass is soaked.", "because" to listOf("if", "or", "but")),
        Triple("You can have a sticker", "you tidy your desk.", "if" to listOf("because", "but", "or")),
        Triple("Dad was proud", "she learned to ride her bike.", "that" to listOf("if", "or", "but"))
    )
    private val ks2SubConj = listOf(
        Triple("We continued our coastal walk", "the wind was howling.", "although" to listOf("unless", "until", "so")),
        Triple("Wait by the zebra crossing", "the green man lights up.", "until" to listOf("although", "since", "unless")),
        Triple("The plant will droop", "you remember to water it.", "unless" to listOf("although", "while", "since")),
        Triple("She sketched the robin", "it perched on the bird table.", "while" to listOf("unless", "until", "so"))
    )
    private val mainVsSubClause = listOf(
        Triple("Although it was foggy, the ferry reached the pier.", "Although it was foggy", "Subordinate clause"),
        Triple("We spotted a kingfisher before it darted away.", "We spotted a kingfisher", "Main clause"),
        Triple("Because the bridge was icy, cars drove slowly.", "cars drove slowly", "Main clause"),
        Triple("The puppy barked whenever the postman arrived.", "whenever the postman arrived", "Subordinate clause")
    )
    private val relativeClauseSentences = listOf(
        Triple("The girl, who won the art prize, smiled proudly.", "who won the art prize", "Relative clauses start with who/which/that/whose to add extra detail."),
        Triple("The castle that overlooks Edinburgh sits on volcanic rock.", "that overlooks Edinburgh", "'that overlooks Edinburgh' is a relative clause describing the castle."),
        Triple("My bicycle, which has a silver bell, is parked outside.", "which has a silver bell", "'which has a silver bell' is an embedded relative clause.")
    )

    fun generateConjunctions(level: Int, scale: Double, rng: Random): MathQuestion = when (level) {
        1 -> {
            val (b, a, pair) = pick(coordConj, rng)
            clozeMcqQuestion("eng_conjunctions", 1, scale, "Choose the best joining word (and, but, or, so)!", b, a, pair.first, pair.second, "'${pair.first}' is a coordinating conjunction that joins two equal ideas cleanly.", "$b ${pair.first} $a", rng)
        }
        2 -> {
            val (b, a, pair) = pick(ks1SubConj, rng)
            clozeMcqQuestion("eng_conjunctions", 2, scale, "Choose the best SUBORDINATING conjunction!", b, a, pair.first, pair.second, "'${pair.first}' introduces the subordinate clause.", "$b ${pair.first} $a", rng)
        }
        3 -> {
            val (b, a, pair) = pick(ks2SubConj, rng)
            clozeMcqQuestion("eng_conjunctions", 3, scale, "Choose the exact KS2 subordinating conjunction!", b, a, pair.first, pair.second, "'${pair.first}' links the subordinate clause to the main clause.", "$b ${pair.first} $a", rng)
        }
        4 -> {
            val (s, highlighted, kind) = pick(mainVsSubClause, rng)
            MathQuestion(
                id = nextId("eng_conjunctions"), categoryId = "eng_conjunctions", level = 4, relativeScale = scale,
                prompt = "Is the highlighted part a MAIN clause or a SUBORDINATE clause?",
                englishVisual = EnglishVisual.HighlightQuoteCard(text = s, highlightedSubstring = highlighted, badgeLabel = "Clause Check"),
                inputMode = InputMode.MULTIPLE_CHOICE, correctAnswer = kind,
                choices = listOf("Main clause", "Subordinate clause", "Noun phrase", "Fronted adverbial"),
                explanation = if (kind == "Main clause") "'$highlighted' makes complete sense on its own — it's a main clause!" else "'$highlighted' starts with a subordinating conjunction and depends on the main clause."
            )
        }
        else -> {
            val (s, clause, exp) = pick(relativeClauseSentences, rng)
            val wrongParts = listOf(s.substringBefore(clause).trim().ifEmpty { "The castle" }, s.substringAfter(clause).trim().ifEmpty { "smiled proudly" }, "parked outside")
            MathQuestion(
                id = nextId("eng_conjunctions"), categoryId = "eng_conjunctions", level = 5, relativeScale = scale,
                prompt = "Which part of this sentence is the RELATIVE CLAUSE?",
                englishVisual = EnglishVisual.HighlightQuoteCard(text = s, badgeLabel = "Relative Clause"),
                inputMode = InputMode.MULTIPLE_CHOICE, correctAnswer = clause, choices = uniqueChoices(clause, wrongParts, 4, rng),
                explanation = exp
            )
        }
    }

    // 23. Modal Verbs & Possibility (Y5–Y6)
    private val spotModalSentences = listOf(
        Triple("We might visit the science museum tomorrow.", "might", "'might' is a modal verb showing possibility."),
        Triple("You should pack a warm fleece for the hike.", "should", "'should' is a modal verb giving advice."),
        Triple("Every swimmer must listen to the lifeguard.", "must", "'must' is a modal verb showing necessity."),
        Triple("Our class will perform the play on Friday.", "will", "'will' is a modal verb showing certainty."),
        Triple("That tiny frog can leap two metres!", "can", "'can' is a modal verb showing ability.")
    )
    private val certaintyItems = listOf(
        Triple("Which modal verb shows the HIGHEST certainty?", "will", listOf("might", "could", "may")),
        Triple("Which modal verb shows it is ONLY a small possibility?", "might", listOf("must", "will", "shall")),
        Triple("Which sentence shows the speaker is 100% certain?", "The train will arrive at 10:15.", listOf("The train might arrive at 10:15.", "The train could arrive at 10:15.", "The train may arrive at 10:15."))
    )
    private val obligationItems = listOf(
        Triple("Drivers", "stop when the traffic light turns red.", "must" to listOf("might", "could", "may")),
        Triple("You", "drink plenty of water after PE.", "should" to listOf("might", "would", "could")),
        Triple("Excuse me,", "I borrow your pencil sharpener?", "may" to listOf("must", "will", "shall"))
    )
    private val possibilityAdverbs = listOf(
        Triple("Perhaps we will spot a red squirrel today.", "Perhaps", "'Perhaps' is an adverb of possibility."),
        Triple("Surely the parcel will arrive before tea!", "Surely", "'Surely' is an adverb indicating high possibility."),
        Triple("They will definitely remember their umbrellas.", "definitely", "'definitely' is an adverb showing certainty."),
        Triple("Possibly the fox crept through the gap.", "Possibly", "'Possibly' is an adverb of possibility.")
    )

    fun generateModalVerbs(level: Int, scale: Double, rng: Random): MathQuestion = when (level) {
        1 -> {
            val (s, target, exp) = pick(spotModalSentences, rng)
            tapWordQuestion("eng_modal_verbs", 1, scale, "Tap the MODAL VERB in this sentence!", s, target, exp)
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
            clozeMcqQuestion("eng_modal_verbs", 3, scale, "Pick the modal verb for obligation, advice, or polite permission!", b, a, pair.first, pair.second, "'${pair.first}' expresses the exact tone needed here.", "$b ${pair.first} $a", rng)
        }
        4 -> {
            val (s, target, exp) = pick(possibilityAdverbs, rng)
            tapWordQuestion("eng_modal_verbs", 4, scale, "Tap the ADVERB OF POSSIBILITY in this sentence!", s, target, exp)
        }
        else -> {
            clozeMcqQuestion(
                "eng_modal_verbs", 5, scale,
                "Choose the modal verb that shows something is IMPOSSIBLE:",
                "The library lights are all off, so it", "be open right now.",
                "cannot", listOf("must", "might", "should"),
                "'cannot' (or 'can't') expresses logical impossibility.",
                "The library lights are all off, so it cannot be open right now.", rng
            )
        }
    }

    // 24. Subject, Object & Agreement (Y4–Y6)
    private val agreementItems = listOf(
        Triple("The cheeky squirrels", "acorns under the oak.", "bury" to listOf("buries", "burying", "is burying")),
        Triple("A bright kingfisher", "above the stream.", "hovers" to listOf("hover", "hovering", "were hovering")),
        Triple("The flock of starlings", "across the evening sky.", "swoops" to listOf("swoop", "are swooping", "were swoop")),
        Triple("My cousins from Leeds", "visiting this weekend.", "are" to listOf("is", "was", "be"))
    )
    private val compoundSubjectItems = listOf(
        Triple("Maya and Sam", "building a bug hotel.", "are" to listOf("is", "was", "am")),
        Triple("Neither the cat nor the dog", "in the kitchen.", "was" to listOf("were", "are", "be")),
        Triple("Both the bakery and the bookshop", "at nine o'clock.", "open" to listOf("opens", "opening", "is open")),
        Triple("Either Mum or Dad", "driving us to swimming.", "is" to listOf("are", "were", "be"))
    )
    private val spotSubject = listOf(
        Triple("The nimble frog caught a buzzing fly.", "frog", "Who did the catching? The 'frog' is the subject!"),
        Triple("A sudden gust blew the umbrella inside out.", "gust", "What did the blowing? The 'gust' is the subject!"),
        Triple("Young Ava designed a colourful poster.", "Ava", "'Ava' is the person performing the verb 'designed' — the subject!"),
        Triple("The ancient lighthouse guided the ships safely.", "lighthouse", "'lighthouse' is performing the action 'guided' — the subject!")
    )
    private val spotObject = listOf(
        Triple("The baker iced the sponge cake.", "cake", "What received the action of 'iced'? The 'cake' is the object!"),
        Triple("Leo kicked the muddy football.", "football", "'football' received the kick — it is the object!"),
        Triple("Our class planted three oak saplings.", "saplings", "'saplings' received the action 'planted' — the object!"),
        Triple("The squirrel cracked a crunchy hazelnut.", "hazelnut", "'hazelnut' is the object of the verb 'cracked'!")
    )
    private val complexAgreement = listOf(
        Triple("The box of shiny marbles", "on the top shelf.", "is" to listOf("are", "were", "be")),
        Triple("Each of the runners", "a yellow bib.", "wears" to listOf("wear", "wearing", "were wear")),
        Triple("The players on the winning team", "proudly.", "cheered" to listOf("cheers", "is cheering", "was cheer"))
    )

    fun generateSubjectObject(level: Int, scale: Double, rng: Random): MathQuestion = when (level) {
        1 -> {
            val (b, a, pair) = pick(agreementItems, rng)
            clozeMcqQuestion("eng_subject_object", 1, scale, "Match the verb to its subject!", b, a, pair.first, pair.second, "Singular subjects take singular verbs; plural subjects take plural verbs.", "$b ${pair.first} $a", rng)
        }
        2 -> {
            val (b, a, pair) = pick(compoundSubjectItems, rng)
            clozeMcqQuestion("eng_subject_object", 2, scale, "Choose the verb that agrees with the subject!", b, a, pair.first, pair.second, "'A and B' is plural ('are/open'); 'Neither...nor' / 'Either...or' with singular nouns takes singular.", "$b ${pair.first} $a", rng)
        }
        3 -> {
            val (s, target, exp) = pick(spotSubject, rng)
            tapWordQuestion("eng_subject_object", 3, scale, "Tap the SUBJECT (who or what does the action)!", s, target, exp)
        }
        4 -> {
            val (s, target, exp) = pick(spotObject, rng)
            tapWordQuestion("eng_subject_object", 4, scale, "Tap the OBJECT (who or what receives the action)!", s, target, exp)
        }
        else -> {
            val (b, a, pair) = pick(complexAgreement, rng)
            clozeMcqQuestion("eng_subject_object", 5, scale, "Watch the true head noun of the subject!", b, a, pair.first, pair.second, "Don't be tricked by extra prepositional phrases: match the main subject noun!", "$b ${pair.first} $a", rng)
        }
    }

    // 25. Active & Passive Voice (Y6 SATs)
    private val activeOrPassive = listOf(
        Triple("The cake was baked by Grandad.", "Passive", "The subject ('The cake') receives the action 'was baked'."),
        Triple("Grandad baked a lemon drizzle cake.", "Active", "The subject ('Grandad') performs the action 'baked'."),
        Triple("The medieval castle was built in 1150.", "Passive", "'was built' is passive voice — the subject receives the action."),
        Triple("Lightning struck the tall oak tree.", "Active", "The subject ('Lightning') performs the action 'struck'."),
        Triple("The missing puppy was found by a neighbour.", "Passive", "'was found by...' is passive voice.")
    )
    private val passiveAgents = listOf(
        Triple("The broken gate was mended by the carpenter.", "carpenter", "In passive sentences, the 'by ...' phrase names the doer (agent)!"),
        Triple("All the scones were eaten by the hungry scouts.", "scouts", "'scouts' is the agent who did the eating."),
        Triple("The mural was painted by Year 6 pupils.", "pupils", "'pupils' is the agent after 'by'."),
        Triple("The treasure map was discovered by Mia.", "Mia", "'Mia' is the agent who discovered the map.")
    )
    private val passiveVerbFill = listOf(
        Triple("The ancient vase", "discovered by archaeologists.", "was" to listOf("were", "is being", "has")),
        Triple("Hundreds of lanterns", "lit for the festival.", "were" to listOf("was", "is", "has")),
        Triple("The letter has been", "to the council.", "sent" to listOf("send", "sending", "sended"))
    )
    private val activeToPassive = listOf(
        Triple("Rewrite in PASSIVE voice:\n'The chef stirred the soup.'", "The soup was stirred by the chef.", listOf("The chef was stirring the soup.", "The soup stirred the chef.", "The chef had stirred the soup.")),
        Triple("Rewrite in PASSIVE voice:\n'A heron caught the silver fish.'", "The silver fish was caught by a heron.", listOf("A heron was catching the silver fish.", "The silver fish caught a heron.", "A heron had caught the fish.")),
        Triple("Rewrite in PASSIVE voice:\n'The wind blew down the fence.'", "The fence was blown down by the wind.", listOf("The wind was blowing the fence.", "The fence blew down the wind.", "The wind blows down the fence."))
    )
    private val passiveToActive = listOf(
        Triple("Rewrite in ACTIVE voice:\n'The goal was scored by Zara.'", "Zara scored the goal.", listOf("The goal scored Zara.", "Zara was scored by the goal.", "The goal was scoring Zara.")),
        Triple("Rewrite in ACTIVE voice:\n'The bridge was designed by Brunel.'", "Brunel designed the bridge.", listOf("The bridge designed Brunel.", "Brunel was designed by the bridge.", "The bridge had designed Brunel.")),
        Triple("Which sentence is an AGENTLESS passive (doer not named)?", "The classroom window was shattered overnight.", listOf("Sam accidentally broke the window.", "The window was broken by a stray football.", "Someone threw a ball at the window."))
    )

    fun generateActivePassive(level: Int, scale: Double, rng: Random): MathQuestion = when (level) {
        1 -> {
            val (s, ans, exp) = pick(activeOrPassive, rng)
            MathQuestion(
                id = nextId("eng_active_passive"), categoryId = "eng_active_passive", level = 1, relativeScale = scale,
                prompt = "Is this sentence written in the ACTIVE or PASSIVE voice?",
                englishVisual = EnglishVisual.HighlightQuoteCard(text = s, badgeLabel = "Voice Check"),
                inputMode = InputMode.MULTIPLE_CHOICE, correctAnswer = ans,
                choices = listOf("Active", "Passive"),
                explanation = exp
            )
        }
        2 -> {
            val (s, agent, exp) = pick(passiveAgents, rng)
            tapWordQuestion("eng_active_passive", 2, scale, "Passive voice! Tap the AGENT (who actually did the action).", s, agent, exp)
        }
        3 -> {
            val (b, a, pair) = pick(passiveVerbFill, rng)
            clozeMcqQuestion("eng_active_passive", 3, scale, "Complete the passive verb form!", b, a, pair.first, pair.second, "Passive voice uses a form of 'be' (was/were/been) + past participle.", "$b ${pair.first} $a", rng)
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
