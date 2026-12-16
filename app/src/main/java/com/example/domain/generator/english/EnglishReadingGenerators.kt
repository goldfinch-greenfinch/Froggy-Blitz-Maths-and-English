package com.example.domain.generator.english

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
 * Strand 6: Reading Comprehension (Categories 31–34, UK KS1 & KS2 Reading Content Domains 1a–1e / 2a–2h).
 */
object EnglishReadingGenerators {

    private data class ReadingQ(
        val title: String,
        val genre: String,
        val passage: String,
        val prompt: String,
        val answer: String,
        val distractors: List<String>,
        val explanation: String,
        val highlightWord: String? = null
    )

    // 31. Reading Retrieval & Fact Finding (1b / 2b)
    private val retrievalL1Easy = listOf(
        ReadingQ(
            "Pip the Frog", "Story",
            "Pip is a green frog who sits on a big leaf.",
            "What colour is Pip?", "Green",
            listOf("Blue", "Yellow", "Purple"),
            "The sentence says: 'Pip is a green frog'."
        ),
        ReadingQ(
            "Sam's Red Hat", "Story",
            "Sam wore his warm red hat in the snow.",
            "What did Sam wear in the snow?", "His red hat",
            listOf("Green boots", "A blue scarf", "Yellow gloves"),
            "The sentence says Sam wore 'his warm red hat'."
        ),
        ReadingQ(
            "The Sleepy Cat", "Story",
            "Milo the cat slept on the soft blue rug.",
            "Where did Milo sleep?", "On the blue rug",
            listOf("Under the bed", "In the garden", "On the chair"),
            "The story says Milo 'slept on the soft blue rug'."
        )
    )
    private val retrievalL1 = listOf(
        ReadingQ(
            "Pip the Pond Frog", "Story",
            "Pip was a tiny green frog who lived on a wide lily pad. Every morning, he ate three crunchy beetles for breakfast.",
            "What did Pip eat for breakfast?", "Three crunchy beetles",
            listOf("Two juicy berries", "A slice of toast", "Five tiny snails"),
            "The story directly says: 'he ate three crunchy beetles for breakfast.'"
        ),
        ReadingQ(
            "The Red Kite", "Story",
            "Ben took his bright red kite to the windy hill on Saturday. It soared high above the oak trees like a bird.",
            "Where did Ben fly his kite?", "On the windy hill",
            listOf("On the sandy beach", "In the school hall", "Beside the river"),
            "The passage tells us Ben took his kite 'to the windy hill'."
        ),
        ReadingQ(
            "Poppy's Lost Wellies", "Story",
            "Poppy looked under the stairs and behind the sofa for her yellow wellies. At last, she found them sitting by the back door!",
            "Where were Poppy's yellow wellies?", "By the back door",
            listOf("Under the stairs", "Behind the sofa", "In her bedroom"),
            "At the end, she found them 'sitting by the back door'."
        )
    )
    private val retrievalL2 = listOf(
        ReadingQ(
            "Hedgehog Facts", "Fact Card",
            "Hedgehogs are nocturnal mammals, which means they wake up at night to hunt for slugs and beetles. In winter, they hibernate in cosy piles of dry leaves.",
            "True or False: Hedgehogs hunt during the sunny afternoon.", "False",
            listOf("True"),
            "False! The fact card explains hedgehogs are nocturnal and wake up at night."
        ),
        ReadingQ(
            "Red Buses of London", "Fact Card",
            "Double-decker buses have carried passengers around London for over a hundred years. Many modern London buses are electric to keep the city air cleaner.",
            "True or False: Some modern London buses run on electricity.", "True",
            listOf("False"),
            "True! The passage states 'Many modern London buses are electric'."
        ),
        ReadingQ(
            "Honeybees", "Fact Card",
            "Worker honeybees visit hundreds of flowers each day to collect sweet nectar. Back at the hive, they turn the nectar into golden honey.",
            "What do worker bees collect from flowers?", "Sweet nectar",
            listOf("Dry leaves", "Raindrops", "Tree bark"),
            "The text states worker honeybees collect 'sweet nectar'."
        )
    )
    private val retrievalL3 = listOf(
        ReadingQ(
            "Roman Roads in Britain", "History",
            "Nearly 2,000 years ago, Roman soldiers built straight, stone-paved roads across Britain so armies and messengers could travel rapidly in any weather. Some modern UK roads, like Watling Street, still follow those ancient routes.",
            "Why did the Romans build straight stone roads?", "So soldiers and messengers could travel rapidly",
            listOf("To decorate small villages", "To race wooden chariots for fun", "To keep sheep off the hills"),
            "The text states they built them 'so armies and messengers could travel rapidly'."
        ),
        ReadingQ(
            "The Water Cycle", "Science",
            "When the Sun warms oceans and lakes, water evaporates into invisible vapour and rises into the sky. High up, the cool air makes it condense into tiny droplets that form clouds.",
            "What happens when water vapour cools high in the sky?", "It condenses into tiny droplets forming clouds",
            listOf("It freezes into solid glaciers instantly", "It sinks straight into the soil", "It turns into salty sea water"),
            "The passage explains cool air 'makes it condense into tiny droplets that form clouds'."
        )
    )
    private val retrievalL4 = listOf(
        ReadingQ(
            "Grace Darling's Rescue", "Biography",
            "During a ferocious storm in September 1838, the steamship Forfarshire crashed onto rocks off the Northumberland coast. At dawn, twenty-two-year-old Grace Darling and her lighthouse-keeper father rowed a heavy wooden coble through towering waves to rescue nine survivors.",
            "How many survivors did Grace Darling and her father rescue?", "Nine",
            listOf("Twenty-two", "Eighteen", "Four"),
            "Scan the numbers carefully: she was 22 years old in 1838, and they rescued 'nine survivors'."
        ),
        ReadingQ(
            "Snowdonia National Park", "Geography",
            "Yr Wyddfa (Snowdon) is the highest peak in Wales at 1,085 metres. Visitors can hike up one of six main footpaths or ride the historic mountain railway, which opened in 1896 from Llanberis.",
            "In which year did the Snowdon Mountain Railway open?", "1896",
            listOf("1085", "1906", "1869"),
            "The passage specifies the mountain railway 'opened in 1896'."
        )
    )
    private val retrievalL5 = listOf(
        ReadingQ(
            "The Glasshouse Observatory", "Fiction",
            "Every Thursday before dusk, Professor Finch unlocked the brass latch of the rooftop conservatory. Inside, forty-two rare orchids thrived beneath misting jets set precisely to twenty-four degrees.",
            "According to the extract, which exact day did Professor Finch visit the conservatory?", "Thursday",
            listOf("Tuesday", "Friday", "Every morning"),
            "Exact evidence in the first sentence: 'Every Thursday before dusk'."
        ),
        ReadingQ(
            "Antarctic Emperor Penguins", "Non-Fiction",
            "Unlike most birds, Emperor penguins breed during the bitter Antarctic winter. After the female lays a single egg, the male balances it on his feet beneath a warm brood pouch for roughly sixty-five days without eating.",
            "For roughly how many days does the male balance the egg?", "Sixty-five days",
            listOf("Thirty days", "One hundred days", "Fourteen days"),
            "The extract gives the exact figure: 'for roughly sixty-five days'."
        )
    )

    fun generateReadingRetrieval(level: Int, scale: Double, rng: Random): MathQuestion {
        val item = pick(
            when (level) {
                1 -> if (scale < 0.42) retrievalL1Easy else retrievalL1
                2 -> retrievalL2
                3 -> retrievalL3
                4 -> retrievalL4
                else -> retrievalL5
            },
            rng
        )
        return MathQuestion(
            id = nextId("eng_reading_retrieval"),
            categoryId = "eng_reading_retrieval",
            level = level,
            relativeScale = scale,
            prompt = item.prompt,
            englishVisual = EnglishVisual.ReadingPassageCard(item.title, item.genre, item.passage),
            inputMode = InputMode.MULTIPLE_CHOICE,
            correctAnswer = item.answer,
            choices = uniqueChoices(item.answer, item.distractors, if (item.distractors.size == 1) 2 else 4, rng),
            explanation = item.explanation,
            speechText = item.passage
        )
    }

    // 32. Vocabulary in Context (1a / 2a / 2g)
    private val vocabL1 = listOf(
        ReadingQ(
            "The Cosy Burrow", "Story",
            "Badger swept his cosy burrow and lit a warm lantern before the rain started.",
            "What does 'cosy' mean in this story?", "Warm and comfortable",
            listOf("Cold and muddy", "Huge and empty", "Noisy and bright"),
            "'Cosy' describes a snug, warm, comfortable home.", "cosy"
        ),
        ReadingQ(
            "The Swift Fox", "Story",
            "The swift fox dashed across the lane before the farm gate could swing shut.",
            "What does 'swift' mean here?", "Very fast",
            listOf("Very sleepy", "Very heavy", "Very shy"),
            "The clue 'dashed across' shows 'swift' means very fast!", "swift"
        )
    )
    private val vocabL2 = listOf(
        ReadingQ(
            "Desert Travellers", "Adventure",
            "After trekking for hours without a cloud in sight, the parched travellers cheered when they spotted an oasis of cool springs.",
            "Using the context clues, what does 'parched' mean?", "Extremely thirsty and dry",
            listOf("Soaking wet", "Fast asleep", "Freezing cold"),
            "Cheering for cool springs after hours in the desert shows 'parched' means very thirsty!", "parched"
        ),
        ReadingQ(
            "The Attic Chest", "Mystery",
            "Inside the dusty chest lay a fragile glass teacup wrapped carefully in thick wool so it would not shatter.",
            "What does 'fragile' mean here?", "Easily broken",
            listOf("Made of iron", "Brand new", "Very heavy"),
            "Wrapping it in wool 'so it would not shatter' tells us 'fragile' means easily broken.", "fragile"
        )
    )
    private val tapInPassageVocab = listOf(
        Triple(
            EnglishVisual.ReadingPassageCard("The Mountain Peak", "Adventure", "An enormous eagle soared silently above the jagged cliffs."),
            "Tap the word in the passage that means 'VERY LARGE'!",
            "enormous" to "'enormous' means very large!"
        ),
        Triple(
            EnglishVisual.ReadingPassageCard("The Secret Garden", "Story", "Tiny emerald shoots began to emerge beneath the damp leaves."),
            "Tap the word in the passage that means 'COME OUT / APPEAR'!",
            "emerge" to "'emerge' means to come out into view!"
        ),
        Triple(
            EnglishVisual.ReadingPassageCard("Harbour Storm", "Story", "The furious waves battered the ancient stone lighthouse."),
            "Tap the word in the passage that means 'VERY ANGRY / FIERCE'!",
            "furious" to "'furious' means fiercely angry or violent!"
        )
    )
    private val vocabL4 = listOf(
        ReadingQ(
            "Nocturnal Owls", "Science",
            "Barn owls possess asymmetrical ears, allowing them to pinpoint the faintest rustle of a vole beneath deep grass.",
            "What does 'pinpoint' mean in this sentence?", "Locate with exact accuracy",
            listOf("Ignore completely", "Frighten away loudly", "Draw with a sharp pin"),
            "'Pinpoint' means to find the exact spot of something.", "pinpoint"
        ),
        ReadingQ(
            "The Tudor Banquet", "History",
            "Musicians played lively lutes while servants carried lavish platters piled high with spiced pies and glazed fruit.",
            "What does 'lavish' suggest about the platters?", "Rich, grand, and generous",
            listOf("Tiny and plain", "Burnt and stale", "Cold and cheap"),
            "'Piled high with spiced pies and glazed fruit' shows 'lavish' means grand and abundant.", "lavish"
        )
    )
    private val vocabL5 = listOf(
        ReadingQ(
            "Shadows in the Woods", "Fiction",
            "Twisted branches clawed at the misty sky as the lantern sputtered and dimmed.",
            "Why did the author choose the verb 'clawed' for the branches?", "To create an eerie, threatening mood",
            listOf("To show it was a sunny spring picnic", "To prove a bear was in the tree", "To make the woods sound cosy and safe"),
            "Domain 2g: personifying branches as 'clawing' creates tension and an eerie atmosphere!", "clawed"
        ),
        ReadingQ(
            "The Steam Express", "Fiction",
            "The locomotive thundered across the viaduct, exhaling great white plumes of steam into the crisp valley air.",
            "What impression does the verb 'thundered' give the reader?", "The train is huge, loud, and powerful",
            listOf("The train is tiny and silent", "The train has broken down", "It is raining heavily inside"),
            "'Thundered' conveys immense power, weight, and roaring sound!", "thundered"
        )
    )

    fun generateReadingVocab(level: Int, scale: Double, rng: Random): MathQuestion {
        if (level == 3) {
            val (card, prompt, pair) = pick(tapInPassageVocab, rng)
            return tapWordQuestion(
                categoryId = "eng_reading_vocab",
                level = 3,
                scale = scale,
                prompt = prompt,
                sentence = card.passage,
                targetWord = pair.first,
                explanation = pair.second,
                passageCard = card
            )
        }
        val item = pick(
            when (level) {
                1 -> vocabL1
                2 -> vocabL2
                4 -> vocabL4
                else -> vocabL5
            },
            rng
        )
        return MathQuestion(
            id = nextId("eng_reading_vocab"),
            categoryId = "eng_reading_vocab",
            level = level,
            relativeScale = scale,
            prompt = item.prompt,
            englishVisual = EnglishVisual.ReadingPassageCard(item.title, item.genre, item.passage, item.highlightWord),
            inputMode = InputMode.MULTIPLE_CHOICE,
            correctAnswer = item.answer,
            choices = uniqueChoices(item.answer, item.distractors, 4, rng),
            explanation = item.explanation,
            speechText = item.passage
        )
    }

    // 33. Inference & Prediction (1d / 1e / 2d / 2e)
    private val inferL1 = listOf(
        ReadingQ(
            "Stage Fright", "Story",
            "Leo gripped his script tightly. His tummy felt full of fluttering butterflies as the curtains began to open.",
            "How is Leo feeling right now?", "Nervous",
            listOf("Sleepy", "Bored", "Furious"),
            "'Butterflies in his tummy' and gripping his script tightly are clues that he feels nervous!"
        ),
        ReadingQ(
            "The Golden Ticket", "Story",
            "Amira gasped, jumped up from her chair, and grinned from ear to ear when she opened the envelope.",
            "How does Amira feel?", "Thrilled and excited",
            listOf("Disappointed", "Grumpy", "Frightened"),
            "Gasping, jumping up, and grinning ear to ear show she is thrilled!"
        )
    )
    private val predictL2 = listOf(
        ReadingQ(
            "Dark Clouds", "Story",
            "Grey clouds rolled over the picnic blanket. The first heavy drops splashed onto Dad's nose as thunder rumbled nearby.",
            "What is most likely to happen next?", "They will pack up quickly before it pours",
            listOf("They will build a snowman", "They will go sunbathing", "They will swim in the fountain"),
            "Heavy raindrops and rumbling thunder predict a sudden rainstorm!"
        ),
        ReadingQ(
            "The Sneaky Cat", "Story",
            "Milo the cat crouched low behind the flowerpots, twitching his tail and staring fixedly at a fluttering paper butterfly.",
            "What will Milo probably do next?", "Pounce at the paper butterfly",
            listOf("Fall fast asleep immediately", "Climb into the bath", "Bark like a puppy"),
            "Crouching low and twitching his tail are classic signs a cat is about to pounce!"
        )
    )
    private val inferL3 = listOf(
        ReadingQ(
            "The Shared Umbrella", "Story",
            "Even though Noah's own shoulder was getting soaked, he tilted his umbrella further over his little brother all the way home.",
            "What does this tell us about Noah's character?", "He is caring and protective",
            listOf("He is selfish and impatient", "He forgot how umbrellas work", "He wanted to race ahead alone"),
            "Getting wet himself to keep his little brother dry shows Noah is caring and unselfish."
        ),
        ReadingQ(
            "The Muddy Hallway", "Story",
            "When Mum walked in, Toby quickly slid his rugby boots behind the curtain and hid his muddy hands behind his back.",
            "Why did Toby hide his boots and hands?", "He didn't want Mum to see the mud",
            listOf("He was playing hide-and-seek with the dog", "His hands were freezing cold", "He was wrapping a birthday present"),
            "Hiding both muddy boots and muddy hands suggests he was trying to avoid getting into trouble for making a mess!"
        )
    )
    private val factVsOpinionL4 = listOf(
        ReadingQ(
            "Seaside Review", "Article",
            "Brighton Pier opened in 1899 and stretches 525 metres into the English Channel. In my view, fish and chips taste far better beside the sea than anywhere else.",
            "Which statement from the text is an OPINION?", "Fish and chips taste better beside the sea",
            listOf("Brighton Pier opened in 1899", "It stretches 525 metres into the sea", "Brighton is beside the English Channel"),
            "'In my view, ... taste far better' is a personal opinion; dates and measurements are facts!"
        ),
        ReadingQ(
            "School Library", "Notice",
            "Our school library holds 2,400 books and stays open until 4 p.m. on Wednesdays. Adventure novels are clearly the most exciting books on the shelves.",
            "Which statement is a FACT?", "The library holds 2,400 books",
            listOf("Adventure novels are the most exciting", "Wednesdays are the best day of the week", "Reading is better than sport"),
            "A countable figure ('2,400 books') can be checked and proven true — it is a fact!"
        )
    )
    private val inferL5 = listOf(
        ReadingQ(
            "The Empty Harbour", "Fiction",
            "Eleanor pulled her threadbare shawl tighter as the last trawler disappeared into the mist. Beside her, the wicker fish basket remained stubbornly empty.",
            "What can you infer about Eleanor's situation?", "Times are hard and the fishing catch has been poor",
            listOf("She is enjoying a luxury summer holiday", "She has caught too many fish to carry", "She is about to board a cruise liner"),
            "Clues like 'threadbare shawl' and 'stubbornly empty' fish basket imply poverty and hardship."
        ),
        ReadingQ(
            "The Clockmaker's Workshop", "Fiction",
            "Dust motes floated undisturbed across the workbench; a half-finished pocket watch lay beneath a magnifying glass, its tiny brass cogs frozen mid-repair.",
            "What does the extract imply about the workshop?", "Nobody has worked there for quite a while",
            listOf("The clockmaker just stepped out for 5 seconds", "Dozens of apprentices are hammering loudly", "It has just been cleaned from top to bottom"),
            "'Undisturbed' dust and a 'half-finished' watch frozen mid-repair suggest the workshop was abandoned some time ago."
        )
    )

    fun generateReadingInference(level: Int, scale: Double, rng: Random): MathQuestion {
        val item = pick(
            when (level) {
                1 -> inferL1
                2 -> predictL2
                3 -> inferL3
                4 -> factVsOpinionL4
                else -> inferL5
            },
            rng
        )
        return MathQuestion(
            id = nextId("eng_reading_inference"),
            categoryId = "eng_reading_inference",
            level = level,
            relativeScale = scale,
            prompt = item.prompt,
            englishVisual = EnglishVisual.ReadingPassageCard(item.title, item.genre, item.passage),
            inputMode = InputMode.MULTIPLE_CHOICE,
            correctAnswer = item.answer,
            choices = uniqueChoices(item.answer, item.distractors, 4, rng),
            explanation = item.explanation,
            speechText = item.passage
        )
    }

    // 34. Sequencing, Summary & Text Features (1c / 2c / 2f / 2h)
    private val storySequencesEasy = listOf(
        listOf("Plant a seed", "A flower grows"),
        listOf("Rain starts to fall", "Open your umbrella"),
        listOf("Put on your coat", "Go out to play"),
        listOf("Wash your hands", "Eat your lunch")
    )
    private val storySequences = listOf(
        listOf("Plant the sunflower seed", "Water the soil gently", "A tall yellow flower blooms"),
        listOf("Mix flour, butter and sugar", "Bake the scones in the oven", "Spread jam on warm scones"),
        listOf("Dark storm clouds gather", "Heavy rain splashes the pond", "A bright rainbow appears"),
        listOf("Put on muddy football boots", "Score a winning goal", "Lift the shiny trophy")
    )
    private val mainIdeas = listOf(
        ReadingQ(
            "Pond Wildlife", "Non-Fiction",
            "Even a tiny garden pond helps British wildlife thrive. Frogs lay spawn in spring, dragonflies dart over the reeds, and thirsty birds drink safely at the shallow edges.",
            "Which title BEST summarises this paragraph?", "Why Garden Ponds Help Wildlife",
            listOf("How to Swim Faster", "The Biggest Oceans on Earth", "How to Build a Wooden Fence"),
            "Domain 2c: every sentence supports how garden ponds help local wildlife!"
        ),
        ReadingQ(
            "Keeping Teeth Healthy", "Health",
            "Brushing for two minutes twice a day removes sticky plaque from your teeth. Drinking plain water instead of sugary fizzy drinks also protects your enamel.",
            "What is the main idea of this extract?", "Simple habits to protect your teeth",
            listOf("How fizzy drinks are invented", "Different flavours of toothpaste", "Why sharks have sharp teeth"),
            "Both sentences explain practical ways to keep teeth healthy."
        )
    )
    private val nonFictionFeatures = listOf(
        Triple("Where in a non-fiction book would you look up the meaning of a bold technical word?", "Glossary", listOf("Index", "Blurb", "Caption")),
        Triple("What is the short line of text underneath a photograph called?", "Caption", listOf("Subheading", "Glossary", "Title page")),
        Triple("Which feature at the BACK of a book lists topics alphabetically with page numbers?", "Index", listOf("Contents page", "Glossary", "Subheading")),
        Triple("What breaks a long information page into clear smaller sections?", "Subheadings", listOf("Speech marks", "Rhyme schemes", "Cliffhangers"))
    )
    private val genrePurpose = listOf(
        ReadingQ(
            "Visit Wonder Woods!", "Leaflet",
            "Don't miss the most thrilling treetop adventure in Yorkshire! Book your family pass today and save 20%!",
            "What is the author's main purpose here?", "To persuade",
            listOf("To instruct step-by-step", "To recount ancient history", "To warn about danger"),
            "Exclamations, superlatives ('most thrilling'), and 'Book today!' are classic persuasive writing!"
        ),
        ReadingQ(
            "Making Origami Frogs", "Guide",
            "1. Fold a square sheet of green paper in half. 2. Crease both top corners neatly to form a triangle.",
            "What type of text is this?", "Instructions",
            listOf("Persuasive advert", "Newspaper report", "Adventure story"),
            "Numbered steps and imperative verbs ('Fold', 'Crease') identify instructions!"
        )
    )
    private val compareSummaryL5 = listOf(
        ReadingQ(
            "Two Views on Homework", "Debate",
            "Ella argues that short daily reading boosts confidence without taking up the whole evening. Marcus disagrees, claiming children need completely free evenings for sport and rest.",
            "How do Ella's and Marcus's viewpoints differ?", "Ella supports short reading; Marcus wants homework-free evenings",
            listOf("Both think children should do 3 hours of homework", "Both want to ban sport after school", "Ella dislikes reading; Marcus loves essays"),
            "Domain 2h: compare both speakers' exact arguments cleanly!"
        ),
        ReadingQ(
            "From Tadpole to Frog", "Explanation",
            "First, tiny eggs hatch into swimming tadpoles with gills. Over several weeks, back legs sprout, tails shrink, and lungs form so the young froglet can hop onto land.",
            "Which summary best captures the whole extract?", "Tadpoles gradually transform into land-dwelling frogs",
            listOf("Frogs prefer cold winter ponds", "Tadpoles never lose their tails", "Fish and frogs live in the ocean"),
            "A strong summary covers the whole transformation from egg to land frog."
        )
    )

    fun generateReadingSummary(level: Int, scale: Double, rng: Random): MathQuestion = when (level) {
        1 -> {
            val steps = pick(if (scale < 0.42) storySequencesEasy else storySequences, rng)
            sentenceBuilderQuestion(
                "eng_reading_summary", 1, scale,
                "Tap the ${steps.size} story steps in the right order from first to last!",
                steps, true,
                "In order: ${steps.joinToString(" → ")}.",
                "Put the events in time order", rng
            )
        }
        2 -> {
            val item = pick(mainIdeas, rng)
            MathQuestion(
                id = nextId("eng_reading_summary"), categoryId = "eng_reading_summary", level = 2, relativeScale = scale,
                prompt = item.prompt,
                englishVisual = EnglishVisual.ReadingPassageCard(item.title, item.genre, item.passage),
                inputMode = InputMode.MULTIPLE_CHOICE, correctAnswer = item.answer, choices = uniqueChoices(item.answer, item.distractors, 4, rng),
                explanation = item.explanation, speechText = item.passage
            )
        }
        3 -> {
            val (prompt, ans, dist) = pick(nonFictionFeatures, rng)
            MathQuestion(
                id = nextId("eng_reading_summary"), categoryId = "eng_reading_summary", level = 3, relativeScale = scale,
                prompt = prompt, inputMode = InputMode.MULTIPLE_CHOICE,
                correctAnswer = ans, choices = uniqueChoices(ans, dist, 4, rng),
                explanation = "Knowing non-fiction layout features (Contents, Index, Glossary, Captions) helps you find facts fast!"
            )
        }
        4 -> {
            val item = pick(genrePurpose, rng)
            MathQuestion(
                id = nextId("eng_reading_summary"), categoryId = "eng_reading_summary", level = 4, relativeScale = scale,
                prompt = item.prompt,
                englishVisual = EnglishVisual.ReadingPassageCard(item.title, item.genre, item.passage),
                inputMode = InputMode.MULTIPLE_CHOICE, correctAnswer = item.answer, choices = uniqueChoices(item.answer, item.distractors, 4, rng),
                explanation = item.explanation, speechText = item.passage
            )
        }
        else -> {
            val item = pick(compareSummaryL5, rng)
            MathQuestion(
                id = nextId("eng_reading_summary"), categoryId = "eng_reading_summary", level = 5, relativeScale = scale,
                prompt = item.prompt,
                englishVisual = EnglishVisual.ReadingPassageCard(item.title, item.genre, item.passage),
                inputMode = InputMode.MULTIPLE_CHOICE, correctAnswer = item.answer, choices = uniqueChoices(item.answer, item.distractors, 4, rng),
                explanation = item.explanation, speechText = item.passage
            )
        }
    }
}
