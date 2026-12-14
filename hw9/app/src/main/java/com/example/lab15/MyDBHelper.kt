package com.example.lab15

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

class MyDBHelper(
    context: Context,
    name: String = DB_NAME,
    factory: SQLiteDatabase.CursorFactory? = null,
    version: Int = VERSION
) : SQLiteOpenHelper(context, name, factory, version) {

    companion object {
        // 資料庫名稱
        private const val DB_NAME = "myDatabase"

        // 資料庫版本
        private const val VERSION = 2
    }

    // 第一次建立資料庫時執行
    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL("""
            CREATE TABLE myTable(
                brand TEXT PRIMARY KEY NOT NULL,
                model TEXT NOT NULL,
                year INTEGER NOT NULL,
                price INTEGER NOT NULL
            )
        """)
    }

    // 資料庫版本更新時執行
    override fun onUpgrade(
        db: SQLiteDatabase,
        oldVersion: Int,
        newVersion: Int
    ) {
        db.execSQL("DROP TABLE IF EXISTS myTable")
        onCreate(db)
    }
}
