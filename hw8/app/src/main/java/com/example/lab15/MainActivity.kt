package com.example.lab15

import android.database.Cursor
import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.ListView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {
    private lateinit var edBrand: EditText
    private lateinit var edModel: EditText
    private lateinit var edYear: EditText
    private lateinit var edPrice: EditText
    private lateinit var listView: ListView
    private lateinit var btnInsert: Button
    private lateinit var btnUpdate: Button
    private lateinit var btnDelete: Button
    private lateinit var btnQuery: Button

    private val items = ArrayList<String>()
    private lateinit var adapter: ArrayAdapter<String>
    private lateinit var dbHelper: MyDBHelper

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        edBrand = findViewById(R.id.edBrand)
        edModel = findViewById(R.id.edModel)
        edYear = findViewById(R.id.edYear)
        edPrice = findViewById(R.id.edPrice)
        listView = findViewById(R.id.listView)
        btnInsert = findViewById(R.id.btnInsert)
        btnUpdate = findViewById(R.id.btnUpdate)
        btnDelete = findViewById(R.id.btnDelete)
        btnQuery = findViewById(R.id.btnQuery)

        dbHelper = MyDBHelper(this)

        adapter = ArrayAdapter(this, android.R.layout.simple_list_item_1, items)
        listView.adapter = adapter

        btnInsert.setOnClickListener {
            val brand = edBrand.text.toString().trim()
            val model = edModel.text.toString().trim()
            val year = edYear.text.toString().trim()
            val price = edPrice.text.toString().trim()

            if (brand.isEmpty() || model.isEmpty() || year.isEmpty() || price.isEmpty()) {
                Toast.makeText(this, "所有欄位皆不得為空 (Not Null)", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            try {
                val db = dbHelper.writableDatabase
                db.execSQL(
                    "INSERT INTO cars(brand, model, year, price) VALUES(?, ?, ?, ?)",
                    arrayOf(brand, model, year.toInt(), price.toDouble())
                )
                Toast.makeText(this, "新增車輛成功：$brand", Toast.LENGTH_SHORT).show()
                clearInputs()
                loadAllData()
            } catch (e: Exception) {
                Toast.makeText(this, "新增失敗（廠牌主鍵可能重複）：${e.message}", Toast.LENGTH_SHORT).show()
            }
        }

        btnUpdate.setOnClickListener {
            val brand = edBrand.text.toString().trim()
            val model = edModel.text.toString().trim()
            val year = edYear.text.toString().trim()
            val price = edPrice.text.toString().trim()

            if (brand.isEmpty() || model.isEmpty() || year.isEmpty() || price.isEmpty()) {
                Toast.makeText(this, "請輸入要修改的廠牌及欲更新的完整欄位", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            try {
                val db = dbHelper.writableDatabase
                db.execSQL(
                    "UPDATE cars SET model = ?, year = ?, price = ? WHERE brand = ?",
                    arrayOf(model, year.toInt(), price.toDouble(), brand)
                )
                Toast.makeText(this, "修改成功：$brand", Toast.LENGTH_SHORT).show()
                clearInputs()
                loadAllData()
            } catch (e: Exception) {
                Toast.makeText(this, "修改失敗：${e.message}", Toast.LENGTH_SHORT).show()
            }
        }

        btnDelete.setOnClickListener {
            val brand = edBrand.text.toString().trim()
            if (brand.isEmpty()) {
                Toast.makeText(this, "請輸入要刪除的車子廠牌", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            try {
                val db = dbHelper.writableDatabase
                db.execSQL("DELETE FROM cars WHERE brand = ?", arrayOf(brand))
                Toast.makeText(this, "刪除成功：$brand", Toast.LENGTH_SHORT).show()
                clearInputs()
                loadAllData()
            } catch (e: Exception) {
                Toast.makeText(this, "刪除失敗：${e.message}", Toast.LENGTH_SHORT).show()
            }
        }

        btnQuery.setOnClickListener {
            val brand = edBrand.text.toString().trim()
            if (brand.isEmpty()) {
                loadAllData()
                Toast.makeText(this, "顯示所有車輛資料", Toast.LENGTH_SHORT).show()
            } else {
                loadDataByBrand(brand)
            }
        }
        loadAllData()
    }

    private fun loadAllData() {
        items.clear()
        val db = dbHelper.readableDatabase
        val cursor: Cursor = db.rawQuery("SELECT * FROM cars", null)
        while (cursor.moveToNext()) {
            val b = cursor.getString(0)
            val m = cursor.getString(1)
            val y = cursor.getInt(2)
            val p = cursor.getDouble(3)
            items.add("廠牌: $b | 車型: $m | 年份: $y | 價格: $p 萬")
        }
        cursor.close()
        adapter.notifyDataSetChanged()
    }

    private fun loadDataByBrand(searchBrand: String) {
        items.clear()
        val db = dbHelper.readableDatabase
        val cursor: Cursor = db.rawQuery("SELECT * FROM cars WHERE brand LIKE ?", arrayOf("%$searchBrand%"))
        while (cursor.moveToNext()) {
            val b = cursor.getString(0)
            val m = cursor.getString(1)
            val y = cursor.getInt(2)
            val p = cursor.getDouble(3)
            items.add("廠牌: $b | 車型: $m | 年份: $y | 價格: $p 萬")
        }
        cursor.close()
        adapter.notifyDataSetChanged()
        if (items.isEmpty()) {
            Toast.makeText(this, "找不到符合的車輛", Toast.LENGTH_SHORT).show()
        }
    }

    private fun clearInputs() {
        edBrand.text.clear()
        edModel.text.clear()
        edYear.text.clear()
        edPrice.text.clear()
    }
}