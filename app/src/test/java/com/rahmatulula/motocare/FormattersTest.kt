package com.rahmatulula.motocare

import com.rahmatulula.motocare.util.Formatters
import org.junit.Assert.assertEquals
import org.junit.Test

class FormattersTest {
    @Test fun `format rupiah memakai titik pemisah ribuan`() =
        assertEquals("Rp 1.250.000", Formatters.rupiah(1_250_000))

    @Test fun `format km`() = assertEquals("12.500 km", Formatters.km(12_500))

    @Test fun `tambah bulan`() {
        val jan31 = 1_767_139_200_000L // 31 Des 2025 00:00 UTC
        val plus1 = Formatters.addMonths(jan31, 1)
        assertEquals("31 Jan 2026", Formatters.date(plus1))
    }

    @Test fun `hari ini selisih nol hari`() = assertEquals(0L, Formatters.daysUntil(Formatters.todayUtc()))
}
