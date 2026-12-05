package m.adrien.projetsirocco.history.component

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Calendar

class IsSameYearTest {

    private fun millis(year: Int, month: Int, day: Int): Long =
        Calendar.getInstance().apply { clear(); set(year, month, day, 12, 0) }.timeInMillis

    @Test
    fun sameYear_isTrue() {
        assertTrue(isSameYear(millis(2026, Calendar.JANUARY, 1), millis(2026, Calendar.DECEMBER, 31)))
    }

    @Test
    fun previousYear_isFalse() {
        assertFalse(isSameYear(millis(2025, Calendar.DECEMBER, 31), millis(2026, Calendar.JANUARY, 1)))
    }
}
