package com.kenari.kitchentvlauncher

import android.app.Activity
import android.os.Bundle
import android.content.Intent
import android.net.Uri
import android.view.KeyEvent
import android.view.View
import android.webkit.JavascriptInterface
import android.webkit.WebChromeClient
import android.webkit.WebView
import android.webkit.WebViewClient
import org.json.JSONArray
import org.json.JSONObject

class MainActivity : Activity() {
    private lateinit var webView: WebView

    @Suppress("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.decorView.systemUiVisibility =
            (View.SYSTEM_UI_FLAG_FULLSCREEN or View.SYSTEM_UI_FLAG_HIDE_NAVIGATION or
             View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY or View.SYSTEM_UI_FLAG_LAYOUT_STABLE)
        webView = WebView(this)
        webView.isFocusable = true
        webView.isFocusableInTouchMode = true
        webView.requestFocus()
        webView.settings.javaScriptEnabled = true
        webView.settings.domStorageEnabled = true
        webView.settings.allowFileAccess = true
        webView.addJavascriptInterface(LauncherBridge(), "KitchenLauncher")
        webView.webViewClient = object : WebViewClient() {
            override fun shouldOverrideUrlLoading(view: WebView, url: String): Boolean {
                openExternal(url)
                return true
            }
        }
        webView.webChromeClient = WebChromeClient()
        setContentView(webView)
        webView.loadUrl("file:///android_asset/index.html")
    }

    private fun openExternal(value: String) {
        try {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(value))
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            startActivity(intent)
        } catch (_: Exception) { }
    }

    inner class LauncherBridge {
        @JavascriptInterface
        fun getInstalledApps(): String {
            val result = JSONArray()
            val intent = Intent(Intent.ACTION_MAIN, null).addCategory(Intent.CATEGORY_LAUNCHER)
            packageManager.queryIntentActivities(intent, 0)
                .filter { it.activityInfo.packageName != packageName }
                .distinctBy { it.activityInfo.packageName }
                .sortedBy { it.loadLabel(packageManager).toString().lowercase() }
                .forEach { info ->
                    val item = JSONObject()
                    item.put("label", info.loadLabel(packageManager).toString())
                    item.put("packageName", info.activityInfo.packageName)
                    result.put(item)
                }
            return result.toString()
        }

        @JavascriptInterface
        fun launchPackage(packageName: String): Boolean {
            val candidates = if (packageName == "com.amazon.firetv.youtube" ||
                packageName == "com.google.android.youtube.tv") {
                listOf("com.amazon.firetv.youtube", "com.google.android.youtube.tv", "com.google.android.youtube")
            } else listOf(packageName)
            for (candidate in candidates) {
                val intent = packageManager.getLaunchIntentForPackage(candidate) ?: continue
                runOnUiThread {
                    try { startActivity(intent) } catch (_: Exception) { }
                }
                return true
            }
            return false
        }

        @JavascriptInterface
        fun openUrl(url: String) {
            runOnUiThread { openExternal(url) }
        }
    }

    override fun onResume() {
        super.onResume()
        if (::webView.isInitialized) {
            webView.postDelayed({
                webView.evaluateJavascript("if(window.refreshInstalledApps){refreshInstalledApps();}", null)
            }, 500)
        }
    }

    override fun onKeyDown(keyCode: Int, event: KeyEvent?): Boolean {
        if (!::webView.isInitialized) return super.onKeyDown(keyCode, event)
        val jsKey = when (keyCode) {
            KeyEvent.KEYCODE_DPAD_LEFT -> "ArrowLeft"
            KeyEvent.KEYCODE_DPAD_RIGHT -> "ArrowRight"
            KeyEvent.KEYCODE_DPAD_UP -> "ArrowUp"
            KeyEvent.KEYCODE_DPAD_DOWN -> "ArrowDown"
            KeyEvent.KEYCODE_DPAD_CENTER, KeyEvent.KEYCODE_ENTER -> "Enter"
            KeyEvent.KEYCODE_BACK -> "Escape"
            else -> null
        }
        if (jsKey != null) {
            val escaped = JSONObject.quote(jsKey)
            webView.evaluateJavascript(
                "document.dispatchEvent(new KeyboardEvent('keydown',{key:$escaped,bubbles:true,cancelable:true}));",
                null
            )
            if (keyCode == KeyEvent.KEYCODE_BACK) return true
            return true
        }
        return super.onKeyDown(keyCode, event)
    }

    override fun onDestroy() {
        if (::webView.isInitialized) webView.destroy()
        super.onDestroy()
    }
}