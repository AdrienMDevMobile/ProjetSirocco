package m.adrien.projetsirocco.replay.script

import m.adrien.projetsirocco.replay.data.ReplayAction
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class PageSnapshotScriptOpsTest {

    private fun parse(raw: String?) = PageSnapshotScript.parseResult(raw)

    @Test
    fun parseResult_fullSnapshot() {
        val snapshot = parse(
            """{"ready":true,"title":"Yugi vs Kaiba","handsModeId":"show1_rb"}"""
        )

        assertEquals(
            PageSnapshot(
                isReady = true,
                title = "Yugi vs Kaiba",
                handsMode = ReplayAction.ShowHand,
            ),
            snapshot,
        )
    }

    // A field that threw in the page is left out of the JSON.
    @Test
    fun parseResult_missingFields_areUnknown() {
        assertEquals(PageSnapshot(), parse("{}"))
    }

    @Test
    fun parseResult_unreadable_isEmptySnapshot() {
        assertEquals(PageSnapshot(), parse(null))
        assertEquals(PageSnapshot(), parse("null"))
        assertEquals(PageSnapshot(), parse("not json"))
        assertEquals(PageSnapshot(), parse("""{"ready":"yes"}"""))
    }

    @Test
    fun parseResult_unknownKey_isIgnored() {
        assertEquals(PageSnapshot(isReady = false), parse("""{"ready":false,"other":1}"""))
    }

    @Test
    fun parseResult_noReplayArray_isUnknownReady() {
        assertNull(parse("""{"ready":null}""").isReady)
    }

    @Test
    fun parseResult_title() {
        assertEquals("A \"B\" vs C", parse("""{"title":" A \"B\" vs C "}""").title)
        assertNull(parse("""{"title":""}""").title)
        assertNull(parse("""{"title":"username vs username"}""").title)
        assertNull(parse("""{"title":"Yugi vs Username"}""").title)
    }

    @Test
    fun parseResult_eachHandsRadio_mapsToItsAction() {
        assertEquals(ReplayAction.HideHand, parse("""{"handsModeId":"show_rb"}""").handsMode)
        assertEquals(ReplayAction.ShowHand, parse("""{"handsModeId":"show1_rb"}""").handsMode)
        assertEquals(ReplayAction.ShowBoth, parse("""{"handsModeId":"show2_rb"}""").handsMode)
        assertNull(parse("""{"handsModeId":"next_btn"}""").handsMode)
        assertNull(parse("""{"handsModeId":null}""").handsMode)
    }

    @Test
    fun parseResult_viewPanelKey_isIgnored() {
        assertEquals(PageSnapshot(), parse("""{"viewPanelTitle":"Graveyard"}"""))
    }
}
