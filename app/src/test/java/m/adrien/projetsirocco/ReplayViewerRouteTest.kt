package m.adrien.projetsirocco

import org.junit.Assert.assertEquals
import org.junit.Test

class ReplayViewerRouteTest {

    // ReplayViewerViewModel reads SavedStateHandle["replayId"]: renaming the property alone would
    // open every replay on the "no URL" screen.
    @Test
    fun replayViewerRoute_keepsTheKeyTheViewModelReads() {
        assertEquals(
            "replayId",
            MainActivity.Companion.ReplayViewer.serializer().descriptor.getElementName(0),
        )
    }
}
