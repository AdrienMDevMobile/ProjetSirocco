package m.adrien.projetsirocco

import android.app.Application
import m.adrien.projetsirocco.history.data.ReplayHistoryRepository

class SiroccoApplication : Application() {

    val replayHistoryRepository: ReplayHistoryRepository by lazy {
        ReplayHistoryRepository.create(this)
    }
}
