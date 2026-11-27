package m.adrien.projetsirocco.history.viewmodel

import m.adrien.projetsirocco.history.converter.withVanishing
import m.adrien.projetsirocco.history.uiState.ReplayHistoryItemUiItem
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ReplayHistoryFilterTest {

    private fun item(id: String, name: String?, watchedAt: Long = 0) = ReplayHistoryItemUiItem(
        id = id,
        name = name,
        url = "https://www.duelingbook.com/replay?id=$id",
        watchedAt = watchedAt,
        isFavorite = false,
    )

    private val yugi = item("1205463-84631138", "Yugi vs Kaiba")
    private val joey = item("1205463-84631101", "Joey vs Mai")
    private val untitled = item("1205463-84554115", null)
    private val items = listOf(yugi, joey, untitled)

    @Test
    fun blankQuery_keepsEverything() {
        assertEquals(items, items.filteredBy(""))
        assertEquals(items, items.filteredBy("   "))
    }

    @Test
    fun matchesName_ignoringCase() {
        assertEquals(listOf(yugi), items.filteredBy(" kAIBA "))
    }

    @Test
    fun matchesId() {
        assertEquals(listOf(joey), items.filteredBy("84631101"))
    }

    @Test
    fun untitledReplay_isFoundByIdOnly() {
        assertEquals(listOf(untitled), items.filteredBy("84554115"))
        assertTrue(listOf(untitled).filteredBy("vs").isEmpty())
    }

    @Test
    fun withVanishing_putsGhostBackAtItsPlace() {
        val newest = item("3", "C", watchedAt = 3)
        val middle = item("2", "B", watchedAt = 2)
        val oldest = item("1", "A", watchedAt = 1)
        val ghost = middle.copy(isVanishing = true)

        val result = listOf(newest, oldest).withVanishing(listOf(ghost))

        assertEquals(listOf(newest, ghost, oldest), result)
    }

    @Test
    fun withVanishing_replacesItemStillInTheList_withoutDuplicate() {
        val newest = item("2", "B", watchedAt = 2)
        val oldest = item("1", "A", watchedAt = 1)
        val ghost = oldest.copy(isVanishing = true)

        val result = listOf(newest, oldest).withVanishing(listOf(ghost))

        assertEquals(listOf(newest, ghost), result)
    }
}
