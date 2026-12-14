package com.hanumanchalisa.odia.data

import kotlinx.serialization.Serializable

/** One verse of the chalisa, fully in Odia, with its place in the recording. */
@Serializable
data class ChalisaVerse(
    val id: Int,
    /** Position as published by the source API, e.g. "Chaupai-7", "Doha-Conclusion". */
    val position: String,
    /** "Doha" or "Chaupai". */
    val meter: String,
    /** Ready-to-show Odia label, e.g. "ଚୌପାଈ ୭". */
    val label: String,
    /** Verse text in Odia script. */
    val text: String,
    /** Odia meaning (ଅର୍ଥ). */
    val meaning: String,
    /** Where this verse starts in the recording, in milliseconds. */
    val startMs: Long = 0L,
    /** Start of each sung line inside this verse, in milliseconds. */
    val lineStartsMs: List<Long> = emptyList(),
) {
    /**
     * The verse split into its two sung lines. Odia chalisa verses print the two
     * lines separated by a single danda (।), so that is the split point.
     */
    val lines: List<String>
        get() {
            val cut = text.indexOf('।')
            if (cut <= 0) return listOf(text)
            return listOf(
                text.substring(0, cut).trim(),
                text.substring(cut + 1).trim(),
            )
        }
}

@Serializable
data class ChalisaAudio(
    val assetPath: String,
    val title: String,
    val artist: String,
    val durationMs: Long,
    val sourceUrl: String,
    val rights: String,
)

@Serializable
data class ChalisaContent(
    val title: String,
    val author: String,
    val language: String,
    val note: String,
    val sourceApi: String,
    val verses: List<ChalisaVerse>,
    val jayghosh: List<String>,
    val audio: ChalisaAudio? = null,
)
