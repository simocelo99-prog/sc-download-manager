package com.sc.downloadmanager

import android.content.Context

/**
 * Remembers the DownloadManager ids this app enqueued, so the Downloads
 * screen can list exactly our downloads with their live status. Stored
 * locally in SharedPreferences only — no account, no cloud.
 *
 * One record per line: id|url|fileName|timeMillis
 */
object DownloadStore {

    private const val PREFS = "sc_downloads"
    private const val KEY_IDS = "download_ids"

    data class Entry(val id: Long, val url: String, val fileName: String, val timeMillis: Long)

    fun add(context: Context, id: Long, url: String, fileName: String) {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val set = prefs.getStringSet(KEY_IDS, emptySet())!!.toMutableSet()
        set.add("$id|$url|$fileName|${System.currentTimeMillis()}")
        prefs.edit().putStringSet(KEY_IDS, set).apply()
    }

    fun remove(context: Context, id: Long) {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val set = prefs.getStringSet(KEY_IDS, emptySet())!!
            .filter { it.substringBefore('|').toLongOrNull() != id }
            .toSet()
        prefs.edit().putStringSet(KEY_IDS, set).apply()
    }

    /** Newest first. Malformed lines are dropped. */
    fun list(context: Context): List<Entry> {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        return prefs.getStringSet(KEY_IDS, emptySet())!!
            .mapNotNull { line ->
                val parts = line.split('|')
                if (parts.size < 4) return@mapNotNull null
                val id = parts[0].toLongOrNull() ?: return@mapNotNull null
                Entry(id, parts[1], parts[2], parts[3].toLongOrNull() ?: 0L)
            }
            .sortedByDescending { it.timeMillis }
    }
}
