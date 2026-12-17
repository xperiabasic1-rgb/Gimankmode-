package com.gimankmode

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class GpuTelemetrySamplerTest {
    @Test
    fun convertsHertzToMegahertz() {
        assertEquals(800L, GpuTelemetrySampler().frequencyToMhz("800000000"))
    }

    @Test
    fun convertsKilohertzToMegahertz() {
        assertEquals(800L, GpuTelemetrySampler().frequencyToMhz("800000"))
    }

    @Test
    fun preservesMegahertzValues() {
        assertEquals(800L, GpuTelemetrySampler().frequencyToMhz("800"))
    }

    @Test
    fun rejectsInvalidOrNonPositiveValues() {
        assertNull(GpuTelemetrySampler().frequencyToMhz("not-a-frequency"))
        assertNull(GpuTelemetrySampler().frequencyToMhz("0"))
        assertNull(GpuTelemetrySampler().frequencyToMhz("-1"))
    }
}
