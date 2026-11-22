package com.personaliferpg.app.core.assets

import androidx.annotation.DrawableRes
import com.personaliferpg.app.R

/**
 * Mỗi biểu cảm Morgana gồm:
 * - 1 ảnh base (512×512) — toàn thân, miệng đóng, mắt mặc định
 * - 3 ảnh miệng overlay _m1/_m2/_m3 (256×128) — lip-sync khi "nói"
 * - 0–2 ảnh mắt overlay _e1/_e2 (256×256) — blink / biểu cảm mắt
 *
 * Overlay miệng ghép vào bottom-center, overlay mắt ghép vào top-center
 * của ảnh base.
 */
data class MorganaSpriteSet(
    @DrawableRes val base: Int,
    @DrawableRes val m1: Int,
    @DrawableRes val m2: Int,
    @DrawableRes val m3: Int,
    @DrawableRes val e1: Int? = null, // Một số biểu cảm (smiling, greedy) không có overlay mắt
    @DrawableRes val e2: Int? = null
)

enum class MorganaMood(
    val label: String
) {
    NEUTRAL("Bình thường"),
    SMILING("Mỉm cười"),
    SCOWLING("Khó chịu"),
    FROWNING("Lo lắng"),
    SURPRISED("Ngạc nhiên"),
    SQUINTING("Nheo mắt"),
    GREEDY("Ham muốn"),
    SCARED("Sợ hãi"),
    GRINNING("Toe toét");

    val sprites: MorganaSpriteSet
        get() = when (this) {
            NEUTRAL -> MorganaSpriteSet(
                base = R.drawable.morgana_neutral,
                m1 = R.drawable.morgana_neutral_m1,
                m2 = R.drawable.morgana_neutral_m2,
                m3 = R.drawable.morgana_neutral_m3,
                e1 = R.drawable.morgana_neutral_e1,
                e2 = R.drawable.morgana_neutral_e2
            )
            SMILING -> MorganaSpriteSet(
                base = R.drawable.morgana_smiling,
                m1 = R.drawable.morgana_smiling_m1,
                m2 = R.drawable.morgana_smiling_m2,
                m3 = R.drawable.morgana_smiling_m3
                // Mắt nhắm sẵn trong base, không có overlay
            )
            SCOWLING -> MorganaSpriteSet(
                base = R.drawable.morgana_scowling,
                m1 = R.drawable.morgana_scowling_m1,
                m2 = R.drawable.morgana_scowling_m2,
                m3 = R.drawable.morgana_scowling_m3,
                e1 = R.drawable.morgana_scowling_e1,
                e2 = R.drawable.morgana_scowling_e2
            )
            FROWNING -> MorganaSpriteSet(
                base = R.drawable.morgana_frowning,
                m1 = R.drawable.morgana_frowning_m1,
                m2 = R.drawable.morgana_frowning_m2,
                m3 = R.drawable.morgana_frowning_m3,
                e1 = R.drawable.morgana_frowning_e1,
                e2 = R.drawable.morgana_frowning_e2
            )
            SURPRISED -> MorganaSpriteSet(
                base = R.drawable.morgana_surprised,
                m1 = R.drawable.morgana_surprised_m1,
                m2 = R.drawable.morgana_surprised_m2,
                m3 = R.drawable.morgana_surprised_m3,
                e1 = R.drawable.morgana_surprised_e1,
                e2 = R.drawable.morgana_surprised_e2
            )
            SQUINTING -> MorganaSpriteSet(
                base = R.drawable.morgana_squinting,
                m1 = R.drawable.morgana_squinting_m1,
                m2 = R.drawable.morgana_squinting_m2,
                m3 = R.drawable.morgana_squinting_m3,
                e1 = R.drawable.morgana_squinting_e1,
                e2 = R.drawable.morgana_squinting_e2
            )
            GREEDY -> MorganaSpriteSet(
                base = R.drawable.morgana_greedy,
                m1 = R.drawable.morgana_greedy_m1,
                m2 = R.drawable.morgana_greedy_m2,
                m3 = R.drawable.morgana_greedy_m3
                // Mắt lấp lánh sẵn trong base, không có overlay
            )
            SCARED -> MorganaSpriteSet(
                base = R.drawable.morgana_scared,
                m1 = R.drawable.morgana_scared_m1,
                m2 = R.drawable.morgana_scared_m2,
                m3 = R.drawable.morgana_scared_m3,
                e1 = R.drawable.morgana_scared_e1,
                e2 = R.drawable.morgana_scared_e2
            )
            GRINNING -> MorganaSpriteSet(
                base = R.drawable.morgana_grinning,
                m1 = R.drawable.morgana_grinning_m1,
                m2 = R.drawable.morgana_grinning_m2,
                m3 = R.drawable.morgana_grinning_m3,
                e1 = R.drawable.morgana_grinning_e1,
                e2 = R.drawable.morgana_grinning_e2
            )
        }
}
