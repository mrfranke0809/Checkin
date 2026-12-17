package com.checkin.app.ui

import android.animation.ObjectAnimator
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.checkin.app.R
import com.checkin.app.model.CheckinTask
import com.checkin.app.util.ScheduleUtil

sealed class Row {
    data class Header(val name: String, val progressText: String, val done: Boolean, val dotColor: Int) : Row()
    data class TaskRow(val task: CheckinTask, val done: Boolean) : Row()
}

class TaskAdapter(
    private val onCheckin: (CheckinTask) -> Unit,
    private val onMenu: (CheckinTask) -> Unit
) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    private val rows = mutableListOf<Row>()

    fun update(newRows: List<Row>) {
        rows.clear()
        rows.addAll(newRows)
        notifyDataSetChanged()
    }

    override fun getItemViewType(position: Int): Int = when (rows[position]) {
        is Row.Header -> 0
        is Row.TaskRow -> 1
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        val inflater = LayoutInflater.from(parent.context)
        return if (viewType == 0) {
            HeaderVH(inflater.inflate(R.layout.item_group_header, parent, false))
        } else {
            TaskVH(inflater.inflate(R.layout.item_task, parent, false))
        }
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        when (val row = rows[position]) {
            is Row.Header -> (holder as HeaderVH).bind(row)
            is Row.TaskRow -> (holder as TaskVH).bind(row)
        }
    }

    override fun getItemCount(): Int = rows.size

    inner class HeaderVH(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val name = itemView.findViewById<TextView>(R.id.ghName)
        private val prog = itemView.findViewById<TextView>(R.id.ghProgress)
        private val dot = itemView.findViewById<View>(R.id.ghDot)
        fun bind(row: Row.Header) {
            name.text = row.name
            prog.text = row.progressText
            prog.setTextColor(
                if (row.done) itemView.context.getColor(R.color.brand_green)
                else itemView.context.getColor(R.color.gray_text)
            )
            dot.background = IconRender.rounded(row.dotColor)
        }
    }

    inner class TaskVH(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val icon = itemView.findViewById<TextView>(R.id.taskIcon)
        private val name = itemView.findViewById<TextView>(R.id.taskName)
        private val meta = itemView.findViewById<TextView>(R.id.taskMeta)
        private val btn = itemView.findViewById<TextView>(R.id.btnCheckin)
        private val stamp = itemView.findViewById<TextView>(R.id.taskStamp)

        fun bind(row: Row.TaskRow) {
            val task = row.task
            IconRender.apply(icon, task)
            name.text = task.name
            meta.text = listOf(task.scheduleLabel, task.reward.label)
                .filter { it.isNotBlank() }.joinToString(" · ")

            if (row.done) {
                btn.visibility = View.GONE
                stamp.visibility = View.VISIBLE
                meta.visibility = View.GONE
            } else {
                btn.visibility = View.VISIBLE
                stamp.visibility = View.GONE
                meta.visibility = View.VISIBLE
            }

            btn.setOnClickListener { view ->
                bounce(view)
                onCheckin(task)
            }
            // 点击卡片主体打开操作菜单
            itemView.setOnClickListener { onMenu(task) }
            itemView.setOnLongClickListener {
                onMenu(task)
                true
            }
        }
    }

    private fun bounce(view: View) {
        ObjectAnimator.ofFloat(view, "scaleX", 1f, 0.9f, 1f).setDuration(150).start()
        ObjectAnimator.ofFloat(view, "scaleY", 1f, 0.9f, 1f).setDuration(150).start()
    }
}
