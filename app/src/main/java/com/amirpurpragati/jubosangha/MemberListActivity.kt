package com.amirpurpragati.jubosangha

import android.content.Intent
import android.graphics.BitmapFactory
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.net.Uri
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.view.ViewGroup.LayoutParams.MATCH_PARENT
import android.view.ViewGroup.LayoutParams.WRAP_CONTENT
import android.view.animation.AccelerateDecelerateInterpolator
import android.widget.EditText
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import org.json.JSONArray
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.net.HttpURLConnection
import java.net.URL
import java.nio.charset.StandardCharsets
import java.util.Date
import java.util.Locale
import java.util.concurrent.Executors
import kotlin.math.max
import java.text.SimpleDateFormat

class MemberListActivity : AppCompatActivity() {

    companion object {
        private const val API_URL = ApiConfig.BASE_URL
        private const val DEEP_GREEN = 0xFF073B35.toInt()
        private const val EMERALD = 0xFF087F72.toInt()
        private const val TEAL = 0xFF12A58D.toInt()
        private const val GOLD = 0xFFD6B76C.toInt()
        private const val INK = 0xFF173B37.toInt()
        private const val MUTED = 0xFF607A76.toInt()
        private const val RED = 0xFFB42332.toInt()
        private const val GREEN = 0xFF087A4B.toInt()
        private const val BG = 0xFFF1F7F5.toInt()
    }

    private data class Member(
        val json: JSONObject,
        val serial: String,
        val name: String,
        val father: String,
        val mobile: String,
        val due: Double,
        val dueMonths: Int?,
        val imageUrl: String
    )

    private lateinit var memberContainer: LinearLayout
    private lateinit var loadingText: TextView
    private lateinit var emptyText: TextView
    private lateinit var searchInput: EditText
    private lateinit var totalValue: TextView
    private lateinit var activeValue: TextView
    private lateinit var inactiveValue: TextView

    private val apiExecutor = Executors.newSingleThreadExecutor()
    private val imageExecutor = Executors.newFixedThreadPool(3)
    private val members = mutableListOf<Member>()
    private var selectedFilter = "all"
    private var searchQuery = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_member_list)
        bindViews()
        setupActions()
        showLoadingState()
        loadMembers()
    }

    private fun bindViews() {
        memberContainer = findViewById(R.id.memberContainer)
        loadingText = findViewById(R.id.memberLoadingText)
        emptyText = findViewById(R.id.memberEmptyText)
        searchInput = findViewById(R.id.memberSearch)
        totalValue = findViewById(R.id.totalMembersValue)
        activeValue = findViewById(R.id.activeMembersValue)
        inactiveValue = findViewById(R.id.inactiveMembersValue)
    }

    private fun setupActions() {
        findViewById<TextView>(R.id.memberBackButton).setOnClickListener { finish() }
        findViewById<TextView>(R.id.memberRefreshButton).setOnClickListener {
            showLoadingState()
            loadMembers()
        }
        searchInput.addTextChangedListener(object : android.text.TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) = Unit
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                searchQuery = s?.toString()?.trim().orEmpty()
                renderMembers()
            }
            override fun afterTextChanged(s: android.text.Editable?) = Unit
        })
        findViewById<TextView>(R.id.filterAll).setOnClickListener { setFilter("all") }
        findViewById<TextView>(R.id.filterActive).setOnClickListener { setFilter("active") }
        findViewById<TextView>(R.id.filterInactive).setOnClickListener { setFilter("inactive") }
    }

    private fun setFilter(filter: String) {
        selectedFilter = filter
        val all = findViewById<TextView>(R.id.filterAll)
        val active = findViewById<TextView>(R.id.filterActive)
        val inactive = findViewById<TextView>(R.id.filterInactive)
        listOf(all, active, inactive).forEach {
            it.background = pill(0xFFE4EBF0.toInt())
            it.setTextColor(INK)
        }
        val selected = when (filter) { "active" -> active; "inactive" -> inactive; else -> all }
        selected.background = pill(0xFF1747D1.toInt())
        selected.setTextColor(Color.WHITE)
        renderMembers()
    }

    private fun loadMembers() {
        apiExecutor.execute {
            val result = try {
                val connection = (URL(API_URL + "?action=getPaymentMemberList").openConnection() as HttpURLConnection).apply {
                    requestMethod = "GET"
                    connectTimeout = 20000
                    readTimeout = 30000
                }
                val code = connection.responseCode
                val stream = if (code in 200..299) connection.inputStream else connection.errorStream
                val response = stream?.use { BufferedReader(InputStreamReader(it, StandardCharsets.UTF_8)).readText() }.orEmpty()
                connection.disconnect()
                JSONObject(response.trim())
            } catch (e: Exception) {
                JSONObject().put("success", false).put("message", "API সমস্যা: ${e.message ?: "Unknown error"}")
            }
            runOnUiThread { handleMemberResponse(result) }
        }
    }

    private fun handleMemberResponse(result: JSONObject) {
        if (!result.optBoolean("success", false)) {
            showErrorState(result.optString("message", "সদস্য তালিকা পাওয়া যায়নি।"))
            return
        }
        val data = result.optJSONArray("data")
        if (data == null) { showEmptyState(); return }
        members.clear()
        for (i in 0 until data.length()) {
            val obj = data.optJSONObject(i) ?: continue
            val serial = firstValue(obj, "serial", "memberId", "member_id", "id").ifBlank { (i + 1).toString() }
            val name = firstValue(obj, "name", "memberName", "member_name").ifBlank { "নাম পাওয়া যায়নি" }
            val father = firstValue(obj, "father", "fatherName", "father_name").ifBlank { "তথ্য নেই" }
            val mobile = firstValue(obj, "mobile", "phone", "phoneNumber", "phone_number").trim()
            val due = firstNumber(obj, "due", "totalDue", "total_due", "balanceDue", "balance_due")
            val months = findDueMonths(obj)
            val image = firstValue(obj, "imageUrl", "image_url", "photoUrl", "photo_url", "profileImage", "profile_image", "photo", "image", "avatar")
            members.add(Member(obj, serial, name, father, mobile, due, months, image))
        }
        updateCounters()
        renderMembers()
    }

    private fun firstValue(obj: JSONObject, vararg keys: String): String {
        for (key in keys) {
            if (!obj.has(key) || obj.isNull(key)) continue
            val value = obj.optString(key, "").trim()
            if (value.isNotEmpty() && value != "null" && value != "undefined") return value
        }
        return ""
    }

    private fun firstNumber(obj: JSONObject, vararg keys: String): Double {
        for (key in keys) {
            if (!obj.has(key) || obj.isNull(key)) continue
            val raw = obj.optString(key, "").replace(",", "").replace("৳", "").trim()
            raw.toDoubleOrNull()?.let { return it }
        }
        return 0.0
    }

    // মাসের সংখ্যা না থাকলে পরিচিত date field থাকলে সেখান থেকে হিসাবের চেষ্টা করে।
    private fun findDueMonths(obj: JSONObject): Int? {
        val monthValue = firstValue(obj, "dueMonths", "due_months", "monthsDue", "months_due", "arrearsMonths", "arrears_months", "dueMonthCount")
        monthValue.toIntOrNull()?.let { return it.coerceAtLeast(0) }
        val dateValue = firstValue(obj, "dueSince", "due_since", "dueStartDate", "due_start_date", "firstDueDate", "first_due_date")
        if (dateValue.isBlank()) return null
        val patterns = listOf("yyyy-MM-dd", "dd/MM/yyyy", "dd-MM-yyyy", "yyyy/MM/dd")
        for (pattern in patterns) {
            try {
                val date = SimpleDateFormat(pattern, Locale.US).apply { isLenient = false }.parse(dateValue) ?: continue
                val now = Date()
                val from = java.util.Calendar.getInstance().apply { time = date }
                val to = java.util.Calendar.getInstance().apply { time = now }
                val months = (to.get(java.util.Calendar.YEAR) - from.get(java.util.Calendar.YEAR)) * 12 +
                    (to.get(java.util.Calendar.MONTH) - from.get(java.util.Calendar.MONTH))
                return months.coerceAtLeast(0)
            } catch (_: Exception) { }
        }
        return null
    }

    private fun updateCounters() {
        totalValue.text = members.size.toString()
        activeValue.text = members.count { it.due <= 0.0 }.toString()
        inactiveValue.text = members.count { it.due > 0.0 }.toString()
    }

    private fun renderMembers() {
        if (!::memberContainer.isInitialized) return
        memberContainer.removeAllViews()
        loadingText.visibility = View.GONE
        emptyText.visibility = View.GONE
        val filtered = members.filter { member ->
            val statusMatch = when (selectedFilter) {
                "active" -> member.due <= 0.0
                "inactive" -> member.due > 0.0
                else -> true
            }
            val queryMatch = searchQuery.isBlank() || listOf(member.serial, member.name, member.father, member.mobile)
                .any { it.contains(searchQuery, ignoreCase = true) }
            statusMatch && queryMatch
        }
        filtered.forEach { member ->
            memberContainer.addView(createMemberCard(member), LinearLayout.LayoutParams(MATCH_PARENT, WRAP_CONTENT).apply {
                setMargins(dp(14), dp(8), dp(14), dp(8))
            })
        }
        if (filtered.isEmpty()) {
            emptyText.text = "কোনো সদস্য পাওয়া যায়নি"
            emptyText.visibility = View.VISIBLE
        }
    }

    private fun createMemberCard(member: Member): View {
        val hasDue = member.due > 0.0
        val shell = FrameLayout(this).apply {
            background = rounded(0xFFFFFFFF.toInt(), 22, if (hasDue) 0xFFE7A0A5.toInt() else 0xFF8BC9A8.toInt())
            elevation = dp(7).toFloat()
            cameraDistance = 12000 * resources.displayMetrics.density
            clipToPadding = false
            clipChildren = false
        }
        val front = createFrontFace(member)
        val back = createBackFace(member)
        shell.addView(front, FrameLayout.LayoutParams(MATCH_PARENT, WRAP_CONTENT))
        shell.addView(back, FrameLayout.LayoutParams(MATCH_PARENT, WRAP_CONTENT))
        back.visibility = View.GONE

        var showingBack = false
        fun flip() {
            val outgoing = if (showingBack) back else front
            val incoming = if (showingBack) front else back
            outgoing.animate().cancel()
            incoming.animate().cancel()
            outgoing.pivotX = outgoing.width / 2f
            outgoing.pivotY = outgoing.height / 2f
            outgoing.animate().rotationY(90f).setDuration(170).setInterpolator(AccelerateDecelerateInterpolator()).withEndAction {
                outgoing.visibility = View.GONE
                outgoing.rotationY = 0f
                incoming.visibility = View.VISIBLE
                incoming.rotationY = -90f
                incoming.pivotX = incoming.width / 2f
                incoming.pivotY = incoming.height / 2f
                incoming.animate().rotationY(0f).setDuration(220).setInterpolator(AccelerateDecelerateInterpolator()).start()
                showingBack = !showingBack
            }.start()
        }
        front.findViewWithTag<View>("due_button")?.setOnClickListener { flip() }
        back.findViewWithTag<View>("back_button")?.setOnClickListener { flip() }
        return shell
    }

    private fun createFrontFace(member: Member): LinearLayout {
        val hasDue = member.due > 0.0
        val card = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(14), dp(14), dp(14), dp(14))
            background = GradientDrawable(GradientDrawable.Orientation.TL_BR,
                if (hasDue) intArrayOf(0xFFFFF8F1.toInt(), 0xFFFFE9E3.toInt()) else intArrayOf(0xFFF1FFF7.toInt(), 0xFFE1F6EA.toInt())).apply {
                cornerRadius = dp(22).toFloat()
                setStroke(dp(1), if (hasDue) 0xFFE6B9A2.toInt() else 0xFFA8D8BA.toInt())
            }
        }
        val top = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL }
        val avatar = createAvatar(member)
        top.addView(avatar, LinearLayout.LayoutParams(dp(104), dp(104)))
        val details = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(dp(12), 0, 0, 0) }
        details.addView(label("সদস্য আইডি: ${member.serial}", 12f, MUTED, false))
        details.addView(label(member.name, 18f, DEEP_GREEN, true).apply { setPadding(0, dp(3), 0, dp(4)); maxLines = 3 })
        details.addView(label("পিতা: ${member.father}", 13f, INK, false).apply { maxLines = 2 })
        details.addView(label("মোবাইল: ${member.mobile.ifBlank { "নম্বর নেই" }}", 13f, INK, false))
        top.addView(details, LinearLayout.LayoutParams(0, WRAP_CONTENT, 1f))
        val badge = TextView(this).apply {
            text = if (hasDue) "নিষ্ক্রিয়" else "সক্রিয় ✓"
            textSize = 11f; setTextColor(Color.WHITE); setTypeface(null, Typeface.BOLD)
            gravity = Gravity.CENTER; background = pill(if (hasDue) 0xFFC43D43.toInt() else GREEN)
            setPadding(dp(9), dp(6), dp(9), dp(6))
        }
        top.addView(badge)
        card.addView(top)
        card.addView(label(if (hasDue) "মোট বকেয়া: ৳ ${formatMoney(member.due)}" else "চাঁদা পরিশোধিত • বকেয়া ৳ ০", 15f, if (hasDue) RED else GREEN, true).apply {
            setPadding(dp(2), dp(10), 0, dp(2))
        })

        val buttons = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER; setPadding(0, dp(10), 0, 0) }
        val call = actionButton("☎  কল করুন", GREEN, Color.WHITE)
        call.setOnClickListener { dial(member.mobile) }
        buttons.addView(call, LinearLayout.LayoutParams(0, dp(48), 1f).apply { marginEnd = dp(6) })
        val dueButton = actionButton("▣  বকেয়া দেখুন", 0xFF1747D1.toInt(), Color.WHITE).apply { tag = "due_button" }
        dueButton.setOnClickListener { /* replaced by parent flip listener */ }
        buttons.addView(dueButton, LinearLayout.LayoutParams(0, dp(48), 1f).apply { marginStart = dp(6) })
        card.addView(buttons)
        return card
    }

    private fun createBackFace(member: Member): LinearLayout {
        // পেছনের কার্ডে শুধু বকেয়ার পরিমাণ দেখানো হবে; সময়কাল/সতর্কবার্তার আলাদা প্যানেল থাকবে না।
        val outer = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(dp(18), dp(18), dp(18), dp(18))
            background = GradientDrawable(GradientDrawable.Orientation.TL_BR,
                intArrayOf(0xFF052F2B.toInt(), 0xFF087B68.toInt(), 0xFF063C36.toInt())).apply {
                cornerRadius = dp(22).toFloat()
                setStroke(dp(2), GOLD)
            }
        }
        val tv = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(dp(14), dp(18), dp(14), dp(18))
            background = GradientDrawable(GradientDrawable.Orientation.TL_BR,
                intArrayOf(0xFF102D2A.toInt(), 0xFF061C1A.toInt())).apply {
                cornerRadius = dp(18).toFloat()
                setStroke(dp(2), GOLD)
            }
            elevation = dp(4).toFloat()
        }
        tv.addView(label("বকেয়ার হিসাব", 16f, GOLD, true))
        tv.addView(label(member.name, 16f, Color.WHITE, true).apply {
            gravity = Gravity.CENTER
            setPadding(0, dp(8), 0, dp(4))
            maxLines = 2
        })
        tv.addView(label("৳ ${formatMoney(member.due)}", 34f,
            if (member.due > 0) 0xFFFFD76A.toInt() else 0xFF8DE0B2.toInt(), true).apply {
            gravity = Gravity.CENTER
            setPadding(0, dp(8), 0, dp(4))
        })
        if (member.due <= 0.0) {
            tv.addView(label("কোনো বকেয়া নেই", 13f, 0xFFB9F6D0.toInt(), true).apply {
                gravity = Gravity.CENTER
                setPadding(0, dp(4), 0, 0)
            })
        }
        outer.addView(tv, LinearLayout.LayoutParams(MATCH_PARENT, WRAP_CONTENT))

        val call = actionButton("☎  সদস্যকে কল করুন", GREEN, Color.WHITE)
        call.setOnClickListener { dial(member.mobile) }
        outer.addView(call, LinearLayout.LayoutParams(MATCH_PARENT, dp(48)).apply { topMargin = dp(12) })

        val back = TextView(this).apply {
            text = "↶  আগের কার্ডে ফিরুন"
            textSize = 13f
            setTextColor(Color.WHITE)
            setTypeface(null, Typeface.BOLD)
            gravity = Gravity.CENTER
            tag = "back_button"
            setPadding(dp(8), dp(10), dp(8), dp(4))
        }
        outer.addView(back, LinearLayout.LayoutParams(MATCH_PARENT, WRAP_CONTENT))
        return outer
    }

    private fun createAvatar(member: Member): FrameLayout {
        val holder = FrameLayout(this).apply {
            background = rounded(0xFFFFFDF6.toInt(), 54, GOLD)
            elevation = dp(5).toFloat()
            setPadding(dp(4), dp(4), dp(4), dp(4))
            clipChildren = true
            clipToPadding = true
        }
        val image = ImageView(this).apply {
            scaleType = ImageView.ScaleType.CENTER_CROP
            background = GradientDrawable(GradientDrawable.Orientation.TL_BR,
                intArrayOf(0xFF75D5FF.toInt(), 0xFF1678D3.toInt(), 0xFF073D91.toInt())).apply {
                shape = GradientDrawable.OVAL
                setStroke(dp(2), 0xFFE8F8FF.toInt())
            }
            clipToOutline = true
            // Drawable-এ সদস্যের ছবি থাকলে আগে সেটি দেখাবে।
            val localPhotoId = findMemberDrawable(member)
            if (localPhotoId != 0) setImageResource(localPhotoId) else setImageResource(android.R.drawable.ic_menu_myplaces)
            contentDescription = "${member.name} এর ছবি"
        }
        holder.addView(image, FrameLayout.LayoutParams(MATCH_PARENT, MATCH_PARENT))

        // API-তে ছবি URL থাকলে সেটি Drawable ছবির জায়গায় আপডেট হবে।
        val imageUrl = member.imageUrl
        if (imageUrl.startsWith("https://") || imageUrl.startsWith("http://")) {
            imageExecutor.execute {
                try {
                    val connection = (URL(imageUrl).openConnection() as HttpURLConnection).apply {
                        connectTimeout = 10000
                        readTimeout = 12000
                    }
                    val bitmap = connection.inputStream.use { BitmapFactory.decodeStream(it) }
                    connection.disconnect()
                    if (bitmap != null) runOnUiThread {
                        if (!isFinishing && image.parent != null) image.setImageBitmap(bitmap)
                    }
                } catch (_: Exception) { /* URL ব্যর্থ হলে Drawable-এর ছবি থাকবে */ }
            }
        }
        return holder
    }

    /** Drawable resource name-এর প্রচলিত কয়েকটি ধরন পরীক্ষা করে সদস্যের ছবি খুঁজে নেয়। */
    private fun findMemberDrawable(member: Member): Int {
        val serial = member.serial.trim()
        val normalizedName = member.name.lowercase(Locale.ROOT)
            .replace(Regex("[^a-z0-9]+"), "_").trim('_')
        val candidates = listOf(
            member.imageUrl.trim(),
            "member_$serial", "member$serial", "member_${serial.padStart(2, '0')}",
            "photo_$serial", "photo$serial", "photo_${serial.padStart(2, '0')}",
            "member_photo_$serial", "member_image_$serial", "profile_$serial", "profile$serial",
            "user_$serial", "user$serial", "img_$serial", "img$serial",
            "member_$normalizedName", "photo_$normalizedName", normalizedName
        ).filter { it.isNotBlank() }
        for (candidate in candidates) {
            val id = resources.getIdentifier(candidate, "drawable", packageName)
            if (id != 0) return id
        }
        return 0
    }

    private fun dial(number: String) {
        if (number.isBlank()) {
            Toast.makeText(this, "মোবাইল নম্বর পাওয়া যায়নি", Toast.LENGTH_SHORT).show()
            return
        }
        startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:${Uri.encode(number)}")))
    }

    private fun actionButton(textValue: String, color: Int, textColor: Int): TextView = TextView(this).apply {
        text = textValue; textSize = 14f; gravity = Gravity.CENTER
        setTextColor(textColor); setTypeface(null, Typeface.BOLD)
        background = rounded(color, 15, if (color == Color.WHITE) GOLD else null)
        setPadding(dp(8), dp(8), dp(8), dp(8))
        elevation = dp(2).toFloat()
    }

    private fun label(value: String, size: Float, color: Int, bold: Boolean): TextView = TextView(this).apply {
        text = value; textSize = size; setTextColor(color)
        setTypeface(null, if (bold) Typeface.BOLD else Typeface.NORMAL)
    }

    private fun showLoadingState() {
        memberContainer.removeAllViews(); loadingText.visibility = View.VISIBLE; emptyText.visibility = View.GONE
    }

    private fun showEmptyState() {
        memberContainer.removeAllViews(); loadingText.visibility = View.GONE; emptyText.visibility = View.VISIBLE
    }

    private fun showErrorState(message: String) {
        memberContainer.removeAllViews(); loadingText.visibility = View.GONE
        emptyText.visibility = View.VISIBLE; emptyText.text = "❌ $message"
    }

    private fun rounded(color: Int, radius: Int, strokeColor: Int? = null): GradientDrawable = GradientDrawable().apply {
        setColor(color); cornerRadius = dp(radius).toFloat()
        strokeColor?.let { setStroke(dp(1), it) }
    }

    private fun pill(color: Int): GradientDrawable = GradientDrawable().apply {
        setColor(color); cornerRadius = dp(40).toFloat()
    }

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()
    private fun formatMoney(value: Double): String = String.format(Locale.US, "%,.0f", value)

    override fun onDestroy() {
        super.onDestroy()
        apiExecutor.shutdownNow()
        imageExecutor.shutdownNow()
    }
}
