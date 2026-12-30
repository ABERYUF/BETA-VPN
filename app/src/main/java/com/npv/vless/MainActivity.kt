package com.npv.vless

import android.app.Activity
import android.content.Intent
import android.net.VpnService
import android.os.Build
import android.os.Bundle
import android.webkit.JavascriptInterface
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Toast

class MainActivity : Activity() {
    private var pendingConfigJson: String? = null
    private lateinit var webView: WebView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        webView = WebView(this)
        webView.settings.javaScriptEnabled = true
        webView.settings.domStorageEnabled = true
        webView.settings.databaseEnabled = true
        webView.webViewClient = WebViewClient()
        webView.addJavascriptInterface(VpnBridge(), "AndroidVPN")
        webView.loadUrl("file:///android_asset/index.html")
        setContentView(webView)
    }

    inner class VpnBridge {
        @JavascriptInterface
        fun connect(xrayConfigJson: String) {
            runOnUiThread {
                pendingConfigJson = xrayConfigJson
                val prepareIntent = VpnService.prepare(this@MainActivity)
                if (prepareIntent != null) {
                    startActivityForResult(prepareIntent, 1001)
                } else {
                    startVpnService(xrayConfigJson)
                }
            }
        }

        @JavascriptInterface
        fun disconnect() {
            runOnUiThread {
                val intent = Intent(this@MainActivity, VlessVpnService::class.java).apply {
                    action = "STOP"
                }
                startService(intent)
                Toast.makeText(this@MainActivity, "VPN Disconnected", Toast.LENGTH_SHORT).show()
            }
        }
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == 1001 && resultCode == RESULT_OK) {
            pendingConfigJson?.let { startVpnService(it) }
        }
    }

    private fun startVpnService(configJson: String) {
        val intent = Intent(this, VlessVpnService::class.java).apply {
            action = "START"
            putExtra("CONFIG_JSON", configJson)
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            startForegroundService(intent)
        } else {
            startService(intent)
        }
        Toast.makeText(this, "VPN Connecting...", Toast.LENGTH_SHORT).show()
    }

    override fun onBackPressed() {
        if (webView.canGoBack()) {
            webView.goBack()
        } else {
            super.onBackPressed()
        }
    }
}
