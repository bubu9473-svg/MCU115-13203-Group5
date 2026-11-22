package com.example.myapplication7

import android.app.Service
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.IBinder
import android.widget.Toast
import kotlin.concurrent.thread

class TimerService : Service() {

    private var isRunning = false
    private var remainingSeconds = 25 * 60 // 預設 25 分鐘 (1500 秒)

    // 系統廣播接收器：監聽使用者在專注期間開啟螢幕
    private val systemReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            if (intent?.action == Intent.ACTION_SCREEN_ON) {
                val minsLeft = (remainingSeconds + 59) / 60
                Toast.makeText(
                    context,
                    "Focus Reminder: $minsLeft mins remaining!",
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }

    override fun onCreate() {
        super.onCreate()
        // 動態註冊系統螢幕開啟與耳機插拔廣播
        val filter = IntentFilter().apply {
            addAction(Intent.ACTION_SCREEN_ON)
            addAction(Intent.ACTION_HEADSET_PLUG)
        }
        registerReceiver(systemReceiver, filter)
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (!isRunning) {
            isRunning = true
            remainingSeconds = intent?.getIntExtra("DURATION", 25 * 60) ?: (25 * 60)

            // 啟動背景執行緒每秒倒數
            thread {
                while (isRunning && remainingSeconds > 0) {
                    // 發送自訂廣播通知 MainActivity 更新秒數
                    val updateIntent = Intent("TIMER_UPDATE")
                    updateIntent.setPackage(packageName)
                    updateIntent.putExtra("REMAINING", remainingSeconds)
                    sendBroadcast(updateIntent)

                    Thread.sleep(1000)
                    remainingSeconds--
                }

                // 倒數歸零時的處理
                if (isRunning && remainingSeconds <= 0) {
                    val finishIntent = Intent(this, FinishActivity::class.java).apply {
                        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    }
                    startActivity(finishIntent)
                    stopSelf()
                }
            }
        }
        return START_NOT_STICKY
    }

    override fun onDestroy() {
        super.onDestroy()
        isRunning = false
        unregisterReceiver(systemReceiver)
    }

    override fun onBind(intent: Intent?): IBinder? = null
}