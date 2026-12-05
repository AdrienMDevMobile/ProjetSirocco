package m.adrien.projetsirocco.shared

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SingleLiveEventTest {

    // A command read again on recomposition would click, reload or navigate a second time.
    @Test
    fun value_isReturnedOnlyOnce() {
        val event = SingleLiveEvent("next_btn")

        assertEquals("next_btn", event.getValue())
        assertNull(event.getValue())
        assertTrue(event.consumed)
    }
}
