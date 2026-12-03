package id.ds.movie

import android.app.Activity
import android.os.Bundle
import android.webkit.WebResourceRequest
import android.webkit.WebChromeClient
import android.webkit.WebView
import android.webkit.WebViewClient
import android.view.KeyEvent
import android.view.WindowManager

class MainActivity : Activity() {
    private lateinit var web: WebView
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN, WindowManager.LayoutParams.FLAG_FULLSCREEN)
        web = WebView(this)
        web.settings.javaScriptEnabled = true
        web.settings.domStorageEnabled = true
        // The user-provided IP address is HTTP-only; allow cleartext for that destination.
        web.settings.javaScriptCanOpenWindowsAutomatically = false
        web.settings.setSupportMultipleWindows(false)
        web.settings.mediaPlaybackRequiresUserGesture = false
        web.settings.allowFileAccess = true
        web.webChromeClient = WebChromeClient()
        web.webViewClient = object : WebViewClient() {
            override fun shouldOverrideUrlLoading(view: WebView?, request: WebResourceRequest?): Boolean {
                val url = request?.url ?: return false
                // Keep web pages inside the DS MOVIE WebView.
                return !(url.scheme == "https" || url.scheme == "http")
            }

            override fun onPageFinished(view: WebView?, url: String?) {
                super.onPageFinished(view, url)
                val current = url ?: return
                // Add a small DS MOVIE cover over the top-left site logo on partner pages.
                // Leave YouTube and the app's own catalogue untouched.
                if ((current.startsWith("http://") || current.startsWith("https://")) &&
                    !current.contains("youtube.com") && !current.contains("youtu.be")) {
                    val script = """
                        (function() {
                          if (document.getElementById('ds-movie-site-cover')) return;
                          var cover = document.createElement('div');
                          cover.id = 'ds-movie-site-cover';
                          cover.textContent = 'DS MOVIE';
                          cover.setAttribute('aria-label', 'DS MOVIE');
                          cover.style.cssText = 'position:fixed;top:0;left:0;width:170px;height:54px;z-index:2147483647;display:flex;align-items:center;padding-left:16px;box-sizing:border-box;background:linear-gradient(110deg,#102a65,#6425a8,#a51e54);color:#fff;font:900 20px Arial,sans-serif;letter-spacing:1px;pointer-events:none;box-shadow:0 2px 12px #0008;';
                          (document.body || document.documentElement).appendChild(cover);
                        })();
                    """.trimIndent()
                    view?.evaluateJavascript(script, null)
                }
            }
        }
        web.isFocusable = true
        web.isFocusableInTouchMode = true
        setContentView(web)
        web.loadUrl("file:///android_asset/index.html")
        web.requestFocus()
    }
    override fun onKeyDown(keyCode: Int, event: KeyEvent?): Boolean {
        if (keyCode == KeyEvent.KEYCODE_BACK && web.canGoBack()) { web.goBack(); return true }
        return super.onKeyDown(keyCode, event)
    }
    override fun onDestroy() { web.destroy(); super.onDestroy() }
}
