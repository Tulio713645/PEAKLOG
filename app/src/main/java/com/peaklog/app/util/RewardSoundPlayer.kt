package com.peaklog.app.util

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioManager
import android.media.SoundPool
import com.peaklog.app.R
import com.peaklog.app.domain.model.ProgressResult

/**
 * Gerencia os efeitos sonoros de recompensa ao alcançar progresso ou PR.
 * Usa SoundPool para sons curtos e rápidos sem latência.
 *
 * Respeita o contexto de áudio do usuário (não toca em modo silencioso).
 */
class RewardSoundPlayer(private val context: Context) {

    private var soundPool: SoundPool? = null
    private var progressSoundId: Int = 0
    private var prSoundId: Int = 0
    private var isSoundEnabled: Boolean = true

    init {
        initSoundPool()
    }

    private fun initSoundPool() {
        val audioAttributes = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
            .build()

        soundPool = SoundPool.Builder()
            .setMaxStreams(2)
            .setAudioAttributes(audioAttributes)
            .build()

        // Carregar sons (assumindo que você vai adicionar res/raw/progress_sound.ogg e pr_sound.ogg)
        // Para MVP, você pode usar sons de sistema ou criar sons simples
        try {
            progressSoundId = soundPool?.load(context, R.raw.progress_sound, 1) ?: 0
            prSoundId = soundPool?.load(context, R.raw.pr_sound, 1) ?: 0
        } catch (e: Exception) {
            // Fallback: se os arquivos não existirem, não quebra o app
            e.printStackTrace()
        }
    }

    /**
     * Toca o som apropriado baseado no resultado da progressão.
     */
    fun playRewardSound(result: ProgressResult) {
        if (!isSoundEnabled) return
        if (!shouldPlaySound()) return

        val soundId = when (result) {
            is ProgressResult.NewPR -> prSoundId
            is ProgressResult.Progress -> progressSoundId
            is ProgressResult.None -> return // Não toca nada
        }

        if (soundId != 0) {
            soundPool?.play(soundId, 0.7f, 0.7f, 1, 0, 1.0f)
        }
    }

    /**
     * Verifica se o som deve ser tocado (respeita modo silencioso).
     */
    private fun shouldPlaySound(): Boolean {
        val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager
        return audioManager?.ringerMode == AudioManager.RINGER_MODE_NORMAL
    }

    /**
     * Liga ou desliga os sons de recompensa.
     */
    fun setSoundEnabled(enabled: Boolean) {
        isSoundEnabled = enabled
    }

    fun isSoundEnabled(): Boolean = isSoundEnabled

    /**
     * Libera recursos ao destruir o player.
     */
    fun release() {
        soundPool?.release()
        soundPool = null
    }
}
