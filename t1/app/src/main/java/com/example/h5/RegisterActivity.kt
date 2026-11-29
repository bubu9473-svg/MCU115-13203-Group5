package com.example.h5

import android.app.Activity
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast

class RegisterActivity : Activity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_register)

        val db = DatabaseHelper(this)

        val etAccount = findViewById<EditText>(R.id.etRegisterAccount)
        val etPassword = findViewById<EditText>(R.id.etRegisterPassword)
        val etConfirmPassword = findViewById<EditText>(R.id.etConfirmPassword)

        val btnRegister = findViewById<Button>(R.id.btnCreateAccount)
        val btnBack = findViewById<Button>(R.id.btnBack)

        btnRegister.setOnClickListener {

            val account = etAccount.text.toString()
            val password = etPassword.text.toString()
            val confirmPassword = etConfirmPassword.text.toString()

            if (account == "" || password == "" || confirmPassword == "") {

                Toast.makeText(this, "請填寫完整資料", Toast.LENGTH_SHORT).show()

            } else if (password != confirmPassword) {

                Toast.makeText(this, "兩次輸入的密碼不相同", Toast.LENGTH_SHORT).show()

            } else if (db.checkAccount(account)) {

                Toast.makeText(this, "這個帳號已經被註冊", Toast.LENGTH_SHORT).show()

            } else {

                val result = db.addUser(account, password)

                if (result) {
                    Toast.makeText(this, "註冊成功！", Toast.LENGTH_SHORT).show()
                    finish()
                } else {
                    Toast.makeText(this, "註冊失敗", Toast.LENGTH_SHORT).show()
                }
            }
        }

        btnBack.setOnClickListener {
            finish()
        }
    }
}