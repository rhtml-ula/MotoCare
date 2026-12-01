package com.rahmatulula.motocare

import com.rahmatulula.motocare.data.local.Reminder
import com.rahmatulula.motocare.data.local.ReminderItem
import com.rahmatulula.motocare.util.Formatters
import com.rahmatulula.motocare.util.ReminderLogic
import com.rahmatulula.motocare.util.ReminderStatus
import org.junit.Assert.assertEquals
import org.junit.Test

class ReminderLogicTest {
    private fun item(date: Long? = null, km: Int? = null, odo: Int = 10_000, active: Boolean = true) =
        ReminderItem(
            Reminder(userId = "u", motorId = 1, jenis = "Ganti oli mesin",
                jatuhTempoTanggal = date, jatuhTempoKm = km, aktif = active),
            motorNama = "Vario", motorOdometer = odo
        )

    private val day = Formatters.DAY_MS
    private val today get() = Formatters.todayUtc()

    @Test fun `tanggal lewat berarti terlambat`() =
        assertEquals(ReminderStatus.OVERDUE, ReminderLogic.status(item(date = today - day)))

    @Test fun `tanggal 3 hari lagi berarti segera`() =
        assertEquals(ReminderStatus.SOON, ReminderLogic.status(item(date = today + 3 * day)))

    @Test fun `tanggal 60 hari lagi berarti aman`() =
        assertEquals(ReminderStatus.OK, ReminderLogic.status(item(date = today + 60 * day)))

    @Test fun `odometer mencapai batas berarti terlambat`() =
        assertEquals(ReminderStatus.OVERDUE, ReminderLogic.status(item(km = 10_000, odo = 10_050)))

    @Test fun `sisa 100 km berarti segera`() =
        assertEquals(ReminderStatus.SOON, ReminderLogic.status(item(km = 10_100)))

    @Test fun `pengingat nonaktif`() =
        assertEquals(ReminderStatus.INACTIVE, ReminderLogic.status(item(date = today - day, active = false)))

    @Test fun `urutan: yang paling mendesak lebih kecil`() {
        val a = item(date = today + 2 * day)
        val b = item(date = today + 20 * day)
        assert(ReminderLogic.urgency(a) < ReminderLogic.urgency(b))
    }
}
