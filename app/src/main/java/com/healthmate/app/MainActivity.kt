package com.healthmate.app
import android.app.Activity
import android.os.Bundle
import android.webkit.WebView
import android.webkit.WebViewClient
import android.webkit.JavascriptInterface
import android.content.Intent
import android.net.Uri
class MainActivity : Activity() {
 inner class UpdateBridge {
  @JavascriptInterface
  fun checkForUpdates() {
   runOnUiThread {
    val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://github.com/dhiraj1918-lang/HealthMate/releases/latest"))
    startActivity(intent)
   }
  }
 }
 override fun onCreate(savedInstanceState: Bundle?) {
  super.onCreate(savedInstanceState)
  val web = WebView(this)
  web.settings.javaScriptEnabled = true
  web.settings.domStorageEnabled = true
  web.webViewClient = WebViewClient()
  web.addJavascriptInterface(UpdateBridge(), "HealthMate")
  setContentView(web)
  web.loadUrl("file:///android_asset/index.html")
 }
}