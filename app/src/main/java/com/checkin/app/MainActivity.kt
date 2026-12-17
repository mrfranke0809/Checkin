package com.checkin.app

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.checkin.app.data.TaskStore
import com.checkin.app.model.CheckinTask
import com.checkin.app.ui.TaskAdapter
import com.checkin.app.util.AppLauncher
import com.checkin.app.util.ScheduleUtil
import com.google.android.material.floatingactionbutton.FloatingActionButton

class MainActivity : AppCompatActivity() {

    private lateinit var adapter: TaskAdapter
    private lateinit var emptyView: TextView
    private var allTasks: MutableList<CheckinTask> = mutableListOf()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        emptyView = findViewById(R.id.emptyView)
        adapter = TaskAdapter(
            onCheckin = { task ->
                ScheduleUtil.markDone(task)
                TaskStore.save(this, allTasks)
                refresh()
            },
            onLaunch = { task ->
                AppLauncher.launch(this, task.group, task.customUrl)
            },
            onEdit = { task -> openEditor(task) }
        )

        findViewById<RecyclerView>(R.id.recyclerView).apply {
            layoutManager = LinearLayoutManager(this@MainActivity)
            this.adapter = this@MainActivity.adapter
        }

        findViewById<FloatingActionButton>(R.id.fabAdd).setOnClickListener {
            openEditor(null)
        }
    }

    override fun onResume() {
        super.onResume()
        allTasks = TaskStore.load(this)
        refresh()
    }

    private fun refresh() {
        val today = ScheduleUtil.today()
        val visible = allTasks.filter { task ->
            ScheduleUtil.shouldShowToday(task) && !task.isDoneToday(today)
        }
        adapter.update(visible)
        emptyView.visibility = if (visible.isEmpty()) View.VISIBLE else View.GONE
    }

    private fun openEditor(task: CheckinTask?) {
        val intent = Intent(this, EditTaskActivity::class.java)
        if (task != null) {
            intent.putExtra(EditTaskActivity.EXTRA_TASK, task)
        }
        startActivity(intent)
    }
}
