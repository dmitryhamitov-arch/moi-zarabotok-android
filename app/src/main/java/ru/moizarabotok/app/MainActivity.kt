package ru.moizarabotok.app

import android.app.Activity
import android.os.Bundle
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Toast

class MainActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        Thread.setDefaultUncaughtExceptionHandler { _, throwable ->
            runOnUiThread {
                val msg = "${throwable.javaClass.simpleName}: ${throwable.message ?: "без описания"}"
                Toast.makeText(applicationContext, msg, Toast.LENGTH_LONG).show()
            }
        }

        try {
            val webView = WebView(this)
            webView.settings.javaScriptEnabled = true
            webView.settings.domStorageEnabled = true
            webView.webViewClient = WebViewClient()
            setContentView(webView)
            webView.loadUrl("file:///android_asset/index.html")
        } catch (t: Throwable) {
            val msg = "${t.javaClass.simpleName}: ${t.message ?: "ошибка запуска"}"
            Toast.makeText(this, msg, Toast.LENGTH_LONG).show()
        }
    }
}
