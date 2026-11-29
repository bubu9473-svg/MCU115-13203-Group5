package com.example.lab15

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

class MyDBHelper(
    context: Context,
    name: String = DATABASE_NAME,
    factory: SQLiteDatabase.CursorFactory? = null,
    version: Int = VERSION
) : SQLiteOpenHelper(context, name, factory, version) {

    companion object {
        private const val DATABASE_NAME = "car_database.db"
        private const val VERSION = 1
    }

    override fun onCreate(db: SQLiteDatabase) {
        // 建立資料表：車子廠牌(Primary Key, Not Null)、車型(Not Null)、年份(Not Null)、價格(Not Null)
        db.execSQL(
            "CREATE TABLE cars (" +
                    "brand TEXT PRIMARY KEY NOT NULL, " +
                    "model TEXT NOT NULL, " +
                    "year INTEGER NOT NULL, " +
                    "price REAL NOT NULL)"
        )
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS cars")
        onCreate(db)
    }
}