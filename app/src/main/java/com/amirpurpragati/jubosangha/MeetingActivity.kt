package com.amirpurpragati.jubosangha

import android.animation.AnimatorSet
import android.animation.ObjectAnimator
import android.app.Activity
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.View
import android.view.animation.AccelerateDecelerateInterpolator
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast

import com.bumptech.glide.Glide

import org.json.JSONArray
import org.json.JSONObject

import java.net.HttpURLConnection
import java.net.URL
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit

class MeetingActivity : Activity() {

    // ============================================================
    // VIEWS
    // ============================================================

    private lateinit var ivHostPhoto: ImageView
    private lateinit var tvHostName: TextView
    private lateinit var tvHostRole: TextView

    private lateinit var tvMeetingStatus: TextView
    private lateinit var tvMeetingTitle: TextView
    private lateinit var tvMeetingTopic: TextView
    private lateinit var tvMeetingDate: TextView
    private lateinit var tvMeetingTime: TextView

    private lateinit var tvCountdownTitle: TextView
    private lateinit var tvCountdownDays: TextView
    private lateinit var tvCountdownHours: TextView
    private lateinit var tvCountdownMinutes: TextView
    private lateinit var tvCountdownSeconds: TextView

    private lateinit var tvElapsedTime: TextView
    private lateinit var tvClockIcon: TextView

    private lateinit var btnJoinNow: Button

    private lateinit var liveRing: View
    private lateinit var liveDot: View

    private lateinit var hostCard: View
    private lateinit var infoCard: View
    private lateinit var countdownCard: View

    private lateinit var liveClockContainer: View
    private lateinit var bgGlow1: View
    private lateinit var bgGlow2: View

    // ============================================================
    // API
    // ============================================================

    private val apiUrl =
        "https://script.google.com/macros/s/AKfycbzwyIO1TzpCzqvh18KGUo_d-r9du_WI45SFW2G6J3--reYvCaHaWvoxOtLZv0bJ_3Xzlw/exec"

    // ============================================================
    // THREAD
    // ============================================================

    private val executor =
        Executors.newSingleThreadExecutor()

    private val handler =
        Handler(Looper.getMainLooper())

    // ============================================================
    // MEETING DATA
    // ============================================================

    private var meetingStartMillis: Long? = null
    private var meetingEndMillis: Long? = null

    private var meetingHostId = ""
    private var meetingPhotoName = ""
    private var meetingRoomId = ""

    // ============================================================
    // ANIMATION
    // ============================================================

    private var liveRingAnimator: AnimatorSet? = null
    private var liveDotAnimator: ObjectAnimator? = null
    private var buttonAnimator: AnimatorSet? = null
    private var isJoinAnimating = false

    // ============================================================
    // COUNTDOWN
    // ============================================================

    private val countdownRunnable =
        object : Runnable {

            override fun run() {

                updateMeetingStatus()

                handler.postDelayed(
                    this,
                    1000L
                )
            }
        }

    // ============================================================
    // ON CREATE
    // ============================================================

    override fun onCreate(
        savedInstanceState: Bundle?
    ) {

        super.onCreate(savedInstanceState)

        setContentView(
            R.layout.activity_meeting
        )

        initViews()

        prepareInitialUI()

        startScreenAnimation()

        startBackgroundAnimation()

        loadMeetingData()
    }

    // ============================================================
    // INIT VIEWS
    // ============================================================

    private fun initViews() {

        ivHostPhoto =
            findViewById(R.id.ivHostPhoto)

        tvHostName =
            findViewById(R.id.tvHostName)

        tvHostRole =
            findViewById(R.id.tvHostRole)

        tvMeetingStatus =
            findViewById(R.id.tvMeetingStatus)

        tvMeetingTitle =
            findViewById(R.id.tvMeetingTitle)

        tvMeetingTopic =
            findViewById(R.id.tvMeetingTopic)

        tvMeetingDate =
            findViewById(R.id.tvMeetingDate)

        tvMeetingTime =
            findViewById(R.id.tvMeetingTime)

        tvCountdownTitle =
            findViewById(R.id.tvCountdownTitle)

        tvCountdownDays =
            findViewById(R.id.tvCountdownDays)

        tvCountdownHours =
            findViewById(R.id.tvCountdownHours)

        tvCountdownMinutes =
            findViewById(R.id.tvCountdownMinutes)

        tvCountdownSeconds =
            findViewById(R.id.tvCountdownSeconds)

        tvElapsedTime =
            findViewById(R.id.tvElapsedTime)

        tvClockIcon =
            findViewById(R.id.tvClockIcon)

        btnJoinNow =
            findViewById(R.id.btnJoinNow)

        liveRing =
            findViewById(R.id.liveRing)

        liveDot =
            findViewById(R.id.liveDot)

        hostCard =
            findViewById(R.id.hostCard)

        infoCard =
            findViewById(R.id.infoCard)

        countdownCard =
            findViewById(R.id.countdownCard)

        liveClockContainer =
            findViewById(R.id.liveClockContainer)

        bgGlow1 =
            findViewById(R.id.bgGlow1)

        bgGlow2 =
            findViewById(R.id.bgGlow2)

        btnJoinNow.setOnClickListener {
            handleJoin()
        }
    }

    // ============================================================
    // INITIAL UI
    // ============================================================

    private fun prepareInitialUI() {

        btnJoinNow.isEnabled =
            false

        btnJoinNow.text =
            "MEETING NOT STARTED"

        btnJoinNow.setTextColor(
            android.graphics.Color.rgb(
                102,
                112,
                133
            )
        )

        btnJoinNow.setBackgroundResource(
            R.drawable.bg_meeting_join_disabled
        )

        liveRing.visibility =
            View.INVISIBLE

        liveDot.visibility =
            View.INVISIBLE

        liveClockContainer.visibility =
            View.GONE
    }

    // ============================================================
    // SCREEN ENTRY ANIMATION
    // ============================================================

    private fun startScreenAnimation() {

        val views =
            listOf(
                hostCard,
                infoCard,
                countdownCard,
                btnJoinNow
            )

        for (index in views.indices) {

            val view = views[index]

            view.alpha = 0f
            view.translationY = 40f
            view.scaleX = 0.96f
            view.scaleY = 0.96f

            view.animate()
                .alpha(1f)
                .translationY(0f)
                .scaleX(1f)
                .scaleY(1f)
                .setStartDelay(
                    100L + index * 120L
                )
                .setDuration(550L)
                .setInterpolator(
                    AccelerateDecelerateInterpolator()
                )
                .start()
        }
    }

    // ============================================================
    // BACKGROUND ANIMATION
    // ============================================================

    private fun startBackgroundAnimation() {

        bgGlow1.animate()
            .translationX(35f)
            .translationY(25f)
            .scaleX(1.15f)
            .scaleY(1.15f)
            .setDuration(4200L)
            .setInterpolator(
                AccelerateDecelerateInterpolator()
            )
            .withEndAction {

                bgGlow1.animate()
                    .translationX(0f)
                    .translationY(0f)
                    .scaleX(1f)
                    .scaleY(1f)
                    .setDuration(4200L)
                    .withEndAction {
                        startBackgroundAnimation()
                    }
                    .start()
            }
            .start()

        bgGlow2.animate()
            .translationX(-25f)
            .translationY(-25f)
            .scaleX(1.12f)
            .scaleY(1.12f)
            .setDuration(5000L)
            .setInterpolator(
                AccelerateDecelerateInterpolator()
            )
            .withEndAction {

                bgGlow2.animate()
                    .translationX(0f)
                    .translationY(0f)
                    .scaleX(1f)
                    .scaleY(1f)
                    .setDuration(5000L)
                    .withEndAction {
                        startBackgroundAnimation()
                    }
                    .start()
            }
            .start()
    }

    // ============================================================
    // LOAD MEETING DATA
    // ============================================================

    private fun loadMeetingData() {

        executor.execute {

            var connection: HttpURLConnection? = null

            try {

                val url =
                    URL(
                        "$apiUrl?action=getMeetingData"
                    )

                connection =
                    url.openConnection()
                            as HttpURLConnection

                connection.requestMethod =
                    "GET"

                connection.connectTimeout =
                    15000

                connection.readTimeout =
                    15000

                connection.useCaches =
                    false

                connection.doInput =
                    true

                val responseCode =
                    connection.responseCode

                val response =
                    if (
                        responseCode in 200..299
                    ) {

                        connection.inputStream
                            .bufferedReader()
                            .use {
                                it.readText()
                            }

                    } else {

                        connection.errorStream
                            ?.bufferedReader()
                            ?.use {
                                it.readText()
                            }
                            ?: "HTTP Error: $responseCode"
                    }

                if (
                    responseCode !in 200..299
                ) {

                    throw Exception(
                        "HTTP $responseCode\n$response"
                    )
                }

                if (
                    response.isBlank()
                ) {

                    throw Exception(
                        "API থেকে কোনো response পাওয়া যায়নি"
                    )
                }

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
                            "API success=false দিয়েছে"
                        )
                    )
                }

                val data =
                    root.optJSONArray(
                        "data"
                    )

                if (
                    data == null ||
                    data.length() == 0
                ) {

                    runOnUiThread {

                        showNoMeeting(
                            "এই মুহূর্তে কোনো সভা নির্ধারিত নেই"
                        )
                    }

                    return@execute
                }

                val meeting =
                    selectBestMeeting(data)

                if (
                    meeting == null
                ) {

                    runOnUiThread {

                        showNoMeeting(
                            "কোনো কার্যকর সভা পাওয়া যায়নি"
                        )
                    }

                    return@execute
                }

                parseMeeting(
                    meeting
                )

            } catch (
                e: Exception
            ) {

                runOnUiThread {

                    showApiError(
                        e.message
                            ?: "Unknown error"
                    )
                }

            } finally {

                connection?.disconnect()
            }
        }
    }

    // ============================================================
    // SELECT BEST MEETING
    // ============================================================

    private fun selectBestMeeting(
        data: JSONArray
    ): JSONObject? {

        val now =
            System.currentTimeMillis()

        var liveMeeting: JSONObject? = null
        var upcomingMeeting: JSONObject? = null
        var upcomingStart = Long.MAX_VALUE
        var latestPastMeeting: JSONObject? = null
        var latestPastStart = Long.MIN_VALUE

        for (
        i in 0 until data.length()
        ) {

            val item =
                data.optJSONObject(i)
                    ?: continue

            val status =
                item.optString(
                    "status",
                    ""
                ).trim()

            if (
                status.equals(
                    "Cancelled",
                    ignoreCase = true
                )
            ) {
                continue
            }

            val date =
                item.optString(
                    "meetingDate",
                    ""
                ).trim()

            val start =
                item.optString(
                    "startTime",
                    ""
                ).trim()

            val end =
                item.optString(
                    "endTime",
                    ""
                ).trim()

            val startMillis =
                parseMeetingDateTime(
                    date,
                    start
                )
                    ?: continue

            val endMillis =
                parseMeetingDateTime(
                    date,
                    end
                )

            if (
                now >= startMillis &&
                (
                        endMillis == null ||
                                now < endMillis
                        )
            ) {

                liveMeeting =
                    item

                break
            }

            if (
                startMillis > now &&
                startMillis < upcomingStart
            ) {

                upcomingStart =
                    startMillis

                upcomingMeeting =
                    item
            }

            if (
                startMillis <= now &&
                startMillis > latestPastStart
            ) {

                latestPastStart =
                    startMillis

                latestPastMeeting =
                    item
            }
        }

        return liveMeeting
            ?: upcomingMeeting
            ?: latestPastMeeting
    }

    // ============================================================
    // PARSE MEETING
    // ============================================================

    private fun parseMeeting(
        meeting: JSONObject
    ) {

        val meetingTitle =
            meeting.optString(
                "meetingTitle",
                ""
            ).trim()

        val meetingDate =
            meeting.optString(
                "meetingDate",
                ""
            ).trim()

        val startTime =
            meeting.optString(
                "startTime",
                ""
            ).trim()

        val endTime =
            meeting.optString(
                "endTime",
                ""
            ).trim()

        val meetingTopic =
            meeting.optString(
                "meetingTopic",
                ""
            ).trim()

        meetingHostId =
            meeting.optString(
                "hostId",
                ""
            ).trim()

        val hostName =
            meeting.optString(
                "hostName",
                ""
            ).trim()

        meetingPhotoName =
            meeting.optString(
                "photoName",
                ""
            ).trim()

        meetingRoomId =
            meeting.optString(
                "roomId",
                ""
            ).trim()

        meetingStartMillis =
            parseMeetingDateTime(
                meetingDate,
                startTime
            )

        meetingEndMillis =
            parseMeetingDateTime(
                meetingDate,
                endTime
            )

        runOnUiThread {

            tvMeetingTitle.text =
                if (
                    meetingTitle.isNotEmpty()
                ) {
                    meetingTitle
                } else {
                    "সভা"
                }

            tvMeetingTopic.text =
                if (
                    meetingTopic.isNotEmpty()
                ) {
                    meetingTopic
                } else {
                    "আলোচনার বিষয় পাওয়া যায়নি"
                }

            tvMeetingDate.text =
                if (
                    meetingDate.isNotEmpty()
                ) {
                    meetingDate
                } else {
                    "--"
                }

            tvMeetingTime.text =
                when {

                    startTime.isNotEmpty() &&
                            endTime.isNotEmpty() -> {

                        "$startTime — $endTime"
                    }

                    startTime.isNotEmpty() -> {

                        startTime
                    }

                    else -> {

                        "--"
                    }
                }

            tvHostName.text =
                when {

                    hostName.isNotEmpty() ->
                        hostName

                    meetingHostId.isNotEmpty() ->
                        "Host ID: $meetingHostId"

                    else ->
                        "Meeting Host"
                }

            loadHostPhoto(
                meetingPhotoName
            )

            if (
                meetingStartMillis == null
            ) {

                showTimeError()

            } else {

                handler.removeCallbacks(
                    countdownRunnable
                )

                handler.post(
                    countdownRunnable
                )
            }
        }
    }

    // ============================================================
    // MEETING STATUS
    // ============================================================

    private fun updateMeetingStatus() {

        val start =
            meetingStartMillis
                ?: return

        val end =
            meetingEndMillis

        val now =
            System.currentTimeMillis()

        if (
            now < start
        ) {

            showUpcomingState(
                start - now
            )

            return
        }

        if (
            end == null ||
            now < end
        ) {

            showLiveState(
                start,
                now,
                end
            )

            return
        }

        showEndedState()
    }

    // ============================================================
    // UPCOMING STATE
    // ============================================================

    private fun showUpcomingState(
        remaining: Long
    ) {

        tvMeetingStatus.text =
            "UPCOMING"

        tvMeetingStatus.setTextColor(
            android.graphics.Color.rgb(
                184,
                192,
                207
            )
        )

        tvCountdownTitle.text =
            "সভা শুরু হতে বাকি"

        btnJoinNow.isEnabled =
            false

        btnJoinNow.text =
            "MEETING NOT STARTED"

        btnJoinNow.setTextColor(
            android.graphics.Color.rgb(
                102,
                112,
                133
            )
        )

        btnJoinNow.setBackgroundResource(
            R.drawable.bg_meeting_join_disabled
        )

        stopLiveAnimation()

        liveClockContainer.visibility =
            View.GONE

        showCountdown(
            remaining
        )
    }

    // ============================================================
    // LIVE STATE
    // ============================================================

    private fun showLiveState(
        start: Long,
        now: Long,
        end: Long?
    ) {

        tvMeetingStatus.text =
            "● LIVE NOW"

        tvMeetingStatus.setTextColor(
            android.graphics.Color.rgb(
                102,
                255,
                153
            )
        )

        tvCountdownTitle.text =
            "সভা শেষ হতে বাকি"

        btnJoinNow.isEnabled =
            true

        btnJoinNow.text =
            "🟢  JOIN MEETING"

        btnJoinNow.setTextColor(
            android.graphics.Color.WHITE
        )

        btnJoinNow.setBackgroundResource(
            R.drawable.bg_meeting_join_live
        )

        startLiveAnimation()

        liveClockContainer.visibility =
            View.VISIBLE

        val elapsed =
            now - start

        showElapsedMeetingTime(
            elapsed
        )

        if (
            end != null
        ) {

            showCountdown(
                end - now
            )

        } else {

            clearCountdown()
        }
    }

    // ============================================================
    // ENDED STATE
    // ============================================================

    private fun showEndedState() {

        tvMeetingStatus.text =
            "ENDED"

        tvMeetingStatus.setTextColor(
            android.graphics.Color.rgb(
                126,
                136,
                153
            )
        )

        tvCountdownTitle.text =
            "সভা শেষ হয়েছে"

        btnJoinNow.isEnabled =
            false

        btnJoinNow.text =
            "MEETING ENDED"

        btnJoinNow.setTextColor(
            android.graphics.Color.rgb(
                102,
                112,
                133
            )
        )

        btnJoinNow.setBackgroundResource(
            R.drawable.bg_meeting_join_disabled
        )

        stopLiveAnimation()

        liveClockContainer.visibility =
            View.GONE

        clearCountdown()
    }

    // ============================================================
    // SHOW ELAPSED TIME
    // ============================================================

    private fun showElapsedMeetingTime(
        elapsedMillis: Long
    ) {

        val safeElapsed =
            elapsedMillis.coerceAtLeast(
                0L
            )

        val totalSeconds =
            TimeUnit.MILLISECONDS.toSeconds(
                safeElapsed
            )

        val hours =
            totalSeconds / 3600L

        val minutes =
            (totalSeconds % 3600L) / 60L

        val seconds =
            totalSeconds % 60L

        tvElapsedTime.text =
            String.format(
                Locale.US,
                "%02d:%02d:%02d",
                hours,
                minutes,
                seconds
            )

        tvClockIcon.animate()
            .rotationBy(8f)
            .setDuration(250L)
            .withEndAction {

                tvClockIcon.animate()
                    .rotationBy(-8f)
                    .setDuration(250L)
                    .start()
            }
            .start()
    }

    // ============================================================
    // COUNTDOWN
    // ============================================================

    private fun showCountdown(
        remainingMillis: Long
    ) {

        val remaining =
            remainingMillis.coerceAtLeast(
                0L
            )

        val totalSeconds =
            TimeUnit.MILLISECONDS.toSeconds(
                remaining
            )

        val days =
            totalSeconds / 86400L

        val hours =
            (totalSeconds % 86400L) / 3600L

        val minutes =
            (totalSeconds % 3600L) / 60L

        val seconds =
            totalSeconds % 60L

        tvCountdownDays.text =
            String.format(
                Locale.US,
                "%02d",
                days
            )

        tvCountdownHours.text =
            String.format(
                Locale.US,
                "%02d",
                hours
            )

        tvCountdownMinutes.text =
            String.format(
                Locale.US,
                "%02d",
                minutes
            )

        tvCountdownSeconds.text =
            String.format(
                Locale.US,
                "%02d",
                seconds
            )
    }

    // ============================================================
    // CLEAR COUNTDOWN
    // ============================================================

    private fun clearCountdown() {

        tvCountdownDays.text =
            "00"

        tvCountdownHours.text =
            "00"

        tvCountdownMinutes.text =
            "00"

        tvCountdownSeconds.text =
            "00"
    }

    // ============================================================
    // LIVE ANIMATION
    // ============================================================

    private fun startLiveAnimation() {

        liveRing.visibility =
            View.VISIBLE

        liveDot.visibility =
            View.VISIBLE

        liveRingAnimator?.cancel()

        val scaleX =
            ObjectAnimator.ofFloat(
                liveRing,
                View.SCALE_X,
                0.92f,
                1.08f,
                0.92f
            )

        val scaleY =
            ObjectAnimator.ofFloat(
                liveRing,
                View.SCALE_Y,
                0.92f,
                1.08f,
                0.92f
            )

        val alpha =
            ObjectAnimator.ofFloat(
                liveRing,
                View.ALPHA,
                0.35f,
                0.90f,
                0.35f
            )

        liveRingAnimator =
            AnimatorSet().apply {

                playTogether(
                    scaleX,
                    scaleY,
                    alpha
                )

                duration =
                    1400L

                interpolator =
                    AccelerateDecelerateInterpolator()

                start()
            }

        liveRingAnimator?.addListener(
            object :
                android.animation.Animator.AnimatorListener {

                override fun onAnimationStart(
                    animation: android.animation.Animator
                ) {}

                override fun onAnimationCancel(
                    animation: android.animation.Animator
                ) {}

                override fun onAnimationRepeat(
                    animation: android.animation.Animator
                ) {}

                override fun onAnimationEnd(
                    animation: android.animation.Animator
                ) {

                    if (
                        meetingStartMillis != null &&
                        liveRing.visibility == View.VISIBLE
                    ) {
                        startLiveAnimation()
                    }
                }
            }
        )

        liveDotAnimator?.cancel()

        liveDotAnimator =
            ObjectAnimator.ofFloat(
                liveDot,
                View.ALPHA,
                0.35f,
                1f,
                0.35f
            ).apply {

                duration =
                    900L

                repeatCount =
                    ObjectAnimator.INFINITE

                repeatMode =
                    ObjectAnimator.RESTART

                start()
            }

        startJoinButtonAnimation()
    }

    // ============================================================
    // STOP LIVE ANIMATION
    // ============================================================

    private fun stopLiveAnimation() {

        liveRingAnimator?.cancel()

        liveRingAnimator = null

        liveDotAnimator?.cancel()

        liveDotAnimator = null

        buttonAnimator?.cancel()

        buttonAnimator = null

        liveRing.visibility =
            View.INVISIBLE

        liveDot.visibility =
            View.INVISIBLE

        liveRing.scaleX = 1f
        liveRing.scaleY = 1f
        liveRing.alpha = 1f

        btnJoinNow.scaleX = 1f
        btnJoinNow.scaleY = 1f
    }

    // ============================================================
    // JOIN BUTTON ANIMATION
    // ============================================================

    private fun startJoinButtonAnimation() {

        buttonAnimator?.cancel()

        val scaleX =
            ObjectAnimator.ofFloat(
                btnJoinNow,
                View.SCALE_X,
                1f,
                1.015f,
                1f
            )

        val scaleY =
            ObjectAnimator.ofFloat(
                btnJoinNow,
                View.SCALE_Y,
                1f,
                1.015f,
                1f
            )

        buttonAnimator =
            AnimatorSet().apply {

                playTogether(
                    scaleX,
                    scaleY
                )

                duration =
                    1400L

                interpolator =
                    AccelerateDecelerateInterpolator()

                start()
            }

        buttonAnimator?.addListener(
            object :
                android.animation.Animator.AnimatorListener {

                override fun onAnimationStart(
                    animation: android.animation.Animator
                ) {}

                override fun onAnimationCancel(
                    animation: android.animation.Animator
                ) {}

                override fun onAnimationRepeat(
                    animation: android.animation.Animator
                ) {}

                override fun onAnimationEnd(
                    animation: android.animation.Animator
                ) {

                    if (
                        btnJoinNow.isEnabled
                    ) {
                        startJoinButtonAnimation()
                    }
                }
            }
        )
    }

    // ============================================================
    // BUTTON CLICK ANIMATION
    // ============================================================

    private fun buttonClickAnimation() {

        btnJoinNow.animate()
            .scaleX(0.96f)
            .scaleY(0.96f)
            .setDuration(90L)
            .withEndAction {

                btnJoinNow.animate()
                    .scaleX(1f)
                    .scaleY(1f)
                    .setDuration(150L)
                    .start()
            }
            .start()
    }

    // ============================================================
    // HOST PHOTO
    // ============================================================

    private fun loadHostPhoto(
        photoName: String
    ) {

        if (
            photoName.isBlank()
        ) {

            ivHostPhoto.setImageResource(
                android.R.drawable.ic_menu_gallery
            )

            return
        }

        val resourceName =
            photoName
                .trim()
                .substringBeforeLast(".")
                .lowercase(Locale.US)

        val resourceId =
            resources.getIdentifier(
                resourceName,
                "drawable",
                packageName
            )

        if (
            resourceId != 0
        ) {

            Glide.with(this)
                .load(resourceId)
                .circleCrop()
                .into(ivHostPhoto)

        } else {

            if (
                resourceName == "tutul001"
            ) {

                Glide.with(this)
                    .load(R.drawable.tutul001)
                    .circleCrop()
                    .into(ivHostPhoto)

            } else {

                ivHostPhoto.setImageResource(
                    android.R.drawable.ic_menu_gallery
                )
            }
        }

        ivHostPhoto.alpha = 0f
        ivHostPhoto.scaleX = 0.75f
        ivHostPhoto.scaleY = 0.75f

        ivHostPhoto.animate()
            .alpha(1f)
            .scaleX(1f)
            .scaleY(1f)
            .setDuration(700L)
            .setInterpolator(
                AccelerateDecelerateInterpolator()
            )
            .start()
    }

    // ============================================================
    // HANDLE JOIN (Direct Google Meet Open without Dialog)
    // ============================================================

    private fun handleJoin() {
        if (isJoinAnimating) return

        val start = meetingStartMillis
        val end = meetingEndMillis
        val now = System.currentTimeMillis()

        if (start == null) {
            Toast.makeText(this, "সভার সময় পাওয়া যায়নি", Toast.LENGTH_SHORT).show()
            return
        }
        if (now < start) {
            Toast.makeText(this, "সভা এখনো শুরু হয়নি", Toast.LENGTH_SHORT).show()
            return
        }
        if (end != null && now >= end) {
            Toast.makeText(this, "সভা শেষ হয়ে গেছে", Toast.LENGTH_SHORT).show()
            return
        }
        if (meetingRoomId.isBlank()) {
            Toast.makeText(this, "মিটিং লিংক পাওয়া যায়নি", Toast.LENGTH_SHORT).show()
            return
        }

        playJoinFlipAnimation()
    }

    // 3D card flip: validate first, animate, then open the actual meeting link.
    private fun playJoinFlipAnimation() {
        isJoinAnimating = true
        btnJoinNow.isEnabled = false
        btnJoinNow.pivotX = btnJoinNow.width / 2f
        btnJoinNow.pivotY = btnJoinNow.height / 2f
        btnJoinNow.cameraDistance = 12000f * resources.displayMetrics.density

        val flipOut = ObjectAnimator.ofFloat(btnJoinNow, View.ROTATION_Y, 0f, 90f).apply {
            duration = 300L
            interpolator = AccelerateDecelerateInterpolator()
        }
        flipOut.addListener(object : android.animation.AnimatorListenerAdapter() {
            override fun onAnimationEnd(animation: android.animation.Animator) {
                btnJoinNow.text = "JOINING..."
                btnJoinNow.setBackgroundResource(R.drawable.bg_meeting_join_live)
                btnJoinNow.rotationY = -90f

                val flipIn = ObjectAnimator.ofFloat(btnJoinNow, View.ROTATION_Y, -90f, 0f).apply {
                    duration = 300L
                    interpolator = AccelerateDecelerateInterpolator()
                }
                flipIn.addListener(object : android.animation.AnimatorListenerAdapter() {
                    override fun onAnimationEnd(animation: android.animation.Animator) {
                        btnJoinNow.rotationY = 0f
                        isJoinAnimating = false
                        openLiveMeeting()
                    }
                })
                flipIn.start()
            }
        })
        flipOut.start()
    }

    // Open the configured meeting link after the flip. Android/Meet handles joining.
    private fun openLiveMeeting() {
        val googleMeetUrl = if (meetingRoomId.startsWith("http", ignoreCase = true)) {
            meetingRoomId
        } else {
            "https://meet.google.com/$meetingRoomId"
        }

        try {
            val intent = android.content.Intent(
                android.content.Intent.ACTION_VIEW,
                android.net.Uri.parse(googleMeetUrl)
            )
            startActivity(intent)
            btnJoinNow.isEnabled = true
        } catch (e: Exception) {
            btnJoinNow.text = "JOIN MEETING"
            btnJoinNow.setBackgroundResource(R.drawable.bg_meeting_join_live)
            btnJoinNow.isEnabled = true
            btnJoinNow.rotationY = 0f
            Toast.makeText(this, "মিটিং লিংকটি ওপেন করা যাচ্ছে না", Toast.LENGTH_SHORT).show()
        }
    }

    // ============================================================
    // NO MEETING
    // ============================================================

    private fun showNoMeeting(
        message: String
    ) {

        tvMeetingStatus.text =
            "NO MEETING"

        tvCountdownTitle.text =
            message

        btnJoinNow.isEnabled =
            false

        btnJoinNow.text =
            "NO MEETING"

        btnJoinNow.setBackgroundResource(
            R.drawable.bg_meeting_join_disabled
        )

        stopLiveAnimation()

        liveClockContainer.visibility =
            View.GONE

        clearCountdown()
    }

    // ============================================================
    // TIME ERROR
    // ============================================================

    private fun showTimeError() {

        tvMeetingStatus.text =
            "TIME ERROR"

        tvCountdownTitle.text =
            "সভার সময় নির্ধারণ করা যাচ্ছে না"

        btnJoinNow.isEnabled =
            false

        btnJoinNow.text =
            "TIME UNAVAILABLE"

        btnJoinNow.setBackgroundResource(
            R.drawable.bg_meeting_join_disabled
        )

        clearCountdown()

        stopLiveAnimation()
    }

    // ============================================================
    // API ERROR
    // ============================================================

    private fun showApiError(
        error: String
    ) {

        tvMeetingStatus.text =
            "CONNECTION ERROR"

        tvCountdownTitle.text =
            "সভা তথ্য লোড করা যায়নি"

        btnJoinNow.isEnabled =
            false

        btnJoinNow.text =
            "TRY AGAIN"

        btnJoinNow.setBackgroundResource(
            R.drawable.bg_meeting_join_disabled
        )

        btnJoinNow.setOnClickListener {

            buttonClickAnimation()

            loadMeetingData()
        }

        stopLiveAnimation()

        clearCountdown()

        Toast.makeText(
            this,
            "Meeting API Error:\n$error",
            Toast.LENGTH_LONG
        ).show()
    }

    // ============================================================
    // DATE + TIME PARSER
    // ============================================================

    private fun parseMeetingDateTime(
        dateText: String,
        timeText: String
    ): Long? {

        var date =
            normalizeDigits(
                dateText.trim()
            )

        var time =
            normalizeDigits(
                timeText.trim()
            )

        if (
            date.isEmpty() ||
            time.isEmpty()
        ) {
            return null
        }

        date =
            date.replace(
                Regex(
                    "(?i)date\\s*:\\s*"
                ),
                ""
            ).trim()

        time =
            time.replace(
                Regex(
                    "(?i)time\\s*:\\s*"
                ),
                ""
            ).trim()

        time =
            time.replace(
                Regex("\\s+"),
                " "
            ).trim()

        val datePatterns =
            listOf(
                "dd.MM.yy",
                "d.MM.yy",
                "dd.M.yy",
                "d.M.yy",
                "dd.MM.yyyy",
                "d.MM.yyyy",
                "dd.M.yyyy",
                "d.M.yyyy",
                "dd/MM/yy",
                "d/MM/yy",
                "dd/M/yy",
                "d/M/yy",
                "dd/MM/yyyy",
                "d/MM/yyyy",
                "dd/M/yyyy",
                "d/M/yyyy",
                "MM/dd/yy",
                "M/dd/yy",
                "MM/d/yy",
                "M/d/yy",
                "MM/dd/yyyy",
                "M/dd/yyyy",
                "MM/d/yyyy",
                "M/d/yyyy",
                "dd-MM-yy",
                "d-MM-yy",
                "dd-M-yy",
                "d-M-yy",
                "dd-MM-yyyy",
                "d-MM-yyyy",
                "dd-M-yyyy",
                "d-M-yyyy",
                "yyyy-MM-dd",
                "yyyy.MM.dd",
                "yyyy/MM/dd"
            )

        val timePatterns =
            listOf(
                "HH:mm",
                "H:mm",
                "HH:mm:ss",
                "H:mm:ss",
                "hh:mm a",
                "h:mm a",
                "hh:mm:ss a",
                "h:mm:ss a",
                "HH.mm",
                "H.mm",
                "hh.mm a",
                "h.mm a"
            )

        for (
        datePattern in datePatterns
        ) {

            for (
            timePattern in timePatterns
            ) {

                try {

                    val sdf =
                        SimpleDateFormat(
                            "$datePattern $timePattern",
                            Locale.US
                        )

                    sdf.isLenient = false

                    val parsed =
                        sdf.parse(
                            "$date $time"
                        )

                    if (
                        parsed != null
                    ) {

                        return parsed.time
                    }

                } catch (
                    _: Exception
                ) {
                }
            }
        }

        return parseManually(
            date,
            time
        )
    }

    // ============================================================
    // MANUAL PARSER
    // ============================================================

    private fun parseManually(
        dateText: String,
        timeText: String
    ): Long? {

        return try {

            val dateParts =
                dateText.split(
                    ".",
                    "/",
                    "-"
                )

            if (
                dateParts.size != 3
            ) {
                return null
            }

            val first =
                dateParts[0]
                    .trim()
                    .toInt()

            val second =
                dateParts[1]
                    .trim()
                    .toInt()

            val third =
                dateParts[2]
                    .trim()
                    .toInt()

            val year: Int
            val month: Int
            val day: Int

            if (
                first >= 1000
            ) {

                year = first
                month = second
                day = third

            } else {

                day = first
                month = second
                year =
                    if (
                        third < 100
                    ) {
                        third + 2000
                    } else {
                        third
                    }
            }

            val cleanTime =
                timeText
                    .replace(
                        Regex("(?i)AM|PM"),
                        ""
                    )
                    .trim()

            val parts =
                cleanTime.split(
                    ":",
                    "."
                )

            var hour =
                parts[0]
                    .trim()
                    .toInt()

            val minute =
                if (
                    parts.size >= 2
                ) {
                    parts[1]
                        .trim()
                        .toInt()
                } else {
                    0
                }

            val secondOfTime =
                if (parts.size >= 3) {
                    parts[2]
                        .trim()
                        .toInt()
                } else {
                    0
                }

            val upper =
                timeText.uppercase(
                    Locale.US
                )

            if (
                upper.contains("PM") &&
                hour < 12
            ) {
                hour += 12
            }

            if (
                upper.contains("AM") &&
                hour == 12
            ) {
                hour = 0
            }

            if (
                month !in 1..12 ||
                day !in 1..31 ||
                hour !in 0..23 ||
                minute !in 0..59 ||
                secondOfTime !in 0..59
            ) {
                return null
            }

            val calendar =
                Calendar.getInstance()

            calendar.set(
                Calendar.YEAR,
                year
            )

            calendar.set(
                Calendar.MONTH,
                month - 1
            )

            calendar.set(
                Calendar.DAY_OF_MONTH,
                day
            )

            calendar.set(
                Calendar.HOUR_OF_DAY,
                hour
            )

            calendar.set(
                Calendar.MINUTE,
                minute
            )

            calendar.set(
                Calendar.SECOND,
                secondOfTime
            )

            calendar.set(
                Calendar.MILLISECOND,
                0
            )

            calendar.timeInMillis

        } catch (
            _: Exception
        ) {

            null
        }
    }

    // ============================================================
    // BANGLA DIGITS
    // ============================================================

    private fun normalizeDigits(
        value: String
    ): String {

        val bangla =
            "০১২৩৪৫৬৭৮৯"

        val english =
            "0123456789"

        val result =
            StringBuilder()

        for (
        char in value
        ) {

            val index =
                bangla.indexOf(
                    char
                )

            if (
                index >= 0
            ) {

                result.append(
                    english[index]
                )

            } else {

                result.append(
                    char
                )
            }
        }

        return result.toString()
    }

    // ============================================================
    // DESTROY
    // ============================================================

    override fun onDestroy() {

        handler.removeCallbacks(
            countdownRunnable
        )

        stopLiveAnimation()

        executor.shutdownNow()

        super.onDestroy()
    }
}