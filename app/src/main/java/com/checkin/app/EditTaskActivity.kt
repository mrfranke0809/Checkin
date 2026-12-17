package com.checkin.app

import android.os.Bundle
import android.view.View
import android.widget.CheckBox
import android.widget.LinearLayout
import android.widget.RadioButton
import android.widget.RadioGroup
import android.widget.ScrollView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.checkin.app.data.TaskStore
import com.checkin.app.model.CheckinTask
import com.checkin.app.model.Frequency
import com.checkin.app.model.GroupType
import com.checkin.app.ui.TimePickerSheet
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout

class EditTaskActivity : AppCompatActivity() {

    private var editingTask: CheckinTask? = null
    private var currentTime: String = "09:00"

    private lateinit var etName: TextInputEditText
    private lateinit var etNote: TextInputEditText
    private lateinit var etCustomUrl: TextInputEditText
    private lateinit var btnTime: MaterialButton
    private lateinit var btnDelete: MaterialButton
    private lateinit var rgFrequency: RadioGroup
    private lateinit var rgGroup: RadioGroup
    private lateinit var llWeekdays: LinearLayout
    private lateinit var tvMonthDaysLabel: TextView
    private lateinit var monthDaysScroll: ScrollView
    private lateinit var monthDaysContainer: LinearLayout
    private lateinit var tilCustomUrl: TextInputLayout

    private lateinit var weekdayBoxes: Map<Int, CheckBox>
    private val monthBoxes = mutableListOf<CheckBox>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_edit)

        etName = findViewById(R.id.etName)
        etNote = findViewById(R.id.etNote)
        etCustomUrl = findViewById(R.id.etCustomUrl)
        btnTime = findViewById(R.id.btnTime)
        btnDelete = findViewById(R.id.btnDelete)
        rgFrequency = findViewById(R.id.rgFrequency)
        rgGroup = findViewById(R.id.rgGroup)
        llWeekdays = findViewById(R.id.llWeekdays)
        tvMonthDaysLabel = findViewById(R.id.tvMonthDaysLabel)
        monthDaysScroll = findViewById(R.id.monthDaysScroll)
        monthDaysContainer = findViewById(R.id.monthDaysContainer)
        tilCustomUrl = findViewById(R.id.tilCustomUrl)

        weekdayBoxes = mapOf(
            1 to findViewById(R.id.cbMon),
            2 to findViewById(R.id.cbTue),
            3 to findViewById(R.id.cbWed),
            4 to findViewById(R.id.cbThu),
            5 to findViewById(R.id.cbFri),
            6 to findViewById(R.id.cbSat),
            7 to findViewById(R.id.cbSun)
        )

        setupMonthDayBoxes()
        setupListeners()

        editingTask = intent.getSerializableExtra(EXTRA_TASK) as? CheckinTask
        editingTask?.let { fillForm(it) }
    }

    private fun setupMonthDayBoxes() {
        for (day in 1..31) {
            val box = CheckBox(this)
            box.text = day.toString()
            box.layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
            monthDaysContainer.addView(box)
            monthBoxes.add(box)
        }
    }

    private fun setupListeners() {
        rgFrequency.setOnCheckedChangeListener { _, checkedId ->
            val weekly = checkedId == R.id.rbWeekly
            val monthly = checkedId == R.id.rbMonthly
            llWeekdays.visibility = if (weekly) View.VISIBLE else View.GONE
            tvMonthDaysLabel.visibility = if (monthly) View.VISIBLE else View.GONE
            monthDaysScroll.visibility = if (monthly) View.VISIBLE else View.GONE
        }

        rgGroup.setOnCheckedChangeListener { _, checkedId ->
            tilCustomUrl.visibility =
                if (checkedId == R.id.rbGroupCustom) View.VISIBLE else View.GONE
        }

        btnTime.setOnClickListener {
            TimePickerSheet(this, currentTime) { picked ->
                currentTime = picked
                btnTime.text = picked
            }.show()
        }

        findViewById<MaterialButton>(R.id.btnSave).setOnClickListener { saveTask() }
        btnDelete.setOnClickListener { deleteTask() }
    }

    private fun fillForm(task: CheckinTask) {
        etName.setText(task.name)
        etNote.setText(task.note)
        currentTime = task.timeOfDay
        btnTime.text = task.timeOfDay
        etCustomUrl.setText(task.customUrl)

        when (task.frequency) {
            Frequency.DAILY -> findViewById<RadioButton>(R.id.rbDaily).isChecked = true
            Frequency.WEEKLY -> findViewById<RadioButton>(R.id.rbWeekly).isChecked = true
            Frequency.MONTHLY -> findViewById<RadioButton>(R.id.rbMonthly).isChecked = true
        }

        weekdayBoxes.forEach { (day, box) -> box.isChecked = task.weekdays.contains(day) }
        monthBoxes.forEach { box -> box.isChecked = task.monthDays.contains(box.text.toString().toInt()) }

        when (task.group) {
            GroupType.ALIPAY -> findViewById<RadioButton>(R.id.rbGroupAlipay).isChecked = true
            GroupType.TAOBAO -> findViewById<RadioButton>(R.id.rbGroupTaobao).isChecked = true
            GroupType.CUSTOM -> findViewById<RadioButton>(R.id.rbGroupCustom).isChecked = true
            GroupType.OTHER -> findViewById<RadioButton>(R.id.rbGroupOther).isChecked = true
        }

        btnDelete.visibility = View.VISIBLE
    }

    private fun saveTask() {
        val name = etName.text?.toString()?.trim().orEmpty()
        if (name.isEmpty()) {
            etName.error = "请输入任务名称"
            return
        }

        val frequency = when (rgFrequency.checkedRadioButtonId) {
            R.id.rbWeekly -> Frequency.WEEKLY
            R.id.rbMonthly -> Frequency.MONTHLY
            else -> Frequency.DAILY
        }
        val group = when (rgGroup.checkedRadioButtonId) {
            R.id.rbGroupAlipay -> GroupType.ALIPAY
            R.id.rbGroupTaobao -> GroupType.TAOBAO
            R.id.rbGroupCustom -> GroupType.CUSTOM
            else -> GroupType.OTHER
        }
        val weekdays = weekdayBoxes.filter { it.value.isChecked }.keys.toSet()
        val monthDays = monthBoxes.filter { it.isChecked }
            .map { it.text.toString().toInt() }
            .toSet()
        val url = etCustomUrl.text?.toString()?.trim().orEmpty()
        val note = etNote.text?.toString()?.trim().orEmpty()

        val tasks = TaskStore.load(this)
        val original = editingTask
        if (original == null) {
            tasks.add(
                CheckinTask(
                    name = name,
                    note = note,
                    frequency = frequency,
                    weekdays = weekdays,
                    monthDays = monthDays,
                    timeOfDay = currentTime,
                    group = group,
                    customUrl = url
                )
            )
        } else {
            val index = tasks.indexOfFirst { it.id == original.id }
            val updated = original.copy(
                name = name,
                note = note,
                frequency = frequency,
                weekdays = weekdays,
                monthDays = monthDays,
                timeOfDay = currentTime,
                group = group,
                customUrl = url
            )
            if (index >= 0) {
                tasks[index] = updated
            } else {
                tasks.add(updated)
            }
        }

        TaskStore.save(this, tasks)
        finish()
    }

    private fun deleteTask() {
        val target = editingTask ?: return
        val tasks = TaskStore.load(this)
        tasks.removeAll { it.id == target.id }
        TaskStore.save(this, tasks)
        finish()
    }

    companion object {
        const val EXTRA_TASK = "task"
    }
}
