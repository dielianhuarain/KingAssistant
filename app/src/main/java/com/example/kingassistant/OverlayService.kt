package com.example.kingassistant

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Intent
import android.graphics.Color
import android.graphics.PixelFormat
import android.graphics.drawable.GradientDrawable
import android.os.Build
import android.os.IBinder
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.WindowManager
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import android.os.Handler
import android.os.Looper

class OverlayService : Service() {
    private lateinit var wm: WindowManager
    private var bubble: TextView? = null
    private var panel: LinearLayout? = null
    private var expanded = false
    private var timerRunning = false
    private var seconds = 0
    private val handler = Handler(Looper.getMainLooper())
    private val tick = object : Runnable {
        override fun run() {
            if (timerRunning) {
                seconds++
                updateTimerLabel()
                handler.postDelayed(this, 1000)
            }
        }
    }
    private var timerLabel: TextView? = null

    override fun onCreate() {
        super.onCreate()
        createChannel()
        startForeground(7, buildNotification())
        wm = getSystemService(WINDOW_SERVICE) as WindowManager
        addBubble()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int = START_STICKY

    private fun createChannel() {
        if (Build.VERSION.SDK_INT >= 26) {
            val channel = NotificationChannel("overlay", "悬浮助手", NotificationManager.IMPORTANCE_LOW)
            getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
        }
    }

    private fun buildNotification(): Notification {
        val builder = if (Build.VERSION.SDK_INT >= 26) Notification.Builder(this, "overlay") else Notification.Builder(this)
        return builder.setContentTitle("王者助手正在运行")
            .setContentText("点击应用内的关闭按钮可结束悬浮球")
            .setSmallIcon(android.R.drawable.ic_menu_info_details)
            .build()
    }

    private fun params(width: Int, height: Int): WindowManager.LayoutParams {
        return WindowManager.LayoutParams(
            width, height, WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT
        ).apply { gravity = Gravity.TOP or Gravity.START; x = 24; y = 220 }
    }

    private fun addBubble() {
        bubble = TextView(this).apply {
            text = "王"
            textSize = 19f
            gravity = Gravity.CENTER
            setTextColor(Color.WHITE)
            background = shape(0xFF171D2B.toInt(), 0xFF36C5F0.toInt(), 3f)
            elevation = 12f
            setOnClickListener { togglePanel() }
            setOnTouchListener(DragTouchListener(this@OverlayService) { x, y ->
                (layoutParams as? WindowManager.LayoutParams)?.let { lp ->
                    lp.x = x; lp.y = y
                    wm.updateViewLayout(this, lp)
                }
            })
        }
        wm.addView(bubble, params(dp(54), dp(54)))
    }

    private fun togglePanel() {
        if (expanded) {
            panel?.let { wm.removeView(it) }
            panel = null
            expanded = false
        } else {
            showPanel()
        }
    }

    private fun showPanel() {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(14), dp(12), dp(14), dp(12))
            background = shape(0xF2171D2B.toInt(), 0xFF36C5F0.toInt(), 14f)
            elevation = 18f
        }
        val head = TextView(this).apply {
            text = "KING ASSISTANT     ×"
            textSize = 14f
            setTextColor(Color.WHITE)
            setPadding(0, 0, 0, dp(10))
            setOnClickListener { togglePanel() }
        }
        root.addView(head)
        timerLabel = TextView(this).apply {
            text = "对局计时：00:00"
            textSize = 17f
            setTextColor(0xFF65D9FF.toInt())
            setPadding(0, dp(4), 0, dp(10))
        }
        root.addView(timerLabel)
        addAction(root, "开始 / 暂停计时") {
            timerRunning = !timerRunning
            if (timerRunning) handler.post(tick) else handler.removeCallbacks(tick)
            Toast.makeText(this, if (timerRunning) "计时开始" else "计时暂停", Toast.LENGTH_SHORT).show()
        }
        addAction(root, "重置计时") {
            timerRunning = false; handler.removeCallbacks(tick); seconds = 0; updateTimerLabel()
        }
        addAction(root, "技能冷却手动记录（60 秒）") {
            Toast.makeText(this, "已手动记录一次技能时间：60 秒参考计时", Toast.LENGTH_SHORT).show()
        }
        addAction(root, "英雄资料 / 出装提示") {
            Toast.makeText(this, "可在后续版本加入离线英雄资料库", Toast.LENGTH_LONG).show()
        }
        addAction(root, "战术笔记") {
            Toast.makeText(this, "战术笔记功能将在后续版本加入", Toast.LENGTH_SHORT).show()
        }
        val lp = params(dp(230), WindowManager.LayoutParams.WRAP_CONTENT).apply {
            x = 90; y = 220
        }
        panel = root
        wm.addView(root, lp)
        expanded = true
    }

    private fun addAction(root: LinearLayout, label: String, action: () -> Unit) {
        val item = TextView(this).apply {
            text = label
            textSize = 13f
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(10), dp(11), dp(10), dp(11))
            background = shape(0xFF293449.toInt(), 0xFF465675.toInt(), 8f)
            setOnClickListener { action() }
        }
        val gap = View(this).apply { layoutParams = LinearLayout.LayoutParams(1, dp(7)) }
        root.addView(item)
        root.addView(gap)
    }

    private fun updateTimerLabel() {
        val m = seconds / 60
        val s = seconds % 60
        timerLabel?.text = "对局计时：%02d:%02d".format(m, s)
    }

    private fun shape(color: Int, stroke: Int, radius: Float) = GradientDrawable().apply {
        setColor(color); setCornerRadius(dp(radius.toInt()).toFloat()); setStroke(dp(1), stroke)
    }

    private fun dp(v: Int) = (v * resources.displayMetrics.density).toInt()
    private fun dp(v: Float) = (v * resources.displayMetrics.density).toInt()

    override fun onDestroy() {
        handler.removeCallbacksAndMessages(null)
        bubble?.let { runCatching { wm.removeView(it) } }
        panel?.let { runCatching { wm.removeView(it) } }
        super.onDestroy()
    }
    override fun onBind(intent: Intent?): IBinder? = null

    companion object { var shouldStartAfterPermission = false }
}

private class DragTouchListener(
    private val service: OverlayService,
    private val move: (Int, Int) -> Unit
) : View.OnTouchListener {
    private var startX = 0
    private var startY = 0
    private var touchX = 0f
    private var touchY = 0f
    private var moved = false
    override fun onTouch(v: View, event: MotionEvent): Boolean {
        val lp = v.layoutParams as WindowManager.LayoutParams
        when (event.action) {
            MotionEvent.ACTION_DOWN -> {
                startX = lp.x; startY = lp.y; touchX = event.rawX; touchY = event.rawY; moved = false
                return true
            }
            MotionEvent.ACTION_MOVE -> {
                val dx = (event.rawX - touchX).toInt()
                val dy = (event.rawY - touchY).toInt()
                if (kotlin.math.abs(dx) + kotlin.math.abs(dy) > 8) moved = true
                move(startX + dx, startY + dy)
                return true
            }
            MotionEvent.ACTION_UP -> {
                if (!moved) v.performClick()
                return true
            }
        }
        return false
    }
}
