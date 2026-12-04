package com.sc.downloadmanager

import android.content.Intent
import android.os.Bundle
import android.webkit.WebSettings
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

/**
 * Home screen: two big cards — one per site — opening each site in an
 * in-app WebView for online viewing, a paste-a-direct-link download box,
 * and a button to the Downloads screen.
 *
 * The two entry URLs are the only site addresses in the app. Nothing is
 * scraped, parsed or extracted from either site.
 */
class MainActivity : AppCompatActivity() {

    companion object {
        const val SITE_SHAHID_URL = "https://v5.shahidmosalsalat.business/"
        const val SITE_HAYYA_URL = "https://hayyashoot.com/"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        findViewById<TextView>(R.id.versionText).text =
            getString(R.string.version_line, BuildConfig.VERSION_NAME)

        findViewById<Button>(R.id.cardShahid).setOnClickListener {
            openSite(SITE_SHAHID_URL, getString(R.string.site_shahid))
        }
        findViewById<Button>(R.id.cardHayya).setOnClickListener {
            openSite(SITE_HAYYA_URL, getString(R.string.site_hayya))
        }

        val linkInput = findViewById<EditText>(R.id.linkInput)
        findViewById<Button>(R.id.downloadButton).setOnClickListener {
            val url = linkInput.text.toString().trim()
            if (url.isEmpty()) {
                linkInput.error = getString(R.string.link_empty)
                return@setOnClickListener
            }
            val userAgent = WebSettings.getDefaultUserAgent(this)
            val id = DownloadHelper.enqueue(this, url, userAgent, null, null, null)
            if (id != null) linkInput.text.clear()
        }

        findViewById<Button>(R.id.downloadsButton).setOnClickListener {
            startActivity(Intent(this, DownloadsActivity::class.java))
        }
    }

    private fun openSite(url: String, title: String) {
        val intent = Intent(this, WebViewActivity::class.java)
        intent.putExtra(WebViewActivity.EXTRA_URL, url)
        intent.putExtra(WebViewActivity.EXTRA_TITLE, title)
        startActivity(intent)
    }
}
