package app.marlboroadvance.mpvex.ui.utils

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

/**
 * Small plain-text format badges shared by the player (below the title) and
 * the library (file rows). Same values as Media Info, kept small and simple.
 */
object FormatBadges {
  fun containerBadge(fileName: String): String? {
    val ext = fileName.substringAfterLast('.', "").lowercase()
    if (ext.isEmpty()) return null
    return when (ext) {
      "mkv" -> "MKV"
      "mp4", "m4v" -> "MP4"
      "webm" -> "WEBM"
      "mov" -> "MOV"
      "avi" -> "AVI"
      "ts", "m2ts" -> "TS"
      "flv" -> "FLV"
      "wmv" -> "WMV"
      "3gp" -> "3GP"
      "mp3" -> "MP3"
      "flac" -> "FLAC"
      "m4a" -> "M4A"
      "opus" -> "Opus"
      "ogg" -> "OGG"
      "wav" -> "WAV"
      "aac" -> "AAC"
      else -> ext.uppercase()
    }
  }

  fun videoCodecBadge(codec: String?): String? {
    if (codec.isNullOrBlank()) return null
    return when (codec.lowercase()) {
      "h264", "avc" -> "H.264"
      "hevc", "h265" -> "H.265"
      "av1" -> "AV1"
      "vp9" -> "VP9"
      "vp8" -> "VP8"
      "mpeg4" -> "MPEG-4"
      "mpeg2video", "mpeg2" -> "MPEG-2"
      "vc1" -> "VC-1"
      else -> codec.uppercase()
    }
  }

  fun audioCodecBadge(codec: String?): String? {
    if (codec.isNullOrBlank()) return null
    return codec.uppercase()
  }

  /** Badges for the currently playing file, from mpv properties + file name. */
  fun forPlayingFile(
    fileName: String,
    height: Int,
    videoCodec: String?,
    fps: Double?,
    audioCodec: String?,
    gamma: String?,
  ): List<String> {
    val badges = mutableListOf<String>()
    containerBadge(fileName)?.let { badges.add(it) }
    if (height > 0) badges.add("${height}p")
    videoCodecBadge(videoCodec)?.let { badges.add(it) }
    val gammaLower = gamma?.lowercase().orEmpty()
    when {
      gammaLower.contains("hlg") -> badges.add("HLG")
      gammaLower.contains("pq") -> badges.add("HDR10")
    }
    if (fps != null && fps > 0) badges.add("${fps.toInt()} fps")
    audioCodecBadge(audioCodec)?.let { badges.add(it) }
    return badges.distinct().take(6)
  }

  /** Badges for a library row, from the cached video metadata + file path. */
  fun forLibraryFile(
    path: String,
    height: Int,
    fps: Float,
  ): List<String> {
    val badges = mutableListOf<String>()
    containerBadge(path)?.let { badges.add(it) }
    if (height > 0) badges.add("${height}p")
    if (fps > 0) badges.add("${fps.toInt()} fps")
    return badges.distinct().take(3)
  }
}

@Composable
fun FormatBadgeRow(
  badges: List<String>,
  modifier: Modifier = Modifier,
) {
  if (badges.isEmpty()) return
  Row(
    modifier = modifier.horizontalScroll(rememberScrollState()),
    horizontalArrangement = Arrangement.spacedBy(6.dp),
  ) {
    badges.forEach { badge ->
      Surface(
        shape = RoundedCornerShape(50),
        color = MaterialTheme.colorScheme.secondaryContainer,
      ) {
        Text(
          text = badge,
          style = MaterialTheme.typography.labelSmall,
          color = MaterialTheme.colorScheme.onSecondaryContainer,
          modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
        )
      }
    }
  }
}
