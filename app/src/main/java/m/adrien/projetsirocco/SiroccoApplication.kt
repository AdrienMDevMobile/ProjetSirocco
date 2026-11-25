package m.adrien.projetsirocco

import android.app.Application
import m.adrien.projetsirocco.history.data.ReplayHistoryRepository

// Holds the app-wide singletons (no DI framework). ViewModels reach them through their factory.
class SiroccoApplication : Application() {

    val replayHistoryRepository: ReplayHistoryRepository by lazy {
        ReplayHistoryRepository.create(this)
    }
}
