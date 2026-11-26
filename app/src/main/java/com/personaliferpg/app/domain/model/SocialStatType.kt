package com.personaliferpg.app.domain.model

/**
 * 5 chỉ số Social Stats cốt lõi theo đúng thứ tự 5 cánh sao Persona 5:
 * 0: Knowledge (đỉnh trên)
 * 1: Guts (cánh phải)
 * 2: Proficiency (cánh dưới-phải)
 * 3: Kindness (cánh dưới-trái)
 * 4: Charm (cánh trái)
 */
enum class SocialStatType(
    val displayName: String,
    val vietnameseName: String,
    val description: String,
    val titles: List<String>
) {
    KNOWLEDGE(
        displayName = "Knowledge",
        vietnameseName = "Tri thức",
        description = "Năng lực học hỏi, phân tích và giải quyết vấn đề.",
        titles = listOf("Oblivious", "Learned", "Scholarly", "Encyclopedic", "Erudite")
    ),
    GUTS(
        displayName = "Guts",
        vietnameseName = "Bản lĩnh",
        description = "Khả năng đối mặt việc khó, kỷ luật và vượt qua trì hoãn.",
        titles = listOf("Milquetoast", "Bold", "Staunch", "Dauntless", "Lionhearted")
    ),
    PROFICIENCY(
        displayName = "Proficiency",
        vietnameseName = "Kỹ năng",
        description = "Năng lực thực hành, tạo ra sản phẩm và làm chủ công cụ.",
        titles = listOf("Bumbling", "Decent", "Skilled", "Masterful", "Transcendent")
    ),
    KINDNESS(
        displayName = "Kindness",
        vietnameseName = "Thấu cảm",
        description = "Sự lắng nghe, chăm sóc bản thân/không gian sống và hỗ trợ người khác.",
        titles = listOf("Inoffensive", "Considerate", "Empathetic", "Selfless", "Angelic")
    ),
    CHARM(
        displayName = "Charm",
        vietnameseName = "Sức hút",
        description = "Kỹ năng giao tiếp, thuyết phục và xây dựng sự tin cậy.",
        titles = listOf("Existent", "Head-turning", "Suave", "Charismatic", "Debonair")
    );

    fun titleForRank(rank: Int): String =
        titles[(rank - 1).coerceIn(0, titles.lastIndex)]
}
