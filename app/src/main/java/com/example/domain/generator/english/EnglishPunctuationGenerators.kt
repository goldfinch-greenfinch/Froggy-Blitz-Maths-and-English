package com.example.domain.generator.english

import com.example.domain.generator.DifficultyPhasing
import com.example.domain.generator.english.EnglishGenHelpers.capitalLetterQuestion
import com.example.domain.generator.english.EnglishGenHelpers.clozeMcqQuestion
import com.example.domain.generator.english.EnglishGenHelpers.nextId
import com.example.domain.generator.english.EnglishGenHelpers.pickPhased
import com.example.domain.generator.english.EnglishGenHelpers.punctuationGapQuestion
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
    // Strictly ONE lowercase name or pronoun 'i' per sentence, zero mid-sentence capitals, >= 3 lowercase words
    private val capitalNamesIEasy = listOf(
        Triple("Look at sam now.", "sam", "People's names always start with a capital letter: Sam!"),
        Triple("Here i am today!", "i", "The word 'I' is ALWAYS a capital letter!"),
        Triple("My little dog max ran.", "max", "Pet names always start with a capital letter: Max!"),
        Triple("Can i play now?", "i", "Always write 'I' as a capital letter!"),
        Triple("Say hello to ben!", "ben", "Names like 'Ben' always start with a capital letter."),
        Triple("Run fast with mia.", "mia", "Names like 'Mia' always start with a capital letter."),
        Triple("Wave hello to leo.", "leo", "People's names always begin with a capital letter: Leo!"),
        Triple("May i hop too?", "i", "The pronoun 'I' is always a capital letter!")
    )
    private val capitalNamesI = listOf(
        Triple("My friend oliver has a pet frog.", "oliver", "People's names always start with a capital letter: Oliver!"),
        Triple("Yesterday i jumped over a huge puddle.", "i", "The pronoun 'I' is ALWAYS written as a capital letter!"),
        Triple("My sister lily loves baking scones.", "lily", "Names like 'Lily' always need a capital letter."),
        Triple("This morning i painted a bright rainbow.", "i", "Always capitalise the word 'I' on its own!"),
        Triple("Our kind teacher maya read aloud.", "maya", "People's names always start with a capital letter: Maya!"),
        Triple("My cousin priya plays the violin.", "priya", "People's names always start with a capital letter: Priya!"),
        Triple("After tea i helped wash the dishes.", "i", "The pronoun 'I' is ALWAYS written with a capital letter!"),
        Triple("Our playful puppy barnaby chased a leaf.", "barnaby", "Pet names like 'Barnaby' always begin with a capital letter!")
    )
    private val capitalNamesAll = capitalNamesIEasy + capitalNamesI

    // Ordered developmentally: shorter clear statements/questions -> exclamations & longer sentences (interleaved)
    private val endMarks = listOf(
        Triple("Is that your green frog", "?", "Questions always end with a question mark '?'."),
        Triple("Our puppy sleeps in a cosy basket", ".", "Statements end with a full stop '.'."),
        Triple("What time does the bus leave", "?", "This asks a question, so it needs a question mark '?'."),
        Triple("The plump frog sat on a lily pad", ".", "This is a statement, so it ends with a full stop '.'."),
        Triple("Have you seen my woolly hat", "?", "Questions end with a question mark '?'."),
        Triple("What a gigantic rainbow that is", "!", "This is an exclamation, so it ends with an exclamation mark '!'."),
        Triple("The robins built a nest in the hedge", ".", "Statements give facts and end with a full stop '.'."),
        Triple("How sparkling the snowy hills look", "!", "This exclamation starts with 'How' and ends with '!'."),
        Triple("Where did we park the red bicycle", "?", "Questions asking 'Where' end with a question mark '?'."),
        Triple("What a noisy splash the otter made", "!", "Exclamations starting with 'What' end with an exclamation mark '!'.")
    )
    // Ordered developmentally: familiar days/months -> UK towns, cities, countries & counties
    private val capitalDaysPlaces = listOf(
        Triple("Our football match is on saturday.", "saturday", "Days of the week always start with a capital letter: Saturday!"),
        Triple("We go swimming every tuesday morning.", "tuesday", "Days of the week always start with a capital letter: Tuesday!"),
        Triple("My birthday is in october.", "october", "Months of the year always need a capital letter: October!"),
        Triple("Spring blossoms bloom in april.", "april", "Months like 'April' always begin with a capital letter!"),
        Triple("In december we sing festive songs.", "december", "Months like 'December' always begin with a capital letter!"),
        Triple("Our school choir sings every thursday.", "thursday", "Days of the week always start with a capital letter: Thursday!"),
        Triple("We took the train to york.", "york", "Names of cities and towns (York) always start with a capital letter!"),
        Triple("We camped beside a lake in wales.", "wales", "Country names like 'Wales' always start with a capital letter!"),
        Triple("The ferry sailed towards bristol.", "bristol", "City names like 'Bristol' always start with a capital letter!"),
        Triple("The tall lighthouse stands in cornwall.", "cornwall", "County and place names like 'Cornwall' always begin with a capital letter!")
    )
    // Ordered developmentally: single proper noun -> multiple proper nouns, possessives & exclamations
    private val fixSingleSentences = listOf(
        Triple("Choose the correctly punctuated sentence:", "My friend Leo lives in York.", listOf("my friend leo lives in york.", "My friend leo lives in York.", "My friend Leo lives in york")),
        Triple("Choose the correctly punctuated sentence:", "In April we planted sweet peas.", listOf("in april we planted sweet peas.", "In april we planted sweet peas.", "In April we planted sweet peas")),
        Triple("Choose the correctly punctuated sentence:", "What a huge castle that is!", listOf("what a huge castle that is!", "What a huge castle that is?", "What a huge castle that is")),
        Triple("Choose the correctly punctuated sentence:", "Where did Noah leave his wellies?", listOf("Where did noah leave his wellies?", "where did Noah leave his wellies?", "Where did Noah leave his wellies.")),
        Triple("Choose the correctly punctuated sentence:", "Every Friday I practise the piano.", listOf("every friday i practise the piano.", "Every Friday i practise the piano.", "Every friday I practise the piano.")),
        Triple("Choose the correctly punctuated sentence:", "How bright the stars look tonight!", listOf("how bright the stars look tonight!", "How bright the stars look tonight?", "How bright the stars look tonight")),
        Triple("Choose the correctly punctuated sentence:", "Yesterday I read a book about Scotland.", listOf("Yesterday i read a book about Scotland.", "Yesterday I read a book about scotland.", "yesterday I read a book about Scotland.")),
        Triple("Choose the correctly punctuated sentence:", "On Saturday I visited London.", listOf("on saturday i visited london.", "On saturday I visited London.", "On Saturday i visited london.")),
        Triple("Choose the correctly punctuated sentence:", "Have you seen Mia's blue coat?", listOf("have you seen Mia's blue coat?", "Have you seen mia's blue coat.", "Have you seen Mia's blue coat.")),
        Triple("Choose the correctly punctuated sentence:", "Does Priya travel to Cardiff in July?", listOf("does Priya travel to Cardiff in July?", "Does priya travel to cardiff in july?", "Does Priya travel to Cardiff in July."))
    )
    // Ordered developmentally: simple full-stop pairs -> comma-splice traps & ?/! sentence boundaries
    private val fixBoundarySentences = listOf(
        Triple("Choose the sentence pair with correct boundaries:", "The robin sang. Then it flew away.", listOf("the robin sang then it flew away.", "The robin sang then it flew away", "the Robin sang. then it flew away.")),
        Triple("Choose the sentence pair with correct boundaries:", "The bell rang. Everyone lined up neatly.", listOf("The bell rang everyone lined up neatly.", "the bell rang. Everyone lined up neatly", "The bell rang. everyone lined up neatly.")),
        Triple("Choose the sentence pair with correct boundaries:", "Rain poured down. We opened our umbrellas.", listOf("Rain poured down we opened our umbrellas.", "rain poured down. we opened our umbrellas.", "Rain poured down, we opened our umbrellas")),
        Triple("Choose the sentence pair with correct boundaries:", "Snow fell all night. The garden turned white.", listOf("Snow fell all night, the garden turned white.", "Snow fell all night the garden turned white.", "snow fell all night. The garden turned white.")),
        Triple("Choose the sentence pair with correct boundaries:", "The kettle boiled. Grandad poured the tea.", listOf("The kettle boiled grandad poured the tea.", "The kettle boiled, Grandad poured the tea.", "the kettle boiled. Grandad poured the tea.")),
        Triple("Choose the sentence pair with correct boundaries:", "We reached the hilltop. The view was amazing!", listOf("We reached the hilltop the view was amazing!", "we reached the hilltop. The view was amazing.", "We reached the hilltop, the view was amazing")),
        Triple("Choose the sentence pair with correct boundaries:", "Did Sam find his book? Yes, he did.", listOf("Did sam find his book. Yes he did.", "did Sam find his book? yes, he did.", "Did Sam find his book, yes he did.")),
        Triple("Choose the sentence pair with correct boundaries:", "Can we feed the ducks? Let's bring oats.", listOf("Can we feed the ducks let's bring oats.", "Can we feed the ducks. Let's bring oats.", "Can we feed the ducks? let's bring oats.")),
        Triple("Choose the sentence pair with correct boundaries:", "Where is the frog? It hopped into the reeds.", listOf("Where is the frog. it hopped into the reeds.", "where is the frog? It hopped into the reeds.", "Where is the frog, it hopped into the reeds?")),
        Triple("Choose the sentence pair with correct boundaries:", "Hurry up! The ferry is about to sail.", listOf("Hurry up the ferry is about to sail.", "Hurry up, the ferry is about to sail", "hurry up! the ferry is about to sail."))
    )

    fun generateCapitalsStops(level: Int, scale: Double, rng: Random): MathQuestion = when (level) {
        1 -> {
            val picked = pickPhased(capitalNamesAll, scale, rng)
            val (s, word, exp) = picked.value
            capitalLetterQuestion(
                categoryId = "eng_capitals_stops",
                level = 1,
                scale = picked.scale,
                prompt = "Which word needs a CAPITAL LETTER?",
                sentence = s,
                targetWord = word,
                explanation = exp,
                rng = rng,
                actionCue = "Needs CAPITAL letter"
            )
        }
        2 -> {
            val picked = pickPhased(endMarks, scale, rng)
            val (s, mark, exp) = picked.value
            clozeMcqQuestion(
                categoryId = "eng_capitals_stops",
                level = 2,
                scale = picked.scale,
                prompt = "Pick the missing end punctuation mark!",
                beforeBlank = s,
                afterBlank = "",
                correct = mark,
                distractors = listOf(".", "?", "!"),
                explanation = exp,
                speechSentence = s,
                rng = rng,
                actionCue = "Pick END mark"
            )
        }
        3 -> {
            val picked = pickPhased(capitalDaysPlaces, scale, rng)
            val (s, word, exp) = picked.value
            capitalLetterQuestion(
                categoryId = "eng_capitals_stops",
                level = 3,
                scale = picked.scale,
                prompt = "Which day, month, or place needs a CAPITAL LETTER?",
                sentence = s,
                targetWord = word,
                explanation = exp,
                rng = rng,
                actionCue = "Needs CAPITAL letter"
            )
        }
        4 -> {
            val picked = pickPhased(fixSingleSentences, scale, rng)
            val (itemPrompt, ans, dist) = picked.value
            MathQuestion(
                id = nextId("eng_capitals_stops"), categoryId = "eng_capitals_stops", level = 4, relativeScale = picked.scale,
                prompt = "Check capitals and end punctuation",
                focusText = itemPrompt,
                inputMode = InputMode.MULTIPLE_CHOICE,
                correctAnswer = ans, choices = uniqueChoices(ans, dist, 4, rng),
                explanation = "Every sentence starts with a capital letter, capitalises proper nouns and 'I', and ends with . / ? / !."
            )
        }
        else -> {
            val picked = pickPhased(fixBoundarySentences, scale, rng)
            val (itemPrompt, ans, dist) = picked.value
            MathQuestion(
                id = nextId("eng_capitals_stops"), categoryId = "eng_capitals_stops", level = 5, relativeScale = picked.scale,
                prompt = "Check sentence boundaries and full stops",
                focusText = itemPrompt,
                inputMode = InputMode.MULTIPLE_CHOICE,
                correctAnswer = ans, choices = uniqueChoices(ans, dist, 4, rng),
                explanation = "Separate two complete sentences with a full stop, question mark, or exclamation mark, then start the next sentence with a capital letter!"
            )
        }
    }

    // 27. Commas for Lists, Fronted Adverbials & Clauses (Y2–Y6)
    // Ordered developmentally: short 6-word lists -> longer 7-8-word sentences
    private val listCommaGaps = listOf(
        Triple(listOf("I", "saw", "frogs", "newts", "and", "ducks."), 2, "Put a comma between 'frogs' and 'newts' in the list!"),
        Triple(listOf("She", "bought", "flour", "eggs", "and", "milk."), 2, "Place a comma after 'flour' to separate the list items."),
        Triple(listOf("We", "packed", "apples", "pears", "and", "plums."), 2, "Use a comma between items in a list: 'apples, pears and plums.'"),
        Triple(listOf("Dad", "packed", "coats", "boots", "and", "scarves."), 2, "Place a comma between 'coats' and 'boots' in the list!"),
        Triple(listOf("The", "flag", "was", "red", "white", "and", "blue."), 3, "Separate list items with a comma: 'red, white and blue.'"),
        Triple(listOf("The", "garden", "grew", "roses", "tulips", "and", "daisies."), 3, "Separate list items with a comma: 'roses, tulips and daisies.'"),
        Triple(listOf("The", "meadow", "had", "rabbits", "foxes", "and", "badgers."), 3, "Use a comma after 'rabbits' to separate the list items."),
        Triple(listOf("My", "pencil", "case", "holds", "pens", "rubbers", "and", "rulers."), 4, "Use a comma between 'pens' and 'rubbers' in the list!")
    )
    // Ordered developmentally: 1-word fronted adverbials -> 2-word -> 3-word phrases
    private val frontedCommaGaps = listOf(
        Triple(listOf("Suddenly", "the", "lights", "flickered", "on."), 0, "Put a comma right after the fronted adverbial 'Suddenly,'!"),
        Triple(listOf("Quietly", "the", "hedgehog", "crossed", "the", "lawn."), 0, "Always put a comma after a single-word fronted adverbial: 'Quietly,'!"),
        Triple(listOf("At", "sunrise", "the", "harbour", "woke", "up."), 1, "Put a comma after the fronted adverbial 'At sunrise,'."),
        Triple(listOf("Before", "breakfast", "Maya", "fed", "the", "cat."), 1, "Place a comma after the fronted adverbial 'Before breakfast,'."),
        Triple(listOf("Without", "warning", "a", "frog", "leaped", "out."), 1, "Put a comma after the fronted adverbial 'Without warning,'!"),
        Triple(listOf("Later", "that", "evening", "the", "owl", "hooted."), 2, "Always put a comma right after a fronted adverbial: 'Later that evening,'."),
        Triple(listOf("With", "great", "care", "Leo", "glued", "the", "model."), 2, "Place a comma after 'With great care,'!"),
        Triple(listOf("Beneath", "the", "bridge", "silver", "trout", "swam."), 2, "Put a comma after the fronted adverbial 'Beneath the bridge,'."),
    )
    // Ordered developmentally: familiar KS1 openers (When/If/Because/After) -> KS2 openers (Before/While/Although/Unless)
    private val subClauseCommaGaps = listOf(
        Triple(listOf("If", "you", "hurry", "we", "will", "catch", "the", "bus."), 2, "Use a comma after 'If you hurry,' before the main clause."),
        Triple(listOf("Because", "she", "practised", "Lily", "won", "the", "race."), 2, "Put a comma after the opening clause 'Because she practised,'."),
        Triple(listOf("When", "the", "bell", "rang", "everyone", "lined", "up."), 3, "Place a comma after the opening clause 'When the bell rang,'."),
        Triple(listOf("After", "we", "finished", "lunch", "we", "explored", "York."), 3, "Place a comma after the subordinate clause 'After we finished lunch,'."),
        Triple(listOf("Before", "the", "storm", "broke", "we", "reached", "home."), 3, "Place a comma after the subordinate clause 'Before the storm broke,'."),
        Triple(listOf("While", "the", "kettle", "boiled", "Gran", "sliced", "cake."), 3, "Use a comma after 'While the kettle boiled,'!"),
        Triple(listOf("Although", "it", "rained", "we", "enjoyed", "sports", "day."), 2, "When a subordinate clause comes first, put a comma after it: 'Although it rained,'."),
        Triple(listOf("Unless", "it", "freezes", "the", "match", "goes", "ahead."), 2, "Put a comma after the opening clause 'Unless it freezes,'."),
    )
    // Ordered developmentally: direct address commas -> 3-item clarity -> fronted participial/paired vocative commas
    private val clarifyCommas = listOf(
        Triple("Which sentence invites Grandma to dinner (instead of eating her!)?", "Let's eat, Grandma!", listOf("Let's eat Grandma!", "Let's, eat Grandma!", "Let's eat Grandma,!")),
        Triple("Which sentence tells Leo to read aloud (not that Leo is a book)?", "Read aloud, Leo!", listOf("Read aloud Leo!", "Read, aloud Leo!", "Read aloud Leo,!")),
        Triple("Which sentence says the gardener is talking TO Sam?", "Water the tulips, Sam.", listOf("Water the tulips Sam.", "Water, the tulips Sam.", "Water the, tulips Sam.")),
        Triple("Which sign clearly warns drivers that children are crossing?", "Watch out, children crossing!", listOf("Watch out children, crossing!", "Watch, out children crossing!", "Watch out children crossing,!")),
        Triple("Which sentence clearly warns drivers about a duck crossing?", "Slow down, duck crossing ahead!", listOf("Slow down duck, crossing ahead!", "Slow, down duck crossing ahead!", "Slow down duck crossing, ahead!")),
        Triple("Which sentence shows Tom has THREE separate hobbies?", "Tom likes baking, dogs, and swimming.", listOf("Tom likes baking dogs and swimming.", "Tom, likes baking dogs and swimming.", "Tom likes baking dogs, and swimming.")),
        Triple("Which sentence means Ben enjoys THREE different things?", "Ben loves painting, ponies, and pancakes.", listOf("Ben loves painting ponies and pancakes.", "Ben, loves painting ponies and pancakes.", "Ben loves painting ponies, and pancakes.")),
        Triple("Which sentence shows Dad was singing while cooking (not that someone was cooking Dad!)?", "While cooking, Dad sang loudly.", listOf("While cooking Dad, sang loudly.", "While, cooking Dad sang loudly.", "While cooking Dad sang, loudly.")),
        Triple("Which sentence shows the squirrel washed its paws before its meal (not that someone ate the squirrel!)?", "Before eating, the squirrel washed its paws.", listOf("Before eating the squirrel, washed its paws.", "Before, eating the squirrel washed its paws.", "Before eating the squirrel washed, its paws.")),
        Triple("Which sentence warns Maya to pause before she trips?", "Stop, Maya, before you trip!", listOf("Stop Maya before, you trip!", "Stop Maya before you, trip!", "Stop, Maya before you trip"))
    )
    // Ordered developmentally: short appositives -> embedded relative clauses -> longer participial/geographic appositives
    private val parenthesisCommas = listOf(
        Triple("Choose the sentence with correct parenthesis commas:", "Our teacher, Mr Green, plays the cello.", listOf("Our teacher Mr Green, plays the cello.", "Our teacher, Mr Green plays the cello.", "Our, teacher Mr Green, plays the cello.")),
        Triple("Choose the sentence with correct parenthesis commas:", "My gran, a champion baker, made lemon scones.", listOf("My gran a champion baker, made lemon scones.", "My gran, a champion baker made lemon scones.", "My, gran a champion baker, made lemon scones.")),
        Triple("Choose the sentence with correct commas around the extra detail:", "My dog, who is very fluffy, loves snow.", listOf("My dog who is very fluffy, loves snow.", "My dog, who is very fluffy loves snow.", "My, dog who is very fluffy, loves snow.")),
        Triple("Choose the sentence with correct parenthesis commas:", "My bike, which has a brass bell, is brand new.", listOf("My bike which has a brass bell, is brand new.", "My bike, which has a brass bell is brand new.", "My, bike which has a brass bell, is brand new.")),
        Triple("Choose the sentence with correct parenthesis commas:", "The oak tree, planted in 1750, shades the green.", listOf("The oak tree planted in 1750, shades the green.", "The oak tree, planted in 1750 shades the green.", "The oak, tree planted in 1750, shades the green.")),
        Triple("Choose the sentence with correct parenthesis commas:", "The robin, perched on the fence, sang brightly.", listOf("The robin perched on the fence, sang brightly.", "The robin, perched on the fence sang brightly.", "The, robin perched on the fence, sang brightly.")),
        Triple("Choose the sentence with correct parenthesis commas:", "Edinburgh, the capital of Scotland, has a famous castle.", listOf("Edinburgh the capital of Scotland, has a famous castle.", "Edinburgh, the capital of Scotland has a famous castle.", "Edinburgh the capital, of Scotland, has a famous castle.")),
        Triple("Choose the sentence with correct parenthesis commas:", "Snowdon, the highest peak in Wales, attracts hikers.", listOf("Snowdon the highest peak in Wales, attracts hikers.", "Snowdon, the highest peak in Wales attracts hikers.", "Snowdon the highest, peak in Wales, attracts hikers.")),
        Triple("Choose the sentence with correct parenthesis commas:", "Hadrian's Wall, built by Roman soldiers, crosses northern England.", listOf("Hadrian's Wall built by Roman soldiers, crosses northern England.", "Hadrian's Wall, built by Roman soldiers crosses northern England.", "Hadrian's, Wall built by Roman soldiers, crosses northern England.")),
        Triple("Choose the sentence with correct parenthesis commas:", "The Thames, Britain's second-longest river, flows through London.", listOf("The Thames Britain's second-longest river, flows through London.", "The Thames, Britain's second-longest river flows through London.", "The Thames Britain's, second-longest river, flows through London."))
    )

    fun generateCommas(level: Int, scale: Double, rng: Random): MathQuestion = when (level) {
        1 -> {
            val picked = pickPhased(listCommaGaps, scale, rng)
            val (tokens, gapIdx, exp) = picked.value
            punctuationGapQuestion("eng_commas", 1, picked.scale, "Tap the gap where the COMMA ( , ) belongs in this list!", tokens, ",", gapIdx, exp)
        }
        2 -> {
            val picked = pickPhased(frontedCommaGaps, scale, rng)
            val (tokens, gapIdx, exp) = picked.value
            punctuationGapQuestion("eng_commas", 2, picked.scale, "Tap where the COMMA ( , ) goes after the fronted adverbial!", tokens, ",", gapIdx, exp)
        }
        3 -> {
            val picked = pickPhased(subClauseCommaGaps, scale, rng)
            val (tokens, gapIdx, exp) = picked.value
            punctuationGapQuestion("eng_commas", 3, picked.scale, "Tap where the COMMA ( , ) separates the subordinate clause!", tokens, ",", gapIdx, exp)
        }
        4 -> {
            val picked = pickPhased(clarifyCommas, scale, rng)
            val (itemPrompt, ans, dist) = picked.value
            MathQuestion(
                id = nextId("eng_commas"), categoryId = "eng_commas", level = 4, relativeScale = picked.scale,
                prompt = "Use commas to clarify meaning",
                focusText = itemPrompt,
                inputMode = InputMode.MULTIPLE_CHOICE,
                correctAnswer = ans, choices = uniqueChoices(ans, dist, 4, rng),
                explanation = "A single comma can completely change the meaning of a sentence!"
            )
        }
        else -> {
            val picked = pickPhased(parenthesisCommas, scale, rng)
            val (itemPrompt, ans, dist) = picked.value
            MathQuestion(
                id = nextId("eng_commas"), categoryId = "eng_commas", level = 5, relativeScale = picked.scale,
                prompt = "Use parenthesis commas around extra information",
                focusText = itemPrompt,
                inputMode = InputMode.MULTIPLE_CHOICE,
                correctAnswer = ans, choices = uniqueChoices(ans, dist, 4, rng),
                explanation = "Parenthesis commas always come in a matching pair around the extra information!"
            )
        }
    }

    // 28. Apostrophes (Contractions & Possession, Y2–Y5)
    // Level 1 = Expand Short Forms, Level 2 = Make Contractions (matches EnglishCurriculumRegistry!)
    // Ordered developmentally: transparent everyday contractions -> irregular won't / he'd
    private val expandContractions = listOf(
        Triple("I've", "I have", listOf("I am", "I will", "I was")),
        Triple("we're", "we are", listOf("we were", "we have", "we will")),
        Triple("you're", "you are", listOf("you were", "your", "you have")),
        Triple("she'll", "she will", listOf("she would", "she is", "she all")),
        Triple("they've", "they have", listOf("they were", "they will", "they had")),
        Triple("wasn't", "was not", listOf("were not", "was never", "is not")),
        Triple("doesn't", "does not", listOf("do not", "did not", "done not")),
        Triple("couldn't", "could not", listOf("would not", "should not", "can not")),
        Triple("he'd", "he would", listOf("he did", "he is", "he will")),
        Triple("won't", "will not", listOf("would not", "was not", "were not"))
    )
    // Ordered developmentally: short common contractions -> longer -n't & irregular won't
    private val contractions = listOf(
        Triple("I am", "I'm", listOf("Im'", "I'am", "'Im")),
        Triple("she is", "she's", listOf("shes'", "sh'es", "she'is")),
        Triple("do not", "don't", listOf("do'nt", "dont'", "d'not")),
        Triple("we have", "we've", listOf("wev'e", "w'eve", "we'v")),
        Triple("you will", "you'll", listOf("youl'l", "youll'", "yo'ull")),
        Triple("they are", "they're", listOf("theyre'", "the'yre", "they'r")),
        Triple("has not", "hasn't", listOf("has'nt", "hasnt'", "ha'snt")),
        Triple("could not", "couldn't", listOf("could'nt", "couldnt'", "cou'dnt")),
        Triple("should not", "shouldn't", listOf("should'nt", "shouldnt'", "shoul'dnt")),
        Triple("will not", "won't", listOf("willn't", "wo'nt", "wont'"))
    )
    // Ordered developmentally: familiar short nouns/names -> longer nouns
    private val singularPossession = listOf(
        Triple("The", "muddy collar was hanging on the hook.", "dog's" to listOf("dogs", "dogs'", "dog'")),
        Triple("We borrowed", "colourful umbrella.", "Maya's" to listOf("Mayas", "Mayas'", "Maya'")),
        Triple("The", "mane shone in the morning sun.", "lion's" to listOf("lions", "lions'", "lion'")),
        Triple("The", "sail fluttered in the sea breeze.", "boat's" to listOf("boats", "boats'", "boat'")),
        Triple("The", "feather floated onto the path.", "robin's" to listOf("robins", "robins'", "robin'")),
        Triple("The", "bell chimed at nine o'clock.", "school's" to listOf("schools", "schools'", "school'")),
        Triple("Everyone admired", "watercolour painting.", "Priya's" to listOf("Priyas", "Priyas'", "Priya'")),
        Triple("I fixed my", "wobbly bicycle chain.", "brother's" to listOf("brothers", "brothers'", "brother'")),
        Triple("We followed the", "muddy footprints.", "badger's" to listOf("badgers", "badgers'", "badger'")),
        Triple("The", "lantern shone across the harbour.", "keeper's" to listOf("keepers", "keepers'", "keeper'"))
    )
    // Ordered developmentally: regular -s' -> -es'/-ies' -> irregular plural 's (men's, women's, children's, mice's)
    private val pluralPossession = listOf(
        Triple("All the", "coats were neatly hung up. (more than one girl)", "girls'" to listOf("girl's", "girls", "girl'")),
        Triple("Both", "nests sat high in the hedge. (two robins)", "robins'" to listOf("robin's", "robins", "robin'")),
        Triple("All five", "books sat on the teacher's desk. (five pupils)", "pupils'" to listOf("pupil's", "pupils", "pupil'")),
        Triple("All the", "helmets were stored in the shed. (several cyclists)", "cyclists'" to listOf("cyclist's", "cyclists", "cyclist'")),
        Triple("The", "den was hidden in the woods. (more than one fox)", "foxes'" to listOf("fox's", "foxes", "foxe's")),
        Triple("Three", "bowls were filled with fresh water. (three puppies)", "puppies'" to listOf("puppy's", "puppies", "puppys'")),
        Triple("The", "tools were lined up neatly. (plural irregular)", "men's" to listOf("mens'", "mens", "man's")),
        Triple("The", "changing room was spotless. (plural irregular)", "women's" to listOf("womens'", "womens", "woman's")),
        Triple("The", "playground had a new climbing frame. (plural irregular)", "children's" to listOf("childrens'", "childrens", "child's")),
        Triple("The", "cheeses were kept in a tiny larder. (more than one mouse)", "mice's" to listOf("mices'", "mices", "mouse's"))
    )
    // Ordered developmentally: clear possessive 'its' / contraction 'it's' -> denser sentences
    private val itsClozeTraps = listOf(
        Triple("The puppy chased", "own fluffy tail.", "its" to listOf("it's", "its'", "it")),
        Triple("Grab a jumper —", "getting chilly outside!", "it's" to listOf("its", "its'", "is")),
        Triple("The oak tree shed", "golden leaves in autumn.", "its" to listOf("it's", "its'", "it")),
        Triple("Hurry up, because", "almost time for assembly!", "it's" to listOf("its", "its'", "is")),
        Triple("The hedgehog curled up to protect", "soft tummy.", "its" to listOf("it's", "its'", "it")),
        Triple("Look at the sky —", "going to snow before tea!", "it's" to listOf("its", "its'", "is")),
        Triple("The swan tucked", "head beneath a white wing.", "its" to listOf("it's", "its'", "it")),
        Triple("I think", "wonderful that our pond has frogs!", "it's" to listOf("its", "its'", "is"))
    )
    // Ordered developmentally: greengrocer's apostrophe checks -> Y4/SATs plural vs possessive discrimination
    private val apostropheErrorChecks = listOf(
        Triple("Choose the sentence with NO apostrophe mistake:", "Fresh apples and pears are on sale today.", listOf("Fresh apple's and pear's are on sale today.", "Fresh apples' and pears' are on sale today.", "Fresh apples and pear's are on sale today.")),
        Triple("Choose the sentence with NO apostrophe mistake:", "The baker sells warm scones and cakes.", listOf("The baker sell's warm scones and cake's.", "The baker sells warm scone's and cakes.", "The baker's sells warm scones.")),
        Triple("Choose the sentence with NO apostrophe mistake:", "The frogs hopped onto the green lily pads.", listOf("The frog's hopped onto the green lily pad's.", "The frogs' hopped onto the green lily pads.", "The frogs hopped onto the green lily pad's.")),
        Triple("Choose the sentence with NO apostrophe mistake:", "Two buses stopped outside the school gates.", listOf("Two buse's stopped outside the school gate's.", "Two bus'es stopped outside the school gates.", "Two buses stopped outside the school gate's.")),
        Triple("Choose the sentence with NO apostrophe mistake:", "Our puppies love chasing fallen autumn leaves.", listOf("Our puppie's love chasing fallen autumn leave's.", "Our puppies' love chasing fallen autumn leaves.", "Our puppies love chasing fallen autumn leave's.")),
        Triple("Plural vs Possessive (Year 4): Which sentence has an ordinary plural with NO possession?", "Seven bright robins perched on the wooden fence.", listOf("Seven bright robin's perched on the wooden fence.", "Seven bright robins' perched on the wooden fence.", "Seven bright robins perched on the wooden fence's.")),
        Triple("Plural vs Possessive (Year 4): Which sentence shows ONE cat owns the basket?", "The cat's basket sits beside the radiator.", listOf("The cats basket sits beside the radiator.", "The cats' basket sits beside the radiator.", "The cat's basket's sit beside the radiator.")),
        Triple("Plural vs Possessive: Which sentence shows TWO boys share a tent?", "The boys' tent stayed dry in the downpour.", listOf("The boy's tent stayed dry in the downpour.", "The boys tent stayed dry in the downpour.", "The boys' tent's stayed dry in the downpour."))
    )

    fun generateApostrophes(level: Int, scale: Double, rng: Random): MathQuestion = when (level) {
        1 -> {
            val picked = pickPhased(expandContractions, scale, rng)
            val (short, full, dist) = picked.value
            MathQuestion(
                id = nextId("eng_apostrophes"), categoryId = "eng_apostrophes", level = 1, relativeScale = picked.scale,
                prompt = "Expand the shortened word into two words",
                englishVisual = EnglishVisual.HighlightQuoteCard(text = short, badgeLabel = "EXPAND short form"),
                inputMode = InputMode.MULTIPLE_CHOICE, correctAnswer = full, choices = uniqueChoices(full, dist, 4, rng),
                explanation = "'$short' is the shortened form of '$full'.",
                actionCue = "EXPAND short form"
            )
        }
        2 -> {
            val picked = pickPhased(contractions, scale, rng)
            val (full, short, dist) = picked.value
            MathQuestion(
                id = nextId("eng_apostrophes"), categoryId = "eng_apostrophes", level = 2, relativeScale = picked.scale,
                prompt = "Contract the words using an apostrophe",
                englishVisual = EnglishVisual.HighlightQuoteCard(text = full, badgeLabel = "MAKE contraction"),
                inputMode = InputMode.MULTIPLE_CHOICE, correctAnswer = short, choices = uniqueChoices(short, dist, 4, rng),
                explanation = "The apostrophe goes exactly where the missing letter(s) were removed: '$short'.",
                actionCue = "MAKE contraction"
            )
        }
        3 -> {
            val picked = pickPhased(singularPossession, scale, rng)
            val (b, a, pair) = picked.value
            clozeMcqQuestion("eng_apostrophes", 3, picked.scale, "Show SINGULAR possession (belonging to one)!", b, a, pair.first, pair.second, "Add 's to show something belongs to one person or animal.", "$b ${pair.first} $a", rng, actionCue = "SINGULAR possession")
        }
        4 -> {
            val picked = pickPhased(pluralPossession, scale, rng)
            val (b, a, pair) = picked.value
            clozeMcqQuestion("eng_apostrophes", 4, picked.scale, "Show PLURAL possession carefully!", b, a, pair.first, pair.second, "Plurals ending in -s take s' (girls'); irregular plurals take 's (children's)!", "$b ${pair.first} $a", rng, actionCue = "PLURAL possession")
        }
        else -> {
            if (DifficultyPhasing.pickTier2(scale, rng) == 0) {
                val picked = pickPhased(itsClozeTraps, scale, rng)
                val (b, a, pair) = picked.value
                val itemScale = (0.14 + picked.scale * 0.44).coerceIn(0.14, 0.58)
                clozeMcqQuestion("eng_apostrophes", 5, itemScale, "Tricky trap: 'its' (belonging) or 'it's' (it is)?", b, a, pair.first, pair.second, "'it's' = 'it is'; 'its' (no apostrophe!) means belonging to it.", "$b ${pair.first} $a", rng, actionCue = "Pick 'its' or 'it's'")
            } else {
                val picked = pickPhased(apostropheErrorChecks, scale, rng)
                val (itemPrompt, ans, dist) = picked.value
                val itemScale = (0.48 + picked.scale * 0.48).coerceIn(0.48, 0.96)
                MathQuestion(
                    id = nextId("eng_apostrophes"), categoryId = "eng_apostrophes", level = 5, relativeScale = itemScale,
                    prompt = "Check apostrophes for plurals and possession",
                    focusText = itemPrompt,
                    inputMode = InputMode.MULTIPLE_CHOICE,
                    correctAnswer = ans, choices = uniqueChoices(ans, dist, 4, rng),
                    explanation = when {
                        itemPrompt.contains("ONE cat") -> "Singular possession uses 's: 'The cat's basket' means the basket belongs to one cat."
                        itemPrompt.contains("TWO boys") -> "Plural possession for regular -s plurals places the apostrophe after the s: 'The boys' tent'."
                        else -> "Never use an apostrophe just to make an ordinary plural (scones, apples, buses, robins)!"
                    }
                )
            }
        }
    }

    // 29. Inverted Commas & Direct Speech (Y3–Y5)
    // Ordered developmentally: spotting spoken words -> reporting clauses -> dialogue punctuation/layout rules
    private val speechL1 = listOf(
        Triple("Spot the spoken words:\n\"Look at those puffins!\" gasped Noah.", "Look at those puffins!", listOf("gasped Noah", "Look gasped Noah", "puffins gasped")),
        Triple("Which words are actually SPOKEN aloud?\n\"Watch out for the mud!\" shouted Sam.", "Watch out for the mud!", listOf("shouted Sam", "Watch out shouted", "for the mud shouted")),
        Triple("Spot the spoken words:\nGrandad laughed, \"What a clever frog!\"", "What a clever frog!", listOf("Grandad laughed", "laughed What a", "Grandad clever frog")),
        Triple("Spot the spoken words:\nLily whispered, \"I found a shiny pebble.\"", "I found a shiny pebble.", listOf("Lily whispered", "whispered I found", "Lily found a pebble")),
        Triple("Spot the spoken words:\n\"Pass the compass, please,\" asked Oliver.", "Pass the compass, please,", listOf("asked Oliver", "Pass asked Oliver", "compass please asked")),
        Triple("Spot the spoken words:\n\"Mind the wet paint,\" warned the caretaker.", "Mind the wet paint,", listOf("warned the caretaker", "Mind warned", "caretaker wet paint")),
        Triple("Which part is the REPORTING CLAUSE?\n\"Dinner is ready!\" called Mum.", "called Mum.", listOf("Dinner is ready!", "\"Dinner is ready!\"", "ready! called")),
        Triple("Which part is the REPORTING CLAUSE?\nPriya asked, \"Where is my atlas?\"", "Priya asked,", listOf("Where is my atlas?", "\"Where is my atlas?\"", "atlas? Priya")),
        Triple("Where do inverted commas go in direct speech?", "Around only the words spoken aloud", listOf("Around the whole sentence", "Around the speaker's name only", "After the full stop only")),
        Triple("Dialogue layout rule! When a NEW character starts speaking, what should you do?", "Start a new line", listOf("Keep writing on the same line", "Leave out the inverted commas", "Use brackets instead of speech marks"))
    )
    // Ordered developmentally: clear !/? inside speech marks -> comma-before-reporting-clause (trickiest KS2 rule)
    private val speechL2 = listOf(
        Triple("Choose the correctly punctuated direct speech:", "\"Look at that rainbow!\" cheered Priya.", listOf("\"Look at that rainbow\"! cheered Priya.", "\"Look at that rainbow!\" Cheered Priya.", "Look at that rainbow! \"cheered Priya.\"")),
        Triple("Choose the correctly punctuated direct speech:", "\"Can we play outside?\" asked Leo.", listOf("\"Can we play outside\"? asked Leo.", "\"Can we play outside?\" Asked Leo.", "\"Can we play outside,\" asked Leo?")),
        Triple("Choose the correctly punctuated direct speech:", "\"Hold on tight!\" warned the captain.", listOf("\"Hold on tight\"! warned the captain.", "\"Hold on tight!\" Warned the captain.", "\"Hold on tight,\" warned the captain!")),
        Triple("Choose the correctly punctuated direct speech:", "\"What a giant wave!\" yelled Isla.", listOf("\"What a giant wave\"! yelled Isla.", "\"What a giant wave!\" Yelled Isla.", "\"What a giant wave,\" yelled Isla!")),
        Triple("Choose the correctly punctuated direct speech:", "\"Is the tide coming in?\" asked Ben.", listOf("\"Is the tide coming in\"? asked Ben.", "\"Is the tide coming in?\" Asked Ben.", "\"Is the tide coming in,\" asked Ben?")),
        Triple("Choose the correctly punctuated direct speech:", "\"Did you hear that owl?\" whispered Maya.", listOf("\"Did you hear that owl\"? whispered Maya.", "\"Did you hear that owl?\" Whispered Maya.", "\"Did you hear that owl,\" whispered Maya?")),
        Triple("Choose the correctly punctuated direct speech:", "\"I love scones,\" smiled Grandad.", listOf("\"I love scones\", smiled Grandad.", "\"I love scones.\" smiled Grandad.", "\"I love scones,\" Smiled Grandad.")),
        Triple("Choose the correctly punctuated direct speech:", "\"Pass the map,\" muttered Sam.", listOf("\"Pass the map\", muttered Sam.", "\"Pass the map.\" muttered Sam.", "\"Pass the map,\" Muttered Sam.")),
        Triple("Choose the correctly punctuated direct speech:", "\"We won the match,\" cheered the team.", listOf("\"We won the match\", cheered the team.", "\"We won the match.\" cheered the team.", "\"We won the match,\" Cheered the team.")),
        Triple("Choose the correctly punctuated direct speech:", "\"The kettle has boiled,\" announced Dad.", listOf("\"The kettle has boiled\", announced Dad.", "\"The kettle has boiled.\" announced Dad.", "\"The kettle has boiled,\" Announced Dad."))
    )
    // Ordered developmentally: short reporting-clause-first -> longer sentences & 'new speaker, new line'
    private val speechL3 = listOf(
        Triple("Reporting clause FIRST — choose the exact punctuation:", "Leo shouted, \"Catch the ball!\"", listOf("Leo shouted \"Catch the ball!\"", "Leo shouted, \"catch the ball!\"", "Leo shouted, \"Catch the ball\"!")),
        Triple("Reporting clause FIRST — choose the exact punctuation:", "Sam whispered, \"Follow me quietly.\"", listOf("Sam whispered \"Follow me quietly.\"", "Sam whispered, \"follow me quietly.\"", "Sam whispered. \"Follow me quietly\"")),
        Triple("Reporting clause FIRST — choose the exact punctuation:", "Mum called, \"Tea is on the table!\"", listOf("Mum called \"Tea is on the table!\"", "Mum called, \"tea is on the table!\"", "Mum called, \"Tea is on the table\"!")),
        Triple("Reporting clause FIRST — choose the exact punctuation:", "Gran warned, \"Mind the hot teapot!\"", listOf("Gran warned \"Mind the hot teapot!\"", "Gran warned, \"mind the hot teapot!\"", "Gran warned, \"Mind the hot teapot\"!")),
        Triple("Reporting clause FIRST — choose the exact punctuation:", "Noah asked, \"May I borrow your compass?\"", listOf("Noah asked \"May I borrow your compass?\"", "Noah asked, \"may I borrow your compass?\"", "Noah asked, \"May I borrow your compass\"?")),
        Triple("Reporting clause FIRST — choose the exact punctuation:", "Dad replied, \"We can leave after breakfast.\"", listOf("Dad replied \"We can leave after breakfast.\"", "Dad replied, \"we can leave after breakfast.\"", "Dad replied, \"We can leave after breakfast\".")),
        Triple("Reporting clause FIRST — choose the exact punctuation:", "The guide asked, \"Has everyone got a map?\"", listOf("The guide asked \"Has everyone got a map?\"", "The guide asked, \"has everyone got a map?\"", "The guide asked, \"Has everyone got a map\"?")),
        Triple("Reporting clause FIRST — choose the exact punctuation:", "Priya explained, \"Frogs breathe through their skin.\"", listOf("Priya explained \"Frogs breathe through their skin.\"", "Priya explained, \"frogs breathe through their skin.\"", "Priya explained. \"Frogs breathe through their skin\"")),
        Triple("Reporting clause FIRST — choose the exact punctuation:", "The ranger whispered, \"A red deer is watching us.\"", listOf("The ranger whispered \"A red deer is watching us.\"", "The ranger whispered, \"a red deer is watching us.\"", "The ranger whispered, \"A red deer is watching us\".")),
        Triple("Which dialogue follows the 'New speaker, new line' rule?", "\"Ready?\" asked Leo.\n\"Born ready!\" laughed Mia.", listOf("\"Ready?\" asked Leo. \"Born ready!\" laughed Mia.", "\"Ready? asked Leo. Born ready!\" laughed Mia.", "Ready? asked Leo.\nBorn ready! laughed Mia."))
    )
    // Ordered developmentally: single-sentence split speech -> two-sentence split speech (full stop + capital!)
    private val speechL4 = listOf(
        Triple("Split speech! Choose the correct punctuation:", "\"Wait,\" cried Ali, \"the path is icy!\"", listOf("\"Wait,\" cried Ali. \"the path is icy!\"", "\"Wait\", cried Ali, \"The path is icy!\"", "\"Wait\" cried Ali \"the path is icy!\"")),
        Triple("Split speech! Choose the correct punctuation:", "\"First,\" said the chef, \"whisk the eggs.\"", listOf("\"First\", said the chef, \"Whisk the eggs.\"", "\"First\" said the chef, \"whisk the eggs.\"", "\"First,\" said the chef. \"whisk the eggs.\"")),
        Triple("Split speech! Choose the correct punctuation:", "\"Hurry,\" called Mum, \"the ferry is boarding!\"", listOf("\"Hurry\", called Mum, \"The ferry is boarding!\"", "\"Hurry\" called Mum \"the ferry is boarding!\"", "\"Hurry,\" called Mum. \"the ferry is boarding!\"")),
        Triple("Split speech! Choose the correct punctuation:", "\"Look,\" whispered Ben, \"there is a red squirrel.\"", listOf("\"Look\", whispered Ben, \"There is a red squirrel.\"", "\"Look\" whispered Ben \"there is a red squirrel.\"", "\"Look,\" whispered Ben. \"there is a red squirrel.\"")),
        Triple("Split speech! Choose the correct punctuation:", "\"Carefully,\" warned Dad, \"lift the warm tray.\"", listOf("\"Carefully\", warned Dad, \"Lift the warm tray.\"", "\"Carefully\" warned Dad \"lift the warm tray.\"", "\"Carefully,\" warned Dad. \"lift the warm tray.\"")),
        Triple("Split speech! Choose the correct punctuation:", "\"Quietly,\" urged Maya, \"tiptoe past the nest.\"", listOf("\"Quietly\", urged Maya, \"Tiptoe past the nest.\"", "\"Quietly,\" urged Maya. \"tiptoe past the nest.\"", "\"Quietly\" urged Maya \"tiptoe past the nest.\"")),
        Triple("Split speech! Choose the correct punctuation:", "\"Tomorrow,\" smiled Miss Lee, \"we start our play.\"", listOf("\"Tomorrow\", smiled Miss Lee, \"We start our play.\"", "\"Tomorrow\" smiled Miss Lee \"we start our play.\"", "\"Tomorrow,\" smiled Miss Lee. \"we start our play.\"")),
        Triple("Split speech! Choose the correct punctuation:", "\"Remember,\" advised Gran, \"pack spare woolly socks.\"", listOf("\"Remember\", advised Gran, \"Pack spare woolly socks.\"", "\"Remember,\" advised Gran. \"pack spare woolly socks.\"", "\"Remember\" advised Gran \"pack spare woolly socks.\"")),
        Triple("Split speech with TWO sentences! Choose the exact punctuation:", "\"We made it!\" cheered Sam. \"What a view!\"", listOf("\"We made it!\" cheered Sam, \"what a view!\"", "\"We made it\", cheered Sam. \"What a view!\"", "\"We made it!\" Cheered Sam. \"What a view!\"")),
        Triple("Split speech with TWO sentences! Choose the exact punctuation:", "\"Stop there!\" shouted the guard. \"The bridge is closed.\"", listOf("\"Stop there!\" shouted the guard, \"the bridge is closed.\"", "\"Stop there\", shouted the guard. \"The bridge is closed.\"", "\"Stop there!\" Shouted the guard. \"The bridge is closed.\""))
    )
    // Ordered developmentally: recognise direct vs reported -> simple tense-shift rewrites -> question/pronoun+tense rewrites
    private val speechL5 = listOf(
        Triple("Which sentence uses DIRECT speech?", "\"Let's explore the cave,\" suggested Zara.", listOf("Zara suggested that they explore the cave.", "Zara told everyone to explore the cave.", "Zara asked if they wanted to explore the cave.")),
        Triple("Which sentence uses REPORTED (indirect) speech (no inverted commas)?", "Maya said that she had finished her painting.", listOf("Maya said, \"I have finished my painting.\"", "\"I have finished!\" cheered Maya.", "Maya asked, \"Have you finished?\"")),
        Triple("Which sentence uses DIRECT speech?", "The captain warned, \"The tide is turning fast!\"", listOf("The captain warned that the tide was turning fast.", "The captain told the crew about the turning tide.", "The captain advised them to watch the tide.")),
        Triple("Which sentence uses REPORTED (indirect) speech?", "The coach told us to warm up before kick-off.", listOf("The coach called, \"Warm up before kick-off!\"", "\"Warm up now,\" instructed the coach.", "The coach asked, \"Have you warmed up?\"")),
        Triple("Which sentence uses REPORTED (indirect) speech?", "Grandad promised that he would mend the gate.", listOf("Grandad promised, \"I will mend the gate.\"", "\"I will mend the gate,\" promised Grandad.", "Grandad asked, \"Shall I mend the gate?\"")),
        Triple("Turn into REPORTED speech:\nSam said, \"I am ready.\"", "Sam said that he was ready.", listOf("Sam said, \"he was ready.\"", "Sam said \"I am ready.\"", "Sam said that I am ready!")),
        Triple("Turn into REPORTED speech:\nDad said, \"The scones are warm.\"", "Dad said that the scones were warm.", listOf("Dad said, \"that the scones were warm.\"", "Dad said \"The scones are warm.\"", "\"The scones are warm,\" said Dad.")),
        Triple("Turn into REPORTED speech:\nLily said, \"We won the quiz.\"", "Lily said that they had won the quiz.", listOf("Lily said, \"they had won the quiz.\"", "Lily said \"We won the quiz.\"", "\"We won the quiz,\" said Lily.")),
        Triple("Turn into REPORTED speech:\nBen asked, \"Is it raining?\"", "Ben asked whether it was raining.", listOf("Ben asked, \"whether it was raining?\"", "Ben asked \"Is it raining?\"", "\"Is it raining?\" asked Ben.")),
        Triple("Turn into REPORTED speech:\nPriya asked, \"Where is my scarf?\"", "Priya asked where her scarf was.", listOf("Priya asked, \"where her scarf was?\"", "Priya asked \"Where is my scarf?\"", "Priya asked where was my scarf?"))
    )

    fun generateDirectSpeech(level: Int, scale: Double, rng: Random): MathQuestion {
        val picked = pickPhased(
            when (level) {
                1 -> speechL1
                2 -> speechL2
                3 -> speechL3
                4 -> speechL4
                else -> speechL5
            },
            scale,
            rng
        )
        val (itemPrompt, ans, dist) = picked.value
        val genericPrompt = when (level) {
            1 -> "Identify parts of direct speech"
            2 -> "Punctuate direct speech"
            3 -> "Punctuate direct speech with a reporting clause first"
            4 -> "Punctuate split direct speech"
            else -> "Direct and reported speech"
        }
        return MathQuestion(
            id = nextId("eng_direct_speech"),
            categoryId = "eng_direct_speech",
            level = level,
            relativeScale = picked.scale,
            prompt = genericPrompt,
            focusText = itemPrompt,
            inputMode = InputMode.MULTIPLE_CHOICE,
            correctAnswer = ans,
            choices = uniqueChoices(ans, dist, 4, rng),
            explanation = when (level) {
                1 -> "Inverted commas wrap ONLY the spoken words, and a new speaker always starts a new line."
                5 -> "Direct speech uses inverted commas for exact words; reported speech removes inverted commas and shifts pronouns/tense."
                else -> "UK Direct Speech rule: put punctuation (, ! ?) INSIDE the closing inverted commas, and use a comma after a reporting clause."
            }
        )
    }

    // 30. Colons, Semicolons, Brackets, Dashes & Hyphens (Y5–Y6 SATs)
    // Ordered developmentally: short familiar sentences -> longer historical/geographic sentences (brackets & dashes interleaved)
    private val bracketsDashes = listOf(
        Triple("Choose the sentence using BRACKETS for parenthesis accurately:", "My cousin (who lives in Cardiff) plays rugby.", listOf("My cousin (who lives in Cardiff plays rugby).", "(My cousin who lives in Cardiff) plays rugby.", "My cousin who (lives in Cardiff) plays rugby.")),
        Triple("Choose the sentence using DASHES for parenthesis accurately:", "My grandad — a keen gardener — grows giant pumpkins.", listOf("My grandad — a keen gardener grows giant pumpkins.", "My — grandad a keen gardener — grows giant pumpkins.", "My grandad a keen — gardener — grows giant pumpkins.")),
        Triple("Choose the sentence using BRACKETS for parenthesis accurately:", "Mount Snowdon (1,085 metres high) is in North Wales.", listOf("Mount Snowdon (1,085 metres high is in North Wales).", "(Mount Snowdon 1,085 metres high) is in North Wales.", "Mount (Snowdon 1,085 metres high) is in North Wales.")),
        Triple("Choose the sentence using DASHES for parenthesis accurately:", "The giant oak — over 300 years old — shaded the green.", listOf("The giant oak — over 300 years old shaded the green.", "The giant — oak over 300 years old — shaded the green.", "The giant oak over 300 — years old — shaded the green.")),
        Triple("Choose the sentence using BRACKETS for parenthesis accurately:", "The Vikings (skilled sailors and traders) reached York.", listOf("The Vikings (skilled sailors and traders reached York).", "(The Vikings skilled sailors and traders) reached York.", "The (Vikings skilled sailors and traders) reached York.")),
        Triple("Choose the sentence using DASHES for parenthesis accurately:", "Our school pond — home to twelve frogs — sparkled in spring.", listOf("Our school pond — home to twelve frogs sparkled in spring.", "Our school — pond home to twelve frogs — sparkled in spring.", "Our school pond home — to twelve frogs — sparkled in spring.")),
        Triple("Choose the sentence using BRACKETS for parenthesis accurately:", "Hadrian's Wall (73 miles long) runs across northern England.", listOf("Hadrian's Wall (73 miles long runs across northern England).", "(Hadrian's Wall 73 miles long) runs across northern England.", "Hadrian's (Wall 73 miles long) runs across northern England.")),
        Triple("Choose the sentence using DASHES for parenthesis accurately:", "The village bakery — famous for warm scones — opens at seven.", listOf("The village bakery — famous for warm scones opens at seven.", "The — village bakery famous for warm scones — opens at seven.", "The village bakery famous — for warm scones — opens at seven.")),
        Triple("Choose the sentence using BRACKETS for parenthesis accurately:", "Grace Darling (a lighthouse keeper's daughter) rowed through the storm.", listOf("Grace Darling (a lighthouse keeper's daughter rowed through the storm).", "(Grace Darling a lighthouse keeper's daughter) rowed through the storm.", "Grace (Darling a lighthouse keeper's daughter) rowed through the storm.")),
        Triple("Choose the sentence using DASHES for parenthesis accurately:", "Skomer Island — off the Pembrokeshire coast — hosts thousands of puffins.", listOf("Skomer Island — off the Pembrokeshire coast hosts thousands of puffins.", "Skomer — Island off the Pembrokeshire coast — hosts thousands of puffins.", "Skomer Island off — the Pembrokeshire coast — hosts thousands of puffins."))
    )
    // Ordered developmentally: clear compound adjectives -> multi-word & ambiguity/prefix-vowel-clash hyphens
    private val hyphensClarity = listOf(
        Triple("A recipe that uses no sugar is...", "sugar-free jam", listOf("sugar free jam", "sugar free-jam", "sug-ar free jam")),
        Triple("An author who is known by many people is a...", "well-known author", listOf("well known-author", "well-known-author", "well known author")),
        Triple("A kitten with bright blue eyes is a...", "blue-eyed kitten", listOf("blue eyed-kitten", "blue-eyed-kitten", "blue eyed kitten")),
        Triple("A jumper knitted by hand is a...", "hand-knitted jumper", listOf("hand knitted-jumper", "hand-knitted-jumper", "hand knitted jumper")),
        Triple("A person who is 10 years old is a...", "ten-year-old child", listOf("ten year old-child", "ten-year old child", "ten year-old child")),
        Triple("A shark that eats people is a...", "man-eating shark", listOf("man eating shark", "man eating-shark", "man-eating-shark")),
        Triple("Which phrase means a small town's car park (not a small car)?", "small-town car park", listOf("small town-car park", "small town car-park", "small-town-car park")),
        Triple("Use a hyphen to stop vowels clashing when joining 'co' + 'ordinate':", "co-ordinate", listOf("co ordinate", "coor-dinate", "co-ord-inate")),
        Triple("Which phrase means to put a new cover on a chair (not get better)?", "re-cover the sofa", listOf("recover the sofa", "re cover-the sofa", "recov-er the sofa")),
        Triple("Which phrase means to sign a contract AGAIN (not quit)?", "re-sign the contract", listOf("resign the contract", "re sign-the contract", "resign-the contract"))
    )
    // Ordered developmentally: colon introducing a list -> colon introducing an explanation/clause
    private val colonGaps = listOf(
        Triple(listOf("Pack", "your", "kit", "boots,", "shin", "pads", "and", "water."), 2, "Place a colon ( : ) after 'kit' to introduce the list."),
        Triple(listOf("Bring", "warm", "clothes", "a", "hat,", "gloves", "and", "a", "scarf."), 2, "Place a colon ( : ) after 'clothes' to introduce the list."),
        Triple(listOf("The", "bakery", "sold", "treats", "scones,", "tarts", "and", "buns."), 3, "Use a colon ( : ) after 'treats' to introduce the list."),
        Triple(listOf("We", "visited", "three", "cities", "York,", "Bath", "and", "Cardiff."), 3, "Use a colon ( : ) after 'cities' to introduce the list."),
        Triple(listOf("Our", "pond", "hosts", "wildlife", "frogs,", "newts", "and", "dragonflies."), 3, "Place a colon ( : ) after 'wildlife' to introduce the list."),
        Triple(listOf("We", "need", "three", "items", "rope,", "a", "torch", "and", "a", "map."), 3, "Use a colon ( : ) after a full clause to introduce a list: 'three items:'."),
        Triple(listOf("She", "had", "one", "goal", "to", "reach", "the", "summit."), 3, "Use a colon ( : ) after 'goal' to introduce the explanation!"),
        Triple(listOf("One", "thing", "was", "clear", "the", "treasure", "had", "vanished."), 3, "Use a colon ( : ) to introduce an explanation: 'was clear:'."),
        Triple(listOf("There", "was", "one", "problem", "the", "bridge", "had", "closed."), 3, "Use a colon ( : ) after 'problem' to introduce the explanation!"),
        Triple(listOf("Only", "one", "clue", "remained", "muddy", "footprints", "by", "the", "shed."), 3, "Use a colon ( : ) after 'remained' to reveal the clue!")
    )
    // Ordered developmentally: short balanced clause pairs -> longer clauses & adverbial clause openings
    private val semicolonGaps = listOf(
        Triple(listOf("Oliver", "loves", "chess", "his", "sister", "prefers", "cricket."), 2, "Use a semicolon ( ; ) after 'chess' to link the two balanced clauses."),
        Triple("Winter had arrived frost sparkled on every pane.".split(" "), 2, "Place a semicolon ( ; ) after 'arrived' to join the two main clauses!"),
        Triple(listOf("Spring", "arrived", "early", "bluebells", "carpeted", "the", "woodland", "floor."), 2, "Place a semicolon ( ; ) after 'early' between the two linked clauses."),
        Triple(listOf("Maya", "packed", "the", "tent", "Leo", "checked", "the", "torches."), 3, "Use a semicolon ( ; ) after 'tent' between the two closely linked clauses."),
        Triple(listOf("The", "bell", "chimed", "loudly", "everyone", "hurried", "into", "the", "hall."), 3, "Use a semicolon ( ; ) after 'loudly' to link the two main clauses."),
        Triple(listOf("Our", "choir", "rehearsed", "daily", "the", "concert", "was", "a", "triumph."), 3, "Use a semicolon ( ; ) after 'daily' to join two closely related main clauses."),
        Triple(listOf("Dark", "clouds", "gathered", "swiftly", "we", "folded", "the", "picnic", "blanket."), 3, "Place a semicolon ( ; ) after 'swiftly' between the two main clauses."),
        Triple(listOf("The", "tide", "crept", "in", "slowly", "seagulls", "wheeled", "overhead."), 4, "Place a semicolon ( ; ) after 'slowly' to join the two main clauses."),
        Triple(listOf("Rain", "drummed", "on", "the", "roof", "inside,", "the", "fire", "crackled."), 4, "Place a semicolon ( ; ) between the two closely related main clauses."),
        Triple(listOf("The", "sun", "set", "behind", "the", "hills", "the", "owls", "began", "to", "call."), 5, "A semicolon ( ; ) joins two closely linked main clauses without a conjunction!")
    )
    // Ordered developmentally: mark definitions -> single-mark sentences -> Y6 bullet points & complex semicolon lists -> SATs mastery
    // Note: indices 6..9 (bullet rules & complex semicolon lists) sit cleanly inside the 0.5 mid window (1..9)!
    private val satsPunctMix = listOf(
        Triple("Which mark shows suspense or trailing off at the end of a story?", "Ellipsis ( ... )", listOf("Full colon ( : )", "Brackets ( () )", "Short hyphen ( - )")),
        Triple("Which punctuation mark joins two closely related main clauses WITHOUT 'and'?", "Semicolon ( ; )", listOf("Soft comma ( , )", "Short hyphen ( - )", "Apostrophe ( ' )")),
        Triple("Which sentence uses a COLON correctly?", "She had one ambition: to sail around Britain.", listOf("She wanted: to sail safely around Britain.", "She had: one big ambition to sail around.", "To sail: right around Britain sounded fun.")),
        Triple("Which sentence uses a SEMICOLON correctly?", "The harbour grew quiet; only a lone gull cried.", listOf("The harbour grew quiet; and a lone gull cried.", "Because the harbour grew quiet; a gull cried.", "The quiet harbour; grew calm as a gull cried.")),
        Triple("Which sentence uses a SINGLE DASH to add dramatic emphasis?", "He opened the dusty chest — it was completely empty!", listOf("He opened — the dusty chest it was completely empty!", "He opened the dusty — chest it was completely empty!", "He — opened the dusty chest it was completely empty!")),
        Triple("Which sentence uses a HYPHEN to prevent ambiguity?", "We watched a slow-moving glacier.", listOf("We watched a slow moving-glacier.", "We watched-a slow moving glacier.", "We watched a slow-moving-glacier.")),
        // Year 6 DfE Appendix 2: consistent Bullet Point punctuation & Semicolons within complex lists
        Triple("When bullet points are short phrases after 'You will need:', how should they be punctuated consistently?", "Lowercase start and no full stops (e.g. • a compass)", listOf("Mix capital letters and full stops randomly each line", "End every short bullet phrase with a question mark", "Wrap every single bullet item inside speech marks")),
        Triple("When each bullet point is a FULL SENTENCE, how should every bullet be punctuated?", "Start each with a capital letter and end with a full stop", listOf("Use only lowercase letters and commas at the end of lines", "Place a colon mark at the end of every full-sentence bullet", "Avoid using any capital letters anywhere inside bullet lists")),
        Triple("Which sentence uses SEMICOLONS correctly to separate items containing commas?", "We visited York, North Yorkshire; Bath, Somerset; and Chester, Cheshire.", listOf("We visited York; North Yorkshire, Bath; Somerset, and Chester; Cheshire.", "We visited York, North Yorkshire, Bath, Somerset, and Chester, Cheshire.", "We visited; York, North Yorkshire; Bath, Somerset; and Chester.")),
        Triple("Which sentence uses SEMICOLONS correctly inside a detailed list?", "Pack warm boots, for mud; a torch, with spare batteries; and a compass.", listOf("Pack warm boots; for mud, a torch; with spare batteries, and a compass.", "Pack; warm boots, for mud, a torch, with spare batteries; and a compass.", "Pack warm boots, for mud, a torch, with spare batteries, and a compass.")),
        Triple("Which bulleted list is punctuated CONSISTENTLY?", "To stay safe:\n• Walk on the pavement.\n• Cross at zebra crossings.", listOf("To stay safe:\n• walk on the pavement.\n• Cross at zebra crossings", "To stay safe,\n• Walk on the pavement;\n• cross at zebra crossings!", "To stay safe\n• Walk on the pavement\n• Cross at zebra crossings.")),
        Triple("Which sentence uses a COLON to introduce an explanation between two clauses?", "I stayed indoors all afternoon: the gale had blown down our fence.", listOf("I stayed: indoors all afternoon because the gale blew the fence.", "Because it was very windy: I stayed indoors beside the warm fire.", "I stayed indoors; all afternoon: the fierce gale blew down fences."))
    )

    fun generateAdvancedPunctuation(level: Int, scale: Double, rng: Random): MathQuestion = when (level) {
        1 -> {
            val picked = pickPhased(bracketsDashes, scale, rng)
            val (itemPrompt, ans, dist) = picked.value
            MathQuestion(
                id = nextId("eng_advanced_punctuation"), categoryId = "eng_advanced_punctuation", level = 1, relativeScale = picked.scale,
                prompt = "Use brackets or dashes for parenthesis",
                focusText = itemPrompt,
                inputMode = InputMode.MULTIPLE_CHOICE,
                correctAnswer = ans, choices = uniqueChoices(ans, dist, 4, rng),
                explanation = "Parenthesis (brackets, dashes, or commas) wraps around extra info that could be removed without breaking the sentence."
            )
        }
        2 -> {
            val picked = pickPhased(hyphensClarity, scale, rng)
            val (itemPrompt, ans, dist) = picked.value
            MathQuestion(
                id = nextId("eng_advanced_punctuation"), categoryId = "eng_advanced_punctuation", level = 2, relativeScale = picked.scale,
                prompt = "Use hyphens to avoid ambiguity",
                focusText = itemPrompt,
                inputMode = InputMode.MULTIPLE_CHOICE,
                correctAnswer = ans, choices = uniqueChoices(ans, dist, 4, rng),
                explanation = "Hyphens join compound adjectives before a noun to prevent ambiguity!"
            )
        }
        3 -> {
            val picked = pickPhased(colonGaps, scale, rng)
            val (tokens, gapIdx, exp) = picked.value
            punctuationGapQuestion("eng_advanced_punctuation", 3, picked.scale, "Tap the gap where the COLON ( : ) belongs!", tokens, ":", gapIdx, exp)
        }
        4 -> {
            val picked = pickPhased(semicolonGaps, scale, rng)
            val (tokens, gapIdx, exp) = picked.value
            punctuationGapQuestion("eng_advanced_punctuation", 4, picked.scale, "Tap the gap where the SEMICOLON ( ; ) joins the two clauses!", tokens, ";", gapIdx, exp)
        }
        else -> {
            val picked = pickPhased(satsPunctMix, scale, rng)
            val (itemPrompt, ans, dist) = picked.value
            MathQuestion(
                id = nextId("eng_advanced_punctuation"), categoryId = "eng_advanced_punctuation", level = 5, relativeScale = picked.scale,
                prompt = "Choose the correct punctuation",
                focusText = itemPrompt,
                inputMode = InputMode.MULTIPLE_CHOICE,
                correctAnswer = ans, choices = uniqueChoices(ans, dist, 4, rng),
                explanation = "Colons introduce lists/explanations, semicolons join clauses or complex list items, hyphens prevent ambiguity, bullet points stay consistent, and ellipses create suspense."
            )
        }
    }
}
