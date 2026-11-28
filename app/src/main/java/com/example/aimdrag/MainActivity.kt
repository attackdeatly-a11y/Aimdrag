package com.example.aimdrag
import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.widget.*

class MainActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Запрос разрешения на уведомления для Android 13+
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            requestPermissions(arrayOf(android.Manifest.permission.POST_NOTIFICATIONS), 101)
        }

        val lp = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(60,80,60,80) }
        
        lp.addView(Button(this).apply { 
            text = "1. Разрешить оверлей"
            setOnClickListener { startActivity(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:$packageName"))) } 
        })
        
        lp.addView(Button(this).apply { 
            text = "2. Включить в Спец. возможностях"
            setOnClickListener { startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)) } 
        })
        
        val l1 = TextView(this).apply { text = "Сила тяги: 18 px"; setPadding(0,60,0,0) }
        lp.addView(l1)
        lp.addView(SeekBar(this).apply { max=80; progress=18
            setOnSeekBarChangeListener(object: SeekBar.OnSeekBarChangeListener {
                override fun onProgressChanged(sb: SeekBar?, p: Int, u: Boolean) { 
                    l1.text = "Сила тяги: $p px"
                    getSharedPreferences("aim", MODE_PRIVATE).edit().putFloat("drag_px", p.toFloat()).apply() 
                }
                override fun onStartTrackingTouch(sb: SeekBar?) {}
                override fun onStopTrackingTouch(sb: SeekBar?) {} 
            }) 
        })
        
        val l2 = TextView(this).apply { text = "Удержание: 220 мс" }
        lp.addView(l2)
        lp.addView(SeekBar(this).apply { max=500; progress=220
            setOnSeekBarChangeListener(object: SeekBar.OnSeekBarChangeListener {
                override fun onProgressChanged(sb: SeekBar?, p: Int, u: Boolean) { 
                    l2.text = "Удержание: $p мс"
                    getSharedPreferences("aim", MODE_PRIVATE).edit().putLong("drag_ms", p.toLong()).apply() 
                }
                override fun onStartTrackingTouch(sb: SeekBar?) {}
                override fun onStopTrackingTouch(sb: SeekBar?) {} 
            }) 
        })
        
        lp.addView(Button(this).apply { 
            text = "3. Показать кнопку"
            setOnClickListener { 
                val intent = Intent(this@MainActivity, OverlayService::class.java).setAction("SHOW")
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) startForegroundService(intent) else startService(intent)
            } 
        })
        
        lp.addView(Button(this).apply { 
            text = "Скрыть кнопку"
            setOnClickListener { 
                val intent = Intent(this@MainActivity, OverlayService::class.java).setAction("HIDE")
                startService(intent)
            } 
        })
        
        setContentView(ScrollView(this).apply { addView(lp) })
    }
}
