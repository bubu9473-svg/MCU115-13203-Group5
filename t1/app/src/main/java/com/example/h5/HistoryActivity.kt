package com.example.h5

import android.app.Activity
import android.app.AlertDialog
import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.ListView
import android.widget.Toast

class HistoryActivity : Activity() {

    private lateinit var db: DatabaseHelper
    private lateinit var listView: ListView
    private lateinit var etSearch: EditText

    private var recordList = ArrayList<String>()
    private var recordIds = ArrayList<Int>()

    private var account = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_history)

        db = DatabaseHelper(this)

        listView = findViewById(R.id.listViewRecords)
        etSearch = findViewById(R.id.etSearch)

        val btnSearch = findViewById<Button>(R.id.btnSearch)
        val btnBack = findViewById<Button>(R.id.btnBack)

        account = intent.getStringExtra("account") ?: ""

        showRecords("")

        btnSearch.setOnClickListener {
            val keyword = etSearch.text.toString()
            showRecords(keyword)
        }

        btnBack.setOnClickListener {
            finish()
        }

        // 長按紀錄可以刪除
        listView.setOnItemLongClickListener { _, _, position, _ ->

            val id = recordIds[position]

            AlertDialog.Builder(this)
                .setTitle("刪除紀錄")
                .setMessage("確定要刪除這筆記帳紀錄嗎？")
                .setPositiveButton("確定") { _, _ ->

                    val result = db.deleteRecord(id)

                    if (result) {
                        Toast.makeText(this, "刪除成功", Toast.LENGTH_SHORT).show()
                        showRecords(etSearch.text.toString())
                    } else {
                        Toast.makeText(this, "刪除失敗", Toast.LENGTH_SHORT).show()
                    }
                }
                .setNegativeButton("取消", null)
                .show()

            true
        }
    }

    private fun showRecords(keyword: String) {

        val data = db.getRecords(account, keyword)

        recordList.clear()
        recordIds.clear()

        for (item in data) {
            val parts = item.split("|", limit = 2)

            if (parts.size == 2) {
                recordIds.add(parts[0].toInt())
                recordList.add(parts[1])
            }
        }

        val adapter = ArrayAdapter(
            this,
            android.R.layout.simple_list_item_1,
            recordList
        )

        listView.adapter = adapter

        if (recordList.isEmpty()) {
            Toast.makeText(this, "目前沒有記帳紀錄", Toast.LENGTH_SHORT).show()
        }
    }
}