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
    val curriculumOrder: Int, // 1..34 ordered by UK primary curriculum progression
    val startYearGroup: Int, // 0 = Reception, 1..6 = Year 1..6
    val baseDifficultyRank: Double, // Unified UK difficulty rank at Level 1 entry (0.0 .. 6.2)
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
    val badgeIconKey: String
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
            baseDifficultyRank = 0.45,
            levelSlope = 1.00,
            prerequisites = emptyList(),
            keyStageLabel = "EYFS–KS2",
            targetFluencyMs = 5500L,
            outlierCeilingMs = 20000L,
            weight = 1.00,
            levelTitles = listOf("2D Shapes", "Sides & Corners", "Types of Angles", "Perimeter", "Area of Shapes")
        ),

        // === EARLY KS1 (YEAR 1 FOUNDATIONS) ===
        MathCategory(
            id = "doubles_halves",
            title = "Doubles & Halves",
            shortTitle = "Doubles",
            description = "Doubling numbers visually and mentally, plus finding exact halves.",
            strand = CurriculumStrand.CALCULATION,
            curriculumOrder = 4,
            startYearGroup = 0,
            baseDifficultyRank = 0.65,
            levelSlope = 0.90,
            prerequisites = listOf(CategoryPrerequisite("counting", 2)),
            keyStageLabel = "EYFS–KS1",
            targetFluencyMs = 3800L,
            outlierCeilingMs = 16000L,
            weight = 0.95,
            levelTitles = listOf("Visual Doubles 1–6", "Doubles to 12", "Halves to 24", "2-Digit Doubles", "Big Doubles & Halves")
        ),
        MathCategory(
            id = "addition",
            title = "Addition",
            shortTitle = "Addition",
            description = "Adding single digits, bridging tens, and mental sums up to 3 digits.",
            strand = CurriculumStrand.CALCULATION,
            curriculumOrder = 5,
            startYearGroup = 1,
            baseDifficultyRank = 0.85,
            levelSlope = 1.05,
            prerequisites = listOf(
                CategoryPrerequisite("counting", 2),
                CategoryPrerequisite("number_bonds", 2)
            ),
            keyStageLabel = "KS1–KS2",
            targetFluencyMs = 4000L,
            outlierCeilingMs = 18000L,
            weight = 1.25,
            levelTitles = listOf("Adding within 10", "Bridging 10 (to 20)", "2-Digit + 1-Digit", "2-Digit + 2-Digit", "3-Digit Sums")
        ),
        MathCategory(
            id = "place_value",
            title = "Place Value",
            shortTitle = "Place Value",
            description = "Tens, ones, hundreds blocks, comparing numbers, and rounding.",
            strand = CurriculumStrand.NUMBER,
            curriculumOrder = 6,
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
            description = "Taking away, bridging down through 10, and finding differences.",
            strand = CurriculumStrand.CALCULATION,
            curriculumOrder = 7,
            startYearGroup = 1,
            baseDifficultyRank = 1.20,
            levelSlope = 1.05,
            prerequisites = listOf(CategoryPrerequisite("addition", 2)),
            keyStageLabel = "KS1–KS2",
            targetFluencyMs = 4500L,
            outlierCeilingMs = 18000L,
            weight = 1.20,
            levelTitles = listOf("Within 10", "Bridging 10", "2-Digit − 1-Digit", "2-Digit − 2-Digit", "3-Digit Differences")
        ),
        MathCategory(
            id = "calendar_dates",
            title = "Calendar & Months",
            shortTitle = "Calendar",
            description = "Days of the week, months of the year, days in each month, and reading calendars.",
            strand = CurriculumStrand.MEASUREMENT,
            curriculumOrder = 8,
            startYearGroup = 1,
            baseDifficultyRank = 1.30,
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
            curriculumOrder = 9,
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
            description = "Counting British coins, combining pounds and pence, and giving change.",
            strand = CurriculumStrand.MEASUREMENT,
            curriculumOrder = 10,
            startYearGroup = 1,
            baseDifficultyRank = 1.65,
            levelSlope = 0.95,
            prerequisites = listOf(
                CategoryPrerequisite("addition", 2),
                CategoryPrerequisite("place_value", 2)
            ),
            keyStageLabel = "KS1–KS2",
            targetFluencyMs = 6000L,
            outlierCeilingMs = 22000L,
            weight = 1.00,
            levelTitles = listOf("Small Coins (1p–10p)", "Coins to 99p", "Pounds & Pence", "Change from £1", "Change from £5–£10")
        ),
        MathCategory(
            id = "time_clocks",
            title = "Time & Clocks",
            shortTitle = "Clocks",
            description = "Reading analogue clocks from o'clock to 1-minute precision and 24-hour time.",
            strand = CurriculumStrand.MEASUREMENT,
            curriculumOrder = 11,
            startYearGroup = 1,
            baseDifficultyRank = 1.75,
            levelSlope = 0.95,
            prerequisites = listOf(CategoryPrerequisite("counting", 3)),
            keyStageLabel = "KS1–KS2",
            targetFluencyMs = 6500L,
            outlierCeilingMs = 24000L,
            weight = 1.05,
            levelTitles = listOf("O'Clock & Half Past", "Quarter Past & To", "5-Minute Marks", "Exact Minutes", "24h & Duration")
        ),
        MathCategory(
            id = "capacity_jugs",
            title = "Capacity & Jugs",
            shortTitle = "Capacity",
            description = "Reading liquid volumes in ml and litres, pouring, and unit conversions.",
            strand = CurriculumStrand.MEASUREMENT,
            curriculumOrder = 12,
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
            curriculumOrder = 13,
            startYearGroup = 2,
            baseDifficultyRank = 1.95,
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
        // === YEAR 2 CORE CALCULATION & REASONING ===
        MathCategory(
            id = "multiplication",
            title = "Times Tables",
            shortTitle = "Multiply",
            description = "Arrays, 2/5/10 tables, full 12×12 fluency, and 2-digit multiplication.",
            strand = CurriculumStrand.CALCULATION,
            curriculumOrder = 14,
            startYearGroup = 2,
            baseDifficultyRank = 2.20,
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
            levelTitles = listOf("Starter 1, 2 & 5×", "2, 5 & 10 Tables", "3, 4 & 8 Tables", "All Tables to 12×12", "Big ×10s & 2-Digit")
        ),
        MathCategory(
            id = "number_sequences",
            title = "Patterns & Sequences",
            shortTitle = "Patterns",
            description = "Spotting ascending, descending, doubling, and multi-step number rules.",
            strand = CurriculumStrand.NUMBER,
            curriculumOrder = 15,
            startYearGroup = 2,
            baseDifficultyRank = 2.35,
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
            curriculumOrder = 16,
            startYearGroup = 2,
            baseDifficultyRank = 2.45,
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
            description = "Halving, sharing, inverse times tables, remainders, and mental division.",
            strand = CurriculumStrand.CALCULATION,
            curriculumOrder = 17,
            startYearGroup = 2,
            baseDifficultyRank = 2.55,
            levelSlope = 1.00,
            prerequisites = listOf(
                CategoryPrerequisite("multiplication", 2),
                CategoryPrerequisite("doubles_halves", 2)
            ),
            keyStageLabel = "KS1–KS2",
            targetFluencyMs = 4500L,
            outlierCeilingMs = 18000L,
            weight = 1.15,
            levelTitles = listOf("Halves, 5s & 10s", "Divide by 3, 4 & 8", "Inverse Tables", "Remainders", "Big Mental Division")
        ),
        MathCategory(
            id = "fractions",
            title = "Fractions",
            shortTitle = "Fractions",
            description = "Visual shaded pies and bars, fractions of amounts, and equivalents.",
            strand = CurriculumStrand.FRACTIONS_DECIMAL,
            curriculumOrder = 18,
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
            curriculumOrder = 19,
            startYearGroup = 2,
            baseDifficultyRank = 2.75,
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
            curriculumOrder = 20,
            startYearGroup = 2,
            baseDifficultyRank = 2.80,
            levelSlope = 0.90,
            prerequisites = listOf(
                CategoryPrerequisite("addition", 2),
                CategoryPrerequisite("subtraction", 2)
            ),
            keyStageLabel = "KS1–KS2",
            targetFluencyMs = 6500L,
            outlierCeilingMs = 24000L,
            weight = 0.90,
            levelTitles = listOf("Read Bars", "Most & Least", "Scaled Bars", "How Many More?", "Totals & Mean")
        ),
        MathCategory(
            id = "word_problems",
            title = "Word Problems",
            shortTitle = "Stories",
            description = "Real-life maths stories combining addition, sharing, shopping, and multi-step reasoning.",
            strand = CurriculumStrand.CALCULATION,
            curriculumOrder = 21,
            startYearGroup = 3,
            baseDifficultyRank = 2.95,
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

        // === LOWER KS2 (YEARS 3–4) ===
        MathCategory(
            id = "roman_numerals",
            title = "Roman Numerals",
            shortTitle = "Roman",
            description = "Reading and converting Roman numerals from I to M (Year 4–5 UK curriculum).",
            strand = CurriculumStrand.NUMBER,
            curriculumOrder = 22,
            startYearGroup = 4,
            baseDifficultyRank = 3.60,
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
            curriculumOrder = 23,
            startYearGroup = 4,
            baseDifficultyRank = 3.80,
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
            description = "Shifting place-value digits when multiplying and dividing by 10, 100, and 1,000.",
            strand = CurriculumStrand.CALCULATION,
            curriculumOrder = 24,
            startYearGroup = 4,
            baseDifficultyRank = 4.00,
            levelSlope = 0.90,
            prerequisites = listOf(
                CategoryPrerequisite("place_value", 3),
                CategoryPrerequisite("multiplication", 2)
            ),
            keyStageLabel = "KS2",
            targetFluencyMs = 4500L,
            outlierCeilingMs = 20000L,
            weight = 1.05,
            levelTitles = listOf("× 10 & × 100", "÷ 10 & ÷ 100", "× & ÷ by 1,000", "Decimals × 10/100", "Decimals ÷ 10/100")
        ),
        MathCategory(
            id = "factors_primes",
            title = "Factors, Multiples & Primes",
            shortTitle = "Primes",
            description = "Multiples, factor pairs, common factors, LCM, and prime numbers.",
            strand = CurriculumStrand.NUMBER,
            curriculumOrder = 25,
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
            levelTitles = listOf("Multiples", "Factor Pairs", "Common Factors (HCF)", "Common Multiples (LCM)", "Prime Numbers")
        ),
        MathCategory(
            id = "decimals_percent",
            title = "Decimals & %",
            shortTitle = "Decimals",
            description = "Tenths and hundredths grids, decimal sums, and percentages of amounts.",
            strand = CurriculumStrand.FRACTIONS_DECIMAL,
            curriculumOrder = 26,
            startYearGroup = 4,
            baseDifficultyRank = 4.40,
            levelSlope = 0.95,
            prerequisites = listOf(
                CategoryPrerequisite("fractions", 3),
                CategoryPrerequisite("place_value", 3)
            ),
            keyStageLabel = "Upper KS2",
            targetFluencyMs = 5500L,
            outlierCeilingMs = 22000L,
            weight = 1.10,
            levelTitles = listOf("Hundred Squares", "Decimal Sums", "10%, 25% & 50%", "Equivalents", "Tricky Percentages")
        ),
        MathCategory(
            id = "coordinates_grids",
            title = "Coordinates & Grids",
            shortTitle = "Grids",
            description = "Plotting and reading (x, y) coordinates, translations, and 4-quadrant grids.",
            strand = CurriculumStrand.GEOMETRY,
            curriculumOrder = 27,
            startYearGroup = 4,
            baseDifficultyRank = 4.55,
            levelSlope = 0.90,
            prerequisites = listOf(
                CategoryPrerequisite("place_value", 2),
                CategoryPrerequisite("negative_temp", 2)
            ),
            keyStageLabel = "Upper KS2",
            targetFluencyMs = 6500L,
            outlierCeilingMs = 24000L,
            weight = 1.00,
            levelTitles = listOf("Read (x, y) Grid", "Spot the Point", "Grid Shifts", "4 Quadrants", "Reflections")
        ),

        // === UPPER KS2 (YEARS 5–6) ===
        MathCategory(
            id = "squares_cubes",
            title = "Squares & Cubes",
            shortTitle = "Squares",
            description = "Square numbers, square roots, cube numbers, and index expressions.",
            strand = CurriculumStrand.NUMBER,
            curriculumOrder = 28,
            startYearGroup = 5,
            baseDifficultyRank = 5.00,
            levelSlope = 0.90,
            prerequisites = listOf(CategoryPrerequisite("multiplication", 3)),
            keyStageLabel = "Upper KS2",
            targetFluencyMs = 5000L,
            outlierCeilingMs = 22000L,
            weight = 0.95,
            levelTitles = listOf("Visual Squares (2²–7²)", "Squares to 12²+", "Square Roots", "Cube Numbers", "Powers Combined")
        ),
        MathCategory(
            id = "volume_cuboids",
            title = "Volume of Cuboids",
            shortTitle = "Volume",
            description = "Counting 1 cm³ unit cubes and finding cuboid volume using L × W × H.",
            strand = CurriculumStrand.MEASUREMENT,
            curriculumOrder = 29,
            startYearGroup = 5,
            baseDifficultyRank = 5.20,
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
            description = "Radius and diameter of circles, straight lines (180°), full turns (360°), and triangles.",
            strand = CurriculumStrand.GEOMETRY,
            curriculumOrder = 30,
            startYearGroup = 5,
            baseDifficultyRank = 5.35,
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
            levelTitles = listOf("Radius & Diameter", "Straight Line (180°)", "Full Turn (360°)", "Triangle Angles", "Quadrilaterals")
        ),
        MathCategory(
            id = "timetables_graphs",
            title = "Timetables, Line & Pie",
            shortTitle = "Graphs",
            description = "Reading bus/train timetables, interpreting line graphs, and calculating pie chart shares.",
            strand = CurriculumStrand.STATISTICS_ALGEBRA,
            curriculumOrder = 31,
            startYearGroup = 5,
            baseDifficultyRank = 5.50,
            levelSlope = 0.90,
            prerequisites = listOf(
                CategoryPrerequisite("time_clocks", 3),
                CategoryPrerequisite("data_charts", 3)
            ),
            keyStageLabel = "Upper KS2",
            targetFluencyMs = 7500L,
            outlierCeilingMs = 28000L,
            weight = 1.00,
            levelTitles = listOf("Read Timetables", "Journey Lengths", "Read Line Graphs", "Line Graph Change", "Pie Charts")
        ),
        MathCategory(
            id = "bidmas_order",
            title = "Order of Operations",
            shortTitle = "BIDMAS",
            description = "Solving expressions using Brackets, Indices, Division, Multiplication, Addition & Subtraction.",
            strand = CurriculumStrand.CALCULATION,
            curriculumOrder = 32,
            startYearGroup = 5,
            baseDifficultyRank = 5.65,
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
            title = "Algebra & Ratio",
            shortTitle = "Algebra",
            description = "Missing numbers, solving 1- and 2-step equations, and ratio scaling.",
            strand = CurriculumStrand.STATISTICS_ALGEBRA,
            curriculumOrder = 33,
            startYearGroup = 6,
            baseDifficultyRank = 5.85,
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
            levelTitles = listOf("Missing Boxes", "1-Step Equations", "2-Step Equations", "Ratio Scaling", "SATs Algebra & Ratio")
        ),
        MathCategory(
            id = "mean_averages",
            title = "Mean (Averages)",
            shortTitle = "Mean",
            description = "Calculating the mean average of number sets and finding missing values from a mean.",
            strand = CurriculumStrand.STATISTICS_ALGEBRA,
            curriculumOrder = 34,
            startYearGroup = 6,
            baseDifficultyRank = 6.05,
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

    val achievements: List<AchievementDefinition> = listOf(
        AchievementDefinition("first_correct", "First Lily Hop!", "Landed your very first right answer!", "lily_hop"),
        AchievementDefinition("streak_5", "5-Hop Pond Streak!", "Five frog leaps in a row without a splash!", "pond_streak"),
        AchievementDefinition("streak_10", "Mega Bullfrog 10!", "Ten super frog hops in a single streak!", "bullfrog_10"),
        AchievementDefinition("speed_star", "Lightning Tongue!", "Snapped up 5 answers super quickly!", "tongue_speed"),
        AchievementDefinition("explorer_3", "Pond Explorer Frog", "Hopped across 3 different lily pad topics!", "pond_explorer"),
        AchievementDefinition("explorer_6", "Marsh Adventurer Frog", "Explored 6 different learning topics!", "marsh_frog"),
        AchievementDefinition("explorer_12", "Grand Lagoon Frog", "Leaped across 12 different learning topics!", "lagoon_frog"),
        AchievementDefinition("first_mastery", "Lily Pad Master!", "Reached full mastery in a curriculum topic!", "lily_master"),
        AchievementDefinition("mastery_3", "Triple Toad Champion", "Mastered 3 whole curriculum topics!", "toad_champ"),
        AchievementDefinition("century_club", "100 Ribbits Club!", "Solved 100 questions across Froggy Blitz!", "ribbit_100"),
        AchievementDefinition("age_up", "Giant Frog Leap!", "Your Subject Age leaped even higher!", "frog_leap"),
        AchievementDefinition("dual_explorer", "All-Rounder Frog!", "Practised both Maths Blitz and English Blitz!", "dual_frog"),
        AchievementDefinition("eng_word_wizard", "Storybook Frog!", "Explored 5 different UK English topics!", "story_frog"),
        AchievementDefinition("eng_first_mastery", "Grammar & Word Master!", "Reached full mastery in an English topic!", "word_master")
    )

    private val achievementsById: Map<String, AchievementDefinition> =
        achievements.associateBy { it.id }

    fun achievementById(id: String): AchievementDefinition? = achievementsById[id]
}
