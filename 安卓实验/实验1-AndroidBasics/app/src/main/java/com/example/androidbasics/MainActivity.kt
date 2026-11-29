package com.example.androidbasics

import android.app.Activity
import android.os.Bundle
import android.util.Log
import android.widget.Button
import android.widget.TextView
import android.widget.Toast

/**
 * 实验1：Android 开发基础
 *
 * 第一个 Android 工程，演示三件事：
 * 1. Activity 的创建与布局加载（setContentView）
 * 2. 通过 findViewById 获取控件并绑定点击事件
 * 3. Activity 生命周期回调的执行顺序，可在 Logcat 中查看（TAG: MainActivity）
 */
class MainActivity : Activity() {

    private var clickCount = 0
    private lateinit var countView: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        Log.d(TAG, "onCreate：界面创建完成")

        countView = findViewById(R.id.tv_count)
        findViewById<Button>(R.id.btn_click).setOnClickListener {
            clickCount++
            countView.text = getString(R.string.click_count, clickCount)
            Toast.makeText(
                this,
                getString(R.string.toast_clicked, clickCount),
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    override fun onStart() {
        super.onStart()
        Log.d(TAG, "onStart：界面开始可见")
    }

    override fun onResume() {
        super.onResume()
        Log.d(TAG, "onResume：界面获得焦点")
    }

    override fun onPause() {
        super.onPause()
        Log.d(TAG, "onPause：界面失去焦点")
    }

    override fun onStop() {
        super.onStop()
        Log.d(TAG, "onStop：界面不可见")
    }

    override fun onDestroy() {
        super.onDestroy()
        Log.d(TAG, "onDestroy：界面销毁")
    }

    override fun onRestart() {
        super.onRestart()
        Log.d(TAG, "onRestart：从后台回到前台")
    }

    private companion object {
        const val TAG = "MainActivity"
    }
}
