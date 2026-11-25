package m.adrien.projetsirocco.navigation

object DBUrls {
    val dbReplayUrl = "www.duelingbook.com/replay"
    fun String.hasDBReplayUrl(): Boolean = (this.startsWith("http://$dbReplayUrl")
            || this.startsWith("https://$dbReplayUrl")
            || this.startsWith(dbReplayUrl)
            )
}