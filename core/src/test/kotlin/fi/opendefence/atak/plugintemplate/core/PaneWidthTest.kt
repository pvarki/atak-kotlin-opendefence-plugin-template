package fi.opendefence.atak.plugintemplate.core

import kotlin.test.Test
import kotlin.test.assertEquals

class PaneWidthTest {
    @Test
    fun `reads each stored width`() = PaneWidth.entries.forEach { assertEquals(it, PaneWidth.of(it.name)) }

    @Test
    fun `falls back to half when nothing is stored`() = assertEquals(PaneWidth.HALF, PaneWidth.of(null))

    @Test
    fun `falls back to half for an unknown value`() = assertEquals(PaneWidth.HALF, PaneWidth.of("half"))

    @Test
    fun `half and full keep their ratios`() {
        assertEquals(0.5, PaneWidth.HALF.ratio)
        assertEquals(1.0, PaneWidth.FULL.ratio)
    }
}
