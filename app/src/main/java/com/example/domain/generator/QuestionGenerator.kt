package com.example.domain.generator

import com.example.domain.model.MathQuestion
import kotlin.random.Random

/**
 * Unified dynamic question generator routing across all 42 UK Primary Maths
 * curriculum categories (EYFS, KS1 & KS2) and 5 difficulty levels per category.
 */
object QuestionGenerator {

    fun generate(
        categoryId: String,
        level: Int,
        targetScale: Double = 0.5,
        rng: Random = Random.Default
    ): MathQuestion {
        val clampedLevel = level.coerceIn(1, 5)
        val clampedScale = targetScale.coerceIn(0.05, 0.98)

        if (categoryId.startsWith("eng_")) {
            return com.example.domain.generator.english.EnglishQuestionGenerator.generate(
                categoryId = categoryId,
                level = clampedLevel,
                targetScale = clampedScale,
                rng = rng
            )
        }

        return when (categoryId) {
            "counting" -> ArithmeticGenerators.generateCounting(clampedLevel, clampedScale, rng)
            "number_bonds" -> ArithmeticGenerators.generateNumberBonds(clampedLevel, clampedScale, rng)
            "doubles_halves" -> ExtendedCurriculumGenerators.generateDoublesHalves(clampedLevel, clampedScale, rng)
            "odd_even_ordering" -> Ks1Ks2GapGenerators.generateOddEvenOrdering(clampedLevel, clampedScale, rng)
            "addition" -> ArithmeticGenerators.generateAddition(clampedLevel, clampedScale, rng)
            "subtraction" -> ArithmeticGenerators.generateSubtraction(clampedLevel, clampedScale, rng)
            "place_value" -> VisualCurriculumGenerators.generatePlaceValue(clampedLevel, clampedScale, rng)
            "shapes_geometry" -> VisualCurriculumGenerators.generateShapesGeometry(clampedLevel, clampedScale, rng)
            "calendar_dates" -> LowerExtraGenerators.generateCalendarDates(clampedLevel, clampedScale, rng)
            "measurement_length" -> VisualCurriculumGenerators.generateMeasurementLength(clampedLevel, clampedScale, rng)
            "capacity_jugs" -> LowerExtraGenerators.generateCapacityJugs(clampedLevel, clampedScale, rng)
            "mass_scales" -> ExtendedCurriculumGenerators.generateMassScales(clampedLevel, clampedScale, rng)
            "pictograms_tallies" -> Ks1Ks2GapGenerators.generatePictogramsTallies(clampedLevel, clampedScale, rng)
            "time_clocks" -> VisualCurriculumGenerators.generateTimeClocks(clampedLevel, clampedScale, rng)
            "uk_money" -> VisualCurriculumGenerators.generateUkMoney(clampedLevel, clampedScale, rng)
            "turns_compass" -> LowerExtraGenerators.generateTurnsCompass(clampedLevel, clampedScale, rng)
            "multiplication" -> ArithmeticGenerators.generateMultiplication(clampedLevel, clampedScale, rng)
            "division" -> ArithmeticGenerators.generateDivision(clampedLevel, clampedScale, rng)
            "number_sequences" -> LowerExtraGenerators.generateNumberSequences(clampedLevel, clampedScale, rng)
            "symmetry_3d" -> ExtendedCurriculumGenerators.generateSymmetry3D(clampedLevel, clampedScale, rng)
            "fractions" -> UpperCurriculumGenerators.generateFractions(clampedLevel, clampedScale, rng)
            "data_charts" -> UpperCurriculumGenerators.generateDataCharts(clampedLevel, clampedScale, rng)
            "word_problems" -> ExtendedCurriculumGenerators.generateWordProblems(clampedLevel, clampedScale, rng)
            "lines_polygons" -> Ks1Ks2GapGenerators.generateLinesPolygons(clampedLevel, clampedScale, rng)
            "large_numbers_rounding" -> Ks1Ks2GapGenerators.generateLargeNumbersRounding(clampedLevel, clampedScale, rng)
            "roman_numerals" -> ExtendedCurriculumGenerators.generateRomanNumerals(clampedLevel, clampedScale, rng)
            "negative_temp" -> ExtendedCurriculumGenerators.generateNegativeTemp(clampedLevel, clampedScale, rng)
            "factors_primes" -> LowerExtraGenerators.generateFactorsPrimes(clampedLevel, clampedScale, rng)
            "powers_of_ten" -> LowerExtraGenerators.generatePowersOfTen(clampedLevel, clampedScale, rng)
            "decimals_percent" -> UpperCurriculumGenerators.generateDecimalsPercent(clampedLevel, clampedScale, rng)
            "decimal_mastery" -> UpperKs2GapGenerators.generateDecimalMastery(clampedLevel, clampedScale, rng)
            "coordinates_grids" -> ExtendedCurriculumGenerators.generateCoordinatesGrids(clampedLevel, clampedScale, rng)
            "squares_cubes" -> UpperExtraGenerators.generateSquaresCubes(clampedLevel, clampedScale, rng)
            "fraction_operations" -> UpperKs2GapGenerators.generateFractionOperations(clampedLevel, clampedScale, rng)
            "area_perimeter_plus" -> UpperKs2GapGenerators.generateAreaPerimeterPlus(clampedLevel, clampedScale, rng)
            "volume_cuboids" -> UpperExtraGenerators.generateVolumeCuboids(clampedLevel, clampedScale, rng)
            "angles_triangles_circles" -> UpperExtraGenerators.generateAnglesTrianglesCircles(clampedLevel, clampedScale, rng)
            "timetables_graphs" -> UpperExtraGenerators.generateTimetablesGraphs(clampedLevel, clampedScale, rng)
            "bidmas_order" -> UpperExtraGenerators.generateBidmasOrder(clampedLevel, clampedScale, rng)
            "algebra_ratio" -> UpperCurriculumGenerators.generateAlgebraRatio(clampedLevel, clampedScale, rng)
            "ratio_proportion" -> UpperKs2GapGenerators.generateRatioProportion(clampedLevel, clampedScale, rng)
            "mean_averages" -> UpperExtraGenerators.generateMeanAverages(clampedLevel, clampedScale, rng)
            else -> ArithmeticGenerators.generateAddition(clampedLevel, clampedScale, rng)
        }
    }
}
