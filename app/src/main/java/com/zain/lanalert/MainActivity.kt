package com.zain.lanalert

import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val ipInput = EditText(this).apply {
            hint = "ws://192.168.1.10:8765"
        }

        val overlayBtn = Button(this).apply {
            text = "Allow Overlay Permission"
            setOnClickListener {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M && !Settings.canDrawOverlays(this@MainActivity)) {
                    val intent = Intent(
                        Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                        Uri.parse("package:$packageName")
                    )
                    startActivity(intent)
                }
            }
        }

        val startBtn = Button(this).apply {
            text = "Start Service"
            setOnClickListener {
                val url = ipInput.text.toString().trim().ifEmpty { "ws://192.168.1.10:8765" }
                val intent = Intent(this@MainActivity, AlertService::class.java).apply {
                    putExtra("WS_URL", url)
                }
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    startForegroundService(intent)
                } else {
                    startService(intent)
                }
            }
        }

        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(40, 80, 40, 40)
            addView(ipInput)
            addView(overlayBtn)
            addView(startBtn)
        }

        setContentView(layout)
    }
}

