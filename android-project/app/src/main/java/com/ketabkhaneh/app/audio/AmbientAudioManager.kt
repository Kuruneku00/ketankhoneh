package com.ketabkhaneh.app.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFocusRequest
import android.media.AudioManager
import android.media.MediaPlayer
import android.os.Build
import com.ketabkhaneh.app.R
import com.ketabkhaneh.app.database.AmbientSoundId
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.abs

/**
 * Multi-channel offline ambient audio engine with smooth fade-ins, fade-outs,
 * crossfading between Reading Worlds, AudioFocus handling, and zero click/jump artifacts.
 */
class AmbientAudioManager(context: Context) {

    private val appContext = context.applicationContext
    private val audioManager = appContext.getSystemService(Context.AUDIO_SERVICE) as AudioManager
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    private val players = mutableMapOf<AmbientSoundId, MediaPlayer>()
    private val currentVolumes = mutableMapOf<AmbientSoundId, Float>()
    private val targetVolumes = mutableMapOf<AmbientSoundId, Float>()
    private var rampJob: Job? = null

    private var hasFocus = false
    private var duckMultiplier = 1.0f
    private var lastPlaybackAllowed = false

    private val focusChangeListener = AudioManager.OnAudioFocusChangeListener { change ->
        when (change) {
            AudioManager.AUDIOFOCUS_LOSS,
            AudioManager.AUDIOFOCUS_LOSS_TRANSIENT -> {
                hasFocus = false
                fadeOutAndPauseAll()
            }
            AudioManager.AUDIOFOCUS_LOSS_TRANSIENT_CAN_DUCK -> {
                duckMultiplier = 0.35f
                startSmoothRamp(durationMs = 240L, releaseSilent = false)
            }
            AudioManager.AUDIOFOCUS_GAIN -> {
                hasFocus = true
                duckMultiplier = 1.0f
                if (lastPlaybackAllowed) {
                    players.forEach { (id, player) ->
                        if ((targetVolumes[id] ?: 0f) > 0.005f && !player.isPlaying) {
                            player.setVolume(0f, 0f)
                            currentVolumes[id] = 0f
                            player.start()
                        }
                    }
                    startSmoothRamp(durationMs = 360L, releaseSilent = true)
                }
            }
        }
    }

    private val focusRequest: AudioFocusRequest? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
        AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN)
            .setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_MEDIA)
                    .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                    .build()
            )
            .setAcceptsDelayedFocusGain(true)
            .setOnAudioFocusChangeListener(focusChangeListener)
            .build()
    } else {
        null
    }

    fun syncState(
        isPlaying: Boolean,
        isMuted: Boolean,
        isForeground: Boolean,
        masterVolume: Float,
        enabledMap: Map<AmbientSoundId, Boolean>,
        volumeMap: Map<AmbientSoundId, Float>
    ) {
        val shouldPlayAny = isPlaying && !isMuted && isForeground && masterVolume > 0.005f &&
            enabledMap.any { (id, on) -> on && (volumeMap[id] ?: 0f) > 0.005f }

        lastPlaybackAllowed = shouldPlayAny

        if (!shouldPlayAny) {
            AmbientSoundId.entries.forEach { targetVolumes[it] = 0f }
            fadeOutAndPauseAll()
            return
        }

        if (!requestFocus()) {
            fadeOutAndPauseAll()
            return
        }

        val clampedMaster = masterVolume.coerceIn(0f, 1f)
        AmbientSoundId.entries.forEach { id ->
            val enabled = enabledMap[id] ?: false
            val channelVol = (volumeMap[id] ?: 0f).coerceIn(0f, 1f)
            val effectiveVol = if (enabled) clampedMaster * channelVol else 0f
            targetVolumes[id] = effectiveVol

            if (effectiveVol > 0.005f) {
                val player = ensurePlayer(id)
                if (player != null && !player.isPlaying) {
                    val startVol = currentVolumes[id] ?: 0f
                    runCatching {
                        player.setVolume(startVol * duckMultiplier, startVol * duckMultiplier)
                        player.start()
                    }
                }
            }
        }

        // Crossfades newly disabled tracks out smoothly while fading enabled tracks in
        startSmoothRamp(durationMs = 380L, releaseSilent = true)
    }

    private fun startSmoothRamp(durationMs: Long, releaseSilent: Boolean, pauseAllAtEnd: Boolean = false) {
        rampJob?.cancel()
        rampJob = scope.launch {
            val steps = (durationMs / 24L).toInt().coerceAtLeast(1)
            val startSnapshot = AmbientSoundId.entries.associateWith { id -> currentVolumes[id] ?: 0f }

            for (step in 1..steps) {
                if (!isActive) return@launch
                val t = step.toFloat() / steps.toFloat()
                // Smoothstep easing for natural organic loudness curve
                val eased = t * t * (3f - 2f * t)

                AmbientSoundId.entries.forEach { id ->
                    val player = players[id] ?: return@forEach
                    val start = startSnapshot[id] ?: 0f
                    val target = (targetVolumes[id] ?: 0f) * duckMultiplier
                    val next = start + (target - start) * eased
                    if (abs(next - (currentVolumes[id] ?: 0f)) > 0.002f || step == steps) {
                        runCatching { player.setVolume(next, next) }
                        currentVolumes[id] = next
                    }
                }
                delay(24L)
            }

            if (pauseAllAtEnd) {
                pauseAllPlayersImmediate()
                abandonFocus()
            } else if (releaseSilent) {
                AmbientSoundId.entries.forEach { id ->
                    if ((targetVolumes[id] ?: 0f) <= 0.005f) {
                        releaseChannel(id)
                    }
                }
            }
        }
    }

    private fun fadeOutAndPauseAll() {
        if (players.isEmpty()) {
            abandonFocus()
            return
        }
        AmbientSoundId.entries.forEach { targetVolumes[it] = 0f }
        startSmoothRamp(durationMs = 280L, releaseSilent = false, pauseAllAtEnd = true)
    }

    private fun ensurePlayer(id: AmbientSoundId): MediaPlayer? {
        players[id]?.let { return it }
        val resId = rawResFor(id)
        val created = runCatching {
            MediaPlayer.create(appContext, resId)?.apply {
                isLooping = true
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                        .build()
                )
                setVolume(0f, 0f)
            }
        }.getOrNull() ?: return null
        players[id] = created
        currentVolumes[id] = 0f
        return created
    }

    private fun releaseChannel(id: AmbientSoundId) {
        players.remove(id)?.let { player ->
            runCatching {
                if (player.isPlaying) player.pause()
                player.release()
            }
        }
        currentVolumes.remove(id)
    }

    private fun pauseAllPlayersImmediate() {
        players.values.forEach { player ->
            runCatching {
                if (player.isPlaying) player.pause()
            }
        }
    }

    private fun requestFocus(): Boolean {
        if (hasFocus) return true
        val res = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O && focusRequest != null) {
            audioManager.requestAudioFocus(focusRequest)
        } else {
            @Suppress("DEPRECATION")
            audioManager.requestAudioFocus(
                focusChangeListener,
                AudioManager.STREAM_MUSIC,
                AudioManager.AUDIOFOCUS_GAIN
            )
        }
        hasFocus = res == AudioManager.AUDIOFOCUS_REQUEST_GRANTED
        return hasFocus
    }

    private fun abandonFocus() {
        if (!hasFocus) return
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O && focusRequest != null) {
            audioManager.abandonAudioFocusRequest(focusRequest)
        } else {
            @Suppress("DEPRECATION")
            audioManager.abandonAudioFocus(focusChangeListener)
        }
        hasFocus = false
    }

    fun releaseAll() {
        rampJob?.cancel()
        players.values.forEach { player ->
            runCatching {
                if (player.isPlaying) player.stop()
                player.release()
            }
        }
        players.clear()
        currentVolumes.clear()
        targetVolumes.clear()
        abandonFocus()
        scope.cancel()
    }

    private fun rawResFor(id: AmbientSoundId): Int = when (id) {
        AmbientSoundId.LIBRARY_QUIET -> R.raw.amb_library_quiet
        AmbientSoundId.RAIN -> R.raw.amb_rain
        AmbientSoundId.THUNDER -> R.raw.amb_thunder
        AmbientSoundId.FIREPLACE -> R.raw.amb_fireplace
        AmbientSoundId.WIND -> R.raw.amb_wind
        AmbientSoundId.PAGE_TURN -> R.raw.amb_page_turn
        AmbientSoundId.CLOCK_TICK -> R.raw.amb_clock_tick
        AmbientSoundId.INSTRUMENTAL -> R.raw.amb_instrumental
    }
}
