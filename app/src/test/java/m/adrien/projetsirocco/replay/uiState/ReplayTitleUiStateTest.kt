package m.adrien.projetsirocco.replay.uiState

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ReplayTitleUiStateTest {

    private val url = "https://www.duelingbook.com/replay?id=1205463-84631138"
    private val urlWithoutId = "https://www.duelingbook.com/replay"
    private val noUrl: String? = null

    @Test
    fun headerTitle_validUrl_keepsState() {
        assertEquals(ReplayTitleUiState.Loading, headerTitle(url, ReplayTitleUiState.Loading))
        val found = ReplayTitleUiState.Found("A vs B")
        assertEquals(found, headerTitle(url, found))
    }

    @Test
    fun headerTitle_noUrl_isNull() {
        assertNull(headerTitle(null, ReplayTitleUiState.Loading))
        assertNull(headerTitle("", ReplayTitleUiState.Loading))
        assertNull(headerTitle("   ", ReplayTitleUiState.Found("A vs B")))
    }

    @Test
    fun afterExtractionGaveUp_withId_isNotFoundWithId() {
        assertEquals(
            ReplayTitleUiState.NotFound("1205463-84631138"),
            ReplayTitleUiState.Loading.afterExtractionGaveUp(url),
        )
    }

    @Test
    fun afterExtractionGaveUp_withoutId_isNotFoundWithoutId() {
        assertEquals(
            ReplayTitleUiState.NotFound(null),
            ReplayTitleUiState.Loading.afterExtractionGaveUp(urlWithoutId),
        )
        assertEquals(
            ReplayTitleUiState.NotFound(null),
            ReplayTitleUiState.Loading.afterExtractionGaveUp(noUrl),
        )
    }

    @Test
    fun afterExtractionGaveUp_keepsFoundTitle() {
        val found = ReplayTitleUiState.Found("A vs B")
        assertEquals(found, found.afterExtractionGaveUp(url))
    }
}
