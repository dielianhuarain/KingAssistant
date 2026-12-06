package com.example.kingassistant

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast

class MainActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(40, 56, 40, 40)
            setBackgroundColor(0xFF101522.toInt())
        }
        val title = TextView(this).apply {
            text = "王者助手 · 悬浮球"
            textSize = 25f
            setTextColor(0xFFFFFFFF.toInt())
        }
        val desc = TextView(this).apply {
            text = "黑色电竞风迷你悬浮球\n提供手动计时、技能记录、英雄资料速查和战术笔记。不会读取、修改游戏数据。"
            textSize = 15f
            setTextColor(0xFFB8C2D8.toInt())
            setPadding(0, 24, 0, 28)
        }
        val start = Button(this).apply {
            text = "开启悬浮球"
            setOnClickListener { enableOverlay() }
        }
        val stop = Button(this).apply {
            text = "关闭悬浮球"
            setOnClickListener { stopService(Intent(this@MainActivity, OverlayService::class.java)) }
        }
        layout.addView(title)
        layout.addView(desc)
        layout.addView(start)
        layout.addView(stop)
        setContentView(layout)
    }

    private fun enableOverlay() {
        if (!Settings.canDrawOverlays(this)) {
            val intent = Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:$packageName"))
            startActivity(intent)
            Toast.makeText(this, "请允许“王者助手”显示在其他应用上层，然后返回并再次点击开启", Toast.LENGTH_LONG).show()
            return
        }
        if (Build.VERSION.SDK_INT >= 33 &&
            checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != android.content.pm.PackageManager.PERMISSION_GRANTED) {
            requestPermissions(arrayOf(Manifest.permission.POST_NOTIFICATIONS), 100)
            return
        }
        startOverlayService()
    }

    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == 100) startOverlayService()
    }

    override fun onResume() {
        super.onResume()
        if (Settings.canDrawOverlays(this) && OverlayService.shouldStartAfterPermission) {
            OverlayService.shouldStartAfterPermission = false
            startOverlayService()
        }
    }

    private fun startOverlayService() {
        val intent = Intent(this, OverlayService::class.java)
        if (Build.VERSION.SDK_INT >= 26) startForegroundService(intent) else startService(intent)
        Toast.makeText(this, "悬浮球已启动", Toast.LENGTH_SHORT).show()
    }
}
