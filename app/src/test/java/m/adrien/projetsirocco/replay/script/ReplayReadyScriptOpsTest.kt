package m.adrien.projetsirocco.replay.script

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ReplayReadyScriptOpsTest {
    @Test
    fun parseResult_booleans() {
        assertEquals(true, ReplayReadyScript.parseResult("true"))
        assertEquals(false, ReplayReadyScript.parseResult("false"))
    }

    @Test
    fun parseResult_noReplayArray_isNull() {
        assertNull(ReplayReadyScript.parseResult("null"))
        assertNull(ReplayReadyScript.parseResult(null))
    }

    @Test
    fun parseResult_malformed_isNull() {
        assertNull(ReplayReadyScript.parseResult("\"true\""))
        assertNull(ReplayReadyScript.parseResult("not json"))
    }
}
