package com.sc.downloadmanager

import android.app.DownloadManager
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import java.text.DateFormat
import java.util.Date

/**
 * Downloads screen: lists every download this app enqueued (via the
 * system DownloadManager) with its live status, and lets the user open
 * or delete it. Status comes from DownloadManager itself — nothing is
 * faked or estimated.
 */
class DownloadsActivity : AppCompatActivity() {

    private lateinit var listContainer: LinearLayout
    private lateinit var emptyText: TextView
    private lateinit var dm: DownloadManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_downloads)
        dm = getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager
        listContainer = findViewById(R.id.downloadsList)
        emptyText = findViewById(R.id.emptyText)
        findViewById<View>(R.id.backButton).setOnClickListener { finish() }
        findViewById<Button>(R.id.refreshButton).setOnClickListener { refresh() }
    }

    override fun onResume() {
        super.onResume()
        refresh()
    }

    private fun refresh() {
        listContainer.removeAllViews()
        val entries = DownloadStore.list(this)
        // Drop records whose download no longer exists in DownloadManager.
        val withInfo = entries.mapNotNull { entry ->
            val info = queryInfo(entry.id)
            if (info == null) {
                DownloadStore.remove(this, entry.id)
                null
            } else {
                entry to info
            }
        }
        emptyText.visibility = if (withInfo.isEmpty()) View.VISIBLE else View.GONE
        val inflater = LayoutInflater.from(this)
        withInfo.forEach { (entry, info) ->
            val row = inflater.inflate(R.layout.item_download, listContainer, false)
            row.findViewById<TextView>(R.id.fileName).text = entry.fileName
            row.findViewById<TextView>(R.id.fileMeta).text = getString(
                R.string.download_meta,
                DateFormat.getDateTimeInstance(DateFormat.SHORT, DateFormat.SHORT)
                    .format(Date(entry.timeMillis))
            )
            val statusText = row.findViewById<TextView>(R.id.fileStatus)
            val progress = row.findViewById<ProgressBar>(R.id.fileProgress)
            when (info.status) {
                DownloadManager.STATUS_SUCCESSFUL -> {
                    statusText.text = getString(R.string.status_done)
                    progress.visibility = View.GONE
                }
                DownloadManager.STATUS_FAILED -> {
                    statusText.text = getString(R.string.status_failed)
                    progress.visibility = View.GONE
                }
                DownloadManager.STATUS_PAUSED -> {
                    statusText.text = getString(R.string.status_paused)
                    progress.visibility = View.VISIBLE
                    progress.progress = percent(info.downloaded, info.total)
                }
                else -> {
                    statusText.text = getString(
                        R.string.status_downloading, percent(info.downloaded, info.total)
                    )
                    progress.visibility = View.VISIBLE
                    progress.progress = percent(info.downloaded, info.total)
                }
            }
            row.findViewById<Button>(R.id.openButton).apply {
                isEnabled = info.status == DownloadManager.STATUS_SUCCESSFUL
                setOnClickListener { openDownload(entry.id) }
            }
            row.findViewById<Button>(R.id.deleteButton).setOnClickListener {
                dm.remove(entry.id)
                DownloadStore.remove(this@DownloadsActivity, entry.id)
                refresh()
            }
            listContainer.addView(row)
        }
    }

    private fun percent(downloaded: Long, total: Long): Int =
        if (total > 0) ((downloaded * 100) / total).toInt().coerceIn(0, 100) else 0

    private data class DownloadInfo(val status: Int, val downloaded: Long, val total: Long)

    /** Snapshot of one download's live status; the cursor is closed here. */
    private fun queryInfo(id: Long): DownloadInfo? {
        val q = DownloadManager.Query().setFilterById(id)
        return try {
            dm.query(q)?.use { c ->
                if (!c.moveToFirst()) return null
                DownloadInfo(
                    c.getInt(c.getColumnIndexOrThrow(DownloadManager.COLUMN_STATUS)),
                    c.getLong(c.getColumnIndexOrThrow(DownloadManager.COLUMN_BYTES_DOWNLOADED_SO_FAR)),
                    c.getLong(c.getColumnIndexOrThrow(DownloadManager.COLUMN_TOTAL_SIZE_BYTES))
                )
            }
        } catch (e: Exception) {
            null
        }
    }

    private fun openDownload(id: Long) {
        val uri = try {
            dm.getUriForDownloadedFile(id)
        } catch (e: Exception) {
            null
        }
        if (uri == null) {
            Toast.makeText(this, R.string.open_failed, Toast.LENGTH_SHORT).show()
            return
        }
        val intent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(uri, contentResolver.getType(uri))
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        try {
            startActivity(intent)
        } catch (e: ActivityNotFoundException) {
            Toast.makeText(this, R.string.open_failed, Toast.LENGTH_SHORT).show()
        }
    }
}
