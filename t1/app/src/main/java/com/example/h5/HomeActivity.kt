
package com.example.h5

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import java.util.Locale

class HomeActivity : Activity() {

    private lateinit var tvAccount: TextView
    private lateinit var tvBalance: TextView
    private lateinit var tvIncome: TextView
    private lateinit var tvExpense: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_home)

        tvAccount = findViewById(R.id.tvAccount)
        tvBalance = findViewById(R.id.tvBalance)
        tvIncome = findViewById(R.id.tvIncome)
        tvExpense = findViewById(R.id.tvExpense)

        val btnAdd = findViewById<Button>(R.id.btnAdd)
        val btnHistory = findViewById<Button>(R.id.btnHistory)
        val btnStatistics = findViewById<Button>(R.id.btnStatistics)
        val btnFeedback = findViewById<Button>(R.id.btnFeedback)
        val btnLogout = findViewById<Button>(R.id.btnLogout)

        val account = intent.getStringExtra("account") ?: ""

        tvAccount.text = "歡迎使用，$account"

        btnAdd.setOnClickListener {
            val intent = Intent(this, AddRecordActivity::class.java)
            intent.putExtra("account", account)
            startActivity(intent)
        }

        btnHistory.setOnClickListener {
            val intent = Intent(this, HistoryActivity::class.java)
            intent.putExtra("account", account)
            startActivity(intent)
        }

        btnStatistics.setOnClickListener {
            val intent = Intent(this, StatisticsActivity::class.java)
            intent.putExtra("account", account)
            startActivity(intent)
        }

        btnFeedback.setOnClickListener {
            android.widget.Toast.makeText(
                this, "意見回饋功能", android.widget.Toast.LENGTH_SHORT
            ).show()
        }

        btnLogout.setOnClickListener {
            finish()
        }
    }

    override fun onResume() {
        super.onResume()

        val account = intent.getStringExtra("account") ?: ""
        val db = DatabaseHelper(this)

        val income = db.getTotal(account, "收入")
        val expense = db.getTotal(account, "支出")
        val balance = income - expense

        tvIncome.text = "累計收入\n$ ${
            String.format(Locale.getDefault(), "%.2f", income)
        }"

        tvExpense.text = "累計支出\n$ ${
            String.format(Locale.getDefault(), "%.2f", expense)
        }"

        tvBalance.text = "$ ${
            String.format(Locale.getDefault(), "%.2f", balance)
        }"
    }
}
