package com.example.reminder

import android.Manifest
import android.app.Activity
import android.app.TimePickerDialog
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.CheckBox
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ListView
import android.widget.Toast

class MainActivity : Activity() {

    private var list: MutableList<Task> = mutableListOf()
    private lateinit var adapter: ArrayAdapter<String>
    private var hour = 8
    private var minute = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        if (Build.VERSION.SDK_INT >= 33 &&
            checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) {
            requestPermissions(arrayOf(Manifest.permission.POST_NOTIFICATIONS), 1)
        }

        val pad = (16 * resources.displayMetrics.density).toInt()
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(pad, pad * 3, pad, pad)
        }

        val title = EditText(this).apply { hint = "Task ka naam" }
        val timeBtn = Button(this)
        fun showTime() { timeBtn.text = String.format("Time: %02d:%02d", hour, minute) }
        showTime()
        timeBtn.setOnClickListener {
            TimePickerDialog(this, { _, h, m -> hour = h; minute = m; showTime() }, hour, minute, true).show()
        }
        val daily = CheckBox(this).apply { text = "Roz repeat" }
        val add = Button(this).apply { text = "Add" }
        val lv = ListView(this)

        root.addView(title)
        root.addView(timeBtn)
        root.addView(daily)
        root.addView(add)
        root.addView(lv)
        setContentView(root)

        adapter = ArrayAdapter(this, android.R.layout.simple_list_item_1, mutableListOf<String>())
        lv.adapter = adapter
        list = Store.load(this)

        add.setOnClickListener {
            val name = title.text.toString().trim()
            if (name.isEmpty()) {
                Toast.makeText(this, "Naam likho", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            if (!Store.canExact(this)) askExact()
            val t = Task(System.currentTimeMillis() % 1_000_000_000L, name, hour, minute, daily.isChecked, false)
            list.add(t)
            Store.save(this, list)
            Store.schedule(this, t)
            title.setText("")
            refresh()
        }

        // Tap = done / undone
        lv.setOnItemClickListener { _, _, pos, _ ->
            val t = list[pos]
            t.done = !t.done
            Store.save(this, list)
            if (t.done && !t.daily) Store.cancel(this, t.id) else Store.schedule(this, t)
            refresh()
        }

        // Long press = delete
        lv.setOnItemLongClickListener { _, _, pos, _ ->
            Store.cancel(this, list[pos].id)
            list.removeAt(pos)
            Store.save(this, list)
            refresh()
            true
        }
    }

    override fun onResume() {
        super.onResume()
        list = Store.load(this)
        Store.rescheduleAll(this)
        refresh()
    }

    private fun refresh() {
        adapter.clear()
        adapter.addAll(list.map {
            val mark = if (it.done) "✓" else "○"
            val rep = if (it.daily) "  (roz)" else ""
            String.format("%s %02d:%02d  %s%s", mark, it.hour, it.minute, it.title, rep)
        })
        adapter.notifyDataSetChanged()
    }

    private fun askExact() {
        if (Build.VERSION.SDK_INT >= 31) {
            Toast.makeText(this, "Exact alarm ki permission on karo", Toast.LENGTH_LONG).show()
            startActivity(Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM, Uri.parse("package:$packageName")))
        }
    }
}
