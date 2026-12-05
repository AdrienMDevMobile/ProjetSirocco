package m.adrien.projetsirocco.replay.script

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ViewPanelScriptOpsTest {
    @Test
    fun parseResult_hiddenPanel_isNull() {
        assertNull(ViewPanelScript.parseResult("null"))
        assertNull(ViewPanelScript.parseResult(null))
    }

    // An open panel without a title must stay distinct from a hidden one: it still gets a close button.
    @Test
    fun parseResult_openPanelWithoutTitle_isEmpty() {
        assertEquals("", ViewPanelScript.parseResult("\"\""))
    }

    @Test
    fun parseResult_title_isTrimmed() {
        assertEquals("Graveyard", ViewPanelScript.parseResult("\" Graveyard \""))
    }

    @Test
    fun parseResult_malformed_isNull() {
        assertNull(ViewPanelScript.parseResult("not json"))
    }
}
