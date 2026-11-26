package com.personaliferpg.app.domain.engine

import kotlin.math.floor

/**
 * Hidden Math Engine (thuần Kotlin, 0 phụ thuộc Android).
 * Toàn bộ công thức tính toán chạy ngầm theo spec:
 *   M_s = 1 + (X_s / 100)
 *   ΔX_s = B × D × Q × diminishingFactor
 *
 * Giao diện chính chỉ hiển thị Rank 1–5 và cường độ ♪/♪♪/♪♪♪.
 */
object StatFormula {

    /**
     * Hệ số tăng trưởng Growth Multiplier:
     * 0 XP -> 1.00× (Rank 1)
     * 100 XP -> 2.00× (Rank 2)
     * 400+ XP -> 5.00×+ (Rank 5 / MAX)
     */
    fun growthMultiplier(xp: Double): Double {
        return 1.0 + (xp.coerceAtLeast(0.0) / 100.0)
    }

    /**
     * Quy đổi điểm XP tích lũy thành giá trị visual trên biểu đồ ngôi sao [1.0f .. 5.0f].
     */
    fun xpToVisualRank(xp: Double): Float {
        return growthMultiplier(xp).toFloat().coerceIn(1f, 5f)
    }

    /**
     * Quy đổi giá trị Rank liên tục [1.0f .. 5.0f] sang Rank nguyên 1..5.
     */
    fun visualToRankInt(visualRank: Float): Int {
        return floor(visualRank.coerceIn(1f, 5f) + 0.0001f).toInt().coerceIn(1, 5)
    }

    /**
     * Tính điểm XP cộng thêm cho 1 nhiệm vụ: ΔX = B × D × Q × diminishing.
     */
    fun computeQuestDeltaXp(
        basePoints: Double,
        difficultyFactor: Double,
        qualityScore: Double,
        diminishingFactor: Double = 1.0
    ): Double {
        val safeBase = basePoints.coerceAtLeast(0.0)
        val safeDifficulty = difficultyFactor.coerceIn(0.5, 2.5)
        val safeQuality = qualityScore.coerceIn(0.0, 1.5)
        val safeDiminishing = diminishingFactor.coerceIn(0.1, 1.0)
        return safeBase * safeDifficulty * safeQuality * safeDiminishing
    }

    /**
     * Format ký hiệu cường độ ẩn toán học ♪ / ♪♪ / ♪♪♪.
     */
    fun intensityNotesLabel(notesCount: Int): String {
        return "♪".repeat(notesCount.coerceIn(1, 3))
    }
}
