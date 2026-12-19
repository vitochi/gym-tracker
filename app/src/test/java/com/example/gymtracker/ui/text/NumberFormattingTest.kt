package com.example.gymtracker.ui.text

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class NumberFormattingTest {

    @Test
    fun `formatea decimales con coma y sin ceros sobrantes`() {
        assertEquals("22,5", formatDecimal(22.5))
        assertEquals("22", formatDecimal(22.0))
        assertEquals("0,25", formatDecimal(0.25))
        assertEquals("100,75", formatDecimal(100.75))
        assertEquals("0", formatDecimal(0.0))
    }

    @Test
    fun `lee coma y punto como separador decimal`() {
        assertEquals(22.5, parseDecimal("22,5")!!, 0.0001)
        assertEquals(22.5, parseDecimal("22.5")!!, 0.0001)
        assertEquals(22.5, parseDecimal(" 22,5 ")!!, 0.0001)
        assertEquals(0.0, parseDecimal("0")!!, 0.0001)
        assertNull(parseDecimal(""))
        assertNull(parseDecimal("dos"))
    }

    @Test
    fun `muestra el signo solo cuando aporta informacion`() {
        assertEquals("+2,5", formatSignedDecimal(2.5))
        assertEquals("-2,5", formatSignedDecimal(-2.5))
        assertEquals("0", formatSignedDecimal(0.0))
        assertEquals("0", formatSignedDecimal(0.001))
        assertEquals("+3", formatSignedInt(3))
        assertEquals("-3", formatSignedInt(-3))
        assertEquals("0", formatSignedInt(0))
    }

    @Test
    fun `formatea duraciones de descanso`() {
        assertEquals("00:00", formatDuration(0))
        assertEquals("00:45", formatDuration(45))
        assertEquals("01:30", formatDuration(90))
        assertEquals("1:01:01", formatDuration(3661))
    }
}
