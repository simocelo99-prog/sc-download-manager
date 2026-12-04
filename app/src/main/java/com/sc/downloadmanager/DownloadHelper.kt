package com.sc.downloadmanager

import android.app.DownloadManager
import android.content.Context
import android.net.Uri
import android.os.Environment
import android.webkit.URLUtil
import android.widget.Toast

/**
 * Generic download helper. It only enqueues downloads through Android's
 * system DownloadManager — exactly the downloads the user asks for:
 *
 *  1. a download the site itself triggers inside the WebView
 *     (WebView DownloadListener), or
 *  2. a direct file link the user pastes on the home screen.
 *
 * It never scrapes or parses pages, never extracts video/stream URLs,
 * never handles m3u8/HLS, and never bypasses a login or paywall. When a
 * site triggers a download while the user is logged in, the WebView's
 * cookies and user-agent are forwarded so the system download runs as
 * that same logged-in session — the same as tapping the site's own
 * download button in a browser.
 */
object DownloadHelper {

    const val DOWNLOAD_DIR = "SC-Downloads"

    /** Enqueue one download and remember its id for the Downloads screen. */
    fun enqueue(
        context: Context,
        url: String,
        userAgent: String?,
        contentDisposition: String?,
        mimeType: String?,
        cookie: String?
    ): Long? {
        if (!URLUtil.isHttpUrl(url) && !URLUtil.isHttpsUrl(url)) {
            Toast.makeText(context, R.string.invalid_link, Toast.LENGTH_LONG).show()
            return null
        }
        val fileName = URLUtil.guessFileName(url, contentDisposition, mimeType)
        val request = DownloadManager.Request(Uri.parse(url))
            .setTitle(fileName)
            .setDescription(context.getString(R.string.app_name))
            .setNotificationVisibility(
                DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED
            )
            .setDestinationInExternalPublicDir(
                Environment.DIRECTORY_DOWNLOADS, "$DOWNLOAD_DIR/$fileName"
            )
            .setAllowedOverMetered(true)
            .setAllowedOverRoaming(true)
        if (!userAgent.isNullOrBlank()) {
            request.addRequestHeader("User-Agent", userAgent)
        }
        if (!cookie.isNullOrBlank()) {
            request.addRequestHeader("Cookie", cookie)
        }
        return try {
            val dm = context.getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager
            val id = dm.enqueue(request)
            DownloadStore.add(context, id, url, fileName)
            Toast.makeText(
                context,
                context.getString(R.string.download_started, fileName),
                Toast.LENGTH_SHORT
            ).show()
            id
        } catch (e: Exception) {
            Toast.makeText(
                context,
                context.getString(R.string.download_failed, fileName),
                Toast.LENGTH_LONG
            ).show()
            null
        }
    }
}
