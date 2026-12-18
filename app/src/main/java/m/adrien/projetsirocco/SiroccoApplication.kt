package m.adrien.projetsirocco

import android.app.Application
import m.adrien.projetsirocco.history.data.ReplayHistoryRepository
import m.adrien.projetsirocco.replay.script.Diag

class SiroccoApplication : Application() {

    val replayHistoryRepository: ReplayHistoryRepository by lazy {
        ReplayHistoryRepository.create(this)
    }

    override fun onCreate() {
        super.onCreate()
        Diag.context = this
    }
}
