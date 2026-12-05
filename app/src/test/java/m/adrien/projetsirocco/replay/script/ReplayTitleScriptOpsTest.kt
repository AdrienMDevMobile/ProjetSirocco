package m.adrien.projetsirocco.replay.script

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ReplayTitleScriptOpsTest {
    @Test
    fun parseResult_decodesEvaluateJavascriptOutput() {
        assertEquals("Yugi vs Kaiba", ReplayTitleScript.parseResult("\"Yugi vs Kaiba\""))
        assertEquals("A \"B\" vs C", ReplayTitleScript.parseResult("\"A \\\"B\\\" vs C\""))
        assertNull(ReplayTitleScript.parseResult("\"\""))
        assertNull(ReplayTitleScript.parseResult("null"))
        assertNull(ReplayTitleScript.parseResult(null))
        assertNull(ReplayTitleScript.parseResult("not json"))
        assertNull(ReplayTitleScript.parseResult("\"username vs username\""))
        assertNull(ReplayTitleScript.parseResult("\"Yugi vs Username\""))
    }
}