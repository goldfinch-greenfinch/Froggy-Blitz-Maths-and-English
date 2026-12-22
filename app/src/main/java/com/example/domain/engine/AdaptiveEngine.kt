package com.example.domain.engine

import com.example.data.local.CategoryProgressEntity
import com.example.domain.curriculum.AchievementDefinition
import com.example.domain.curriculum.CurriculumRegistry
import com.example.domain.curriculum.Subject
import com.example.domain.generator.QuestionGenerator
import com.example.domain.model.MathQuestion
import kotlin.math.roundToInt
import kotlin.random.Random

enum class SelectionReason {
    FRONTIER,
    EXPLORE_NEW,
    CONFIDENCE_RECOVERY,
    SPACED_REVIEW
}

data class NextQuestionPlan(
    val question: MathQuestion,
    val reason: SelectionReason,
    val newlyUnlockedCategoryIds: List<String> = emptyList()
)

data class AttemptOutcome(
    val updatedProgress: CategoryProgressEntity,
    val masteryDelta: Double,
    val clampedTimeMs: Long,
    val fluencyFactor: Double,
    val isFastFluency: Boolean
)

/**
 * Deterministic adaptive learning, scoring, prerequisite-aware spiral difficulty ranking,
 * category selection, Maths Age, and achievement evaluation engine.
 */
object AdaptiveEngine {

    const val MIN_MATHS_AGE_MONTHS = 54  // 4 yrs 6 mos (Reception)
    const val MAX_MATHS_AGE_MONTHS = 138 // 11 yrs 6 mos (End of Year 6)
    const val MASTERY_THRESHOLD = 92.0
    const val MIN_QUESTIONS_FOR_MASTERY = 10
    const val MAX_MASTERY_GAIN_PER_ATTEMPT = 10.5
    const val MAX_MASTERY_DROP_PER_ATTEMPT = 10.5

    /**
     * Computes the frog's overall Learning Age in months from its Maths & English learning ages.
     */
    fun computeFrogLearningAgeMonths(mathsAgeMonths: Int, englishAgeMonths: Int): Int {
        val avg = (mathsAgeMonths + englishAgeMonths) / 2
        return avg.coerceIn(MIN_MATHS_AGE_MONTHS, MAX_MATHS_AGE_MONTHS)
    }

    /** Whole years old for the frog's current learning age (4..11). */
    fun frogAgeYears(frogAgeMonths: Int): Int =
        (frogAgeMonths.coerceIn(MIN_MATHS_AGE_MONTHS, MAX_MATHS_AGE_MONTHS)) / 12

    /** The next whole birthday year the frog is growing toward, or null once age 11 is reached. */
    fun nextBirthdayYear(frogAgeMonths: Int): Int? {
        val currentYears = frogAgeYears(frogAgeMonths)
        val maxWholeYear = MAX_MATHS_AGE_MONTHS / 12 // 11
        return if (currentYears < maxWholeYear) currentYears + 1 else null
    }

    /** Months of growth remaining until the frog's next birthday (0 when already at max whole year). */
    fun monthsUntilNextBirthday(frogAgeMonths: Int): Int {
        val nextYear = nextBirthdayYear(frogAgeMonths) ?: return 0
        val clamped = frogAgeMonths.coerceIn(MIN_MATHS_AGE_MONTHS, MAX_MATHS_AGE_MONTHS)
        return ((nextYear * 12) - clamped).coerceAtLeast(0)
    }

    /**
     * Progress fraction (0f..1f) through the current frog year toward the next birthday.
     * At age 4y 6m (54m, halfway through year 4), progress is 0.5f; at 5y 0m (60m), resets to 0.0f.
     * At the top birthday tier (11y+), stays full (1f).
     */
    fun birthdayProgressFraction(frogAgeMonths: Int): Float {
        val clamped = frogAgeMonths.coerceIn(MIN_MATHS_AGE_MONTHS, MAX_MATHS_AGE_MONTHS)
        if (nextBirthdayYear(clamped) == null) return 1f
        return ((clamped % 12) / 12f).coerceIn(0f, 1f)
    }

    /**
     * Returns newly reached whole-year birthday milestones strictly above [previousHighestAgeCelebrated],
     * within 5..11 years old. Because [previousHighestAgeCelebrated] is monotonically persisted,
     * each birthday year is celebrated and gifted once per frog.
     */
    fun evaluateBirthdayMilestones(
        previousHighestAgeCelebrated: Int,
        newFrogAgeMonths: Int
    ): List<Int> {
        val newWholeYears = frogAgeYears(newFrogAgeMonths)
        val floorAge = maxOf(4, previousHighestAgeCelebrated)
        if (newWholeYears <= floorAge) return emptyList()
        return ((floorAge + 1)..newWholeYears).filter { it in 5..11 }
    }

    /**
     * Unified cross-curriculum difficulty rank for a category at a given mastery score (0..100).
     * Combines each category's calibrated `baseDifficultyRank` (0.0 for Reception roots .. 6.28 for Year 6 Mean)
     * with its per-level slope (`levelSlope`), so:
     * - Harder topics naturally come after building solid foundations in earlier topics.
     * - Simpler Level 1–2 topics rank below hard Level 4–5 stretches (like awkward gap sequences)
     *   in earlier subjects, giving balanced breadth-first spiral progression.
     */
    fun globalDifficultyRank(categoryId: String, masteryScore: Double): Double {
        val cat = CurriculumRegistry.getCategory(categoryId)
        val depthRank = (masteryScore.coerceIn(0.0, 100.0) / 20.0) * cat.levelSlope
        return cat.baseDifficultyRank + depthRank
    }

    /**
     * Checks whether all curriculum prerequisite dependencies for [categoryId] are satisfied.
     * For example, Multiplication requires Addition L2, Doubles L2, and Counting L3;
     * Algebra requires Level 3 across all four core arithmetic operations.
     */
    fun arePrerequisitesMet(
        categoryId: String,
        progressById: Map<String, CategoryProgressEntity>
    ): Boolean {
        val cat = CurriculumRegistry.getCategory(categoryId)
        return cat.prerequisites.all { prereq ->
            val p = progressById[prereq.categoryId] ?: return@all false
            val requiredScore = ((prereq.minLevel - 1).coerceAtLeast(0)) * 20.0
            p.isUnlocked && (p.masteryScore >= requiredScore || p.currentLevel >= prereq.minLevel)
        }
    }

    /**
     * Deterministic scoring for a single answered question based on:
     * 1) Correctness
     * 2) Response time (clamped at category outlier ceiling to ignore distractions)
     * 3) Question relative scale (cognitive hardness 0.05..1.0)
     */
    fun scoreAttempt(
        current: CategoryProgressEntity,
        relativeScale: Double,
        isCorrect: Boolean,
        rawResponseTimeMs: Long,
        nowMs: Long = System.currentTimeMillis()
    ): AttemptOutcome {
        val category = CurriculumRegistry.getCategory(current.categoryId)
        val clampedTime = rawResponseTimeMs.coerceIn(400L, category.outlierCeilingMs)
        val targetMs = category.targetFluencyMs.toDouble()
        val ceilingMs = category.outlierCeilingMs.toDouble()

        // Fluency multiplier still rewards quick recall without allowing level-skipping spikes:
        // Very quick (<= 45% of target): 1.45..1.85
        // Fast (45%..100% of target):    1.15..1.45
        // Steady (100%..200% of target): 0.85..1.15
        // Slow (> 200% of target):       0.50..0.85
        val veryQuickThresholdMs = targetMs * 0.45
        val fluencyFactor = when {
            clampedTime <= veryQuickThresholdMs -> {
                val ratio = (1.0 - (clampedTime / veryQuickThresholdMs)).coerceIn(0.0, 1.0)
                1.45 + 0.40 * ratio
            }
            clampedTime <= targetMs -> {
                val ratio = (1.0 - ((clampedTime - veryQuickThresholdMs) / (targetMs - veryQuickThresholdMs))).coerceIn(0.0, 1.0)
                1.15 + 0.30 * ratio
            }
            clampedTime <= targetMs * 2.0 -> {
                val ratio = ((clampedTime - targetMs) / targetMs).coerceIn(0.0, 1.0)
                1.15 - 0.30 * ratio
            }
            else -> {
                val denom = (ceilingMs - targetMs * 2.0).coerceAtLeast(1000.0)
                val ratio = ((clampedTime - targetMs * 2.0) / denom).coerceIn(0.0, 1.0)
                0.85 - 0.35 * ratio
            }
        }

        val clampedScale = relativeScale.coerceIn(0.05, 1.0)
        val isVeryQuick = isCorrect && clampedTime <= targetMs * 0.55
        val isFastFluency = isCorrect && clampedTime <= targetMs * 1.10

        val rawDelta = if (isCorrect) {
            // Adaptive speed & difficulty pacing, capped so learners never skip a whole level in one answer.
            val scaleWeight = 0.80 + 0.45 * clampedScale
            val streakBonus = (current.consecutiveRight.coerceAtMost(3)) * 0.55
            val speedBoost = when {
                isVeryQuick && current.consecutiveRight >= 1 -> 1.18
                isVeryQuick -> 1.10
                else -> 1.0
            }
            ((4.4 * fluencyFactor * scaleWeight + streakBonus) * speedBoost)
                .coerceIn(2.0, MAX_MASTERY_GAIN_PER_ATTEMPT)
        } else {
            // Gentle downward adaptation on misses (slightly stronger on easy items or repeated misses)
            val scalePenaltyWeight = 1.30 - 0.55 * clampedScale
            val struggleMultiplier = if (current.consecutiveWrong >= 1) 1.25 else 1.0
            -(5.2 * scalePenaltyWeight * struggleMultiplier)
                .coerceIn(3.0, MAX_MASTERY_DROP_PER_ATTEMPT)
        }

        val uncappedScore = (current.masteryScore + rawDelta).coerceIn(0.0, 100.0)
        val startLevel = scoreToLevel(current.masteryScore)
        val maxAllowedScore = if (startLevel <= 3) ((startLevel + 1) * 20.0) - 0.01 else 100.0
        val newScore = if (isCorrect) uncappedScore.coerceAtMost(maxAllowedScore) else uncappedScore
        val newLevel = scoreToLevel(newScore)
        val newAnswered = current.questionsAnswered + 1
        val newCorrect = current.correctCount + if (isCorrect) 1 else 0
        val newAvgFluency = if (current.questionsAnswered == 0) {
            clampedTime.toDouble()
        } else {
            current.avgFluencyMs * 0.55 + clampedTime * 0.45
        }
        val newConsecutiveRight = if (isCorrect) current.consecutiveRight + 1 else 0
        val newConsecutiveWrong = if (isCorrect) 0 else current.consecutiveWrong + 1
        val mastered = newScore >= MASTERY_THRESHOLD && newAnswered >= MIN_QUESTIONS_FOR_MASTERY

        val updated = current.copy(
            masteryScore = newScore,
            currentLevel = newLevel,
            questionsAnswered = newAnswered,
            correctCount = newCorrect,
            avgFluencyMs = newAvgFluency,
            consecutiveRight = newConsecutiveRight,
            consecutiveWrong = newConsecutiveWrong,
            lastPractisedAt = nowMs,
            isMastered = mastered,
            isUnlocked = true
        )

        return AttemptOutcome(
            updatedProgress = updated,
            masteryDelta = newScore - current.masteryScore,
            clampedTimeMs = clampedTime,
            fluencyFactor = fluencyFactor,
            isFastFluency = isFastFluency
        )
    }

    fun scoreToLevel(masteryScore: Double): Int = when {
        masteryScore < 20.0 -> 1
        masteryScore < 40.0 -> 2
        masteryScore < 60.0 -> 3
        masteryScore < 80.0 -> 4
        else -> 5
    }

    /**
     * Prerequisite-gated, breadth-first spiral unlock rule:
     * 1) Only considers locked topics whose prerequisite dependencies are genuinely satisfied.
     * 2) Picks the lowest `baseDifficultyRank` eligible topic so harder subjects come after
     *    earlier foundations.
     * 3) Unlocks it once the child's active frontier catches up to its entry difficulty rank
     *    (or immediately if all unlocked topics are mastered).
     */
    fun findNewlyUnlockableCategories(
        progressList: List<CategoryProgressEntity>,
        subject: Subject = Subject.MATHS
    ): List<String> {
        val subjectCats = CurriculumRegistry.categoriesFor(subject)
        val byId = progressList.associateBy { it.categoryId }
        val ordered = subjectCats.sortedBy { it.baseDifficultyRank }
        val unlocked = ordered.filter { byId[it.id]?.isUnlocked == true }
        val eligibleLocked = ordered
            .filter { byId[it.id]?.isUnlocked != true && arePrerequisitesMet(it.id, byId) }

        if (eligibleLocked.isEmpty()) return emptyList()

        val nextCandidate = eligibleLocked.first()
        if (unlocked.size < 3) return listOf(nextCandidate.id)

        val unlockedProgress = unlocked.mapNotNull { byId[it.id] }
        val frontierProgress = unlockedProgress.filter { !it.isMastered }
        if (frontierProgress.isEmpty()) {
            // Every unlocked topic is already mastered — always open the next prerequisite-ready topic
            return listOf(nextCandidate.id)
        }

        // Keep the new-topic exploration queue focused without throttling quick learners or Year 2-6 starters
        val unexploredCount = unlockedProgress.count { it.questionsAnswered < 2 && it.masteryScore < 20.0 }
        if (unexploredCount >= 3) return emptyList()

        val candidateEntryRank = globalDifficultyRank(nextCandidate.id, 0.0)
        val frontierRanks = frontierProgress.map { globalDifficultyRank(it.categoryId, it.masteryScore) }

        val minFrontierRank = frontierRanks.minOrNull() ?: 0.0
        val avgFrontierRank = frontierRanks.average()
        val maxFrontierRank = frontierRanks.maxOrNull() ?: 0.0

        val shouldUnlockNext =
            minFrontierRank >= candidateEntryRank - 0.65 ||
                avgFrontierRank >= candidateEntryRank - 0.40 ||
                maxFrontierRank >= candidateEntryRank + 0.20

        return if (shouldUnlockNext) listOf(nextCandidate.id) else emptyList()
    }

    /**
     * Selects the next optimal question for [subject] using prerequisite-aware spiral difficulty ranking:
     * 1. On consecutive errors (>= 2), enters CONFIDENCE_RECOVERY and pulls a mastered/comfortable
     *    category at a gentle low scale to rebuild momentum.
     * 2. Introduces newly unlocked / unpractised topics gently at Level 1 (lowest rank first).
     * 3. Occasional spaced review of mastered topics (~10% chance).
     * 4. Active Learning Frontier: selects from the lowest global difficulty band (`minRank + 0.95`),
     *    rotating across least-recently-practised sibling topics so easier topics and prerequisites
     *    build steadily before any single subject climbs into high-level stretch territory.
     */
    fun selectNextQuestion(
        progressList: List<CategoryProgressEntity>,
        globalConsecutiveWrong: Int,
        lastCategoryId: String?,
        secondLastCategoryId: String?,
        subject: Subject = Subject.MATHS,
        recentQuestionSignatures: Set<String> = emptySet(),
        rng: Random = Random.Default,
        lastQuestionSignature: String? = null,
        answeredTimestamps: Map<String, Long> = emptyMap(),
        focusedCategoryId: String? = null
    ): NextQuestionPlan {
        val subjectCats = CurriculumRegistry.categoriesFor(subject)
        val subjectIds = subjectCats.map { it.id }.toSet()
        val scopedProgress = progressList.filter { it.categoryId in subjectIds }

        val newlyUnlocked = findNewlyUnlockableCategories(scopedProgress, subject)
        val workingList = scopedProgress.map {
            if (it.categoryId in newlyUnlocked) it.copy(isUnlocked = true) else it
        }
        val byId = workingList.associateBy { it.categoryId }

        if (focusedCategoryId != null && focusedCategoryId in subjectIds) {
            val focusedProgress = byId[focusedCategoryId]
            val targetLevel = (focusedProgress?.currentLevel ?: 1).coerceIn(1, 5)
            val targetScale = ((focusedProgress?.masteryScore ?: 20.0) / 100.0).coerceIn(0.18, 0.92)
            val question = generateFreshQuestion(
                categoryId = focusedCategoryId,
                level = targetLevel,
                targetScale = targetScale,
                avoidSignatures = recentQuestionSignatures,
                lastQuestionSignature = lastQuestionSignature,
                answeredTimestamps = answeredTimestamps,
                rng = rng
            )
            return NextQuestionPlan(
                question = question,
                reason = SelectionReason.FRONTIER,
                newlyUnlockedCategoryIds = newlyUnlocked
            )
        }

        val unlocked = subjectCats
            .sortedBy { it.baseDifficultyRank }
            .mapNotNull { byId[it.id] }
            .filter { it.isUnlocked }
            .ifEmpty { workingList.take(3) }

        // 1. Confidence Recovery: consecutive wrong answers -> bring back a mastered or comfortable topic!
        if (globalConsecutiveWrong >= 2) {
            val masteredOrStrong = unlocked
                .filter { (it.isMastered || it.masteryScore >= 40.0) && it.categoryId != lastCategoryId }
                .ifEmpty { unlocked.filter { it.categoryId != lastCategoryId } }
                .ifEmpty { unlocked }

            val comfortPick = masteredOrStrong.maxByOrNull { it.masteryScore } ?: unlocked.first()
            val comfortLevel = (comfortPick.currentLevel - 1).coerceAtLeast(1)
            val question = generateFreshQuestion(
                categoryId = comfortPick.categoryId,
                level = comfortLevel,
                targetScale = 0.22 + rng.nextDouble() * 0.14,
                avoidSignatures = recentQuestionSignatures,
                lastQuestionSignature = lastQuestionSignature,
                answeredTimestamps = answeredTimestamps,
                rng = rng
            )
            return NextQuestionPlan(
                question = question,
                reason = SelectionReason.CONFIDENCE_RECOVERY,
                newlyUnlockedCategoryIds = newlyUnlocked
            )
        }

        // Avoid 3-in-a-row of the same category when alternatives exist
        val avoidTriple = if (lastCategoryId != null && lastCategoryId == secondLastCategoryId && unlocked.size > 1) {
            lastCategoryId
        } else null

        val eligible = unlocked.filter { it.categoryId != avoidTriple }.ifEmpty { unlocked }

        // 2. Introduce newly unlocked / unpractised entry-level topics smoothly (prefer lowest difficulty rank first)
        val unpractised = eligible
            .filter { it.questionsAnswered < 2 && it.masteryScore < 20.0 && it.categoryId != lastCategoryId }
            .sortedBy { globalDifficultyRank(it.categoryId, it.masteryScore) }

        if (unpractised.isNotEmpty() && (newlyUnlocked.isNotEmpty() || rng.nextDouble() < 0.45)) {
            val pick = unpractised.first()
            val scale = if (pick.consecutiveWrong > 0 || pick.questionsAnswered == 0) 0.22 else 0.34
            val q = generateFreshQuestion(
                categoryId = pick.categoryId,
                level = pick.currentLevel,
                targetScale = scale,
                avoidSignatures = recentQuestionSignatures,
                lastQuestionSignature = lastQuestionSignature,
                answeredTimestamps = answeredTimestamps,
                rng = rng
            )
            return NextQuestionPlan(q, SelectionReason.EXPLORE_NEW, newlyUnlocked)
        }

        val mastered = eligible.filter { it.isMastered }
        val frontier = eligible.filter { !it.isMastered }

        // 3. Occasional spaced review of mastered topics (~10% chance)
        val otherMastered = mastered.filter { it.categoryId != lastCategoryId }
        if ((otherMastered.isNotEmpty() && rng.nextDouble() < 0.10) || (frontier.isEmpty() && mastered.isNotEmpty())) {
            val reviewPool = otherMastered.ifEmpty { mastered }
            val oldestMastered = reviewPool.minBy { it.lastPractisedAt }
            val q = generateFreshQuestion(
                categoryId = oldestMastered.categoryId,
                level = oldestMastered.currentLevel,
                targetScale = 0.55 + rng.nextDouble() * 0.25,
                avoidSignatures = recentQuestionSignatures,
                lastQuestionSignature = lastQuestionSignature,
                answeredTimestamps = answeredTimestamps,
                rng = rng
            )
            return NextQuestionPlan(q, SelectionReason.SPACED_REVIEW, newlyUnlocked)
        }

        // 4. Active Learning Frontier: Prerequisite-Aware Spiral Difficulty Band!
        val pool = frontier.ifEmpty { eligible }
        val nonImmediate = pool.filter { it.categoryId != lastCategoryId }.ifEmpty { pool }

        fun effectiveRank(item: CategoryProgressEntity): Double {
            val base = globalDifficultyRank(item.categoryId, item.masteryScore)
            val slipOffset = item.consecutiveWrong.coerceAtMost(2) * 0.35
            return base + slipOffset
        }

        val minRank = nonImmediate.minOf { effectiveRank(it) }
        val activeBand = nonImmediate.filter { effectiveRank(it) <= minRank + 0.95 }.ifEmpty { nonImmediate }

        val pick = activeBand.minByOrNull { item ->
            val recencyBucket = item.lastPractisedAt / 1000L
            val rankTieBreak = (effectiveRank(item) * 20.0).toLong()
            recencyBucket + rankTieBreak + rng.nextLong(0, 8)
        } ?: activeBand.first()

        // Tune targetScale cleanly inside the current level — ramp quickly when answering fast
        val pickCategory = CurriculumRegistry.getCategory(pick.categoryId)
        val hasFastFluency = pick.avgFluencyMs > 0.0 && pick.avgFluencyMs <= pickCategory.targetFluencyMs * 0.75
        val subLevelProgress = (pick.masteryScore % 20.0) / 20.0
        val targetScale = when {
            pick.consecutiveWrong >= 1 -> 0.22
            pick.consecutiveRight >= 2 || (pick.consecutiveRight >= 1 && hasFastFluency) ->
                (0.74 + subLevelProgress * 0.22).coerceAtMost(0.96)
            else -> (0.36 + subLevelProgress * 0.48).coerceIn(0.26, 0.88)
        }

        val question = generateFreshQuestion(
            categoryId = pick.categoryId,
            level = pick.currentLevel,
            targetScale = targetScale,
            avoidSignatures = recentQuestionSignatures,
            lastQuestionSignature = lastQuestionSignature,
            answeredTimestamps = answeredTimestamps,
            rng = rng
        )
        return NextQuestionPlan(question, SelectionReason.FRONTIER, newlyUnlocked)
    }

    /**
     * Generates a fresh question for [categoryId]/[level], strongly avoiding any question
     * in [avoidSignatures] (already answered correctly) and never repeating [lastQuestionSignature]
     * immediately back-to-back. If the entire pool at this level has already been answered correctly,
     * falls back gracefully to the least-recently-answered candidate.
     */
    internal fun generateFreshQuestion(
        categoryId: String,
        level: Int,
        targetScale: Double,
        avoidSignatures: Set<String>,
        lastQuestionSignature: String? = null,
        answeredTimestamps: Map<String, Long> = emptyMap(),
        rng: Random = Random.Default
    ): MathQuestion {
        var bestFallback: MathQuestion? = null
        var bestFallbackTime = Long.MAX_VALUE
        var anyNonImmediate: MathQuestion? = null

        val maxTries = if (avoidSignatures.isEmpty() && lastQuestionSignature == null) 1 else 48
        for (attempt in 0 until maxTries) {
            val sampledScale = when {
                attempt < 20 -> targetScale
                attempt < 36 -> (targetScale + (rng.nextDouble() * 0.32 - 0.16)).coerceIn(0.10, 0.96)
                else -> rng.nextDouble(0.10, 0.96)
            }
            val candidate = QuestionGenerator.generate(categoryId, level, sampledScale, rng)
            val sig = questionSignature(candidate)

            if (sig != lastQuestionSignature && sig !in avoidSignatures) {
                return candidate
            }

            if (sig != lastQuestionSignature) {
                if (anyNonImmediate == null) anyNonImmediate = candidate
                val ts = answeredTimestamps[sig] ?: 0L
                if (ts < bestFallbackTime) {
                    bestFallbackTime = ts
                    bestFallback = candidate
                }
            } else if (bestFallback == null) {
                bestFallback = candidate
            }
        }
        return bestFallback ?: anyNonImmediate ?: QuestionGenerator.generate(categoryId, level, targetScale, rng)
    }

    fun questionSignature(q: MathQuestion): String = buildString {
        append(q.categoryId)
        append('|')
        append(q.level)
        append('|')
        append(q.prompt.trim())
        append('|')
        append(q.focusText.orEmpty().trim())
        append('|')
        append(q.expression.orEmpty().trim())
        append('|')
        append(q.correctAnswer.trim())
        if (q.visual != null) {
            append("|V:")
            append(q.visual.toString())
        }
        if (q.englishVisual != null) {
            append("|EV:")
            append(q.englishVisual.toString())
        }
        if (q.sentenceTokens.isNotEmpty()) {
            append("|ST:")
            append(q.sentenceTokens.joinToString(" "))
        }
        if (q.tilePool.isNotEmpty()) {
            append("|TP:")
            append(q.tilePool.sorted().joinToString(","))
        }
    }

    /**
     * Weighted composite curriculum mastery score in [0.0, 100.0] for [subject].
     */
    fun computeCompositeScore(
        progressList: List<CategoryProgressEntity>,
        subject: Subject = Subject.MATHS
    ): Double {
        if (progressList.isEmpty()) return 0.0
        val byId = progressList.associateBy { it.categoryId }
        var weightedSum = 0.0
        var totalWeight = 0.0
        for (cat in CurriculumRegistry.categoriesFor(subject)) {
            val score = byId[cat.id]?.masteryScore ?: 0.0
            weightedSum += score * cat.weight
            totalWeight += cat.weight
        }
        return if (totalWeight > 0.0) (weightedSum / totalWeight).coerceIn(0.0, 100.0) else 0.0
    }

    /**
     * Maps composite curriculum mastery (0..100) to UK Primary Subject Age in months (54..138 = 4y6m..11y6m).
     */
    fun compositeToMathsAgeMonths(compositeScore: Double): Int {
        val span = MAX_MATHS_AGE_MONTHS - MIN_MATHS_AGE_MONTHS
        val months = MIN_MATHS_AGE_MONTHS + (compositeScore.coerceIn(0.0, 100.0) / 100.0) * span
        return months.roundToInt().coerceIn(MIN_MATHS_AGE_MONTHS, MAX_MATHS_AGE_MONTHS)
    }

    fun formatMathsAge(months: Int): String {
        val clamped = months.coerceIn(MIN_MATHS_AGE_MONTHS, MAX_MATHS_AGE_MONTHS)
        val yrs = clamped / 12
        val mos = clamped % 12
        return if (mos == 0) "$yrs yrs" else "$yrs yrs $mos mos"
    }

    fun formatMathsAgeShort(months: Int): String {
        val clamped = months.coerceIn(MIN_MATHS_AGE_MONTHS, MAX_MATHS_AGE_MONTHS)
        val yrs = clamped / 12
        val mos = clamped % 12
        return "${yrs}y ${mos}m"
    }

    /**
     * Seeds all 82 categories cleanly (42 Maths + 40 English). Fresh profiles (`startingYearGroup = 0`)
     * start with the 3 prerequisite-free root topics unlocked in each subject and unlock dependent topics
     * automatically as prerequisites are reached.
     */
    fun seedInitialProgress(profileId: Long, startingYearGroup: Int): List<CategoryProgressEntity> {
        val yr = startingYearGroup.coerceIn(0, 6)
        return CurriculumRegistry.allCategories.map { cat ->
            val unlocked = if (yr == 0) {
                cat.prerequisites.isEmpty()
            } else {
                cat.startYearGroup <= yr || cat.prerequisites.isEmpty()
            }
            val initialScore = when {
                yr == 0 -> if (unlocked) 6.0 else 0.0
                cat.startYearGroup < yr - 1 -> (58.0 + (yr - cat.startYearGroup) * 8.0).coerceAtMost(84.0)
                cat.startYearGroup == yr - 1 -> 42.0
                cat.startYearGroup == yr -> 16.0
                unlocked -> 6.0
                else -> 0.0
            }
            CategoryProgressEntity(
                profileId = profileId,
                categoryId = cat.id,
                masteryScore = initialScore,
                currentLevel = scoreToLevel(initialScore),
                questionsAnswered = 0,
                correctCount = 0,
                avgFluencyMs = 0.0,
                consecutiveWrong = 0,
                consecutiveRight = 0,
                lastPractisedAt = 0L,
                isMastered = false,
                isUnlocked = unlocked
            )
        }
    }

    data class AchievementProgress(
        val achievement: AchievementDefinition,
        val current: Int,
        val target: Int,
        val progressLabel: String,
        val isUnlocked: Boolean
    ) {
        val fraction: Float
            get() = if (isUnlocked) 1f else if (target <= 0) 0f else (current.toFloat() / target.toFloat()).coerceIn(0f, 1f)
    }

    /**
     * Computes live progress toward any of the 20 stamp-mapped achievements so the Stamp Book
     * can display concrete progress bars and unlock requirements on locked Achievement Stamps.
     */
    fun evaluateAchievementProgress(
        achievementId: String,
        levelsCompleted: Int,
        totalCorrect: Int,
        bestStreak: Int,
        progressList: List<CategoryProgressEntity>,
        isAlreadyUnlocked: Boolean = false
    ): AchievementProgress? {
        val def = CurriculumRegistry.achievementById(achievementId) ?: return null
        val practisedCategories = progressList.count { it.questionsAnswered > 0 }
        val masteredCategories = progressList.count { it.isMastered }
        val practisedMaths = progressList.any {
            it.questionsAnswered > 0 && CurriculumRegistry.subjectOfCategory(it.categoryId) == Subject.MATHS
        }
        val practisedEnglishCount = progressList.count {
            it.questionsAnswered > 0 && CurriculumRegistry.subjectOfCategory(it.categoryId) == Subject.ENGLISH
        }

        val (rawCurrent, target, unit) = when (achievementId) {
            "first_correct" -> Triple(totalCorrect, 1, "correct")
            "streak_5" -> Triple(bestStreak, 5, "streak")
            "dual_explorer" -> Triple((if (practisedMaths) 1 else 0) + (if (practisedEnglishCount > 0) 1 else 0), 2, "subjects")
            "level_50" -> Triple(levelsCompleted, 50, "levels")
            "level_150" -> Triple(levelsCompleted, 150, "levels")
            "streak_10" -> Triple(bestStreak, 10, "streak")
            "first_mastery" -> Triple(masteredCategories, 1, "mastered")
            "eng_word_wizard" -> Triple(practisedEnglishCount, 5, "English topics")
            "level_400" -> Triple(levelsCompleted, 400, "levels")
            "level_800" -> Triple(levelsCompleted, 800, "levels")
            "streak_20" -> Triple(bestStreak, 20, "streak")
            "explorer_15" -> Triple(practisedCategories, 15, "topics")
            "mastery_5" -> Triple(masteredCategories, 5, "mastered")
            "level_1500" -> Triple(levelsCompleted, 1500, "levels")
            "level_2500" -> Triple(levelsCompleted, 2500, "levels")
            "mastery_15" -> Triple(masteredCategories, 15, "mastered")
            "level_3250" -> Triple(levelsCompleted, 3250, "levels")
            "level_4000" -> Triple(levelsCompleted, 4000, "levels")
            "level_4500" -> Triple(levelsCompleted, 4500, "levels")
            "level_5000" -> Triple(levelsCompleted, 5000, "levels")
            else -> Triple(0, 1, "")
        }

        val clamped = rawCurrent.coerceIn(0, target)
        val unlocked = isAlreadyUnlocked || clamped >= target
        val label = if (unlocked) {
            "Unlocked!"
        } else {
            "$clamped / $target $unit".trim()
        }
        return AchievementProgress(
            achievement = def,
            current = if (unlocked) target else clamped,
            target = target,
            progressLabel = label,
            isUnlocked = unlocked
        )
    }

    /**
     * Evaluates whether any new stamp-granting achievements were earned right after an attempt
     * (shared across Maths & English and balanced across the Level 1–5,000 curve).
     */
    fun evaluateNewAchievements(
        alreadyUnlockedIds: Set<String>,
        totalQuestionsAnswered: Int,
        totalCorrect: Int,
        currentStreak: Int,
        sessionFastCount: Int = 0,
        progressList: List<CategoryProgressEntity>,
        startMathsAgeMonths: Int = 54,
        newMathsAgeMonths: Int = 54,
        levelsCompleted: Int = totalCorrect,
        bestStreak: Int = currentStreak
    ): List<AchievementDefinition> {
        val effectiveBestStreak = maxOf(bestStreak, currentStreak)
        return CurriculumRegistry.achievements.filter { def ->
            if (def.id in alreadyUnlockedIds) return@filter false
            val progress = evaluateAchievementProgress(
                achievementId = def.id,
                levelsCompleted = levelsCompleted,
                totalCorrect = totalCorrect,
                bestStreak = effectiveBestStreak,
                progressList = progressList,
                isAlreadyUnlocked = false
            )
            progress != null && progress.current >= progress.target
        }
    }
}
