package com.amirpurpragati.jubosangha

import android.app.Activity
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.net.Uri
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.Gravity
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.EditText
import android.widget.FrameLayout
import android.widget.ImageButton
import android.widget.LinearLayout
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import kotlin.concurrent.thread

class BloodDonorActivity : Activity() {

    companion object {

        private const val API_URL =
           ApiConfig.BASE_URL    }

    private lateinit var areaSpinner: Spinner
    private lateinit var bloodGroupSpinner: Spinner
    private lateinit var searchEditText: EditText
    private lateinit var statusText: TextView
    private lateinit var donorContainer: LinearLayout

    private data class Donor(
        val name: String,
        val fatherName: String,
        val mobile: String,
        val bloodGroup: String
    )

    private val donorList =
        mutableListOf<Donor>()

    private val bloodGroups =
        listOf(
            "সব গ্রুপ",
            "A+",
            "A-",
            "B+",
            "B-",
            "AB+",
            "AB-",
            "O+",
            "O-"
        )

    override fun onCreate(
        savedInstanceState: Bundle?
    ) {
        super.onCreate(savedInstanceState)

        setContentView(
            R.layout.activity_blood_donor
        )

        initializeViews()

        setupBloodGroupSpinner()

        setupBackButton()

        setupSearch()

        showLoadingState()

        loadAreas()
    }

    // ==========================================
    // INITIALIZE VIEWS
    // ==========================================

    private fun initializeViews() {

        areaSpinner =
            findViewById(
                R.id.areaSpinner
            )

        bloodGroupSpinner =
            findViewById(
                R.id.bloodGroupSpinner
            )

        searchEditText =
            findViewById(
                R.id.bloodSearchEditText
            )

        statusText =
            findViewById(
                R.id.bloodStatusText
            )

        donorContainer =
            findViewById(
                R.id.bloodDonorContainer
            )

        val header = findViewById<FrameLayout>(R.id.bloodHeaderContainer)
        header.addView(
            HeartbeatHeaderView(this),
            0,
            FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.MATCH_PARENT
            )
        )
    }

    // ==========================================
    // BACK BUTTON
    // ==========================================

    private fun setupBackButton() {

        findViewById<ImageButton>(
            R.id.bloodBackButton
        ).setOnClickListener {

            finish()
        }
    }

    // ==========================================
    // BLOOD GROUP
    // ==========================================

    private fun setupBloodGroupSpinner() {

        val adapter =
            ArrayAdapter(
                this,
                android.R.layout.simple_spinner_item,
                bloodGroups
            )

        adapter.setDropDownViewResource(
            android.R.layout.simple_spinner_dropdown_item
        )

        bloodGroupSpinner.adapter =
            adapter

        bloodGroupSpinner.onItemSelectedListener =
            object :
                AdapterView.OnItemSelectedListener {

                override fun onNothingSelected(
                    parent: AdapterView<*>?
                ) {
                }

                override fun onItemSelected(
                    parent: AdapterView<*>?,
                    view: View?,
                    position: Int,
                    id: Long
                ) {

                    renderFilteredDonors()
                }
            }
    }

    // ==========================================
    // SEARCH
    // ==========================================

    private fun setupSearch() {

        searchEditText.addTextChangedListener(
            object : TextWatcher {

                override fun beforeTextChanged(
                    s: CharSequence?,
                    start: Int,
                    count: Int,
                    after: Int
                ) {
                }

                override fun onTextChanged(
                    s: CharSequence?,
                    start: Int,
                    before: Int,
                    count: Int
                ) {

                    renderFilteredDonors()
                }

                override fun afterTextChanged(
                    s: Editable?
                ) {
                }
            }
        )
    }

    // ==========================================
    // LOAD AREAS
    // ==========================================

    private fun loadAreas() {

        thread {

            try {

                val url =
                    URL(
                        "$API_URL?subAction=areas"
                    )

                val connection =
                    url.openConnection()
                            as HttpURLConnection

                connection.requestMethod =
                    "GET"

                connection.connectTimeout =
                    15000

                connection.readTimeout =
                    15000

                connection.instanceFollowRedirects =
                    true

                val responseCode =
                    connection.responseCode

                if (responseCode !in 200..299) {

                    throw Exception(
                        "HTTP $responseCode"
                    )
                }

                val response =
                    connection.inputStream
                        .bufferedReader()
                        .use {
                            it.readText()
                        }

                connection.disconnect()

                val root =
                    JSONObject(response)

                val success =
                    root.optBoolean(
                        "success",
                        false
                    )

                if (!success) {

                    throw Exception(
                        root.optString(
                            "message",
                            "Area API error"
                        )
                    )
                }

                val data =
                    root.optJSONArray(
                        "data"
                    )
                        ?: throw Exception(
                            "Area data পাওয়া যায়নি"
                        )

                val areas =
                    mutableListOf<String>()

                // প্রথম অপশন
                areas.add(
                    "এলাকা নির্বাচন করুন"
                )

                for (
                i in 0 until data.length()
                ) {

                    val area =
                        data.optString(i)
                            .trim()

                    if (
                        area.isNotEmpty() &&
                        !areas.contains(area)
                    ) {

                        areas.add(area)
                    }
                }

                runOnUiThread {

                    setAreaSpinner(
                        areas
                    )

                    statusText.visibility =
                        View.VISIBLE

                    statusText.text =
                        "📍 একটি এলাকা নির্বাচন করুন"

                    statusText.setTextColor(
                        Color.rgb(
                            166,
                            66,
                            91
                        )
                    )
                }

            } catch (e: Exception) {

                runOnUiThread {

                    showErrorState(
                        "এলাকার তথ্য লোড করা যাচ্ছে না"
                    )

                    Toast.makeText(
                        this,
                        "API ERROR: ${e.message}",
                        Toast.LENGTH_LONG
                    ).show()
                }
            }
        }
    }

    // ==========================================
    // SET AREA SPINNER
    // ==========================================

    private fun setAreaSpinner(
        areas: List<String>
    ) {

        /*
         * নিরাপত্তার জন্য নতুন ArrayList তৈরি করছি।
         * এতে Spinner-এর adapter নিজের list পরিবর্তন
         * করলে মূল data নষ্ট হবে না।
         */

        val spinnerAreas =
            ArrayList<String>()

        spinnerAreas.addAll(
            areas
        )

        if (
            spinnerAreas.isEmpty() ||
            spinnerAreas[0] !=
            "এলাকা নির্বাচন করুন"
        ) {

            spinnerAreas.add(
                0,
                "এলাকা নির্বাচন করুন"
            )
        }

        val adapter =
            ArrayAdapter(
                this,
                android.R.layout.simple_spinner_item,
                spinnerAreas
            )

        adapter.setDropDownViewResource(
            android.R.layout.simple_spinner_dropdown_item
        )

        /*
         * আগে listener সরিয়ে দিচ্ছি।
         * এতে adapter বসানোর সময় unwanted
         * selection event থেকে সমস্যা হবে না।
         */

        areaSpinner.onItemSelectedListener =
            null

        areaSpinner.adapter =
            adapter

        areaSpinner.setSelection(
            0,
            false
        )

        /*
         * এখন listener বসানো হচ্ছে।
         */

        areaSpinner.onItemSelectedListener =
            object :
                AdapterView.OnItemSelectedListener {

                override fun onNothingSelected(
                    parent: AdapterView<*>?
                ) {
                }

                override fun onItemSelected(
                    parent: AdapterView<*>?,
                    view: View?,
                    position: Int,
                    id: Long
                ) {

                    /*
                     * Position নিরাপদ কিনা আগে যাচাই।
                     */

                    if (
                        position < 0 ||
                        position >=
                        spinnerAreas.size
                    ) {
                        return
                    }

                    /*
                     * প্রথম item শুধু placeholder।
                     */

                    if (position == 0) {

                        donorList.clear()

                        donorContainer
                            .removeAllViews()

                        statusText.visibility =
                            View.VISIBLE

                        statusText.text =
                            "📍 একটি এলাকা নির্বাচন করুন"

                        statusText.setTextColor(
                            Color.rgb(
                                96,
                                125,
                                122
                            )
                        )

                        return
                    }

                    val selectedArea =
                        spinnerAreas[position]
                            .trim()

                    if (
                        selectedArea.isEmpty()
                    ) {
                        return
                    }

                    loadDonors(
                        selectedArea
                    )
                }
            }

        donorList.clear()

        donorContainer
            .removeAllViews()

        statusText.visibility =
            View.VISIBLE

        statusText.text =
            "📍 একটি এলাকা নির্বাচন করুন"

        statusText.setTextColor(
            Color.rgb(
                166,
                66,
                91
            )
        )
    }

    // ==========================================
    // LOAD DONORS
    // ==========================================

    private fun loadDonors(
        area: String
    ) {

        showLoadingState()

        thread {

            try {

                val encodedArea =
                    URLEncoder.encode(
                        area,
                        "UTF-8"
                    )

                /*
                 * IMPORTANT:
                 * code.gs-এর Native Android API
                 * subAction ব্যবহার করে।
                 */

                val url =
                    URL(
                        "$API_URL" +
                                "?subAction=members" +
                                "&area=$encodedArea"
                    )

                val connection =
                    url.openConnection()
                            as HttpURLConnection

                connection.requestMethod =
                    "GET"

                connection.connectTimeout =
                    15000

                connection.readTimeout =
                    15000

                connection.instanceFollowRedirects =
                    true

                val responseCode =
                    connection.responseCode

                if (
                    responseCode !in 200..299
                ) {

                    throw Exception(
                        "HTTP $responseCode"
                    )
                }

                val response =
                    connection.inputStream
                        .bufferedReader()
                        .use {
                            it.readText()
                        }

                connection.disconnect()

                /*
                 * API response:
                 *
                 * {
                 *   "success": true,
                 *   "data": [...]
                 * }
                 */

                val root =
                    JSONObject(response)

                val success =
                    root.optBoolean(
                        "success",
                        false
                    )

                if (!success) {

                    throw Exception(
                        root.optString(
                            "message",
                            root.optString(
                                "error",
                                "Member API error"
                            )
                        )
                    )
                }

                val data =
                    root.optJSONArray(
                        "data"
                    )
                        ?: throw Exception(
                            "Member data পাওয়া যায়নি"
                        )

                val loadedDonors =
                    mutableListOf<Donor>()

                for (
                i in 0 until data.length()
                ) {

                    val item =
                        data.optJSONObject(i)
                            ?: continue

                    val name =
                        item.optString(
                            "name"
                        ).trim()

                    val fatherName =
                        item.optString(
                            "father"
                        ).trim()

                    val mobile =
                        item.optString(
                            "phone"
                        ).trim()

                    val bloodGroup =
                        item.optString(
                            "blood"
                        ).trim()

                    if (
                        name.isNotEmpty()
                    ) {

                        loadedDonors.add(
                            Donor(

                                name =
                                    name,

                                fatherName =
                                    if (
                                        fatherName
                                            .isNotEmpty()
                                    ) {
                                        fatherName
                                    } else {
                                        "তথ্য নেই"
                                    },

                                mobile =
                                    if (
                                        mobile
                                            .isNotEmpty()
                                    ) {
                                        mobile
                                    } else {
                                        "নম্বর নেই"
                                    },

                                bloodGroup =
                                    if (
                                        bloodGroup
                                            .isNotEmpty()
                                    ) {
                                        bloodGroup
                                    } else {
                                        "তথ্য নেই"
                                    }
                            )
                        )
                    }
                }

                runOnUiThread {

                    donorList.clear()

                    donorList.addAll(
                        loadedDonors
                    )

                    if (
                        donorList.isEmpty()
                    ) {

                        showEmptyState()

                    } else {

                        renderFilteredDonors()
                    }
                }

            } catch (e: Exception) {

                runOnUiThread {

                    donorList.clear()

                    donorContainer
                        .removeAllViews()

                    showErrorState(
                        "রক্তদাতার তথ্য লোড করা যাচ্ছে না"
                    )

                    Toast.makeText(
                        this,
                        "তথ্য লোড করতে সমস্যা হয়েছে",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        }
    }

    // ==========================================
    // FILTER DONORS
    // ==========================================

    private fun renderFilteredDonors() {

        if (
            donorList.isEmpty()
        ) {
            return
        }

        val searchText =
            searchEditText.text
                .toString()
                .trim()
                .lowercase()

        val selectedBloodGroup =
            bloodGroupSpinner
                .selectedItem
                ?.toString()
                ?: "সব গ্রুপ"

        val filtered =
            donorList.filter { donor ->

                val nameMatches =
                    searchText.isEmpty() ||
                            donor.name
                                .lowercase()
                                .contains(
                                    searchText
                                )

                val bloodMatches =
                    selectedBloodGroup ==
                            "সব গ্রুপ" ||
                            donor.bloodGroup
                                .equals(
                                    selectedBloodGroup,
                                    ignoreCase = true
                                )

                nameMatches &&
                        bloodMatches
            }

        donorContainer
            .removeAllViews()

        if (
            filtered.isEmpty()
        ) {

            showEmptyState()

            return
        }

        statusText.visibility =
            View.GONE

        filtered.forEach { donor ->

            addDonorCard(
                name =
                    donor.name,

                fatherName =
                    donor.fatherName,

                mobile =
                    donor.mobile,

                bloodGroup =
                    donor.bloodGroup
            )
        }
    }

    // ==========================================
    // DONOR CARD - RED / PINK THEME
    // ==========================================

    private fun addDonorCard(
        name: String,
        fatherName: String,
        mobile: String,
        bloodGroup: String
    ) {
        val card = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(12.dp(), 12.dp(), 12.dp(), 12.dp())
            background = android.graphics.drawable.GradientDrawable().apply {
                shape = android.graphics.drawable.GradientDrawable.RECTANGLE
                setColor(Color.rgb(255, 238, 244))
                cornerRadius = 20.dp().toFloat()
                setStroke(1.dp(), Color.rgb(255, 174, 195))
            }
            elevation = 3.dp().toFloat()
        }

        val cardParams = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        ).apply { setMargins(0, 0, 0, 12.dp()) }
        donorContainer.addView(card, cardParams)

        val contentRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        card.addView(contentRow)

        // Profile placeholder (keeps the card self-contained when no photo URL exists).
        val avatar = TextView(this).apply {
            text = "👤"
            textSize = 25f
            gravity = Gravity.CENTER
            setTextColor(Color.rgb(151, 0, 32))
            background = android.graphics.drawable.GradientDrawable().apply {
                shape = android.graphics.drawable.GradientDrawable.OVAL
                setColor(Color.rgb(255, 224, 233))
                setStroke(1.dp(), Color.rgb(238, 155, 177))
            }
        }
        contentRow.addView(avatar, LinearLayout.LayoutParams(54.dp(), 54.dp()).apply {
            setMargins(0, 0, 10.dp(), 0)
        })

        val details = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_VERTICAL
        }
        contentRow.addView(details, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f))

        fun addDetail(text: String, size: Float, color: Int, bold: Boolean = false, top: Int = 0) {
            val label = TextView(this).apply {
                this.text = text
                textSize = size
                setTextColor(color)
                if (bold) setTypeface(null, Typeface.BOLD)
                if (top > 0) setPadding(0, top.dp(), 0, 0)
                maxLines = 2
            }
            details.addView(label)
        }

        addDetail(name, 16f, Color.rgb(105, 0, 25), true)
        if (fatherName.isNotBlank() && fatherName != "তথ্য নেই") {
            addDetail("পিতা: $fatherName", 11f, Color.rgb(120, 91, 100), top = 3)
        }
        val selectedArea = areaSpinner.selectedItem?.toString()?.takeIf {
            it.isNotBlank() && it != "এলাকা নির্বাচন করুন"
        } ?: "এলাকা উল্লেখ নেই"
        addDetail("📍 $selectedArea", 11f, Color.rgb(170, 35, 65), top = 4)
        addDetail("☎ $mobile", 11f, Color.rgb(91, 68, 75), top = 3)

        val actionColumn = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
        }
        contentRow.addView(actionColumn, LinearLayout.LayoutParams(112.dp(), LinearLayout.LayoutParams.WRAP_CONTENT).apply {
            setMargins(8.dp(), 0, 0, 0)
        })

        val bloodBadge = TextView(this).apply {
            text = bloodGroup
            textSize = 16f
            setTextColor(Color.WHITE)
            setTypeface(null, Typeface.BOLD)
            gravity = Gravity.CENTER
            background = android.graphics.drawable.GradientDrawable().apply {
                shape = android.graphics.drawable.GradientDrawable.RECTANGLE
                setColor(Color.rgb(205, 0, 43))
                cornerRadius = 18.dp().toFloat()
                setStroke(1.dp(), Color.rgb(160, 0, 32))
            }
            elevation = 2.dp().toFloat()
        }
        actionColumn.addView(bloodBadge, LinearLayout.LayoutParams(76.dp(), 32.dp()))

        // The blood drop starts directly below the group badge and falls onto this wave button.
        val callButton = WaveCallButton(this).apply {
            text = "কল করুন"
            textSize = 13f
            setTextColor(Color.WHITE)
            setTypeface(null, Typeface.BOLD)
            gravity = Gravity.CENTER
            contentDescription = "${name} কে ফোন করুন"
            isClickable = true
            isFocusable = true
            setOnClickListener { makePhoneCall(mobile) }
        }
        actionColumn.addView(callButton, LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, 36.dp()
        ).apply { setMargins(0, 5.dp(), 0, 0) })
    }

    /**
     * Continuously animated ECG line used as a subtle header background.
     * The line travels across the header and draws a repeating heartbeat pulse.
     */
    private inner class HeartbeatHeaderView(context: android.content.Context) : View(context) {
        private val linePaint = android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG).apply {
            style = android.graphics.Paint.Style.STROKE
            strokeCap = android.graphics.Paint.Cap.ROUND
            strokeJoin = android.graphics.Paint.Join.ROUND
            strokeWidth = 2.2f * resources.displayMetrics.density
            color = Color.argb(190, 255, 235, 241)
            setShadowLayer(8f * resources.displayMetrics.density, 0f, 0f, Color.WHITE)
        }
        private val path = android.graphics.Path()
        private var phase = 0f
        private var animator: android.animation.ValueAnimator? = null

        init {
            setLayerType(View.LAYER_TYPE_SOFTWARE, null)
            startHeartbeat()
            contentDescription = "চলমান হার্টবিট মনিটর অ্যানিমেশন"
        }

        private fun startHeartbeat() {
            if (animator?.isRunning == true) return
            animator = android.animation.ValueAnimator.ofFloat(0f, 1f).apply {
                duration = 2600L
                repeatCount = android.animation.ValueAnimator.INFINITE
                interpolator = android.view.animation.LinearInterpolator()
                addUpdateListener {
                    phase = it.animatedValue as Float
                    invalidate()
                }
                start()
            }
        }

        override fun onAttachedToWindow() {
            super.onAttachedToWindow()
            startHeartbeat()
        }

        override fun onDetachedFromWindow() {
            animator?.cancel()
            animator = null
            super.onDetachedFromWindow()
        }

        override fun onDraw(canvas: android.graphics.Canvas) {
            super.onDraw(canvas)
            val w = width.toFloat()
            val h = height.toFloat()
            if (w <= 0f || h <= 0f) return
            path.reset()
            val centerY = h * 0.58f
            val cycle = w / 1.65f
            val shift = phase * cycle
            path.moveTo(0f, centerY)
            var x = -cycle + (shift % cycle)
            while (x < w + cycle) {
                path.lineTo(x + cycle * 0.20f, centerY)
                path.lineTo(x + cycle * 0.27f, centerY - h * 0.06f)
                path.lineTo(x + cycle * 0.31f, centerY + h * 0.04f)
                path.lineTo(x + cycle * 0.37f, centerY - h * 0.34f)
                path.lineTo(x + cycle * 0.42f, centerY + h * 0.13f)
                path.lineTo(x + cycle * 0.47f, centerY)
                path.lineTo(x + cycle, centerY)
                x += cycle
            }
            canvas.drawPath(path, linePaint)
        }
    }

    /**
     * Slim liquid call button. Red and green flow into one another through a
     * broad gradient; a soft moving wave and concentric water ripples animate
     * continuously. A falling blood drop lands on the ripple. No phone icon.
     */
    private inner class WaveCallButton(context: android.content.Context) : TextView(context) {
        private val paint = android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG)
        private val clipPath = android.graphics.Path()
        private var phase = 0f
        private var animator: android.animation.ValueAnimator? = null
        private val density = resources.displayMetrics.density

        init {
            setWillNotDraw(false)
            setPadding(4.dp(), 0, 4.dp(), 0)
            background = null
            alpha = 1f
            startMotion()
        }

        private fun startMotion() {
            if (animator?.isRunning == true) return
            animator = android.animation.ValueAnimator.ofFloat(0f, 1f).apply {
                duration = 2300L
                repeatCount = android.animation.ValueAnimator.INFINITE
                interpolator = android.view.animation.LinearInterpolator()
                addUpdateListener {
                    phase = it.animatedValue as Float
                    invalidate()
                }
                start()
            }
        }

        override fun onAttachedToWindow() {
            super.onAttachedToWindow()
            startMotion()
        }

        override fun onDetachedFromWindow() {
            animator?.cancel()
            animator = null
            super.onDetachedFromWindow()
        }

        override fun onDraw(canvas: android.graphics.Canvas) {
            val w = width.toFloat()
            val h = height.toFloat()
            if (w <= 0f || h <= 0f) {
                super.onDraw(canvas)
                return
            }
            val radius = h / 2f
            val bounds = android.graphics.RectF(0f, 0f, w, h)
            val clipPath = android.graphics.Path().apply {
                addRoundRect(
                    bounds,
                    radius,
                    radius,
                    android.graphics.Path.Direction.CW
                )
            }
            val save = canvas.save()
            canvas.clipPath(clipPath)

            // Broad red-to-green liquid gradient: no hard vertical split.
            // Reset alpha every frame: ripple drawing changes Paint alpha, and
            // without this reset the next gradient frame becomes washed out.
            paint.style = android.graphics.Paint.Style.FILL
            paint.alpha = 255
            paint.shader = android.graphics.LinearGradient(
                0f, 0f, w, h,
                intArrayOf(
                    Color.rgb(222, 0, 48),
                    Color.rgb(195, 0, 52),
                    Color.rgb(154, 18, 58),
                    Color.rgb(35, 145, 78),
                    Color.rgb(0, 170, 78)
                ),
                floatArrayOf(0f, 0.28f, 0.49f, 0.70f, 1f),
                android.graphics.Shader.TileMode.CLAMP
            )
            canvas.drawRoundRect(bounds, radius, radius, paint)
            paint.shader = null

            // Moving translucent wave highlight across the liquid surface.
            clipPath.reset()
            clipPath.moveTo(0f, h * 0.23f)
            for (i in 0..40) {
                val x = w * i / 40f
                val y = h * 0.23f + kotlin.math.sin(i / 40f * Math.PI * 2.0 + phase * Math.PI * 2.0).toFloat() * h * 0.10f
                clipPath.lineTo(x, y)
            }
            clipPath.lineTo(w, h * 0.50f)
            clipPath.lineTo(0f, h * 0.50f)
            clipPath.close()
            paint.color = Color.argb(48, 255, 255, 255)
            canvas.drawPath(clipPath, paint)

            // Rain-drop impact rings expand over the button like a water ripple.
            val ripplePhase = (phase * 2.0f) % 1f
            paint.style = android.graphics.Paint.Style.STROKE
            paint.strokeWidth = 1.35f * density
            for (ring in 0..2) {
                val p = (ripplePhase + ring / 3f) % 1f
                val rx = (5f + p * w * 0.19f)
                val ry = (1.8f + p * h * 0.18f)
                paint.color = Color.argb((100f * (1f - p)).toInt(), 255, 245, 249)
                canvas.drawOval(w * 0.53f - rx, h * 0.53f - ry, w * 0.53f + rx, h * 0.53f + ry, paint)
            }
            paint.style = android.graphics.Paint.Style.FILL

            // Tiny falling drop at the center; repeated continuously.
            val fall = (phase * 2.0f) % 1f
            if (fall < 0.34f) {
                val dropY = -5f * density + (fall / 0.34f) * 9f * density
                paint.color = Color.rgb(190, 0, 38)
                canvas.drawCircle(w * 0.53f, dropY, 2.7f * density, paint)
                val drop = android.graphics.Path().apply {
                    moveTo(w * 0.53f - 2.2f * density, dropY)
                    lineTo(w * 0.53f, dropY + 5.5f * density)
                    lineTo(w * 0.53f + 2.2f * density, dropY)
                    close()
                }
                canvas.drawPath(drop, paint)
            }
            canvas.restoreToCount(save)
            super.onDraw(canvas)
        }
    }

    // ==========================================
    // PHONE CALL
    // ==========================================

    private fun makePhoneCall(
        mobile: String
    ) {

        val cleanNumber =
            mobile.trim()

        if (
            cleanNumber.isEmpty() ||
            cleanNumber == "নম্বর নেই"
        ) {

            Toast.makeText(
                this,
                "মোবাইল নম্বর পাওয়া যায়নি",
                Toast.LENGTH_SHORT
            ).show()

            return
        }

        try {

            val intent =
                Intent(
                    Intent.ACTION_DIAL,
                    Uri.parse(
                        "tel:$cleanNumber"
                    )
                )

            startActivity(
                intent
            )

        } catch (e: Exception) {

            Toast.makeText(
                this,
                "কল করার ব্যবস্থা খোলা যাচ্ছে না",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    // ==========================================
    // LOADING
    // ==========================================

    private fun showLoadingState() {

        donorContainer
            .removeAllViews()

        statusText.visibility =
            View.VISIBLE

        statusText.text =
            "⏳ রক্তদাতার তথ্য লোড হচ্ছে..."

        statusText.setTextColor(
            Color.rgb(
                166,
                66,
                91
            )
        )
    }

    // ==========================================
    // EMPTY
    // ==========================================

    private fun showEmptyState() {

        donorContainer
            .removeAllViews()

        statusText.visibility =
            View.VISIBLE

        statusText.text =
            "🩸 কোনো রক্তদাতা পাওয়া যায়নি"

        statusText.setTextColor(
            Color.rgb(
                145,
                91,
                105
            )
        )
    }

    // ==========================================
    // ERROR
    // ==========================================

    private fun showErrorState(
        message: String =
            "তথ্য লোড করা যাচ্ছে না"
    ) {

        donorContainer
            .removeAllViews()

        statusText.visibility =
            View.VISIBLE

        statusText.text =
            "⚠️ $message"

        statusText.setTextColor(
            Color.rgb(
                198,
                40,
                40
            )
        )
    }

    // ==========================================
    // DP
    // ==========================================

    private fun Int.dp(): Int {

        return (
                this *
                        resources
                            .displayMetrics
                            .density
                ).toInt()
    }
}