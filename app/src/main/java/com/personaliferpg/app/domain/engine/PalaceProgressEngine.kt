package com.personaliferpg.app.domain.engine

object PalaceProgressEngine {
    fun progressPercent(completedMilestones: Int, totalMilestones: Int): Float {
        if (totalMilestones <= 0) return 0f
        return (completedMilestones.coerceIn(0, totalMilestones).toFloat() / totalMilestones * 100f)
            .coerceIn(0f, 100f)
    }
}
