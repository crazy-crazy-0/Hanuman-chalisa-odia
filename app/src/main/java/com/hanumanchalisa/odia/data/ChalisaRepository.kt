package com.hanumanchalisa.odia.data

import android.content.res.AssetManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json

/**
 * Reads the bundled chalisa from assets. There is no network call anywhere in this app:
 * the dataset is shipped inside the APK and parsed once, then cached in memory.
 */
class ChalisaRepository(private val assets: AssetManager) {

    private val json = Json { ignoreUnknownKeys = true }

    @Volatile
    private var cache: ChalisaContent? = null

    suspend fun content(): ChalisaContent = cache ?: withContext(Dispatchers.IO) {
        val raw = assets.open(ASSET_NAME).bufferedReader(Charsets.UTF_8).use { it.readText() }
        json.decodeFromString(ChalisaContent.serializer(), raw).also { cache = it }
    }

    private companion object {
        const val ASSET_NAME = "chalisa_odia.json"
    }
}
