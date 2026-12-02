package com.miobudget.app

import android.annotation.SuppressLint
import android.graphics.Color
import android.graphics.Typeface
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.webkit.JavascriptInterface
import android.webkit.WebChromeClient
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.activity.OnBackPressedCallback
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import org.json.JSONObject

class MainActivity : AppCompatActivity() {

    private lateinit var webView: WebView
    private var pendingExportJson: String? = null

    private val createJsonLauncher = registerForActivityResult(
        ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        val json = pendingExportJson
        pendingExportJson = null
        if (uri != null && json != null) {
            try {
                contentResolver.openOutputStream(uri)?.use { out ->
                    out.write(json.toByteArray(Charsets.UTF_8))
                }
                Toast.makeText(this, "Backup .json salvato!", Toast.LENGTH_SHORT).show()
            } catch (_: Exception) {
                Toast.makeText(this, "Errore nel salvataggio del file", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private val openJsonLauncher = registerForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            try {
                val content = contentResolver.openInputStream(uri)
                    ?.bufferedReader(Charsets.UTF_8)
                    ?.use { it.readText() }

                if (!content.isNullOrBlank()) {
                    val quoted = JSONObject.quote(content)
                    webView.evaluateJavascript(
                        "window.__onAndroidJsonImported && window.__onAndroidJsonImported($quoted);",
                        null
                    )
                } else {
                    Toast.makeText(this, "File vuoto o non leggibile", Toast.LENGTH_SHORT).show()
                }
            } catch (_: Exception) {
                Toast.makeText(this, "Errore nella lettura del file", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private inner class BudgetBridge {
        @JavascriptInterface
        fun updateWidgetData(jsonStats: String) {
            BudgetWidgetProvider.saveStatsAndUpdate(this@MainActivity, jsonStats)
        }

        @JavascriptInterface
        fun exportJsonBackup(jsonContent: String, fileName: String) {
            runOnUiThread {
                pendingExportJson = jsonContent
                createJsonLauncher.launch(fileName)
            }
        }

        @JavascriptInterface
        fun importJsonBackup() {
            runOnUiThread {
                openJsonLauncher.launch(arrayOf("application/json", "text/plain", "*/*"))
            }
        }
    }

    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        WindowCompat.setDecorFitsSystemWindows(window, false)
        WindowInsetsControllerCompat(window, window.decorView).apply {
            isAppearanceLightStatusBars = false
            isAppearanceLightNavigationBars = false
        }

        val rootLayout = FrameLayout(this).apply {
            setBackgroundColor(Color.parseColor("#000000"))
            layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
        }

        val density = resources.displayMetrics.density
        val logoSize = (132 * density).toInt()

        val splashOverlay = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setBackgroundColor(Color.parseColor("#000000"))
            layoutParams = FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
        }

        val splashLogo = ImageView(this).apply {
            setImageResource(R.drawable.ic_launcher_foreground)
            layoutParams = LinearLayout.LayoutParams(logoSize, logoSize)
        }

        val splashTitle = TextView(this).apply {
            text = "MIOBUDGET"
            setTextColor(Color.parseColor("#8E8E93"))
            textSize = 11f
            typeface = Typeface.MONOSPACE
            letterSpacing = 0.25f
            setPadding(0, (8 * density).toInt(), 0, 0)
            gravity = Gravity.CENTER
        }

        splashOverlay.addView(splashLogo)
        splashOverlay.addView(splashTitle)

        var splashHidden = false

        webView = WebView(this).apply {
            setBackgroundColor(Color.parseColor("#000000"))
            settings.javaScriptEnabled = true
            settings.domStorageEnabled = true
            webChromeClient = WebChromeClient()
            webViewClient = object : WebViewClient() {
                override fun onPageFinished(view: WebView?, url: String?) {
                    super.onPageFinished(view, url)
                    if (!splashHidden) {
                        splashHidden = true
                        splashOverlay.postDelayed({
                            splashOverlay.animate()
                                .alpha(0f)
                                .setDuration(260)
                                .withEndAction { splashOverlay.visibility = View.GONE }
                                .start()
                        }, 220)
                    }
                }
            }
            addJavascriptInterface(BudgetBridge(), "AndroidWidgetBridge")
            loadUrl("file:///android_asset/index.html")
        }

        rootLayout.addView(
            webView,
            FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
        )
        rootLayout.addView(splashOverlay)

        ViewCompat.setOnApplyWindowInsetsListener(rootLayout) { view, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            view.setPadding(bars.left, bars.top, bars.right, bars.bottom)
            insets
        }

        setContentView(rootLayout)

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

    override fun onDestroy() {
        webView.destroy()
        super.onDestroy()
    }
}