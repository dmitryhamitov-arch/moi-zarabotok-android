package ru.moizarabotok.app

import android.annotation.SuppressLint
import android.content.ContentValues
import android.content.Context
import android.os.Build
import android.os.Bundle
import android.os.Environment
import android.provider.MediaStore
import android.webkit.JavascriptInterface
import android.webkit.WebChromeClient
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Toast
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MainActivity : android.app.Activity() {
    private lateinit var webView: WebView

    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        try {
            window.statusBarColor = android.graphics.Color.rgb(14, 27, 45)
            window.navigationBarColor = android.graphics.Color.rgb(11, 18, 32)

            webView = WebView(this)
            webView.setBackgroundColor(android.graphics.Color.rgb(11, 18, 32))
            webView.settings.javaScriptEnabled = true
            webView.settings.domStorageEnabled = true
            webView.settings.allowFileAccess = true
            webView.settings.allowContentAccess = true
            webView.settings.setSupportZoom(false)
            webView.settings.builtInZoomControls = false
            webView.webViewClient = WebViewClient()
            webView.webChromeClient = WebChromeClient()
            webView.addJavascriptInterface(DownloadBridge(this), "AndroidBridge")
            setContentView(webView)

            if (savedInstanceState == null) {
                val hasIndex = try {
                    assets.open("index.html").close()
                    true
                } catch (_: Exception) {
                    false
                }

                if (hasIndex) {
                    webView.loadUrl("file:///android_asset/index.html")
                } else {
                    webView.loadData(
                        "<html><body style='background:#0b1220;color:#fff;font-family:sans-serif;padding:24px;'><h2>Moi Zarabotok</h2><p>Файл <b>app/src/main/assets/index.html</b> пока не добавлен.</p></body></html>",
                        "text/html",
                        "utf-8"
                    )
                }
            } else {
                webView.restoreState(savedInstanceState)
            }
        } catch (e: Exception) {
            Toast.makeText(this, "Ошибка запуска: ${e.message}", Toast.LENGTH_LONG).show()
        }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        if (::webView.isInitialized) {
            webView.saveState(outState)
        }
        super.onSaveInstanceState(outState)
    }

    @Deprecated("Deprecated in Android API")
    override fun onBackPressed() {
        if (::webView.isInitialized && webView.canGoBack()) {
            webView.goBack()
        } else {
            super.onBackPressed()
        }
    }

    inner class DownloadBridge(private val context: Context) {
        @JavascriptInterface
        fun saveFile(fileName: String, content: String, mimeType: String) {
            try {
                val safeName = fileName.substringAfterLast('/').substringAfterLast('\\')
                    .replace(Regex("[^A-Za-z0-9._-]"), "_")
                    .ifBlank { "export_${SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date())}" }
                val bytes = content.toByteArray(Charsets.UTF_8)
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    val values = ContentValues().apply {
                        put(MediaStore.Downloads.DISPLAY_NAME, safeName)
                        put(MediaStore.Downloads.MIME_TYPE, mimeType.ifBlank { "application/octet-stream" })
                        put(MediaStore.Downloads.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS)
                    }
                    val uri = context.contentResolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values)
                        ?: throw IllegalStateException("Не удалось создать файл")
                    context.contentResolver.openOutputStream(uri)?.use { it.write(bytes) }
                        ?: throw IllegalStateException("Не удалось записать файл")
                } else {
                    val dir = context.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS) ?: context.filesDir
                    File(dir, safeName).writeBytes(bytes)
                }
                runOnUiThread {
                    Toast.makeText(context, "Файл сохранён: $safeName", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                runOnUiThread {
                    Toast.makeText(context, "Ошибка сохранения: ${e.message}", Toast.LENGTH_LONG).show()
                }
            }
        }
    }
}
