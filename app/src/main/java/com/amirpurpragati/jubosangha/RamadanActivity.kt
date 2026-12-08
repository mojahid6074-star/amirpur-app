package com.amirpurpragati.jubosangha

import android.app.Activity
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.net.Uri
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import kotlin.math.roundToInt

class RamadanActivity : Activity() {

    private val API_URL = ApiConfig.BASE_URL

    private lateinit var content: LinearLayout
    private lateinit var loading: ProgressBar

    private var lastLoadedJson: JSONObject? = null

    private val primaryColor = Color.rgb(0, 190, 120)
    private val primaryDark = Color.rgb(255, 218, 125)
    private val pageDark = Color.rgb(2, 38, 27)
    private val cardDark = Color.rgb(5, 48, 35)
    private val textDark = Color.rgb(239, 247, 239)
    private val textGray = Color.rgb(190, 211, 198)

    private val advisorGold = Color.rgb(218, 165, 32)
    private val advisorDark = Color.rgb(105, 75, 10)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_ramadan)

        content = findViewById(R.id.ramadanContent)
        loading = findViewById(R.id.ramadanLoading)

        findViewById<TextView>(R.id.ramadanBack).setOnClickListener {
            finish()
        }

        findViewById<TextView>(R.id.ramadanRefresh).setOnClickListener {
            loadRamadanData()
        }

        loadRamadanData()
    }

    private fun loadRamadanData() {
        if (isFinishing) return
        loading.visibility = View.VISIBLE

        Thread {
            try {
                val url = URL(API_URL + "?action=getRamadanData&t=" + System.currentTimeMillis())
                val connection = url.openConnection() as HttpURLConnection
                connection.requestMethod = "GET"
                connection.connectTimeout = 15000
                connection.readTimeout = 20000
                connection.useCaches = false

                val responseCode = connection.responseCode
                val stream = if (responseCode in 200..299) connection.inputStream else connection.errorStream
                val response = stream?.bufferedReader()?.use { it.readText() } ?: ""
                connection.disconnect()

                if (response.isBlank()) {
                    throw Exception("সার্ভার থেকে কোনো তথ্য পাওয়া যায়নি।")
                }

                val json = JSONObject(response)

                runOnUiThread {
                    loading.visibility = View.GONE
                    if (json.optBoolean("success", true)) {
                        lastLoadedJson = json
                        renderData(json)
                    } else {
                        showError(json.optString("message", "তথ্য লোড করা যায়নি।"))
                    }
                }
            } catch (e: Exception) {
                runOnUiThread {
                    loading.visibility = View.GONE
                    showError("তথ্য লোড করা যায়নি。\n" + (e.message ?: ""))
                }
            }
        }.start()
    }

    private fun renderData(json: JSONObject) {
        content.removeAllViews()

        val summary = json.optJSONObject("summary") ?: JSONObject()
        val members = json.optJSONArray("members") ?: json.optJSONArray("people") ?: JSONArray()
        val advisors = json.optJSONArray("advisors") ?: JSONArray()
        val updatedAt = json.optString("updatedAt", "")

        addHero(updatedAt)
        addLedTicker(members, advisors)
        addSectionTitle("📊 রমজান সহায়তা ফান্ডের হিসাব")
        addSummaryGrid(summary, members, advisors)
        addSectionTitle("📈 আয় ও সদস্য পরিসংখ্যান")
        addStatisticsCharts(summary, members, advisors)

        if (advisors.length() > 0) {
            addSectionTitle("🌟 মাননীয় উপদেষ্টাবৃন্দ")
            addAdvisors(advisors)
        }

        addSectionTitle("👥 সদস্য ও সহযোগীদের তালিকা")
        addMembers(members)

        addSectionTitle("🤝 তদারকি ও যোগাযোগ")
        addSupervisor("মাওলা বক্স", "ক্যাশিয়ার", R.drawable.mawla_box, "")
        addSupervisor("মুজাহিদ হোসেন টুটুল", "তথ্য ও প্রচার সম্পাদক", R.drawable.tutul001, "")

        addNotice()
    }

    // চলমান LED: API-তে থাকা সদস্য/উপদেষ্টার paid/given মোট থেকে তালিকা তৈরি হয়।
    // এটি আলাদা দৈনিক transaction history নয়; Code.gs অপরিবর্তিত থাকে।
    private fun addLedTicker(members: JSONArray, advisors: JSONArray) {
        val entries = mutableListOf<String>()
        fun collect(array: JSONArray) {
            for (i in 0 until array.length()) {
                val obj = array.optJSONObject(i) ?: continue
                val paid = getNumber(obj, "paid", "given")
                val name = obj.optString("name").trim()
                if (paid > 0 && name.isNotBlank()) entries.add("★  $name  •  ${money(paid)}")
            }
        }
        collect(members); collect(advisors)
        val tickerCard = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(12), dp(9), dp(12), dp(9))
            background = GradientDrawable(GradientDrawable.Orientation.LEFT_RIGHT,
                intArrayOf(Color.rgb(0, 78, 59), Color.rgb(20, 42, 93), Color.rgb(93, 35, 89))).apply {
                cornerRadius = dp(16).toFloat(); setStroke(dp(2), Color.rgb(35, 220, 153))
            }
            elevation = dp(4).toFloat()
            layoutParams = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply {
                setMargins(dp(2), dp(3), dp(2), dp(8))
            }
        }
        tickerCard.addView(TextView(this).apply {
            text = "🔴  LIVE • পরিশোধিত সদস্যদের তালিকা"
            textSize = 12f; setTypeface(null, Typeface.BOLD); setTextColor(Color.rgb(124, 255, 190))
        })
        val moving = TextView(this).apply {
            text = if (entries.isEmpty()) "এখনো পরিশোধিত সদস্যের তথ্য পাওয়া যায়নি" else entries.joinToString("     ✦     ")
            textSize = 15f; setTypeface(null, Typeface.BOLD); setTextColor(Color.rgb(255, 224, 145))
            isSingleLine = true; ellipsize = android.text.TextUtils.TruncateAt.MARQUEE
            marqueeRepeatLimit = -1; isSelected = true; setPadding(0, dp(5), 0, 0)
        }
        tickerCard.addView(moving, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT))
        tickerCard.addView(TextView(this).apply {
            text = "প্রদর্শিত অঙ্ক সদস্যের মোট পরিশোধিত হিসাব; প্রতিদিনের আলাদা লেনদেন নয়।"
            textSize = 9f; setTextColor(Color.rgb(198, 225, 211)); setPadding(0, dp(3), 0, 0)
        })
        content.addView(tickerCard)
    }

    private fun percent(value: Double, total: Double): Int =
        if (total <= 0.0) 0 else ((value / total) * 100.0).toInt().coerceIn(0, 100)

    private fun tintColor(color: Int, factor: Float): Int {
        val f = factor.coerceIn(0f, 1f)
        return Color.rgb((Color.red(color) * f).toInt(), (Color.green(color) * f).toInt(), (Color.blue(color) * f).toInt())
    }

    private fun lighten(color: Int): Int = Color.rgb(
        (Color.red(color) + 255) / 2, (Color.green(color) + 255) / 2, (Color.blue(color) + 255) / 2
    )

    private fun addHero(updatedAt: String) {
        val card = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(dp(16), dp(15), dp(16), dp(15))
            background = GradientDrawable(GradientDrawable.Orientation.TL_BR,
                intArrayOf(Color.argb(238, 3, 55, 38), Color.argb(235, 1, 35, 26))).apply {
                cornerRadius = dp(20).toFloat()
                setStroke(dp(1), Color.rgb(207, 166, 68))
            }
            elevation = dp(4).toFloat()
            layoutParams = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT).apply { setMargins(dp(2), dp(5), dp(2), dp(12)) }
        }
        val title = TextView(this).apply {
            text = "🌙  পবিত্র রমজান • মানবতার সেবায় একসাথে"
            textSize = 16f; setTypeface(null, Typeface.BOLD)
            setTextColor(Color.rgb(255, 222, 145)); gravity = Gravity.CENTER
        }
        card.addView(title)
        val subtitle = TextView(this).apply {
            text = "স্বচ্ছতা • সহযোগিতা • দায়িত্বশীলতা"
            textSize = 12f; setTextColor(Color.rgb(218, 235, 221)); gravity = Gravity.CENTER
            setPadding(0, dp(5), 0, 0)
        }
        card.addView(subtitle)
        if (updatedAt.isNotBlank()) {
            val update = TextView(this).apply {
                text = "সর্বশেষ আপডেট: $updatedAt"; textSize = 10f
                setTextColor(Color.rgb(166, 199, 177)); gravity = Gravity.CENTER
                setPadding(0, dp(6), 0, 0)
            }
            card.addView(update)
        }
        content.addView(card)
    }

    private fun addSectionTitle(title: String) {
        val text = TextView(this).apply {
            text = title
            textSize = 17f
            setTypeface(null, Typeface.BOLD)
            setTextColor(Color.rgb(255, 220, 135))
            setPadding(dp(4), dp(10), dp(4), dp(8))
        }
        content.addView(text)
    }

    // 🌟 সামারি গ্রিড ক্যালকুলেশন (যাতে জিরো না দেখিয়ে সঠিক সংখ্যা দেখায়)
    private fun addSummaryGrid(summary: JSONObject, members: JSONArray, advisors: JSONArray) {
        val totalPledged = getNumber(summary, "totalPledged")
        val totalPaid = getNumber(summary, "totalPaid")
        val totalDue = getNumber(summary, "totalDue")

        // ব্যাকএন্ড থেকে সরাসরি সংখ্যা না আসলেও যাতে নিজে হিসাব করে সঠিক লোকসংখ্যা দেখাতে পারে
        var totalPeople = getNumber(summary, "totalPeople", "memberCount").toInt()
        if (totalPeople <= 0) {
            totalPeople = members.length() + advisors.length()
        }

        var paidPeople = getNumber(summary, "paidPeople").toInt()
        var unpaidPeople = getNumber(summary, "unpaidPeople").toInt()

        // যদি ব্যাকএন্ড থেকে কাউন্ট না আসে তবে মেম্বার ও এডভাইজার লুপ চালিয়ে নিজে হিসাব করে নেবে
        if (paidPeople == 0 && unpaidPeople == 0 && totalPeople > 0) {
            val allList = mutableListOf<JSONObject>()
            for (i in 0 until members.length()) members.optJSONObject(i)?.let { allList.add(it) }
            for (i in 0 until advisors.length()) advisors.optJSONObject(i)?.let { allList.add(it) }

            allList.forEach { obj ->
                val p = getNumber(obj, "pledged", "amount")
                val d = getNumber(obj, "paid", "given")
                if (p > 0.0 && d >= p) {
                    paidPeople++
                } else {
                    unpaidPeople++
                }
            }
        }

        val grid = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        val row1 = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        val row2 = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }

        addSummaryItem(row1, "💰 মোট অঙ্গীকার", money(totalPledged), primaryColor)
        addSummaryItem(row1, "✅ মোট দিয়েছে", money(totalPaid), Color.rgb(46, 125, 50))

        addSummaryItem(row2, "⏳ মোট বাকি", money(totalDue), Color.rgb(230, 126, 34))
        addSummaryItem(row2, "👥 মোট মানুষ", "$totalPeople জন", Color.rgb(52, 73, 94))

        grid.addView(row1)
        grid.addView(row2)
        content.addView(grid)
    }

    private fun addSummaryItem(row: LinearLayout, title: String, value: String, accent: Int) {
        val card = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(dp(8), dp(12), dp(8), dp(12))
            background = GradientDrawable().apply {
                cornerRadius = dp(15).toFloat()
                setColor(tintColor(accent, 0.25f))
                setStroke(dp(1), accent)
            }
            elevation = dp(2).toFloat()
            layoutParams = LinearLayout.LayoutParams(0, dp(76), 1f).apply {
                setMargins(dp(3), dp(3), dp(3), dp(3))
            }
        }

        val titleView = TextView(this).apply {
            text = title
            textSize = 10f
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
        }
        card.addView(titleView)

        val valueView = TextView(this).apply {
            text = value
            textSize = 13f
            setTypeface(null, Typeface.BOLD)
            setTextColor(accent)
            gravity = Gravity.CENTER
            setPadding(0, dp(4), 0, 0)
        }
        card.addView(valueView)
        row.addView(card)
    }

    private fun addStatisticsCharts(summary: JSONObject, members: JSONArray, advisors: JSONArray) {
        var pledged = getNumber(summary, "totalPledged")
        var paid = getNumber(summary, "totalPaid")
        var due = getNumber(summary, "totalDue")
        val people = mutableListOf<JSONObject>()
        for (i in 0 until members.length()) members.optJSONObject(i)?.let { people.add(it) }
        for (i in 0 until advisors.length()) advisors.optJSONObject(i)?.let { people.add(it) }
        if (pledged <= 0.0) pledged = people.sumOf { getNumber(it, "pledged", "amount", "donation") }
        if (paid <= 0.0) paid = people.sumOf { getNumber(it, "paid", "given") }
        if (due <= 0.0) due = (pledged - paid).coerceAtLeast(0.0)
        val paidCount = people.count { getNumber(it, "paid", "given") > 0.0 }
        val unpaidCount = (people.size - paidCount).coerceAtLeast(0)

        val panel = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL; setPadding(dp(15), dp(15), dp(15), dp(15))
            background = GradientDrawable().apply { cornerRadius = dp(20).toFloat(); setColor(Color.rgb(5, 45, 33)); setStroke(dp(1), Color.rgb(65, 132, 94)) }
            layoutParams = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply { setMargins(dp(2), dp(3), dp(2), dp(12)) }
        }
        val total = pledged.coerceAtLeast(1.0)
        addChartRow(panel, "মোট অঙ্গীকার • 100%", pledged, pledged, Color.rgb(231, 190, 75))
        addChartRow(panel, "মোট আদায় • ${percent(paid, pledged)}%", paid, total, Color.rgb(35, 190, 120))
        addChartRow(panel, "বাকি • ${percent(due, pledged)}%", due, total, Color.rgb(242, 145, 55))
        val divider = View(this).apply { setBackgroundColor(Color.rgb(49, 92, 69)) }
        panel.addView(divider, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(1)).apply { setMargins(0, dp(9), 0, dp(9)) })
        val countTitle = TextView(this).apply { text = "👥 সদস্যের অবস্থা"; textSize = 13f; setTypeface(null, Typeface.BOLD); setTextColor(Color.rgb(255, 222, 145)) }
        panel.addView(countTitle)
        val countRow = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL; setPadding(0, dp(8), 0, 0) }
        val paidBox = chartCountBox("দিয়েছে", "$paidCount জন", Color.rgb(35, 190, 120))
        val unpaidBox = chartCountBox("এখনো দেয়নি", "$unpaidCount জন", Color.rgb(231, 91, 78))
        countRow.addView(paidBox, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))
        countRow.addView(unpaidBox, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))
        panel.addView(countRow)
        content.addView(panel)
    }

    private fun addChartRow(parent: LinearLayout, label: String, amount: Double, max: Double, color: Int) {
        val row = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(0, dp(5), 0, dp(5)) }
        val line = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL }
        val name = TextView(this).apply { text = label; textSize = 12f; setTextColor(Color.rgb(218, 233, 220)) }
        val value = TextView(this).apply { text = money(amount); textSize = 12f; setTypeface(null, Typeface.BOLD); setTextColor(color); gravity = Gravity.END }
        line.addView(name, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)); line.addView(value)
        row.addView(line)
        val track = android.widget.FrameLayout(this).apply { background = GradientDrawable().apply { cornerRadius = dp(8).toFloat(); setColor(Color.rgb(25, 73, 54)) }; clipToOutline = true }
        val fill = View(this).apply { background = GradientDrawable().apply { cornerRadius = dp(8).toFloat(); setColor(color) } }
        val ratio = if (max > 0) (amount / max).toFloat().coerceIn(0f, 1f) else 0f
        track.addView(fill, android.widget.FrameLayout.LayoutParams(0, dp(9)))
        track.post { fill.layoutParams = android.widget.FrameLayout.LayoutParams((track.width * ratio).toInt().coerceAtLeast(if (amount > 0) dp(4) else 0), dp(9), Gravity.START) }
        row.addView(track, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(9)).apply { setMargins(0, dp(5), 0, 0) })
        parent.addView(row)
    }

    private fun chartCountBox(label: String, value: String, color: Int): LinearLayout {
        val box = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(dp(10), dp(9), dp(10), dp(9)); background = GradientDrawable().apply { cornerRadius = dp(13).toFloat(); setColor(Color.rgb(8, 61, 43)); setStroke(dp(1), color) } }
        box.addView(TextView(this).apply { text = label; textSize = 11f; setTextColor(Color.rgb(200, 220, 205)) })
        box.addView(TextView(this).apply { text = value; textSize = 16f; setTypeface(null, Typeface.BOLD); setTextColor(color); setPadding(0, dp(3), 0, 0) })
        return box
    }

    private fun addAdvisors(advisors: JSONArray) {
        for (i in 0 until advisors.length()) {
            val obj = advisors.optJSONObject(i) ?: continue
            addAdvisorCard(
                obj.optString("name").trim(),
                obj.optString("role").trim(),
                obj.optString("phone").trim(),
                firstNonEmpty(obj, "image", "photo", "imageName", "picture"),
                getNumber(obj, "pledged", "amount", "donation"),
                getNumber(obj, "paid", "given"),
                getNumber(obj, "due", "remaining")
            )
        }
    }

    private fun addAdvisorCard(
        name: String, role: String, phone: String, imageName: String,
        pledged: Double, paid: Double, due: Double
    ) {
        val advisorPalette = intArrayOf(Color.rgb(104, 58, 18), Color.rgb(83, 35, 74), Color.rgb(20, 75, 105), Color.rgb(22, 91, 69))
        val advisorAccent = advisorPalette[(name.hashCode().ushr(1) % advisorPalette.size)]
        val card = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(16), dp(16), dp(16), dp(16))
            background = GradientDrawable(
                GradientDrawable.Orientation.TL_BR,
                intArrayOf(tintColor(advisorAccent, 0.92f), tintColor(advisorAccent, 0.68f))
            ).apply {
                cornerRadius = dp(22).toFloat()
                setStroke(dp(2), lighten(advisorAccent))
            }
            elevation = dp(5).toFloat()
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply { setMargins(dp(2), dp(5), dp(2), dp(12)) }
        }

        val badge = TextView(this).apply {
            text = "🌟  সম্মানিত উপদেষ্টা"
            textSize = 12f
            setTypeface(null, Typeface.BOLD)
            setTextColor(Color.rgb(255, 218, 130))
        }
        card.addView(badge)

        val profile = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(0, dp(10), 0, dp(10))
        }

        val image = ImageView(this).apply {
            setImageResource(getDrawableId(imageName, name))
            scaleType = ImageView.ScaleType.CENTER_CROP
            background = GradientDrawable().apply {
                shape = GradientDrawable.OVAL
                setColor(Color.WHITE)
                setStroke(dp(3), advisorGold)
            }
            clipToOutline = true
        }
        profile.addView(image, LinearLayout.LayoutParams(dp(82), dp(82)))

        val info = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f).apply {
                setMargins(dp(14), 0, 0, 0)
            }
        }

        val nameView = TextView(this).apply {
            text = name.ifBlank { "নাম পাওয়া যায়নি" }
            textSize = 18f
            setTypeface(null, Typeface.BOLD)
            setTextColor(Color.rgb(255, 239, 196))
        }
        info.addView(nameView)

        if (role.isNotBlank()) {
            val roleView = TextView(this).apply {
                text = role
                textSize = 13f
                setTextColor(Color.rgb(199, 220, 202))
                setPadding(0, dp(4), 0, 0)
            }
            info.addView(roleView)
        }

        val amountsText = TextView(this).apply {
            text = "ধার্য: ${money(pledged)}  |  দিয়েছে: ${money(paid)}"
            textSize = 12f
            setTypeface(null, Typeface.BOLD)
            setTextColor(Color.rgb(255, 220, 145))
            setPadding(0, dp(6), 0, 0)
        }
        info.addView(amountsText)
        profile.addView(info)
        card.addView(profile)

        val bottomRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply { setMargins(0, dp(8), 0, 0) }
        }

        val isPaid = paid >= pledged && pledged > 0.0
        val statusButton = TextView(this).apply {
            text = if (isPaid) "পরিশোধিত ✓" else "অপরিশোধিত ✗  •  ${money(due)} বকেয়া"
            gravity = Gravity.CENTER
            textSize = 12f
            setTypeface(null, Typeface.BOLD)
            setTextColor(Color.WHITE)
            background = GradientDrawable().apply {
                cornerRadius = dp(12).toFloat()
                setColor(if (isPaid) Color.rgb(46, 125, 50) else Color.rgb(192, 57, 43))
            }
            setPadding(dp(12), dp(10), dp(12), dp(10))
            layoutParams = LinearLayout.LayoutParams(0, dp(42), 1f).apply {
                setMargins(0, 0, dp(6), 0)
            }
        }
        bottomRow.addView(statusButton)

        if (phone.isNotBlank()) {
            val callButton = TextView(this).apply {
                text = "📞 কল করুন"
                gravity = Gravity.CENTER
                textSize = 13f
                setTypeface(null, Typeface.BOLD)
                setTextColor(Color.WHITE)
                background = GradientDrawable().apply {
                    cornerRadius = dp(12).toFloat()
                    setColor(primaryColor)
                }
                setPadding(dp(12), dp(10), dp(12), dp(10))
                setOnClickListener { dial(phone) }
            }
            bottomRow.addView(callButton)
        }

        card.addView(bottomRow)
        content.addView(card)
    }

    private fun addMembers(members: JSONArray) {
        if (members.length() == 0) {
            val empty = TextView(this).apply {
                text = "বর্তমানে কোনো সদস্যের তথ্য পাওয়া যায়নি।"
                textSize = 14f
                gravity = Gravity.CENTER
                setTextColor(textGray)
                setPadding(dp(20), dp(30), dp(20), dp(30))
            }
            content.addView(empty)
            return
        }

        for (i in 0 until members.length()) {
            val obj = members.optJSONObject(i) ?: continue
            addMemberCard(
                obj.optString("name").trim(),
                obj.optString("role").trim(),
                obj.optString("phone").trim(),
                firstNonEmpty(obj, "image", "photo", "imageName", "picture"),
                getNumber(obj, "pledged", "amount", "donation"),
                getNumber(obj, "paid", "given"),
                getNumber(obj, "due", "remaining")
            )
        }
    }

    private fun addMemberCard(
        name: String, role: String, phone: String, imageName: String,
        pledged: Double, paid: Double, due: Double
    ) {
        val memberAccents = intArrayOf(Color.rgb(225, 72, 125), Color.rgb(41, 145, 205), Color.rgb(151, 83, 190), Color.rgb(225, 132, 38), Color.rgb(22, 160, 133), Color.rgb(205, 74, 64), Color.rgb(194, 153, 35), Color.rgb(67, 139, 94))
        val accentIndex = name.hashCode().ushr(1) % memberAccents.size
        val accent = memberAccents[accentIndex]
        val card = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(14), dp(14), dp(14), dp(14))
            background = GradientDrawable(GradientDrawable.Orientation.TL_BR,
                intArrayOf(tintColor(accent, 0.92f), tintColor(accent, 0.68f))).apply {
                cornerRadius = dp(20).toFloat()
                setStroke(dp(2), lighten(accent))
            }
            elevation = dp(3).toFloat()
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply { setMargins(dp(2), dp(5), dp(2), dp(10)) }
        }

        val topLayout = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }

        val image = ImageView(this).apply {
            setImageResource(getDrawableId(imageName, name))
            scaleType = ImageView.ScaleType.CENTER_CROP
            background = GradientDrawable().apply {
                cornerRadius = dp(14).toFloat()
                setColor(Color.rgb(17, 89, 62))
            }
            clipToOutline = true
        }
        topLayout.addView(image, LinearLayout.LayoutParams(dp(60), dp(60)))

        val info = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f).apply {
                setMargins(dp(12), 0, dp(8), 0)
            }
        }

        val nameView = TextView(this).apply {
            text = name.ifBlank { "নাম পাওয়া যায়নি" }
            textSize = 15f
            setTypeface(null, Typeface.BOLD)
            setTextColor(textDark)
        }
        info.addView(nameView)

        if (role.isNotBlank()) {
            val roleView = TextView(this).apply {
                text = role
                textSize = 11f
                setTextColor(textGray)
                setPadding(0, dp(2), 0, 0)
            }
            info.addView(roleView)
        }

        val detailsView = TextView(this).apply {
            text = "ধার্য: ${money(pledged)}   দিয়েছে: ${money(paid)}"
            textSize = 11f
            setTypeface(null, Typeface.BOLD)
            setTextColor(textDark)
            setPadding(0, dp(4), 0, 0)
        }
        info.addView(detailsView)
        topLayout.addView(info)

        if (phone.isNotBlank()) {
            val callIconButton = TextView(this).apply {
                text = "📞"
                gravity = Gravity.CENTER
                textSize = 18f
                setTextColor(Color.WHITE)
                background = GradientDrawable().apply {
                    shape = GradientDrawable.OVAL
                    setColor(primaryColor)
                }
                setOnClickListener { dial(phone) }
            }
            topLayout.addView(callIconButton, LinearLayout.LayoutParams(dp(42), dp(42)))
        }

        card.addView(topLayout)

        val isPaid = paid >= pledged && pledged > 0.0
        val memberStatusButton = TextView(this).apply {
            text = if (isPaid) "পরিশোধিত ✓" else "অপরিশোধিত ✗  •  ${money(due)} বকেয়া"
            gravity = Gravity.CENTER
            textSize = 12f
            setTypeface(null, Typeface.BOLD)
            setTextColor(Color.WHITE)
            background = GradientDrawable().apply {
                cornerRadius = dp(10).toFloat()
                setColor(if (isPaid) Color.rgb(46, 125, 50) else Color.rgb(192, 57, 43))
            }
            setPadding(dp(10), dp(8), dp(10), dp(8))
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply { setMargins(0, dp(10), 0, 0) }
        }
        card.addView(memberStatusButton)
        content.addView(card)
    }

    private fun addSupervisor(name: String, role: String, imageRes: Int, phone: String) {
        val card = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(14), dp(14), dp(14), dp(14))
            background = GradientDrawable().apply {
                cornerRadius = dp(18).toFloat()
                setColor(Color.rgb(5, 48, 35))
                setStroke(dp(1), Color.rgb(207, 166, 68))
            }
            elevation = dp(2).toFloat()
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply { setMargins(dp(2), dp(5), dp(2), dp(8)) }
        }

        val image = ImageView(this).apply {
            setImageResource(imageRes)
            scaleType = ImageView.ScaleType.CENTER_CROP
            background = GradientDrawable().apply {
                cornerRadius = dp(14).toFloat()
                setColor(Color.rgb(17, 89, 62))
            }
            clipToOutline = true
        }
        card.addView(image, LinearLayout.LayoutParams(dp(64), dp(64)))

        val info = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f).apply {
                setMargins(dp(12), 0, 0, 0)
            }
        }

        val nameView = TextView(this).apply {
            text = name
            textSize = 16f
            setTypeface(null, Typeface.BOLD)
            setTextColor(textDark)
        }
        info.addView(nameView)

        val roleView = TextView(this).apply {
            text = role
            textSize = 12f
            setTextColor(textGray)
            setPadding(0, dp(3), 0, 0)
        }
        info.addView(roleView)
        card.addView(info)

        if (phone.isNotBlank()) {
            card.addView(createSmallCallButton(phone))
        }

        content.addView(card)
    }

    private fun createSmallCallButton(phone: String): TextView {
        return TextView(this).apply {
            text = "📞"
            gravity = Gravity.CENTER
            textSize = 19f
            setTextColor(Color.WHITE)
            background = GradientDrawable().apply {
                shape = GradientDrawable.OVAL
                setColor(primaryColor)
            }
            setOnClickListener { dial(phone) }
            layoutParams = LinearLayout.LayoutParams(dp(48), dp(48))
        }
    }

    private fun addNotice() {
        val card = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(16), dp(16), dp(16), dp(16))
            background = GradientDrawable().apply {
                cornerRadius = dp(18).toFloat()
                setColor(Color.rgb(5, 48, 35))
                setStroke(dp(1), Color.rgb(68, 133, 98))
            }
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply { setMargins(dp(2), dp(8), dp(2), dp(20)) }
        }

        val title = TextView(this).apply {
            text = "📌 গুরুত্বপূর্ণ তথ্য"
            textSize = 15f
            setTypeface(null, Typeface.BOLD)
            setTextColor(Color.rgb(255, 218, 130))
        }
        card.addView(title)

        val text = TextView(this).apply {
            text = "রমজান সহায়তা ফান্ডের সকল তথ্য স্বচ্ছতা ও সঠিক হিসাবের জন্য নিয়মিত আপডেট করা হয়।"
            textSize = 13f
            setTextColor(Color.rgb(202, 222, 207))
            setPadding(0, dp(7), 0, 0)
        }
        card.addView(text)
        content.addView(card)
    }

    // 🌟 ছবি ম্যাপিং (আপনার দেওয়া ১০ জনের ছবি ও নাম এবং শ্যাডো প্লেসহোল্ডার)
    private fun getDrawableId(resourceName: String?, personName: String?): Int {
        var name = resourceName?.trim()?.lowercase() ?: ""

        // যদি সরাসরি ড্রয়েবল নাম না থাকে, তবে নামের অংশ দিয়ে মিলিয়ে নেওয়া
        if (name.isBlank() && !personName.isNullOrBlank()) {
            val p = personName.trim()
            if (p.contains("আজগর")) name = "advisor_azgar_ali"
            else if (p.contains("জহির")) name = "advisor_jahir_raihan"
            else if (p.contains("আলমগীর")) name = "alamgir_hossain"
            else if (p.contains("টুটুল")) name = "mujahid_tutul"
            else if (p.contains("সাইফুল্লাহ")) name = "saifullah_gazi"
            else if (p.contains("সোহেল")) name = "sohel_mollah"
            else if (p.contains("আব্দুল্লাহ")) name = "abdullah_gazi"
            else if (p.contains("রাজা")) name = "rafiuzzaman_raja"
            else if (p.contains("রাসেল")) name = "raisul_islam_rasel"
        }

        // এক্সটেনশন (যেমন .jpg বা .png) থাকলে তা কেটে ফেলা
        name = name.substringBefore(".")

        if (name.isBlank()) {
            val placeholderId = resources.getIdentifier("ic_user_placeholder", "drawable", packageName)
            return if (placeholderId != 0) placeholderId else android.R.drawable.ic_menu_my_calendar
        }

        val id = resources.getIdentifier(name, "drawable", packageName)
        if (id != 0) return id

        // ছবি খুঁজে না পেলে শ্যাডো প্লেসহোল্ডার দেখাবে
        val placeholderId = resources.getIdentifier("ic_user_placeholder", "drawable", packageName)
        return if (placeholderId != 0) placeholderId else android.R.drawable.ic_menu_my_calendar
    }
    private fun firstNonEmpty(obj: JSONObject, vararg keys: String): String {
        for (key in keys) {
            val value = obj.optString(key, "").trim()
            if (value.isNotBlank()) return value
        }
        return ""
    }

    private fun getNumber(obj: JSONObject?, vararg keys: String): Double {
        if (obj == null) return 0.0
        for (key in keys) {
            val value = obj.opt(key)
            when (value) {
                is Number -> return value.toDouble()
                is String -> {
                    val clean = value.replace(",", "").replace("৳", "").trim()
                    val number = clean.toDoubleOrNull()
                    if (number != null) return number
                }
            }
        }
        return 0.0
    }

    private fun money(amount: Double): String {
        return "৳ " + String.format(java.util.Locale.US, "%,.0f", amount)
    }

    private fun dial(phone: String) {
        val clean = phone.trim().replace(" ", "")
        if (clean.isBlank()) return
        try {
            val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:$clean"))
            startActivity(intent)
        } catch (e: Exception) {
            Toast.makeText(this, "ফোন করার অপশন পাওয়া যায়নি।", Toast.LENGTH_SHORT).show()
        }
    }

    private fun showError(message: String) {
        content.removeAllViews()
        val box = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(dp(24), dp(50), dp(24), dp(50))
        }

        val icon = TextView(this).apply {
            text = "⚠️"
            textSize = 42f
            gravity = Gravity.CENTER
        }
        box.addView(icon)

        val error = TextView(this).apply {
            text = message
            textSize = 14f
            setTextColor(Color.rgb(150, 60, 50))
            gravity = Gravity.CENTER
            setPadding(0, dp(10), 0, dp(15))
        }
        box.addView(error)

        val retry = TextView(this).apply {
            text = "↻ আবার চেষ্টা করুন"
            textSize = 14f
            setTypeface(null, Typeface.BOLD)
            gravity = Gravity.CENTER
            setTextColor(Color.WHITE)
            background = GradientDrawable().apply {
                cornerRadius = dp(14).toFloat()
                setColor(primaryColor)
            }
            setPadding(dp(20), dp(12), dp(20), dp(12))
            setOnClickListener { loadRamadanData() }
        }
        box.addView(retry)
        content.addView(box)
    }

    private fun dp(value: Int): Int {
        return (value * resources.displayMetrics.density).roundToInt()
    }
}