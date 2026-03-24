package paige.navic.shared

import android.os.Looper
import androidx.annotation.OptIn
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.PlayerMessage
import kotlinx.coroutines.CoroutineScope
import paige.navic.data.models.settings.Settings

@OptIn(UnstableApi::class)
class AndroidScrobbleManager(
	private val player: ExoPlayer,
	scope: CoroutineScope
) : Player.Listener {
	private val scrobbleManager = ScrobbleManager(scope)
	private var previousMessage: PlayerMessage? = null

	init {
		player.addListener(this)
	}

	override fun onMediaItemTransition(mediaItem: MediaItem?, reason: Int) {
		if (mediaItem == null) return

		scrobbleManager.scrobbleNowPlaying(mediaItem.mediaId)

		val minDurationMs = maxOf(
			player.duration * Settings.shared.scrobblePercentage,
			Settings.shared.minDurationToScrobble * 1000f,
		).toLong()

		previousMessage?.cancel()
		previousMessage = player
			.createMessage { _, _ -> scrobbleManager.scrobbleSubmission(mediaItem.mediaId) }
			.setPosition(minDurationMs)
			.setDeleteAfterDelivery(true)
			.send()
	}

	fun release() {
		player.removeListener(this)
		previousMessage?.cancel()
	}
}