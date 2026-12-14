package com.hanumanchalisa.odia

import android.app.Application
import com.hanumanchalisa.odia.data.ChalisaPrefs
import com.hanumanchalisa.odia.data.ChalisaRepository

/**
 * Manual dependency container. The app is a single-activity, fully offline reader,
 * so a full DI framework would add build weight without earning it.
 */
class OdiaChalisaApp : Application() {

    val chalisaRepository: ChalisaRepository by lazy { ChalisaRepository(assets) }

    val chalisaPrefs: ChalisaPrefs by lazy { ChalisaPrefs(this) }
}
