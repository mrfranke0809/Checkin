package com.checkin.app

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.checkin.app.data.TaskStore
import com.checkin.app.model.CheckinTask
import com.checkin.app.model.Frequency
import com.checkin.app.ui.RingProgressView
import com.checkin.app.ui.Row
import com.checkin.app.ui.TaskAdapter
import com.checkin.app.util.AppLauncher
import com.checkin.app.util.IconRender
import com.checkin.app.util.ScheduleUtil
import com.google.android.material.bottomsheet.BottomSheetDialog

class MainActivity : AppCompatActivity() {

    private lateinit var adapter: TaskAdapter
    private lateinit var emptyView: TextView
    private lateinit var ring: RingProgressView
    private lateinit var tvTodo: TextView
    private lateinit var tvDate: TextView
    private lateinit var groupBar: LinearLayout

    private var allTasks: MutableList<CheckinTask> = mutableListOf()
    private var groupMode = "none" // none / platform / freq / status

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        emptyView = findViewById(R.id.emptyView)
        ring = findViewById(R.id.ringProgress)
        tvTodo = findViewById(R.id.tvTodoCount)
        tvDate = findViewById(R.id.tvTodayDate)
        groupBar = findViewById(R.id.groupBar)

        adapter = TaskAdapter(
            onCheckin = { task ->
                AppLauncher.launch(this, task)
                ScheduleUtil.markDone(task)
                TaskStore.save(this, allTasks)
                Toast.makeText(this, "已签到：${task.name}", Toast.LENGTH_SHORT).show()
                refresh()
            },
            onMenu = { task -> showActions(task) }
        )

        findViewById<RecyclerView>(R.id.recyclerView).apply {
            layoutManager = LinearLayoutManager(this@MainActivity)
            this.adapter = this@MainActivity.adapter
        }

        findViewById<View>(R.id.btnAdd).setOnClickListener { openEditor(null) }
        findViewById<View>(R.id.btnSettings).setOnClickListener {
            startActivity(Intent(this, SettingsActivity::class.java))
        }

        val prefs = getSharedPreferences("checkin", MODE_PRIVATE)
        groupMode = prefs.getString("groupMode", "none") ?: "none"
        buildGroupBar()
    }

    override fun onResume() {
        super.onResume()
        allTasks = TaskStore.load(this)
        refresh()
    }

    private fun buildGroupBar() {
        val labels = listOf("none" to "不分组", "platform" to "平台", "freq" to "频率", "status" to "状态")
        groupBar.removeAllViews()
        labels.forEach { (key, label) ->
            val seg = TextView(this).apply {
                text = label
                textSize = 13f
                gravity = android.view.Gravity.CENTER
                setPadding(8, 14, 8, 14)
                isSelected = key == groupMode
                background = IconRender.rounded(
                    if (isSelected) resources.getColor(R.color.brand_red)
                    else resources.getColor(R.color.card)
                )
                setTextColor(
                    if (isSelected) resources.getColor(R.color.white)
                    else resources.getColor(R.color.seg_text)
                )
                layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f).apply {
                    marginStart = 4
                    marginEnd = 4
                }
            }
            seg.setOnClickListener {
                groupMode = key
                getSharedPreferences("checkin", MODE_PRIVATE).edit().putString("groupMode", key).apply()
                buildGroupBar()
                refresh()
            }
            groupBar.addView(seg)
        }
    }

    private fun refresh() {
        val today = ScheduleUtil.today()
        val total = allTasks.size
        val doneCount = allTasks.count { it.isDoneToday(today) }
        val todo = (total - doneCount).coerceAtLeast(0)

        tvDate.text = "今日 ${ScheduleUtil.todayLabel()}"
        tvTodo.text = todo.toString()
        val pct = if (total > 0) doneCount * 100 / total else 0
        ring.setProgress(pct)

        val rows = buildRows(today)
        adapter.update(rows)
        emptyView.visibility = if (allTasks.isEmpty()) View.VISIBLE else View.GONE
    }

    private fun buildRows(today: String): List<Row> {
        if (allTasks.isEmpty()) return emptyList()

        // 按频率过滤：当天不需要签到的任务不显示
        val visible = allTasks.filter { ScheduleUtil.shouldShowToday(it) }

        val groups = when (groupMode) {
            "platform" -> visible.groupBy { it.platform.ifBlank { "其他" } }
                .map { "平台 · ${it.key}" to it.value }
            "freq" -> visible.groupBy { it.frequency.label }
                .map { "频率 · ${it.key}" to it.value }
            "status" -> {
                val pending = visible.filter { !it.isDoneToday(today) }
                val done = visible.filter { it.isDoneToday(today) }
                val result = mutableListOf<Pair<String, List<CheckinTask>>>()
                if (pending.isNotEmpty()) result.add("待签到" to pending)
                if (done.isNotEmpty()) result.add("已完成" to done)
                result
            }
            else -> listOf("" to visible)
        }

        val rows = mutableListOf<Row>()
        groups.forEach { (name, items) ->
            val done = items.count { it.isDoneToday(today) }
            if (name.isNotBlank()) {
                val dot = when {
                    name.contains("支付宝") || name.contains("积分") || name.contains("能量") ->
                        resources.getColor(R.color.brand_blue)
                    name.contains("待签到") -> resources.getColor(R.color.brand_red)
                    name.contains("已完成") -> resources.getColor(R.color.brand_green)
                    else -> resources.getColor(R.color.brand_blue)
                }
                rows.add(Row.Header(name, "$done/${items.size}", done == items.size, dot))
            }
            items.forEach { task ->
                rows.add(Row.TaskRow(task, task.isDoneToday(today)))
            }
        }
        return rows
    }

    private fun showActions(task: CheckinTask) {
        val dialog = BottomSheetDialog(this)
        val view = layoutInflater.inflate(R.layout.sheet_actions, null)
        view.findViewById<TextView>(R.id.sheetTitle).text = task.name
        val undone = !task.isDoneToday(ScheduleUtil.today())
        view.findViewById<TextView>(R.id.opUndo).visibility = if (undone) View.GONE else View.VISIBLE

        view.findViewById<View>(R.id.opEdit).setOnClickListener {
            dialog.dismiss()
            openEditor(task)
        }
        view.findViewById<View>(R.id.opUndo).setOnClickListener {
            ScheduleUtil.undoDone(task)
            TaskStore.save(this, allTasks)
            dialog.dismiss()
            Toast.makeText(this, "已撤销今日签到", Toast.LENGTH_SHORT).show()
            refresh()
        }
        view.findViewById<View>(R.id.opDelete).setOnClickListener {
            TaskStore.save(this, allTasks.filter { it.id != task.id })
            dialog.dismiss()
            Toast.makeText(this, "已删除任务", Toast.LENGTH_SHORT).show()
            refresh()
        }
        view.findViewById<View>(R.id.opCancel).setOnClickListener { dialog.dismiss() }
        dialog.setContentView(view)
        dialog.show()
    }

    private fun openEditor(task: CheckinTask?) {
        val intent = Intent(this, EditTaskActivity::class.java)
        if (task != null) intent.putExtra(EditTaskActivity.EXTRA_TASK, task)
        startActivity(intent)
    }
}
