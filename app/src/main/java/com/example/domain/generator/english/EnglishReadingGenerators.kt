package com.example.domain.generator.english

import com.example.domain.generator.english.EnglishGenHelpers.nextId
import com.example.domain.generator.english.EnglishGenHelpers.pickPhased
import com.example.domain.generator.english.EnglishGenHelpers.sentenceBuilderQuestion
import com.example.domain.generator.english.EnglishGenHelpers.tapWordQuestion
import com.example.domain.generator.english.EnglishGenHelpers.uniqueChoices
import com.example.domain.model.EnglishVisual
import com.example.domain.model.InputMode
import com.example.domain.model.MathQuestion
import kotlin.random.Random

/**
 * Strand 6: Reading Comprehension (UK KS1 & KS2 Reading Content Domains 1a–1e / 2a–2h).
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
    // Ordered easy -> hard: 1-sentence direct retrieval (9) -> 2-sentence retrieval with extra details (9)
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
        ),
        ReadingQ(
            "Max's Yellow Bus", "Story",
            "Max rode the big yellow bus to school.",
            "How did Max travel to school?", "By yellow bus",
            listOf("By red train", "On a blue bike", "In a green boat"),
            "The story says Max 'rode the big yellow bus to school'."
        ),
        ReadingQ(
            "The Tiny Ant", "Story",
            "A tiny black ant carried a crumb up the log.",
            "What did the ant carry?", "A crumb",
            listOf("A pebble", "A feather", "A button"),
            "The sentence says the ant 'carried a crumb up the log'."
        ),
        ReadingQ(
            "Nora's Kite", "Story",
            "Nora flew her bright pink kite in the park.",
            "Where did Nora fly her kite?", "In the park",
            listOf("In the kitchen", "On the bus", "In the shed"),
            "The sentence tells us Nora flew her kite 'in the park'."
        ),
        ReadingQ(
            "The Hungry Dog", "Story",
            "Bruno the dog ate two crunchy biscuits after his walk.",
            "How many biscuits did Bruno eat?", "Two",
            listOf("Five", "Ten", "One"),
            "The sentence says Bruno 'ate two crunchy biscuits'."
        )
    )
    private val retrievalL1 = listOf(
        ReadingQ(
            "Ruby's New Scooter", "Story",
            "Ruby zoomed down the garden path on her turquoise scooter while her puppy Patch trotted behind her.",
            "What is Ruby's puppy called?", "Patch",
            listOf("Biscuit", "Milo", "Bruno"),
            "The sentence says 'her puppy Patch trotted behind her'."
        ),
        ReadingQ(
            "The Bakery Window", "Story",
            "Every Tuesday morning, Mr Green bakes warm ginger scones and arranges them on a silver tray by the window.",
            "What does Mr Green bake on Tuesday mornings?", "Warm ginger scones",
            listOf("Chocolate cupcakes", "Cheese sandwiches", "Apple pies"),
            "The text tells us he 'bakes warm ginger scones'."
        ),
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
        ),
        ReadingQ(
            "The Rainy Library Visit", "Story",
            "When rain tapped on the library roof, Tariq borrowed two dinosaur books and a shiny comic about space.",
            "How many dinosaur books did Tariq borrow?", "Two",
            listOf("Four", "One", "Six"),
            "The passage tells us Tariq 'borrowed two dinosaur books'."
        ),
        ReadingQ(
            "Theo's Shell Collection", "Story",
            "During a trip to Cornwall, Theo collected seven striped shells and kept them inside an old blue biscuit tin.",
            "Where did Theo keep his shells?", "Inside an old blue biscuit tin",
            listOf("In his school rucksack", "Under his pillow", "On the kitchen table"),
            "The story says he 'kept them inside an old blue biscuit tin'."
        ),
        ReadingQ(
            "Poppy's Lost Wellies", "Story",
            "Poppy looked under the stairs and behind the sofa for her yellow wellies. At last, she found them sitting by the back door!",
            "Where were Poppy's yellow wellies?", "By the back door",
            listOf("Under the stairs", "Behind the sofa", "In her bedroom"),
            "At the end, she found them 'sitting by the back door'."
        )
    )
    private val retrievalL1All = retrievalL1Easy + retrievalL1

    // Ordered easy -> hard: direct single-fact recall -> negation & multi-sentence True/False checks
    private val retrievalL2 = listOf(
        ReadingQ(
            "Honeybees", "Fact Card",
            "Worker honeybees visit hundreds of flowers each day to collect sweet nectar. Back at the hive, they turn the nectar into golden honey.",
            "What do worker bees collect from flowers?", "Sweet nectar",
            listOf("Dry oak leaves", "Tiny raindrops", "Rough tree bark"),
            "The text states worker honeybees collect 'sweet nectar'."
        ),
        ReadingQ(
            "British Badgers", "Fact Card",
            "Badgers live underground in large family tunnels called setts. They use their strong front claws to dig out earthworms and beetles at dusk.",
            "What is a badger's underground home called?", "A sett",
            listOf("A drey", "A nest", "A hive"),
            "The fact card states: 'large family tunnels called setts'."
        ),
        ReadingQ(
            "Red Buses of London", "Fact Card",
            "Double-decker buses have carried passengers around London for over a hundred years. Many modern London buses are electric to keep the city air cleaner.",
            "True or False: Some modern London buses run on electricity.", "True",
            listOf("False"),
            "True! The passage states 'Many modern London buses are electric'."
        ),
        ReadingQ(
            "Sea Otters", "Fact Card",
            "Sea otters often float on their backs to eat shellfish. To stop drifting away while sleeping, they sometimes hold paws or wrap themselves in giant kelp.",
            "True or False: Sea otters sleep high up in pine trees.", "False",
            listOf("True"),
            "False! Sea otters float on water and wrap themselves in kelp while sleeping."
        ),
        ReadingQ(
            "Hedgehog Facts", "Fact Card",
            "Hedgehogs are nocturnal mammals, which means they wake up at night to hunt for slugs and beetles. In winter, they hibernate in cosy piles of dry leaves.",
            "True or False: Hedgehogs hunt during the sunny afternoon.", "False",
            listOf("True"),
            "False! The fact card explains hedgehogs are nocturnal and wake up at night."
        ),
        ReadingQ(
            "Red Postboxes", "Fact Card",
            "British pillar boxes have been painted bright red since 1874 so people can spot them easily in foggy weather. Each box carries the royal cypher of the monarch on the throne when it was made.",
            "Why were British pillar boxes painted bright red?", "So people can spot them easily",
            listOf("Because red paint cost nothing", "To match shiny red orchard apples", "To warn nesting birds far away"),
            "The card explains they were painted red 'so people can spot them easily in foggy weather'."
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
        ),
        ReadingQ(
            "Ladybirds in the Garden", "Fact Card",
            "A single ladybird can eat dozens of tiny greenfly in one day, making it a gardener's best helper. Not all ladybirds have seven spots — some have two, ten, or even twenty-two!",
            "True or False: Every ladybird has exactly seven spots.", "False",
            listOf("True"),
            "False! The text states 'some have two, ten, or even twenty-two!'"
        )
    )

    // Ordered easy -> hard: shorter direct science/history -> denser multi-number/place scanning
    private val retrievalL3 = listOf(
        ReadingQ(
            "How Plants Make Food", "Science",
            "Green plants make their own food through photosynthesis. Their leaves absorb sunlight and carbon dioxide from the air, while roots draw up water from the soil.",
            "Which part of the plant draws up water from the soil?", "The roots",
            listOf("The petals", "The bark", "The seeds"),
            "The science extract states: 'roots draw up water from the soil'."
        ),
        ReadingQ(
            "Magnets and Poles", "Science",
            "Every bar magnet has a north pole and a south pole. Opposite poles attract and pull together, whereas two poles of the same kind repel and push each other apart.",
            "What happens when two north poles are brought close together?", "They repel and push each other apart",
            listOf("They snap and stick tightly together", "They melt into hot liquid metal quickly", "They lose all magnetic pull immediately"),
            "The text states: 'two poles of the same kind repel and push each other apart'."
        ),
        ReadingQ(
            "The Water Cycle", "Science",
            "When the Sun warms oceans and lakes, water evaporates into invisible vapour and rises into the sky. High up, the cool air makes it condense into tiny droplets that form clouds.",
            "What happens when water vapour cools high in the sky?", "It condenses into tiny droplets forming clouds",
            listOf("It freezes into giant solid glaciers instantly", "It sinks straight down into the deep muddy soil", "It turns directly into warm salty ocean water"),
            "The passage explains cool air 'makes it condense into tiny droplets that form clouds'."
        ),
        ReadingQ(
            "Roman Roads in Britain", "History",
            "Nearly 2,000 years ago, Roman soldiers built straight, stone-paved roads across Britain so armies and messengers could travel rapidly in any weather. Some modern UK roads, like Watling Street, still follow those ancient routes.",
            "Why did the Romans build straight stone roads?", "So soldiers and messengers could travel rapidly",
            listOf("To decorate quiet countryside villages neatly", "To race fast wooden chariots for public sport", "To keep wandering sheep off the steep green hills"),
            "The text states they built them 'so armies and messengers could travel rapidly'."
        ),
        ReadingQ(
            "Ancient Egyptian Papyrus", "History",
            "Over 4,000 years ago, Ancient Egyptians made sheets for writing from papyrus reeds that grew along the River Nile. Scribes used reed brushes dipped in black soot ink to record harvests and stories.",
            "What did Ancient Egyptians use to make writing sheets?", "Papyrus reeds from the River Nile",
            listOf("Thick oak bark from forest trees", "Fine woven wool from mountain sheep", "Flat baked clay tiles from old roofs"),
            "The passage says they made sheets 'from papyrus reeds that grew along the River Nile'."
        ),
        ReadingQ(
            "Mary Anning's Fossils", "History",
            "Growing up in Lyme Regis in Dorset, Mary Anning searched the crumbling sea cliffs after winter storms. At just twelve years old, she and her brother uncovered the first complete fossil of an Ichthyosaur.",
            "Where did Mary Anning search for fossils?", "Along the crumbling sea cliffs of Lyme Regis",
            listOf("Inside quiet history museums in central London", "High at the top of snowy Scottish mountain peaks", "Deep inside an old underground Yorkshire coal mine"),
            "The passage states she 'searched the crumbling sea cliffs' in Lyme Regis."
        ),
        ReadingQ(
            "The River Severn", "Geography",
            "Rising in the Cambrian Mountains of mid-Wales, the River Severn is the longest river in Great Britain at 220 miles. It flows through Shrewsbury, Worcester, and Gloucester before meeting the Bristol Channel.",
            "Where does the River Severn begin?", "In the Cambrian Mountains of mid-Wales",
            listOf("High up in the cold Scottish Highlands", "Where it joins the wide Bristol Channel", "Near the arches of busy London Bridge"),
            "The opening phrase states: 'Rising in the Cambrian Mountains of mid-Wales'."
        ),
        ReadingQ(
            "Stonehenge", "History",
            "Standing on Salisbury Plain in Wiltshire, Stonehenge was built in stages starting around 5,000 years ago. Its smaller bluestones were transported more than 140 miles from the Preseli Hills in Wales.",
            "Where did Stonehenge's smaller bluestones come from?", "The Preseli Hills in Wales",
            listOf("The White Cliffs of Dover", "The Lake District valleys", "Yorkshire limestone quarries"),
            "The extract tells us they 'were transported more than 140 miles from the Preseli Hills in Wales'."
        ),
        ReadingQ(
            "Hadrian's Wall", "History",
            "Built in AD 122 across northern England, Hadrian's Wall stretched 73 miles from the River Tyne to the Solway Firth. Roman soldiers lived in forts and milecastles along its length.",
            "How long was Hadrian's Wall?", "73 miles",
            listOf("122 miles", "15 miles", "200 miles"),
            "Scan the numbers carefully: AD 122 was the year, and the wall stretched '73 miles'."
        )
    )

    // Ordered easy -> hard: single-fact extraction -> competing numbers & dates scanning
    private val retrievalL4 = listOf(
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
        ),
        ReadingQ(
            "Red Kites of the Chilterns", "Wildlife",
            "Once driven close to extinction in England, red kites were reintroduced to the Chiltern Hills in 1989. Recognisable by their forked reddish-brown tails, these graceful scavengers now glide effortlessly above motorways and farmland.",
            "Which body feature makes a red kite easy to recognise?", "Its forked reddish-brown tail",
            listOf("Its bright blue crest", "Its webbed white feet", "Its short rounded beak"),
            "The text says they are 'Recognisable by their forked reddish-brown tails'."
        ),
        ReadingQ(
            "The Giant's Causeway", "Geography",
            "Along the County Antrim coast of Northern Ireland lie roughly 40,000 interlocking basalt columns formed by cooling volcanic lava around 60 million years ago. Most columns are hexagonal, though some have four, five, or seven sides.",
            "What rock formed the interlocking columns of the Giant's Causeway?", "Basalt from cooling volcanic lava",
            listOf("Chalk from ancient shells", "Sandstone from river beds", "Limestone from coral reefs"),
            "The passage specifies 'interlocking basalt columns formed by cooling volcanic lava'."
        ),
        ReadingQ(
            "Anglo-Saxon Sutton Hoo", "History",
            "In 1939, archaeologist Basil Brown uncovered an Anglo-Saxon ship burial at Sutton Hoo in Suffolk. Inside the 27-metre wooden ship lay an ornate iron helmet, gold belt buckle, and silver bowls from across Europe.",
            "Who uncovered the ship burial at Sutton Hoo?", "Basil Brown",
            listOf("Howard Carter", "Mary Anning", "King Alfred"),
            "The first sentence states: 'archaeologist Basil Brown uncovered an Anglo-Saxon ship burial'."
        ),
        ReadingQ(
            "The Thames Barrier", "Geography",
            "Completed in 1984 across the River Thames in east London, the Thames Barrier consists of ten massive steel gates. Each of the four main gates stands five storeys tall and can be raised in just fifteen minutes to protect London from tidal surges.",
            "How quickly can the four main gates be raised?", "In fifteen minutes",
            listOf("In ten hours", "In five minutes", "In four days"),
            "Exact detail from the text: 'can be raised in just fifteen minutes'."
        ),
        ReadingQ(
            "Snowdonia National Park", "Geography",
            "Yr Wyddfa (Snowdon) is the highest peak in Wales at 1,085 metres. Visitors can hike up one of six main footpaths or ride the historic mountain railway, which opened in 1896 from Llanberis.",
            "In which year did the Snowdon Mountain Railway open?", "1896",
            listOf("1085", "1906", "1869"),
            "The passage specifies the mountain railway 'opened in 1896'."
        ),
        ReadingQ(
            "Florence Nightingale", "Biography",
            "During the Crimean War in 1854, Florence Nightingale travelled to Scutari hospital with thirty-eight trained nurses. By insisting on clean bedding, fresh air, and handwashing, she dramatically cut hospital infection rates.",
            "How many nurses travelled with Florence Nightingale to Scutari?", "Thirty-eight",
            listOf("Eighteen", "Fifty-four", "Twelve"),
            "Scan carefully: 1854 is the year; she travelled 'with thirty-eight trained nurses'."
        ),
        ReadingQ(
            "Grace Darling's Rescue", "Biography",
            "During a ferocious storm in September 1838, the steamship Forfarshire crashed onto rocks off the Northumberland coast. At dawn, twenty-two-year-old Grace Darling and her lighthouse-keeper father rowed a heavy wooden coble through towering waves to rescue nine survivors.",
            "How many survivors did Grace Darling and her father rescue?", "Nine",
            listOf("Twenty-two", "Eighteen", "Four"),
            "Scan the numbers carefully: she was 22 years old in 1838, and they rescued 'nine survivors'."
        )
    )

    // Ordered easy -> hard: single-target precision -> dense multi-number/place distractor passages
    private val retrievalL5 = listOf(
        ReadingQ(
            "The Glasshouse Observatory", "Fiction",
            "Every Thursday before dusk, Professor Finch unlocked the brass latch of the rooftop conservatory. Inside, forty-two rare orchids thrived beneath misting jets set precisely to twenty-four degrees.",
            "According to the extract, which exact day did Professor Finch visit the conservatory?", "Thursday",
            listOf("Tuesday", "Friday", "Every morning"),
            "Exact evidence in the first sentence: 'Every Thursday before dusk'."
        ),
        ReadingQ(
            "Bletchley Park", "History",
            "During the Second World War, more than 9,000 mathematicians, linguists, and engineers worked in secrecy at Bletchley Park in Buckinghamshire. Operating in numbered wooden huts, teams decoded encrypted messages vital to Allied convoys.",
            "In which county was Bletchley Park located?", "Buckinghamshire",
            listOf("Oxfordshire", "Yorkshire", "Cambridgeshire"),
            "Exact evidence in sentence one: 'at Bletchley Park in Buckinghamshire'."
        ),
        ReadingQ(
            "Antarctic Emperor Penguins", "Non-Fiction",
            "Unlike most birds, Emperor penguins breed during the bitter Antarctic winter. After the female lays a single egg, the male balances it on his feet beneath a warm brood pouch for roughly sixty-five days without eating.",
            "For roughly how many days does the male balance the egg?", "Sixty-five days",
            listOf("Thirty days", "One hundred days", "Fourteen days"),
            "The extract gives the exact figure: 'for roughly sixty-five days'."
        ),
        ReadingQ(
            "Deep-Sea Bioluminescence", "Science",
            "Below 200 metres in the ocean's twilight zone, sunlight barely penetrates. Over three-quarters of deep-sea creatures create their own light through a chemical reaction called bioluminescence to attract prey or confuse predators.",
            "At what depth does the ocean's twilight zone begin?", "Below 200 metres",
            listOf("Below 20 metres", "Below 2,000 metres", "Below 75 metres"),
            "Exact evidence from line one: 'Below 200 metres in the ocean's twilight zone'."
        ),
        ReadingQ(
            "The Clocktower Ledger", "Fiction",
            "Caretaker Briggs climbed all 114 spiral steps before dawn, carrying a tin of olive oil and a woollen rag. Only when the pendulum swung silently past four o'clock did he wind the great iron drum.",
            "How many spiral steps did Caretaker Briggs climb?", "114",
            listOf("140", "40", "104"),
            "Check the exact number in the opening line: 'climbed all 114 spiral steps'."
        ),
        ReadingQ(
            "Migration of the Arctic Tern", "Science",
            "Weighing barely 100 grams, the Arctic tern completes the longest migration of any known animal. Each year it flies roughly 44,000 miles round-trip between its Arctic breeding grounds and Antarctic pack ice, experiencing two summers annually.",
            "Roughly how far is the Arctic tern's annual round-trip?", "44,000 miles",
            listOf("100 miles", "4,400 miles", "14,000 miles"),
            "Exact figure in the text: 'roughly 44,000 miles round-trip'."
        ),
        ReadingQ(
            "The Royal Observatory", "History",
            "Founded in Greenwich in 1675, the Royal Observatory became home to the Prime Meridian — zero degrees longitude. Every afternoon at 1 p.m. since 1833, a bright red time ball drops from its roof so ships on the Thames could set their chronometers.",
            "At what exact time does the red time ball drop each day?", "1 p.m.",
            listOf("12 noon", "6 p.m.", "8 a.m."),
            "The passage specifies: 'Every afternoon at 1 p.m. since 1833'."
        ),
        ReadingQ(
            "The Botanical Expedition", "Fiction",
            "Before boarding the brigantine Endeavour at Plymouth, botanist Dr Linwood packed thirty-six linen presses, three glass phials of distilled water, and a leather-bound sketchbook watermarked in Bristol.",
            "From which port did Dr Linwood board the Endeavour?", "Plymouth",
            listOf("Bristol", "Greenwich", "Portsmouth"),
            "Scan carefully: the sketchbook was watermarked in Bristol, but she boarded 'at Plymouth'."
        ),
        ReadingQ(
            "The Forth Bridge", "Engineering",
            "Opened on 4th March 1890 across the Firth of Forth in Scotland, this crimson cantilever railway bridge spans 2,467 metres and required 54,000 tonnes of steel. For decades, repainting its ironwork was famed as an endless job.",
            "How many tonnes of steel were needed to build the Forth Bridge?", "54,000 tonnes",
            listOf("2,467 tonnes", "1,890 tonnes", "40,000 tonnes"),
            "Watch out for the distractor numbers: 2,467 is its length in metres, and it needed '54,000 tonnes of steel'."
        )
    )

    fun generateReadingRetrieval(level: Int, scale: Double, rng: Random): MathQuestion {
        val picked = pickPhased(
            when (level) {
                1 -> retrievalL1All
                2 -> retrievalL2
                3 -> retrievalL3
                4 -> retrievalL4
                else -> retrievalL5
            },
            scale,
            rng
        )
        val item = picked.value
        val isTrueFalse = item.distractors.size == 1 && (item.answer == "True" || item.answer == "False")
        val genericPrompt = when {
            isTrueFalse -> "Read the text and decide True or False"
            level == 1 -> "Read the short story and find the detail"
            level == 2 -> "Read the passage and find the fact"
            level == 3 -> "Read the fact card and find the detail"
            level == 4 -> "Read the non-fiction extract and answer"
            else -> "Read the text and locate the evidence"
        }
        return MathQuestion(
            id = nextId("eng_reading_retrieval"),
            categoryId = "eng_reading_retrieval",
            level = level,
            relativeScale = picked.scale,
            prompt = genericPrompt,
            focusText = item.prompt,
            englishVisual = EnglishVisual.ReadingPassageCard(item.title, item.genre, item.passage),
            inputMode = InputMode.MULTIPLE_CHOICE,
            correctAnswer = item.answer,
            choices = uniqueChoices(item.answer, item.distractors, if (item.distractors.size == 1) 2 else 4, rng),
            explanation = item.explanation,
            speechText = item.passage
        )
    }

    // 32. Vocabulary in Context (1a / 2a / 2g)
    // Ordered easy -> hard: transparent concrete clues -> subtler descriptive words
    private val vocabL1 = listOf(
        ReadingQ(
            "The Cosy Burrow", "Story",
            "Badger swept his cosy burrow and lit a warm lantern before the rain started.",
            "What does 'cosy' mean in this story?", "Warm and comfortable",
            listOf("Cold and very muddy", "Huge and completely empty", "Noisy and dazzlingly bright"),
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
            "The Weary Hiker", "Story",
            "After walking up three steep hills, the weary hiker sat down and yawned.",
            "What does 'weary' mean in this story?", "Very tired",
            listOf("Keen to run", "Soaking wet", "Full of joy"),
            "Sitting down and yawning after three steep hills tells us 'weary' means very tired.", "weary"
        ),
        ReadingQ(
            "A Generous Squirrel", "Story",
            "The generous squirrel shared half of his acorn pile with his hungry neighbour.",
            "What does 'generous' mean here?", "Kind and happy to share",
            listOf("Greedy and quite selfish", "Scared of loud rustling", "Fast at climbing high trees"),
            "Sharing half of his acorn pile shows 'generous' means happy to share!", "generous"
        ),
        ReadingQ(
            "The Splendid Cake", "Story",
            "Gran baked a splendid birthday cake topped with strawberries and golden ribbons.",
            "What does 'splendid' mean in this sentence?", "Wonderful and impressive",
            listOf("Burnt, dry, and crumbly", "Soggy, grey, and tasteless", "Tiny, wrinkled, and sour"),
            "Decorating a birthday cake with strawberries and ribbons shows 'splendid' means wonderful!", "splendid"
        ),
        ReadingQ(
            "The Curious Otter", "Story",
            "The curious otter poked his nose into every reed tuft to see what was hiding inside.",
            "What does 'curious' mean here?", "Eager to explore and find out",
            listOf("Fast asleep under the willow", "Very frightened of deep water", "Unable to swim in the river"),
            "Poking his nose into every reed tuft to see what is inside shows 'curious' means eager to know!", "curious"
        ),
        ReadingQ(
            "The Glimmering Pond", "Story",
            "Under the summer sunshine, the calm water was glimmering like tiny silver stars.",
            "What does 'glimmering' mean?", "Shining softly",
            listOf("Freezing solid", "Splashing loudly", "Turning muddy"),
            "Comparing it to 'tiny silver stars' shows 'glimmering' means shining softly.", "glimmering"
        ),
        ReadingQ(
            "The Timid Mouse", "Story",
            "The timid little mouse hid behind the teapot whenever anyone stepped into the pantry.",
            "What does 'timid' mean here?", "Shy and easily frightened",
            listOf("Loud and very boastful", "Giant and extremely heavy", "Angry, fierce, and bold"),
            "Hiding behind the teapot whenever someone enters shows 'timid' means shy or nervous.", "timid"
        ),
        ReadingQ(
            "The Drizzling Afternoon", "Story",
            "A light, drizzling rain spotted the windowpanes as the children pulled on their waterproof coats.",
            "What does 'drizzling' describe?", "Fine, light rainfall",
            listOf("Heavy, icy hailstones", "Bright summer sunshine", "Loud, booming thunder"),
            "The clue 'light... rain spotted the windowpanes' shows 'drizzling' means fine, light rain.", "drizzling"
        )
    )
    // Ordered easy -> hard: clear physical clues -> rarer Tier-2 adjectives
    private val vocabL2 = listOf(
        ReadingQ(
            "The Attic Chest", "Mystery",
            "Inside the dusty chest lay a fragile glass teacup wrapped carefully in thick wool so it would not shatter.",
            "What does 'fragile' mean here?", "Easily broken",
            listOf("Made of iron", "Brand new today", "Heavy and solid"),
            "Wrapping it in wool 'so it would not shatter' tells us 'fragile' means easily broken.", "fragile"
        ),
        ReadingQ(
            "The Camouflaged Moth", "Science",
            "Its speckled brown wings make the moth almost invisible against rough oak bark, keeping hungry birds from noticing it.",
            "What does 'invisible' mean in this sentence?", "Impossible to see",
            listOf("Very loud and noisy", "Brightly coloured", "Unable to fly away"),
            "Keeping birds from noticing it against bark shows 'invisible' means impossible to see.", "invisible"
        ),
        ReadingQ(
            "The Miniature Train", "Story",
            "Inside the museum display stood a miniature steam engine no bigger than a loaf of bread, yet every tiny brass wheel turned.",
            "What does 'miniature' mean in this passage?", "Much smaller than normal size",
            listOf("Enormous and towering above trees", "Broken, bent, and heavily rusted", "Made entirely out of soft cardboard"),
            "The clue 'no bigger than a loaf of bread' shows 'miniature' means tiny-scale!", "miniature"
        ),
        ReadingQ(
            "Desert Travellers", "Adventure",
            "After trekking for hours without a cloud in sight, the parched travellers cheered when they spotted an oasis of cool springs.",
            "Using the context clues, what does 'parched' mean?", "Extremely thirsty and dry",
            listOf("Completely soaking wet", "Soundly and fast asleep", "Shivering and freezing cold"),
            "Cheering for cool springs after hours in the desert shows 'parched' means very thirsty!", "parched"
        ),
        ReadingQ(
            "The Reluctant Swimmer", "Story",
            "Standing on the chilly poolside, Leo was reluctant to jump in and dipped only one toe into the water.",
            "What does 'reluctant' mean here?", "Unwilling and hesitant",
            listOf("Eager and rushing ahead", "Delighted and cheering loudly", "Careless, wild, and clumsy"),
            "Dipping only one toe into chilly water shows 'reluctant' means unwilling or hesitant.", "reluctant"
        ),
        ReadingQ(
            "The Boisterous Puppies", "Story",
            "Three boisterous puppies tumbled over the rug, knocking over cushions and barking cheerfully at the postman.",
            "What does 'boisterous' mean here?", "Noisy, lively, and full of energy",
            listOf("Silent, shy, and extremely timid", "Slow, yawning, and very sleepy", "Grumpy, quiet, and staying still"),
            "Tumbling, knocking over cushions, and barking cheerfully show 'boisterous' means lively and noisy.", "boisterous"
        ),
        ReadingQ(
            "The Scarce Water", "Geography",
            "Because rain rarely falls in the Atacama Desert, fresh water is scarce, and local plants collect tiny droplets from morning fog.",
            "What does 'scarce' mean in this sentence?", "In very short supply",
            listOf("Flooding across streets", "Extremely salty and warm", "Cheap and easy to find"),
            "Collecting tiny droplets from fog because rain rarely falls shows 'scarce' means rare or in short supply.", "scarce"
        ),
        ReadingQ(
            "The Abundant Orchard", "Non-Fiction",
            "After a sunny summer, the orchard produced an abundant harvest, with every branch bending under dozens of ripe apples.",
            "What does 'abundant' mean here?", "Plentiful and overflowing",
            listOf("Tiny, rare, and very scarce", "Sour, green, and quite unripe", "Hard, icy, and frozen solid"),
            "Branches bending under dozens of ripe apples shows 'abundant' means plentiful!", "abundant"
        ),
        ReadingQ(
            "The Treacherous Path", "Adventure",
            "Loose pebbles and slick black ice made the mountain ridge treacherous, forcing the climbers to rope themselves together.",
            "Using the context clues, what does 'treacherous' mean?", "Dangerous and full of hidden hazards",
            listOf("Flat, smooth, and comfortably sunny", "Short, gentle, and very easy to cross", "Soft, mossy, and pleasantly grassy"),
            "Loose pebbles, black ice, and needing ropes show 'treacherous' means dangerously unsafe.", "treacherous"
        )
    )
    // Ordered easy -> hard: familiar KS2 synonyms -> subtler academic words
    private val tapInPassageVocab = listOf(
        Triple(
            EnglishVisual.ReadingPassageCard("The Mountain Peak", "Adventure", "An enormous eagle soared silently above the jagged cliffs."),
            "Tap the word in the passage that means 'VERY LARGE'!",
            "enormous" to "'enormous' means very large!"
        ),
        Triple(
            EnglishVisual.ReadingPassageCard("The Old Castle", "History", "Visitors explored the ancient fortress overlooking the quiet valley."),
            "Tap the word in the passage that means 'VERY OLD'!",
            "ancient" to "'ancient' means very old, from long ago!"
        ),
        Triple(
            EnglishVisual.ReadingPassageCard("The Winter Marsh", "Story", "Thick silver mist began to vanish as the bright morning sun climbed."),
            "Tap the word in the passage that means 'DISAPPEAR'!",
            "vanish" to "'vanish' means to disappear suddenly or completely!"
        ),
        Triple(
            EnglishVisual.ReadingPassageCard("Harbour Storm", "Story", "The furious waves battered the ancient stone lighthouse."),
            "Tap the word in the passage that means 'VERY ANGRY / FIERCE'!",
            "furious" to "'furious' means fiercely angry or violent!"
        ),
        Triple(
            EnglishVisual.ReadingPassageCard("The Jewellery Box", "Mystery", "Inside lay a precious emerald ring wrapped in faded velvet."),
            "Tap the word in the passage that means 'VERY VALUABLE'!",
            "precious" to "'precious' means of great value and worth treasuring!"
        ),
        Triple(
            EnglishVisual.ReadingPassageCard("The Snowy Summit", "Adventure", "Two brave climbers struggled upwards through the freezing blizzard."),
            "Tap the word in the passage that means 'FIERCE SNOWSTORM'!",
            "blizzard" to "'blizzard' means a severe storm with heavy snow and strong winds!"
        ),
        Triple(
            EnglishVisual.ReadingPassageCard("The Woodland Path", "Adventure", "A cautious deer paused by the stream before stepping forward."),
            "Tap the word in the passage that means 'CAREFUL'!",
            "cautious" to "'cautious' means very careful to avoid danger!"
        ),
        Triple(
            EnglishVisual.ReadingPassageCard("The Secret Garden", "Story", "Tiny emerald shoots began to emerge beneath the damp leaves."),
            "Tap the word in the passage that means 'COME OUT / APPEAR'!",
            "emerge" to "'emerge' means to come out into view!"
        ),
        Triple(
            EnglishVisual.ReadingPassageCard("The Clever Fox", "Fable", "The cunning fox devised a swift plan to reach the high basket."),
            "Tap the word in the passage that means 'SLY / CLEVER AT TRICKING'!",
            "cunning" to "'cunning' means clever in a sly or crafty way!"
        )
    )
    // Ordered easy -> hard: transparent domain vocabulary -> high-level academic vocabulary
    private val vocabL4 = listOf(
        ReadingQ(
            "Nocturnal Owls", "Science",
            "Barn owls possess asymmetrical ears, allowing them to pinpoint the faintest rustle of a vole beneath deep grass.",
            "What does 'pinpoint' mean in this sentence?", "Locate with exact accuracy",
            listOf("Ignore sounds completely", "Frighten prey away loudly", "Draw neatly with a sharp pin"),
            "'Pinpoint' means to find the exact spot of something.", "pinpoint"
        ),
        ReadingQ(
            "Arctic Foxes", "Science",
            "To survive blizzards, Arctic foxes grow dense winter fur that insulates their bodies against sub-zero winds.",
            "What does 'insulates' mean here?", "Protects by trapping warmth inside",
            listOf("Makes winter fur turn bright blue", "Cools the body down very rapidly", "Prevents foxes from running fast"),
            "Dense winter fur traps heat and protects against freezing winds.", "insulates"
        ),
        ReadingQ(
            "Coastal Erosion", "Geography",
            "Over centuries, relentless winter waves carve deep caves and arches into chalk headlands.",
            "What does 'relentless' mean in this context?", "Never stopping or easing up",
            listOf("Gentle, mild, and occasional", "Warm, calm, and very tropical", "Brief, quiet, and harmless"),
            "Waves pounding cliffs for centuries without stopping are 'relentless'.", "relentless"
        ),
        ReadingQ(
            "The Tudor Banquet", "History",
            "Musicians played lively lutes while servants carried lavish platters piled high with spiced pies and glazed fruit.",
            "What does 'lavish' suggest about the platters?", "Rich, grand, and generous",
            listOf("Tiny, dull, and plain", "Burnt, hard, and stale", "Cold, small, and cheap"),
            "'Piled high with spiced pies and glazed fruit' shows 'lavish' means grand and abundant.", "lavish"
        ),
        ReadingQ(
            "The Lighthouse Keeper", "Biography",
            "Despite howling gales, the steadfast keeper climbed the lantern room every hour to ensure the beam never faltered.",
            "What does 'steadfast' tell us about the keeper?", "Loyal, determined, and unwavering",
            listOf("Forgetful, lazy, and careless", "Nervous and frightened of heights", "Restless and impatient to leave"),
            "Climbing every hour despite howling gales shows 'steadfast' means determined and reliable.", "steadfast"
        ),
        ReadingQ(
            "The Ingenious Invention", "Biography",
            "Using recycled bicycle gears and old clock springs, the ingenious engineer built a wind-powered water pump for the village.",
            "What does 'ingenious' tell us about the engineer?", "Clever, original, and inventive",
            listOf("Clumsy, rushed, and impatient", "Wealthy, loud, and boastful", "Quiet, nervous, and very shy"),
            "Turning spare gears and springs into a working pump shows 'ingenious' means brilliantly inventive!", "ingenious"
        ),
        ReadingQ(
            "The Desolate Moor", "Fiction",
            "For miles ahead stretched a desolate moor with neither cottage nor footpath, only windswept heather under leaden clouds.",
            "What does 'desolate' suggest about the moor?", "Empty, bleak, and uninhabited",
            listOf("Crowded with happy tourists", "Lush with ripe tropical fruit", "Bright, warm, and welcoming"),
            "'Neither cottage nor footpath' under leaden clouds shows 'desolate' means bleak and lonely.", "desolate"
        ),
        ReadingQ(
            "The Meticulous Archivist", "Non-Fiction",
            "Wearing cotton gloves, the meticulous archivist catalogued every torn parchment by date, ink colour, and seal mark.",
            "What does 'meticulous' mean here?", "Showing extreme care for tiny details",
            listOf("Rushing through tasks carelessly", "Forgetting nearly all important dates", "Throwing away fragile old papers"),
            "Cataloguing every detail in cotton gloves shows 'meticulous' means painstakingly careful.", "meticulous"
        ),
        ReadingQ(
            "The Volatile Volcano", "Science",
            "Geologists monitor volatile volcanoes around the clock because sudden tremors can signal an eruption within hours.",
            "What does 'volatile' mean in this sentence?", "Liable to change or erupt suddenly",
            listOf("Completely silent and extinct forever", "Covered entirely in calm blue lakes", "Completely safe for summer picnics"),
            "Sudden tremors signalling an eruption within hours show 'volatile' means unpredictable and explosive.", "volatile"
        )
    )
    // Ordered easy -> hard: vivid action verbs -> subtle personification & atmospheric mood
    private val vocabL5 = listOf(
        ReadingQ(
            "The Steam Express", "Fiction",
            "The locomotive thundered across the viaduct, exhaling great white plumes of steam into the crisp valley air.",
            "What impression does the verb 'thundered' give the reader?", "The train is huge, loud, and powerful",
            listOf("The train is tiny, light, and silent", "The train has slowly broken down", "Rain is pouring heavily inside it"),
            "'Thundered' conveys immense power, weight, and roaring sound!", "thundered"
        ),
        ReadingQ(
            "Shadows in the Woods", "Fiction",
            "Twisted branches clawed at the misty sky as the lantern sputtered and dimmed.",
            "Why did the author choose the verb 'clawed' for the branches?", "To create an eerie, threatening mood",
            listOf("To show it was a bright sunny spring picnic", "To prove a wild brown bear lived in the tree", "To make the dark woods feel warm and peaceful"),
            "Domain 2g: personifying branches as 'clawing' creates tension and an eerie atmosphere!", "clawed"
        ),
        ReadingQ(
            "The Frozen Canal", "Fiction",
            "Bitter wind sliced through the narrow towpath, biting at Tom's cheeks until his fingers felt like brittle twigs.",
            "Why did the author choose the verb 'sliced' for the wind?", "To emphasise how painfully sharp and freezing it felt",
            listOf("To show Tom was neatly slicing fresh loaves of crusty bread", "To make the frosty morning breeze sound gentle, warm, and mild", "To suggest the narrow canal towpath was wide, sunny, and pleasant"),
            "Domain 2g: comparing wind to a blade that 'sliced' conveys intense, painful cold.", "sliced"
        ),
        ReadingQ(
            "The Market Square", "Fiction",
            "At sunrise, the cobbled square burst into life as stallholders hollered prices and brass bells jangled above baskets of plums.",
            "What effect does the phrase 'burst into life' create?", "A sudden rush of bustling energy and movement",
            listOf("A very quiet, peaceful, sleepy early-morning calm", "A frightening sense of mystery, shadow, and danger", "The clear impression that the market stayed completely shut"),
            "Domain 2g: 'burst into life' suggests energy exploding suddenly across the square.", "burst into life"
        ),
        ReadingQ(
            "The Approaching Gale", "Fiction",
            "Dark storm clouds marched relentlessly across the bay, swallowing the distant lighthouse in grey mist.",
            "Why did the author use the verb 'swallowing'?", "To make the storm seem vast and overpowering",
            listOf("To show the stone lighthouse actually tasted delicious", "To suggest the thick grey harbour mist was very tiny", "To show the dark storm sky was bright, warm, and clear"),
            "Domain 2g: 'swallowing' makes the mist feel huge and all-consuming.", "swallowing"
        ),
        ReadingQ(
            "Dawn on the Moors", "Fiction",
            "Golden ribbons of sunlight spilled gently across the heather, coaxing sleepy skylarks into song.",
            "What impression does the verb 'coaxing' give about the morning light?", "It feels warm, gentle, and encouraging",
            listOf("It feels bitterly harsh, cold, and blinding", "It feels freezing, wild, gusty, and stormy", "It feels frightening, dark, tense, and loud"),
            "'Coaxing' suggests a soft, gentle encouragement rather than harsh glare.", "coaxing"
        ),
        ReadingQ(
            "The Library Vault", "Fiction",
            "Leather-bound tomes slumbered along towering mahogany shelves, guarding centuries of whispered secrets.",
            "What impression does the verb 'slumbered' give about the books?", "That they are ancient, peaceful, and undisturbed",
            listOf("That they keep crashing straight down from the shelves", "That someone has only just printed those volumes today", "That the vaulted library room feels noisy and chaotic"),
            "Domain 2g: 'slumbered' personifies the old books as peacefully resting through the ages.", "slumbered"
        ),
        ReadingQ(
            "The Empty Manor", "Fiction",
            "A thin curtain of cobwebs draped the staircase, and the grandfather clock stood frozen in stubborn silence.",
            "What mood does the phrase 'stubborn silence' create?", "Still, uncanny, and slightly tense",
            listOf("Cheerful, noisy, and quite bustling", "Hilarious, loud, and very playful", "Wild, crowded, and really chaotic"),
            "Domain 2g: calling the silence 'stubborn' makes the quiet feel heavy and unsettling.", "stubborn silence"
        ),
        ReadingQ(
            "The Midnight Corridor", "Fiction",
            "Every floorboard groaned in protest beneath Maya's trainers as she crept past the portrait gallery.",
            "Why did the author write that the floorboards 'groaned in protest'?", "To heighten suspense and make the noise feel loud and risky",
            listOf("To show Maya was cheering happily along the dark hall", "To suggest the wooden floor was brand new and completely silent", "To make the sneaky midnight scene feel like a funny comedy"),
            "Domain 2g: personifying the creaking boards as 'groaning in protest' builds tension as Maya sneaks past.", "groaned in protest"
        )
    )

    fun generateReadingVocab(level: Int, scale: Double, rng: Random): MathQuestion {
        if (level == 3) {
            val picked = pickPhased(tapInPassageVocab, scale, rng)
            val (card, itemPrompt, pair) = picked.value
            return tapWordQuestion(
                categoryId = "eng_reading_vocab",
                level = 3,
                scale = picked.scale,
                prompt = "Read the extract and tap the matching word",
                sentence = card.passage,
                targetWord = pair.first,
                explanation = pair.second,
                passageCard = card,
                actionCue = "Tap MATCHING word",
                focusText = itemPrompt
            )
        }
        val picked = pickPhased(
            when (level) {
                1 -> vocabL1
                2 -> vocabL2
                4 -> vocabL4
                else -> vocabL5
            },
            scale,
            rng
        )
        val item = picked.value
        val genericPrompt = when (level) {
            1 -> "Read the sentence and understand the highlighted word"
            2 -> "Use context clues to find the word meaning"
            4 -> "Read the extract and explain the vocabulary"
            else -> "Analyse the author's word choice"
        }
        return MathQuestion(
            id = nextId("eng_reading_vocab"),
            categoryId = "eng_reading_vocab",
            level = level,
            relativeScale = picked.scale,
            prompt = genericPrompt,
            focusText = item.prompt,
            englishVisual = EnglishVisual.ReadingPassageCard(item.title, item.genre, item.passage, item.highlightWord),
            inputMode = InputMode.MULTIPLE_CHOICE,
            correctAnswer = item.answer,
            choices = uniqueChoices(item.answer, item.distractors, 4, rng),
            explanation = item.explanation,
            speechText = item.passage
        )
    }

    // 33. Inference & Prediction (1d / 1e / 2d / 2e)
    // Ordered easy -> hard: obvious physical emotions -> subtler social/body-language emotions
    private val inferL1 = listOf(
        ReadingQ(
            "The Golden Ticket", "Story",
            "Amira gasped, jumped up from her chair, and grinned from ear to ear when she opened the envelope.",
            "How does Amira feel?", "Thrilled and excited",
            listOf("Disappointed", "Grumpy", "Frightened"),
            "Gasping, jumping up, and grinning ear to ear show she is thrilled!"
        ),
        ReadingQ(
            "The Stolen Sandwich", "Story",
            "Freya stomped her foot, crossed her arms tightly, and glared at the cheeky seagull flying off with her lunch.",
            "How is Freya feeling right now?", "Cross and annoyed",
            listOf("Sleepy and calm", "Shy and nervous", "Delighted and giggly"),
            "Stomping her foot, crossing her arms, and glaring show she feels cross!"
        ),
        ReadingQ(
            "First Place", "Story",
            "Zara stood tall on the stage, clutching her shiny spelling certificate while her family clapped loudly.",
            "How does Zara feel right now?", "Proud",
            listOf("Jealous", "Terrified", "Sleepy"),
            "Standing tall and clutching her certificate while family claps shows pride!"
        ),
        ReadingQ(
            "The Broken Model", "Story",
            "Sam stared at the snapped cardboard wing of his rocket. His shoulders drooped and a big sigh escaped.",
            "How is Sam feeling?", "Disappointed",
            listOf("Proud", "Delighted", "Amused"),
            "Drooping shoulders and a big sigh over a broken model show disappointment."
        ),
        ReadingQ(
            "The Strange Shadow", "Story",
            "Ben pulled his duvet right up to his chin and listened closely to the owl hooting outside his window.",
            "How is Ben feeling?", "A little scared",
            listOf("Very hungry", "Overjoyed", "Impatient for school"),
            "Pulling the duvet up to his chin at night-time sounds shows he feels a little scared."
        ),
        ReadingQ(
            "The Surprise Box", "Story",
            "Elsie knelt beside the wriggling cardboard box, her eyes wide with wonder as a tiny wet nose poked out.",
            "How does Elsie feel right now?", "Amazed and delighted",
            listOf("Furious and grumpy", "Exhausted and yawning", "Disappointed and sad"),
            "Eyes wide with wonder at a puppy poking out show she is amazed and delighted!"
        ),
        ReadingQ(
            "Stage Fright", "Story",
            "Leo gripped his script tightly. His tummy felt full of fluttering butterflies as the curtains began to open.",
            "How is Leo feeling right now?", "Nervous",
            listOf("Sleepy", "Bored", "Furious"),
            "'Butterflies in his tummy' and gripping his script tightly are clues that he feels nervous!"
        ),
        ReadingQ(
            "The New Pupil", "Story",
            "Standing in the classroom doorway, Omar stared down at his shiny shoes and kept tight hold of Dad's hand.",
            "How is Omar probably feeling?", "Shy and a bit nervous",
            listOf("Bored and sleepy", "Angry and loud", "Ready to go to bed"),
            "Looking down at his shoes and holding Dad's hand tightly show he feels shy on his first day."
        ),
        ReadingQ(
            "The Long Car Ride", "Story",
            "Callum rested his chin on his hand, stared blankly at the motorway signs, and asked for the fifth time, 'Are we there yet?'",
            "How is Callum feeling?", "Bored and impatient",
            listOf("Terrified", "Proud", "Thrilled"),
            "Staring blankly and repeatedly asking 'Are we there yet?' show he is bored and impatient."
        )
    )
    // Ordered easy -> hard: direct cause-effect predictions -> multi-detail narrative foreshadowing
    private val predictL2 = listOf(
        ReadingQ(
            "Dark Clouds", "Story",
            "Grey clouds rolled over the picnic blanket. The first heavy drops splashed onto Dad's nose as thunder rumbled nearby.",
            "What is most likely to happen next?", "They will pack up quickly before it pours",
            listOf("They will build a giant frosty snowman", "They will stretch out for warm sunbathing", "They will swim inside the park fountain"),
            "Heavy raindrops and rumbling thunder predict a sudden rainstorm!"
        ),
        ReadingQ(
            "At the Starting Line", "Story",
            "All six runners bent down into their starting blocks as the referee raised the whistle to her lips.",
            "What is about to happen next?", "The whistle will blow and the race will start",
            listOf("Everyone will sit on the grass for a picnic", "The six runners will walk quietly back home", "Thick snow will start falling inside the hall"),
            "Runners in blocks and a raised whistle signal the race is about to begin!"
        ),
        ReadingQ(
            "The Melting Snowman", "Story",
            "By midday, bright sunshine warmed the garden and tiny silver puddles began pooling around the snowman's scarf.",
            "What is most likely to happen by evening?", "The snowman will shrink and melt away",
            listOf("The snowman will grow twice as tall now", "The sunny garden will turn into a glacier", "The striped scarf will fly up to the moon"),
            "Warm sunshine and pooling puddles predict the snowman will melt!"
        ),
        ReadingQ(
            "The Glowing Oven", "Story",
            "A delicious smell of cinnamon filled the kitchen, and the oven timer began to ping loudly.",
            "What will happen next?", "Someone will put on oven gloves to take the baking out",
            listOf("Someone will unplug the tall kitchen fridge and freezer", "Someone will go outside to mow the wet green lawn right now", "Someone will pack cold snowballs inside the kitchen cupboard"),
            "The pinging timer and warm cinnamon smell predict taking freshly baked treats out."
        ),
        ReadingQ(
            "The Sneaky Cat", "Story",
            "Milo the cat crouched low behind the flowerpots, twitching his tail and staring fixedly at a fluttering paper butterfly.",
            "What will Milo probably do next?", "Pounce at the paper butterfly",
            listOf("Fall fast asleep in the grass", "Climb straight into a warm bath", "Bark loudly like a happy puppy"),
            "Crouching low and twitching his tail are classic signs a cat is about to pounce!"
        ),
        ReadingQ(
            "The Crowded Bird Table", "Story",
            "Grandma scattered sunflower seeds onto the wooden bird table and stepped quietly back behind the kitchen curtains.",
            "What will probably happen next?", "Garden birds will swoop down to eat the seeds",
            listOf("A huge blue whale will swim across the garden", "The sunflower seeds will turn into heavy bricks", "The patterned curtains will fly out into the lane"),
            "Putting out seeds and stepping out of sight invites hungry garden birds to land and feed."
        ),
        ReadingQ(
            "The Loose Shoelace", "Story",
            "Kieran sprinted down the corridor to catch the bus without noticing that his left shoelace was trailing right under his right heel.",
            "What is most likely to happen next?", "Kieran might trip over his untied lace",
            listOf("His running shoe will tie itself neatly", "The school bus will drive up the stairs", "Kieran will suddenly turn into a frog"),
            "Running fast with a trailing lace underfoot strongly hints that he could trip!"
        ),
        ReadingQ(
            "The Wobbling Stack", "Story",
            "Oliver balanced an eighth teacup on top of the leaning tray as the excited puppy bounded straight towards his knees.",
            "What is most likely to happen next?", "The stack of teacups will wobble and spill",
            listOf("The puppy will brew a fresh pot of tea", "The porcelain cups will float to the sky", "Oliver will climb right onto the high roof"),
            "A leaning stack plus a bounding puppy strongly hints at a crash or spill!"
        ),
        ReadingQ(
            "The Flickering Torch", "Story",
            "Deep inside the dusty attic, Hannah's torch beam dimmed from bright white to a faint orange glow and began to blink.",
            "What is most likely to happen very soon?", "The torch battery will run out and go dark",
            listOf("The old torch will shine brighter than the Sun", "The dusty attic will turn into a swimming pool", "A giant bright rainbow will fill up the ceiling"),
            "Dimming to a faint blinking glow is a clear clue the battery is nearly flat!"
        )
    )
    // Ordered easy -> hard: transparent character actions -> reading subtle clues between the lines
    private val inferL3 = listOf(
        ReadingQ(
            "The Shared Umbrella", "Story",
            "Even though Noah's own shoulder was getting soaked, he tilted his umbrella further over his little brother all the way home.",
            "What does this tell us about Noah's character?", "He is caring and protective",
            listOf("He is selfish and impatient", "He forgot how umbrellas work", "He wants to race ahead alone"),
            "Getting wet himself to keep his little brother dry shows Noah is caring and unselfish."
        ),
        ReadingQ(
            "The Last Slice", "Story",
            "Seeing only one warm cheese scone left on the plate, Maya quietly cut it in half and slid the larger piece towards her younger sister.",
            "What does Maya's action show about her?", "She is thoughtful and generous",
            listOf("She strongly dislikes warm scones", "She is greedy for the whole plate", "She dropped the china plate twice"),
            "Dividing the last scone and giving her sister the bigger half shows generosity!"
        ),
        ReadingQ(
            "The Extra Practice", "Story",
            "Long after the rest of the squad had gone home, Priya stayed on the pitch practising free kicks until the floodlights clicked off.",
            "What does this reveal about Priya?", "She is dedicated and determined",
            listOf("She dislikes playing any football", "She forgot the way to her house", "She felt frightened of the coach"),
            "Staying behind to practise until the lights switch off shows real determination!"
        ),
        ReadingQ(
            "The Broken Vase", "Story",
            "Before Mum even noticed the shards behind the armchair, Daniel fetched a dustpan, told her honestly what had happened, and offered his pocket money.",
            "What does this reveal about Daniel?", "He is honest and takes responsibility",
            listOf("He quickly tries to blame the pet cat", "He hopes to hide all the broken pieces", "He forgot who had knocked over the vase"),
            "Admitting his mistake immediately and helping clean up shows honesty and responsibility."
        ),
        ReadingQ(
            "The Muddy Hallway", "Story",
            "When Mum walked in, Toby quickly slid his rugby boots behind the curtain and hid his muddy hands behind his back.",
            "Why did Toby hide his boots and hands?", "He didn't want Mum to see the mud",
            listOf("He played hide-and-seek with the dog", "His hands felt completely frozen cold", "He was wrapping a surprise gift inside"),
            "Hiding both muddy boots and muddy hands suggests he was trying to avoid getting into trouble for making a mess!"
        ),
        ReadingQ(
            "The Quiet Library", "Story",
            "Mr Patel tapped the 'Quiet Please' sign gently and raised one eyebrow at the two giggling boys in the corner.",
            "Why did Mr Patel tap the sign and raise an eyebrow?", "To remind the boys silently to lower their voices",
            listOf("To invite both boys to sing a song even louder", "To ask the boys to help paint the library wall", "Because he had forgotten how to read the sign"),
            "Tapping a 'Quiet Please' sign gives a polite silent reminder to stop giggling."
        ),
        ReadingQ(
            "The Unused Bicycle", "Story",
            "Cobwebs linked the spokes of the green bicycle in the shed, and both tyres had slumped completely flat against the concrete.",
            "What can you infer about the bicycle?", "Nobody has ridden it for a long time",
            listOf("Someone just cycled to school on it", "It won a local race yesterday morning", "It arrived brand new from a bike shop"),
            "Cobwebs on the wheels and flat tyres are clear clues it has sat unused for ages."
        ),
        ReadingQ(
            "The Quiet Audition", "Story",
            "Even though her voice trembled on the very first note, Sofia took a steady breath, met the music teacher's eyes, and finished the chorus strongly.",
            "What does this tell us about Sofia?", "She is brave and overcomes her nerves",
            listOf("She ran straight off the stage in tears", "She forgot nearly every word of the song", "She refused to sing even a single note"),
            "Pushing past a trembling start to finish strongly shows real courage!"
        ),
        ReadingQ(
            "The Mystery Note", "Story",
            "Every morning, a fresh bunch of wildflowers appeared on Mrs Khan's doorstep, and down the lane young Freddie hurried away whistling with grass stains on his knees.",
            "What can you infer from these clues?", "Freddie has been secretly leaving flowers for Mrs Khan",
            listOf("Freddie was quietly borrowing Mrs Khan's garden tools", "Strong wind blew fresh bouquets right off a passing lorry", "Mrs Khan planted wildflowers along the tarmac lane itself"),
            "Grass stains on Freddie's knees while hurrying away link him to picking and leaving the wildflowers."
        )
    )
    // Ordered easy -> hard: explicit opinion phrases ("In my view") -> subtler embedded judgements
    private val factVsOpinionL4 = listOf(
        ReadingQ(
            "Seaside Review", "Article",
            "Brighton Pier opened in 1899 and stretches 525 metres into the English Channel. In my view, fish and chips taste far better beside the sea than anywhere else.",
            "Which statement from the text is an OPINION?", "Fish and chips taste better beside the sea",
            listOf("Brighton Pier first opened back in 1899", "It stretches 525 metres into the Channel", "Brighton stands beside the English Channel"),
            "'In my view, ... taste far better' is a personal opinion; dates and measurements are facts!"
        ),
        ReadingQ(
            "School Library", "Notice",
            "Our school library holds 2,400 books and stays open until 4 p.m. on Wednesdays. Adventure novels are clearly the most exciting books on the shelves.",
            "Which statement is a FACT?", "The library holds 2,400 books",
            listOf("Adventure novels are most exciting", "Wednesdays are definitely the best", "Reading is better than team sport"),
            "A countable figure ('2,400 books') can be checked and proven true — it is a fact!"
        ),
        ReadingQ(
            "School Dinners", "Newsletter",
            "Every Thursday our kitchen serves roast vegetables grown in Kent alongside freshly baked bread. Everybody knows Thursday's lunch is the tastiest meal of the whole week.",
            "Which statement is a FACT?", "Roast vegetables are served on Thursdays",
            listOf("Thursday's lunch is the tastiest meal", "Roast vegetables taste nicer than fruit", "Everybody prefers eating fresh warm bread"),
            "What is on the menu can be checked and proven — calling it 'the tastiest' is an opinion!"
        ),
        ReadingQ(
            "Edinburgh Castle", "Guide",
            "Perched on Castle Rock, Edinburgh Castle welcomes over two million visitors each year. Everyone agrees that its views across Scotland are the finest in Britain.",
            "Which statement is an OPINION?", "Its views are the finest in Britain",
            listOf("Edinburgh Castle sits on Castle Rock", "It welcomes over two million visitors", "Edinburgh Castle stands in Scotland"),
            "Calling views 'the finest' is a personal judgement (opinion), not a measurable fact."
        ),
        ReadingQ(
            "Garden Birds", "Article",
            "Blue tits weigh around eleven grams and lay up to twelve eggs in spring. They are surely the most charming little visitors to any British garden.",
            "Which statement is a FACT?", "Blue tits weigh around eleven grams",
            listOf("Blue tits are the most charming birds", "Springtime is the very finest season", "Gardens feel dull without blue tits"),
            "Weight ('around eleven grams') is a scientific fact that can be measured!"
        ),
        ReadingQ(
            "Train Travel", "Leaflet",
            "The Flying Scotsman locomotive was built in Doncaster in 1923. Nothing on Earth could ever be more thrilling than riding behind a steam engine.",
            "Which statement is an OPINION?", "Nothing is more thrilling than riding behind a steam engine",
            listOf("The Flying Scotsman locomotive was built in Doncaster", "This famous railway engine was constructed back in 1923", "The Flying Scotsman is a historic green steam locomotive"),
            "'More thrilling' expresses a personal feeling — that is an opinion!"
        ),
        ReadingQ(
            "Octopuses", "Science Card",
            "An octopus has three hearts, blue blood, and eight flexible arms lined with suckers. Surely octopuses are the cleverest and strangest creatures in the entire sea.",
            "Which statement is a FACT?", "An octopus has three hearts and blue blood",
            listOf("Octopuses are the strangest sea creatures", "Blue blood looks prettier than red blood", "Sea creatures are nicer than land animals"),
            "Having three hearts and blue blood is a proven biological fact!"
        ),
        ReadingQ(
            "York Minster", "Guidebook",
            "York Minster's Great East Window was completed in 1408 and contains 311 stained-glass panels. No other cathedral in Europe looks quite as magnificent at sunset.",
            "Which statement is an OPINION?", "No other cathedral looks as magnificent at sunset",
            listOf("The Great East Window was finished back in 1408", "The tall window contains 311 stained-glass panels", "The historic window is made from stained glass"),
            "'Magnificent' is a personal value judgement (opinion), whereas dates and panel counts are facts."
        ),
        ReadingQ(
            "Park Run", "Report",
            "Last Sunday, 184 junior runners completed the two-kilometre course around Victoria Park. Running in crisp autumn sunshine is undeniably the finest way to spend a weekend.",
            "Which statement is an OPINION?", "Running in autumn sunshine is the finest way to spend a weekend",
            listOf("Last Sunday, 184 junior runners completed the park run course", "The official weekend running course measured two kilometres long", "The Sunday morning running event took place around Victoria Park"),
            "'The finest way to spend a weekend' is a personal preference, not a verifiable fact."
        )
    )
    // Ordered easy -> hard: physical scene clues -> layered emotional & literary implication
    private val inferL5 = listOf(
        ReadingQ(
            "The Faded Timetable", "Fiction",
            "Ivy trailed a gloved finger down the peeling yellow railway poster; weeds thrust boldly between the rusted tracks where no whistle had echoed since 1964.",
            "What does the passage imply about the railway station?", "It has been closed and disused for decades",
            listOf("An express train arrives in five minutes", "Workers repainted the entire platform today", "Commuters are queueing eagerly for tickets"),
            "Peeling posters, weeds between rusted tracks, and silence since 1964 imply a long-closed station."
        ),
        ReadingQ(
            "The Borrowed Coat", "Fiction",
            "Clara tucked her hands deep inside sleeves that hung well past her knuckles, grinning up at her older brother whenever the icy harbour wind blew.",
            "What can you infer about the coat Clara is wearing?", "Her older brother lent her his larger coat to keep her warm",
            listOf("She carefully tailored the coat to fit her shoulders snugly", "It happens to be a bright, scorching summer afternoon outside", "She is feeling very cross and angry with her older brother"),
            "Sleeves hanging past her knuckles and grinning gratefully at her brother imply he lent her his coat."
        ),
        ReadingQ(
            "The Clockmaker's Workshop", "Fiction",
            "Dust motes floated undisturbed across the workbench; a half-finished pocket watch lay beneath a magnifying glass, its tiny brass cogs frozen mid-repair.",
            "What does the extract imply about the workshop?", "Nobody has worked there for quite a while",
            listOf("The clockmaker stepped out for five seconds", "Dozens of apprentices are hammering inside", "Someone just scrubbed it from top to bottom"),
            "'Undisturbed' dust and a 'half-finished' watch frozen mid-repair suggest the workshop was abandoned some time ago."
        ),
        ReadingQ(
            "The Tarnished Compass", "Fiction",
            "Although the brass rim was dented from decades at sea, Captain Rose polished the compass glass every single evening before placing it carefully beside her bunk.",
            "What does this suggest about the compass?", "It holds deep sentimental value to Captain Rose",
            listOf("She intends to throw it straight into the bin", "She has never taken it on any ocean voyage", "It was bought brand new from a shop today"),
            "Polishing a dented, decades-old compass every night shows she treasures it deeply."
        ),
        ReadingQ(
            "The Whispered Map", "Fiction",
            "Whenever the innkeeper glanced towards their corner booth, Captain Vance swiftly slid his ledger over the inked coastline and spoke loudly about the price of wool.",
            "Why does Captain Vance change the subject when the innkeeper looks over?", "He is hiding a secret map and does not trust the innkeeper",
            listOf("He is eager to show the whole inn his detailed coastline map", "He secretly works full-time as a local sheep and wool farmer", "He suddenly forgot what he had written down inside his ledger"),
            "Covering the coastline map and abruptly talking about wool implies secrecy and distrust."
        ),
        ReadingQ(
            "The Silent Dining Hall", "Fiction",
            "Half-eaten crusts still rested on wooden trenchers, and a single pewter goblet lay on its side beside a still-warm hearth, yet not a soul answered our call.",
            "What does the evidence imply happened here?", "The people left very suddenly in a hurry",
            listOf("Nobody has lived in this hall for a century", "Everyone finished a tidy feast and washed up", "A busy baker is currently kneading warm dough"),
            "Half-eaten food, an overturned goblet, and a warm hearth imply a hasty, sudden departure!"
        ),
        ReadingQ(
            "The Unopened Letter", "Fiction",
            "Arthur turned the cream envelope over three times without breaking its wax seal, then tucked it beneath a heavy stack of maps and stared out at the rain.",
            "What can we infer about how Arthur feels about the letter?", "He is anxious or dreading what it might say",
            listOf("He cannot wait to celebrate its exciting news", "He didn't notice the thick cream envelope there", "He is eager to write a happy reply right away"),
            "Hesitating to open it and hiding it under maps strongly suggests worry or dread."
        ),
        ReadingQ(
            "The Empty Harbour", "Fiction",
            "Eleanor pulled her threadbare shawl tighter as the last trawler disappeared into the mist. Beside her, the wicker fish basket remained stubbornly empty.",
            "What can you infer about Eleanor's situation?", "Times are hard and the fishing catch has been poor",
            listOf("She is relaxing on a luxury summer sea holiday", "She has caught far too many heavy fish to carry", "She is waiting to board a grand passenger liner"),
            "Clues like 'threadbare shawl' and 'stubbornly empty' fish basket imply poverty and hardship."
        ),
        ReadingQ(
            "The Second-Place Medal", "Fiction",
            "As the winner stepped onto the top podium, Malik swallowed hard, blinked away a hot sting in his eyes, and was the very first runner to shake his rival's hand.",
            "What can we infer about Malik's character?", "He feels disappointed yet shows admirable sportsmanship",
            listOf("He never really cared much about running fast races", "He refuses politely to congratulate the race winner", "He easily won the shiny gold medal without effort"),
            "Blinking back tears shows disappointment, while being first to shake hands reveals true sportsmanship."
        )
    )

    fun generateReadingInference(level: Int, scale: Double, rng: Random): MathQuestion {
        val picked = pickPhased(
            when (level) {
                1 -> inferL1
                2 -> predictL2
                3 -> inferL3
                4 -> factVsOpinionL4
                else -> inferL5
            },
            scale,
            rng
        )
        val item = picked.value
        val genericPrompt = when (level) {
            1 -> "Read the story and infer how the character feels"
            2 -> "Read the story and predict what happens next"
            3 -> "Read between the lines to infer meaning"
            4 -> "Distinguish fact from opinion in the text"
            else -> "Read the extract and infer what is implied"
        }
        return MathQuestion(
            id = nextId("eng_reading_inference"),
            categoryId = "eng_reading_inference",
            level = level,
            relativeScale = picked.scale,
            prompt = genericPrompt,
            focusText = item.prompt,
            englishVisual = EnglishVisual.ReadingPassageCard(item.title, item.genre, item.passage),
            inputMode = InputMode.MULTIPLE_CHOICE,
            correctAnswer = item.answer,
            choices = uniqueChoices(item.answer, item.distractors, 4, rng),
            explanation = item.explanation,
            speechText = item.passage
        )
    }

    // 34. Sequencing, Summary & Text Features (1c / 2c / 2f / 2h)
    // Ordered easy -> hard: 2-step sequences (9) -> 3-step sequences (9)
    private val storySequencesEasy = listOf(
        listOf("Plant a seed", "A flower grows"),
        listOf("Rain starts to fall", "Open your umbrella"),
        listOf("Put on your coat", "Go out to play"),
        listOf("Wash your hands", "Eat your lunch"),
        listOf("Brush your teeth", "Climb into bed"),
        listOf("Open the storybook", "Read the first page"),
        listOf("Put on your wellies", "Splash in the puddle"),
        listOf("Pour cold milk in", "Eat your cereal"),
        listOf("Pack your school bag", "Walk to the gate")
    )
    private val storySequences = listOf(
        listOf("Plant the sunflower seed", "Water the soil gently", "A tall yellow flower blooms"),
        listOf("Mix flour, butter and sugar", "Bake the scones in the oven", "Spread jam on warm scones"),
        listOf("Dark storm clouds gather", "Heavy rain splashes the pond", "A bright rainbow appears"),
        listOf("Put on muddy football boots", "Score a winning goal", "Lift the shiny trophy"),
        listOf("Pack a compass and map", "Hike up the grassy hill", "Admire the view from the peak"),
        listOf("Caterpillar eats green leaves", "It spins a cosy chrysalis", "A bright butterfly emerges"),
        listOf("Tie a long ribbon tail", "Run across the breezy park", "Watch the kite soar high"),
        listOf("Collect dry autumn twigs", "Build a cosy hedgehog nest", "Hedgehog curls up for winter"),
        listOf("Check out a library book", "Read every exciting chapter", "Return it on the due date")
    )
    private val storySequencesAll = storySequencesEasy + storySequences

    // Ordered easy -> hard: familiar everyday topics -> broader science/history synthesis
    private val mainIdeas = listOf(
        ReadingQ(
            "Keeping Teeth Healthy", "Health",
            "Brushing for two minutes twice a day removes sticky plaque from your teeth. Drinking plain water instead of sugary fizzy drinks also protects your enamel.",
            "What is the main idea of this extract?", "Simple habits to protect your teeth",
            listOf("How fizzy drinks are invented today", "Different flavours of mint toothpaste", "Why great white sharks lose sharp teeth"),
            "Both sentences explain practical ways to keep teeth healthy."
        ),
        ReadingQ(
            "Pond Wildlife", "Non-Fiction",
            "Even a tiny garden pond helps British wildlife thrive. Frogs lay spawn in spring, dragonflies dart over the reeds, and thirsty birds drink safely at the shallow edges.",
            "Which title BEST summarises this paragraph?", "Why Garden Ponds Help Wildlife",
            listOf("How to Swim Much Faster in Pools", "The Deepest Oceans on Planet Earth", "How to Build a Tall Wooden Fence"),
            "Domain 2c: every sentence supports how garden ponds help local wildlife!"
        ),
        ReadingQ(
            "Cycling to School", "Article",
            "Cycling to school gives children a lively burst of morning exercise and cuts traffic outside the school gates. Fewer idling cars also keep playground air cleaner.",
            "What is the main message of this paragraph?", "Cycling to school benefits health and air quality",
            listOf("How to repair a punctured rear bicycle tyre easily", "The fascinating history of wooden bicycle wheels", "Why heavy lorries prefer travelling on motorways"),
            "The paragraph summarises the health and environmental benefits of cycling."
        ),
        ReadingQ(
            "Earthworms at Work", "Science",
            "As earthworms tunnel beneath lawns and fields, they pull fallen leaves underground and loosen packed soil. Their tunnels let rainwater and air reach plant roots easily.",
            "Which heading BEST fits this paragraph?", "How Earthworms Improve the Soil",
            listOf("Small Animals Living in Tall Trees", "Why Heavy Rain Falls Each Winter", "Different Shapes of Garden Spades"),
            "Every sentence describes how earthworms make soil healthier for plants."
        ),
        ReadingQ(
            "Recycling Paper", "Environment",
            "When old newspapers and cardboard boxes are recycled, factories pulp the fibres and press them into fresh paper. This saves millions of trees and uses far less energy than making paper from scratch.",
            "What is the main message of this extract?", "Recycling paper saves trees and energy",
            listOf("How to fold a crisp paper aeroplane well", "Why daily newspapers print large photos", "Where mighty oak trees grow the fastest"),
            "The paragraph summarises how recycling paper conserves both trees and energy."
        ),
        ReadingQ(
            "Solar Power", "Science",
            "Solar panels on rooftops capture daylight and convert it quietly into electricity. Because sunlight is renewable, solar energy produces power without burning fossil fuels.",
            "Which title BEST summarises this extract?", "Clean Electricity From Sunlight",
            listOf("How to Paint a Steep Tiled Roof", "The Coldest Planets in Deep Space", "Why Nights Grow Longer in Winter"),
            "The extract focuses on how solar panels generate clean, renewable electricity."
        ),
        ReadingQ(
            "Why Bees Matter", "Science",
            "As bumblebees buzz from blossom to blossom collecting pollen, they fertilise apple trees, strawberries, and runner beans. Without pollinating insects, many of our favourite foods would fail to grow.",
            "What is the main idea of this paragraph?", "Bees play a vital role in helping food crops grow",
            listOf("How to cook delicious homemade strawberry jam fast", "Why crisp apples turn brown soon after being sliced", "How social wasps construct papery nests in gardens"),
            "Domain 2c: every sentence shows how bee pollination helps food plants grow."
        ),
        ReadingQ(
            "Roman Baths", "History",
            "Roman public bathhouses were far more than places to wash. Citizens met friends to chat, exercised in open courtyards, and relaxed in steaming hot and chilly plunge pools.",
            "Which heading BEST summarises this paragraph?", "Roman Baths: Washing and Socialising",
            listOf("How to Build a Modern Swimming Pool", "The Ancient Greek Olympic Games Story", "What Roman Soldiers Cooked for Dinner"),
            "The paragraph highlights both washing and socialising/exercise at Roman bathhouses."
        ),
        ReadingQ(
            "Preparing for Winter", "Nature",
            "As autumn days shorten, animals adapt in remarkable ways. Swallows fly thousands of miles south to warmer skies, squirrels stash nuts in hollow trees, and dormice curl into deep hibernation.",
            "Which title BEST fits this paragraph?", "How Animals Survive the Cold Winter",
            listOf("Where Swallows Build Spring Nests", "Why Leaves Turn Bright Green Again", "How to Look After a Pet Dwarf Hamster"),
            "Every example explains a different strategy animals use to survive winter."
        )
    )
    // Ordered easy -> hard: everyday book features -> reference & analytical layout purposes
    private val nonFictionFeatures = listOf(
        Triple("Which page at the FRONT of a book lists chapters in order with their starting page?", "Contents page", listOf("Index", "Glossary", "Blurb")),
        Triple("What is the short line of text underneath a photograph called?", "Caption", listOf("Subheading", "Glossary", "Title page")),
        Triple("What breaks a long information page into clear smaller sections?", "Subheadings", listOf("Speech marks", "Rhyme schemes", "Cliffhangers")),
        Triple("What is the short summary on the BACK cover designed to make readers pick up the book?", "Blurb", listOf("Index", "Caption", "Heading")),
        Triple("Which boxed panel highlights quick, surprising 'Did You Know?' snippets beside the main text?", "Fact box", listOf("Index", "Contents page", "Stage direction")),
        Triple("Where in a non-fiction book would you look up the meaning of a bold technical word?", "Glossary", listOf("Index", "Blurb", "Caption")),
        Triple("Which feature at the BACK of a book lists topics alphabetically with page numbers?", "Index", listOf("Contents page", "Glossary", "Subheading")),
        Triple("Which visual feature uses arrows and short labels to explain parts of a machine or plant?", "Labelled diagram", listOf("Contents page", "Glossary", "Dialogue")),
        Triple("Which visual feature displays historical events in date order along a line?", "Timeline", listOf("Glossary", "Blurb", "Caption")),
        Triple("Why do non-fiction authors print key technical vocabulary in BOLD print?", "To show important words often defined in the glossary", listOf("Because they ran out of thin ink", "To show a character is shouting", "To make every word rhyme"))
    )
    // Ordered easy -> hard: familiar distinct genres -> formal KS2 non-fiction genres
    private val genrePurpose = listOf(
        ReadingQ(
            "Friday 14th October", "Diary",
            "Dear Diary, I still cannot believe we spotted a wild otter beside the bridge today! My heart was thumping so fast!",
            "What type of text is this?", "Diary entry",
            listOf("Science textbook", "Formal complaint", "Instruction manual"),
            "First-person personal feelings ('I', 'My heart') and 'Dear Diary' mark a diary entry."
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
            "Visit Wonder Woods!", "Leaflet",
            "Don't miss the most thrilling treetop adventure in Yorkshire! Book your family pass today and save 20%!",
            "What is the author's main purpose here?", "To persuade",
            listOf("To instruct step-by-step", "To recount ancient history", "To warn about danger"),
            "Exclamations, superlatives ('most thrilling'), and 'Book today!' are classic persuasive writing!"
        ),
        ReadingQ(
            "Why Volcanoes Erupt", "Reference",
            "Deep beneath Earth's crust, intense heat melts rock into magma. When pressure builds, magma pushes upward through cracks and erupts as lava.",
            "What is the author's main purpose here?", "To explain how something happens",
            listOf("To advertise holidays", "To entertain with jokes", "To give cooking instructions"),
            "Cause-and-effect language ('When pressure builds...') identifies an explanation text!"
        ),
        ReadingQ(
            "All About Barn Owls", "Information",
            "Habitat: Barn owls roost in old barns and hollow trees. Diet: They hunt field voles and shrews silently after dark.",
            "What type of text is this?", "Non-chronological report",
            listOf("Diary entry", "Playscript", "Adventure story"),
            "Fact-filled sections grouped by topic (Habitat, Diet) in present tense mark a non-chronological report!"
        ),
        ReadingQ(
            "The Life of Ada Lovelace", "Biography",
            "Born in London in 1815, Ada Lovelace showed a remarkable flair for mathematics. In 1843, she published notes containing the first algorithm written for a computing machine.",
            "What type of text is this?", "Biography",
            listOf("Autobiography", "Persuasive leaflet", "Instruction manual"),
            "Third-person ('she') life events in date order tell the true story of someone's life — a biography!"
        ),
        ReadingQ(
            "Dear Councillor Hughes,", "Letter",
            "I am writing to request a zebra crossing outside Oakwood Primary School. Traffic speeds past at 8:30 a.m. each morning. Yours sincerely, A. Patel.",
            "What type of text is this?", "Formal persuasive letter",
            listOf("Fairy tale", "Recipe instructions", "Comic strip"),
            "A formal greeting ('Dear Councillor...'), polite request, and 'Yours sincerely' mark a formal letter!"
        ),
        ReadingQ(
            "Should School Uniforms Be Compulsory?", "Discussion",
            "Supporters argue that uniforms build pride and save time each morning. On the other hand, critics believe pupils should be free to express their individuality.",
            "What type of text is this?", "Balanced argument",
            listOf("Personal diary", "Fairy story", "Recipe"),
            "Presenting both 'Supporters argue...' and 'On the other hand, critics believe...' marks a balanced argument!"
        )
    )
    // Ordered easy -> hard: whole-text summary & 2h comparisons -> 2f structural analysis (indices 6..9 include 6..8 in mid window)
    private val compareSummaryL5 = listOf(
        ReadingQ(
            "From Tadpole to Frog", "Explanation",
            "First, tiny eggs hatch into swimming tadpoles with gills. Over several weeks, back legs sprout, tails shrink, and lungs form so the young froglet can hop onto land.",
            "Which summary best captures the whole extract?", "Tadpoles gradually transform into land-dwelling frogs",
            listOf("Frogs strongly prefer freezing winter garden ponds", "Swimming tadpoles keep their long tails for life", "Freshwater fish and frogs live deep in the ocean"),
            "A strong summary covers the whole transformation from egg to land frog."
        ),
        ReadingQ(
            "Two Views on Homework", "Debate",
            "Ella argues that short daily reading boosts confidence without taking up the whole evening. Marcus disagrees, claiming children need completely free evenings for sport and rest.",
            "How do Ella's and Marcus's viewpoints differ?", "Ella supports short reading; Marcus wants homework-free evenings",
            listOf("Both pupils think children should do 3 hours of daily homework", "Both pupils want to ban evening sport and club activities", "Ella strongly dislikes reading; Marcus enjoys long essays"),
            "Domain 2h: compare both speakers' exact arguments cleanly!"
        ),
        ReadingQ(
            "Saving the Red Squirrel", "Conservation",
            "Red squirrels once thrived across Britain, but habitat loss and competition from grey squirrels reduced their numbers sharply. Today, planting native pinewoods helps protect remaining red squirrel strongholds.",
            "Which sentence BEST summarises the whole extract?", "Red squirrels declined, so woodland projects now help protect them",
            listOf("Grey squirrels now only survive in the far north of Scotland", "Red squirrels prefer nesting beside busy city main roads", "Ancient native pinewoods completely stopped growing across Britain"),
            "A complete summary captures both the problem (decline) and the solution (woodland protection)."
        ),
        ReadingQ(
            "City vs Countryside", "Comparison",
            "Living in a city puts museums, trains, and busy shops within walking distance, though streets can feel noisy. Countryside villages offer peaceful meadows and starry skies, yet buses run far less often.",
            "What key trade-off does the extract highlight?", "Cities offer convenience with noise; villages offer peace with fewer buses",
            listOf("Big cities have no museums at all and villages have no green meadows", "Both busy cities and quiet villages share identical bus timetables", "Only quiet countryside villages ever experience starry night skies"),
            "Domain 2h: notice how the text balances pros and cons of both settings."
        ),
        ReadingQ(
            "Two Explorers", "Comparison",
            "While Captain Ward carefully charted every reef before advancing, his rival Captain Drake relied on instinct and raced through uncharted straits at full sail.",
            "How did the two captains' methods contrast?", "Ward was cautious and methodical; Drake was bold and risk-taking",
            listOf("Both rival captains completely refused to leave their safe harbour", "Captain Ward raced ahead recklessly; Captain Drake carefully drew charts", "Neither explorer owned a sturdy ship or a strong wooden sailing vessel"),
            "Domain 2h: 'carefully charted' contrasts directly with 'relied on instinct and raced'."
        ),
        ReadingQ(
            "Autumn vs Spring", "Comparison",
            "In October, Sam dreaded the early darkness and biting drizzle on his walk to school. By April, the very same lane felt transformed by blossom-laden boughs and bright morning birdsong.",
            "How does the author contrast the two seasons?", "Dark, gloomy drizzle in October contrasts with bright, lively blossom in April",
            listOf("Both October and April are described as bitterly freezing, dark, and gloomy", "Sam actually walked along two completely different school lanes every single term", "The April weather brought far heavier drizzle and thicker gloom than cold October"),
            "Domain 2h: comparing sensory details across the same setting highlights the seasonal shift!"
        ),
        ReadingQ(
            "Headline and Subheadings", "Structure (2f)",
            "An article about plastic pollution opens with a dramatic question ('Could Our Oceans Soon Hold More Plastic Than Fish?'), followed by three subheadings: 'The Problem', 'Impact on Wildlife', and 'How You Can Help'.",
            "How does this structure help the reader?", "It hooks interest first, then guides the reader from problem to action",
            listOf("It mixes up unrelated ocean facts together in a completely random order", "It deliberately hides the main article topic until the very final paragraph", "It transforms a factual science report into an imaginary magical fairy tale"),
            "Domain 2f: moving from hook → problem → impact → action builds a clear, persuasive structure!"
        ),
        ReadingQ(
            "The Single-Line Paragraph", "Structure (2f)",
            "After three long paragraphs describing the empty corridors of the castle, the author leaves a single sentence on its own line: 'Then the cellar door clicked open.'",
            "Why did the author put that short sentence on a line by itself?", "To create a sudden shock and build dramatic suspense",
            listOf("Because the author ran completely out of descriptive adjectives", "To make the gloomy stone castle feel warm, cheerful, and cosy", "To begin a helpful alphabetical glossary of medieval castle words"),
            "Domain 2f: contrasting long descriptive paragraphs with a lone short line dramatically spikes tension!"
        ),
        ReadingQ(
            "The Sudden Flashback", "Structure (2f)",
            "Paragraph 1 shows old Henry clutching a brass key at the harbour. Paragraph 2 jumps back fifty years to the stormy night his father first placed that key into his palm.",
            "How does the flashback in Paragraph 2 contribute to the story as a whole?", "It explains why the brass key matters so deeply to Henry",
            listOf("It proves Henry accidentally lost his key out at sea", "It suddenly turns the story into a factual science report", "It hides the windy harbour setting from the reader"),
            "A flashback reveals vital backstory that deepens meaning in the present scene!"
        ),
        ReadingQ(
            "The Circular Ending", "Story Structure",
            "The novel opens with Maya watching a solitary red kite circle above the grey moor on her first lonely morning. In the final chapter, the same red kite glides overhead as Maya laughs with her new friends.",
            "What effect does repeating the red kite image at the end have?", "It shows how much Maya's happiness has changed since the start",
            listOf("It proves the author completely forgot the very first chapter", "It turns the entire novel into a factual wildlife spotter guide", "It suggests poor Maya is still feeling just as lonely outside"),
            "A circular structure echoes an opening image to highlight a character's transformation!"
        )
    )

    fun generateReadingSummary(level: Int, scale: Double, rng: Random): MathQuestion = when (level) {
        1 -> {
            val picked = pickPhased(storySequencesAll, scale, rng)
            val steps = picked.value
            sentenceBuilderQuestion(
                "eng_reading_summary", 1, picked.scale,
                "Put the story steps in order from first to last",
                steps, true,
                "In order: ${steps.joinToString(" → ")}.",
                "Put the events in time order", rng
            )
        }
        2 -> {
            val picked = pickPhased(mainIdeas, scale, rng)
            val item = picked.value
            MathQuestion(
                id = nextId("eng_reading_summary"), categoryId = "eng_reading_summary", level = 2, relativeScale = picked.scale,
                prompt = "Read the paragraph and find the main idea",
                focusText = item.prompt,
                englishVisual = EnglishVisual.ReadingPassageCard(item.title, item.genre, item.passage),
                inputMode = InputMode.MULTIPLE_CHOICE, correctAnswer = item.answer, choices = uniqueChoices(item.answer, item.distractors, 4, rng),
                explanation = item.explanation, speechText = item.passage
            )
        }
        3 -> {
            val picked = pickPhased(nonFictionFeatures, scale, rng)
            val (itemPrompt, ans, dist) = picked.value
            MathQuestion(
                id = nextId("eng_reading_summary"), categoryId = "eng_reading_summary", level = 3, relativeScale = picked.scale,
                prompt = "Identify the non-fiction text feature",
                englishVisual = EnglishVisual.NonFictionFeatureCard(clueText = itemPrompt),
                inputMode = InputMode.MULTIPLE_CHOICE,
                correctAnswer = ans, choices = uniqueChoices(ans, dist, 4, rng),
                explanation = "Knowing non-fiction layout features (Contents, Index, Glossary, Captions) helps you find facts fast!"
            )
        }
        4 -> {
            val picked = pickPhased(genrePurpose, scale, rng)
            val item = picked.value
            MathQuestion(
                id = nextId("eng_reading_summary"), categoryId = "eng_reading_summary", level = 4, relativeScale = picked.scale,
                prompt = "Read the extract and identify its genre or purpose",
                focusText = item.prompt,
                englishVisual = EnglishVisual.ReadingPassageCard(item.title, "Text Extract", item.passage),
                inputMode = InputMode.MULTIPLE_CHOICE, correctAnswer = item.answer, choices = uniqueChoices(item.answer, item.distractors, 4, rng),
                explanation = item.explanation, speechText = item.passage
            )
        }
        else -> {
            val picked = pickPhased(compareSummaryL5, scale, rng)
            val item = picked.value
            MathQuestion(
                id = nextId("eng_reading_summary"), categoryId = "eng_reading_summary", level = 5, relativeScale = picked.scale,
                prompt = "Read the extract and summarise or analyse its structure",
                focusText = item.prompt,
                englishVisual = EnglishVisual.ReadingPassageCard(item.title, item.genre, item.passage),
                inputMode = InputMode.MULTIPLE_CHOICE, correctAnswer = item.answer, choices = uniqueChoices(item.answer, item.distractors, 4, rng),
                explanation = item.explanation, speechText = item.passage
            )
        }
    }
}
