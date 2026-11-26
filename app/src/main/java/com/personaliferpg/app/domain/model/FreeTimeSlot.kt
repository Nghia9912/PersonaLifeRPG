package com.personaliferpg.app.domain.model

import com.personaliferpg.app.core.assets.MorganaMood

enum class FreeTimeSlot(
    val title: String,
    val timeRange: String,
    val subtitle: String,
    val morganaMood: MorganaMood,
    val morganaReaction: String
) {
    MORNING(
        title = "Sáng sớm",
        timeRange = "06:00 – 09:00",
        subtitle = "Đầu óc minh mẫn, phù hợp học và làm việc sâu",
        morganaMood = MorganaMood.SMILING,
        morganaReaction = "Dậy sớm đón bình minh à? Đầu óc lúc sáng sớm là sắc bén nhất đấy!"
    ),
    AFTERNOON(
        title = "Buổi chiều",
        timeRange = "13:30 – 17:30",
        subtitle = "Nhịp độ ổn định, dễ xử lý dự án trọng tâm",
        morganaMood = MorganaMood.NEUTRAL,
        morganaReaction = "Buổi chiều là khoảng thời gian tuyệt vời để đẩy tiến độ Palace!"
    ),
    EVENING(
        title = "Buổi tối",
        timeRange = "19:00 – 22:00",
        subtitle = "Khoảng thời gian riêng sau giờ học / giờ làm",
        morganaMood = MorganaMood.GRINNING,
        morganaReaction = "Buổi tối ở Leblanc cũng là lúc Phantom Thieves lên kế hoạch đấy!"
    ),
    LATE_NIGHT(
        title = "Đêm khuya",
        timeRange = "22:00 – 01:00",
        subtitle = "Yên tĩnh tuyệt đối, nhưng nhớ ngủ đủ giấc nhé",
        morganaMood = MorganaMood.FROWNING,
        morganaReaction = "Cú đêm à? Cũng được thôi, nhưng đừng thức quá muộn kẻo tớ bắt đi ngủ sớm đấy!"
    )
}

enum class AuthMethod(val label: String) {
    GOOGLE("Google Sign-In"),
    EMAIL("Email"),
    LOCAL_OFFLINE("Local Offline")
}
