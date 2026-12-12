package com.personaliferpg.app.core.audio

import android.annotation.SuppressLint
import android.content.Context
import android.media.AudioAttributes
import android.media.SoundPool
import androidx.annotation.RawRes

enum class P5Sfx(val resName: String) {
    CURSOR("sfx_cursor"),
    CONFIRM("sfx_confirm"),
    CANCEL("sfx_cancel"),
    TEXT_BLIP("sfx_text_blip"),
    NOTE_UP("sfx_note_up"),
    RANK_UP("sfx_rank_up"),
    CALLING_CARD("sfx_calling_card")
}

/**
 * Trình phát SFX độ trễ thấp bằng SoundPool.
 * Tự động phát hiện và nạp bất kỳ file .ogg / .wav nào có tên khớp trong res/raw/
 * (vd: sfx_cursor.ogg, sfx_confirm.ogg, sfx_text_blip.ogg...).
 * Nếu người dùng chưa chèn file vào res/raw/, app vẫn chạy mượt và không lỗi.
 */
class SoundManager(context: Context) {
    private val soundPool: SoundPool
    private val soundMap = mutableMapOf<P5Sfx, Int>()
    private val loadedIds = mutableSetOf<Int>()
    var isMuted: Boolean = false

    init {
        val attrs = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_GAME)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
            .build()

        soundPool = SoundPool.Builder()
            .setMaxStreams(8)
            .setAudioAttributes(attrs)
            .build()

        soundPool.setOnLoadCompleteListener { _, sampleId, status ->
            if (status == 0) {
                loadedIds.add(sampleId)
            }
        }

        preloadAllAvailable(context)
    }

    @SuppressLint("DiscouragedApi")
    private fun preloadAllAvailable(context: Context) {
        val pkg = context.packageName
        P5Sfx.entries.forEach { sfx ->
            val resId = context.resources.getIdentifier(sfx.resName, "raw", pkg)
            if (resId != 0) {
                load(context, sfx, resId)
            }
        }
    }

    private fun load(context: Context, sfx: P5Sfx, @RawRes resId: Int) {
        soundMap[sfx] = soundPool.load(context, resId, 1)
    }

    fun hasSfx(sfx: P5Sfx): Boolean = soundMap.containsKey(sfx)

    fun loadedCount(): Int = soundMap.size

    fun play(sfx: P5Sfx, volume: Float = 0.85f) {
        if (isMuted) return
        val soundId = soundMap[sfx] ?: return
        if (soundId !in loadedIds) return
        soundPool.play(soundId, volume, volume, 1, 0, 1.0f)
    }

    fun release() {
        soundPool.release()
    }
}
