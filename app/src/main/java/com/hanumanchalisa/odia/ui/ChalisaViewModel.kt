package com.hanumanchalisa.odia.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.hanumanchalisa.odia.data.ChalisaAudio
import com.hanumanchalisa.odia.data.ChalisaContent
import com.hanumanchalisa.odia.data.ChalisaPlayer
import com.hanumanchalisa.odia.data.ChalisaPrefs
import com.hanumanchalisa.odia.data.ChalisaRepository
import com.hanumanchalisa.odia.data.ChalisaVerse
import com.hanumanchalisa.odia.data.PlaybackState
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/** One row of the reading list: either a section heading or a verse. */
sealed interface ReaderRow {
    data class Header(val title: String) : ReaderRow
    data class VerseRow(val verse: ChalisaVerse) : ReaderRow
}

/**
 * Everything the reading list needs. Deliberately does NOT carry the playback
 * position: that changes ~16 times a second and would recompose all 43 verses
 * each tick. Position lives in [ChalisaViewModel.positionMs], which only the
 * player bar collects.
 */
data class ChalisaUiState(
    val loading: Boolean = true,
    val error: String? = null,
    val content: ChalisaContent? = null,
    val rows: List<ReaderRow> = emptyList(),
    val fontScale: Float = ChalisaPrefs.DEFAULT_FONT_SCALE,
    val showMeaning: Boolean = true,
    val jaapCount: Int = 0,
    val isPlaying: Boolean = false,
    val durationMs: Long = 0L,
    /** The recording is present in the APK (not the same as "prepared"). */
    val audioAvailable: Boolean = false,
    val currentVerseId: Int? = null,
    val currentLineIndex: Int = 0,
) {
    val hasAudio: Boolean get() = content?.audio != null && audioAvailable
}

@OptIn(ExperimentalCoroutinesApi::class)
class ChalisaViewModel(
    private val repository: ChalisaRepository,
    private val prefs: ChalisaPrefs,
    private val playerFactory: (ChalisaAudio) -> ChalisaPlayer,
) : ViewModel() {

    private data class PrefsSnapshot(
        val fontScale: Float,
        val showMeaning: Boolean,
        val jaapCount: Int,
    )

    private val loading = MutableStateFlow(true)
    private val error = MutableStateFlow<String?>(null)
    private val content = MutableStateFlow<ChalisaContent?>(null)
    private val player = MutableStateFlow<ChalisaPlayer?>(null)

    private val playback: StateFlow<PlaybackState> = player
        .flatMapLatest { it?.state ?: flowOf(PlaybackState()) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), PlaybackState())

    /** High-frequency value, collected only by the player bar. */
    val positionMs: StateFlow<Long> = playback
        .map { it.positionMs }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), 0L)

    private val prefsSnapshot = combine(
        prefs.fontScale,
        prefs.showMeaning,
        prefs.jaapCount,
    ) { fontScale, showMeaning, jaapCount ->
        PrefsSnapshot(fontScale, showMeaning, jaapCount)
    }

    val state: StateFlow<ChalisaUiState> = combine(
        content,
        loading,
        error,
        prefsSnapshot,
        playback,
    ) { loaded, isLoading, loadError, snapshot, play ->
        val verses = loaded?.verses.orEmpty()
        // A small lead: the LRC marks where a line begins, while the sound
        // reaches the speaker a moment later. Highlighting slightly early feels
        // in time; highlighting late always feels wrong.
        val activeIndex = if (play.ready) {
            indexAt(verses, play.positionMs + SYNC_LEAD_MS)
        } else {
            -1
        }
        val activeVerse = verses.getOrNull(activeIndex)
        ChalisaUiState(
            loading = isLoading,
            error = loadError,
            content = loaded,
            rows = loaded?.let { buildRows(it.verses) }.orEmpty(),
            fontScale = snapshot.fontScale,
            showMeaning = snapshot.showMeaning,
            jaapCount = snapshot.jaapCount,
            isPlaying = play.isPlaying,
            durationMs = play.durationMs,
            audioAvailable = play.available,
            currentVerseId = activeVerse?.id,
            currentLineIndex = activeVerse?.let { lineAt(it, play.positionMs + SYNC_LEAD_MS) } ?: 0,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = ChalisaUiState(),
    )

    init {
        load()
    }

    fun load() {
        viewModelScope.launch {
            loading.value = true
            error.value = null
            runCatching { repository.content() }
                .onSuccess { loaded ->
                    content.value = loaded
                    val audio = loaded.audio
                    if (audio != null && player.value == null) {
                        player.value = playerFactory(audio)
                    }
                }
                .onFailure { error.value = it.message ?: it::class.java.simpleName }
            loading.value = false
        }
    }

    fun togglePlayback() {
        player.value?.toggle()
    }

    fun play() {
        player.value?.play()
    }

    fun seekTo(positionMs: Long) {
        player.value?.seekTo(positionMs)
    }

    /** Tapping a verse plays the recording from that verse. */
    fun playVerse(verse: ChalisaVerse) {
        player.value?.playFrom(verse.startMs)
    }

    fun biggerText() = viewModelScope.launch {
        prefs.setFontScale(state.value.fontScale + ChalisaPrefs.FONT_STEP)
    }

    fun smallerText() = viewModelScope.launch {
        prefs.setFontScale(state.value.fontScale - ChalisaPrefs.FONT_STEP)
    }

    fun toggleMeaning() = viewModelScope.launch {
        prefs.setShowMeaning(!state.value.showMeaning)
    }

    fun completeParayan() = viewModelScope.launch {
        prefs.incrementJaap()
    }

    fun resetCounter() = viewModelScope.launch {
        prefs.resetJaap()
    }

    override fun onCleared() {
        player.value?.release()
        super.onCleared()
    }

    private fun indexAt(verses: List<ChalisaVerse>, positionMs: Long): Int {
        var index = 0
        for (i in verses.indices) {
            if (positionMs >= verses[i].startMs) index = i else break
        }
        return index
    }

    private fun lineAt(verse: ChalisaVerse, positionMs: Long): Int =
        if (verse.lineStartsMs.size > 1 && positionMs >= verse.lineStartsMs[1]) 1 else 0

    private fun buildRows(verses: List<ChalisaVerse>): List<ReaderRow> {
        val rows = ArrayList<ReaderRow>(verses.size + 3)
        var currentGroup: String? = null
        for (verse in verses) {
            val group = if (verse.meter == "Chaupai") GROUP_CHAUPAI else GROUP_DOHA
            if (group != currentGroup) {
                rows += ReaderRow.Header(
                    if (group == GROUP_CHAUPAI) OdiaStrings.SectionChaupai else OdiaStrings.SectionDoha
                )
                currentGroup = group
            }
            rows += ReaderRow.VerseRow(verse)
        }
        return rows
    }

    companion object {
        /**
         * How far ahead of the timestamp the highlight runs. Covers decoder and
         * speaker latency, and the gap between the LRC mark and the voice.
         */
        private const val SYNC_LEAD_MS = 140L

        private const val GROUP_DOHA = "doha"
        private const val GROUP_CHAUPAI = "chaupai"

        fun factory(
            repository: ChalisaRepository,
            prefs: ChalisaPrefs,
            playerFactory: (ChalisaAudio) -> ChalisaPlayer,
        ): ViewModelProvider.Factory = viewModelFactory {
            initializer { ChalisaViewModel(repository, prefs, playerFactory) }
        }
    }
}
