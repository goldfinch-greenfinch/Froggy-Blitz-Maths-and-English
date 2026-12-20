package com.example.domain.curriculum

import com.example.R

enum class CurriculumStrand(val displayName: String) {
    // Maths strands
    NUMBER("Number"),
    CALCULATION("Calculation"),
    MEASUREMENT("Measurement"),
    GEOMETRY("Geometry"),
    FRACTIONS_DECIMAL("Fractions & %"),
    STATISTICS_ALGEBRA("Data & Algebra"),
    // English strands
    ENG_PHONICS("Phonics"),
    ENG_SPELLING("Spelling"),
    ENG_VOCABULARY("Vocabulary"),
    ENG_GRAMMAR("Grammar"),
    ENG_PUNCTUATION("Punctuation"),
    ENG_READING("Reading")
}

data class CategoryPrerequisite(
    val categoryId: String,
    val minLevel: Int // Must reach at least this level (1..5) in the prerequisite topic
)

data class MathCategory(
    val id: String,
    val title: String,
    val shortTitle: String,
    val description: String,
    val strand: CurriculumStrand,
    val subject: Subject = Subject.MATHS,
    val curriculumOrder: Int, // 1..42 ordered by UK primary curriculum progression
    val startYearGroup: Int, // 0 = Reception, 1..6 = Year 1..6
    val baseDifficultyRank: Double, // Unified UK difficulty rank at Level 1 entry (0.0 .. 6.28)
    val levelSlope: Double = 0.90, // Difficulty rank climb per 20-point level inside this topic
    val prerequisites: List<CategoryPrerequisite> = emptyList(),
    val keyStageLabel: String,
    val targetFluencyMs: Long,
    val outlierCeilingMs: Long,
    val weight: Double,
    val levelTitles: List<String> // exactly 5 levels
)

data class AvatarOption(
    val key: String,
    val label: String,
    val drawableRes: Int? = null,
    val badgeColorHex: Long,
    val accentColorHex: Long
)

data class AchievementDefinition(
    val id: String,
    val title: String,
    val subtitle: String,
    val badgeIconKey: String,
    val stampId: String,
    val targetLevelHint: Int? = null
)

object CurriculumRegistry {

    val avatars: List<AvatarOption> = listOf(
        AvatarOption("tree_frog", "Tree Frog", R.drawable.img_frog_tree, 0xFFDFF7DF, 0xFF28A745),
        AvatarOption("dart_frog", "Blue Dart", R.drawable.img_frog_dart, 0xFFD9EEFF, 0xFF2563EB),
        AvatarOption("crown_frog", "Frog Prince", R.drawable.img_frog_prince, 0xFFFFF2CC, 0xFFE5A100),
        AvatarOption("bullfrog", "Bullfrog", null, 0xFFE3F2D3, 0xFF4F8A2B),
        AvatarOption("strawberry_frog", "Strawberry", null, 0xFFFFE1E4, 0xFFE53E51),
        AvatarOption("golden_frog", "Golden Toad", null, 0xFFFFF3C4, 0xFFF59E0B),
        AvatarOption("glass_frog", "Glass Frog", null, 0xFFD7FAF0, 0xFF14B8A6),
        AvatarOption("pacman_frog", "Pacman Frog", null, 0xFFECFAD2, 0xFF7CB518),
        AvatarOption("rain_frog", "Rain Frog", null, 0xFFFFEBDC, 0xFFD98A54),
        AvatarOption("ninja_frog", "Ninja Frog", null, 0xFFD5F3EA, 0xFF0E7C66)
    )

    private val legacyAvatarMap = mapOf(
        "fox" to "tree_frog",
        "owl" to "dart_frog",
        "panda" to "crown_frog",
        "dino" to "bullfrog",
        "rocket" to "ninja_frog",
        "bee" to "golden_frog",
        "octopus" to "strawberry_frog",
        "cat" to "rain_frog",
        "penguin" to "glass_frog",
        "robot" to "pacman_frog"
    )

    fun avatarByKey(key: String): AvatarOption {
        val resolvedKey = legacyAvatarMap[key] ?: key
        return avatars.firstOrNull { it.key == resolvedKey } ?: avatars.first()
    }

    val categories: List<MathCategory> = listOf(
        // === EYFS / RECEPTION ROOTS (No prerequisites) ===
        MathCategory(
            id = "counting",
            title = "Counting & Number Lines",
            shortTitle = "Counting",
            description = "Subitising dots, counting on, and filling number lines.",
            strand = CurriculumStrand.NUMBER,
            curriculumOrder = 1,
            startYearGroup = 0,
            baseDifficultyRank = 0.00,
            levelSlope = 0.85,
            prerequisites = emptyList(),
            keyStageLabel = "EYFS–KS1",
            targetFluencyMs = 3800L,
            outlierCeilingMs = 15000L,
            weight = 0.85,
            levelTitles = listOf("Dots 1–5", "Dots 6–12", "Number Lines", "Skip Counting", "Big Number Steps")
        ),
        MathCategory(
            id = "number_bonds",
            title = "Number Bonds",
            shortTitle = "Bonds",
            description = "Pairs of numbers that make 5, 10, 20, and 100.",
            strand = CurriculumStrand.NUMBER,
            curriculumOrder = 2,
            startYearGroup = 0,
            baseDifficultyRank = 0.20,
            levelSlope = 0.90,
            prerequisites = emptyList(),
            keyStageLabel = "EYFS–KS1",
            targetFluencyMs = 3500L,
            outlierCeilingMs = 15000L,
            weight = 0.95,
            levelTitles = listOf("Make 5", "Ten-Frame Bonds", "Mental Bonds to 10", "Bonds to 20", "Bonds to 100")
        ),
        MathCategory(
            id = "shapes_geometry",
            title = "Shapes & Geometry",
            shortTitle = "Shapes",
            description = "2D shapes, sides and vertices, angles, perimeter, and area.",
            strand = CurriculumStrand.GEOMETRY,
            curriculumOrder = 3,
            startYearGroup = 0,
            baseDifficultyRank = 0.40,
            levelSlope = 1.00,
            prerequisites = emptyList(),
            keyStageLabel = "EYFS–KS2",
            targetFluencyMs = 5500L,
            outlierCeilingMs = 20000L,
            weight = 1.00,
            levelTitles = listOf("2D Shapes", "Sides & Corners", "Types of Angles", "Perimeter", "Area of Shapes")
        ),

        // === EARLY KS1 (RECEPTION → YEAR 1 FOUNDATIONS) ===
        MathCategory(
            id = "doubles_halves",
            title = "Doubles & Halves",
            shortTitle = "Doubles",
            description = "Doubling numbers visually and mentally, plus finding exact halves.",
            strand = CurriculumStrand.CALCULATION,
            curriculumOrder = 4,
            startYearGroup = 0,
            baseDifficultyRank = 0.60,
            levelSlope = 0.90,
            prerequisites = listOf(CategoryPrerequisite("counting", 2)),
            keyStageLabel = "EYFS–KS1",
            targetFluencyMs = 3800L,
            outlierCeilingMs = 16000L,
            weight = 0.95,
            levelTitles = listOf("Visual Doubles 1–6", "Doubles to 12", "Halves to 24", "2-Digit Doubles", "Big Doubles & Halves")
        ),
        MathCategory(
            id = "odd_even_ordering",
            title = "Odd, Even & Ordering",
            shortTitle = "Odd & Order",
            description = "Odd and even numbers, ordinals (1st–20th), number words, 1/10 more or less, and ordering.",
            strand = CurriculumStrand.NUMBER,
            curriculumOrder = 5,
            startYearGroup = 1,
            baseDifficultyRank = 0.75,
            levelSlope = 0.85,
            prerequisites = listOf(CategoryPrerequisite("counting", 2)),
            keyStageLabel = "KS1",
            targetFluencyMs = 4800L,
            outlierCeilingMs = 18000L,
            weight = 0.90,
            levelTitles = listOf("Odd or Even", "Ordinals & Words", "1 & 10 More/Less", "Ordering Numbers", "Odd/Even Rules & 3-Digit")
        ),
        MathCategory(
            id = "addition",
            title = "Addition",
            shortTitle = "Addition",
            description = "Adding single digits, bridging tens, mental compensation, and sums up to 4 digits.",
            strand = CurriculumStrand.CALCULATION,
            curriculumOrder = 6,
            startYearGroup = 1,
            baseDifficultyRank = 0.90,
            levelSlope = 1.05,
            prerequisites = listOf(
                CategoryPrerequisite("counting", 2),
                CategoryPrerequisite("number_bonds", 2)
            ),
            keyStageLabel = "KS1–KS2",
            targetFluencyMs = 4000L,
            outlierCeilingMs = 18000L,
            weight = 1.25,
            levelTitles = listOf("Adding within 10", "Bridging 10 (to 20)", "2-Digit + 1-Digit", "2-Digit + 2-Digit", "3- & 4-Digit Sums")
        ),
        MathCategory(
            id = "place_value",
            title = "Place Value",
            shortTitle = "Place Value",
            description = "Tens, ones, hundreds blocks, comparing numbers, and rounding.",
            strand = CurriculumStrand.NUMBER,
            curriculumOrder = 7,
            startYearGroup = 1,
            baseDifficultyRank = 1.05,
            levelSlope = 0.95,
            prerequisites = listOf(CategoryPrerequisite("counting", 2)),
            keyStageLabel = "KS1–KS2",
            targetFluencyMs = 5000L,
            outlierCeilingMs = 20000L,
            weight = 1.00,
            levelTitles = listOf("Tens & Ones", "Blocks to 99", "Digit Values", "Compare < = >", "Rounding")
        ),
        MathCategory(
            id = "subtraction",
            title = "Subtraction",
            shortTitle = "Subtract",
            description = "Taking away, bridging down through 10, subtracting across zeroes, and 4-digit differences.",
            strand = CurriculumStrand.CALCULATION,
            curriculumOrder = 8,
            startYearGroup = 1,
            baseDifficultyRank = 1.20,
            levelSlope = 1.05,
            prerequisites = listOf(CategoryPrerequisite("addition", 2)),
            keyStageLabel = "KS1–KS2",
            targetFluencyMs = 4500L,
            outlierCeilingMs = 18000L,
            weight = 1.20,
            levelTitles = listOf("Within 10", "Bridging 10", "2-Digit − 1-Digit", "2-Digit − 2-Digit", "3- & 4-Digit Differences")
        ),
        MathCategory(
            id = "calendar_dates",
            title = "Calendar & Months",
            shortTitle = "Calendar",
            description = "Days of the week, months of the year, days in each month, and reading calendars.",
            strand = CurriculumStrand.MEASUREMENT,
            curriculumOrder = 9,
            startYearGroup = 1,
            baseDifficultyRank = 1.32,
            levelSlope = 0.85,
            prerequisites = listOf(CategoryPrerequisite("counting", 2)),
            keyStageLabel = "KS1–KS2",
            targetFluencyMs = 5500L,
            outlierCeilingMs = 22000L,
            weight = 0.85,
            levelTitles = listOf("Days of the Week", "Months & Seasons", "Read a Calendar", "Days in Months", "Weeks & Intervals")
        ),
        MathCategory(
            id = "measurement_length",
            title = "Measurement & Length",
            shortTitle = "Length",
            description = "Reading rulers in cm and mm, offset measurements, and converting lengths.",
            strand = CurriculumStrand.MEASUREMENT,
            curriculumOrder = 10,
            startYearGroup = 1,
            baseDifficultyRank = 1.45,
            levelSlope = 0.90,
            prerequisites = listOf(
                CategoryPrerequisite("counting", 2),
                CategoryPrerequisite("place_value", 2)
            ),
            keyStageLabel = "KS1–KS2",
            targetFluencyMs = 6000L,
            outlierCeilingMs = 22000L,
            weight = 0.95,
            levelTitles = listOf("Ruler (cm)", "Half-cm & mm", "Offset Ruler", "cm, mm & m", "km & Length Problems")
        ),

        // === LATE YEAR 1 / APPLIED KS1 ===
        MathCategory(
            id = "uk_money",
            title = "UK Money",
            shortTitle = "Money",
            description = "Counting British coins and notes, combining pounds and pence, shopping totals, and change.",
            strand = CurriculumStrand.MEASUREMENT,
            curriculumOrder = 11,
            startYearGroup = 1,
            baseDifficultyRank = 1.60,
            levelSlope = 0.95,
            prerequisites = listOf(
                CategoryPrerequisite("addition", 2),
                CategoryPrerequisite("place_value", 2)
            ),
            keyStageLabel = "KS1–KS2",
            targetFluencyMs = 6000L,
            outlierCeilingMs = 22000L,
            weight = 1.00,
            levelTitles = listOf("Small Coins (1p–10p)", "Coins to 99p", "Pounds, Notes & Pence", "Change from £1", "Shopping & Change")
        ),
        MathCategory(
            id = "time_clocks",
            title = "Time & Clocks",
            shortTitle = "Clocks",
            description = "Reading analogue and Roman-numeral clocks, 24-hour time, durations, and time conversions.",
            strand = CurriculumStrand.MEASUREMENT,
            curriculumOrder = 12,
            startYearGroup = 1,
            baseDifficultyRank = 1.72,
            levelSlope = 0.95,
            prerequisites = listOf(CategoryPrerequisite("counting", 3)),
            keyStageLabel = "KS1–KS2",
            targetFluencyMs = 6500L,
            outlierCeilingMs = 24000L,
            weight = 1.05,
            levelTitles = listOf("O'Clock & Half Past", "Quarter Past & To", "5-Minute Marks", "Exact & Roman Clocks", "24h, Units & Duration")
        ),
        MathCategory(
            id = "capacity_jugs",
            title = "Capacity & Jugs",
            shortTitle = "Capacity",
            description = "Reading liquid volumes in ml and litres, pouring, and unit conversions.",
            strand = CurriculumStrand.MEASUREMENT,
            curriculumOrder = 13,
            startYearGroup = 2,
            baseDifficultyRank = 1.85,
            levelSlope = 0.90,
            prerequisites = listOf(
                CategoryPrerequisite("place_value", 2),
                CategoryPrerequisite("measurement_length", 2)
            ),
            keyStageLabel = "KS1–KS2",
            targetFluencyMs = 6000L,
            outlierCeilingMs = 22000L,
            weight = 0.90,
            levelTitles = listOf("Jugs in 100ml", "Jugs in 50ml", "Fine Scales (25ml)", "ml ↔ Litres", "Pouring Problems")
        ),
        MathCategory(
            id = "mass_scales",
            title = "Mass & Scales",
            shortTitle = "Scales",
            description = "Reading kitchen dial scales in grams and kilograms, and converting mass.",
            strand = CurriculumStrand.MEASUREMENT,
            curriculumOrder = 14,
            startYearGroup = 2,
            baseDifficultyRank = 1.98,
            levelSlope = 0.90,
            prerequisites = listOf(
                CategoryPrerequisite("place_value", 2),
                CategoryPrerequisite("measurement_length", 2)
            ),
            keyStageLabel = "KS1–KS2",
            targetFluencyMs = 6000L,
            outlierCeilingMs = 22000L,
            weight = 0.90,
            levelTitles = listOf("Simple Scales (100g)", "Scales in 50g Steps", "Fine Scales (25g)", "Grams ↔ Kilograms", "Mixed Mass Problems")
        ),
        MathCategory(
            id = "pictograms_tallies",
            title = "Tallies, Pictograms & Sorting",
            shortTitle = "Pictograms",
            description = "Tally charts, scaled pictograms with half-symbols, Venn diagrams, and two-way tables.",
            strand = CurriculumStrand.STATISTICS_ALGEBRA,
            curriculumOrder = 15,
            startYearGroup = 2,
            baseDifficultyRank = 2.10,
            levelSlope = 0.90,
            prerequisites = listOf(
                CategoryPrerequisite("counting", 3),
                CategoryPrerequisite("addition", 2)
            ),
            keyStageLabel = "KS1–KS2",
            targetFluencyMs = 6500L,
            outlierCeilingMs = 24000L,
            weight = 0.95,
            levelTitles = listOf("Tally Charts", "Scaled Pictograms", "Half-Symbol Pictograms", "Venn & Sorting", "Two-Way Tables")
        ),

        // === YEAR 2 CORE CALCULATION & REASONING ===
        MathCategory(
            id = "multiplication",
            title = "Times Tables",
            shortTitle = "Multiply",
            description = "Arrays, 2/5/10 tables, full 12×12 fluency, 3-number products, and multi-digit multiplication.",
            strand = CurriculumStrand.CALCULATION,
            curriculumOrder = 16,
            startYearGroup = 2,
            baseDifficultyRank = 2.22,
            levelSlope = 1.00,
            prerequisites = listOf(
                CategoryPrerequisite("addition", 2),
                CategoryPrerequisite("doubles_halves", 2),
                CategoryPrerequisite("counting", 3)
            ),
            keyStageLabel = "KS1–KS2",
            targetFluencyMs = 3500L,
            outlierCeilingMs = 16000L,
            weight = 1.30,
            levelTitles = listOf("Starter 1, 2 & 5×", "2, 5 & 10 Tables", "3, 4 & 8 Tables", "All Tables to 12×12", "3-Factor & Multi-Digit")
        ),
        MathCategory(
            id = "number_sequences",
            title = "Patterns & Sequences",
            shortTitle = "Patterns",
            description = "Spotting ascending, descending, doubling, and multi-step number rules.",
            strand = CurriculumStrand.NUMBER,
            curriculumOrder = 17,
            startYearGroup = 2,
            baseDifficultyRank = 2.34,
            levelSlope = 0.95,
            prerequisites = listOf(
                CategoryPrerequisite("addition", 2),
                CategoryPrerequisite("subtraction", 2)
            ),
            keyStageLabel = "KS1–KS2",
            targetFluencyMs = 5500L,
            outlierCeilingMs = 22000L,
            weight = 0.95,
            levelTitles = listOf("Skip Steps (+2/+5/+10)", "Counting Back", "Middle Missing Term", "Doubling & 25s", "Growing Rules")
        ),
        MathCategory(
            id = "symmetry_3d",
            title = "Symmetry & 3D Shapes",
            shortTitle = "3D & Sym",
            description = "Spotting lines of symmetry and exploring faces, edges, and vertices of 3D solids.",
            strand = CurriculumStrand.GEOMETRY,
            curriculumOrder = 18,
            startYearGroup = 2,
            baseDifficultyRank = 2.46,
            levelSlope = 0.90,
            prerequisites = listOf(CategoryPrerequisite("shapes_geometry", 2)),
            keyStageLabel = "KS1–KS2",
            targetFluencyMs = 6000L,
            outlierCeilingMs = 22000L,
            weight = 0.95,
            levelTitles = listOf("Symmetry Check", "Lines of Symmetry", "Name 3D Solids", "Faces & Vertices", "Edges & 3D Properties")
        ),
        MathCategory(
            id = "division",
            title = "Division",
            shortTitle = "Division",
            description = "Halving, sharing, inverse times tables, remainders, and 3-digit or 2-digit division.",
            strand = CurriculumStrand.CALCULATION,
            curriculumOrder = 19,
            startYearGroup = 2,
            baseDifficultyRank = 2.58,
            levelSlope = 1.00,
            prerequisites = listOf(
                CategoryPrerequisite("multiplication", 2),
                CategoryPrerequisite("doubles_halves", 2)
            ),
            keyStageLabel = "KS1–KS2",
            targetFluencyMs = 4500L,
            outlierCeilingMs = 18000L,
            weight = 1.15,
            levelTitles = listOf("Halves, 5s & 10s", "Divide by 3, 4 & 8", "Inverse Tables", "Remainders", "Short & Long Division")
        ),
        MathCategory(
            id = "fractions",
            title = "Fractions",
            shortTitle = "Fractions",
            description = "Visual shaded pies and bars, fractions of amounts, and equivalents.",
            strand = CurriculumStrand.FRACTIONS_DECIMAL,
            curriculumOrder = 20,
            startYearGroup = 2,
            baseDifficultyRank = 2.70,
            levelSlope = 1.00,
            prerequisites = listOf(
                CategoryPrerequisite("doubles_halves", 2),
                CategoryPrerequisite("division", 2)
            ),
            keyStageLabel = "KS1–KS2",
            targetFluencyMs = 6000L,
            outlierCeilingMs = 22000L,
            weight = 1.20,
            levelTitles = listOf("Unit Fractions", "Shaded Fractions", "Fractions of Amounts", "Equivalent Fractions", "Add & Subtract")
        ),
        MathCategory(
            id = "turns_compass",
            title = "Turns & Compass",
            shortTitle = "Compass",
            description = "Quarter and half turns, clockwise & anticlockwise, and 8-point compass points.",
            strand = CurriculumStrand.GEOMETRY,
            curriculumOrder = 21,
            startYearGroup = 2,
            baseDifficultyRank = 2.80,
            levelSlope = 0.90,
            prerequisites = listOf(CategoryPrerequisite("shapes_geometry", 4)),
            keyStageLabel = "KS1–KS2",
            targetFluencyMs = 6000L,
            outlierCeilingMs = 22000L,
            weight = 0.90,
            levelTitles = listOf("Quarter & Half Turns", "4-Point Compass", "Clockwise & Anti", "8-Point Compass", "Degrees of Turn")
        ),
        MathCategory(
            id = "data_charts",
            title = "Charts & Data",
            shortTitle = "Charts",
            description = "Reading bar charts, comparing columns, and finding totals or differences.",
            strand = CurriculumStrand.STATISTICS_ALGEBRA,
            curriculumOrder = 22,
            startYearGroup = 2,
            baseDifficultyRank = 2.90,
            levelSlope = 0.90,
            prerequisites = listOf(
                CategoryPrerequisite("addition", 2),
                CategoryPrerequisite("subtraction", 2),
                CategoryPrerequisite("pictograms_tallies", 2)
            ),
            keyStageLabel = "KS1–KS2",
            targetFluencyMs = 6500L,
            outlierCeilingMs = 24000L,
            weight = 0.90,
            levelTitles = listOf("Read Bars", "Most & Least", "Scaled Bars", "How Many More?", "Totals & Mean")
        ),

        // === LOWER KS2 (YEARS 3–4) ===
        MathCategory(
            id = "word_problems",
            title = "Word Problems",
            shortTitle = "Stories",
            description = "Real-life maths stories combining addition, sharing, shopping, and multi-step reasoning.",
            strand = CurriculumStrand.CALCULATION,
            curriculumOrder = 23,
            startYearGroup = 3,
            baseDifficultyRank = 3.05,
            levelSlope = 1.00,
            prerequisites = listOf(
                CategoryPrerequisite("addition", 3),
                CategoryPrerequisite("subtraction", 2)
            ),
            keyStageLabel = "KS1–KS2",
            targetFluencyMs = 8000L,
            outlierCeilingMs = 28000L,
            weight = 1.15,
            levelTitles = listOf("Simple Stories", "Take-Away Tales", "Equal Groups", "Two-Step Puzzles", "SATs Reasoning")
        ),
        MathCategory(
            id = "lines_polygons",
            title = "Lines, Polygons & Nets",
            shortTitle = "Polygons",
            description = "Parallel and perpendicular lines, classifying triangles and quadrilaterals, regular polygons, and 3D nets.",
            strand = CurriculumStrand.GEOMETRY,
            curriculumOrder = 24,
            startYearGroup = 3,
            baseDifficultyRank = 3.25,
            levelSlope = 0.90,
            prerequisites = listOf(
                CategoryPrerequisite("shapes_geometry", 3),
                CategoryPrerequisite("symmetry_3d", 2)
            ),
            keyStageLabel = "KS2",
            targetFluencyMs = 6000L,
            outlierCeilingMs = 24000L,
            weight = 1.00,
            levelTitles = listOf("Types of Lines", "Triangles", "Quadrilaterals", "Regular & Reflex", "3D Shape Nets")
        ),
        MathCategory(
            id = "large_numbers_rounding",
            title = "Big Numbers & Rounding",
            shortTitle = "Millions",
            description = "Place value up to 10,000,000, partitioning big numbers, rounding to 10,000/100,000/1,000,000, and estimation.",
            strand = CurriculumStrand.NUMBER,
            curriculumOrder = 25,
            startYearGroup = 4,
            baseDifficultyRank = 3.50,
            levelSlope = 0.90,
            prerequisites = listOf(
                CategoryPrerequisite("place_value", 4),
                CategoryPrerequisite("odd_even_ordering", 3)
            ),
            keyStageLabel = "KS2",
            targetFluencyMs = 6000L,
            outlierCeilingMs = 24000L,
            weight = 1.00,
            levelTitles = listOf("4-Digit & 1,000 More", "Up to 1,000,000", "Numbers to 10 Million", "Round Big Numbers", "Order & Estimate")
        ),
        MathCategory(
            id = "roman_numerals",
            title = "Roman Numerals",
            shortTitle = "Roman",
            description = "Reading and converting Roman numerals from I to M (Year 4–5 UK curriculum).",
            strand = CurriculumStrand.NUMBER,
            curriculumOrder = 26,
            startYearGroup = 4,
            baseDifficultyRank = 3.68,
            levelSlope = 0.85,
            prerequisites = listOf(
                CategoryPrerequisite("place_value", 3),
                CategoryPrerequisite("addition", 3)
            ),
            keyStageLabel = "KS2",
            targetFluencyMs = 5500L,
            outlierCeilingMs = 22000L,
            weight = 0.85,
            levelTitles = listOf("I to XII", "Up to XXX (30)", "Up to LX (60)", "Up to C (100)", "Hundreds & M")
        ),
        MathCategory(
            id = "negative_temp",
            title = "Negatives & Temp",
            shortTitle = "Temp",
            description = "Reading thermometers below zero and calculating across zero on the number line.",
            strand = CurriculumStrand.NUMBER,
            curriculumOrder = 27,
            startYearGroup = 4,
            baseDifficultyRank = 3.85,
            levelSlope = 0.90,
            prerequisites = listOf(CategoryPrerequisite("subtraction", 3)),
            keyStageLabel = "KS2",
            targetFluencyMs = 6000L,
            outlierCeilingMs = 24000L,
            weight = 1.00,
            levelTitles = listOf("Read Thermometer", "Warmer & Colder", "Cross Zero", "Temp Difference", "Negative Sums")
        ),
        MathCategory(
            id = "powers_of_ten",
            title = "× & ÷ by 10, 100, 1000",
            shortTitle = "×10/100",
            description = "Shifting place-value digits when multiplying and dividing whole numbers and decimals by 10, 100, and 1,000.",
            strand = CurriculumStrand.CALCULATION,
            curriculumOrder = 28,
            startYearGroup = 4,
            baseDifficultyRank = 4.02,
            levelSlope = 0.90,
            prerequisites = listOf(
                CategoryPrerequisite("place_value", 3),
                CategoryPrerequisite("multiplication", 2)
            ),
            keyStageLabel = "KS2",
            targetFluencyMs = 4500L,
            outlierCeilingMs = 20000L,
            weight = 1.05,
            levelTitles = listOf("× 10 & × 100", "÷ 10 & ÷ 100", "× & ÷ by 1,000", "Decimals × 10/100/1000", "Decimals ÷ 10/100/1000")
        ),
        MathCategory(
            id = "factors_primes",
            title = "Factors, Multiples & Primes",
            shortTitle = "Primes",
            description = "Multiples, factor pairs, common factors, LCM, prime numbers, and prime factors.",
            strand = CurriculumStrand.NUMBER,
            curriculumOrder = 29,
            startYearGroup = 4,
            baseDifficultyRank = 4.20,
            levelSlope = 0.90,
            prerequisites = listOf(
                CategoryPrerequisite("multiplication", 3),
                CategoryPrerequisite("division", 2)
            ),
            keyStageLabel = "KS2",
            targetFluencyMs = 6000L,
            outlierCeilingMs = 24000L,
            weight = 1.00,
            levelTitles = listOf("Multiples", "Factor Pairs", "Common Factors (HCF)", "Common Multiples (LCM)", "Primes & Prime Factors")
        ),
        MathCategory(
            id = "decimals_percent",
            title = "Decimals & %",
            shortTitle = "Decimals",
            description = "Tenths and hundredths grids, decimal sums, fraction-decimal-% equivalents, and percentage problems.",
            strand = CurriculumStrand.FRACTIONS_DECIMAL,
            curriculumOrder = 30,
            startYearGroup = 4,
            baseDifficultyRank = 4.38,
            levelSlope = 0.95,
            prerequisites = listOf(
                CategoryPrerequisite("fractions", 3),
                CategoryPrerequisite("place_value", 3)
            ),
            keyStageLabel = "Upper KS2",
            targetFluencyMs = 5500L,
            outlierCeilingMs = 22000L,
            weight = 1.10,
            levelTitles = listOf("Hundred Squares", "Decimal Sums", "10%, 25% & 50%", "FDP Equivalents", "Tricky & Reverse %")
        ),
        MathCategory(
            id = "decimal_mastery",
            title = "Decimal Place Value & Ops",
            shortTitle = "Decimals+",
            description = "Tenths, hundredths and thousandths, ordering and rounding decimals, complements to 1, and decimal ×/÷.",
            strand = CurriculumStrand.FRACTIONS_DECIMAL,
            curriculumOrder = 31,
            startYearGroup = 4,
            baseDifficultyRank = 4.52,
            levelSlope = 0.95,
            prerequisites = listOf(
                CategoryPrerequisite("decimals_percent", 2),
                CategoryPrerequisite("powers_of_ten", 2)
            ),
            keyStageLabel = "Upper KS2",
            targetFluencyMs = 6000L,
            outlierCeilingMs = 24000L,
            weight = 1.05,
            levelTitles = listOf("Tenths & Thousandths", "Compare & Order Decimals", "Rounding Decimals", "Complements & 2 d.p.", "Multiply & Divide Decimals")
        ),
        MathCategory(
            id = "coordinates_grids",
            title = "Coordinates & Grids",
            shortTitle = "Grids",
            description = "Plotting and reading (x, y) coordinates, translations, missing polygon vertices, and 4-quadrant reflections.",
            strand = CurriculumStrand.GEOMETRY,
            curriculumOrder = 32,
            startYearGroup = 4,
            baseDifficultyRank = 4.66,
            levelSlope = 0.90,
            prerequisites = listOf(
                CategoryPrerequisite("place_value", 2),
                CategoryPrerequisite("negative_temp", 2)
            ),
            keyStageLabel = "Upper KS2",
            targetFluencyMs = 6500L,
            outlierCeilingMs = 24000L,
            weight = 1.00,
            levelTitles = listOf("Read (x, y) Grid", "Spot the Point", "Shifts & Vertices", "4 Quadrants", "Reflections & Shapes")
        ),

        // === UPPER KS2 (YEARS 5–6) ===
        MathCategory(
            id = "squares_cubes",
            title = "Squares & Cubes",
            shortTitle = "Squares",
            description = "Square numbers, square roots, cube numbers, and index expressions.",
            strand = CurriculumStrand.NUMBER,
            curriculumOrder = 33,
            startYearGroup = 5,
            baseDifficultyRank = 4.92,
            levelSlope = 0.90,
            prerequisites = listOf(CategoryPrerequisite("multiplication", 3)),
            keyStageLabel = "Upper KS2",
            targetFluencyMs = 5000L,
            outlierCeilingMs = 22000L,
            weight = 0.95,
            levelTitles = listOf("Visual Squares (2²–7²)", "Squares to 12²+", "Square Roots", "Cube Numbers", "Powers Combined")
        ),
        MathCategory(
            id = "fraction_operations",
            title = "Mixed & Fraction Arithmetic",
            shortTitle = "Fractions+",
            description = "Improper fractions and mixed numbers, comparing unlike denominators, multiplying and dividing fractions.",
            strand = CurriculumStrand.FRACTIONS_DECIMAL,
            curriculumOrder = 34,
            startYearGroup = 5,
            baseDifficultyRank = 5.08,
            levelSlope = 0.95,
            prerequisites = listOf(
                CategoryPrerequisite("fractions", 4),
                CategoryPrerequisite("factors_primes", 2)
            ),
            keyStageLabel = "Upper KS2",
            targetFluencyMs = 6500L,
            outlierCeilingMs = 26000L,
            weight = 1.15,
            levelTitles = listOf("Mixed & Improper", "Compare Fractions", "Unlike Add & Subtract", "Multiply Fractions", "Divide & Simplify")
        ),
        MathCategory(
            id = "area_perimeter_plus",
            title = "Composite Area, Triangles & Units",
            shortTitle = "Area+",
            description = "Rectilinear L-shape perimeter and area, triangles, parallelograms, and metric–imperial conversions.",
            strand = CurriculumStrand.MEASUREMENT,
            curriculumOrder = 35,
            startYearGroup = 5,
            baseDifficultyRank = 5.22,
            levelSlope = 0.95,
            prerequisites = listOf(
                CategoryPrerequisite("shapes_geometry", 4),
                CategoryPrerequisite("multiplication", 3)
            ),
            keyStageLabel = "Upper KS2",
            targetFluencyMs = 7000L,
            outlierCeilingMs = 26000L,
            weight = 1.05,
            levelTitles = listOf("L-Shape Perimeter", "L-Shape Area", "Area of Triangles", "Parallelograms", "Metric ↔ Imperial")
        ),
        MathCategory(
            id = "volume_cuboids",
            title = "Volume of Cuboids",
            shortTitle = "Volume",
            description = "Counting 1 cm³ unit cubes and finding cuboid volume using L × W × H.",
            strand = CurriculumStrand.MEASUREMENT,
            curriculumOrder = 36,
            startYearGroup = 5,
            baseDifficultyRank = 5.36,
            levelSlope = 0.90,
            prerequisites = listOf(
                CategoryPrerequisite("multiplication", 3),
                CategoryPrerequisite("symmetry_3d", 2),
                CategoryPrerequisite("shapes_geometry", 3)
            ),
            keyStageLabel = "Upper KS2",
            targetFluencyMs = 6500L,
            outlierCeilingMs = 24000L,
            weight = 0.95,
            levelTitles = listOf("Count Unit Cubes", "2-Layer Cubes", "L × W × H", "Cubes & Cuboids", "Find Missing Side")
        ),
        MathCategory(
            id = "angles_triangles_circles",
            title = "Angles, Triangles & Circles",
            shortTitle = "Angles+",
            description = "Circle parts (radius, diameter, circumference), straight line, full turn, vertically opposite, triangle and quadrilateral angles.",
            strand = CurriculumStrand.GEOMETRY,
            curriculumOrder = 37,
            startYearGroup = 5,
            baseDifficultyRank = 5.50,
            levelSlope = 0.90,
            prerequisites = listOf(
                CategoryPrerequisite("shapes_geometry", 3),
                CategoryPrerequisite("addition", 3),
                CategoryPrerequisite("subtraction", 3)
            ),
            keyStageLabel = "Upper KS2",
            targetFluencyMs = 6500L,
            outlierCeilingMs = 24000L,
            weight = 1.05,
            levelTitles = listOf("Circles & Radius", "Straight Line (180°)", "Full Turn & Opposite", "Triangle Angles", "Quadrilaterals")
        ),
        MathCategory(
            id = "timetables_graphs",
            title = "Timetables, Line & Pie",
            shortTitle = "Graphs",
            description = "Reading bus/train timetables, interpreting line graphs, and pie chart shares and angles.",
            strand = CurriculumStrand.STATISTICS_ALGEBRA,
            curriculumOrder = 38,
            startYearGroup = 5,
            baseDifficultyRank = 5.64,
            levelSlope = 0.90,
            prerequisites = listOf(
                CategoryPrerequisite("time_clocks", 3),
                CategoryPrerequisite("data_charts", 3)
            ),
            keyStageLabel = "Upper KS2",
            targetFluencyMs = 7500L,
            outlierCeilingMs = 28000L,
            weight = 1.00,
            levelTitles = listOf("Read Timetables", "Journey Lengths", "Read Line Graphs", "Line Graph Change", "Pie Charts & Angles")
        ),
        MathCategory(
            id = "bidmas_order",
            title = "Order of Operations",
            shortTitle = "BIDMAS",
            description = "Solving expressions using Brackets, Indices, Division, Multiplication, Addition & Subtraction.",
            strand = CurriculumStrand.CALCULATION,
            curriculumOrder = 39,
            startYearGroup = 5,
            baseDifficultyRank = 5.78,
            levelSlope = 0.95,
            prerequisites = listOf(
                CategoryPrerequisite("addition", 3),
                CategoryPrerequisite("subtraction", 3),
                CategoryPrerequisite("multiplication", 3),
                CategoryPrerequisite("division", 2)
            ),
            keyStageLabel = "Upper KS2",
            targetFluencyMs = 6500L,
            outlierCeilingMs = 24000L,
            weight = 1.00,
            levelTitles = listOf("Brackets First", "× Before + and −", "÷ Before + and −", "Brackets & Mixed", "Full BIDMAS")
        ),
        MathCategory(
            id = "algebra_ratio",
            title = "Algebra & Formulae",
            shortTitle = "Algebra",
            description = "Function machines, algebraic expressions, substitution into formulae, 1- and 2-step equations, and pairs of unknowns.",
            strand = CurriculumStrand.STATISTICS_ALGEBRA,
            curriculumOrder = 40,
            startYearGroup = 6,
            baseDifficultyRank = 5.95,
            levelSlope = 0.95,
            prerequisites = listOf(
                CategoryPrerequisite("addition", 3),
                CategoryPrerequisite("subtraction", 3),
                CategoryPrerequisite("multiplication", 3),
                CategoryPrerequisite("division", 3)
            ),
            keyStageLabel = "Upper KS2",
            targetFluencyMs = 6000L,
            outlierCeilingMs = 24000L,
            weight = 1.05,
            levelTitles = listOf("Functions & Boxes", "Expressions & 1-Step", "2-Step Equations", "Formulae & Substitution", "Two Unknowns & SATs")
        ),
        MathCategory(
            id = "ratio_proportion",
            title = "Ratio, Proportion & Scale",
            shortTitle = "Ratio",
            description = "Ratio notation and simplifying, recipe scaling, sharing in a ratio, difference problems, and scale factors.",
            strand = CurriculumStrand.STATISTICS_ALGEBRA,
            curriculumOrder = 41,
            startYearGroup = 6,
            baseDifficultyRank = 6.12,
            levelSlope = 0.95,
            prerequisites = listOf(
                CategoryPrerequisite("multiplication", 3),
                CategoryPrerequisite("division", 3),
                CategoryPrerequisite("fractions", 3)
            ),
            keyStageLabel = "Upper KS2",
            targetFluencyMs = 6500L,
            outlierCeilingMs = 26000L,
            weight = 1.05,
            levelTitles = listOf("Simplify Ratios", "Recipes & Proportion", "Sharing in a Ratio", "Ratio Differences", "Scale Factors & Maps")
        ),
        MathCategory(
            id = "mean_averages",
            title = "Mean (Averages)",
            shortTitle = "Mean",
            description = "Calculating the mean average of number sets and finding missing values from a mean.",
            strand = CurriculumStrand.STATISTICS_ALGEBRA,
            curriculumOrder = 42,
            startYearGroup = 6,
            baseDifficultyRank = 6.28,
            levelSlope = 0.90,
            prerequisites = listOf(
                CategoryPrerequisite("addition", 4),
                CategoryPrerequisite("division", 3)
            ),
            keyStageLabel = "Upper KS2",
            targetFluencyMs = 7000L,
            outlierCeilingMs = 26000L,
            weight = 0.95,
            levelTitles = listOf("Mean of 2 Numbers", "Mean of 3 Numbers", "Mean of 4 Numbers", "Mean of 5 Numbers", "Find Missing Value")
        )
    )

    val englishCategories: List<MathCategory>
        get() = EnglishCurriculumRegistry.categories

    val allCategories: List<MathCategory> by lazy {
        categories + englishCategories
    }

    fun categoriesFor(subject: Subject): List<MathCategory> = when (subject) {
        Subject.MATHS -> categories
        Subject.ENGLISH -> englishCategories
    }

    private val byId by lazy { allCategories.associateBy { it.id } }

    fun getCategory(id: String): MathCategory = byId[id] ?: categories.first()

    fun levelTitle(categoryId: String, level: Int): String {
        val cat = getCategory(categoryId)
        if (cat.levelTitles.isEmpty()) return "Level $level"
        return cat.levelTitles[(level - 1).coerceIn(0, cat.levelTitles.lastIndex)]
    }

    fun subjectOfCategory(id: String): Subject =
        byId[id]?.subject ?: if (id.startsWith("eng_")) Subject.ENGLISH else Subject.MATHS

    /**
     * Exact 20 stamp-granting achievements — mapped 1-to-1 with the 20 Achievement Stamps in
     * [com.example.domain.gamification.FrogStampCatalog] and balanced across the Level 1–5,000 curve
     * (5 Common, 5 Rare, 5 Epic, 5 Mythic).
     */
    val achievements: List<AchievementDefinition> = listOf(
        // === COMMON ACHIEVEMENT STAMPS (5 — Early Journey, Lvl 1–150) ===
        AchievementDefinition(
            id = "first_correct",
            title = "First Lily Hop!",
            subtitle = "Answer your very first question right!",
            badgeIconKey = "lily_hop",
            stampId = "stamp_green_tree",
            targetLevelHint = 1
        ),
        AchievementDefinition(
            id = "streak_5",
            title = "5-Hop Pond Streak!",
            subtitle = "Get 5 answers in a row without a splash!",
            badgeIconKey = "pond_streak",
            stampId = "stamp_american_bullfrog",
            targetLevelHint = 10
        ),
        AchievementDefinition(
            id = "dual_explorer",
            title = "Pond All-Rounder!",
            subtitle = "Practise both Maths Blitz and English Blitz!",
            badgeIconKey = "dual_frog",
            stampId = "stamp_garden_toad",
            targetLevelHint = 20
        ),
        AchievementDefinition(
            id = "level_50",
            title = "Lily Pad Scout",
            subtitle = "Complete 50 levels across Froggy Blitz!",
            badgeIconKey = "level_50",
            stampId = "stamp_spotted_salamander",
            targetLevelHint = 50
        ),
        AchievementDefinition(
            id = "level_150",
            title = "Dune Hopper",
            subtitle = "Complete 150 levels across Froggy Blitz!",
            badgeIconKey = "level_150",
            stampId = "stamp_natterjack_toad",
            targetLevelHint = 150
        ),

        // === RARE ACHIEVEMENT STAMPS (5 — Growing Explorer, Lvl 150–800) ===
        AchievementDefinition(
            id = "streak_10",
            title = "Mega Bullfrog 10!",
            subtitle = "Get 10 answers in a row in one hot streak!",
            badgeIconKey = "bullfrog_10",
            stampId = "stamp_red_eyed_tree",
            targetLevelHint = 200
        ),
        AchievementDefinition(
            id = "first_mastery",
            title = "Lily Pad Master!",
            subtitle = "Reach full mastery in your first topic!",
            badgeIconKey = "lily_master",
            stampId = "stamp_glass_frog",
            targetLevelHint = 250
        ),
        AchievementDefinition(
            id = "eng_word_wizard",
            title = "Storybook Word Wizard",
            subtitle = "Explore 5 different UK English topics!",
            badgeIconKey = "story_frog",
            stampId = "stamp_great_crested_newt",
            targetLevelHint = 300
        ),
        AchievementDefinition(
            id = "level_400",
            title = "Canopy Glider",
            subtitle = "Complete 400 levels across Froggy Blitz!",
            badgeIconKey = "level_400",
            stampId = "stamp_flying_frog",
            targetLevelHint = 400
        ),
        AchievementDefinition(
            id = "level_800",
            title = "Flame Scholar",
            subtitle = "Complete 800 levels across Froggy Blitz!",
            badgeIconKey = "level_800",
            stampId = "stamp_fire_salamander",
            targetLevelHint = 800
        ),

        // === EPIC ACHIEVEMENT STAMPS (5 — Veteran Scholar, Lvl 800–2,500) ===
        AchievementDefinition(
            id = "streak_20",
            title = "20-Hop Super Streak!",
            subtitle = "Get 20 right answers in a row!",
            badgeIconKey = "streak_20",
            stampId = "stamp_desert_rain",
            targetLevelHint = 1000
        ),
        AchievementDefinition(
            id = "explorer_15",
            title = "Grand Lagoon Explorer",
            subtitle = "Practise 15 different Maths & English topics!",
            badgeIconKey = "lagoon_frog",
            stampId = "stamp_amazon_milk",
            targetLevelHint = 1200
        ),
        AchievementDefinition(
            id = "mastery_5",
            title = "Master of Five",
            subtitle = "Reach full mastery in 5 curriculum topics!",
            badgeIconKey = "mastery_5",
            stampId = "stamp_pumpkin_toadlet",
            targetLevelHint = 1350
        ),
        AchievementDefinition(
            id = "level_1500",
            title = "River Guardian",
            subtitle = "Complete 1,500 levels across Froggy Blitz!",
            badgeIconKey = "level_1500",
            stampId = "stamp_japanese_giant_salamander",
            targetLevelHint = 1500
        ),
        AchievementDefinition(
            id = "level_2500",
            title = "Halfway Sovereign",
            subtitle = "Complete 2,500 levels — halfway to 5,000!",
            badgeIconKey = "level_2500",
            stampId = "stamp_starry_reed",
            targetLevelHint = 2500
        ),

        // === MYTHIC ACHIEVEMENT STAMPS (5 — Endgame Legend, Lvl 2,500–5,000) ===
        AchievementDefinition(
            id = "mastery_15",
            title = "Golden Polymath",
            subtitle = "Reach full mastery in 15 curriculum topics!",
            badgeIconKey = "mastery_15",
            stampId = "stamp_golden_toad",
            targetLevelHint = 2800
        ),
        AchievementDefinition(
            id = "level_3250",
            title = "Starlight Voyager",
            subtitle = "Complete 3,250 levels across Froggy Blitz!",
            badgeIconKey = "level_3250",
            stampId = "stamp_starlight_axolotl",
            targetLevelHint = 3250
        ),
        AchievementDefinition(
            id = "level_4000",
            title = "Jade Grandmaster",
            subtitle = "Complete 4,000 levels across Froggy Blitz!",
            badgeIconKey = "level_4000",
            stampId = "stamp_jade_dragon",
            targetLevelHint = 4000
        ),
        AchievementDefinition(
            id = "level_4500",
            title = "Comet Trailblazer",
            subtitle = "Complete 4,500 levels across Froggy Blitz!",
            badgeIconKey = "level_4500",
            stampId = "stamp_comet_newt",
            targetLevelHint = 4500
        ),
        AchievementDefinition(
            id = "level_5000",
            title = "Level 5,000 Pond Legend!",
            subtitle = "Reach the ultimate Level 5,000 crown!",
            badgeIconKey = "level_5000",
            stampId = "stamp_emperor_pond",
            targetLevelHint = 5000
        )
    )

    private val achievementsById: Map<String, AchievementDefinition> =
        achievements.associateBy { it.id }

    private val achievementsByStampId: Map<String, AchievementDefinition> =
        achievements.associateBy { it.stampId }

    fun achievementById(id: String): AchievementDefinition? = achievementsById[id]

    fun achievementByStampId(stampId: String): AchievementDefinition? = achievementsByStampId[stampId]
}
