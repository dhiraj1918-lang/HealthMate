package com.healthmate.app

import android.app.Activity
import android.os.Bundle
import android.webkit.WebView
import android.webkit.WebViewClient
import android.webkit.JavascriptInterface
import android.widget.Toast
import java.io.File
import java.net.URL
import java.net.HttpURLConnection

class MainActivity : Activity() {
    private lateinit var web: WebView
    private val latestHtmlUrl = "https://raw.githubusercontent.com/dhiraj1918-lang/HealthMate/main/app/src/main/assets/index.html"

    inner class UpdateBridge {
        @JavascriptInterface
        fun checkForUpdates() {
            runOnUiThread {
                Toast.makeText(this@MainActivity, "Checking for updates...", Toast.LENGTH_SHORT).show()
            }
            Thread {
                var connection: HttpURLConnection? = null
                try {
                    connection = (URL(latestHtmlUrl).openConnection() as HttpURLConnection).apply {
                        requestMethod = "GET"
                        connectTimeout = 15000
                        readTimeout = 20000
                        setRequestProperty("Cache-Control", "no-cache")
                    }
                    connection.connect()
                    if (connection.responseCode != HttpURLConnection.HTTP_OK) {
                        throw Exception("Server response: ${connection.responseCode}")
                    }
                    val html = connection.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
                    if (!html.trimStart().startsWith("<!doctype html", ignoreCase = true) &&
                        !html.trimStart().startsWith("<html", ignoreCase = true)) {
                        throw Exception("Invalid update file")
                    }
                    File(filesDir, "latest-index.html").writeText(html, Charsets.UTF_8)
                    runOnUiThread {
                        web.loadUrl("file://${File(filesDir, "latest-index.html").absolutePath}")
                        Toast.makeText(this@MainActivity, "HealthMate updated successfully", Toast.LENGTH_LONG).show()
                    }
                } catch (e: Exception) {
                    runOnUiThread {
                        Toast.makeText(this@MainActivity, "Update failed. Please check internet and try again.", Toast.LENGTH_LONG).show()
                    }
                } finally {
                    connection?.disconnect()
                }
            }.start()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        web = WebView(this)
        web.settings.javaScriptEnabled = true
        web.settings.domStorageEnabled = true
        web.webViewClient = WebViewClient()
        web.addJavascriptInterface(UpdateBridge(), "HealthMate")
        setContentView(web)

        val savedHtml = File(filesDir, "latest-index.html")
        if (savedHtml.exists()) {
            web.loadUrl("file://${savedHtml.absolutePath}")
        } else {
            web.loadUrl("file:///android_asset/index.html")
        }
    }
}
