package com.kenari.kitchentvlauncher

import android.app.Activity
import android.os.Bundle
import android.content.Intent
import android.net.Uri
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.drawable.Drawable
import android.util.Base64
import android.view.KeyEvent
import android.view.View
import android.webkit.JavascriptInterface
import android.webkit.WebChromeClient
import android.webkit.WebView
import android.webkit.WebViewClient
import org.json.JSONArray
import org.json.JSONObject
import java.io.ByteArrayOutputStream

class MainActivity : Activity() {
    private lateinit var webView: WebView
    private val wallpaperRequest = 4102
    private val customIconRequest = 4103
    private var pendingIconPackage: String? = null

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
        webView.settings.allowContentAccess = true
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
            startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(value)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        } catch (_: Exception) { }
    }

    private fun drawableBase64(drawable: Drawable): String? {
        return try {
            val w = 96
            val h = 96
            val bitmap = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
            val canvas = Canvas(bitmap)
            drawable.setBounds(0, 0, w, h)
            drawable.draw(canvas)
            val stream = ByteArrayOutputStream()
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, stream)
            bitmap.recycle()
            Base64.encodeToString(stream.toByteArray(), Base64.NO_WRAP)
        } catch (_: Exception) { null }
    }

    inner class LauncherBridge {
        @JavascriptInterface
        fun getInstalledApps(): String {
            val result = JSONArray()
            val intent = Intent(Intent.ACTION_MAIN, null).addCategory(Intent.CATEGORY_LAUNCHER)
            val resolved = packageManager.queryIntentActivities(intent, 0)
                .filter { it.activityInfo.packageName != packageName }
                .distinctBy { it.activityInfo.packageName }
                .sortedBy { it.loadLabel(packageManager).toString().lowercase() }
            resolved.forEach { info ->
                val item = JSONObject()
                val pkg = info.activityInfo.packageName
                item.put("label", info.loadLabel(packageManager).toString())
                item.put("packageName", pkg)
                drawableBase64(info.loadIcon(packageManager))?.let { item.put("icon", it) }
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
                val launch = packageManager.getLaunchIntentForPackage(candidate)
                if (launch != null) {
                    runOnUiThread { try { startActivity(launch) } catch (_: Exception) { } }
                    return true
                }
                val query = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER).setPackage(candidate)
                val activity = packageManager.queryIntentActivities(query, 0).firstOrNull()?.activityInfo ?: continue
                val explicit = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
                    .setClassName(activity.packageName, activity.name)
                runOnUiThread { try { startActivity(explicit) } catch (_: Exception) { } }
                return true
            }
            return false
        }

        @JavascriptInterface
        fun openUrl(url: String) { runOnUiThread { openExternal(url) } }

        @JavascriptInterface
        fun chooseWallpaper() {
            runOnUiThread { openImagePicker(wallpaperRequest) }
        }

        @JavascriptInterface
        fun chooseCustomIcon(packageName: String) {
            pendingIconPackage = packageName
            runOnUiThread { openImagePicker(customIconRequest) }
        }

        private fun openImagePicker(requestCode: Int) {
            val intent = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
                addCategory(Intent.CATEGORY_OPENABLE)
                type = "image/*"
            }
            try { startActivityForResult(intent, requestCode) } catch (_: Exception) { }
        }
    }

    @Deprecated("Deprecated in Android")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if ((requestCode != wallpaperRequest && requestCode != customIconRequest) || resultCode != RESULT_OK) return
        val uri = data?.data ?: return
        try { contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION) } catch (_: Exception) { }
        Thread {
            try {
                val input = contentResolver.openInputStream(uri) ?: return@Thread
                val bitmap = android.graphics.BitmapFactory.decodeStream(input)
                input.close()
                val maxSize = if (requestCode == customIconRequest) 256 else 1920
                val ratio = minOf(1f, maxSize.toFloat() / maxOf(bitmap.width, bitmap.height))
                val scaled = Bitmap.createScaledBitmap(bitmap, (bitmap.width * ratio).toInt().coerceAtLeast(1), (bitmap.height * ratio).toInt().coerceAtLeast(1), true)
                val out = ByteArrayOutputStream()
                scaled.compress(if (requestCode == customIconRequest) Bitmap.CompressFormat.PNG else Bitmap.CompressFormat.JPEG, 88, out)
                bitmap.recycle()
                scaled.recycle()
                val encoded = Base64.encodeToString(out.toByteArray(), Base64.NO_WRAP)
                runOnUiThread {
                    if (requestCode == wallpaperRequest) {
                        webView.evaluateJavascript("setWallpaper('data:image/jpeg;base64,$encoded')", null)
                    } else {
                        val pkg = pendingIconPackage ?: return@runOnUiThread
                        pendingIconPackage = null
                        webView.evaluateJavascript("setCustomIcon(${JSONObject.quote(pkg)},'data:image/png;base64,$encoded')", null)
                    }
                }
            } catch (_: Exception) { }
        }.start()
    }

    override fun onResume() {
        super.onResume()
        if (::webView.isInitialized) webView.postDelayed({
            webView.evaluateJavascript("if(window.refreshInstalledApps){refreshInstalledApps();}", null)
        }, 500)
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
            webView.evaluateJavascript("document.dispatchEvent(new KeyboardEvent('keydown',{key:${JSONObject.quote(jsKey)},bubbles:true,cancelable:true}));", null)
            return true
        }
        return super.onKeyDown(keyCode, event)
    }

    override fun onDestroy() {
        if (::webView.isInitialized) webView.destroy()
        super.onDestroy()
    }
}