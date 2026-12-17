package com.checkin.app

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.checkin.app.data.TaskStore
import com.checkin.app.util.ScheduleUtil

class SettingsActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_settings)

        findViewById<TextView>(R.id.tvTotal).text = TaskStore.load(this).size.toString()

        findViewById<View>(R.id.btnBack).setOnClickListener { finish() }

        findViewById<View>(R.id.rowReset).setOnClickListener {
            val tasks = TaskStore.load(this)
            val today = ScheduleUtil.today()
            tasks.forEach { it.doneDates.remove(today) }
            TaskStore.save(this, tasks)
            Toast.makeText(this, "已重置今日签到", Toast.LENGTH_SHORT).show()
        }

        findViewById<View>(R.id.rowExport).setOnClickListener {
            val json = TaskStore.toJson(TaskStore.load(this)).toString(2)
            val intent = Intent(Intent.ACTION_CREATE_DOCUMENT).apply {
                addCategory(Intent.CATEGORY_OPENABLE)
                type = "application/json"
                putExtra(Intent.EXTRA_TITLE, "签到任务备份.json")
            }
            pendingExport = json
            startActivityForResult(intent, REQ_EXPORT)
        }

        findViewById<View>(R.id.rowImport).setOnClickListener {
            val intent = Intent(Intent.ACTION_GET_CONTENT).apply { type = "application/json" }
            startActivityForResult(intent, REQ_IMPORT)
        }
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (resultCode != Activity.RESULT_OK) return
        val uri: Uri = data?.data ?: return
        try {
            when (requestCode) {
                REQ_EXPORT -> {
                    contentResolver.openOutputStream(uri)?.use {
                        it.write(pendingExport.toByteArray(Charsets.UTF_8))
                    }
                    Toast.makeText(this, "已导出配置", Toast.LENGTH_SHORT).show()
                }
                REQ_IMPORT -> {
                    val text = contentResolver.openInputStream(uri)?.use {
                        it.bufferedReader(Charsets.UTF_8).readText()
                    } ?: return
                    val arr = org.json.JSONArray(text)
                    val tasks = TaskStore.parseArray(arr)
                    TaskStore.save(this, tasks)
                    findViewById<TextView>(R.id.tvTotal).text = tasks.size.toString()
                    Toast.makeText(this, "已导入 ${tasks.size} 条任务", Toast.LENGTH_SHORT).show()
                }
            }
        } catch (e: Exception) {
            Toast.makeText(this, "操作失败：${e.message}", Toast.LENGTH_SHORT).show()
        }
    }

    companion object {
        private const val REQ_EXPORT = 2001
        private const val REQ_IMPORT = 2002
        private var pendingExport = ""
    }
}
