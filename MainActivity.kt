package com.doodhkhata.app

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import android.webkit.PermissionRequest
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.OnBackPressedCallback
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat

class MainActivity : AppCompatActivity() {

    private lateinit var webView: WebView
    private var pageLoaded = false
    private var pendingWidgetAction: String? = null

    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        ensureAudioPermission()
        pendingWidgetAction = intent?.getStringExtra(EXTRA_WIDGET_ACTION)

        webView = findViewById(R.id.dairyWebView)
        webView.settings.apply {
            javaScriptEnabled = true
            domStorageEnabled = true
            databaseEnabled = true
            allowFileAccess = true
            mediaPlaybackRequiresUserGesture = false
            cacheMode = WebSettings.LOAD_DEFAULT
        }

        webView.addJavascriptInterface(DairyBridge(this), "AndroidBridge")

        webView.webChromeClient = object : WebChromeClient() {
            override fun onPermissionRequest(request: PermissionRequest?) {
                runOnUiThread {
                    request?.grant(request.resources)
                }
            }
        }

        webView.webViewClient = object : WebViewClient() {
            override fun shouldOverrideUrlLoading(
                view: WebView?,
                request: WebResourceRequest?
            ): Boolean {
                val url = request?.url?.toString() ?: return false
                if (url.startsWith("https://wa.me/") || url.startsWith("whatsapp:") || url.startsWith("tel:")) {
                    try {
                        startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
                    } catch (_: Exception) {}
                    return true
                }
                return false
            }

            override fun onPageFinished(view: WebView?, url: String?) {
                super.onPageFinished(view, url)
                pageLoaded = true
                flushPendingWidgetActions()
            }
        }

        webView.loadUrl("file:///android_asset/doodh_khata.html")

        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                if (webView.canGoBack()) {
                    webView.goBack()
                } else {
                    finish()
                }
            }
        })
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        val action = intent.getStringExtra(EXTRA_WIDGET_ACTION)
        if (!action.isNullOrBlank()) {
            pendingWidgetAction = action
            if (pageLoaded) {
                flushPendingWidgetActions()
            }
        }
    }

    override fun onResume() {
        super.onResume()
        if (pageLoaded) {
            flushPendingWidgetActions()
        }
    }

    private fun flushPendingWidgetActions() {
        val prefs = getSharedPreferences(DairyBridge.PREFS_NAME, Context.MODE_PRIVATE)
        if (prefs.getBoolean(DairyBridge.KEY_PENDING_MARK_ALL, false)) {
            prefs.edit().putBoolean(DairyBridge.KEY_PENDING_MARK_ALL, false).apply()
            webView.evaluateJavascript("window.doodhKhataWidgetAction && window.doodhKhataWidgetAction('MARK_ALL_PRESENT');", null)
        }

        pendingWidgetAction?.let { act ->
            pendingWidgetAction = null
            val safe = act.replace("'", "")
            webView.evaluateJavascript("window.doodhKhataWidgetAction && window.doodhKhataWidgetAction('$safe');", null)
        }
    }

    private fun ensureAudioPermission() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO)
            != PackageManager.PERMISSION_GRANTED
        ) {
            ActivityCompat.requestPermissions(this, arrayOf(Manifest.permission.RECORD_AUDIO), 1001)
        }
    }

    companion object {
        const val EXTRA_WIDGET_ACTION = "extra_widget_action"
    }
}
