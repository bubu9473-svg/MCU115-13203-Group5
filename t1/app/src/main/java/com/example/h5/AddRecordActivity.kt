package com.example.h5

import android.app.Activity
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Spinner
import android.widget.ArrayAdapter
import android.widget.Toast
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class AddRecordActivity : Activity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_add_record)

        val db = DatabaseHelper(this)

        val spType = findViewById<Spinner>(R.id.spType)
        val etAmount = findViewById<EditText>(R.id.etAmount)
        val etCategory = findViewById<EditText>(R.id.etCategory)
        val etNote = findViewById<EditText>(R.id.etNote)

        val btnSave = findViewById<Button>(R.id.btnSave)
        val btnBack = findViewById<Button>(R.id.btnBack)

        val account = intent.getStringExtra("account") ?: ""

        // 設定收入和支出的下拉選單
        val types = arrayOf("收入", "支出")

        val adapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_item,
            types
        )

        adapter.setDropDownViewResource(
            android.R.layout.simple_spinner_dropdown_item
        )

        spType.adapter = adapter

        btnSave.setOnClickListener {

            val type = spType.selectedItem.toString()
            val amountText = etAmount.text.toString()
            val category = etCategory.text.toString()
            val note = etNote.text.toString()

            if (amountText == "" || category == "") {

                Toast.makeText(this, "請輸入金額和類別", Toast.LENGTH_SHORT).show()

            } else {

                val amount = amountText.toDoubleOrNull()

                if (amount == null || amount <= 0) {

                    Toast.makeText(this, "請輸入正確的金額", Toast.LENGTH_SHORT).show()

                } else {

                    val date = SimpleDateFormat(
                        "yyyy-MM-dd HH:mm",
                        Locale.getDefault()
                    ).format(Date())

                    val result = db.addRecord(
                        account,
                        type,
                        amount,
                        category,
                        note,
                        date
                    )

                    if (result) {
                        Toast.makeText(this, "記帳成功！", Toast.LENGTH_SHORT).show()
                        finish()
                    } else {
                        Toast.makeText(this, "儲存失敗", Toast.LENGTH_SHORT).show()
                    }
                }
            }
        }

        btnBack.setOnClickListener {
            finish()
        }
    }
}