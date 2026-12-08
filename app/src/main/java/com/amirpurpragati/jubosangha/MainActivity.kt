package com.amirpurpragati.jubosangha

import android.app.Activity
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.EditText
import android.widget.Toast
import android.animation.ArgbEvaluator
import android.animation.ValueAnimator
import org.json.JSONObject
import com.bumptech.glide.Glide
import java.net.HttpURLConnection
import java.net.URL
import android.util.Log
import com.google.firebase.messaging.FirebaseMessaging
import android.Manifest
import android.content.pm.PackageManager
import android.os.Build

class MainActivity : Activity() {

    // Balance locker state
    private val balanceHandler = Handler(Looper.getMainLooper())
    private var balanceHideRunnable: Runnable? = null
    private var currentBalanceValue: String = "৳ —"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContentView(R.layout.activity_main)

        // =========================================================
        // NOTIFICATION PERMISSION - ANDROID 13+
        // =========================================================

        if (
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            checkSelfPermission(
                Manifest.permission.POST_NOTIFICATIONS
            ) != PackageManager.PERMISSION_GRANTED
        ) {

            requestPermissions(
                arrayOf(
                    Manifest.permission.POST_NOTIFICATIONS
                ),
                2001
            )
        }

        // =========================================================
        // FIREBASE FCM TOKEN
        // =========================================================

        FirebaseMessaging.getInstance().token
            .addOnCompleteListener { task ->

                if (!task.isSuccessful) {

                    Log.e(
                        "FCM_TOKEN",
                        "FCM Token পাওয়া যায়নি",
                        task.exception
                    )

                    return@addOnCompleteListener
                }

                val token = task.result

                Log.d(
                    "FCM_TOKEN",
                    "FCM TOKEN = $token"
                )
            }

        // =========================================================
        // EXISTING CODE
        // =========================================================

        setupHomeButtons()
        setupBalanceLocker()
        loadAppContent()
        loadFinancialData()

        AppUpdater.checkForUpdate(this)
    }


    private fun setupHomeButtons() {

        // ☰ Menu
        findViewById<TextView>(R.id.menuButton).setOnClickListener {
            showMenu()
        }

        // 🔐 Cashier Login
        findViewById<TextView>(R.id.cashierLogin).setOnClickListener {
            openCashier()
        }

        // 👥 সদস্য তালিকা
        findViewById<TextView>(R.id.memberButton).setOnClickListener {
            openMemberList()
        }

        // 🏛️ কমিটি
        findViewById<TextView>(R.id.committeeButton).setOnClickListener {
            openCommittee()
        }

        // 🩸 রক্তদাতা
        findViewById<TextView>(R.id.bloodButton).setOnClickListener {
            openBloodDonor()
        }

        // 📅 সভা ও মিটিং
        findViewById<TextView>(R.id.meetingButton).setOnClickListener {
            openMeeting()
        }

        // 💰 চাঁদা / পেমেন্ট
        findViewById<TextView>(R.id.paymentButton).setOnClickListener {
            openPayment()
        }

        // 🌙 রমজান সহায়তা ফান্ড
        findViewById<TextView>(R.id.ramadanButton).setOnClickListener {
            openRamadan()
        }

        // 🤝 সহযোগিতা ও অভিযোগ
        findViewById<TextView>(R.id.supportButton).setOnClickListener {
            openSupport()
        }

        // 📜 সংবিধান
        findViewById<TextView>(R.id.constitutionButton).setOnClickListener {
            openConstitution()
        }

        // 🎬 Movie Server
        findViewById<TextView>(R.id.movieServerButton).setOnClickListener {
            openMovieServer()
        }

        // 📺 Live TV
        findViewById<TextView>(R.id.liveSportsButton).setOnClickListener {
            openLiveTv()
        }

        // 📝 নতুন সদস্য আবেদন
        findViewById<TextView>(R.id.profileButton).setOnClickListener {
            openMemberApplication()
        }
    }


    private fun openCommittee() {
        try {
            val intent = Intent(this, CommitteeActivity::class.java)
            startActivity(intent)
        } catch (e: Exception) {
            Toast.makeText(
                this,
                "কমিটি পেজ খোলা যাচ্ছে না",
                Toast.LENGTH_SHORT
            ).show()
        }
    }


    private fun openMeeting() {
        try {
            startActivity(
                Intent(this, MeetingActivity::class.java)
            )
        } catch (e: Exception) {
            Toast.makeText(
                this,
                "সভা ও মিটিং পেজ খোলা যাচ্ছে না",
                Toast.LENGTH_SHORT
            ).show()
        }
    }


    private fun openRamadan() {
        try {
            startActivity(
                Intent(this, RamadanActivity::class.java)
            )
        } catch (e: Exception) {
            Toast.makeText(
                this,
                "রমজান পেজ খোলা যাচ্ছে না",
                Toast.LENGTH_SHORT
            ).show()
        }
    }


    private fun openMemberList() {
        try {
            startActivity(
                Intent(
                    this,
                    MemberListActivity::class.java
                )
            )
        } catch (e: Exception) {
            Toast.makeText(
                this,
                "সদস্য তালিকা পেজ খোলা যাচ্ছে না",
                Toast.LENGTH_SHORT
            ).show()
        }
    }


    private fun openConstitution() {
        try {
            startActivity(
                Intent(
                    this,
                    ConstitutionActivity::class.java
                )
            )
        } catch (e: Exception) {
            Toast.makeText(
                this,
                "সংবিধান পেজ খোলা যাচ্ছে না",
                Toast.LENGTH_SHORT
            ).show()
        }
    }


    private fun openMovieServer() {
        try {
            startActivity(
                Intent(
                    this,
                    MovieServerActivity::class.java
                )
            )
        } catch (e: Exception) {
            Toast.makeText(
                this,
                "Movie Server পেজ খোলা যাচ্ছে না",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    // 📺 Live TV - অ্যাপের ভেতরে TV Explorer
    private fun openLiveTv() {
        try {
            startActivity(
                Intent(this, LiveTvActivity::class.java)
            )
        } catch (e: Exception) {
            Toast.makeText(
                this,
                "Live TV পেজ খোলা যাচ্ছে না",
                Toast.LENGTH_SHORT
            ).show()
        }
    }


    private fun openBloodDonor() {
        try {
            startActivity(
                Intent(
                    this,
                    BloodDonorActivity::class.java
                )
            )
        } catch (e: Exception) {
            Toast.makeText(
                this,
                "রক্তদাতা পেজ খোলা যাচ্ছে না",
                Toast.LENGTH_SHORT
            ).show()
        }
    }


    private fun openPayment() {
        try {
            val intent = Intent(
                this,
                PaymentActivity::class.java
            )

            startActivity(intent)

        } catch (e: Exception) {
            Toast.makeText(
                this,
                "পেমেন্ট পেজ খোলা যাচ্ছে না",
                Toast.LENGTH_SHORT
            ).show()
        }
    }


    private fun openMemberApplication() {
        try {
            startActivity(
                Intent(
                    this,
                    MemberApplicationActivity::class.java
                )
            )
        } catch (e: Exception) {
            Toast.makeText(
                this,
                "সদস্য আবেদনপত্র খোলা যাচ্ছে না",
                Toast.LENGTH_SHORT
            ).show()
        }
    }


    private fun openCashier() {
        try {
            startActivity(
                Intent(
                    this,
                    CashierActivity::class.java
                )
            )
        } catch (e: Exception) {
            Toast.makeText(
                this,
                "ক্যাশিয়ার লগইন পেজ খোলা যাচ্ছে না",
                Toast.LENGTH_SHORT
            ).show()
        }
    }


    private fun openSupport() {
        try {
            startActivity(
                Intent(
                    this,
                    SupportActivity::class.java
                )
            )
        } catch (e: Exception) {
            Toast.makeText(
                this,
                "সহযোগিতা ও অভিযোগ পেজ খোলা যাচ্ছে না",
                Toast.LENGTH_SHORT
            ).show()
        }
    }


    private fun showComingSoon(title: String) {
        Toast.makeText(
            this,
            "$title পেজটি পরবর্তী ধাপে যুক্ত হবে",
            Toast.LENGTH_SHORT
        ).show()
    }


    private fun showMenu() {

        val dialog = android.app.Dialog(this)

        val root = LinearLayout(this)

        root.orientation = LinearLayout.VERTICAL

        root.setPadding(
            0,
            0,
            0,
            8.dp()
        )

        root.background =
            android.graphics.drawable.GradientDrawable().apply {

                shape =
                    android.graphics.drawable.GradientDrawable.RECTANGLE

                setColor(Color.WHITE)

                cornerRadius = 24.dp().toFloat()
            }


        // Menu Header
        val header = LinearLayout(this)

        header.orientation = LinearLayout.VERTICAL

        header.gravity = Gravity.CENTER

        header.setPadding(
            20.dp(),
            18.dp(),
            20.dp(),
            18.dp()
        )

        header.background =
            android.graphics.drawable.GradientDrawable(
                android.graphics.drawable.GradientDrawable.Orientation.TL_BR,
                intArrayOf(
                    Color.rgb(0, 77, 70),
                    Color.rgb(0, 137, 123),
                    Color.rgb(21, 101, 192)
                )
            ).apply {

                cornerRadius = 24.dp().toFloat()
            }


        val title = TextView(this)

        title.text = "☰  মেনু"

        title.textSize = 21f

        title.setTextColor(Color.WHITE)

        title.setTypeface(
            null,
            Typeface.BOLD
        )

        title.gravity = Gravity.CENTER

        header.addView(title)


        val subtitle = TextView(this)

        subtitle.text = "আমিরপুর প্রগতি যুব সংঘ"

        subtitle.textSize = 11f

        subtitle.setTextColor(
            Color.rgb(210, 245, 240)
        )

        subtitle.gravity = Gravity.CENTER

        subtitle.setPadding(
            0,
            5.dp(),
            0,
            0
        )

        header.addView(subtitle)


        root.addView(
            header,
            LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
        )


        val scroll = ScrollView(this)

        scroll.isVerticalScrollBarEnabled = false


        val menuContainer = LinearLayout(this)

        menuContainer.orientation =
            LinearLayout.VERTICAL

        menuContainer.setPadding(
            10.dp(),
            8.dp(),
            10.dp(),
            0
        )


        val menuItems = listOf(
            "⌂   হোম",
            "👥   সদস্য তালিকা",
            "🏛️   কমিটি",
            "📜   সংবিধান",
            "🩸   রক্তদাতা",
            "💰   চাঁদা / পেমেন্ট",
            "📅   সভা ও মিটিং",
            "🌙   রমজান সহায়তা ফান্ড",
            "🤝   সহযোগিতা ও অভিযোগ",
            "📝   নতুন সদস্য আবেদন",
            "☎   যোগাযোগ",
            "ℹ   আমাদের সম্পর্কে"
        )


        menuItems.forEachIndexed { index, item ->

            val menuItem = TextView(this)

            menuItem.text = item

            menuItem.textSize = 15f

            menuItem.setTextColor(
                Color.rgb(35, 65, 65)
            )

            menuItem.setTypeface(
                null,
                Typeface.BOLD
            )

            menuItem.gravity =
                Gravity.CENTER_VERTICAL

            menuItem.setPadding(
                16.dp(),
                0,
                10.dp(),
                0
            )


            menuItem.background =
                android.graphics.drawable.GradientDrawable().apply {

                    shape =
                        android.graphics.drawable.GradientDrawable.RECTANGLE

                    // প্রতিটি মেনু বাটনের জন্য আলাদা গাঢ় রং
                    setColor(
                        intArrayOf(
                            Color.rgb(22, 125, 65),
                            Color.rgb(21, 101, 192),
                            Color.rgb(106, 27, 154),
                            Color.rgb(0, 121, 107),
                            Color.rgb(198, 40, 40),
                            Color.rgb(239, 108, 0),
                            Color.rgb(2, 119, 189),
                            Color.rgb(123, 31, 162),
                            Color.rgb(0, 105, 92),
                            Color.rgb(173, 20, 87),
                            Color.rgb(69, 90, 100),
                            Color.rgb(46, 125, 50)
                        )[index]
                    )

                    setStroke(
                        1.dp(),
                        Color.rgb(255, 255, 255)
                    )

                    cornerRadius =
                        14.dp().toFloat()
                }


            menuItem.setOnClickListener {

                when (index) {

                    0 -> {
                        dialog.dismiss()
                    }

                    1 -> {
                        dialog.dismiss()
                        openMemberList()
                    }

                    2 -> {
                        dialog.dismiss()
                        openCommittee()
                    }

                    3 -> {
                        dialog.dismiss()
                        openConstitution()
                    }

                    4 -> {
                        dialog.dismiss()
                        openBloodDonor()
                    }

                    5 -> {
                        dialog.dismiss()
                        openPayment()
                    }

                    6 -> {
                        dialog.dismiss()
                        openMeeting()
                    }

                    7 -> {
                        dialog.dismiss()
                        openRamadan()
                    }

                    8 -> {
                        dialog.dismiss()
                        openSupport()
                    }

                    9 -> {
                        dialog.dismiss()
                        openMemberApplication()
                    }

                    10 -> {
                        dialog.dismiss()
                        contactUs()
                    }

                    11 -> {
                        dialog.dismiss()
                        showAbout()
                    }
                }
            }


            val layoutParams =
                LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    50.dp()
                ).apply {

                    setMargins(
                        0,
                        4.dp(),
                        0,
                        4.dp()
                    )
                }


            menuContainer.addView(
                menuItem,
                layoutParams
            )
        }


        scroll.addView(menuContainer)


        root.addView(
            scroll,
            LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                0,
                1f
            )
        )


        // Close Button
        val closeButton = TextView(this)

        closeButton.text = "বন্ধ করুন"

        closeButton.textSize = 14f

        closeButton.setTextColor(Color.WHITE)

        closeButton.setTypeface(
            null,
            Typeface.BOLD
        )

        closeButton.gravity = Gravity.CENTER


        closeButton.background =
            android.graphics.drawable.GradientDrawable().apply {

                shape =
                    android.graphics.drawable.GradientDrawable.RECTANGLE

                setColor(
                    Color.rgb(
                        0,
                        105,
                        92
                    )
                )

                cornerRadius =
                    16.dp().toFloat()
            }


        closeButton.setOnClickListener {
            dialog.dismiss()
        }


        val closeLayoutParams =
            LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                48.dp()
            ).apply {

                setMargins(
                    12.dp(),
                    6.dp(),
                    12.dp(),
                    6.dp()
                )
            }


        root.addView(
            closeButton,
            closeLayoutParams
        )


        dialog.setContentView(root)


        val window = dialog.window

        window?.setBackgroundDrawableResource(
            android.R.color.transparent
        )


        window?.setLayout(
            (
                    resources.displayMetrics.widthPixels * 0.90
                    ).toInt(),

            (
                    resources.displayMetrics.heightPixels * 0.80
                    ).toInt()
        )


        dialog.show()


        window?.setLayout(
            (
                    resources.displayMetrics.widthPixels * 0.90
                    ).toInt(),

            (
                    resources.displayMetrics.heightPixels * 0.80
                    ).toInt()
        )
    }


    private fun contactUs() {

        try {

            startActivity(
                Intent(
                    this,
                    ContactActivity::class.java
                )
            )

        } catch (e: Exception) {

            Toast.makeText(
                this,
                "যোগাযোগ পেজ খোলা যাচ্ছে না",
                Toast.LENGTH_SHORT
            ).show()
        }
    }


    private fun showAbout() {

        try {

            startActivity(
                Intent(
                    this,
                    AboutActivity::class.java
                )
            )

        } catch (e: Exception) {

            Toast.makeText(
                this,
                "আমাদের সম্পর্কে পেজ খোলা যাচ্ছে না",
                Toast.LENGTH_SHORT
            ).show()
        }
    }


    // Google Sheets থেকে Notice ও Banner লোড

    private val contentHandler =
        Handler(Looper.getMainLooper())

    private var bannerItems: List<JSONObject> =
        emptyList()

    private var bannerIndex = 0

    private var bannerRunnable: Runnable? = null

    private var bannerBorderAnimator: ValueAnimator? = null


    private fun loadAppContent() {

        Thread {

            var connection: HttpURLConnection? = null

            try {

                val endpoint =
                    "https://script.google.com/macros/s/AKfycbzwyIO1TzpCzqvh18KGUo_d-r9du_WI45SFW2G6J3--reYvCaHaWvoxOtLZv0bJ_3Xzlw/exec?action=getAppContent"


                connection =
                    (URL(endpoint).openConnection()
                            as HttpURLConnection).apply {

                        requestMethod = "GET"

                        connectTimeout = 15000

                        readTimeout = 15000
                    }


                val response =
                    connection.inputStream
                        .bufferedReader()
                        .use {
                            it.readText()
                        }


                val json =
                    JSONObject(response)


                if (!json.optBoolean("success")) {
                    return@Thread
                }


                val noticesJson =
                    json.optJSONArray("notices")

                val notices =
                    mutableListOf<String>()


                if (noticesJson != null) {

                    for (
                    i in 0 until noticesJson.length()
                    ) {

                        val item =
                            noticesJson.optJSONObject(i)
                                ?: continue

                        val text =
                            item.optString("notice")
                                .trim()


                        if (text.isNotEmpty()) {
                            notices.add(text)
                        }
                    }
                }


                val bannersJson =
                    json.optJSONArray("banners")

                val banners =
                    mutableListOf<JSONObject>()


                if (bannersJson != null) {

                    for (
                    i in 0 until bannersJson.length()
                    ) {

                        val item =
                            bannersJson.optJSONObject(i)
                                ?: continue


                        if (
                            item.optString("imageUrl")
                                .isNotBlank()
                        ) {

                            banners.add(item)
                        }
                    }
                }


                runOnUiThread {

                    if (notices.isNotEmpty()) {

                        findViewById<TextView>(
                            R.id.noticeText
                        )?.apply {

                            text =
                                notices.joinToString(
                                    "     •     "
                                )

                            isSelected = true
                        }
                    }


                    bannerItems = banners


                    if (bannerItems.isNotEmpty()) {

                        showBanner(0)

                        startBannerRotation()
                    }
                }

            } catch (_: Exception) {

                // নেটওয়ার্ক/ডেটা সমস্যা হলে হোম স্ক্রিন স্বাভাবিক থাকবে

            } finally {

                connection?.disconnect()
            }

        }.start()
    }


    // =========================================================
    // BALANCE LOCKER: swipe -> password -> 3D card for 5 seconds
    // =========================================================
    private fun setupBalanceLocker() {
        val lockPanel = findViewById<LinearLayout>(R.id.balanceLockPanel)
        val passwordPanel = findViewById<LinearLayout>(R.id.balancePasswordPanel)
        val balanceCard = findViewById<LinearLayout>(R.id.balanceCard)
        val slider = findViewById<TextView>(R.id.balanceSlideUnlock)
        val slideTrack = findViewById<FrameLayout>(R.id.balanceSlideTrack)
        val passwordInput = findViewById<EditText>(R.id.balancePasswordInput)
        val passwordButton = findViewById<TextView>(R.id.balancePasswordButton)

        var downX = 0f
        var swipeHandled = false

        // Swipe gesture-টি ScrollView বা অন্য parent যেন intercept করতে না পারে
        fun disallowParentIntercept(disallow: Boolean) {
            var parent = slideTrack.parent
            while (parent != null) {
                parent.requestDisallowInterceptTouchEvent(disallow)
                parent = parent.parent
            }
        }

        fun openPasswordPanel() {
            if (swipeHandled) return
            swipeHandled = true
            disallowParentIntercept(false)
            slider.animate().cancel()
            slider.translationX = 0f
            lockPanel.visibility = View.GONE
            passwordPanel.visibility = View.VISIBLE
            passwordInput.requestFocus()
        }

        slider.setOnTouchListener { _, event ->
            when (event.actionMasked) {
                android.view.MotionEvent.ACTION_DOWN -> {
                    downX = event.rawX
                    swipeHandled = false
                    disallowParentIntercept(true)
                    true
                }

                android.view.MotionEvent.ACTION_MOVE -> {
                    if (!swipeHandled) {
                        val maxTravel = (slideTrack.width - slider.width).coerceAtLeast(0)
                        if (maxTravel > 0) {
                            val dx = (event.rawX - downX).coerceIn(0f, maxTravel.toFloat())
                            slider.translationX = dx

                            // ট্র্যাকের ৯০% টানলে তবেই পাসওয়ার্ড প্যানেল খুলবে
                            if (dx >= maxTravel * 0.90f) {
                                openPasswordPanel()
                            }
                        }
                    }
                    true
                }

                android.view.MotionEvent.ACTION_UP,
                android.view.MotionEvent.ACTION_CANCEL -> {
                    disallowParentIntercept(false)
                    if (!swipeHandled) {
                        slider.animate().cancel()
                        slider.animate()
                            .translationX(0f)
                            .setDuration(180L)
                            .start()
                    }
                    true
                }

                else -> true
            }
        }

        passwordButton.setOnClickListener {
            val enteredPassword = passwordInput.text?.toString().orEmpty()

            if (enteredPassword == "amirpur") {
                passwordInput.text?.clear()
                passwordPanel.visibility = View.GONE
                lockPanel.visibility = View.GONE
                balanceCard.visibility = View.VISIBLE

                // 3D flip-in effect
                val density = resources.displayMetrics.density
                balanceCard.cameraDistance = 12000f * density
                balanceCard.rotationY = -70f
                balanceCard.rotationX = 18f
                balanceCard.scaleX = 0.82f
                balanceCard.scaleY = 0.82f
                balanceCard.alpha = 0f

                balanceCard.animate()
                    .rotationY(0f)
                    .rotationX(0f)
                    .scaleX(1f)
                    .scaleY(1f)
                    .alpha(1f)
                    .setDuration(650L)
                    .start()

                balanceHideRunnable?.let { balanceHandler.removeCallbacks(it) }
                balanceHideRunnable = Runnable {
                    balanceCard.animate().cancel()
                    balanceCard.animate()
                        .rotationY(70f)
                        .rotationX(-12f)
                        .scaleX(0.82f)
                        .scaleY(0.82f)
                        .alpha(0f)
                        .setDuration(350L)
                        .withEndAction {
                            balanceCard.visibility = View.GONE
                            balanceCard.rotationY = 0f
                            balanceCard.rotationX = 0f
                            balanceCard.scaleX = 1f
                            balanceCard.scaleY = 1f
                            balanceCard.alpha = 1f
                            passwordPanel.visibility = View.GONE
                            lockPanel.visibility = View.VISIBLE
                            slider.translationX = 0f
                        }
                        .start()
                }

                // পাঁচ সেকেন্ড দৃশ্যমান থাকার পর আবার লক হবে
                balanceHandler.postDelayed(balanceHideRunnable!!, 5000L)
            } else {
                passwordInput.text?.clear()
                passwordInput.error = "ভুল পাসওয়ার্ড"
                Toast.makeText(this, "পাসওয়ার্ড সঠিক নয়", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun loadFinancialData() {

        Thread {

            var connection: HttpURLConnection? = null

            try {

                val endpoint =
                    "https://script.google.com/macros/s/AKfycbzwyIO1TzpCzqvh18KGUo_d-r9du_WI45SFW2G6J3--reYvCaHaWvoxOtLZv0bJ_3Xzlw/exec?action=getFinanceData"

                connection =
                    (URL(endpoint).openConnection()
                            as HttpURLConnection).apply {

                        requestMethod = "GET"
                        connectTimeout = 15000
                        readTimeout = 15000
                    }

                val response =
                    connection.inputStream
                        .bufferedReader()
                        .use {
                            it.readText()
                        }

                val json =
                    JSONObject(response)

                if (!json.optBoolean("success")) {
                    return@Thread
                }

                val currentBalance =
                    json.optDouble(
                        "currentBalance",
                        0.0
                    )

                runOnUiThread {

                    currentBalanceValue =
                        "৳ " + String.format("%,.0f", currentBalance)

                    findViewById<TextView>(
                        R.id.balanceText
                    )?.text = currentBalanceValue
                }

            } catch (_: Exception) {

                // ডাটা না এলে আগের "৳ —" থাকবে

            } finally {

                connection?.disconnect()
            }

        }.start()
    }


    /*
     * ==========================================
     * BANNER DESIGN + ANIMATION
     * ==========================================
     */

    private fun showBanner(index: Int) {

        if (bannerItems.isEmpty()) {
            return
        }


        val container =
            findViewById<FrameLayout>(
                R.id.bannerContainer
            )
                ?: return


        val image =
            findViewById<ImageView>(
                R.id.bannerImage
            )
                ?: return


        val titleView =
            findViewById<TextView>(
                R.id.bannerTitle
            )
                ?: return


        val descriptionView =
            findViewById<TextView>(
                R.id.bannerDescription
            )
                ?: return


        val item =
            bannerItems[
                index % bannerItems.size
            ]


        val originalUrl =
            item.optString("imageUrl")


        val driveId =
            Regex("/d/([^/]+)")
                .find(originalUrl)
                ?.groupValues
                ?.getOrNull(1)


        val imageUrl =
            if (driveId != null) {

                "https://drive.google.com/uc?export=view&id=$driveId"

            } else {

                originalUrl
            }


        titleView.text =
            item.optString("title")


        descriptionView.text =
            item.optString("description")


        container.visibility =
            View.VISIBLE


        /*
         * ==========================================
         * COLORFUL BORDER
         * ==========================================
         */

        val borderDrawable =
            android.graphics.drawable.GradientDrawable().apply {

                shape =
                    android.graphics.drawable.GradientDrawable.RECTANGLE

                setColor(
                    Color.rgb(
                        221,
                        236,
                        232
                    )
                )

                cornerRadius =
                    18.dp().toFloat()

                setStroke(
                    4.dp(),
                    Color.rgb(
                        0,
                        137,
                        123
                    )
                )
            }


        container.background =
            borderDrawable


        /*
         * ==========================================
         * BORDER COLOR ANIMATION
         * ==========================================
         */

        bannerBorderAnimator?.cancel()


        bannerBorderAnimator =
            ValueAnimator.ofObject(
                ArgbEvaluator(),
                Color.rgb(0, 137, 123),
                Color.rgb(33, 150, 243),
                Color.rgb(156, 39, 176),
                Color.rgb(255, 87, 34),
                Color.rgb(255, 193, 7),
                Color.rgb(0, 137, 123)
            ).apply {

                duration = 4000L

                repeatCount =
                    ValueAnimator.INFINITE

                repeatMode =
                    ValueAnimator.RESTART

                addUpdateListener {

                    val color =
                        it.animatedValue as Int

                    borderDrawable.setStroke(
                        4.dp(),
                        color
                    )
                }

                start()
            }


        /*
         * ==========================================
         * FIRST BANNER
         * ==========================================
         */

        if (
            bannerIndex == 0 &&
            index == 0
        ) {

            Glide.with(this)
                .load(imageUrl)
                .centerCrop()
                .into(image)


            image.translationX =
                0f

            image.alpha =
                1f

            titleView.translationX =
                0f

            titleView.alpha =
                1f

            descriptionView.translationX =
                0f

            descriptionView.alpha =
                1f

            return
        }


        /*
         * ==========================================
         * SLIDE ANIMATION
         * ==========================================
         */

        val slideDistance =
            if (container.width > 0) {

                container.width.toFloat()

            } else {

                resources.displayMetrics.widthPixels.toFloat()
            }


        // পুরোনো ব্যানার বামে চলে যাবে

        image.animate()
            .translationX(-slideDistance)
            .alpha(0.3f)
            .setDuration(450L)
            .withEndAction {

                // নতুন ছবি Load

                Glide.with(this)
                    .load(imageUrl)
                    .centerCrop()
                    .into(image)


                // নতুন ছবি ডান দিক থেকে আসবে

                image.translationX =
                    slideDistance

                image.alpha =
                    0.3f


                image.animate()
                    .translationX(0f)
                    .alpha(1f)
                    .setDuration(550L)
                    .start()
            }
            .start()


        // TITLE ANIMATION

        titleView.animate()
            .translationX(-40.dp().toFloat())
            .alpha(0f)
            .setDuration(250L)
            .withEndAction {

                titleView.translationX =
                    40.dp().toFloat()

                titleView.animate()
                    .translationX(0f)
                    .alpha(1f)
                    .setDuration(450L)
                    .start()
            }
            .start()


        // DESCRIPTION ANIMATION

        descriptionView.animate()
            .translationX(-40.dp().toFloat())
            .alpha(0f)
            .setDuration(250L)
            .withEndAction {

                descriptionView.translationX =
                    40.dp().toFloat()

                descriptionView.animate()
                    .translationX(0f)
                    .alpha(1f)
                    .setDuration(450L)
                    .start()
            }
            .start()
    }


    private fun startBannerRotation() {

        bannerRunnable?.let {
            contentHandler.removeCallbacks(it)
        }


        if (bannerItems.size < 2) {
            return
        }


        bannerRunnable =
            object : Runnable {

                override fun run() {

                    bannerIndex =
                        (bannerIndex + 1) %
                                bannerItems.size


                    showBanner(
                        bannerIndex
                    )


                    val durationSeconds =
                        bannerItems[
                            bannerIndex
                        ]
                            .optInt(
                                "duration",
                                5
                            )
                            .coerceAtLeast(2)


                    contentHandler.postDelayed(
                        this,
                        durationSeconds * 1000L
                    )
                }
            }


        val firstDuration =
            bannerItems[0]
                .optInt(
                    "duration",
                    5
                )
                .coerceAtLeast(2)


        contentHandler.postDelayed(
            bannerRunnable!!,
            firstDuration * 1000L
        )
    }


    override fun onDestroy() {

        bannerRunnable?.let {
            contentHandler.removeCallbacks(it)
        }

        bannerBorderAnimator?.cancel()

        bannerBorderAnimator = null

        balanceHideRunnable?.let {
            balanceHandler.removeCallbacks(it)
        }
        balanceHideRunnable = null

        super.onDestroy()
    }


    // Integer কে DP-তে convert করার function
    private fun Int.dp(): Int {

        return (
                this *
                        resources.displayMetrics.density
                ).toInt()
    }
}
