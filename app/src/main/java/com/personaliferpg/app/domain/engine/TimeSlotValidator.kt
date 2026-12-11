package com.personaliferpg.app.domain.engine

object TimeSlotValidator {
    fun validate(
        startEpochMs: Long,
        endEpochMs: Long,
        objective: String,
        passCriteria: String,
        existingOverlapCount: Int
    ): String? {
        if (objective.trim().isBlank()) return "Objective chưa được nhập."
        if (passCriteria.trim().isBlank()) return "Pass Criteria chưa được công bố."
        if (endEpochMs <= startEpochMs) return "Thời gian kết thúc phải sau thời gian bắt đầu."
        if (existingOverlapCount > 0) return "Khung giờ này chồng lên Time Slot đã có."
        return null
    }
}
