package com.npv.vless

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Intent
import android.net.VpnService
import android.os.Build
import android.os.ParcelFileDescriptor
import android.util.Log

class VlessVpnService : VpnService() {
    private var vpnInterface: ParcelFileDescriptor? = null
    private var isRunning = false

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            "STOP" -> stopVpn()
            "START" -> {
                val configJson = intent.getStringExtra("CONFIG_JSON") ?: return START_NOT_STICKY
                startForegroundNotification()
                startVpn(configJson)
            }
        }
        return START_STICKY
    }

    private fun startVpn(configJson: String) {
        if (isRunning) stopVpn()
        try {
            vpnInterface = Builder()
                .setSession("NPV VLESS")
                .addAddress("10.0.0.2", 24)
                .addRoute("0.0.0.0", 0)
                .addDnsServer("1.1.1.1")
                .addDnsServer("8.8.8.8")
                .setMtu(1500)
                .establish()

            isRunning = true
            // When libv2ray.aar is added to app/libs/, initialize Libv2ray here:
            // val v2rayPoint = Libv2ray.newV2RayPoint(...)
            Log.d("NPV_VLESS", "TUN interface established with config length: ${configJson.length}")
        } catch (e: Exception) {
            Log.e("NPV_VLESS", "Failed to start VPN", e)
            stopVpn()
        }
    }

    private fun stopVpn() {
        try {
            vpnInterface?.close()
            vpnInterface = null
            isRunning = false
        } catch (_: Exception) {}
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            stopForeground(STOP_FOREGROUND_REMOVE)
        } else {
            @Suppress("DEPRECATION")
            stopForeground(true)
        }
        stopSelf()
    }

    private fun startForegroundNotification() {
        val channelId = "npv_vless_channel"
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(channelId, "NPV VLESS Status", NotificationManager.IMPORTANCE_LOW)
            getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
            val notification = Notification.Builder(this, channelId)
                .setContentTitle("NPV VLESS")
                .setContentText("Connected")
                .setSmallIcon(android.R.drawable.ic_lock_lock)
                .build()
            startForeground(1, notification)
        }
    }

    override fun onDestroy() {
        stopVpn()
        super.onDestroy()
    }
}
