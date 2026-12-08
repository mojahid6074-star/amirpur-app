package com.amirpurpragati.jubosangha

import android.app.Activity
import android.app.AlertDialog
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.net.Uri
import android.os.Bundle
import android.view.Gravity
import android.widget.Button
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import com.bumptech.glide.Glide
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import java.util.concurrent.Executors

class MovieDetailsActivity : Activity() {

    private val bgColor = Color.rgb(15, 17, 24)
    private val cardColor = Color.rgb(29, 32, 43)
    private val executor = Executors.newSingleThreadExecutor()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val movieTitle = intent.getStringExtra("movie_title") ?: "Movie"
        val overview = intent.getStringExtra("overview")
            ?: "এই সিনেমার বিস্তারিত তথ্য পাওয়া যায়নি।"
        val releaseDate = intent.getStringExtra("release_date") ?: "অজানা"
        val rating = intent.getStringExtra("rating") ?: "0.0"
        val posterUrl = intent.getStringExtra("poster_url") ?: ""
        val trailerUrl = intent.getStringExtra("trailer_url") ?: ""

        buildScreen(movieTitle, overview, releaseDate, rating, posterUrl, trailerUrl)
    }

    private fun buildScreen(
        movieTitle: String,
        overview: String,
        releaseDate: String,
        rating: String,
        posterUrl: String,
        trailerUrl: String
    ) {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(bgColor)
        }

        val header = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(this@MovieDetailsActivity.dp(16), this@MovieDetailsActivity.dp(14), this@MovieDetailsActivity.dp(16), this@MovieDetailsActivity.dp(14))
        }

        val backButton = TextView(this).apply {
            text = "‹"
            textSize = 36f
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
            setOnClickListener { finish() }
        }
        header.addView(backButton, LinearLayout.LayoutParams(this@MovieDetailsActivity.dp(45), this@MovieDetailsActivity.dp(45)))

        val headerTitle = TextView(this).apply {
            text = "মুভির বিস্তারিত"
            textSize = 19f
            setTextColor(Color.WHITE)
            setTypeface(null, Typeface.BOLD)
        }
        header.addView(headerTitle, LinearLayout.LayoutParams(0, -2, 1f))
        root.addView(header)

        val scroll = ScrollView(this)
        val content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(this@MovieDetailsActivity.dp(16), this@MovieDetailsActivity.dp(5), this@MovieDetailsActivity.dp(16), this@MovieDetailsActivity.dp(30))
        }

        val poster = ImageView(this).apply {
            scaleType = ImageView.ScaleType.CENTER_CROP
            background = roundedBackground(cardColor, 18)
        }
        if (posterUrl.isNotBlank()) {
            Glide.with(this).load(posterUrl)
                .placeholder(android.R.drawable.ic_menu_gallery)
                .error(android.R.drawable.ic_menu_gallery)
                .into(poster)
        }
        val posterParams = LinearLayout.LayoutParams(this@MovieDetailsActivity.dp(190), this@MovieDetailsActivity.dp(280))
        posterParams.gravity = Gravity.CENTER
        posterParams.bottomMargin = this@MovieDetailsActivity.dp(20)
        content.addView(poster, posterParams)

        val title = TextView(this).apply {
            text = movieTitle
            textSize = 25f
            setTextColor(Color.WHITE)
            setTypeface(null, Typeface.BOLD)
            gravity = Gravity.CENTER
        }
        content.addView(title, LinearLayout.LayoutParams(-1, -2))

        val info = TextView(this).apply {
            text = "⭐ $rating / 10     •     📅 $releaseDate"
            textSize = 14f
            setTextColor(Color.rgb(255, 193, 7))
            gravity = Gravity.CENTER
            setPadding(0, this@MovieDetailsActivity.dp(12), 0, this@MovieDetailsActivity.dp(20))
        }
        content.addView(info)

        val overviewHeading = TextView(this).apply {
            text = "সিনেমার গল্প"
            textSize = 19f
            setTextColor(Color.WHITE)
            setTypeface(null, Typeface.BOLD)
            setPadding(0, this@MovieDetailsActivity.dp(8), 0, this@MovieDetailsActivity.dp(10))
        }
        content.addView(overviewHeading)

        val overviewText = TextView(this).apply {
            text = overview
            textSize = 15f
            setTextColor(Color.LTGRAY)
            setLineSpacing(this@MovieDetailsActivity.dp(4).toFloat(), 1f)
            setPadding(this@MovieDetailsActivity.dp(15), this@MovieDetailsActivity.dp(15), this@MovieDetailsActivity.dp(15), this@MovieDetailsActivity.dp(15))
            background = roundedBackground(cardColor, 14)
        }
        content.addView(overviewText, LinearLayout.LayoutParams(-1, -2))

        // Full movie button: searches Internet Archive for a permitted full-length video.
        val playButton = Button(this).apply {
            text = "▶  সম্পূর্ণ সিনেমা দেখুন"
            isAllCaps = false
            setTextColor(Color.WHITE)
            setBackgroundColor(Color.rgb(35, 150, 80))
            setOnClickListener { findFullMovie(movieTitle) }
        }
        val playParams = LinearLayout.LayoutParams(-1, this@MovieDetailsActivity.dp(54))
        playParams.topMargin = this@MovieDetailsActivity.dp(22)
        content.addView(playButton, playParams)

        val trailerButton = Button(this).apply {
            text = "▶  অফিসিয়াল ট্রেলার দেখুন"
            isAllCaps = false
            setOnClickListener {
                if (trailerUrl.isBlank()) {
                    Toast.makeText(
                        this@MovieDetailsActivity,
                        "এই সিনেমার ট্রেলার লিংক পাওয়া যায়নি",
                        Toast.LENGTH_SHORT
                    ).show()
                } else {
                    try {
                        startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(trailerUrl)))
                    } catch (_: Exception) {
                        Toast.makeText(
                            this@MovieDetailsActivity,
                            "ট্রেলার খোলা যাচ্ছে না",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }
            }
        }
        val trailerParams = LinearLayout.LayoutParams(-1, this@MovieDetailsActivity.dp(52))
        trailerParams.topMargin = this@MovieDetailsActivity.dp(12)
        content.addView(trailerButton, trailerParams)

        val note = TextView(this).apply {
            text = "নোট: সম্পূর্ণ সিনেমা চালানোর আগে Internet Archive-এ পাওয়া ভিডিওর লাইসেন্স যাচাই করা হবে। সব সিনেমার বৈধ ফ্রি ভিডিও নাও থাকতে পারে।"
            textSize = 12f
            setTextColor(Color.GRAY)
            setPadding(this@MovieDetailsActivity.dp(5), this@MovieDetailsActivity.dp(18), this@MovieDetailsActivity.dp(5), this@MovieDetailsActivity.dp(10))
            gravity = Gravity.CENTER
        }
        content.addView(note)

        scroll.addView(content)
        root.addView(scroll, LinearLayout.LayoutParams(-1, 0, 1f))
        setContentView(root)
    }

    private fun findFullMovie(movieTitle: String) {
        if (movieTitle.isBlank()) return
        Toast.makeText(this, "বৈধ ফ্রি ভিডিও খোঁজা হচ্ছে...", Toast.LENGTH_SHORT).show()

        executor.execute {
            try {
                val safeTitle = movieTitle.replace("\"", " ")
                val licenseFilter = "(licenseurl:http*publicdomain* OR " +
                    "licenseurl:http*creativecommons.org/licenses/zero/* OR " +
                    "licenseurl:http*creativecommons.org/licenses/by/* OR " +
                    "licenseurl:http*creativecommons.org/licenses/by-sa/*)"
                val query = "mediatype:movies AND title:\"$safeTitle\" AND $licenseFilter"
                val encoded = URLEncoder.encode(query, "UTF-8")
                val searchUrl = "https://archive.org/advancedsearch.php?q=$encoded" +
                    "&fl[]=identifier&fl[]=title&fl[]=year&rows=15&page=1&output=json"
                val result = request(searchUrl)
                val docs = result.optJSONObject("response")?.optJSONArray("docs")
                val choices = ArrayList<Pair<String, String>>()
                if (docs != null) {
                    for (i in 0 until docs.length()) {
                        val item = docs.optJSONObject(i) ?: continue
                        val id = item.optString("identifier")
                        val title = item.optString("title", id)
                        if (id.isNotBlank()) choices.add(id to title)
                    }
                }

                runOnUiThread {
                    if (isFinishing) return@runOnUiThread
                    if (choices.isEmpty()) {
                        Toast.makeText(
                            this,
                            "এই সিনেমার বৈধ ফ্রি পূর্ণ ভিডিও পাওয়া যায়নি।",
                            Toast.LENGTH_LONG
                        ).show()
                    } else {
                        showMovieChoices(choices)
                    }
                }
            } catch (e: Exception) {
                runOnUiThread {
                    if (!isFinishing) {
                        Toast.makeText(
                            this,
                            "ভিডিও খোঁজা যায়নি: ${e.message ?: "Network Error"}",
                            Toast.LENGTH_LONG
                        ).show()
                    }
                }
            }
        }
    }

    private fun showMovieChoices(choices: List<Pair<String, String>>) {
        val labels = choices.map { it.second }.toTypedArray()
        AlertDialog.Builder(this)
            .setTitle("মিল পাওয়া ভিডিও বেছে নিন")
            .setItems(labels) { _, which ->
                openArchiveMovie(choices[which].first, choices[which].second)
            }
            .setNegativeButton("বাতিল", null)
            .show()
    }

    private fun openArchiveMovie(identifier: String, movieTitle: String) {
        Toast.makeText(this, "ভিডিওর লাইসেন্স যাচাই করা হচ্ছে...", Toast.LENGTH_SHORT).show()
        executor.execute {
            try {
                val metadataJson = request("https://archive.org/metadata/$identifier")
                val metadata = metadataJson.optJSONObject("metadata")
                    ?: throw IllegalStateException("ভিডিওর তথ্য পাওয়া যায়নি")
                val license = metadata.optString("licenseurl").lowercase()
                val allowedLicense = license.contains("publicdomain") ||
                    license.contains("creativecommons.org/publicdomain/zero/") ||
                    license.contains("creativecommons.org/publicdomain/mark/") ||
                    license.contains("creativecommons.org/licenses/by/") ||
                    license.contains("creativecommons.org/licenses/by-sa/")
                if (!allowedLicense) {
                    throw IllegalStateException("এই ভিডিওর অনুমোদিত লাইসেন্স নিশ্চিত করা যায়নি")
                }

                val files = metadataJson.optJSONArray("files")
                    ?: throw IllegalStateException("ভিডিও ফাইল পাওয়া যায়নি")
                var selectedFile = ""
                var largestSize = -1L
                for (i in 0 until files.length()) {
                    val file = files.optJSONObject(i) ?: continue
                    val name = file.optString("name")
                    if (!name.lowercase().endsWith(".mp4") || name.startsWith("__")) continue
                    val size = file.optString("size").toLongOrNull() ?: 0L
                    if (size > largestSize) {
                        largestSize = size
                        selectedFile = name
                    }
                }
                if (selectedFile.isBlank()) {
                    throw IllegalStateException("চালানোর মতো MP4 ভিডিও পাওয়া যায়নি")
                }

                val encodedFile = URLEncoder.encode(selectedFile, "UTF-8").replace("+", "%20")
                val videoUrl = "https://archive.org/download/$identifier/$encodedFile"
                runOnUiThread {
                    if (!isFinishing) {
                        startActivity(Intent(this, MoviePlayerActivity::class.java).apply {
                            putExtra("title", movieTitle)
                            putExtra("url", videoUrl)
                        })
                    }
                }
            } catch (e: Exception) {
                runOnUiThread {
                    if (!isFinishing) {
                        Toast.makeText(
                            this,
                            e.message ?: "এই ভিডিও চালানো যাচ্ছে না",
                            Toast.LENGTH_LONG
                        ).show()
                    }
                }
            }
        }
    }

    private fun request(urlString: String): JSONObject {
        val connection = (URL(urlString).openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            connectTimeout = 20000
            readTimeout = 30000
            setRequestProperty("Accept", "application/json")
            setRequestProperty("User-Agent", "AmirpurMovieServer/1.0")
        }
        try {
            val code = connection.responseCode
            val stream = if (code in 200..299) connection.inputStream else connection.errorStream
            val body = stream.bufferedReader().use { it.readText() }
            if (code !in 200..299) throw IllegalStateException("HTTP $code")
            return JSONObject(body)
        } finally {
            connection.disconnect()
        }
    }

    private fun roundedBackground(color: Int, radius: Int): GradientDrawable {
        return GradientDrawable().apply {
            setColor(color)
            cornerRadius = this@MovieDetailsActivity.dp(radius).toFloat()
        }
    }

    private fun dp(value: Int): Int =
        (value * resources.displayMetrics.density).toInt()

    override fun onDestroy() {
        executor.shutdownNow()
        super.onDestroy()
    }
}
