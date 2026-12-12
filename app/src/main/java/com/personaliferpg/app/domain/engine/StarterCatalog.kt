package com.personaliferpg.app.domain.engine

import com.personaliferpg.app.domain.model.SocialStatType

data class StarterActivityTemplate(
    val id: String,
    val title: String,
    val description: String,
    val primaryStat: SocialStatType,
    val intensityNotes: Int
)

data class PalaceInspiration(
    val title: String,
    val stat: SocialStatType
)

/**
 * Danh sách hoạt động khởi đầu chuẩn bị sẵn cho Stage 1 (chọn 3 hoạt động quen thuộc)
 * và làm tiền đề cho Mementos ở Stage 2.
 */
object StarterCatalog {

    val starterActivities: List<StarterActivityTemplate> = listOf(
        StarterActivityTemplate(
            id = "read_deep",
            title = "Đọc sách & ghi chú",
            description = "Đọc 15–30 trang sách chuyên môn hoặc ngoại ngữ rồi tóm tắt ý chính",
            primaryStat = SocialStatType.KNOWLEDGE,
            intensityNotes = 2
        ),
        StarterActivityTemplate(
            id = "study_language",
            title = "Học ngoại ngữ chủ động",
            description = "Luyện nghe/nói hoặc ôn từ vựng theo ngữ cảnh",
            primaryStat = SocialStatType.KNOWLEDGE,
            intensityNotes = 2
        ),
        StarterActivityTemplate(
            id = "deep_work_build",
            title = "Làm dự án / Thực hành kỹ năng",
            description = "Viết code, thiết kế hoặc tạo sản phẩm thực tế không xao nhãng",
            primaryStat = SocialStatType.PROFICIENCY,
            intensityNotes = 3
        ),
        StarterActivityTemplate(
            id = "craft_practice",
            title = "Luyện tay nghề mỗi ngày",
            description = "Luyện đàn, vẽ, viết hoặc chỉnh sửa kỹ thuật cốt lõi",
            primaryStat = SocialStatType.PROFICIENCY,
            intensityNotes = 2
        ),
        StarterActivityTemplate(
            id = "workout_train",
            title = "Tập luyện thể chất",
            description = "Chạy bộ, gym hoặc giãn cơ dù ngày bận rộn",
            primaryStat = SocialStatType.GUTS,
            intensityNotes = 2
        ),
        StarterActivityTemplate(
            id = "face_hard_task",
            title = "Xử lý việc hay né tránh",
            description = "Chủ động giải quyết đầu việc khó nhất trong ngày trước tiên",
            primaryStat = SocialStatType.GUTS,
            intensityNotes = 3
        ),
        StarterActivityTemplate(
            id = "clean_leblanc",
            title = "Dọn dẹp góc làm việc",
            description = "Giữ bàn học, phòng ở gọn gàng giống quán Leblanc",
            primaryStat = SocialStatType.KINDNESS,
            intensityNotes = 1
        ),
        StarterActivityTemplate(
            id = "help_or_care",
            title = "Hỏi thăm & hỗ trợ người thân",
            description = "Lắng nghe chân thành hoặc giúp một việc nhỏ cho người xung quanh",
            primaryStat = SocialStatType.KINDNESS,
            intensityNotes = 2
        ),
        StarterActivityTemplate(
            id = "present_or_write",
            title = "Diễn đạt & chia sẻ ý tưởng",
            description = "Viết bài chia sẻ ngắn hoặc trình bày rõ ràng quan điểm của bạn",
            primaryStat = SocialStatType.CHARM,
            intensityNotes = 2
        ),
        StarterActivityTemplate(
            id = "groom_and_poise",
            title = "Chăm chút phong thái",
            description = "Ngủ đúng giờ, chuẩn bị trang phục và giữ giao tiếp tự tin",
            primaryStat = SocialStatType.CHARM,
            intensityNotes = 1
        ),
        StarterActivityTemplate(
            id = "journal_reflection",
            title = "Viết nhật ký phản tư",
            description = "Ghi lại một điều đã học, một điều biết ơn và một bước tiếp theo",
            primaryStat = SocialStatType.KNOWLEDGE,
            intensityNotes = 1
        ),
        StarterActivityTemplate(
            id = "walk_outdoors",
            title = "Đi bộ ngoài trời",
            description = "Đi bộ hoặc vận động nhẹ trong khoảng thời gian phù hợp với sức khỏe",
            primaryStat = SocialStatType.GUTS,
            intensityNotes = 1
        ),
        StarterActivityTemplate(
            id = "cook_simple_meal",
            title = "Tự chuẩn bị bữa ăn",
            description = "Chuẩn bị một bữa ăn đơn giản, đủ dinh dưỡng và an toàn",
            primaryStat = SocialStatType.PROFICIENCY,
            intensityNotes = 1
        ),
        StarterActivityTemplate(
            id = "practice_mindfulness",
            title = "Tĩnh tâm vài phút",
            description = "Thở chậm, thiền hoặc nghỉ yên trong vài phút mà không ép bản thân",
            primaryStat = SocialStatType.KINDNESS,
            intensityNotes = 1
        ),
        StarterActivityTemplate(
            id = "ask_for_feedback",
            title = "Xin phản hồi cụ thể",
            description = "Hỏi một người đáng tin về một điểm có thể cải thiện trong công việc",
            primaryStat = SocialStatType.GUTS,
            intensityNotes = 2
        ),
        StarterActivityTemplate(
            id = "practice_presentation",
            title = "Luyện trình bày",
            description = "Giải thích một ý tưởng trong vài phút và tự nhận xét độ rõ ràng",
            primaryStat = SocialStatType.CHARM,
            intensityNotes = 2
        ),
        StarterActivityTemplate(
            id = "organize_finances",
            title = "Xem lại chi tiêu",
            description = "Ghi nhận các khoản chi gần đây và chọn một điều chỉnh thực tế",
            primaryStat = SocialStatType.KNOWLEDGE,
            intensityNotes = 2
        ),
        StarterActivityTemplate(
            id = "creative_practice",
            title = "Tạo một bản nháp sáng tạo",
            description = "Vẽ, viết, làm nhạc hoặc tạo một bản nháp nhỏ thay vì chờ hoàn hảo",
            primaryStat = SocialStatType.PROFICIENCY,
            intensityNotes = 2
        ),
        StarterActivityTemplate(
            id = "meaningful_check_in",
            title = "Kết nối chân thành",
            description = "Chủ động hỏi thăm một người và dành thời gian lắng nghe",
            primaryStat = SocialStatType.KINDNESS,
            intensityNotes = 2
        ),
        StarterActivityTemplate(
            id = "wind_down_routine",
            title = "Chuẩn bị nghỉ ngơi",
            description = "Tắt màn hình sớm hơn, thư giãn và chuẩn bị cho giấc ngủ",
            primaryStat = SocialStatType.KINDNESS,
            intensityNotes = 1
        )
    )

    val palaceInspirations: List<PalaceInspiration> = listOf(
        PalaceInspiration("Hoàn thiện App Portfolio", SocialStatType.PROFICIENCY),
        PalaceInspiration("Chinh phục chứng chỉ Ngoại ngữ", SocialStatType.KNOWLEDGE),
        PalaceInspiration("Kỷ luật thể lực 30 ngày", SocialStatType.GUTS),
        PalaceInspiration("Xây dựng mạng lưới & giao tiếp tự tin", SocialStatType.CHARM)
    )
}
