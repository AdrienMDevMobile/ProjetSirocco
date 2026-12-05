package m.adrien.projetsirocco.navigation

object DBUrls {
    const val DB_REPLAY_URL = "www.duelingbook.com/replay"
    fun String.hasDBReplayUrl(): Boolean = (this.startsWith("http://$DB_REPLAY_URL")
            || this.startsWith("https://$DB_REPLAY_URL")
            || this.startsWith(DB_REPLAY_URL)
            )
}