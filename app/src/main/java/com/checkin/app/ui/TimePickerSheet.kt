package com.checkin.app.ui

import android.content.Context
import android.widget.NumberPicker
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.checkin.app.R
import com.google.android.material.button.MaterialButton
import java.util.Locale

class TimePickerSheet(
    context: Context,
    initial: String,
    private val onPicked: (String) -> Unit
) : BottomSheetDialog(context) {

    init {
        setContentView(R.layout.sheet_time_picker)

        val parts = initial.split(":")
        val initialHour = parts.getOrNull(0)?.toIntOrNull()?.coerceIn(0, 23) ?: 9
        val initialMinute = parts.getOrNull(1)?.toIntOrNull()?.coerceIn(0, 59) ?: 0

        val npHour = findViewById<NumberPicker>(R.id.npHour)!!
        val npMinute = findViewById<NumberPicker>(R.id.npMinute)!!

        npHour.minValue = 0
        npHour.maxValue = 23
        npHour.value = initialHour
        npMinute.minValue = 0
        npMinute.maxValue = 59
        npMinute.value = initialMinute

        findViewById<MaterialButton>(R.id.btnTimeConfirm)!!.setOnClickListener {
            val value = String.format(Locale.US, "%02d:%02d", npHour.value, npMinute.value)
            onPicked(value)
            dismiss()
        }
    }
}
