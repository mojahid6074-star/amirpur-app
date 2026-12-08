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

class AssistanceActivity : Activity() {

    private val SUPPORT_API_URL =
        "https://script.google.com/macros/s/AKfycbzwyIO1TzpCzqvh18KGUo_d-r9du_WI45SFW2G6J3--reYvCaHaWvoxOtLZv0bJ_3Xzlw/exec"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val page = createPage()
        setContentView(page)
        SupportVisuals.animatePage(page, "emergency")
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
                Color.rgb(183, 28, 28),
                Color.rgb(211, 47, 47),
                Color.rgb(239, 83, 80)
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
        title.text = "🆘 জরুরি সহযোগিতা"
        title.textSize = 20f
        title.setTextColor(Color.WHITE)
        title.setTypeface(null, Typeface.BOLD)

        val subtitle = TextView(this)
        subtitle.text = "সহযোগিতার জন্য আবেদন করুন"
        subtitle.textSize = 12f
        subtitle.setTextColor(Color.rgb(255, 235, 235))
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
        // WARNING CARD
        // =====================================================

        val warning = LinearLayout(this)
        warning.orientation = LinearLayout.VERTICAL

        warning.setPadding(
            16.dp(),
            15.dp(),
            16.dp(),
            15.dp()
        )

        warning.background = roundedBackground(
            Color.rgb(255, 248, 230),
            18
        )

        val warningTitle = TextView(this)
        warningTitle.text = "⚠️ গুরুত্বপূর্ণ"
        warningTitle.textSize = 16f
        warningTitle.setTextColor(Color.rgb(140, 90, 0))
        warningTitle.setTypeface(null, Typeface.BOLD)

        val warningText = TextView(this)
        warningText.text =
            "এই ফর্মটি জরুরি সহযোগিতার আবেদন জানানোর জন্য। জীবন-ঝুঁকি বা তাৎক্ষণিক বিপদের ক্ষেত্রে সরাসরি জরুরি সেবা/কর্তৃপক্ষের সঙ্গে যোগাযোগ করুন।"

        warningText.textSize = 12.5f
        warningText.setTextColor(Color.rgb(105, 90, 65))
        warningText.setPadding(0, 7.dp(), 0, 0)
        warningText.setLineSpacing(3f, 1f)

        warning.addView(warningTitle)
        warning.addView(warningText)

        container.addView(
            warning,
            marginBottom(16)
        )

        // =====================================================
        // APPLICANT NAME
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
        // ASSISTANCE TYPE
        // =====================================================

        val typeLabel = createLabel(
            "🆘 সহযোগিতার ধরন"
        )

        container.addView(typeLabel)

        val typeSpinner = Spinner(this)

        val types = arrayOf(
            "সহযোগিতার ধরন নির্বাচন করুন",
            "চিকিৎসা সংক্রান্ত",
            "দুর্ঘটনা / জরুরি ঘটনা",
            "দরিদ্র / অসহায় ব্যক্তির সহায়তা",
            "দুর্যোগ / ক্ষতিগ্রস্ত পরিবার",
            "অন্যান্য"
        )

        val adapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_dropdown_item,
            types
        )

        typeSpinner.adapter = adapter

        typeSpinner.background = roundedBackground(
            Color.WHITE,
            14
        )

        container.addView(
            typeSpinner,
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
        // REQUIRED AMOUNT
        // =====================================================

        val amountInput = addInput(
            container,
            "💰 প্রয়োজনীয় অর্থের পরিমাণ",
            "যেমন: 5000"
        )

        amountInput.inputType =
            InputType.TYPE_CLASS_NUMBER

        // =====================================================
        // LOCATION
        // =====================================================

        val locationInput = addInput(
            container,
            "📍 ঘটনার / প্রয়োজনের স্থান",
            "যেখানে সহযোগিতা প্রয়োজন"
        )

        // =====================================================
        // DETAILS
        // =====================================================

        val detailsLabel = createLabel(
            "📝 সমস্যার বিস্তারিত বিবরণ"
        )

        container.addView(detailsLabel)

        val detailsInput = EditText(this)

        detailsInput.hint =
            "আপনার সমস্যাটি বিস্তারিতভাবে লিখুন..."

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

        detailsInput.minLines = 5
        detailsInput.maxLines = 8

        detailsInput.background =
            roundedBackground(
                Color.WHITE,
                16
            )

        container.addView(
            detailsInput,
            LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                130.dp()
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
        // SUBMIT BUTTON
        // =====================================================

        val submit = TextView(this)

        submit.text = "🆘   আবেদন জমা দিন"
        submit.textSize = 16f
        submit.setTextColor(Color.WHITE)
        submit.setTypeface(null, Typeface.BOLD)
        submit.gravity = Gravity.CENTER

        submit.background =
            GradientDrawable(
                GradientDrawable.Orientation.LEFT_RIGHT,
                intArrayOf(
                    Color.rgb(198, 40, 40),
                    Color.rgb(229, 57, 53)
                )
            ).apply {
                cornerRadius = 16.dp().toFloat()
            }

        submit.setPadding(
            10.dp(),
            0,
            10.dp(),
            0
        )

        submit.setOnClickListener {

            // =================================================
            // GET FORM DATA
            // =================================================

            val name =
                nameInput.text.toString().trim()

            val mobile =
                mobileInput.text.toString().trim()

            val address =
                addressInput.text.toString().trim()

            val amount =
                amountInput.text.toString().trim()

            val location =
                locationInput.text.toString().trim()

            val details =
                detailsInput.text.toString().trim()

            val selectedType =
                typeSpinner.selectedItemPosition

            val selectedTypeName =
                typeSpinner.selectedItem.toString()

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

            if (selectedType == 0) {
                Toast.makeText(
                    this,
                    "সহযোগিতার ধরন নির্বাচন করুন",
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

            if (location.isEmpty()) {
                locationInput.error =
                    "ঘটনার / প্রয়োজনের স্থান লিখুন"

                locationInput.requestFocus()

                return@setOnClickListener
            }

            if (details.isEmpty()) {
                detailsInput.error =
                    "সমস্যার বিস্তারিত বিবরণ লিখুন"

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
            // PREPARE DESCRIPTION
            // =================================================

            val finalDescription =
                "প্রয়োজনীয় অর্থের পরিমাণ: ৳$amount\n\n$details"

            // =================================================
            // JSON DATA
            // =================================================

            val jsonData = JSONObject().apply {

                put(
                    "action",
                    "submitSupportReport"
                )

                put(
                    "category",
                    "জরুরি সহযোগিতা"
                )

                put(
                    "subCategory",
                    selectedTypeName
                )

                put(
                    "name",
                    name
                )

                put(
                    "mobile",
                    mobile
                )

                put(
                    "address",
                    address
                )

                put(
                    "location",
                    location
                )

                put(
                    "description",
                    finalDescription
                )

                put(
                    "personInfo",
                    ""
                )

                put(
                    "anonymous",
                    "না"
                )

                put(
                    "attachment",
                    ""
                )
            }

            // =================================================
            // DISABLE BUTTON
            // =================================================

            submit.isEnabled = false
            submit.alpha = 0.65f
            submit.text = "⏳   আবেদন জমা হচ্ছে..."

            // =================================================
            // SEND TO GOOGLE APPS SCRIPT
            // =================================================

            Thread {

                try {

                    val result =
                        sendSupportReport(jsonData)

                    runOnUiThread {

                        submit.isEnabled = true
                        submit.alpha = 1f
                        submit.text = "🆘   আবেদন জমা দিন"

                        if (result.success) {

                            val reportId =
                                result.reportId

                            val successMessage =
                                if (reportId.isNotBlank()) {
                                    "✅ আবেদন সফলভাবে জমা হয়েছে।\nReport ID: $reportId"
                                } else {
                                    "✅ আবেদন সফলভাবে জমা হয়েছে।"
                                }

                            SupportVisuals.showSuccess(
                            this,
                            "জরুরি মুহূর্তে আমরা আপনার পাশে",
                            "আপনার আবেদনটি সফলভাবে গ্রহণ করা হয়েছে। আপনার পাশে থাকার জন্য আমরা সর্বোচ্চ চেষ্টা করব।",
                            result.reportId,
                            "emergency"
                        )

                            // Clear form ONLY after successful submission

                            nameInput.text.clear()
                            mobileInput.text.clear()
                            addressInput.text.clear()
                            amountInput.text.clear()
                            locationInput.text.clear()
                            detailsInput.text.clear()

                            typeSpinner.setSelection(0)
                            checkBox.isChecked = false

                        } else {

                            Toast.makeText(
                                this,
                                "❌ আবেদন জমা হয়নি।\n${result.message}",
                                Toast.LENGTH_LONG
                            ).show()
                        }
                    }

                } catch (e: Exception) {

                    runOnUiThread {

                        submit.isEnabled = true
                        submit.alpha = 1f
                        submit.text = "🆘   আবেদন জমা দিন"

                        Toast.makeText(
                            this,
                            "❌ সার্ভারের সাথে সংযোগ করা যায়নি।\nআবার চেষ্টা করুন।",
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
    // SEND SUPPORT REPORT
    // =========================================================

    private fun sendSupportReport(
        jsonData: JSONObject
    ): SubmitResult {

        var currentUrl = SUPPORT_API_URL
        var redirectCount = 0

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

            // Google Apps Script-এর redirect নিজে handle করব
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

            // =================================================
            // HANDLE GOOGLE APPS SCRIPT REDIRECT
            // =================================================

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
                 * এই redirect আসার আগেই submitSupportReport_()
                 * Google Sheet-এ আবেদন সংরক্ষণ করে ফেলেছে।
                 *
                 * তাই redirect পাওয়ার পর আবার GET/POST করা যাবে না।
                 * আবার request করলে একই আবেদন দ্বিতীয়বার জমা হতে পারে।
                 *
                 * তাই এখানে redirect-কে successful submission
                 * হিসেবে ধরা হচ্ছে।
                 */

                return SubmitResult(
                    success = true,
                    reportId = "",
                    message = "আপনার আবেদন সফলভাবে জমা হয়েছে।"
                )
            }

            // =================================================
            // READ RESPONSE
            // =================================================

            val responseText =
                if (responseCode in 200..299) {

                    connection.inputStream
                        .bufferedReader(Charsets.UTF_8)
                        .use {
                            it.readText()
                        }

                } else {

                    connection.errorStream
                        ?.bufferedReader(Charsets.UTF_8)
                        ?.use {
                            it.readText()
                        }
                        ?: ""
                }

            connection.disconnect()

            // =================================================
            // EMPTY RESPONSE
            // =================================================

            if (responseText.isBlank()) {

                return SubmitResult(
                    false,
                    "",
                    "সার্ভার থেকে কোনো উত্তর পাওয়া যায়নি।"
                )
            }

            // =================================================
            // PARSE JSON
            // =================================================

            try {

                var jsonText =
                    responseText.trim()

                // Google Apps Script-এর response-এর মধ্যে
                // অতিরিক্ত text/HTML থাকলে JSON অংশ বের করা হবে।

                val firstBrace =
                    jsonText.indexOf("{")

                val lastBrace =
                    jsonText.lastIndexOf("}")

                if (
                    firstBrace >= 0 &&
                    lastBrace > firstBrace
                ) {

                    jsonText =
                        jsonText.substring(
                            firstBrace,
                            lastBrace + 1
                        )
                }

                android.util.Log.d(
                    "SUPPORT_API",
                    "SERVER_RESPONSE = $responseText"
                )

                val response =
                    JSONObject(jsonText)

                val success =
                    response.optBoolean(
                        "success",
                        false
                    )

                val reportId =
                    response.optString(
                        "reportId",
                        ""
                    )

                val message =
                    response.optString(
                        "message",
                        if (success) {
                            "আবেদন সফলভাবে জমা হয়েছে।"
                        } else {
                            "আবেদন জমা হয়নি।"
                        }
                    )

                return SubmitResult(
                    success = success,
                    reportId = reportId,
                    message = message
                )

            } catch (e: Exception) {

                return SubmitResult(
                    false,
                    "",
                    "সার্ভারের উত্তর সঠিকভাবে পড়া যায়নি।"
                )
            }
        }

        return SubmitResult(
            false,
            "",
            "সার্ভারের redirect সীমা অতিক্রম করেছে।"
        )
    }

    // =========================================================
    // SUBMIT RESULT
    // =========================================================

    private data class SubmitResult(
        val success: Boolean,
        val reportId: String,
        val message: String
    )

    // =========================================================
    // INPUT FIELD
    // =========================================================

    private fun addInput(
        container: LinearLayout,
        label: String,
        hint: String
    ): EditText {

        val labelView =
            createLabel(label)

        container.addView(labelView)

        val input =
            EditText(this)

        input.hint = hint

        input.textSize = 14f

        input.setTextColor(
            Color.rgb(35, 55, 65)
        )

        input.setHintTextColor(
            Color.rgb(145, 155, 165)
        )

        input.setSingleLine(true)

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

        val label =
            TextView(this)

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
    // MARGIN
    // =========================================================

    private fun marginBottom(
        bottom: Int
    ): LinearLayout.LayoutParams {

        return LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        ).apply {

            setMargins(
                0,
                0,
                0,
                bottom.dp()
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