package com.amirpurpragati.jubosangha

import android.app.Activity
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.text.InputType
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.*
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

class FinancialAssistanceActivity : Activity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val page = createPage()
        setContentView(page)
        SupportVisuals.animatePage(page, "finance")
    }

    private fun createPage(): View {

        val root = LinearLayout(this)
        root.orientation = LinearLayout.VERTICAL
        root.setBackgroundColor(Color.rgb(244, 248, 252))

        // =====================================================
        // HEADER
        // =====================================================

        val header = LinearLayout(this)
        header.orientation = LinearLayout.HORIZONTAL
        header.gravity = Gravity.CENTER_VERTICAL
        header.setPadding(
            12.dp(),
            12.dp(),
            16.dp(),
            12.dp()
        )

        header.background = GradientDrawable(
            GradientDrawable.Orientation.TL_BR,
            intArrayOf(
                Color.rgb(0, 105, 92),
                Color.rgb(0, 137, 123),
                Color.rgb(21, 101, 192)
            )
        )

        val back = TextView(this)
        back.text = "‹"
        back.textSize = 38f
        back.setTextColor(Color.WHITE)
        back.gravity = Gravity.CENTER

        back.setOnClickListener {
            finish()
        }

        header.addView(
            back,
            LinearLayout.LayoutParams(
                48.dp(),
                52.dp()
            )
        )

        val headerText = LinearLayout(this)
        headerText.orientation = LinearLayout.VERTICAL
        headerText.setPadding(8.dp(), 0, 0, 0)

        val title = TextView(this)
        title.text = "💰 আর্থিক সহযোগিতা"
        title.textSize = 20f
        title.setTextColor(Color.WHITE)
        title.setTypeface(null, Typeface.BOLD)

        val subtitle = TextView(this)
        subtitle.text = "আর্থিক সহায়তার জন্য আবেদন করুন"
        subtitle.textSize = 12f
        subtitle.setTextColor(Color.rgb(220, 245, 242))
        subtitle.setPadding(0, 3.dp(), 0, 0)

        headerText.addView(title)
        headerText.addView(subtitle)

        header.addView(
            headerText,
            LinearLayout.LayoutParams(
                0,
                ViewGroup.LayoutParams.WRAP_CONTENT,
                1f
            )
        )

        root.addView(header)

        // =====================================================
        // SCROLL
        // =====================================================

        val scroll = ScrollView(this)
        scroll.isVerticalScrollBarEnabled = false

        val container = LinearLayout(this)
        container.orientation = LinearLayout.VERTICAL
        container.setPadding(
            16.dp(),
            18.dp(),
            16.dp(),
            28.dp()
        )

        // =====================================================
        // INTRO CARD
        // =====================================================

        val intro = LinearLayout(this)
        intro.orientation = LinearLayout.VERTICAL
        intro.setPadding(
            16.dp(),
            16.dp(),
            16.dp(),
            16.dp()
        )

        intro.background = roundedBackground(
            Color.WHITE,
            18
        )

        val introTitle = TextView(this)
        introTitle.text = "🤝 আর্থিক সহযোগিতার আবেদন"
        introTitle.textSize = 17f
        introTitle.setTextColor(
            Color.rgb(20, 60, 70)
        )
        introTitle.setTypeface(
            null,
            Typeface.BOLD
        )

        val introText = TextView(this)
        introText.text =
            "আর্থিক সমস্যার কারণ ও প্রয়োজনীয় তথ্য সঠিকভাবে পূরণ করুন। আবেদনটি দায়িত্বপ্রাপ্ত ব্যক্তির মাধ্যমে যাচাই করা হবে।"
        introText.textSize = 12.5f
        introText.setTextColor(
            Color.rgb(95, 105, 115)
        )
        introText.setPadding(
            0,
            7.dp(),
            0,
            0
        )
        introText.setLineSpacing(
            3f,
            1f
        )

        intro.addView(introTitle)
        intro.addView(introText)

        container.addView(
            intro,
            LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply {
                setMargins(
                    0,
                    0,
                    0,
                    16.dp()
                )
            }
        )

        // =====================================================
        // NAME
        // =====================================================

        val nameInput = addInput(
            container,
            "👤 আবেদনকারীর নাম",
            "আপনার পূর্ণ নাম লিখুন"
        )

        // =====================================================
        // MOBILE
        // =====================================================

        val mobileInput = addInput(
            container,
            "📱 মোবাইল নম্বর",
            "যেমন: 01XXXXXXXXX"
        )

        mobileInput.inputType =
            InputType.TYPE_CLASS_PHONE

        // =====================================================
        // ADDRESS
        // =====================================================

        val addressInput = addInput(
            container,
            "🏠 ঠিকানা",
            "গ্রাম / পাড়া / ইউনিয়ন / উপজেলা"
        )

        // =====================================================
        // ASSISTANCE REASON
        // =====================================================

        val reasonLabel =
            createLabel("💰 আর্থিক সহযোগিতার কারণ")

        container.addView(reasonLabel)

        val reasonSpinner = Spinner(this)

        val reasons = arrayOf(
            "কারণ নির্বাচন করুন",
            "চিকিৎসা খরচ",
            "অপারেশন / বড় চিকিৎসা",
            "দুর্ঘটনাজনিত সমস্যা",
            "দরিদ্র পরিবারের সহায়তা",
            "শিক্ষা সংক্রান্ত প্রয়োজন",
            "দুর্যোগ / ক্ষয়ক্ষতি",
            "অন্যান্য"
        )

        val adapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_dropdown_item,
            reasons
        )

        reasonSpinner.adapter = adapter

        container.addView(
            reasonSpinner,
            LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                52.dp()
            ).apply {
                setMargins(
                    0,
                    6.dp(),
                    0,
                    14.dp()
                )
            }
        )

        // =====================================================
        // AMOUNT
        // =====================================================

        val amountInput = addInput(
            container,
            "💵 প্রয়োজনীয় অর্থের পরিমাণ",
            "যেমন: 10000"
        )

        amountInput.inputType =
            InputType.TYPE_CLASS_NUMBER

        // =====================================================
        // DETAILS
        // =====================================================

        val detailsLabel =
            createLabel("📝 বিস্তারিত বিবরণ")

        container.addView(detailsLabel)

        val detailsInput = EditText(this)

        detailsInput.hint =
            "আপনার আর্থিক সমস্যার বিস্তারিত লিখুন..."

        detailsInput.textSize = 14f

        detailsInput.setTextColor(
            Color.rgb(35, 55, 65)
        )

        detailsInput.setHintTextColor(
            Color.rgb(145, 155, 165)
        )

        detailsInput.gravity =
            Gravity.TOP or Gravity.START

        detailsInput.setPadding(
            14.dp(),
            14.dp(),
            14.dp(),
            14.dp()
        )

        detailsInput.minLines = 6
        detailsInput.maxLines = 10

        detailsInput.background =
            roundedBackground(
                Color.WHITE,
                16
            )

        container.addView(
            detailsInput,
            LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                145.dp()
            ).apply {
                setMargins(
                    0,
                    6.dp(),
                    0,
                    16.dp()
                )
            }
        )

        // =====================================================
        // CONSENT
        // =====================================================

        val checkBox = CheckBox(this)

        checkBox.text =
            "আমি নিশ্চিত করছি যে উপরের তথ্যগুলো আমার জানা অনুযায়ী সঠিক।"

        checkBox.textSize = 12.5f

        checkBox.setTextColor(
            Color.rgb(65, 80, 90)
        )

        container.addView(
            checkBox,
            LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply {
                setMargins(
                    0,
                    0,
                    0,
                    18.dp()
                )
            }
        )

        // =====================================================
        // SUBMIT
        // =====================================================

        val submit = TextView(this)

        submit.text = "💰   আবেদন জমা দিন"
        submit.textSize = 16f
        submit.setTextColor(Color.WHITE)
        submit.setTypeface(
            null,
            Typeface.BOLD
        )
        submit.gravity = Gravity.CENTER

        submit.background =
            GradientDrawable().apply {
                setColor(
                    Color.rgb(0, 121, 107)
                )
                cornerRadius =
                    16.dp().toFloat()
            }

        submit.setOnClickListener {

            val name =
                nameInput.text.toString().trim()

            val mobile =
                mobileInput.text.toString().trim()

            val address =
                addressInput.text.toString().trim()

            val amount =
                amountInput.text.toString().trim()

            val details =
                detailsInput.text.toString().trim()

            val selectedReason =
                reasonSpinner.selectedItemPosition

            // =================================================
            // VALIDATION
            // =================================================

            if (name.isEmpty()) {
                nameInput.error =
                    "নাম লিখুন"
                nameInput.requestFocus()
                return@setOnClickListener
            }

            if (mobile.isEmpty()) {
                mobileInput.error =
                    "মোবাইল নম্বর লিখুন"
                mobileInput.requestFocus()
                return@setOnClickListener
            }

            if (address.isEmpty()) {
                addressInput.error =
                    "ঠিকানা লিখুন"
                addressInput.requestFocus()
                return@setOnClickListener
            }

            if (selectedReason == 0) {
                Toast.makeText(
                    this,
                    "আর্থিক সহযোগিতার কারণ নির্বাচন করুন",
                    Toast.LENGTH_SHORT
                ).show()
                return@setOnClickListener
            }

            if (amount.isEmpty()) {
                amountInput.error =
                    "প্রয়োজনীয় অর্থের পরিমাণ লিখুন"
                amountInput.requestFocus()
                return@setOnClickListener
            }

            if (details.isEmpty()) {
                detailsInput.error =
                    "বিস্তারিত বিবরণ লিখুন"
                detailsInput.requestFocus()
                return@setOnClickListener
            }

            if (!checkBox.isChecked) {
                Toast.makeText(
                    this,
                    "অনুগ্রহ করে তথ্যের সত্যতা নিশ্চিত করুন",
                    Toast.LENGTH_SHORT
                ).show()
                return@setOnClickListener
            }

            // =================================================
            // ONLINE SUBMIT
            // =================================================

            submit.isEnabled = false
            submit.alpha = 0.6f
            submit.text = "⏳   আবেদন জমা হচ্ছে..."

            val jsonData = JSONObject().apply {
                put("action", "submitSupportReport")
                put("category", "আর্থিক সহযোগিতা")
                put("subCategory", reasons[selectedReason])
                put("name", name)
                put("mobile", mobile)
                put("address", address)
                put("location", "")
                put("description", details)
                put("personInfo", "প্রয়োজনীয় অর্থের পরিমাণ: ৳$amount")
                put("anonymous", "না")
                put("attachment", "")
            }

            Thread {
                val result = sendSupportReport(jsonData)

                runOnUiThread {
                    submit.isEnabled = true
                    submit.alpha = 1f
                    submit.text = "💰   আবেদন জমা দিন"

                    if (result.success) {
                        val message =
                            if (result.reportId.isNotEmpty()) {
                                "আবেদন সফলভাবে জমা হয়েছে।\nরিপোর্ট ID: ${result.reportId}"
                            } else {
                                "আবেদন সফলভাবে জমা হয়েছে।"
                            }

                        SupportVisuals.showSuccess(
                            this,
                            "মানবিক সহায়তায় আমরা আপনার পাশে",
                            "আপনার আর্থিক সহযোগিতার আবেদনটি গ্রহণ করা হয়েছে। যাচাই-বাছাই শেষে পরবর্তী পদক্ষেপ জানানো হবে।",
                            result.reportId,
                            "finance"
                        )

                        nameInput.text.clear()
                        mobileInput.text.clear()
                        addressInput.text.clear()
                        amountInput.text.clear()
                        detailsInput.text.clear()
                        reasonSpinner.setSelection(0)
                        checkBox.isChecked = false

                    } else {
                        Toast.makeText(
                            this,
                            "❌ ${result.message}",
                            Toast.LENGTH_LONG
                        ).show()
                    }
                }
            }.start()
        }

        container.addView(
            submit,
            LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                54.dp()
            )
        )

        // =====================================================
        // FOOTER
        // =====================================================

        val footer = TextView(this)

        footer.text =
            "আমিরপুর প্রগতি যুব সংঘ\nমানবতার সেবায়, মানুষের পাশে"

        footer.textSize = 11f

        footer.setTextColor(
            Color.rgb(120, 130, 140)
        )

        footer.gravity = Gravity.CENTER

        footer.setPadding(
            0,
            20.dp(),
            0,
            0
        )

        container.addView(footer)

        scroll.addView(container)

        root.addView(
            scroll,
            LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                0,
                1f
            )
        )

        return root
    }

    // =========================================================
    // INPUT
    // =========================================================

    private fun addInput(
        container: LinearLayout,
        label: String,
        hint: String
    ): EditText {

        container.addView(
            createLabel(label)
        )

        val input = EditText(this)

        input.hint = hint
        input.textSize = 14f
        input.setSingleLine(true)

        input.setTextColor(
            Color.rgb(35, 55, 65)
        )

        input.setHintTextColor(
            Color.rgb(145, 155, 165)
        )

        input.setPadding(
            14.dp(),
            0,
            14.dp(),
            0
        )

        input.background =
            roundedBackground(
                Color.WHITE,
                16
            )

        container.addView(
            input,
            LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                54.dp()
            ).apply {
                setMargins(
                    0,
                    6.dp(),
                    0,
                    14.dp()
                )
            }
        )

        return input
    }

    // =========================================================
    // LABEL
    // =========================================================

    private fun createLabel(
        text: String
    ): TextView {

        val label = TextView(this)

        label.text = text
        label.textSize = 14f

        label.setTextColor(
            Color.rgb(35, 60, 75)
        )

        label.setTypeface(
            null,
            Typeface.BOLD
        )

        return label
    }

    // =========================================================
    // BACKGROUND
    // =========================================================

    private fun roundedBackground(
        color: Int,
        radius: Int
    ): GradientDrawable {

        return GradientDrawable().apply {

            setColor(color)

            cornerRadius =
                radius.dp().toFloat()

            setStroke(
                1.dp(),
                Color.rgb(228, 233, 238)
            )
        }
    }

    // =========================================================
    // SUPPORT REPORT API
    // =========================================================

    companion object {
        private const val SUPPORT_API_URL =
            "https://script.google.com/macros/s/AKfycbzwyIO1TzpCzqvh18KGUo_d-r9du_WI45SFW2G6J3--reYvCaHaWvoxOtLZv0bJ_3Xzlw/exec"
    }

    private data class SubmitResult(
        val success: Boolean,
        val reportId: String,
        val message: String
    )

    private fun sendSupportReport(
        jsonData: JSONObject
    ): SubmitResult {

        var currentUrl = SUPPORT_API_URL
        var redirectCount = 0

        try {
            while (redirectCount < 5) {

                val url = URL(currentUrl)

                val connection =
                    url.openConnection() as HttpURLConnection

                val requestMethod =
                    if (redirectCount == 0) "POST" else "GET"

                connection.requestMethod = requestMethod

                connection.setRequestProperty(
                    "Content-Type",
                    "application/json; charset=UTF-8"
                )

                connection.setRequestProperty(
                    "Accept",
                    "application/json"
                )

                connection.doOutput = true
                connection.doInput = true
                connection.useCaches = false

                // Google Apps Script-এর redirect নিজে handle করব।
                connection.instanceFollowRedirects = false

                connection.connectTimeout = 30000
                connection.readTimeout = 30000

                val body =
                    jsonData.toString()
                        .toByteArray(Charsets.UTF_8)

                connection.outputStream.use { output ->
                    output.write(body)
                    output.flush()
                }

                val responseCode =
                    connection.responseCode

                android.util.Log.d(
                    "SUPPORT_API",
                    "HTTP_CODE = $responseCode"
                )

                android.util.Log.d(
                    "SUPPORT_API",
                    "CURRENT_URL = $currentUrl"
                )

                // HANDLE GOOGLE APPS SCRIPT REDIRECT
                if (
                    responseCode == HttpURLConnection.HTTP_MOVED_PERM ||
                    responseCode == HttpURLConnection.HTTP_MOVED_TEMP ||
                    responseCode == HttpURLConnection.HTTP_SEE_OTHER ||
                    responseCode == 307 ||
                    responseCode == 308
                ) {

                    val location =
                        connection.getHeaderField("Location")

                    android.util.Log.d(
                        "SUPPORT_API",
                        "REDIRECT_TO = $location"
                    )

                    connection.disconnect()

                    /*
                     * Google Apps Script Web App-এ POST request
                     * সফলভাবে execute হওয়ার পর redirect আসতে পারে।
                     *
                     * Redirect আসার আগেই submitSupportReport_()
                     * Google Sheet-এ আবেদন সংরক্ষণ করে ফেলেছে।
                     *
                     * তাই redirect পাওয়ার পর আবার request করা যাবে না।
                     * আবার request করলে একই আবেদন দ্বিতীয়বার জমা হতে পারে।
                     *
                     * তাই redirect-কে successful submission হিসেবে ধরা হচ্ছে।
                     */

                    return SubmitResult(
                        success = true,
                        reportId = "",
                        message = "আপনার আবেদন সফলভাবে জমা হয়েছে।"
                    )
                }

                val inputStream =
                    if (responseCode in 200..299) {
                        connection.inputStream
                    } else {
                        connection.errorStream
                    }

                val responseText =
                    inputStream?.bufferedReader()?.use {
                        it.readText()
                    } ?: ""

                android.util.Log.d(
                    "SUPPORT_API",
                    "SERVER_RESPONSE = $responseText"
                )

                connection.disconnect()

                if (responseText.isNotBlank()) {
                    try {
                        val response =
                            JSONObject(responseText)

                        val success =
                            response.optBoolean("success", false)

                        val reportId =
                            response.optString("reportId", "")

                        val message =
                            response.optString(
                                "message",
                                "সার্ভার থেকে সঠিক উত্তর পাওয়া যায়নি।"
                            )

                        return SubmitResult(
                            success = success,
                            reportId = reportId,
                            message = message
                        )

                    } catch (e: Exception) {
                        android.util.Log.e(
                            "SUPPORT_API",
                            "JSON_PARSE_ERROR",
                            e
                        )
                    }
                }

                return SubmitResult(
                    success = false,
                    reportId = "",
                    message = "সার্ভারের উত্তর সঠিকভাবে পড়া যায়নি।"
                )
            }

            return SubmitResult(
                success = false,
                reportId = "",
                message = "সার্ভারের redirect সীমা অতিক্রম করেছে।"
            )

        } catch (e: Exception) {

            android.util.Log.e(
                "SUPPORT_API",
                "SUBMIT_ERROR",
                e
            )

            return SubmitResult(
                success = false,
                reportId = "",
                message =
                    e.message
                        ?: "ইন্টারনেট বা সার্ভারের সাথে সংযোগ করা যায়নি।"
            )
        }
    }

    // =========================================================
    // DP
    // =========================================================

    private fun Int.dp(): Int {

        return (
                this *
                        resources.displayMetrics.density
                ).toInt()
    }
}