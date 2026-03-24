package paige.navic.shared

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.IO
import paige.navic.data.models.settings.Settings
import paige.navic.data.session.SessionManager
import kotlin.time.Clock

class ScrobbleManager(
	private val scope: CoroutineScope
) {
	fun scrobbleSubmission(trackId: String?) {
		if (!Settings.shared.enableScrobbling) return
		scope.launch(Dispatchers.IO) {
			try {
				trackId?.let {
					SessionManager.api.scrobble(
						it,
						submission = true
					)
				}
			} catch (_: Exception) {
			}
		}
	}

	fun scrobbleNowPlaying(trackId: String?) {
		if (!Settings.shared.enableScrobbling) return
		scope.launch(Dispatchers.IO) {
			try {
				trackId?.let {
					SessionManager.api.scrobble(
						it,
						submission = false
					)
				}
			} catch (_: Exception) {
			}
		}
	}
}