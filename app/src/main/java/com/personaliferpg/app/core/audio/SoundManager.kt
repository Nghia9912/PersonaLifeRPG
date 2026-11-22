package com.personaliferpg.app.core.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.SoundPool
import androidx.annotation.RawRes

enum class P5Sfx {
    CURSOR,
    CONFIRM,
    CANCEL,
    NOTE_UP,
    RANK_UP
}

class SoundManager(context: Context) {
    private val soundPool: SoundPool
    private val soundMap = mutableMapOf<P5Sfx, Int>()
    var isMuted: Boolean = false

    init {
        val attrs = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_GAME)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
            .build()

        soundPool = SoundPool.Builder()
            .setMaxStreams(6)
            .setAudioAttributes(attrs)
            .build()

        // [ASSET] Sau khi chèn các file .ogg vào res/raw/, bỏ comment các dòng sau:
        // load(context, P5Sfx.CURSOR, R.raw.sfx_cursor)
        // load(context, P5Sfx.CONFIRM, R.raw.sfx_confirm)
        // load(context, P5Sfx.CANCEL, R.raw.sfx_cancel)
        // load(context, P5Sfx.NOTE_UP, R.raw.sfx_note_up)
        // load(context, P5Sfx.RANK_UP, R.raw.sfx_rank_up)
    }

    private fun load(context: Context, sfx: P5Sfx, @RawRes resId: Int) {
        soundMap[sfx] = soundPool.load(context, resId, 1)
    }

    fun play(sfx: P5Sfx, volume: Float = 0.9f) {
        if (isMuted) return
        val soundId = soundMap[sfx] ?: return
        soundPool.play(soundId, volume, volume, 1, 0, 1.0f)
    }

    fun release() {
        soundPool.release()
    }
}
