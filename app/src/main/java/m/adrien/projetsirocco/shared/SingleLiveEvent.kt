package m.adrien.projetsirocco.shared

class SingleLiveEvent<T>(private val value: T) {
    var consumed: Boolean = false
        private set

    fun getValue(): T? = if (consumed) {
        null
    } else {
        consumed = true
        value
    }
}
