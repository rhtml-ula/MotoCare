package com.rahmatulula.motocare.util

import android.content.Context
import com.rahmatulula.motocare.data.local.ServiceItem
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

/** Ekspor riwayat servis ke CSV (pemisah titik koma, cocok untuk Excel versi Indonesia). */
object CsvExporter {
    private val header = listOf(
        "Tanggal", "Motor", "Plat", "Jenis Servis", "Odometer (km)", "Biaya (Rp)", "Bengkel", "Catatan"
    )

    fun write(ctx: Context, items: List<ServiceItem>): File {
        val dir = File(ctx.cacheDir, "exports").apply { mkdirs() }
        val stamp = SimpleDateFormat("yyyyMMdd_HHmm", Locale.US).format(Date())
        val file = File(dir, "riwayat_servis_$stamp.csv")
        val df = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply { timeZone = TimeZone.getTimeZone("UTC") }

        val sb = StringBuilder("\uFEFF")   // BOM agar Excel membaca UTF-8 dengan benar
        sb.append(header.joinToString(";") { escape(it) }).append("\r\n")
        items.sortedBy { it.service.tanggal }.forEach { i ->
            val s = i.service
            val row = listOf(
                df.format(Date(s.tanggal)), i.motorNama, i.motorPlat, s.jenis,
                s.odometer.toString(), s.biaya.toString(), s.bengkel, s.catatan
            )
            sb.append(row.joinToString(";") { escape(it) }).append("\r\n")
        }
        file.writeText(sb.toString(), Charsets.UTF_8)
        return file
    }

    private fun escape(value: String): String {
        // Awalan ' mencegah teks diperlakukan sebagai rumus di Excel (= + - @)
        var v = if (value.isNotEmpty() && value[0] in "=+-@") "'$value" else value
        val needsQuote = v.any { it == ';' || it == '"' || it == '\n' || it == '\r' }
        v = v.replace("\"", "\"\"")
        return if (needsQuote) "\"$v\"" else v
    }
}
