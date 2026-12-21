package com.example.domain.model

enum class InputMode {
    NUMBER_PAD,
    MULTIPLE_CHOICE,
    LETTER_SCRAMBLE,        // Rearrange letter tiles to spell a word (anagrams / CVC / spelling)
    MISSING_LETTERS,        // Tap missing letter/phoneme tile to fill word gap(s)
    TAP_WORD_IN_SENTENCE,   // Tap a specific word chip inside a sentence or mini-passage
    SENTENCE_BUILDER,       // Tap word/phrase/story chips in the right order
    PUNCTUATION_DROP,       // Tap a glowing gap in a sentence or pick the punctuation mark
    AUDIO_SPELLING_TILES    // Listen (UK TTS + visual clue) & tap curated letter tiles to spell
}

/**
 * Bespoke visual literacy cards & classroom phonics diagrams for UK KS1 & KS2 English.
 */
sealed interface EnglishVisual {
    /** Classic UK classroom phonics sound buttons: dot (1 letter), bar (digraph/trigraph), or split-digraph arc. */
    data class PhonicsSoundButtons(
        val segments: List<String>,
        val isSplitDigraph: Boolean = false,
        val highlightIndex: Int = -1,
        val clueText: String? = null,
        val barIndices: Set<Int> = emptySet(),
        val isAlienWord: Boolean = false
    ) : EnglishVisual

    /** Colour-coded morphology blocks: Prefix + Root + Suffix (or Compound Word parts). */
    data class WordPartsDiagram(
        val parts: List<Pair<String, String>>, // (text, role label e.g. "Prefix", "Root", "Suffix")
        val resultPreview: String? = null
    ) : EnglishVisual

    /** Visual syllable lily-pad beat indicators for syllable counting. */
    data class SyllableBeatsDiagram(
        val word: String,
        val clueEmojiLabel: String? = null,
        val syllableCount: Int = 0
    ) : EnglishVisual

    /** Warm parchment story / non-fiction reading passage card (with optional read-aloud & tappable words). */
    data class ReadingPassageCard(
        val title: String,
        val genreTag: String,
        val passage: String,
        val highlightWord: String? = null,
        val showLineNumbers: Boolean = false
    ) : EnglishVisual

    /** Cloze sentence card with an emphasised glowing blank pill. */
    data class ClozeSentenceCard(
        val beforeBlank: String,
        val afterBlank: String,
        val blankHint: String = "_____"
    ) : EnglishVisual

    /** Large letter-tile display with 1 or 2 missing '?' gaps to complete. */
    data class MissingLettersWordCard(
        val displaySlots: List<String>, // e.g. ["k","n","?","g","h","t"] or ["r","a","?","n"]
        val clueText: String? = null
    ) : EnglishVisual

    /** Highlighted word showcase card (for synonyms, homophones, word class, figurative quotes). */
    data class HighlightQuoteCard(
        val text: String,
        val highlightedSubstring: String? = null,
        val badgeLabel: String? = null
    ) : EnglishVisual

    /** Illustrated mini-page mockup for non-fiction book feature questions. */
    data class NonFictionFeatureCard(
        val clueText: String,
        val hintTag: String = "Book Feature"
    ) : EnglishVisual

    /** Visual gradient scale for word-intensity nuance triples (e.g. cool → cold → ?). */
    data class IntensityScaleCard(
        val stepOne: String,
        val stepTwo: String,
        val label: String = "Strength Scale"
    ) : EnglishVisual
}

sealed interface QuestionVisual {
    data class DotCluster(
        val groups: List<Int>,
        val dotColorIndex: Int = 0
    ) : QuestionVisual

    data class TenFrame(
        val filledCount: Int,
        val totalSlots: Int = 10
    ) : QuestionVisual

    data class NumberLine(
        val start: Int,
        val step: Int,
        val count: Int,
        val highlightIndex: Int
    ) : QuestionVisual

    data class BaseTenBlocks(
        val hundreds: Int,
        val tens: Int,
        val ones: Int
    ) : QuestionVisual

    data class ShapeDiagram(
        val shapeType: ShapeType,
        val widthLabel: String? = null,
        val heightLabel: String? = null,
        val showGridCols: Int = 0,
        val showGridRows: Int = 0,
        val emphasisePerimeter: Boolean = false,
        val emphasiseArea: Boolean = false
    ) : QuestionVisual

    data class AngleDiagram(
        val degrees: Int,
        val showStraightLineCompanion: Boolean = false,
        val isReflex: Boolean = false,
        val showCrossingLines: Boolean = false,
        val showFullTurnPoint: Boolean = false
    ) : QuestionVisual

    data class RulerDiagram(
        val maxCm: Int,
        val startCm: Float,
        val endCm: Float,
        val objectLabel: String
    ) : QuestionVisual

    data class BeakerDiagram(
        val maxMl: Int,
        val stepMl: Int,
        val filledMl: Int,
        val minorStepMl: Int = stepMl,
        val deltaMl: Int = 0
    ) : QuestionVisual

    data class AnalogueClock(
        val hour: Int, // 1..12
        val minute: Int, // 0..59
        val useRomanNumerals: Boolean = false
    ) : QuestionVisual

    data class UkCoinsDiagram(
        val coinsPence: List<Int>,
        val notesPounds: List<Int> = emptyList()
    ) : QuestionVisual

    data class ArrayGrid(
        val rows: Int,
        val cols: Int
    ) : QuestionVisual

    data class FractionDiagram(
        val numerator: Int,
        val denominator: Int,
        val style: FractionVisualStyle
    ) : QuestionVisual

    data class BarChartDiagram(
        val title: String,
        val labels: List<String>,
        val values: List<Int>,
        val maxScale: Int,
        val stepScale: Int
    ) : QuestionVisual

    data class HundredSquare(
        val shadedCells: Int
    ) : QuestionVisual

    data class DoublesMirrorDiagram(
        val countPerSide: Int,
        val isHalving: Boolean = false
    ) : QuestionVisual

    data class DialScaleDiagram(
        val maxGrams: Int,
        val stepGrams: Int,
        val pointerGrams: Int
    ) : QuestionVisual

    data class SymmetryDiagram(
        val shapeType: ShapeType,
        val showMirrorLine: Boolean,
        val isSymmetricLine: Boolean,
        val lineOrientation: Int = 0 // 0 = vertical, 1 = horizontal, 2 = diagonal
    ) : QuestionVisual

    data class Solid3DDiagram(
        val solidType: Solid3DType
    ) : QuestionVisual

    data class ThermometerDiagram(
        val minTemp: Int,
        val maxTemp: Int,
        val currentTemp: Int
    ) : QuestionVisual

    data class CoordinateGridDiagram(
        val minCoord: Int,
        val maxCoord: Int,
        val pointX: Int,
        val pointY: Int,
        val extraPoints: List<Pair<Int, Int>> = emptyList(),
        val mirrorAxis: String? = null
    ) : QuestionVisual

    // Full KS1–KS2 expansion visual models
    data class CalendarDiagram(
        val monthName: String,
        val startWeekdayIndex: Int, // 0 = Mon .. 6 = Sun
        val daysInMonth: Int,
        val highlightDay: Int,
        val highlightEndDay: Int = -1
    ) : QuestionVisual

    data class CompassDiagram(
        val showEightPoints: Boolean,
        val startDirectionDeg: Int, // 0=N, 45=NE, 90=E, 135=SE, 180=S, 225=SW, 270=W, 315=NW
        val turnDeg: Int = 0, // positive = clockwise, negative = anticlockwise
        val showTurnArc: Boolean = true
    ) : QuestionVisual

    data class SequenceTilesDiagram(
        val items: List<String>, // "?" marks the missing tile
        val highlightIndex: Int
    ) : QuestionVisual

    data class SquareGridDiagram(
        val sideLength: Int
    ) : QuestionVisual

    data class CuboidVolumeDiagram(
        val length: Int,
        val width: Int,
        val height: Int,
        val showUnitCubes: Boolean,
        val hideHeightLabel: Boolean = false
    ) : QuestionVisual

    data class CircleMeasureDiagram(
        val showDiameter: Boolean,
        val valueCm: Int,
        val hideMeasurementLabel: Boolean = false
    ) : QuestionVisual

    data class TriangleAnglesDiagram(
        val angleA: Int,
        val angleB: Int,
        val missingLabel: String = "?"
    ) : QuestionVisual

    data class LineGraphDiagram(
        val title: String,
        val xLabels: List<String>,
        val yValues: List<Int>,
        val maxY: Int,
        val stepY: Int
    ) : QuestionVisual

    data class PieChartDiagram(
        val title: String,
        val sliceLabels: List<String>,
        val sliceValues: List<Int>,
        val showPercentLabels: Boolean = false,
        val highlightSliceIndex: Int = -1
    ) : QuestionVisual

    data class TimetableDiagram(
        val title: String,
        val columns: List<String>,
        val rows: List<List<String>>,
        val highlightRow: Int = -1,
        val highlightCol: Int = -1
    ) : QuestionVisual

    // UK KS1 & KS2 Complete Curriculum visual models
    data class TallyChartDiagram(
        val title: String,
        val labels: List<String>,
        val counts: List<Int>
    ) : QuestionVisual

    data class PictogramDiagram(
        val title: String,
        val keyUnit: Int,
        val symbolName: String,
        val labels: List<String>,
        val values: List<Int>
    ) : QuestionVisual

    data class VennDiagram(
        val leftLabel: String,
        val rightLabel: String,
        val leftOnly: List<String>,
        val both: List<String>,
        val rightOnly: List<String>,
        val outside: List<String> = emptyList(),
        val hideOverlapItems: Boolean = false
    ) : QuestionVisual

    data class LineRelationDiagram(
        val relationType: LineRelationType
    ) : QuestionVisual

    data class PolygonClassifyDiagram(
        val polygonKind: PolygonKind,
        val showTickMarks: Boolean = true
    ) : QuestionVisual

    data class Net3DDiagram(
        val solidType: Solid3DType,
        val variant: Int = 0
    ) : QuestionVisual

    data class RectilinearLShapeDiagram(
        val totalWidth: Int,
        val totalHeight: Int,
        val cutWidth: Int,
        val cutHeight: Int,
        val unit: String = "cm",
        val hideInnerDims: Boolean = false,
        val emphasisePerimeter: Boolean = false,
        val emphasiseArea: Boolean = false
    ) : QuestionVisual

    data class TriangleAreaDiagram(
        val base: Int,
        val height: Int,
        val isRightAngled: Boolean = false,
        val unit: String = "cm"
    ) : QuestionVisual

    data class ParallelogramAreaDiagram(
        val base: Int,
        val height: Int,
        val slantSide: Int? = null,
        val unit: String = "cm"
    ) : QuestionVisual

    // New intuition-boosting visual diagrams
    data class HighlightedNumberDiagram(
        val formattedNumber: String,
        val highlightIndex: Int,
        val subtitle: String? = null
    ) : QuestionVisual

    data class PlaceValueShiftDiagram(
        val valueText: String,
        val shiftLeft: Boolean,
        val places: Int,
        val factorLabel: String
    ) : QuestionVisual

    data class RoundingNumberLineDiagram(
        val lowLabel: String,
        val midLabel: String,
        val highLabel: String,
        val valueLabel: String,
        val markerFraction: Float // 0f..1f
    ) : QuestionVisual

    data class DualClockDiagram(
        val startHour: Int,
        val startMinute: Int,
        val endHour: Int,
        val endMinute: Int
    ) : QuestionVisual

    data class QuadAnglesDiagram(
        val angles: List<Int>, // 3 known angles (4th is ?)
        val missingLabel: String = "?"
    ) : QuestionVisual

    data class BarModelDiagram(
        val totalLabel: String,
        val leftParts: Int,
        val rightParts: Int,
        val leftLabel: String,
        val rightLabel: String
    ) : QuestionVisual

    data class FunctionMachineDiagram(
        val inputText: String,
        val steps: List<String>,
        val outputText: String = "?"
    ) : QuestionVisual

    data class EqualSharingDiagram(
        val totalItems: Int,
        val groups: Int
    ) : QuestionVisual

    data class MeanBlocksDiagram(
        val values: List<Int>
    ) : QuestionVisual
}

enum class LineRelationType(val displayName: String) {
    HORIZONTAL("Horizontal"),
    VERTICAL("Vertical"),
    PARALLEL("Parallel"),
    PERPENDICULAR("Perpendicular"),
    DIAGONAL("Diagonal")
}

enum class PolygonKind(val displayName: String) {
    EQUILATERAL_TRIANGLE("Equilateral triangle"),
    ISOSCELES_TRIANGLE("Isosceles triangle"),
    SCALENE_TRIANGLE("Scalene triangle"),
    RIGHT_ANGLED_TRIANGLE("Right-angled triangle"),
    PARALLELOGRAM("Parallelogram"),
    RHOMBUS("Rhombus"),
    TRAPEZIUM("Trapezium"),
    KITE("Kite"),
    REGULAR_PENTAGON("Regular pentagon"),
    IRREGULAR_PENTAGON("Irregular pentagon"),
    REGULAR_HEXAGON("Regular hexagon"),
    IRREGULAR_HEXAGON("Irregular hexagon")
}

enum class ShapeType(val displayName: String, val sides: Int) {
    CIRCLE("Circle", 1),
    TRIANGLE("Triangle", 3),
    SQUARE("Square", 4),
    RECTANGLE("Rectangle", 4),
    PENTAGON("Pentagon", 5),
    HEXAGON("Hexagon", 6),
    OCTAGON("Octagon", 8)
}

enum class Solid3DType(
    val displayName: String,
    val faces: Int,
    val edges: Int,
    val vertices: Int
) {
    CUBE("Cube", 6, 12, 8),
    CUBOID("Cuboid", 6, 12, 8),
    CYLINDER("Cylinder", 3, 2, 0),
    CONE("Cone", 2, 1, 1),
    SPHERE("Sphere", 1, 0, 0),
    SQUARE_PYRAMID("Square Pyramid", 5, 8, 5),
    TETRAHEDRON("Triangular Pyramid", 4, 6, 4),
    TRIANGULAR_PRISM("Triangular Prism", 5, 9, 6)
}

enum class FractionVisualStyle {
    PIE,
    BAR
}

data class MathQuestion(
    val id: String,
    val categoryId: String,
    val level: Int,
    val relativeScale: Double,
    val prompt: String,
    val focusText: String? = null,
    val expression: String? = null,
    val visual: QuestionVisual? = null,
    val englishVisual: EnglishVisual? = null,
    val inputMode: InputMode,
    val correctAnswer: String,
    val choices: List<String> = emptyList(),
    val allowDecimal: Boolean = false,
    val unitSuffix: String? = null,
    val unitPrefix: String? = null,
    val contextualAnswer: String? = null,
    val explanation: String,
    // Optional English interactive & UK Text-to-Speech fields
    val speechText: String? = null,
    val speechSentence: String? = null,
    val autoSpeak: Boolean = false,
    val tilePool: List<String> = emptyList(),
    val sentenceTokens: List<String> = emptyList(),
    val punctuationMarkToPlace: String? = null,
    val targetSlotCount: Int = 0,
    val actionCue: String? = null
)
