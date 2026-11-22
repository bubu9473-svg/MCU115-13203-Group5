 package com.example.myapplication7

 import android.content.BroadcastReceiver
 import android.content.Context
 import android.content.Intent
 import android.content.IntentFilter
 import android.graphics.Color
 import android.os.Build
 import android.os.Bundle
 import android.widget.Button
 import android.widget.TextView
 import androidx.appcompat.app.AppCompatActivity

 class MainActivity : AppCompatActivity() {

     private lateinit var tvStatus: TextView
     private lateinit var tvTimer: TextView
     private lateinit var btnStart: Button
     private lateinit var btnStop: Button

     // 動態廣播接收器：接收 TimerService 每秒傳來的剩餘秒數
     private val timerReceiver = object : BroadcastReceiver() {
         override fun onReceive(context: Context?, intent: Intent?) {
             val remaining = intent?.getIntExtra("REMAINING", 0) ?: 0
             val mins = remaining / 60
             val secs = remaining % 60
             tvTimer.text = String.format("%02d:%02d", mins, secs)
         }
     }

     override fun onCreate(savedInstanceState: Bundle?) {
         super.onCreate(savedInstanceState)
         setContentView(R.layout.activity_main)

         tvStatus = findViewById(R.id.tvStatus)
         tvTimer = findViewById(R.id.tvTimer)
         btnStart = findViewById(R.id.btnStart)
         btnStop = findViewById(R.id.btnStop)

         // 註冊自訂廣播 TIMER_UPDATE (相容 Android 13+ 安全性規範)
         val filter = IntentFilter("TIMER_UPDATE")
         androidx.core.content.ContextCompat.registerReceiver(
             this,
             timerReceiver,
             filter,
             androidx.core.content.ContextCompat.RECEIVER_NOT_EXPORTED
         )


         // 點擊 Start Focus 啟動服務
         btnStart.setOnClickListener {
             tvStatus.text = "Focusing..."
             tvStatus.setTextColor(Color.parseColor("#D32F2F"))
             btnStart.isEnabled = false
             btnStart.alpha = 0.5f

             val serviceIntent = Intent(this, TimerService::class.java).apply {
                 // 提示：若要快速測試跳轉完成畫面，可將下方 25 * 60 暫時改成 5 (代表 5 秒)
                 putExtra("DURATION", 25 * 60)
             }
             startService(serviceIntent)
         }

         // 點擊 STOP 停止服務並重置
         btnStop.setOnClickListener {
             stopService(Intent(this, TimerService::class.java))
             tvStatus.text = "Ready to Focus"
             tvStatus.setTextColor(Color.parseColor("#4CAF50"))
             tvTimer.text = "00:00"
             btnStart.isEnabled = true
             btnStart.alpha = 1.0f
         }
     }

     override fun onDestroy() {
         super.onDestroy()
         unregisterReceiver(timerReceiver)
     }
 }