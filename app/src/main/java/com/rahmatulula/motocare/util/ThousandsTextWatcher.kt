package com.rahmatulula.motocare.util

import android.text.Editable
import android.text.TextWatcher
import android.widget.EditText
import java.text.NumberFormat
import java.util.Locale

/** Menampilkan angka dengan pemisah ribuan saat diketik: 1250000 menjadi 1.250.000. */
class ThousandsTextWatcher(private val field: EditText) : TextWatcher {
    private var busy = false
    private val nf = NumberFormat.getInstance(Locale("id", "ID"))

    override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) = Unit
    override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) = Unit

    override fun afterTextChanged(s: Editable?) {
        if (busy || s == null) return
        busy = true
        val digits = s.toString().filter { it.isDigit() }.take(12)
        val formatted = if (digits.isEmpty()) "" else nf.format(digits.toLong())
        if (formatted != s.toString()) {
            s.replace(0, s.length, formatted)
            field.setSelection(field.text?.length ?: 0)
        }
        busy = false
    }
}
