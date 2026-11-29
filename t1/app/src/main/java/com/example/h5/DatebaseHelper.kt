package com.example.h5

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import java.util.Locale

class DatabaseHelper(context: Context) :
    SQLiteOpenHelper(context, "MoneyNote.db", null, 2) {

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(
            "CREATE TABLE users (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    "account TEXT UNIQUE, " +
                    "password TEXT)"
        )

        db.execSQL(
            "CREATE TABLE records (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    "account TEXT, " +
                    "type TEXT, " +
                    "amount REAL, " +
                    "category TEXT, " +
                    "note TEXT, " +
                    "date TEXT)"
        )
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL(
            "CREATE TABLE IF NOT EXISTS records (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    "account TEXT, " +
                    "type TEXT, " +
                    "amount REAL, " +
                    "category TEXT, " +
                    "note TEXT, " +
                    "date TEXT)"
        )
    }

    fun checkAccount(account: String): Boolean {
        val cursor = readableDatabase.rawQuery(
            "SELECT * FROM users WHERE account = ?",
            arrayOf(account)
        )

        val result = cursor.count > 0
        cursor.close()
        return result
    }

    fun addUser(account: String, password: String): Boolean {
        val values = ContentValues()
        values.put("account", account)
        values.put("password", password)

        val result = writableDatabase.insert("users", null, values)
        return result != -1L
    }

    fun checkUser(account: String, password: String): Boolean {
        val cursor = readableDatabase.rawQuery(
            "SELECT * FROM users WHERE account = ? AND password = ?",
            arrayOf(account, password)
        )

        val result = cursor.count > 0
        cursor.close()
        return result
    }

    fun addRecord(
        account: String,
        type: String,
        amount: Double,
        category: String,
        note: String,
        date: String
    ): Boolean {
        val values = ContentValues()

        values.put("account", account)
        values.put("type", type)
        values.put("amount", amount)
        values.put("category", category)
        values.put("note", note)
        values.put("date", date)

        val result = writableDatabase.insert("records", null, values)
        return result != -1L
    }

    fun getTotal(account: String, type: String): Double {
        val cursor = readableDatabase.rawQuery(
            "SELECT SUM(amount) FROM records WHERE account = ? AND type = ?",
            arrayOf(account, type)
        )

        var total = 0.0

        if (cursor.moveToFirst()) {
            total = cursor.getDouble(0)
        }

        cursor.close()
        return total
    }

    fun getRecords(account: String, keyword: String): ArrayList<String> {
        val list = ArrayList<String>()

        val cursor = readableDatabase.rawQuery(
            "SELECT * FROM records WHERE account = ? AND " +
                    "(category LIKE ? OR note LIKE ? OR type LIKE ? OR date LIKE ?) " +
                    "ORDER BY id DESC",
            arrayOf(
                account,
                "%$keyword%",
                "%$keyword%",
                "%$keyword%",
                "%$keyword%"
            )
        )

        while (cursor.moveToNext()) {
            val id = cursor.getInt(cursor.getColumnIndexOrThrow("id"))
            val type = cursor.getString(cursor.getColumnIndexOrThrow("type"))
            val amount = cursor.getDouble(cursor.getColumnIndexOrThrow("amount"))
            val category = cursor.getString(cursor.getColumnIndexOrThrow("category"))
            val note = cursor.getString(cursor.getColumnIndexOrThrow("note"))
            val date = cursor.getString(cursor.getColumnIndexOrThrow("date"))

            val showAmount = String.format(Locale.getDefault(), "%.2f", amount)

            val record = "$id|$type｜$category｜$$showAmount\n$date\n備註：$note"
            list.add(record)
        }

        cursor.close()
        return list
    }

    fun deleteRecord(id: Int): Boolean {
        val result = writableDatabase.delete(
            "records",
            "id = ?",
            arrayOf(id.toString())
        )

        return result > 0
    }

    // 依照類別統計金額
    fun getCategorySummary(account: String, type: String): ArrayList<String> {

        val list = ArrayList<String>()

        val cursor = readableDatabase.rawQuery(
            "SELECT category, SUM(amount) AS total " +
                    "FROM records WHERE account = ? AND type = ? " +
                    "GROUP BY category ORDER BY total DESC",
            arrayOf(account, type)
        )

        while (cursor.moveToNext()) {
            val category = cursor.getString(0)
            val total = cursor.getDouble(1)

            val showTotal = String.format(
                Locale.getDefault(),
                "%.2f",
                total
            )

            list.add("$category：$$showTotal")
        }

        cursor.close()
        return list
    }
}