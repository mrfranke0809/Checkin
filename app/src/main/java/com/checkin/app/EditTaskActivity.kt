package com.checkin.app

import android.animation.ObjectAnimator
import android.app.Activity
import android.content.Intent
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.net.Uri
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.AbsListView
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.BaseAdapter
import android.widget.EditText
import android.widget.GridView
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.checkin.app.data.TaskStore
import com.checkin.app.model.CheckinTask
import com.checkin.app.model.Frequency
import com.checkin.app.model.IconType
import com.checkin.app.model.LaunchStrategy
import com.checkin.app.model.RewardType
import com.checkin.app.model.TimeMode
import com.checkin.app.ui.IconRender
import com.checkin.app.ui.TimePickerSheet
import com.checkin.app.util.IconCatalog
import com.checkin.app.util.ScheduleUtil
import java.io.File

class EditTaskActivity : AppCompatActivity() {

    private var editingTask: CheckinTask? = null

    private data class IconItem(val type: IconType, val value: String, val text: String, val bg: Int, val textColor: Int)
    private val iconItems = mutableListOf<IconItem>()
    private var pickedIcon = IconItem(IconType.PRESET, "淘宝", "淘", Color.parseColor("#FF5000"), Color.WHITE)
    private var imagePath = ""

    private var reward = RewardType.CASH
    private var frequency = Frequency.DAILY
    private val weekdays = mutableSetOf<Int>()
    private val monthDays = mutableSetOf<Int>()
    private var timeMode = TimeMode.FREE
    private var timeOfDay = "09:00"
    private var strategy = LaunchStrategy.DEEPLINK_FIRST

    private lateinit var rewardBar: LinearLayout
    private lateinit var freqBar: LinearLayout
    private lateinit var weekWrap: LinearLayout
    private lateinit var weekBar: LinearLayout
    private lateinit var monthWrap: LinearLayout
    private lateinit var monthGrid: GridView
    private lateinit var tvTime: TextView
    private lateinit var radioFree: View
    private lateinit var radioFix: View
    private lateinit var tvFreqPreview: TextView

    private lateinit var etName: EditText
    private lateinit var etPlatform: EditText
    private lateinit var etLink: EditText
    private lateinit var etBackup: EditText
    private lateinit var etPackage: EditText
    private lateinit var etNote: EditText
    private lateinit var imagePreview: ImageView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_edit)

        etName = findViewById(R.id.etName)
        etPlatform = findViewById(R.id.etPlatform)
        etLink = findViewById(R.id.etLink)
        etBackup = findViewById(R.id.etBackup)
        etPackage = findViewById(R.id.etPackage)
        etNote = findViewById(R.id.etNote)
        imagePreview = findViewById(R.id.imagePreview)
        rewardBar = findViewById(R.id.rewardBar)
        freqBar = findViewById(R.id.freqBar)
        weekWrap = findViewById(R.id.weekWrap)
        weekBar = findViewById(R.id.weekBar)
        monthWrap = findViewById(R.id.monthWrap)
        monthGrid = findViewById(R.id.monthGrid)
        tvTime = findViewById(R.id.tvTime)
        radioFree = findViewById(R.id.radioFree)
        radioFix = findViewById(R.id.radioFix)
        tvFreqPreview = findViewById(R.id.tvFreqPreview)

        buildIconItems()
        setupIconGrid()
        setupRewardChips()
        setupFreqChips()
        setupWeekBar()
        setupMonthGrid()
        setupTime()
        setupStrategy()
        setupButtons()

        editingTask = intent.getSerializableExtra(EXTRA_TASK) as? CheckinTask
        if (editingTask != null) fillForm(editingTask!!) else resetForm()
        updateFreqVisibility()
    }

    private fun buildIconItems() {
        iconItems.clear()
        IconCatalog.PRESETS.forEach {
            iconItems.add(IconItem(IconType.PRESET, it.name, it.text, IconRender.parseColor(it.color, "#607D8B"), Color.WHITE))
        }
        IconCatalog.COLORS.forEach {
            iconItems.add(IconItem(IconType.COLOR, it, "", IconRender.parseColor(it, "#607D8B"), Color.WHITE))
        }
        IconCatalog.EMOJIS.forEach {
            iconItems.add(IconItem(IconType.EMOJI, it, it, Color.parseColor("#f1f3f6"), Color.parseColor("#374151")))
        }
    }

    private fun setupIconGrid() {
        val grid = findViewById<GridView>(R.id.iconGrid)
        grid.adapter = object : BaseAdapter() {
            override fun getCount() = iconItems.size
            override fun getItem(position: Int) = iconItems[position]
            override fun getItemId(position: Int) = position.toLong()
            override fun getView(position: Int, convertView: View?, parent: ViewGroup?): View {
                val item = iconItems[position]
                val tv = TextView(this@EditTaskActivity)
                tv.gravity = Gravity.CENTER
                tv.textSize = 13f
                tv.text = item.text
                tv.setTextColor(item.textColor)
                val gd = IconRender.rounded(item.bg)
                if (item.type == IconType.PRESET || item.type == IconType.COLOR || item.type == IconType.EMOJI) {
                    val selected = pickedIcon.type == item.type && pickedIcon.value == item.value
                    gd.setStroke(if (selected) 6 else 0, Color.BLACK)
                }
                tv.background = gd
                tv.layoutParams = AbsListView.LayoutParams(110, 110)
                return tv
            }
        }
        grid.onItemClickListener = AdapterView.OnItemClickListener { _, _, position, _ ->
            val item = iconItems[position]
            pickedIcon = item
            imagePath = ""
            imagePreview.visibility = View.GONE
            (grid.adapter as BaseAdapter).notifyDataSetChanged()
        }
    }

    private fun makeChip(label: String, selected: Boolean): TextView {
        return TextView(this).apply {
            text = label
            textSize = 13f
            gravity = Gravity.CENTER
            setPadding(28, 14, 28, 14)
            isSelected = selected
            setBackgroundResource(R.drawable.bg_chip_option)
            setTextColor(if (selected) Color.WHITE else resources.getColor(R.color.seg_text))
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { marginEnd = 8; topMargin = 2; bottomMargin = 2 }
        }
    }

    private fun setupRewardChips() {
        rewardBar.removeAllViews()
        RewardType.values().forEach { r ->
            val chip = makeChip(r.label, r == reward)
            chip.setOnClickListener {
                reward = r
                setupRewardChips()
            }
            rewardBar.addView(chip)
        }
    }

    private fun setupFreqChips() {
        freqBar.removeAllViews()
        Frequency.values().forEach { f ->
            val chip = makeChip(f.label, f == frequency)
            chip.setOnClickListener {
                frequency = f
                weekdays.clear()
                monthDays.clear()
                setupFreqChips()
                updateFreqVisibility()
            }
            freqBar.addView(chip)
        }
    }

    private fun makeDayView(text: String, selected: Boolean, isToday: Boolean): TextView {
        val tv = TextView(this).apply {
            this.text = text
            textSize = 13f
            gravity = Gravity.CENTER
            isSelected = selected
            val dotSize = 10
            setPadding(0, 20, 0, 20 + if (isToday) dotSize else 0)
            if (isToday && !selected) {
                setBackgroundResource(R.drawable.bg_day_chip_today)
            } else {
                setBackgroundResource(R.drawable.bg_day_chip)
            }
            setTextColor(if (selected) Color.WHITE else resources.getColor(R.color.chip_gray_text))
            if (isToday) {
                val dot = GradientDrawable().apply {
                    shape = GradientDrawable.OVAL
                    setSize(10, 10)
                    setColor(if (selected) Color.WHITE else resources.getColor(R.color.brand_orange))
                }
                setCompoundDrawablesWithIntrinsicBounds(null, null, dot, null)
                compoundDrawablePadding = -4
            }
        }
        return tv
    }

    private fun bounce(view: View) {
        ObjectAnimator.ofFloat(view, "scaleX", 1f, 0.88f, 1f).setDuration(150).start()
        ObjectAnimator.ofFloat(view, "scaleY", 1f, 0.88f, 1f).setDuration(150).start()
    }

    private fun setupWeekBar() {
        weekBar.removeAllViews()
        val labels = CheckinTask.WEEK_LABELS
        val todayDow = ScheduleUtil.dayOfWeek()
        (1..7).forEach { d ->
            val tv = makeDayView(labels[d] ?: "", weekdays.contains(d), d == todayDow)
            tv.layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f).apply {
                marginStart = 3; marginEnd = 3
            }
            tv.setOnClickListener { v ->
                bounce(v)
                if (!weekdays.add(d)) weekdays.remove(d)
                setupWeekBar()
                updateFreqPreview()
            }
            weekBar.addView(tv)
        }
    }

    private fun setupMonthGrid() {
        val todayDom = ScheduleUtil.dayOfMonth()
        monthGrid.adapter = object : BaseAdapter() {
            override fun getCount() = 31
            override fun getItem(position: Int) = position + 1
            override fun getItemId(position: Int) = position.toLong()
            override fun getView(position: Int, convertView: View?, parent: ViewGroup?): View {
                val day = position + 1
                val tv = makeDayView(day.toString(), monthDays.contains(day), day == todayDom)
                tv.layoutParams = AbsListView.LayoutParams(110, 110)
                tv.setOnClickListener { v ->
                    bounce(v)
                    if (!monthDays.add(day)) monthDays.remove(day)
                    notifyDataSetChanged()
                    updateFreqPreview()
                }
                return tv
            }
        }
    }

    private fun setupTime() {
        findViewById<View>(R.id.timeFree).setOnClickListener {
            timeMode = TimeMode.FREE
            updateTimeUI()
            updateFreqPreview()
        }
        findViewById<View>(R.id.timeFix).setOnClickListener {
            timeMode = TimeMode.FIX
            updateTimeUI()
            updateFreqPreview()
            TimePickerSheet(this, timeOfDay) { picked ->
                timeOfDay = picked
                tvTime.text = picked
                updateFreqPreview()
            }.show()
        }
        tvTime.setOnClickListener {
            timeMode = TimeMode.FIX
            updateTimeUI()
            TimePickerSheet(this, timeOfDay) { picked ->
                timeOfDay = picked
                tvTime.text = picked
                updateFreqPreview()
            }.show()
        }
    }

    private fun updateTimeUI() {
        radioFree.isSelected = timeMode == TimeMode.FREE
        radioFix.isSelected = timeMode == TimeMode.FIX
        radioFree.setBackgroundResource(R.drawable.bg_radio)
        radioFix.setBackgroundResource(R.drawable.bg_radio)
        tvTime.visibility = if (timeMode == TimeMode.FIX) View.VISIBLE else View.GONE
    }

    private fun setupStrategy() {
        val spinner = findViewById<Spinner>(R.id.spStrategy)
        val labels = arrayOf("deeplink 优先", "打开 App 优先", "口令+打开 App")
        val values = LaunchStrategy.values()
        spinner.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, labels)
        spinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onNothingSelected(parent: AdapterView<*>?) {}
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                strategy = values[position]
            }
        }
    }

    private fun setupButtons() {
        findViewById<View>(R.id.btnBack).setOnClickListener { finish() }
        findViewById<View>(R.id.btnSave).setOnClickListener { saveTask() }
        findViewById<View>(R.id.btnDelete).setOnClickListener {
            val task = editingTask ?: return@setOnClickListener
            TaskStore.save(this, TaskStore.load(this).filter { it.id != task.id })
            Toast.makeText(this, "已删除", Toast.LENGTH_SHORT).show()
            finish()
        }
        findViewById<View>(R.id.btnPickImage).setOnClickListener {
            val intent = Intent(Intent.ACTION_GET_CONTENT).apply { type = "image/*" }
            startActivityForResult(intent, REQ_IMAGE)
        }
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == REQ_IMAGE && resultCode == Activity.RESULT_OK) {
            val uri: Uri = data?.data ?: return
            try {
                val bytes = contentResolver.openInputStream(uri)?.use { it.readBytes() } ?: return
                val file = File(filesDir, "icon_${System.currentTimeMillis()}.jpg")
                file.writeBytes(bytes)
                imagePath = file.absolutePath
                pickedIcon = pickedIcon.copy(type = IconType.IMAGE)
                imagePreview.visibility = View.VISIBLE
                imagePreview.setImageURI(Uri.fromFile(file))
            } catch (e: Exception) {
                Toast.makeText(this, "图片读取失败", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun fillForm(task: CheckinTask) {
        findViewById<TextView>(R.id.tvEditTitle).text = "编辑任务"
        etName.setText(task.name)
        etPlatform.setText(task.platform)
        etLink.setText(task.link)
        etBackup.setText(task.backupUrl)
        etPackage.setText(task.packageName)
        etNote.setText(task.note)
        reward = task.reward
        frequency = task.frequency
        weekdays.clear(); weekdays.addAll(task.weekdays)
        monthDays.clear(); monthDays.addAll(task.monthDays)
        timeMode = task.timeMode
        timeOfDay = task.timeOfDay
        strategy = task.strategy
        imagePath = task.imagePath
        pickedIcon = IconItem(task.iconType, task.iconVal, iconTextOf(task), IconRender.parseColor("#607D8B", "#607D8B"), Color.WHITE)
        if (task.iconType == IconType.IMAGE && imagePath.isNotBlank()) {
            imagePreview.visibility = View.VISIBLE
            imagePreview.setImageURI(Uri.fromFile(File(imagePath)))
        }
        tvTime.text = timeOfDay
        findViewById<View>(R.id.btnDelete).visibility = View.VISIBLE
        setupRewardChips(); setupFreqChips(); setupWeekBar(); setupMonthGrid()
        updateFreqVisibility(); updateTimeUI()
        findViewById<Spinner>(R.id.spStrategy).setSelection(strategy.ordinal)
    }

    private fun iconTextOf(task: CheckinTask): String = when (task.iconType) {
        IconType.PRESET -> IconCatalog.presetByName(task.iconVal)?.text ?: "签"
        IconType.EMOJI -> task.iconVal
        else -> ""
    }

    private fun resetForm() {
        etName.setText(""); etPlatform.setText(""); etLink.setText("")
        etBackup.setText(""); etPackage.setText(""); etNote.setText("")
        reward = RewardType.CASH
        frequency = Frequency.DAILY
        weekdays.clear(); monthDays.clear()
        timeMode = TimeMode.FREE
        timeOfDay = "09:00"
        strategy = LaunchStrategy.DEEPLINK_FIRST
        imagePath = ""
        pickedIcon = IconItem(IconType.PRESET, "淘宝", "淘", Color.parseColor("#FF5000"), Color.WHITE)
        tvTime.text = timeOfDay
        setupRewardChips(); setupFreqChips(); setupWeekBar(); setupMonthGrid()
        updateFreqVisibility(); updateTimeUI()
    }

    private fun updateFreqVisibility() {
        weekWrap.visibility = if (frequency == Frequency.WEEKLY) View.VISIBLE else View.GONE
        monthWrap.visibility = if (frequency == Frequency.MONTHLY) View.VISIBLE else View.GONE
        updateFreqPreview()
    }

    private fun updateFreqPreview() {
        val t = CheckinTask(
            name = "x", frequency = frequency, weekdays = weekdays, monthDays = monthDays,
            timeMode = timeMode, timeOfDay = timeOfDay
        )
        tvFreqPreview.text = "预览：${t.scheduleLabel}"
    }

    private fun saveTask() {
        val name = etName.text?.toString()?.trim().orEmpty()
        if (name.isBlank()) {
            etName.error = "请输入任务名称"
            return
        }
        if (frequency == Frequency.WEEKLY && weekdays.isEmpty()) {
            Toast.makeText(this, "请至少选择一个星期", Toast.LENGTH_SHORT).show()
            return
        }
        if (frequency == Frequency.MONTHLY && monthDays.isEmpty()) {
            Toast.makeText(this, "请至少选择一个日期", Toast.LENGTH_SHORT).show()
            return
        }

        val tasks = TaskStore.load(this)
        val base = editingTask
        val task = CheckinTask(
            id = base?.id ?: System.currentTimeMillis(),
            name = name,
            platform = etPlatform.text?.toString()?.trim().orEmpty(),
            iconType = pickedIcon.type,
            iconVal = pickedIcon.value,
            imagePath = imagePath,
            reward = reward,
            frequency = frequency,
            weekdays = weekdays.toSet(),
            monthDays = monthDays.toSet(),
            timeMode = timeMode,
            timeOfDay = timeOfDay,
            strategy = strategy,
            link = etLink.text?.toString()?.trim().orEmpty(),
            backupUrl = etBackup.text?.toString()?.trim().orEmpty(),
            packageName = etPackage.text?.toString()?.trim().orEmpty(),
            note = etNote.text?.toString()?.trim().orEmpty(),
            doneDates = base?.doneDates ?: mutableSetOf()
        )
        val index = tasks.indexOfFirst { it.id == task.id }
        if (index >= 0) tasks[index] = task else tasks.add(task)
        TaskStore.save(this, tasks)
        Toast.makeText(this, if (base == null) "已添加" else "已保存", Toast.LENGTH_SHORT).show()
        finish()
    }

    companion object {
        const val EXTRA_TASK = "task"
        private const val REQ_IMAGE = 1001
    }
}
