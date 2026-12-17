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
        ),
        ReadingQ(
            "Lily's Picnic", "Story",
            "Lily packed sweet pink strawberries in her basket.",
            "What fruit did Lily pack?", "Strawberries",
            listOf("Green apples", "Bananas", "Oranges"),
            "The sentence tells us Lily packed 'sweet pink strawberries'."
        ),
        ReadingQ(
            "The Busy Duck", "Story",
            "A white duck swam across the calm pond.",
            "What colour was the duck?", "White",
            listOf("Brown", "Black", "Orange"),
            "The sentence says 'A white duck swam across the calm pond'."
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
        ),
        ReadingQ(
            "Grandad's Shed", "Story",
            "Grandad keeps his rusty watering can on the top wooden shelf. Next to it sits a blue packet of sunflower seeds.",
            "Where is Grandad's watering can?", "On the top wooden shelf",
            listOf("Under the bench", "By the garden gate", "Inside the greenhouse"),
            "The text tells us he keeps it 'on the top wooden shelf'."
        ),
        ReadingQ(
            "The School Rabbit", "Story",
            "Biscuit is Year 2's fluffy brown rabbit. Every Friday afternoon, Ava feeds him fresh carrot tops and crisp lettuce.",
            "On which day does Ava feed Biscuit?", "Friday afternoon",
            listOf("Monday morning", "Wednesday lunchtime", "Sunday evening"),
            "The story states: 'Every Friday afternoon, Ava feeds him'."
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
        ),
        ReadingQ(
            "British Robins", "Fact Card",
            "Both male and female robins have bright red breasts. They sing almost all year round to guard their garden territory.",
            "True or False: Only male robins have bright red breasts.", "False",
            listOf("True"),
            "False! The card says 'Both male and female robins have bright red breasts'."
        ),
        ReadingQ(
            "Acorn Trees", "Fact Card",
            "A single mature oak tree can drop thousands of acorns each autumn. Squirrels bury many of them underground and sometimes forget where they are, helping new oaks sprout!",
            "True or False: Squirrels help new oak trees grow by burying acorns.", "True",
            listOf("False"),
            "True! Forgotten buried acorns can sprout into new oak trees."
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
        ),
        ReadingQ(
            "Mary Anning's Fossils", "History",
            "Growing up in Lyme Regis in Dorset, Mary Anning searched the crumbling sea cliffs after winter storms. At just twelve years old, she and her brother uncovered the first complete fossil of an Ichthyosaur.",
            "Where did Mary Anning search for fossils?", "Along the crumbling sea cliffs of Lyme Regis",
            listOf("Inside London museums", "At the top of Scottish mountains", "In a Yorkshire coal mine"),
            "The passage states she 'searched the crumbling sea cliffs' in Lyme Regis."
        ),
        ReadingQ(
            "How Plants Make Food", "Science",
            "Green plants make their own food through photosynthesis. Their leaves absorb sunlight and carbon dioxide from the air, while roots draw up water from the soil.",
            "Which part of the plant draws up water from the soil?", "The roots",
            listOf("The flower petals", "The bark", "The seeds"),
            "The science extract states: 'roots draw up water from the soil'."
        ),
        ReadingQ(
            "Hadrian's Wall", "History",
            "Built in AD 122 across northern England, Hadrian's Wall stretched 73 miles from the River Tyne to the Solway Firth. Roman soldiers lived in forts and milecastles along its length.",
            "How long was Hadrian's Wall?", "73 miles",
            listOf("122 miles", "15 miles", "200 miles"),
            "Scan the numbers carefully: AD 122 was the year, and the wall stretched '73 miles'."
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
        ),
        ReadingQ(
            "The Thames Barrier", "Geography",
            "Completed in 1984 across the River Thames in east London, the Thames Barrier consists of ten massive steel gates. Each of the four main gates stands five storeys tall and can be raised in just fifteen minutes to protect London from tidal surges.",
            "How quickly can the four main gates be raised?", "In fifteen minutes",
            listOf("In ten hours", "In five minutes", "In four days"),
            "Exact detail from the text: 'can be raised in just fifteen minutes'."
        ),
        ReadingQ(
            "Viking Longships", "History",
            "Viking longships were built from overlapping oak planks, a method called clinker-building. Their shallow hulls allowed crews of up to sixty warriors to sail both across stormy oceans and far inland up narrow rivers.",
            "What wood were Viking longships built from?", "Oak",
            listOf("Birch", "Pine", "Willow"),
            "The passage states they 'were built from overlapping oak planks'."
        ),
        ReadingQ(
            "Puffins of Skomer Island", "Wildlife",
            "Every spring, around 40,000 Atlantic puffins return to Skomer Island off the Pembrokeshire coast. They nest in underground burrows rather than trees, and each pair raises just one chick — called a puffling.",
            "What is a baby puffin called?", "A puffling",
            listOf("A cygnet", "A fledgling", "A skomer"),
            "The final clause gives the exact name: 'called a puffling'."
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
        ),
        ReadingQ(
            "The Clocktower Ledger", "Fiction",
            "Caretaker Briggs climbed all 114 spiral steps before dawn, carrying a tin of olive oil and a woollen rag. Only when the pendulum swung silently past four o'clock did he wind the great iron drum.",
            "How many spiral steps did Caretaker Briggs climb?", "114",
            listOf("140", "40", "104"),
            "Check the exact number in the opening line: 'climbed all 114 spiral steps'."
        ),
        ReadingQ(
            "Deep-Sea Bioluminescence", "Science",
            "Below 200 metres in the ocean's twilight zone, sunlight barely penetrates. Over three-quarters of deep-sea creatures create their own light through a chemical reaction called bioluminescence to attract prey or confuse predators.",
            "At what depth does the ocean's twilight zone begin?", "Below 200 metres",
            listOf("Below 20 metres", "Below 2,000 metres", "Below 75 metres"),
            "Exact evidence from line one: 'Below 200 metres in the ocean's twilight zone'."
        ),
        ReadingQ(
            "The Royal Observatory", "History",
            "Founded in Greenwich in 1675, the Royal Observatory became home to the Prime Meridian — zero degrees longitude. Every afternoon at 1 p.m. since 1833, a bright red time ball drops from its roof so ships on the Thames could set their chronometers.",
            "At what exact time does the red time ball drop each day?", "1 p.m.",
            listOf("12 noon", "6 p.m.", "8 a.m."),
            "The passage specifies: 'Every afternoon at 1 p.m. since 1833'."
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
        ),
        ReadingQ(
            "The Glimmering Pond", "Story",
            "Under the summer sunshine, the calm water was glimmering like tiny silver stars.",
            "What does 'glimmering' mean?", "Shining softly",
            listOf("Freezing solid", "Splashing loudly", "Turning muddy"),
            "Comparing it to 'tiny silver stars' shows 'glimmering' means shining softly.", "glimmering"
        ),
        ReadingQ(
            "A Generous Robin", "Story",
            "The generous squirrel shared half of his acorn pile with his hungry neighbour.",
            "What does 'generous' mean here?", "Kind and happy to share",
            listOf("Greedy and selfish", "Scared of noises", "Fast at climbing"),
            "Sharing half of his acorn pile shows 'generous' means happy to share!", "generous"
        ),
        ReadingQ(
            "The Weary Hiker", "Story",
            "After walking up three steep hills, the weary hiker sat down and yawned.",
            "What does 'weary' mean in this story?", "Very tired",
            listOf("Excited to run", "Soaking wet", "Ready to sing"),
            "Sitting down and yawning after three steep hills tells us 'weary' means very tired.", "weary"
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
        ),
        ReadingQ(
            "The Camouflaged Moth", "Science",
            "Its speckled brown wings make the moth almost invisible against rough oak bark, keeping hungry birds from noticing it.",
            "What does 'invisible' mean in this sentence?", "Impossible to see",
            listOf("Very noisy", "Brightly coloured", "Unable to fly"),
            "Keeping birds from noticing it against bark shows 'invisible' means impossible to see.", "invisible"
        ),
        ReadingQ(
            "The Reluctant Swimmer", "Story",
            "Standing on the chilly poolside, Leo was reluctant to jump in and dipped only one toe into the water.",
            "What does 'reluctant' mean here?", "Unwilling and hesitant",
            listOf("Eager and rushing", "Delighted and loud", "Careless and clumsy"),
            "Dipping only one toe into chilly water shows 'reluctant' means unwilling or hesitant.", "reluctant"
        ),
        ReadingQ(
            "The Abundant Orchard", "Non-Fiction",
            "After a sunny summer, the orchard produced an abundant harvest, with every branch bending under dozens of ripe apples.",
            "What does 'abundant' mean here?", "Plentiful and overflowing",
            listOf("Tiny and scarce", "Sour and unripe", "Frozen solid"),
            "Branches bending under dozens of ripe apples shows 'abundant' means plentiful!", "abundant"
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
        ),
        Triple(
            EnglishVisual.ReadingPassageCard("The Woodland Path", "Adventure", "A cautious deer paused by the stream before stepping forward."),
            "Tap the word in the passage that means 'CAREFUL'!",
            "cautious" to "'cautious' means very careful to avoid danger!"
        ),
        Triple(
            EnglishVisual.ReadingPassageCard("The Old Castle", "History", "Visitors explored the ancient fortress overlooking the quiet valley."),
            "Tap the word in the passage that means 'VERY OLD'!",
            "ancient" to "'ancient' means very old, from long ago!"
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
        ),
        ReadingQ(
            "Arctic Foxes", "Science",
            "To survive blizzards, Arctic foxes grow dense winter fur that insulates their bodies against sub-zero winds.",
            "What does 'insulates' mean here?", "Protects by trapping warmth inside",
            listOf("Makes the fur turn blue", "Cools the body rapidly", "Prevents them from running"),
            "Dense winter fur traps heat and protects against freezing winds.", "insulates"
        ),
        ReadingQ(
            "The Lighthouse Keeper", "Biography",
            "Despite howling gales, the steadfast keeper climbed the lantern room every hour to ensure the beam never faltered.",
            "What does 'steadfast' tell us about the keeper?", "Loyal, determined, and unwavering",
            listOf("Forgetful and careless", "Frightened of heights", "Impatient to leave"),
            "Climbing every hour despite howling gales shows 'steadfast' means determined and reliable.", "steadfast"
        ),
        ReadingQ(
            "Coastal Erosion", "Geography",
            "Over centuries, relentless winter waves carve deep caves and arches into chalk headlands.",
            "What does 'relentless' mean in this context?", "Never stopping or easing up",
            listOf("Gentle and occasional", "Warm and tropical", "Brief and harmless"),
            "Waves pounding cliffs for centuries without stopping are 'relentless'.", "relentless"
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
        ),
        ReadingQ(
            "The Empty Manor", "Fiction",
            "A thin curtain of cobwebs draped the staircase, and the grandfather clock stood frozen in stubborn silence.",
            "What mood does the phrase 'stubborn silence' create?", "Still, uncanny, and slightly tense",
            listOf("Cheerful and bustling", "Hilarious and playful", "Loud and chaotic"),
            "Domain 2g: calling the silence 'stubborn' makes the quiet feel heavy and unsettling.", "stubborn silence"
        ),
        ReadingQ(
            "Dawn on the Moors", "Fiction",
            "Golden ribbons of sunlight spilled gently across the heather, coaxing sleepy skylarks into song.",
            "What impression does the verb 'coaxing' give about the morning light?", "It feels warm, gentle, and encouraging",
            listOf("It feels harsh and blinding", "It feels freezing and stormy", "It feels frightening and loud"),
            "'Coaxing' suggests a soft, gentle encouragement rather than harsh glare.", "coaxing"
        ),
        ReadingQ(
            "The Approaching Gale", "Fiction",
            "Dark storm clouds marched relentlessly across the bay, swallowing the distant lighthouse in grey mist.",
            "Why did the author use the verb 'swallowing'?", "To make the storm seem vast and overpowering",
            listOf("To show the lighthouse was delicious", "To suggest the mist was tiny", "To show the sky was clear"),
            "Domain 2g: 'swallowing' makes the mist feel huge and all-consuming.", "swallowing"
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
                passageCard = card,
                actionCue = "Tap MATCHING word"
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
        ),
        ReadingQ(
            "The Broken Model", "Story",
            "Sam stared at the snapped cardboard wing of his rocket. His shoulders drooped and a big sigh escaped.",
            "How is Sam feeling?", "Disappointed",
            listOf("Proud", "Delighted", "Amused"),
            "Drooping shoulders and a big sigh over a broken model show disappointment."
        ),
        ReadingQ(
            "First Place", "Story",
            "Zara stood tall on the stage, clutching her shiny spelling certificate while her family clapped loudly.",
            "How does Zara feel right now?", "Proud",
            listOf("Jealous", "Terrified", "Sleepy"),
            "Standing tall and clutching her certificate while family claps shows pride!"
        ),
        ReadingQ(
            "The Strange Shadow", "Story",
            "Ben pulled his duvet right up to his chin and listened closely to the owl hooting outside his window.",
            "How is Ben feeling?", "A little scared",
            listOf("Very hungry", "Overjoyed", "Impatient for school"),
            "Pulling the duvet up to his chin at night-time sounds shows he feels a little scared."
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
        ),
        ReadingQ(
            "The Wobbling Stack", "Story",
            "Oliver balanced an eighth teacup on top of the leaning tray as the excited puppy bounded straight towards his knees.",
            "What is most likely to happen next?", "The stack of teacups will wobble and spill",
            listOf("The puppy will make a cup of tea", "The teacups will float into the sky", "Oliver will climb onto the roof"),
            "A leaning stack plus a bounding puppy strongly hints at a crash or spill!"
        ),
        ReadingQ(
            "The Glowing Oven", "Story",
            "A delicious smell of cinnamon filled the kitchen, and the oven timer began to ping loudly.",
            "What will happen next?", "Someone will put on oven gloves to take the baking out",
            listOf("They will turn the freezer on", "They will mow the lawn", "They will pack snowballs"),
            "The pinging timer and warm cinnamon smell predict taking freshly baked treats out."
        ),
        ReadingQ(
            "At the Starting Line", "Story",
            "All six runners bent down into their starting blocks as the referee raised the whistle to her lips.",
            "What is about to happen next?", "The whistle will blow and the race will start",
            listOf("Everyone will sit down for lunch", "The runners will walk home", "It will start snowing indoors"),
            "Runners in blocks and a raised whistle signal the race is about to begin!"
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
        ),
        ReadingQ(
            "The Extra Practice", "Story",
            "Long after the rest of the squad had gone home, Priya stayed on the pitch practising free kicks until the floodlights clicked off.",
            "What does this reveal about Priya?", "She is dedicated and determined",
            listOf("She dislikes playing football", "She forgot where she lived", "She was frightened of the coach"),
            "Staying behind to practise until the lights switch off shows real determination!"
        ),
        ReadingQ(
            "The Mystery Note", "Story",
            "Every morning, a fresh bunch of wildflowers appeared on Mrs Khan's doorstep, and down the lane young Freddie hurried away whistling with grass stains on his knees.",
            "What can you infer from these clues?", "Freddie has been secretly leaving flowers for Mrs Khan",
            listOf("Freddie was stealing Mrs Khan's garden tools", "Wind blew the flowers off a lorry", "Mrs Khan planted flowers on the road"),
            "Grass stains on Freddie's knees while hurrying away link him to picking and leaving the wildflowers."
        ),
        ReadingQ(
            "The Quiet Library", "Story",
            "Mr Patel tapped the 'Quiet Please' sign gently and raised one eyebrow at the two giggling boys in the corner.",
            "Why did Mr Patel tap the sign and raise an eyebrow?", "To remind the boys silently to lower their voices",
            listOf("To invite them to sing louder", "To ask them to paint the wall", "Because he could not read the sign"),
            "Tapping a 'Quiet Please' sign gives a polite silent reminder to stop giggling."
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
        ),
        ReadingQ(
            "Edinburgh Castle", "Guide",
            "Perched on Castle Rock, Edinburgh Castle welcomes over two million visitors each year. Everyone agrees that its views across Scotland are the finest in Britain.",
            "Which statement is an OPINION?", "Its views are the finest in Britain",
            listOf("Edinburgh Castle sits on Castle Rock", "It welcomes over two million visitors each year", "Edinburgh Castle is in Scotland"),
            "Calling views 'the finest' is a personal judgement (opinion), not a measurable fact."
        ),
        ReadingQ(
            "Garden Birds", "Article",
            "Blue tits weigh around eleven grams and lay up to twelve eggs in spring. They are surely the most charming little visitors to any British garden.",
            "Which statement is a FACT?", "Blue tits weigh around eleven grams",
            listOf("Blue tits are the most charming visitors", "Spring is the best season", "Gardens look boring without blue tits"),
            "Weight ('around eleven grams') is a scientific fact that can be measured!"
        ),
        ReadingQ(
            "Train Travel", "Leaflet",
            "The Flying Scotsman locomotive was built in Doncaster in 1923. Nothing on Earth could ever be more thrilling than riding behind a steam engine.",
            "Which statement is an OPINION?", "Nothing is more thrilling than riding behind a steam engine",
            listOf("The Flying Scotsman was built in Doncaster", "It was built in 1923", "It is a steam locomotive"),
            "'More thrilling' expresses a personal feeling — that is an opinion!"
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
        ),
        ReadingQ(
            "The Unopened Letter", "Fiction",
            "Arthur turned the cream envelope over three times without breaking its wax seal, then tucked it beneath a heavy stack of maps and stared out at the rain.",
            "What can we infer about how Arthur feels about the letter?", "He is anxious or dreading what it might say",
            listOf("He cannot wait to celebrate its good news", "He didn't notice the envelope on his desk", "He is eager to reply immediately"),
            "Hesitating to open it and hiding it under maps strongly suggests worry or dread."
        ),
        ReadingQ(
            "The Tarnished Compass", "Fiction",
            "Although the brass rim was dented from decades at sea, Captain Rose polished the compass glass every single evening before placing it carefully beside her bunk.",
            "What does this suggest about the compass?", "It holds deep sentimental value to Captain Rose",
            listOf("She plans to throw it away tomorrow", "She has never taken it on a voyage", "It is brand new from a shop"),
            "Polishing a dented, decades-old compass every night shows she treasures it deeply."
        ),
        ReadingQ(
            "The Silent Dining Hall", "Fiction",
            "Half-eaten crusts still rested on wooden trenchers, and a single pewter goblet lay on its side beside a still-warm hearth, yet not a soul answered our call.",
            "What does the evidence imply happened here?", "The people left very suddenly in a hurry",
            listOf("Nobody has lived in the hall for a century", "Everyone finished a tidy feast and cleaned up", "A baker is currently kneading dough"),
            "Half-eaten food, an overturned goblet, and a warm hearth imply a hasty, sudden departure!"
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
        listOf("Wash your hands", "Eat your lunch"),
        listOf("Brush your teeth", "Climb into bed"),
        listOf("Open the storybook", "Read the first page")
    )
    private val storySequences = listOf(
        listOf("Plant the sunflower seed", "Water the soil gently", "A tall yellow flower blooms"),
        listOf("Mix flour, butter and sugar", "Bake the scones in the oven", "Spread jam on warm scones"),
        listOf("Dark storm clouds gather", "Heavy rain splashes the pond", "A bright rainbow appears"),
        listOf("Put on muddy football boots", "Score a winning goal", "Lift the shiny trophy"),
        listOf("Pack a compass and map", "Hike up the grassy hill", "Admire the view from the peak"),
        listOf("Caterpillar eats green leaves", "It spins a cosy chrysalis", "A bright butterfly emerges")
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
        ),
        ReadingQ(
            "Earthworms at Work", "Science",
            "As earthworms tunnel beneath lawns and fields, they pull fallen leaves underground and loosen packed soil. Their tunnels let rainwater and air reach plant roots easily.",
            "Which heading BEST fits this paragraph?", "How Earthworms Improve the Soil",
            listOf("Animals That Live in Trees", "Why Rain Falls in Winter", "Different Types of Garden Spades"),
            "Every sentence describes how earthworms make soil healthier for plants."
        ),
        ReadingQ(
            "Cycling to School", "Article",
            "Cycling to school gives children a lively burst of morning exercise and cuts traffic outside the school gates. Fewer idling cars also keep playground air cleaner.",
            "What is the main message of this paragraph?", "Cycling to school benefits health and air quality",
            listOf("How to repair a punctured tyre", "The history of bicycle wheels", "Why cars travel on motorways"),
            "The paragraph summarises the health and environmental benefits of cycling."
        ),
        ReadingQ(
            "Solar Power", "Science",
            "Solar panels on rooftops capture daylight and convert it quietly into electricity. Because sunlight is renewable, solar energy produces power without burning fossil fuels.",
            "Which title BEST summarises this extract?", "Clean Electricity From Sunlight",
            listOf("How to Paint a Roof", "The Coldest Planets in Space", "Why Nights Are Longer in Winter"),
            "The extract focuses on how solar panels generate clean, renewable electricity."
        )
    )
    private val nonFictionFeatures = listOf(
        Triple("Where in a non-fiction book would you look up the meaning of a bold technical word?", "Glossary", listOf("Index", "Blurb", "Caption")),
        Triple("What is the short line of text underneath a photograph called?", "Caption", listOf("Subheading", "Glossary", "Title page")),
        Triple("Which feature at the BACK of a book lists topics alphabetically with page numbers?", "Index", listOf("Contents page", "Glossary", "Subheading")),
        Triple("What breaks a long information page into clear smaller sections?", "Subheadings", listOf("Speech marks", "Rhyme schemes", "Cliffhangers")),
        Triple("Which page at the FRONT of a book lists chapters in order with their starting page?", "Contents page", listOf("Index", "Glossary", "Blurb")),
        Triple("What is the short summary on the BACK cover designed to make readers pick up the book?", "Blurb", listOf("Index", "Caption", "Heading")),
        Triple("Which visual feature uses arrows and short labels to explain parts of a machine or plant?", "Labelled diagram", listOf("Contents page", "Glossary", "Dialogue"))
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
        ),
        ReadingQ(
            "Giant Pumpkin Wins Show!", "News",
            "Yesterday, local gardener Mrs Evans stunned judges at the Yorkshire Autumn Fair with a record-breaking 92-kilogram pumpkin.",
            "What type of text is this?", "Newspaper report",
            listOf("Recipe instructions", "Fairy tale", "Persuasive poster"),
            "A snappy headline, past-tense facts (who, what, where, when) mark a newspaper report!"
        ),
        ReadingQ(
            "Friday 14th October", "Diary",
            "Dear Diary, I still cannot believe we spotted a wild otter beside the bridge today! My heart was thumping so fast!",
            "What type of text is this?", "Diary entry",
            listOf("Science textbook", "Formal complaint", "Instruction manual"),
            "First-person personal feelings ('I', 'My heart') and 'Dear Diary' mark a diary entry."
        ),
        ReadingQ(
            "Why Volcanoes Erupt", "Reference",
            "Deep beneath Earth's crust, intense heat melts rock into magma. When pressure builds, magma pushes upward through cracks and erupts as lava.",
            "What is the author's main purpose here?", "To explain how something happens",
            listOf("To advertise holidays", "To entertain with jokes", "To give cooking instructions"),
            "Cause-and-effect language ('When pressure builds...') identifies an explanation text!"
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
        ),
        ReadingQ(
            "City vs Countryside", "Comparison",
            "Living in a city puts museums, trains, and busy shops within walking distance, though streets can feel noisy. Countryside villages offer peaceful meadows and starry skies, yet buses run far less often.",
            "What key trade-off does the extract highlight?", "Cities offer convenience with noise; villages offer peace with fewer buses",
            listOf("Cities have no museums and villages have no grass", "Both places have identical bus timetables", "Only villages have starry skies in summer"),
            "Domain 2h: notice how the text balances pros and cons of both settings."
        ),
        ReadingQ(
            "Saving the Red Squirrel", "Conservation",
            "Red squirrels once thrived across Britain, but habitat loss and competition from grey squirrels reduced their numbers sharply. Today, planting native pinewoods helps protect remaining red squirrel strongholds.",
            "Which sentence BEST summarises the whole extract?", "Red squirrels declined, so woodland projects now help protect them",
            listOf("Grey squirrels only live in Scotland", "Red squirrels prefer busy city roads", "Pinewoods stopped growing in Britain"),
            "A complete summary captures both the problem (decline) and the solution (woodland protection)."
        ),
        ReadingQ(
            "Two Explorers", "Comparison",
            "While Captain Ward carefully charted every reef before advancing, his rival Captain Drake relied on instinct and raced through uncharted straits at full sail.",
            "How did the two captains' methods contrast?", "Ward was cautious and methodical; Drake was bold and risk-taking",
            listOf("Both refused to leave harbour", "Ward raced recklessly; Drake drew maps", "Neither captain owned a ship"),
            "Domain 2h: 'carefully charted' contrasts directly with 'relied on instinct and raced'."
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
