package com.music.bitchord.wear

import android.content.Context
import androidx.media3.common.Player
import androidx.media3.datasource.DataSource
import androidx.media3.exoplayer.ExoPlayer
import com.music.bitchord.playback.cast.NoSpeaker
import com.music.bitchord.playback.cast.RemoteSpeaker
import com.music.bitchord.widget.MediaWidgetSnapshot
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Android-phone-only no-op watch bridge.
 *
 * MOONWAVE ships no Wear OS app, builds no watch target and exposes no watch
 * output. The small API remains so the playback service and player host keep
 * their existing call sites without pulling in Wearable Play services.
 */
object WearBridge {

    internal class QueueRow(
        val index: Int,
        val title: String,
        val artist: String,
        val artworkUrl: String?,
    )

    private const val QUEUE_AHEAD = 40

    internal val queueAhead get() = QUEUE_AHEAD

    private val watchSessionFlow = MutableStateFlow(false)
    val watchSession: StateFlow<Boolean> = watchSessionFlow.asStateFlow()

    private val watchOutputFlow = MutableStateFlow(WatchOutputState())
    val watchOutput: StateFlow<WatchOutputState> = watchOutputFlow.asStateFlow()

    internal var speaker: RemoteSpeaker? = null
        private set

    internal fun publish(context: Context, snapshot: MediaWidgetSnapshot, player: Player, playing: Boolean?) = Unit

    fun republish(context: Context, player: Player) = Unit

    fun sync(context: Context) = Unit

    fun adjustVolume(context: Context, steps: Int) = Unit

    internal fun publishQueue(
        context: Context,
        rows: List<QueueRow>,
        currentIndex: Int,
        currentMediaId: String?,
    ) = Unit

    fun onWatchSeen(context: Context) = Unit

    fun attachStreams(factory: DataSource.Factory?) = Unit

    fun refreshWatchOutput(context: Context) = Unit

    fun selectWatchOutput() = Unit

    fun leaveWatchOutput() = Unit

    fun setWatchVolume(fraction: Float) = Unit

    fun createSpeaker(
        context: Context,
        scope: CoroutineScope,
        localPlayer: () -> ExoPlayer?,
        onChanged: () -> Unit,
    ): RemoteSpeaker = NoSpeaker.also { speaker = it }

    fun releaseSpeaker() {
        speaker = null
    }

    internal fun setWatchSession(active: Boolean) {
        watchSessionFlow.value = active
    }

    internal fun sendToWatch(
        context: Context,
        path: String,
        payload: ByteArray,
        result: (Boolean) -> Unit,
    ) = result(false)
}
