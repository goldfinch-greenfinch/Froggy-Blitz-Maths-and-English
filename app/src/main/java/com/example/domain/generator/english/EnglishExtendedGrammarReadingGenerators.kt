package com.example.domain.generator.english

import com.example.domain.generator.DifficultyPhasing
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
 * Extended UK Primary Grammar & Reading generators covering:
 * - Expanded Noun Phrases, Abstract/Collective Nouns, Phrase vs Clause & Prep vs Conjunction (Y2–Y6)
 * - Paragraphs (TiPToP), Cohesion, Cohesive Adverbials & Layout Devices (Y3–Y6 Appendix 2 Text column)
 * - Poetry, Fables/Myths/Traditional Tales, Playscripts & Poetic Rhyme Schemes (KS1–KS2 Reading)
 */
object EnglishExtendedGrammarReadingGenerators {

    // =========================================================================
    // NEW CATEGORY D: Noun Phrases & Clauses (Y2–Y6 DfE Appendix 2 & SATs)
    // =========================================================================

    private data class PhraseItem(
        val sentence: String,
        val answer: String,
        val distractors: List<String>,
        val explanation: String
    )

    // Ordered easy -> hard: 3-word expanded noun phrases -> 4-word expanded noun phrases
    private val expandedNounPhrasesY2 = listOf(
        PhraseItem("The sleepy spotted puppy curled up in a cosy basket.", "a cosy basket", listOf("curled up inside", "sleepy puppy curled", "up in a basket"), "'a cosy basket' expands the noun 'basket' with a determiner and adjective."),
        PhraseItem("Warm crusty bread cooled on the marble counter.", "Warm crusty bread", listOf("cooled gently on the", "crusty bread cooled", "on the marble cool"), "'Warm crusty bread' is an expanded noun phrase describing 'bread'."),
        PhraseItem("Our cheerful new neighbour baked sweet lemon scones.", "sweet lemon scones", listOf("baked sweet lemons", "new neighbour baked", "cheerful baked sweet"), "'sweet lemon scones' expands the noun 'scones'."),
        PhraseItem("Bright golden daffodils swayed along the winding path.", "Bright golden daffodils", listOf("swayed gently along path", "golden daffodils swayed", "swayed along the winding"), "'Bright golden daffodils' is an expanded noun phrase."),
        PhraseItem("The fluffy ginger kitten chased a shiny red ball.", "The fluffy ginger kitten", listOf("chased a shiny red ball", "fluffy ginger kitten chased", "kitten chased quickly down"), "An expanded noun phrase adds adjectives before the head noun ('kitten') with no verb inside!"),
        PhraseItem("A tall ancient oak shaded the quiet village green.", "A tall ancient oak", listOf("shaded the quiet green", "tall ancient oak shaded", "oak quietly shaded grass"), "'A tall ancient oak' expands the noun 'oak' with determiner + adjectives."),
        PhraseItem("The brave young explorer crossed a narrow wooden bridge.", "a narrow wooden bridge", listOf("crossed a narrow bridge", "young explorer crossed it", "explorer narrowly crossed"), "'a narrow wooden bridge' expands the noun 'bridge' using two adjectives."),
        PhraseItem("Two cheeky brown squirrels buried crunchy acorns.", "Two cheeky brown squirrels", listOf("buried crunchy autumn acorns", "cheeky brown squirrels buried", "squirrels quickly buried them"), "'Two cheeky brown squirrels' is an expanded noun phrase (no verb!)."),
        PhraseItem("An enormous silver whale surfaced beside the small boat.", "An enormous silver whale", listOf("surfaced beside the boat", "enormous silver whale surfaced", "whale surfaced very quickly"), "'An enormous silver whale' expands 'whale' with determiner + adjectives."),
        PhraseItem("Several tiny green frogs leaped onto the mossy rock.", "Several tiny green frogs", listOf("leaped onto the mossy rock", "tiny green frogs leaped on", "frogs quickly leaped away"), "'Several tiny green frogs' is an expanded noun phrase.")
    )

    // Strictly ONE abstract noun per sentence for tapping; ordered familiar feelings -> abstract concepts
    private val abstractNounTap = listOf(
        Triple("Her kindness cheered every pupil in the hall.", "kindness", "'kindness' is an abstract noun — an idea or quality, not a physical object."),
        Triple("True bravery helped the sailor steer through the storm.", "bravery", "'bravery' is an abstract noun — a quality or feeling you cannot touch!"),
        Triple("We admired his honesty when he returned the coin.", "honesty", "'honesty' is an abstract noun — you cannot hold or see it physically."),
        Triple("A good goalkeeper needs patience during every match.", "patience", "'patience' is an abstract noun — a quality you feel rather than touch."),
        Triple("The ancient owl was famous for its wisdom.", "wisdom", "'wisdom' is an abstract noun naming knowledge and good judgement."),
        Triple("Great curiosity led the scientist to a new fossil.", "curiosity", "'curiosity' is an abstract noun naming a feeling or trait.")
    )

    // Ordered familiar -> rarer collective nouns
    private val collectiveNounCloze = listOf(
        Triple("A noisy", "of starlings swooped over the pier.", "flock" to listOf("shoal", "pride", "pack")),
        Triple("A busy", "of honeybees buzzed around the hive.", "swarm" to listOf("pride", "shoal", "pack")),
        Triple("A sleepy", "of lions rested under the acacia tree.", "pride" to listOf("shoal", "swarm", "gaggle")),
        Triple("A glittering", "of silver fish darted beneath the pier.", "shoal" to listOf("flock", "pride", "herd")),
        Triple("A loud", "of geese waddled across the meadow.", "gaggle" to listOf("shoal", "pride", "swarm")),
        Triple("A playful", "of dolphins leaped beside the ferry.", "pod" to listOf("flock", "gaggle", "herd"))
    )

    // Ordered easy -> hard: concrete with/on phrases -> modifying nouns + spatial prepositions
    private val prepositionalExpansionY4 = listOf(
        PhraseItem("My woolly striped scarf with blue tassels keeps out the frost.", "My woolly striped scarf with blue tassels", listOf("woolly striped scarf with blue tassels keeps", "striped scarf with blue tassels keeps out", "My woolly striped scarf keeps out the frost"), "'with blue tassels' expands the noun phrase before the verb 'keeps'."),
        PhraseItem("The delicious apple crumble with warm custard smelled wonderful.", "The delicious apple crumble with warm custard", listOf("delicious apple crumble with warm custard smelled", "apple crumble with warm custard smelled wonderful", "The delicious apple crumble smelled wonderfully warm"), "'with warm custard' expands the noun phrase 'The delicious apple crumble'."),
        PhraseItem("The fast red train from Edinburgh arrived on platform four.", "The fast red train from Edinburgh", listOf("fast red train from Edinburgh arrived", "red train from Edinburgh arrived on four", "The fast red train arrived on platform four"), "'from Edinburgh' is a prepositional phrase expanding 'The fast red train'."),
        PhraseItem("That rusty iron key on the top shelf opens the greenhouse.", "That rusty iron key on the top shelf", listOf("rusty iron key on the top shelf opens", "iron key on the top shelf opens the door", "That rusty iron key opens the green door"), "The full expanded noun phrase includes 'on the top shelf' specifying which key."),
        PhraseItem("Two playful brown otters near the stone bridge dived underwater.", "Two playful brown otters near the stone bridge", listOf("playful brown otters near the stone bridge dived", "brown otters near the stone bridge dived under", "Two playful brown otters dived deeply underwater"), "'near the stone bridge' is the prepositional phrase expanding 'Two playful brown otters'."),
        PhraseItem("An ancient stone castle on the steep cliff overlooks the harbour.", "An ancient stone castle on the steep cliff", listOf("ancient stone castle on the steep cliff overlooks", "stone castle on the steep cliff overlooks water", "An ancient stone castle overlooks the wide harbour"), "'on the steep cliff' specifies where the castle is inside the expanded noun phrase!"),
        PhraseItem("A tiny wooden cottage beside the misty stream glowed warmly.", "A tiny wooden cottage beside the misty stream", listOf("tiny wooden cottage beside the misty stream glowed", "wooden cottage beside the misty stream glowed soft", "A tiny wooden cottage glowed warmly by the stream"), "The prepositional phrase 'beside the misty stream' expands 'A tiny wooden cottage'!"),
        PhraseItem("The spotted pond frog beneath the giant lily pad croaked loudly.", "The spotted pond frog beneath the giant lily pad", listOf("spotted pond frog beneath the giant lily pad croaked", "pond frog beneath the giant lily pad croaked aloud", "The spotted pond frog croaked loudly in the pond"), "'beneath the giant lily pad' expands 'The spotted pond frog'."),
        PhraseItem("A shiny brass telescope inside the velvet case belonged to Grandad.", "A shiny brass telescope inside the velvet case", listOf("shiny brass telescope inside the velvet case belonged", "brass telescope inside the velvet case belonged to him", "A shiny brass telescope belonged safely to Grandad"), "The full Year 4 expanded noun phrase runs up to 'velvet case' (stopping before the verb!)."),
        PhraseItem("The strict maths teacher with curly hair marked our books.", "The strict maths teacher with curly hair", listOf("strict maths teacher with curly hair marked", "maths teacher with curly hair marked our books", "The strict maths teacher marked our red books"), "Year 4 expanded noun phrase: adjectives + modifying noun ('maths') + prepositional phrase ('with curly hair')!")
    )

    // Interleaved Phrase/Clause ordered easy -> hard: clear noun/prep phrases -> tricky 'before' minimal pairs
    private val phraseVsClause = listOf(
        Triple("a giant silver compass", "Phrase", "No verb inside — it is a noun PHRASE!"),
        Triple("when the school bell rang", "Clause", "Contains a subject ('the school bell') + verb ('rang') — it is a CLAUSE!"),
        Triple("under the mossy stone bridge", "Phrase", "No subject + verb here — it is a prepositional PHRASE!"),
        Triple("because the wooden bridge shook", "Clause", "Contains a subject ('the wooden bridge') + verb ('shook') — it is a CLAUSE!"),
        Triple("with bright golden feathers", "Phrase", "No verb — it is a prepositional PHRASE!"),
        Triple("while the robins sang sweetly", "Clause", "Contains subject ('the robins') + verb ('sang') — it is a CLAUSE!"),
        Triple("in the middle of the forest", "Phrase", "No subject or verb — it is a PHRASE!"),
        Triple("although the wind howled loudly", "Clause", "Has a subject ('the wind') + verb ('howled') — it is a CLAUSE!"),
        Triple("the cheerful baker from York", "Phrase", "No verb — it is an expanded noun PHRASE!"),
        Triple("until the golden sun rose", "Clause", "Has subject ('the golden sun') + verb ('rose') — it is a CLAUSE!"),
        Triple("before the chilly winter morning", "Phrase", "No verb inside — 'before' + noun phrase makes a PHRASE!"),
        Triple("before the morning train departed", "Clause", "Has a subject ('the morning train') + verb ('departed') — it is a CLAUSE!")
    )

    // Interleaved Preposition/Subordinating conjunction ordered clear before/after -> until/since/as
    private val prepOrConjunction = listOf(
        Triple("Wash your muddy hands before dinner.", "before", "Preposition"),
        Triple("Wash your muddy hands before you eat dinner.", "before", "Subordinating conjunction"),
        Triple("We played rounders after lunch.", "after", "Preposition"),
        Triple("We played rounders after the rain stopped.", "after", "Subordinating conjunction"),
        Triple("Everyone hurried indoors before the thunderstorm.", "before", "Preposition"),
        Triple("Everyone hurried indoors before the thunderstorm began.", "before", "Subordinating conjunction"),
        Triple("The owl stayed awake until midnight.", "until", "Preposition"),
        Triple("The owl stayed awake until the sun came up.", "until", "Subordinating conjunction"),
        Triple("Maya has lived in Bristol since 2021.", "since", "Preposition"),
        Triple("Maya has smiled since she won the medal.", "since", "Subordinating conjunction"),
        Triple("Leo dressed up as a Roman soldier.", "as", "Preposition"),
        Triple("Leo cheered as the team scored a goal.", "as", "Subordinating conjunction")
    )

    fun generateNounPhrases(level: Int, scale: Double, rng: Random): MathQuestion = when (level) {
        1 -> {
            val picked = pickPhased(expandedNounPhrasesY2, scale, rng)
            val item = picked.value
            MathQuestion(
                id = nextId("eng_noun_phrases"), categoryId = "eng_noun_phrases", level = 1, relativeScale = picked.scale,
                prompt = "Which part of this sentence is an EXPANDED NOUN PHRASE?",
                englishVisual = EnglishVisual.HighlightQuoteCard(text = item.sentence, badgeLabel = "Find NOUN PHRASE"),
                inputMode = InputMode.MULTIPLE_CHOICE,
                correctAnswer = item.answer,
                choices = uniqueChoices(item.answer, item.distractors, 4, rng),
                explanation = item.explanation,
                actionCue = "Find NOUN PHRASE"
            )
        }
        2 -> {
            // Tier 0 (low/mid): concrete collective nouns; Tier 1 (mid/high): abstract nouns in context
            if (DifficultyPhasing.pickTier2(scale, rng) == 0) {
                val picked = pickPhased(collectiveNounCloze, scale, rng, minWindowSize = 4)
                val (b, a, pair) = picked.value
                val itemScale = (0.14 + picked.scale * 0.44).coerceIn(0.14, 0.58)
                clozeMcqQuestion(
                    "eng_noun_phrases", 2, itemScale,
                    "Choose the right COLLECTIVE NOUN for this group!",
                    b, a, pair.first, pair.second,
                    "'${pair.first}' is the collective noun naming this group of animals.",
                    "$b ${pair.first} $a", rng, actionCue = "Pick COLLECTIVE noun"
                )
            } else {
                val picked = pickPhased(abstractNounTap, scale, rng, minWindowSize = 4)
                val (s, target, exp) = picked.value
                val itemScale = (0.48 + picked.scale * 0.48).coerceIn(0.48, 0.96)
                tapWordQuestion(
                    "eng_noun_phrases", 2, itemScale,
                    "Tap the ABSTRACT NOUN (an idea, quality, or feeling)!",
                    s, target, exp, actionCue = "Tap ABSTRACT noun"
                )
            }
        }
        3 -> {
            val picked = pickPhased(prepositionalExpansionY4, scale, rng)
            val item = picked.value
            MathQuestion(
                id = nextId("eng_noun_phrases"), categoryId = "eng_noun_phrases", level = 3, relativeScale = picked.scale,
                prompt = "Find the FULL expanded noun phrase (including its prepositional phrase)!",
                englishVisual = EnglishVisual.HighlightQuoteCard(text = item.sentence, badgeLabel = "Full NOUN PHRASE"),
                inputMode = InputMode.MULTIPLE_CHOICE,
                correctAnswer = item.answer,
                choices = uniqueChoices(item.answer, item.distractors, 4, rng),
                explanation = item.explanation,
                actionCue = "Full NOUN PHRASE"
            )
        }
        4 -> {
            val picked = pickPhased(phraseVsClause, scale, rng)
            val (text, kind, exp) = picked.value
            MathQuestion(
                id = nextId("eng_noun_phrases"), categoryId = "eng_noun_phrases", level = 4, relativeScale = picked.scale,
                prompt = "Is this group of words a PHRASE or a CLAUSE?",
                englishVisual = EnglishVisual.HighlightQuoteCard(text = text, badgeLabel = "PHRASE or CLAUSE?"),
                inputMode = InputMode.MULTIPLE_CHOICE,
                correctAnswer = kind,
                choices = listOf("Phrase", "Clause"),
                explanation = exp,
                actionCue = "PHRASE or CLAUSE?"
            )
        }
        else -> {
            val picked = pickPhased(prepOrConjunction, scale, rng)
            val (s, word, kind) = picked.value
            MathQuestion(
                id = nextId("eng_noun_phrases"), categoryId = "eng_noun_phrases", level = 5, relativeScale = picked.scale,
                prompt = "Is the highlighted word a preposition or a subordinating conjunction?",
                englishVisual = EnglishVisual.HighlightQuoteCard(text = s, highlightedSubstring = word, badgeLabel = "PREP or CONJUNCTION?"),
                inputMode = InputMode.MULTIPLE_CHOICE,
                correctAnswer = kind,
                choices = listOf("Preposition", "Subordinating conjunction"),
                explanation = if (kind == "Preposition") {
                    "Here, '$word' introduces a noun phrase (no verb follows it), so it is a Preposition!"
                } else {
                    "Here, '$word' introduces a clause with a subject and verb, so it is a Subordinating conjunction!"
                },
                actionCue = "PREP or CONJUNCTION?"
            )
        }
    }

    // =========================================================================
    // NEW CATEGORY E: Paragraphs, Cohesion & Flow (Y3–Y6 Appendix 2 Text Column)
    // =========================================================================

    // Ordered easy -> hard: obvious Time/Speaker/Place shifts -> Topic shifts & TiPToP rule recall
    private val paragraphStartReasons = listOf(
        Triple("Paragraph 1 describes morning breakfast.\nParagraph 2 begins: 'Three hours later, the boat left the harbour.'", "Change of TIME", listOf("Change of SPEAKER", "Spelling rule", "Adding a list")),
        Triple("Maya said, \"Let's follow the map!\"\nNext line: \"Wait for me!\" shouted Leo.", "New SPEAKER", listOf("Change of PLACE", "Change of season", "New chapter title")),
        Triple("Paragraph 1 tells about Saturday morning.\nParagraph 2 begins: 'The very next morning, snow covered the lane.'", "Change of TIME", listOf("New SPEAKER", "Adding a diagram", "Using a colon")),
        Triple("\"Have you seen my compass?\" asked Priya.\nNext line: \"It's beside your rucksack,\" replied Sam.", "New SPEAKER", listOf("Change of TOPIC", "Change of TIME", "Change of PLACE")),
        Triple("Paragraph 1 is set inside a noisy classroom.\nParagraph 2 begins: 'Meanwhile, out on the misty moor...'", "Change of PLACE", listOf("Change of SPEAKER", "New exclamation", "Rhyming words")),
        Triple("Paragraph 1 describes the castle courtyard.\nParagraph 2 begins: 'High up in the dark north tower...'", "Change of PLACE", listOf("New SPEAKER", "Listing items", "Punctuation swap")),
        Triple("Paragraph 1 describes life in Roman London.\nParagraph 2 moves to: 'Across the sea in ancient Rome...'", "Change of PLACE", listOf("New SPEAKER", "Change of TIME", "Short sentence")),
        Triple("Paragraph 1 explains what hedgehogs eat.\nParagraph 2 has the subheading: 'Winter Hibernation'.", "Change of TOPIC", listOf("Change of SPEAKER", "Change of tense", "Direct speech")),
        Triple("Paragraph 1 explains how Viking ships were built.\nParagraph 2 begins: 'Viking food and farming were very different.'", "Change of TOPIC", listOf("New SPEAKER", "Change of weather", "Adding dialogue")),
        Triple("In the TiPToP paragraph rule, what do the four letters stand for?", "Time, Place, Topic, Person", listOf("Title, Page, Tone, Print", "Tense, Plural, Text, Poem", "Talk, Pause, Think, Plan"))
    )

    // Ordered easy -> hard: direct pronoun -> synonym noun phrase -> ambiguous pronoun traps
    private val cohesionPronounAvoidRepeat = listOf(
        Triple("Improve cohesion without repeating 'the fox':\n'The fox crept past the barn. The fox sniffed the frosty air.'", "The fox crept past the barn. It sniffed the frosty air.", listOf("The fox crept past the barn. The fox fox sniffed air.", "It crept past the wooden barn. It sniffed the cold air.", "The fox crept past the barn. They sniffed the frosty air.")),
        Triple("Improve cohesion without repeating 'Grandad':\n'Grandad planted runner beans. Grandad watered the shoots every dusk.'", "Grandad planted runner beans. He watered the shoots every dusk.", listOf("Grandad planted runner beans. She watered the shoots every dusk.", "He planted the runner beans. They watered the shoots every dusk.", "Grandad planted runner beans. Grandad's Grandad watered the shoots.")),
        Triple("Improve cohesion without repeating 'the red bus':\n'We boarded the red bus. The red bus rumbled across Westminster Bridge.'", "We boarded the red bus. It rumbled across Westminster Bridge.", listOf("We boarded the red bus. He rumbled across Westminster Bridge.", "We boarded it quickly. They rumbled across Westminster Bridge.", "We boarded the red bus. The red bus was a red bus every day.")),
        Triple("Improve cohesion without repeating 'the scouts':\n'The scouts pitched their tents. Soon the scouts lit the camp stove.'", "The scouts pitched their tents. Soon they lit the camp stove.", listOf("The scouts pitched the scouts' tents and the scouts lit the stove.", "The scouts pitched their tents. Soon he lit the bright camp stove.", "They pitched their tents neatly. Soon it lit the warm camp stove.")),
        Triple("Improve cohesion without repeating 'Maya':\n'Maya opened the parcel. Maya gasped when Maya saw the telescope.'", "Maya opened the parcel. She gasped when she saw the telescope.", listOf("She opened the brown parcel. She gasped when she saw the thing.", "Maya opened Maya's own parcel and Maya gasped loudly at the gift.", "Maya opened the parcel. They gasped when they saw the telescope.")),
        Triple("Improve cohesion without repeating 'the ancient castle':\n'We toured the ancient castle. The ancient castle stood on volcanic rock.'", "We toured the ancient castle. The historic fortress stood on volcanic rock.", listOf("We toured the ancient castle. The ancient castle was a castle on rock.", "We toured the ancient castle. He stood silently on the dark volcanic rock.", "We toured the ancient castle. They stood proudly on the steep volcanic rock.")),
        Triple("Improve cohesion without repeating 'the oak tree':\n'Lightning struck the oak tree. The oak tree lost a heavy branch.'", "Lightning struck the oak tree. The towering giant lost a heavy branch.", listOf("Lightning struck the old oak tree. She lost a very heavy green branch.", "Lightning struck the oak tree. The oak tree's own oak tree branch fell.", "Lightning struck the oak tree. They lost a heavy branch during the gale.")),
        Triple("Which sentence avoids repeating 'the pupils' smoothly?", "The pupils rehearsed their lines all week. By Friday, the young actors were ready.", listOf("The pupils rehearsed the pupils' lines all week. The pupils were finally ready.", "The pupils rehearsed their lines all week. By Friday, it was completely ready.", "They rehearsed their lines all week long. By Friday, he was finally ready.")),
        Triple("Which sentence avoids AMBIGUOUS pronouns cleanly?", "Sam handed Leo the map, and Leo folded it neatly.", listOf("Sam handed Leo the paper map, and he folded it neatly.", "He handed him the map, and he folded it very neatly.", "Sam handed Leo the map, and they folded himself neatly.")),
        Triple("Which sentence avoids AMBIGUOUS pronouns cleanly?", "Maya waved to Priya as Priya stepped off the train.", listOf("Maya waved to Priya as she stepped off the express train.", "She waved warmly to her as she stepped off the blue train.", "Maya waved to Priya as they stepped off the busy train."))
    )

    // Ordered easy -> hard: basic time order -> spatial/simultaneous -> formal KS2 adverbials
    private val timeSequenceLinks = listOf(
        Triple("We arrived at the campsite.", ", we pitched the tent before dusk.", "Firstly" to listOf("However", "Otherwise", "Despite")),
        Triple("Mix the flour and butter in a bowl.", ", stir in the milk gently.", "Next" to listOf("However", "Although", "Despite")),
        Triple("The baker shaped the dough into rolls.", ", she slid the tray into the hot oven.", "After that" to listOf("However", "In contrast", "On the other hand")),
        Triple("A silver heron stood motionless by the reeds.", ", two ducklings paddled under the willow.", "Nearby" to listOf("Consequently", "Therefore", "Firstly")),
        Triple("We climbed the spiral steps to the battlements.", ", we spotted the distant ferry.", "At the top" to listOf("Furthermore", "Nevertheless", "Consequently")),
        Triple("The lantern flickered in the corridor.", ", heavy footsteps echoed up the stairs.", "Just then" to listOf("In conclusion", "Furthermore", "Similarly")),
        Triple("Oliver chopped the apples.", ", his sister rolled out the pastry.", "Meanwhile" to listOf("Therefore", "Nevertheless", "Because")),
        Triple("Check the weather forecast before hiking.", ", pack waterproofs and a map.", "Before setting off" to listOf("In contrast", "However", "Despite this")),
        Triple("The storm clouds rolled away.", ", a double rainbow arched across the sky.", "Shortly afterwards" to listOf("On the other hand", "In contrast", "Although")),
        Triple("The tadpole grows back legs first.", ", its front legs appear and its tail shrinks.", "Subsequently" to listOf("However", "Despite", "Unless"))
    )

    // Ordered easy -> hard: familiar contrast/cause -> intermediate -> formal Year 6 cohesive devices
    private val contrastCauseLinks = listOf(
        Triple("Solar power is clean and renewable.", ", panels generate less electricity on dark winter days.", "However" to listOf("Firstly", "Meanwhile", "For example")),
        Triple("Earthworms loosen tightly packed soil.", ", rainwater reaches plant roots far more easily.", "As a result" to listOf("However", "In contrast", "Nevertheless")),
        Triple("Some pupils enjoy quiet solo reading.", ", others prefer performing scripts aloud.", "On the other hand" to listOf("Therefore", "Consequently", "Firstly")),
        Triple("Cycling reduces traffic outside school.", ", it gives pupils healthy daily exercise.", "Furthermore" to listOf("However", "In contrast", "Otherwise")),
        Triple("Red squirrels thrive in pinewoods.", ", grey squirrels adapt easily to city parks.", "In contrast" to listOf("Therefore", "As a result", "Firstly")),
        Triple("Remember to tighten the tent pegs properly.", ", strong night winds could loosen the canvas.", "Otherwise" to listOf("Furthermore", "Similarly", "Meanwhile")),
        Triple("The ferry crossing was very rough.", ", several passengers decided to stay indoors.", "Consequently" to listOf("Meanwhile", "Similarly", "Firstly")),
        Triple("Heavy snow blocked the railway line.", ", the morning express train was cancelled.", "As a consequence" to listOf("On the other hand", "In contrast", "Similarly")),
        Triple("Plastic bottles take centuries to break down.", ", reusable metal bottles can be refilled for years.", "By contrast" to listOf("Therefore", "Consequently", "Firstly")),
        Triple("The trail was steep and muddy.", ", every hiker reached the summit with a smile.", "Nevertheless" to listOf("Therefore", "Consequently", "For instance"))
    )

    // Ordered easy -> hard: basic layout devices -> Year 6 rhetorical/elliptical cohesion
    private val layoutAndCohesionL5 = listOf(
        Triple("Which feature gives a bold 1-line summary of the main topic at the very top of a report?", "Main heading (title)", listOf("Page footnote", "Bracketed parenthesis", "Short reporting clause")),
        Triple("You are listing 6 pieces of kit needed for a residential trip. Which layout device makes scanning fastest?", "A bullet-point list", listOf("A newspaper headline", "A long run-on sentence", "Inverted speech marks")),
        Triple("A 2-page report covers Roman Roads, Roman Baths, and Roman Food. What helps readers jump straight to 'Roman Food'?", "Clear subheadings", listOf("Exclamation marks", "Rhyming couplets", "Silent letters")),
        Triple("You want to compare the height, length, and weight of five UK bridges clearly. Which layout device works BEST?", "A neat comparison table", listOf("One long unbroken paragraph", "Two floating speech bubbles", "A rhyming poetic stanza")),
        Triple("Why do information texts include a labelled DIAGRAM beside a paragraph?", "To clarify how parts fit together visually", listOf("To replace every single punctuation mark", "To show characters talking in direct speech", "To build a mysterious chapter cliffhanger")),
        Triple("Why do newspapers arrange articles into narrow COLUMNS?", "So readers' eyes scan short lines quickly", listOf("To hide frequent spelling mistakes neatly", "Because paragraphs are banned in articles", "To force every headline sentence to rhyme")),
        Triple("Which cohesive link BEST introduces a final summary paragraph in a Year 6 balanced argument?", "In conclusion, both viewpoints highlight...", listOf("Meanwhile, far down the muddy lane...", "Once upon a sunny time long ago...", "Suddenly, a speckled green frog leaped...")),
        Triple("Which text uses deliberate REPETITION for dramatic Year 6 cohesion?", "We searched the attic. We searched the cellar. We searched every corner of the lane.", listOf("We searched the attic and the attic was a very dusty attic with old boxes.", "Attic, cellar, lane, garden, kitchen, porch, pantry, and hall were searched.", "We searched the attic, cellar, lane, and garden — where could it possibly be?")),
        Triple("Which pair of sentences uses cohesive ELLIPSIS (omitting repeated words smoothly)?", "Sam ordered tomato soup; Mia, vegetable.", listOf("Sam ordered tomato soup; Mia ordered soup soup.", "Sam ordered soup nicely. Mia ordered soup too.", "Sam tomato soup order; Mia vegetable soup order.")),
        Triple("Which opening BEST links Paragraph 2 back to Paragraph 1 about melting glaciers?", "Beyond rising sea levels, this rapid melt also affects Arctic wildlife.", listOf("Green frogs normally spend their summer days resting beside garden ponds.", "My favourite colour for painting bright pictures is definitely emerald green.", "Once upon a stormy midnight dreary, a traveller knocked loudly at the door."))
    )

    fun generateCohesionParagraphs(level: Int, scale: Double, rng: Random): MathQuestion = when (level) {
        1 -> {
            val picked = pickPhased(paragraphStartReasons, scale, rng)
            val (itemText, ans, dist) = picked.value
            MathQuestion(
                id = nextId("eng_cohesion_paragraphs"), categoryId = "eng_cohesion_paragraphs", level = 1, relativeScale = picked.scale,
                prompt = "Apply the paragraph rule (TiPToP)",
                englishVisual = EnglishVisual.HighlightQuoteCard(text = itemText, badgeLabel = "New PARAGRAPH rule"),
                inputMode = InputMode.MULTIPLE_CHOICE,
                correctAnswer = ans, choices = uniqueChoices(ans, dist, 4, rng),
                explanation = "Remember TiPToP: start a new paragraph for a new Time, Place, Topic, or Person (speaker)!",
                actionCue = "New PARAGRAPH rule"
            )
        }
        2 -> {
            val picked = pickPhased(cohesionPronounAvoidRepeat, scale, rng)
            val (itemPrompt, ans, dist) = picked.value
            MathQuestion(
                id = nextId("eng_cohesion_paragraphs"), categoryId = "eng_cohesion_paragraphs", level = 2, relativeScale = picked.scale,
                prompt = "Improve cohesion with clear pronouns and noun phrases",
                focusText = itemPrompt,
                inputMode = InputMode.MULTIPLE_CHOICE,
                correctAnswer = ans, choices = uniqueChoices(ans, dist, 4, rng),
                explanation = "Choosing clear pronouns or alternative noun phrases avoids clunky repetition while keeping meaning crystal clear!",
                actionCue = "Improve COHESION"
            )
        }
        3 -> {
            val picked = pickPhased(timeSequenceLinks, scale, rng)
            val (b, a, pair) = picked.value
            clozeMcqQuestion(
                "eng_cohesion_paragraphs", 3, picked.scale,
                "Choose the cohesive adverbial of time, place, or sequence!",
                b, a, pair.first, pair.second,
                "'${pair.first}' links the two sentences smoothly in time or place.",
                "$b ${pair.first}$a", rng, actionCue = "Pick COHESIVE link"
            )
        }
        4 -> {
            val picked = pickPhased(contrastCauseLinks, scale, rng)
            val (b, a, pair) = picked.value
            clozeMcqQuestion(
                "eng_cohesion_paragraphs", 4, picked.scale,
                "Choose the Year 6 cohesive device for contrast, addition, or cause!",
                b, a, pair.first, pair.second,
                "'${pair.first}' connects the ideas logically across sentences or paragraphs.",
                "$b ${pair.first}$a", rng, actionCue = "Pick COHESIVE link"
            )
        }
        else -> {
            val picked = pickPhased(layoutAndCohesionL5, scale, rng)
            val (itemPrompt, ans, dist) = picked.value
            MathQuestion(
                id = nextId("eng_cohesion_paragraphs"), categoryId = "eng_cohesion_paragraphs", level = 5, relativeScale = picked.scale,
                prompt = "Choose the best layout or cohesive device",
                focusText = itemPrompt,
                inputMode = InputMode.MULTIPLE_CHOICE,
                correctAnswer = ans, choices = uniqueChoices(ans, dist, 4, rng),
                explanation = "Layout devices (headings, subheadings, tables, columns, bullets) and cohesive links help readers navigate texts effortlessly!",
                actionCue = "Choose LAYOUT device"
            )
        }
    }

    // =========================================================================
    // NEW CATEGORY F: Poetry, Tales & Playscripts (KS1–KS2 Reading & Literature)
    // =========================================================================

    private data class LitQ(
        val title: String,
        val genre: String,
        val passage: String,
        val prompt: String,
        val answer: String,
        val distractors: List<String>,
        val explanation: String
    )

    // Ordered easy -> hard: simple CVC/single-syllable rhymes -> spelling-contrast/2-syllable rhymes
    private val poetryRhymeL1 = listOf(
        LitQ("Pond Song", "Poem", "A speckled frog sat on a log,\nAnd watched the mist roll through the ____.", "Which word completes the rhyme?", "fog", listOf("pond", "tree", "rain"), "'log' and 'fog' share the same '-og' rhyming sound!"),
        LitQ("Summer Blossom", "Poem", "Buzzing softly round the tree,\nFlew a golden honey____.", "Which word completes the rhyme?", "bee", listOf("fly", "hive", "bug"), "'tree' and 'bee' rhyme with the long 'ee' sound!"),
        LitQ("Seaside Day", "Poem", "We built a castle on the sand,\nWith tiny seashells in our ____.", "Which word completes the rhyme?", "hand", listOf("bucket", "boat", "sea"), "'sand' and 'hand' rhyme cleanly!"),
        LitQ("Autumn Wind", "Poem", "Golden leaves begin to fall,\nDancing past the garden ____.", "Which word completes the rhyme?", "wall", listOf("gate", "shed", "pond"), "'fall' and 'wall' share the '-all' rhyme!"),
        LitQ("Morning Train", "Poem", "Clickety-clack along the track,\nThe cheerful steam train hurries ____.", "Which word completes the rhyme?", "back", listOf("fast", "home", "down"), "'track' and 'back' share the '-ack' rhyme!"),
        LitQ("Winter Sky", "Poem", "Up above the rooftops high,\nSilver snowflakes drift and ____.", "Which word completes the rhyming line?", "fly", listOf("fall", "cold", "glow"), "'high' and 'fly' share the same long /igh/ rhyming sound!"),
        LitQ("Bedtime Moon", "Poem", "High above the silver moon,\nOwls are humming a quiet ____.", "Which word completes the rhyme?", "tune", listOf("song", "note", "call"), "'moon' and 'tune' rhyme with the /oon/ sound!"),
        LitQ("Garden Robin", "Poem", "In a coat of feathers bright,\nRobin sings at morning ____.", "Which word completes the rhyme?", "light", listOf("time", "song", "sun"), "'bright' and 'light' rhyme with '-ight'!"),
        LitQ("Baking Day", "Poem", "Flour and sugar in a bowl,\nWe bake a warm and crusty ____.", "Which word completes the rhyme?", "roll", listOf("cake", "bun", "pie"), "'bowl' and 'roll' share the /ohl/ rhyming sound!"),
        LitQ("Rainy Boots", "Poem", "Splash and jump in puddles deep,\nWhile sleepy worms are fast ____.", "Which word completes the rhyme?", "asleep", listOf("awake", "hidden", "underground"), "'deep' and 'asleep' rhyme with '-eep'!")
    )

    // Ordered easy -> hard: classic Aesop morals -> genre conventions (fairy story, myth, legend, rule of three)
    private val fablesMythsL2 = listOf(
        LitQ("The Tortoise and the Hare", "Fable", "The speedy hare boasted and stopped for a nap halfway through the race. Meanwhile, the steady tortoise kept plodding onward without stopping and crossed the finish line first.", "What is the MORAL (lesson) of this fable?", "Slow and steady wins the race", listOf("Always take a nap during a race", "Fast runners can never lose races", "Tortoises should always fly bright kites"), "A fable teaches a clear moral lesson: steady effort beats boasting!"),
        LitQ("The Lion and the Mouse", "Fable", "A mighty lion spared a tiny mouse's life. Days later, when the lion was trapped in a hunter's net, the little mouse chewed through the ropes and set him free.", "What is the MORAL of this fable?", "Even small friends can be a big help", listOf("Never walk alone in a deep forest", "Lions are always afraid of old ropes", "Mice are much bigger than fierce lions"), "This classic Aesop fable shows kindness is never wasted, no matter how small someone is!"),
        LitQ("The Boy Who Cried Wolf", "Fable", "Twice, the shepherd boy tricked the villagers by shouting 'Wolf!' for a laugh. When a real wolf finally arrived, nobody believed his cries for help.", "What lesson does this fable teach?", "If you tell lies, people stop trusting you", listOf("Wolves love visiting loud, noisy hill villages", "Always shout as loudly as possible on steep hills", "Sheep prefer playing outside during rainy weather"), "The moral warns that telling false alarms destroys people's trust."),
        LitQ("The Ant and the Grasshopper", "Fable", "All summer, the ant stored grain for winter while the grasshopper sang and danced. When icy snow arrived, only the ant had plenty to eat.", "What is the MORAL of this fable?", "Plan ahead and prepare for harder times", listOf("Never listen to cheerful music during summer", "Cold winter weather never brings any snow", "Hard-working ants strongly dislike dancing songs"), "This fable teaches the value of preparing ahead."),
        LitQ("The Crow and the Pitcher", "Fable", "A thirsty crow could not reach the water at the bottom of a tall jug. Cleverly, it dropped pebbles in one by one until the water rose high enough to drink.", "What is the MORAL of this fable?", "Clever thinking solves tricky problems", listOf("Smooth pebbles always taste very delicious", "Thirsty crows are never able to fly away", "Fresh water vanishes inside heavy stone jugs"), "The crow solved the problem step by step using ingenuity!"),
        LitQ("The Fox and the Grapes", "Fable", "A fox leaped ten times to reach ripe grapes hanging high on a vine. Unable to reach them, he walked away muttering, 'Those grapes were probably sour anyway!'", "What does this fable teach us?", "People sometimes pretend they never wanted what they couldn't get", listOf("Every purple grape growing on a high vine is actually sour", "Wild foxes are expert tree climbers when grapes look ripe enough", "Tall garden vines only ever produce fruit during cold winter months"), "This is where the expression 'sour grapes' comes from!"),
        LitQ("Traditional Tales", "Fairy Story", "Once upon a time, a kind woodcutter's daughter met three talking bears in an enchanted forest and lived happily ever after.", "Which feature is a classic sign of a FAIRY STORY?", "Opening with 'Once upon a time' and magic/rule of three", listOf("Including a detailed glossary and alphabetical index at the back", "Presenting a numbered step-by-step recipe for making hot soup", "Placing actors' stage directions inside square brackets at the start"), "Traditional fairy stories often use 'Once upon a time', talking animals, magic, and the rule of three!"),
        LitQ("Greek Myths", "Myth", "Long ago, brave Theseus entered a twisting stone labyrinth beneath Crete to defeat the Minotaur, using a spool of golden thread to find his way back.", "What makes a MYTH different from an everyday diary?", "It tells ancient stories of heroes, gods, or magical monsters", listOf("It lists accurate morning and evening train departure times", "It explains clearly how to measure and bake homemade bread", "It organises science facts using bullet points and bar graphs"), "Myths are traditional ancient tales involving gods, heroes, quests, and mythical creatures!"),
        LitQ("British Legends", "Legend", "According to old tales, Robin Hood lived in Sherwood Forest with his band of outlaws, using clever disguises to outwit the greedy Sheriff of Nottingham.", "What is a LEGEND?", "A traditional story linked to a real place or historical figure", listOf("A labelled scientific diagram showing parts of tall forest trees", "A practical weekly shopping list arranged neatly by food aisle", "A daily weather forecast predicting wind speed and heavy rainfall"), "Legends (like King Arthur or Robin Hood) are traditional stories loosely rooted in real places or history."),
        LitQ("Story Openings", "Traditional Tale", "In many traditional tales around the world, events happen in groups of three — three wishes, three billy goats, or three little pigs.", "Why do storytellers use the 'rule of three'?", "It builds rhythm, suspense, and makes the story memorable", listOf("Because counting higher than three was banned in old books", "To shorten every traditional story down to just three words", "To replace full stops and capital letters inside paragraphs"), "The rule of three creates a satisfying pattern for listeners and readers!")
    )

    // Ordered easy -> hard: concrete visual/pattern forms -> structural terminology & abstract forms
    private val poetryFormsL3 = listOf(
        LitQ("FROG", "Poetry Form", "Fast jumper on the grass,\nResting on a lily pad,\nOpen eyes watching bugs,\nGreen and gleaming in the sun.", "Which poem spells a topic word downwards using the first letter of each line?", "Acrostic poem", listOf("Limerick", "Haiku", "Narrative poem"), "An ACROSTIC poem spells a word vertically down the first letters (F-R-O-G)!"),
        LitQ("Raindrop Poem", "Poetry Form", "A poet arranges words about rain into the actual visual outline of a falling water droplet on the page.", "What is this visual type of poetry called?", "Shape poem (calligram)", listOf("Limerick", "Haiku", "Newspaper report"), "A SHAPE POEM (or calligram) arranges the words in the shape of its subject!"),
        LitQ("Spring Pond", "Poetry Form", "Green frog on a leaf (5)\nSplashes into silver pond (7)\nRipples spread out wide (5)", "Which form of poetry has 3 lines with a 5-7-5 syllable pattern?", "Haiku", listOf("Limerick", "Acrostic", "Playscript"), "A traditional Japanese HAIKU has 3 lines with 5, 7, and 5 syllables!"),
        LitQ("A Silly Frog", "Poetry Form", "There once was a frog from Dundee,\nWho loved drinking warm cups of tea.\nHe leaped on a chair,\nSpilled milk in the air,\nAnd giggled with mischievous glee!", "Which playful 5-line poem uses an AABBA rhyme pattern?", "Limerick", listOf("Haiku", "Acrostic", "Free verse"), "A LIMERICK is a funny 5-line poem with an AABBA rhyme scheme and bouncy rhythm!"),
        LitQ("Autumn Leaves", "Poetry Form", "Crisp red leaves drift down (5)\nCrunching softly under boots (7)\nFrost arrives at dawn (5)", "Identify the poetic form shown here!", "Haiku", listOf("Limerick", "Acrostic", "Playscript"), "Three unrhymed lines about nature with 5-7-5 syllables is a classic HAIKU!"),
        LitQ("A Cheeky Cat", "Poetry Form", "A musical cat from North Wales,\nPractised singing his favourite scales.\nHe howled at the moon,\nCompletely off-tune,\nWhile foxes all covered their tails!", "Which poetic form is this?", "Limerick", listOf("Haiku", "Free verse", "Acrostic"), "Five bouncy rhyming lines (AABBA) with humorous punchline = LIMERICK!"),
        LitQ("Poem Structure", "Poetry Terms", "In poetry, lines are grouped together into sections separated by a blank line — just like paragraphs in prose.", "What is a grouped section of lines in a poem called?", "A stanza (or verse)", listOf("A glossary", "A caption", "A reporting clause"), "Poems are organised into STANZAS (also called verses)."),
        LitQ("The Sea Shanty", "Poetry Terms", "Row, boys, row across the foam!\nRow, boys, row and bring her home!\n(Repeated after every stanza)", "What is a line or short verse repeated at intervals in a poem or song?", "A refrain (or chorus)", listOf("A haiku", "A subheading", "A stage direction"), "A repeated line or verse in a poem is called a REFRAIN!"),
        LitQ("The Highwayman", "Poetry Form", "A long poem that tells a complete story with characters, a setting, a plot, and an ending is called a...", "Which type of poem tells a full story?", "Narrative poem", listOf("Acrostic poem", "Haiku", "Shape poem"), "A NARRATIVE POEM tells a complete story in verse!"),
        LitQ("Sea Mist", "Poetry Form", "Salt wind tugs my woollen coat.\nGrey waves hush against the cold granite wall\nas a lone gull wheels into silence.", "What is poetry with NO fixed rhyme scheme or strict beat called?", "Free verse", listOf("Limerick", "Haiku", "Acrostic"), "FREE VERSE relies on vivid imagery and natural rhythm without fixed rhyme!")
    )

    // Ordered easy -> hard: literal stage directions/cast list -> formatting rules -> mood/character inference
    private val playscriptsL4 = listOf(
        LitQ("Cast List", "Playscript", "CHARACTERS:\n• QUEEN AURELIA — wise ruler of the island\n• PIP — a mischievous castle page\n• SIR CEDRIC — a nervous knight", "What is this opening section of a playscript called?", "The cast list", listOf("The index page", "The back blurb", "The first stanza"), "A playscript begins with a CAST LIST introducing the characters!"),
        LitQ("The Science Fair", "Playscript", "OLIVER: (grinning proudly as the volcano fizzes) Success! It erupted!\nPROFESSOR KHAN: (applauding warmly) Splendid work, Oliver!", "Which words are STAGE DIRECTIONS (not spoken aloud)?", "(grinning proudly as the volcano fizzes)", listOf("Success! It erupted!", "Splendid work, Oliver!", "OLIVER and PROFESSOR KHAN"), "Actors perform stage directions in brackets silently — they do NOT read them aloud!"),
        LitQ("The Train Station", "Playscript", "GUARD: (blowing whistle briskly) Stand clear of the doors, please!\nPASSENGER: (sprinting onto the platform, out of breath) Wait for me!", "What is the passenger doing as they speak?", "Running onto the platform breathless", listOf("Sitting calmly reading a thick novel", "Blowing the guard's bright whistle", "Walking slowly away from the platform"), "The stage direction tells the actor to sprint on looking out of breath!"),
        LitQ("The Lost Map", "Playscript", "MAYA: (peering anxiously into the mist) Did you hear that owl?\nLEO: (clutching the lantern) Stay close — the path splits ahead.", "How should the actor playing Maya deliver her line?", "Looking nervously into the mist", listOf("Shouting loudly while happily laughing", "Singing the line in a cheerful voice", "Sitting fast asleep beside the path"), "Stage directions in brackets tell actors how to move, look, or speak!"),
        LitQ("Scene 2: The Bakery", "Playscript", "[The warm kitchen smells of cinnamon. BAKER EVANS enters carrying a steaming tray.]\nBAKER EVANS: Fresh scones, ready for the fair!", "What is the text inside the square brackets at the start called?", "Stage directions / scene setting", listOf("A rhyming couplet for the chorus", "An alphabetical glossary entry", "A reporting clause with speech"), "Brackets at the start of a scene set the stage and tell actors when to enter!"),
        LitQ("Formatting Scripts", "Playscript", "ELLA: Did you pack the compass?\nNOAH: Right here in my rucksack!", "When a new character starts speaking in a playscript, how should it be laid out?", "Start a new line with the speaker's name in CAPITALS and a colon", listOf("Put every character's speech together inside one giant paragraph", "Wrap each speaker's name in double speech marks without any colon", "Write every single spoken line as an unrhymed three-line haiku"), "Playscripts start a new line for each speaker using NAME: followed by dialogue."),
        LitQ("Playscript Rules", "Playscript", "CAPTAIN: (pointing towards the cliffs) Drop the anchor now!\nSAILOR: Aye, Captain!", "Why are there NO inverted commas (speech marks) in a playscript?", "Because the speaker's name + colon already shows who is talking", listOf("Because characters in a playscript never actually speak aloud", "Because punctuation marks are completely banned inside scripts", "Because every theatrical play is written as a rhyming poem"), "In playscripts, character names followed by a colon replace speech marks!"),
        LitQ("Scene 5: The Finale", "Playscript", "NARRATOR: (stepping into the spotlight) And so the village pond bloomed once more.\n[Lights dim gently. Curtain falls.]", "What does '[Lights dim gently. Curtain falls.]' tell the crew?", "It is the end of the scene or play", listOf("The actors must shout those words out", "The narrator forgot their final line", "A loud storm is breaking outside now"), "Technical stage directions guide lighting, sound, and curtains!"),
        LitQ("Scene 4: The Attic", "Playscript", "ZARA: (tiptoeing slowly across creaky boards) There's a brass chest under that sheet!\nBEN: (gasping softly) Don't drop the torch!", "What mood do the stage directions ('tiptoeing slowly', 'gasping softly') create?", "Tense, quiet suspense", listOf("Loud party celebration", "Boring everyday routine", "Fierce angry argument"), "Tiptoeing and gasping softly build suspense and secrecy!"),
        LitQ("The Broken Vase", "Playscript", "SAM: (whispering guiltily, hiding glue behind his back) It was already wobbly!\nPRIYA: (raising one eyebrow) Really, Sam?", "What do the stage directions reveal about Priya?", "She does not believe Sam's excuse", listOf("She is overjoyed about the new glue", "She cannot hear Sam from across there", "She is about to leave the quiet room"), "Raising one eyebrow while asking 'Really?' shows disbelief!")
    )

    // Ordered easy -> hard: AABB/ABAB/ABCB rhyme schemes -> rhythm/mood -> Domain 2d/2g metaphor & imagery analysis
    private val poeticSchemeImageryL5 = listOf(
        LitQ("Winter Walk", "Poem", "The frosty lane is crisp and white,\nThe robin sings in morning light.\nCold icicles hang from the eaves,\nAbove the curled and frozen leaves.", "What is the RHYME SCHEME of this stanza?", "AABB", listOf("ABAB", "ABCB", "ABBA"), "Rhyming couplets (white/light = AA, eaves/leaves = BB) create an AABB rhyme scheme!"),
        LitQ("Harbour Night", "Poem", "The silver moon climbs high above the bay,\nWhile sleepy fishing boats rock gently down;\nSoft ripples carry golden stars away,\nAnd quiet lanterns glimmer in the town.", "What is the RHYME SCHEME of this stanza?", "ABAB", listOf("AABB", "AAAA", "ABBA"), "Line 1 rhymes with 3 (bay/away = A) and Line 2 rhymes with 4 (down/town = B) → ABAB!"),
        LitQ("The Old Mill", "Poem", "Beside the rushing silver stream,\nThe mossy wheel stands still.\nNo longer turning in the foam,\nBeneath the windy hill.", "What is the RHYME SCHEME of this stanza?", "ABCB", listOf("AABB", "ABAB", "AAAA"), "Only lines 2 and 4 rhyme (still/hill = B), while lines 1 and 3 don't → ABCB!"),
        LitQ("The Lighthouse", "Poem", "Through blinding squall and roaring tide,\nOne golden finger sweeps the dark;\nIt warns the ships of reefs below,\nAnd guides each crew with steady spark.", "What is the RHYME SCHEME of this stanza?", "ABCB", listOf("AABB", "ABAB", "ABBA"), "Lines 2 and 4 rhyme (dark/spark = B) while lines 1 and 3 do not → ABCB!"),
        LitQ("The Steam Engine", "Poem", "Huffing, puffing, clattering past,\nSpinning iron, racing fast!\nPistons pounding, whistle shrill,\nCharging up the heather hill!", "How do the short punchy lines and strong beat affect the poem?", "They imitate the fast, rhythmic chugging of a moving train", listOf("They make the engine seem broken down and completely still", "They create a slow, gentle bedtime lullaby for passengers", "They show nobody is travelling inside the railway carriages"), "Poetic rhythm can mirror the physical movement of the subject — here a speeding train!"),
        LitQ("Snowfall", "Poem", "Without a whisper, without a tread,\nWhite feathers drifted from the grey;\nThey hushed the clatter of the street\nAnd tucked the sleeping town away.", "What mood does 'tucked the sleeping town away' create?", "Peaceful, cosy, and comforting", listOf("Frightening, dark, and chaotic", "Noisy, rushed, and bustling", "Angry, harsh, and threatening"), "'tucked... away' evokes a gentle parent tucking a child into bed — calm and safe!"),
        LitQ("Dawn Chorus", "Poem", "Before the milk float rounds the bend,\nA hundred throats awake the lane;\nFrom chimney pot and hawthorn hedge,\nBright music pours like summer rain.", "What is the 'bright music' pouring from chimneys and hedges?", "Birds singing early in the morning", listOf("A brass band marching down the lane", "Heavy rain hammering on slate roofs", "Loud radios switched on inside homes"), "'Dawn Chorus', 'hundred throats', and 'hawthorn hedge' point to morning birdsong!"),
        LitQ("Autumn Orchard", "Poem", "Lanterns of russet and amber glow,\nHanging heavy on every bough;\nSweet wasps hum in the afternoon,\nFor harvest days are here right now.", "What are the 'lanterns of russet and amber' a metaphor for?", "Ripe autumn apples glowing in the sunlight", listOf("Electric street lamps along a busy motorway", "Bright torches carried slowly by hikers", "Colourful fireworks exploding in winter"), "Glowing russet/amber shapes hanging on orchard boughs at harvest are ripe apples!"),
        LitQ("Storm at Sea", "Poem", "Iron clouds bruised the horizon,\nAs jagged forks split the midnight sky;\nThe furious ocean hammered the cliff\nWith fists of foaming spray.", "Why does the poet describe waves as 'fists of foaming spray'?", "To make the ocean feel violent, heavy, and powerful", listOf("To suggest the sea is gentle, calm, and very warm", "To show happy swimmers are playing in shallow water", "To describe a quiet, sunny summer beach picnic"), "Comparing waves to hammering 'fists' personifies the storm as fierce and aggressive!"),
        LitQ("Midnight Owl", "Poem", "A ghost of ivory glides unseen,\nOn velvet wings across the green;\nNo rustle warns the meadow mouse\nBeneath the shadowed farmhouse.", "Why does the poet call the owl 'a ghost of ivory' on 'velvet wings'?", "To emphasise how pale and completely silent its flight is", listOf("To show the owl is wearing a spooky fancy-dress costume", "To explain that snowy owls only hunt at bright midday", "To make the owl sound heavy, clumsy, and extremely loud"), "'ghost' and 'velvet' capture silent, pale, eerie movement!")
    )

    fun generatePoetryDrama(level: Int, scale: Double, rng: Random): MathQuestion {
        val picked = pickPhased(
            when (level) {
                1 -> poetryRhymeL1
                2 -> fablesMythsL2
                3 -> poetryFormsL3
                4 -> playscriptsL4
                else -> poeticSchemeImageryL5
            },
            scale,
            rng
        )
        val item = picked.value
        val genericPrompt = when (level) {
            1 -> "Read the poem and complete the rhyme"
            2 -> "Read the fable or traditional tale and answer"
            3 -> "Read the extract and identify the poetry form"
            4 -> "Read the playscript and answer the question"
            else -> "Analyse the poem's rhyme scheme or imagery"
        }
        return MathQuestion(
            id = nextId("eng_poetry_drama"),
            categoryId = "eng_poetry_drama",
            level = level,
            relativeScale = picked.scale,
            prompt = genericPrompt,
            focusText = item.prompt,
            englishVisual = EnglishVisual.ReadingPassageCard(item.title, item.genre, item.passage, showLineNumbers = (level == 5)),
            inputMode = InputMode.MULTIPLE_CHOICE,
            correctAnswer = item.answer,
            choices = uniqueChoices(item.answer, item.distractors, 4, rng),
            explanation = item.explanation,
            speechText = item.passage,
            actionCue = when (level) {
                1 -> "Complete RHYME"
                2 -> "Spot MORAL / TALE"
                3 -> "Identify POEM form"
                4 -> "Read PLAYSCRIPT"
                else -> "Analyse POEM"
            }
        )
    }
}
