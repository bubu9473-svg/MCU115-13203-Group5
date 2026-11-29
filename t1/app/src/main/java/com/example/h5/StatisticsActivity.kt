
package com.example.h5

import android.app.Activity
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import java.util.Locale

class StatisticsActivity : Activity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_statistics)

        val tvIncome = findViewById<TextView>(R.id.tvStatisticsIncome)
        val tvExpense = findViewById<TextView>(R.id.tvStatisticsExpense)
        val tvBalance = findViewById<TextView>(R.id.tvStatisticsBalance)
        val tvIncomeCategory = findViewById<TextView>(R.id.tvIncomeCategory)
        val tvExpenseCategory = findViewById<TextView>(R.id.tvExpenseCategory)

        val btnBack = findViewById<Button>(R.id.btnBack)

        val account = intent.getStringExtra("account") ?: ""

        val db = DatabaseHelper(this)

        val income = db.getTotal(account, "收入")
        val expense = db.getTotal(account, "支出")
        val balance = income - expense

        tvIncome.text = "$ " + String.format(Locale.getDefault(), "%.2f", income)
        tvExpense.text = "$ " + String.format(Locale.getDefault(), "%.2f", expense)
        tvBalance.text = "$ " + String.format(Locale.getDefault(), "%.2f", balance)

        val incomeList = db.getCategorySummary(account, "收入")
        val expenseList = db.getCategorySummary(account, "支出")

        if (incomeList.isEmpty()) {
            tvIncomeCategory.text = "目前沒有收入紀錄"
        } else {
            tvIncomeCategory.text = incomeList.joinToString("\n")
        }

        if (expenseList.isEmpty()) {
            tvExpenseCategory.text = "目前沒有支出紀錄"
        } else {
            tvExpenseCategory.text = expenseList.joinToString("\n")
        }

        btnBack.setOnClickListener {
            finish()
        }
    }
}
