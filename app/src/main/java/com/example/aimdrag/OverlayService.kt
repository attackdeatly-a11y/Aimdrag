package com.example.aimdrag
import android.app.*
import android.content.Intent
import android.graphics.Color
import android.graphics.PixelFormat
import android.os.Build
import android.os.IBinder
import android.view.*

class OverlayService : Service() {
    private lateinit var wm: WindowManager
    private var view: View? = null
    private var params: WindowManager.LayoutParams? = null
    private var dragPx: Float = 18f
    private var dragMs: Long = 220L

    override fun onCreate() {
        super.onCreate()
        wm = getSystemService(WINDOW_SERVICE) as WindowManager
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            (getSystemService(NOTIFICATION_SERVICE) as NotificationManager)
                .createNotificationChannel(NotificationChannel("aim", "AimDrag", NotificationManager.IMPORTANCE_LOW))
        }
        val notif = Notification.Builder(this, "aim")
            .setContentTitle("AimDrag")
            .setSmallIcon(android.R.drawable.ic_menu_compass)
            .build()
        startForeground(1, notif)
    }

    override fun onStartCommand(i: Intent?, f: Int, s: Int): Int {
        val sp = getSharedPreferences("aim", MODE_PRIVATE)
        dragPx = sp.getFloat("drag_px", 18f)
        dragMs = sp.getLong("drag_ms", 220L)
        when (i?.action) { 
            "SHOW" -> show()
            "HIDE" -> hide() 
        }
        return START_STICKY
    }

    private fun show() {
        if (view != null) return
        val tv = View(this).apply { setBackgroundColor(Color.argb(130, 220, 40, 40)) }
        val type = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O)
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY 
        else 
            WindowManager.LayoutParams.TYPE_PHONE
            
        params = WindowManager.LayoutParams(160, 160, type,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE 
            or WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS
            or WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL, // Разрешает играть вокруг кнопки
            PixelFormat.TRANSLUCENT).apply { gravity = Gravity.START or Gravity.TOP; x=300; y=1200 }
            
        var ix=0; var iy=0; var tx=0f; var ty=0f
        
        tv.setOnTouchListener { v, e ->
            when (e.action) {
                MotionEvent.ACTION_DOWN -> { 
                    ix=params!!.x; iy=params!!.y; tx=e.rawX; ty=e.rawY
                    // Выстрел делаем сразу
                    DragAccessibilityService.instance?.tapAndDrag(e.rawX, e.rawY, dragPx, dragMs)
                    true // true заставляет систему следить за пальцем дальше
                }
                MotionEvent.ACTION_MOVE -> { 
                    params!!.x=ix+(e.rawX-tx).toInt()
                    params!!.y=iy+(e.rawY-ty).toInt()
                    wm.updateViewLayout(v, params)
                    true 
                }
                MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                    true 
                }
                else -> false
            }
        }
        view=tv
        wm.addView(tv, params)
    }
    
    private fun hide() { 
        if (view != null) { wm.removeView(view); view = null } 
    }
    override fun onBind(intent: Intent?): IBinder? = null
}
