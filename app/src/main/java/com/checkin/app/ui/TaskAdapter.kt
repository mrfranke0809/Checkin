package com.checkin.app.ui

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.checkin.app.R
import com.checkin.app.model.CheckinTask
import com.checkin.app.util.ScheduleUtil
import com.google.android.material.button.MaterialButton

class TaskAdapter(
    private val onCheckin: (CheckinTask) -> Unit,
    private val onLaunch: (CheckinTask) -> Unit,
    private val onEdit: (CheckinTask) -> Unit
) : RecyclerView.Adapter<TaskAdapter.TaskViewHolder>() {

    private val tasks = mutableListOf<CheckinTask>()

    fun update(newList: List<CheckinTask>) {
        tasks.clear()
        tasks.addAll(newList)
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TaskViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_task, parent, false)
        return TaskViewHolder(view)
    }

    override fun onBindViewHolder(holder: TaskViewHolder, position: Int) {
        holder.bind(tasks[position])
    }

    override fun getItemCount(): Int = tasks.size

    inner class TaskViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val nameView: TextView = itemView.findViewById(R.id.tvTaskName)
        private val noteView: TextView = itemView.findViewById(R.id.tvTaskNote)
        private val timeView: TextView = itemView.findViewById(R.id.tvTaskTime)
        private val checkinButton: MaterialButton = itemView.findViewById(R.id.btnCheckin)
        private val launchButton: MaterialButton = itemView.findViewById(R.id.btnLaunch)

        fun bind(task: CheckinTask) {
            nameView.text = task.name
            if (task.note.isBlank()) {
                noteView.visibility = View.GONE
            } else {
                noteView.text = task.note
                noteView.visibility = View.VISIBLE
            }
            timeView.text = task.timeOfDay

            val done = task.isDoneToday(ScheduleUtil.today())
            checkinButton.isEnabled = !done
            checkinButton.text = if (done) "已完成" else "打卡"

            checkinButton.setOnClickListener { onCheckin(task) }
            launchButton.setOnClickListener { onLaunch(task) }
            itemView.setOnLongClickListener {
                onEdit(task)
                true
            }
        }
    }
}
