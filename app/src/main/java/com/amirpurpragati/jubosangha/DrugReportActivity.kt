package com.amirpurpragati.jubosangha

import android.app.Activity
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.text.InputType
import android.view.Gravity
import android.view.ViewGroup
import android.widget.*
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

class DrugReportActivity : Activity() {

    private lateinit var rootLayout: LinearLayout

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        showWarningScreen()
    }

    // =========================================================
    // সতর্কতা পেজ
    // =========================================================

    private fun showWarningScreen() {

        rootLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.rgb(243, 247, 251))
        }

        // =====================================================
        // HEADER
        // =====================================================

        val header = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER

            setPadding(
                20.dp(),
                22.dp(),
                20.dp(),
                22.dp()
            )

            background = GradientDrawable(
                GradientDrawable.Orientation.TL_BR,
                intArrayOf(
                    Color.rgb(102, 25, 25),
                    Color.rgb(160, 35, 35)
                )
            )
        }

        val title = TextView(this).apply {
            text = "🚫  মাদক সংক্রান্ত গোপন তথ্য"
            textSize = 22f
            setTextColor(Color.WHITE)
            typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.CENTER
        }

        val subtitle = TextView(this).apply {
            text = "আমিরপুর প্রগতি যুব সংঘ"
            textSize = 14f
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER

            setPadding(
                0,
                7.dp(),
                0,
                0
            )
        }

        header.addView(title)
        header.addView(subtitle)

        rootLayout.addView(
            header,
            LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
        )

        // =====================================================
        // SCROLL
        // =====================================================

        val scrollView = ScrollView(this)

        val content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL

            setPadding(
                16.dp(),
                18.dp(),
                16.dp(),
                24.dp()
            )
        }

        // =====================================================
        // WARNING CARD
        // =====================================================

        val warningCard = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL

            setPadding(
                18.dp(),
                18.dp(),
                18.dp(),
                18.dp()
            )

            background = roundedBackground(
                Color.rgb(255, 245, 245),
                18.dp()
            )
        }

        val warningTitle = TextView(this).apply {
            text = "⚠️ গুরুত্বপূর্ণ সতর্কতা"
            textSize = 19f
            setTextColor(Color.rgb(150, 25, 25))
            typeface = Typeface.DEFAULT_BOLD
        }

        warningCard.addView(warningTitle)

        val warningText = TextView(this).apply {

            text = """
                এই ফর্মটি শুধুমাত্র মাদক সংক্রান্ত গুরুত্বপূর্ণ তথ্য দায়িত্বশীলভাবে জানানোর জন্য।

                • আপনার জানা বা দেখা সত্য তথ্য প্রদান করুন।
                • কোনো ব্যক্তির বিরুদ্ধে মিথ্যা বা ভিত্তিহীন অভিযোগ করবেন না।
                • অনুমান বা গুজবের ভিত্তিতে তথ্য দেওয়া থেকে বিরত থাকুন।
                • কাউকে প্রকাশ্যে মাদকাসক্ত বা অপরাধী হিসেবে চিহ্নিত করবেন না।
                • সংগঠন কর্তৃপক্ষ প্রয়োজন অনুযায়ী তথ্য যাচাই করবে।
                • জরুরি বিপদের ক্ষেত্রে সরাসরি সংশ্লিষ্ট আইনশৃঙ্খলা বাহিনী বা জরুরি সেবায় যোগাযোগ করুন।

                আপনার দেওয়া তথ্য গোপনীয়ভাবে সংরক্ষণ করার চেষ্টা করা হবে। তবে আইনগত বা নিরাপত্তাজনিত প্রয়োজন হলে সংশ্লিষ্ট কর্তৃপক্ষের সঙ্গে তথ্য শেয়ার করা হতে পারে।

                এই রিপোর্টটি শুধুমাত্র একটি তথ্য/অভিযোগ হিসেবে গণ্য হবে; এটি কোনো ব্যক্তির অপরাধ প্রমাণ করে না।
            """.trimIndent()

            textSize = 15f
            setTextColor(Color.rgb(65, 65, 65))
            setLineSpacing(5f, 1f)
        }

        warningCard.addView(
            warningText,
            LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply {
                topMargin = 10.dp()
            }
        )

        content.addView(
            warningCard,
            LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
        )

        // =====================================================
        // CONTINUE BUTTON
        // =====================================================

        val continueButton = Button(this).apply {

            text = "আমি বুঝেছি, তথ্য দিতে চাই"
            textSize = 16f
            setTextColor(Color.WHITE)
            typeface = Typeface.DEFAULT_BOLD

            background = roundedBackground(
                Color.rgb(150, 35, 35),
                14.dp()
            )

            setPadding(
                10.dp(),
                12.dp(),
                10.dp(),
                12.dp()
            )

            setOnClickListener {
                showReportForm()
            }
        }

        content.addView(
            continueButton,
            LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                56.dp()
            ).apply {
                topMargin = 22.dp()
            }
        )

        // =====================================================
        // BACK BUTTON
        // =====================================================

        val backButton = Button(this).apply {

            text = "← ফিরে যান"
            textSize = 15f
            setTextColor(Color.rgb(60, 60, 60))

            background = roundedBackground(
                Color.WHITE,
                14.dp()
            )

            setOnClickListener {
                finish()
            }
        }

        content.addView(
            backButton,
            LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                52.dp()
            ).apply {
                topMargin = 10.dp()
            }
        )

        scrollView.addView(content)

        rootLayout.addView(
            scrollView,
            LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                0,
                1f
            )
        )

        setContentView(rootLayout)
        SupportVisuals.animatePage(rootLayout, "drug")
    }

    // =========================================================
    // গোপন তথ্যের ফর্ম
    // =========================================================

    private fun showReportForm() {

        rootLayout.removeAllViews()
        SupportVisuals.animatePage(rootLayout, "drug")

        // =====================================================
        // HEADER
        // =====================================================

        val header = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER

            setPadding(
                20.dp(),
                18.dp(),
                20.dp(),
                18.dp()
            )

            background = GradientDrawable(
                GradientDrawable.Orientation.TL_BR,
                intArrayOf(
                    Color.rgb(102, 25, 25),
                    Color.rgb(160, 35, 35)
                )
            )
        }

        val title = TextView(this).apply {
            text = "🚫 গোপন তথ্য প্রদান"
            textSize = 21f
            setTextColor(Color.WHITE)
            typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.CENTER
        }

        val subtitle = TextView(this).apply {
            text = "তথ্যটি দায়িত্বশীলভাবে প্রদান করুন"
            textSize = 13f
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER

            setPadding(
                0,
                5.dp(),
                0,
                0
            )
        }

        header.addView(title)
        header.addView(subtitle)

        rootLayout.addView(
            header,
            LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
        )

        // =====================================================
        // SCROLL
        // =====================================================

        val scrollView = ScrollView(this)

        val form = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL

            setPadding(
                16.dp(),
                18.dp(),
                16.dp(),
                25.dp()
            )
        }

        // =====================================================
        // পরিচয় গোপন রাখার অপশন
        // =====================================================

        val anonymousCheck = CheckBox(this).apply {
            text = "🔒 আমার পরিচয় গোপন রাখা হোক"
            textSize = 16f
            setTextColor(Color.rgb(45, 45, 45))
            typeface = Typeface.DEFAULT_BOLD
        }

        form.addView(
            anonymousCheck,
            LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
        )

        // =====================================================
        // PRIVACY
        // =====================================================

        val privacyText = TextView(this).apply {

            text =
                "পরিচয় গোপন রাখার অনুরোধ করা হলে আপনার পরিচয় সাধারণভাবে প্রকাশ করা হবে না। তবে আইনগত বা নিরাপত্তাজনিত প্রয়োজনে তথ্য সংশ্লিষ্ট কর্তৃপক্ষের কাছে দেওয়া হতে পারে।"

            textSize = 13f
            setTextColor(Color.DKGRAY)

            setPadding(
                10.dp(),
                0,
                10.dp(),
                12.dp()
            )
        }

        form.addView(privacyText)

        // =====================================================
        // NAME
        // =====================================================

        val nameInput = createInput(
            "👤 আপনার নাম",
            "নাম লিখুন"
        )

        form.addView(nameInput)

        // =====================================================
        // MOBILE
        // =====================================================

        val mobileInput = createInput(
            "📱 মোবাইল নম্বর",
            "মোবাইল নম্বর লিখুন"
        )

        mobileInput.inputType =
            InputType.TYPE_CLASS_PHONE

        form.addView(
            mobileInput,
            fieldParams()
        )

        // =====================================================
        // LOCATION
        // =====================================================

        val locationInput = createInput(
            "📍 ঘটনার স্থান",
            "গ্রাম / এলাকা / নির্দিষ্ট স্থান লিখুন"
        )

        form.addView(
            locationInput,
            fieldParams()
        )

        // =====================================================
        // DATE / TIME
        // =====================================================

        val dateTimeInput = createInput(
            "📅 আনুমানিক তারিখ / সময়",
            "যেমন: ৫ অক্টোবর ২০২৬, রাত ১০টা"
        )

        form.addView(
            dateTimeInput,
            fieldParams()
        )

        // =====================================================
        // PERSON INFORMATION
        // =====================================================

        val personInput = createInput(
            "👥 সংশ্লিষ্ট ব্যক্তির তথ্য (ঐচ্ছিক)",
            "শুধুমাত্র প্রয়োজনীয় ও জানা তথ্য লিখুন"
        )

        form.addView(
            personInput,
            fieldParams()
        )

        // =====================================================
        // DETAILS
        // =====================================================

        val detailsInput = createInput(
            "📝 বিস্তারিত তথ্য",
            "আপনি কী দেখেছেন বা কী তথ্য জানেন বিস্তারিত লিখুন"
        )

        detailsInput.minLines = 6

        detailsInput.gravity =
            Gravity.TOP or Gravity.START

        detailsInput.inputType =
            InputType.TYPE_CLASS_TEXT or
                    InputType.TYPE_TEXT_FLAG_MULTI_LINE

        form.addView(
            detailsInput,
            fieldParams()
        )

        // =====================================================
        // CONFIRMATION
        // =====================================================

        val confirmCheck = CheckBox(this).apply {

            text =
                "☑️ আমি নিশ্চিত করছি যে, আমার দেওয়া তথ্য আমার জানা / দেখা তথ্যের ভিত্তিতে এবং আমি ইচ্ছাকৃতভাবে মিথ্যা তথ্য দিচ্ছি না।"

            textSize = 14f
            setTextColor(Color.rgb(55, 55, 55))
        }

        form.addView(
            confirmCheck,
            LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply {
                topMargin = 8.dp()
            }
        )

        // =====================================================
        // SUBMIT BUTTON
        // =====================================================

        /*
         * এখানে Button-টি apply{} দিয়ে না বানিয়ে আলাদাভাবে
         * তৈরি করা হয়েছে।
         *
         * এর ফলে setOnClickListener-এর ভিতরে
         * submitButton reference-এর সমস্যা হবে না।
         */

        val submitButton = Button(this)

        submitButton.text =
            "🚫  গোপন তথ্য জমা দিন"

        submitButton.textSize = 16f

        submitButton.setTextColor(
            Color.WHITE
        )

        submitButton.typeface =
            Typeface.DEFAULT_BOLD

        submitButton.background =
            roundedBackground(
                Color.rgb(145, 30, 30),
                14.dp()
            )

        // =====================================================
        // SUBMIT CLICK
        // =====================================================

        submitButton.setOnClickListener {

            val name =
                nameInput.text.toString().trim()

            val mobile =
                mobileInput.text.toString().trim()

            val location =
                locationInput.text.toString().trim()

            val dateTime =
                dateTimeInput.text.toString().trim()

            val personInfo =
                personInput.text.toString().trim()

            val details =
                detailsInput.text.toString().trim()

            // =================================================
            // VALIDATION
            // =================================================

            if (
                name.isEmpty() &&
                !anonymousCheck.isChecked
            ) {

                nameInput.error =
                    "নাম লিখুন অথবা পরিচয় গোপন রাখার অপশন নির্বাচন করুন"

                nameInput.requestFocus()

                return@setOnClickListener
            }

            if (
                mobile.isEmpty() &&
                !anonymousCheck.isChecked
            ) {

                mobileInput.error =
                    "মোবাইল নম্বর লিখুন"

                mobileInput.requestFocus()

                return@setOnClickListener
            }

            if (location.isEmpty()) {

                locationInput.error =
                    "ঘটনার স্থান লিখুন"

                locationInput.requestFocus()

                return@setOnClickListener
            }

            if (details.isEmpty()) {

                detailsInput.error =
                    "বিস্তারিত তথ্য লিখুন"

                detailsInput.requestFocus()

                return@setOnClickListener
            }

            if (!confirmCheck.isChecked) {

                Toast.makeText(
                    this@DrugReportActivity,
                    "তথ্যের নিশ্চয়তা দিতে হবে",
                    Toast.LENGTH_SHORT
                ).show()

                return@setOnClickListener
            }

            // =================================================
            // SUBMIT START
            // =================================================

            submitButton.isEnabled = false

            submitButton.alpha = 0.6f

            submitButton.text =
                "⏳  তথ্য জমা হচ্ছে..."

            // =================================================
            // DESCRIPTION তৈরি
            // =================================================

            val finalDescription =
                if (dateTime.isNotEmpty()) {

                    "আনুমানিক তারিখ / সময়: $dateTime\n\n$details"

                } else {

                    details
                }

            // =================================================
            // JSON DATA
            // =================================================

            val jsonData =
                JSONObject().apply {

                    put(
                        "action",
                        "submitSupportReport"
                    )

                    put(
                        "category",
                        "মাদক সংক্রান্ত গোপন তথ্য"
                    )

                    put(
                        "subCategory",
                        "মাদক সংক্রান্ত গোপন তথ্য"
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
                        ""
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
                        personInfo
                    )

                    put(
                        "anonymous",
                        if (anonymousCheck.isChecked) {
                            "হ্যাঁ"
                        } else {
                            "না"
                        }
                    )

                    put(
                        "attachment",
                        ""
                    )
                }

            // =================================================
            // BACKGROUND REQUEST
            // =================================================

            Thread {

                val result =
                    sendSupportReport(jsonData)

                runOnUiThread {

                    // Button আবার চালু
                    submitButton.isEnabled = true

                    submitButton.alpha = 1f

                    submitButton.text =
                        "🚫  গোপন তথ্য জমা দিন"

                    // =================================================
                    // SUCCESS
                    // =================================================

                    if (result.success) {

                        val message =
                            if (
                                result.reportId.isNotEmpty()
                            ) {

                                "তথ্য সফলভাবে জমা হয়েছে।\nরিপোর্ট ID: ${result.reportId}"

                            } else {

                                "তথ্য সফলভাবে জমা হয়েছে।"
                            }

                        SupportVisuals.showSuccess(
                            this,
                            "আপনার তথ্যটি গ্রহণ করা হয়েছে",
                            "আপনার দেওয়া তথ্যটি গ্রহণ করা হয়েছে। তথ্যের গোপনীয়তা ও নিরাপত্তাকে গুরুত্ব দিয়ে বিষয়টি পর্যালোচনা করা হবে।",
                            result.reportId,
                            "drug"
                        )

                        // =================================================
                        // FORM CLEAR
                        // =================================================

                        nameInput.text.clear()

                        mobileInput.text.clear()

                        locationInput.text.clear()

                        dateTimeInput.text.clear()

                        personInput.text.clear()

                        detailsInput.text.clear()

                        anonymousCheck.isChecked =
                            false

                        confirmCheck.isChecked =
                            false

                    } else {

                        // =================================================
                        // ERROR
                        // =================================================

                        Toast.makeText(
                            this@DrugReportActivity,
                            "❌ ${result.message}",
                            Toast.LENGTH_LONG
                        ).show()
                    }
                }

            }.start()
        }

        form.addView(
            submitButton,
            LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                56.dp()
            ).apply {
                topMargin = 18.dp()
            }
        )

        // =====================================================
        // FOOTER
        // =====================================================

        val footer = TextView(this).apply {

            text =
                "🔐 আপনার তথ্য দায়িত্বশীলভাবে সংরক্ষণ ও যাচাই করা হবে।"

            textSize = 13f

            setTextColor(
                Color.GRAY
            )

            gravity =
                Gravity.CENTER

            setPadding(
                8.dp(),
                18.dp(),
                8.dp(),
                0
            )
        }

        form.addView(footer)

        scrollView.addView(form)

        rootLayout.addView(
            scrollView,
            LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                0,
                1f
            )
        )
    }

    // =========================================================
    // INPUT তৈরি
    // =========================================================

    private fun createInput(
        label: String,
        hint: String
    ): EditText {

        val input =
            EditText(this)

        input.hint =
            "$label\n$hint"

        input.textSize =
            15f

        input.setTextColor(
            Color.rgb(35, 35, 35)
        )

        input.setHintTextColor(
            Color.GRAY
        )

        input.setPadding(
            16.dp(),
            12.dp(),
            16.dp(),
            12.dp()
        )

        input.background =
            roundedBackground(
                Color.WHITE,
                14.dp()
            )

        return input
    }

    // =========================================================
    // FIELD PARAMS
    // =========================================================

    private fun fieldParams():
            LinearLayout.LayoutParams {

        return LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        ).apply {

            topMargin =
                12.dp()
        }
    }

    // =========================================================
    // ROUNDED BACKGROUND
    // =========================================================

    private fun roundedBackground(
        color: Int,
        radius: Int
    ): GradientDrawable {

        return GradientDrawable().apply {

            setColor(color)

            cornerRadius =
                radius.toFloat()
        }
    }

    // =========================================================
    // SUPPORT REPORT API
    // =========================================================

    companion object {

        private const val SUPPORT_API_URL =
            "https://script.google.com/macros/s/AKfycbzwyIO1TzpCzqvh18KGUo_d-r9du_WI45SFW2G6J3--reYvCaHaWvoxOtLZv0bJ_3Xzlw/exec"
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
    // SEND SUPPORT REPORT
    // =========================================================

    private fun sendSupportReport(
        jsonData: JSONObject
    ): SubmitResult {

        var currentUrl =
            SUPPORT_API_URL

        var redirectCount =
            0

        try {

            while (redirectCount < 5) {

                val url =
                    URL(currentUrl)

                val connection =
                    url.openConnection()
                            as HttpURLConnection

                /*
                 * প্রথম request POST।
                 *
                 * Google Apps Script redirect করলে
                 * redirect-এ আবার POST করা হবে না।
                 */
                val requestMethod =
                    if (redirectCount == 0) {
                        "POST"
                    } else {
                        "GET"
                    }

                connection.requestMethod =
                    requestMethod

                connection.setRequestProperty(
                    "Content-Type",
                    "application/json; charset=UTF-8"
                )

                connection.setRequestProperty(
                    "Accept",
                    "application/json"
                )

                connection.doOutput =
                    true

                connection.doInput =
                    true

                connection.useCaches =
                    false

                // Google Apps Script redirect নিজে handle করা হবে
                connection.instanceFollowRedirects =
                    false

                connection.connectTimeout =
                    30000

                connection.readTimeout =
                    30000

                // =================================================
                // POST BODY
                // =================================================

                val body =
                    jsonData
                        .toString()
                        .toByteArray(
                            Charsets.UTF_8
                        )

                connection.outputStream.use { output ->

                    output.write(body)

                    output.flush()
                }

                // =================================================
                // RESPONSE CODE
                // =================================================

                val responseCode =
                    connection.responseCode

                android.util.Log.d(
                    "DRUG_REPORT_API",
                    "HTTP_CODE = $responseCode"
                )

                android.util.Log.d(
                    "DRUG_REPORT_API",
                    "CURRENT_URL = $currentUrl"
                )

                // =================================================
                // REDIRECT
                // =================================================

                if (
                    responseCode ==
                    HttpURLConnection.HTTP_MOVED_PERM ||

                    responseCode ==
                    HttpURLConnection.HTTP_MOVED_TEMP ||

                    responseCode ==
                    HttpURLConnection.HTTP_SEE_OTHER ||

                    responseCode == 307 ||

                    responseCode == 308
                ) {

                    val location =
                        connection.getHeaderField(
                            "Location"
                        )

                    android.util.Log.d(
                        "DRUG_REPORT_API",
                        "REDIRECT_TO = $location"
                    )

                    connection.disconnect()

                    /*
                     * Google Apps Script-এর POST request
                     * server-side execute হওয়ার পর redirect
                     * আসতে পারে।
                     *
                     * সেই অবস্থায় আবার POST করা হচ্ছে না।
                     * কারণ করলে একই তথ্য দ্বিতীয়বার জমা হতে পারে।
                     *
                     * তাই redirect-কে successful submission
                     * হিসেবে ধরা হচ্ছে।
                     */

                    return SubmitResult(
                        success = true,
                        reportId = "",
                        message =
                            "তথ্য সফলভাবে জমা হয়েছে।"
                    )
                }

                // =================================================
                // SERVER RESPONSE
                // =================================================

                val inputStream =
                    if (
                        responseCode in 200..299
                    ) {

                        connection.inputStream

                    } else {

                        connection.errorStream
                    }

                val responseText =
                    inputStream
                        ?.bufferedReader()
                        ?.use {
                            it.readText()
                        }
                        ?: ""

                android.util.Log.d(
                    "DRUG_REPORT_API",
                    "SERVER_RESPONSE = $responseText"
                )

                connection.disconnect()

                // =================================================
                // JSON RESPONSE
                // =================================================

                if (
                    responseText.isNotBlank()
                ) {

                    try {

                        val response =
                            JSONObject(
                                responseText
                            )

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
                                "সার্ভার থেকে সঠিক উত্তর পাওয়া যায়নি।"
                            )

                        return SubmitResult(
                            success =
                                success,

                            reportId =
                                reportId,

                            message =
                                message
                        )

                    } catch (e: Exception) {

                        android.util.Log.e(
                            "DRUG_REPORT_API",
                            "JSON_PARSE_ERROR",
                            e
                        )
                    }
                }

                return SubmitResult(
                    success = false,
                    reportId = "",
                    message =
                        "সার্ভারের উত্তর সঠিকভাবে পড়া যায়নি।"
                )
            }

            return SubmitResult(
                success = false,
                reportId = "",
                message =
                    "সার্ভারের redirect সীমা অতিক্রম করেছে।"
            )

        } catch (e: Exception) {

            android.util.Log.e(
                "DRUG_REPORT_API",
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