package com.example.lab15

import android.database.sqlite.SQLiteDatabase
import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.ListView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class MainActivity : AppCompatActivity() {

    private var items: ArrayList<String> = ArrayList()
    private lateinit var adapter: ArrayAdapter<String>
    private lateinit var dbrw: SQLiteDatabase

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // 取得資料庫實體
        dbrw = MyDBHelper(this).writableDatabase

        // 宣告Adapter並連結ListView
        adapter = ArrayAdapter(
            this,
            android.R.layout.simple_list_item_1,
            items
        )

        findViewById<ListView>(R.id.listView).adapter = adapter

        // 設定監聽器
        setListener()
    }

    override fun onDestroy() {
        super.onDestroy()
        dbrw.close()
    }

    // 設定監聽器
    private fun setListener() {

        val edBrand = findViewById<EditText>(R.id.edBrand)
        val edModel = findViewById<EditText>(R.id.edModel)
        val edYear = findViewById<EditText>(R.id.edYear)
        val edPrice = findViewById<EditText>(R.id.edPrice)

        // 新增
        findViewById<Button>(R.id.btnInsert).setOnClickListener {

            if (edBrand.text.isEmpty() ||
                edModel.text.isEmpty() ||
                edYear.text.isEmpty() ||
                edPrice.text.isEmpty()
            ) {
                showToast("欄位請勿留空")
            } else {
                try {
                    dbrw.execSQL(
                        "INSERT INTO myTable(brand, model, year, price) VALUES(?,?,?,?)",
                        arrayOf(
                            edBrand.text.toString(),
                            edModel.text.toString(),
                            edYear.text.toString().toInt(),
                            edPrice.text.toString().toInt()
                        )
                    )

                    showToast("新增成功：${edBrand.text}")
                    cleanEditText()

                } catch (e: Exception) {
                    showToast("新增失敗，廠牌可能已存在")
                }
            }
        }

        // 修改
        findViewById<Button>(R.id.btnUpdate).setOnClickListener {

            if (edBrand.text.isEmpty() ||
                edModel.text.isEmpty() ||
                edYear.text.isEmpty() ||
                edPrice.text.isEmpty()
            ) {
                showToast("欄位請勿留空")
            } else {
                try {
                    dbrw.execSQL(
                        "UPDATE myTable SET model=?, year=?, price=? WHERE brand=?",
                        arrayOf(
                            edModel.text.toString(),
                            edYear.text.toString().toInt(),
                            edPrice.text.toString().toInt(),
                            edBrand.text.toString()
                        )
                    )

                    showToast("修改完成：${edBrand.text}")
                    cleanEditText()

                } catch (e: Exception) {
                    showToast("修改失敗：$e")
                }
            }
        }

        // 刪除
        findViewById<Button>(R.id.btnDelete).setOnClickListener {

            if (edBrand.text.isEmpty()) {
                showToast("請輸入車子廠牌")
            } else {
                try {
                    dbrw.execSQL(
                        "DELETE FROM myTable WHERE brand=?",
                        arrayOf(edBrand.text.toString())
                    )

                    showToast("刪除完成：${edBrand.text}")
                    cleanEditText()

                } catch (e: Exception) {
                    showToast("刪除失敗：$e")
                }
            }
        }

        // 查詢
        findViewById<Button>(R.id.btnQuery).setOnClickListener {

            val queryString: String
            val queryArgs: Array<String>?

            if (edBrand.text.isEmpty()) {
                queryString = "SELECT * FROM myTable"
                queryArgs = null
            } else {
                queryString = "SELECT * FROM myTable WHERE brand=?"
                queryArgs = arrayOf(edBrand.text.toString())
            }

            val c = dbrw.rawQuery(queryString, queryArgs)

            items.clear()

            showToast("共有${c.count}筆資料")

            while (c.moveToNext()) {
                items.add(
                    "廠牌：${c.getString(0)}\n" +
                            "車型：${c.getString(1)}\n" +
                            "年份：${c.getInt(2)}\n" +
                            "價格：${c.getInt(3)}"
                )
            }

            adapter.notifyDataSetChanged()
            c.close()
        }
    }

    // 顯示Toast訊息
    private fun showToast(text: String) {
        Toast.makeText(this, text, Toast.LENGTH_LONG).show()
    }

    // 清空輸入欄位
    private fun cleanEditText() {
        findViewById<EditText>(R.id.edBrand).setText("")
        findViewById<EditText>(R.id.edModel).setText("")
        findViewById<EditText>(R.id.edYear).setText("")
        findViewById<EditText>(R.id.edPrice).setText("")
    }
}
