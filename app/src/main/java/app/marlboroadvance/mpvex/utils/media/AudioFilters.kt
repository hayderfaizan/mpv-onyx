package app.marlboroadvance.mpvex.utils.media

import app.marlboroadvance.mpvex.preferences.AudioChannels
import app.marlboroadvance.mpvex.preferences.AudioPreferences

/**
 * 10-band equalizer built on mpv's `af` filter chain (FFmpeg `equalizer`
 * filters), plus the other `af` users (volume normalization, reverse stereo)
 * so the chain is built in exactly one place.
 *
 * Bands (Hz): 31, 62, 125, 250, 500, 1k, 2k, 4k, 8k, 16k. Gains in dB, -12..+12.
 */
object AudioFilters {
  val frequencies = listOf(31, 62, 125, 250, 500, 1000, 2000, 4000, 8000, 16000)

  val presets: Map<String, List<Int>> = mapOf(
    "flat" to List(10) { 0 },
    "rock" to listOf(5, 4, 3, 1, 0, -1, 0, 2, 4, 5),
    "pop" to listOf(-1, 2, 4, 4, 2, 0, -1, -1, 2, 3),
    "jazz" to listOf(3, 2, 1, 2, 0, 0, 2, 3, 4, 4),
    "classical" to listOf(4, 3, 2, 1, 0, 0, 1, 2, 3, 4),
    "bass" to listOf(7, 6, 5, 3, 1, 0, 0, 0, 0, 0),
    "treble" to listOf(0, 0, 0, 0, 0, 1, 3, 4, 5, 6),
    "vocal" to listOf(-2, -1, 0, 2, 4, 4, 3, 1, 0, -1),
  )

  fun gainsForPreset(preset: String): List<Int> =
    presets[preset.lowercase()] ?: List(10) { 0 }

  fun presetForGains(gains: List<Int>): String =
    presets.entries.firstOrNull { it.value == gains }?.key ?: "custom"

  fun parseGains(value: String): List<Int> {
    val parsed = value.split(',').mapNotNull { it.trim().toIntOrNull()?.coerceIn(-12, 12) }
    return List(10) { index -> parsed.getOrElse(index) { 0 } }
  }

  fun gainsToString(gains: List<Int>): String =
    gains.take(10).joinToString(",") { it.coerceIn(-12, 12).toString() }

  fun equalizerChain(gains: List<Int>): String =
    // Bands at 0 dB do nothing but still cost CPU, so they are left out.
    // On the Flat preset this makes the chain empty: no filters at all.
    frequencies.zip(gains)
      .filter { (_, gain) -> gain != 0 }
      .joinToString(",") { (freq, gain) ->
        "equalizer=f=$freq:width_type=o:width=2:g=$gain"
      }

  /** Full `af` chain for the current audio preferences. Empty when nothing is on. */
  fun buildAfChain(audioPreferences: AudioPreferences): String {
    val parts = mutableListOf<String>()
    if (audioPreferences.equalizerEnabled.get()) {
      val gains = parseGains(audioPreferences.equalizerGains.get())
      val chain = equalizerChain(gains)
      if (chain.isNotEmpty()) parts.add(chain)
    }
    if (audioPreferences.volumeNormalization.get()) {
      parts.add("dynaudnorm")
    }
    if (audioPreferences.audioChannels.get() == AudioChannels.ReverseStereo) {
      parts.add("pan=[stereo|c0=c1|c1=c0]")
    }
    return parts.joinToString(",")
  }
}
