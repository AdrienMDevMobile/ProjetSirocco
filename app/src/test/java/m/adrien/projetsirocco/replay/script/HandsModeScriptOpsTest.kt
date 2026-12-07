package m.adrien.projetsirocco.replay.script

import m.adrien.projetsirocco.replay.data.ReplayAction
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class HandsModeScriptOpsTest {
    @Test
    fun parseResult_eachRadioId_mapsToItsAction() {
        assertEquals(ReplayAction.HideHand, HandsModeScript.parseResult("\"show_rb\""))
        assertEquals(ReplayAction.ShowHand, HandsModeScript.parseResult("\"show1_rb\""))
        assertEquals(ReplayAction.ShowBoth, HandsModeScript.parseResult("\"show2_rb\""))
    }

    @Test
    fun parseResult_noCheckedRadio_isNull() {
        assertNull(HandsModeScript.parseResult("null"))
        assertNull(HandsModeScript.parseResult(null))
    }

    @Test
    fun parseResult_otherId_isNull() {
        assertNull(HandsModeScript.parseResult("\"next_btn\""))
    }

    @Test
    fun parseResult_malformed_isNull() {
        assertNull(HandsModeScript.parseResult("not json"))
    }
}
