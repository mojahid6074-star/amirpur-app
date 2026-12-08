package com.amirpurpragati.jubosangha

import android.content.Context
import android.graphics.Color
import android.os.Handler
import android.os.Looper
import android.view.View
import android.widget.TextView
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.concurrent.Executors

/** Shows a home-page badge only when a valid upcoming/live meeting is configured. */
class MeetingHomeCountdown(
    context: Context,
    private val badge: TextView
) {
    private val appContext = context.applicationContext
    private val handler = Handler(Looper.getMainLooper())
    private val executor = Executors.newSingleThreadExecutor()
    private val apiUrl = "https://script.google.com/macros/s/AKfycbzwyIO1TzpCzqvh18KGUo_d-r9du_WI45SFW2G6J3--reYvCaHaWvoxOtLZv0bJ_3Xzlw/exec?action=getMeetingData"

    @Volatile private var startMillis: Long? = null
    @Volatile private var endMillis: Long? = null
    @Volatile private var active = false
    private var lastFetchAt = 0L

    private val ticker = object : Runnable {
        override fun run() {
            if (!active) return
            render(System.currentTimeMillis())
            if (System.currentTimeMillis() - lastFetchAt > 5 * 60 * 1000L) fetchMeeting()
            handler.postDelayed(this, 1000L)
        }
    }

    fun start() {
        if (active) return
        active = true
        badge.visibility = View.GONE
        fetchMeeting()
        handler.removeCallbacks(ticker)
        handler.post(ticker)
    }

    fun stop() {
        active = false
        handler.removeCallbacks(ticker)
    }

    fun destroy() {
        stop()
        executor.shutdownNow()
    }

    private fun fetchMeeting() {
        if (!active) return
        lastFetchAt = System.currentTimeMillis()
        executor.execute {
            var connection: HttpURLConnection? = null
            try {
                connection = (URL(apiUrl).openConnection() as HttpURLConnection).apply {
                    requestMethod = "GET"
                    connectTimeout = 12000
                    readTimeout = 12000
                    useCaches = false
                }
                if (connection.responseCode !in 200..299) throw IllegalStateException("HTTP ${connection.responseCode}")
                val body = connection.inputStream.bufferedReader().use { it.readText() }
                val root = JSONObject(body)
                if (!root.optBoolean("success", false)) throw IllegalStateException("Meeting API unavailable")
                val data = root.optJSONArray("data")
                val now = System.currentTimeMillis()
                var live: Pair<Long, Long?>? = null
                var upcoming: Pair<Long, Long?>? = null
                if (data != null) {
                    for (i in 0 until data.length()) {
                        val item = data.optJSONObject(i) ?: continue
                        val status = item.optString("status", "").trim()
                        if (status.equals("Cancelled", true) || status.equals("Completed", true) || status.equals("Ended", true)) continue
                        val date = item.optString("meetingDate", "").trim()
                        val start = parseDateTime(date, item.optString("startTime", "")) ?: continue
                        val end = parseDateTime(date, item.optString("endTime", ""))
                        if (now >= start && (end == null || now < end)) {
                            live = start to end
                            break
                        }
                        if (start > now && (upcoming == null || start < upcoming!!.first)) {
                            upcoming = start to end
                        }
                    }
                }
                val selected = live ?: upcoming
                startMillis = selected?.first
                endMillis = selected?.second
                handler.post { if (active) render(System.currentTimeMillis()) }
            } catch (_: Exception) {
                // Keep the current badge state on temporary network errors; no fake countdown is created.
                if (startMillis == null) handler.post { if (active) badge.visibility = View.GONE }
            } finally {
                connection?.disconnect()
            }
        }
    }

    private fun render(now: Long) {
        val start = startMillis
        val end = endMillis
        if (start == null) {
            badge.visibility = View.GONE
            return
        }
        if (now < start) {
            val total = ((start - now) / 1000L).coerceAtLeast(0L)
            val days = total / 86400L
            val hours = (total % 86400L) / 3600L
            val minutes = (total % 3600L) / 60L
            val seconds = total % 60L
            badge.text = if (days > 0) String.format(Locale.US, "%dd %02d:%02d:%02d", days, hours, minutes, seconds)
                         else String.format(Locale.US, "%02d:%02d:%02d", total / 3600L, minutes, seconds)
            badge.setBackgroundResource(R.drawable.bg_meeting_countdown_badge)
            badge.setTextColor(Color.WHITE)
            badge.visibility = View.VISIBLE
        } else if (end == null || now < end) {
            badge.text = "● LIVE"
            badge.setBackgroundResource(R.drawable.bg_meeting_live_badge)
            badge.setTextColor(Color.WHITE)
            badge.visibility = View.VISIBLE
        } else {
            badge.visibility = View.GONE
            startMillis = null
            endMillis = null
        }
    }

    private fun parseDateTime(dateText: String, timeText: String): Long? {
        var date = normalizeDigits(dateText.trim())
        var time = normalizeDigits(timeText.trim()).replace(Regex("\\s+"), " ").trim()
        if (date.isEmpty() || time.isEmpty()) return null
        date = date.replace(Regex("(?i)date\\s*:\\s*"), "").trim()
        time = time.replace(Regex("(?i)time\\s*:\\s*"), "").trim()
        val datePatterns = listOf("dd.MM.yy", "d.MM.yy", "dd.M.yy", "d.M.yy", "dd.MM.yyyy", "d.MM.yyyy", "dd.M.yyyy", "d.M.yyyy", "dd/MM/yy", "d/MM/yy", "dd/M/yy", "d/M/yy", "dd/MM/yyyy", "d/MM/yyyy", "dd/M/yyyy", "d/M/yyyy", "MM/dd/yy", "M/dd/yy", "MM/d/yy", "M/d/yy", "MM/dd/yyyy", "M/dd/yyyy", "MM/d/yyyy", "M/d/yyyy", "dd-MM-yy", "d-MM-yy", "dd-M-yy", "d-M-yy", "dd-MM-yyyy", "d-MM-yyyy", "dd-M-yyyy", "d-M-yyyy", "yyyy-MM-dd", "yyyy.MM.dd", "yyyy/MM/dd")
        val timePatterns = listOf("HH:mm", "H:mm", "HH:mm:ss", "H:mm:ss", "hh:mm a", "h:mm a", "hh:mm:ss a", "h:mm:ss a", "HH.mm", "H.mm", "hh.mm a", "h.mm a")
        for (dp in datePatterns) for (tp in timePatterns) {
            try {
                val sdf = SimpleDateFormat("$dp $tp", Locale.US).apply { isLenient = false }
                val parsed = sdf.parse("$date $time")
                if (parsed != null) return parsed.time
            } catch (_: Exception) { }
        }
        return null
    }

    private fun normalizeDigits(value: String): String {
        val bn = "০১২৩৪৫৬৭৮৯"
        val en = "0123456789"
        return buildString {
            value.forEach { ch ->
                val index = bn.indexOf(ch)
                append(if (index >= 0) en[index] else ch)
            }
        }
    }
}
