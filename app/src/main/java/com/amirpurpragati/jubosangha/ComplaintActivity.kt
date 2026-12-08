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

class ComplaintActivity : Activity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val page = createPage()
        setContentView(page)
        SupportVisuals.animatePage(page, "complaint")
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
                Color.rgb(0, 77, 70),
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
        title.text = "📝 অভিযোগ করুন"
        title.textSize = 20f
        title.setTextColor(Color.WHITE)
        title.setTypeface(null, Typeface.BOLD)

        val subtitle = TextView(this)
        subtitle.text = "আপনার সমস্যা বা অভিযোগ আমাদের জানান"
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
        // INFORMATION CARD
        // =====================================================

        val infoCard = LinearLayout(this)
        infoCard.orientation = LinearLayout.VERTICAL
        infoCard.setPadding(
            16.dp(),
            16.dp(),
            16.dp(),
            16.dp()
        )

        infoCard.background = roundedBackground(
            Color.WHITE,
            18
        )

        val infoTitle = TextView(this)
        infoTitle.text = "📢 অভিযোগ জানানোর আগে"
        infoTitle.textSize = 17f
        infoTitle.setTextColor(
            Color.rgb(20, 60, 70)
        )
        infoTitle.setTypeface(
            null,
            Typeface.BOLD
        )

        val infoText = TextView(this)
        infoText.text =
            "অভিযোগের ক্ষেত্রে যথাসম্ভব সঠিক ও যাচাইযোগ্য তথ্য দিন। কোনো ব্যক্তি সম্পর্কে মিথ্যা, অপমানজনক বা ভিত্তিহীন অভিযোগ করা থেকে বিরত থাকুন।"
        infoText.textSize = 12.5f
        infoText.setTextColor(
            Color.rgb(95, 105, 115)
        )
        infoText.setPadding(
            0,
            7.dp(),
            0,
            0
        )
        infoText.setLineSpacing(3f, 1f)

        infoCard.addView(infoTitle)
        infoCard.addView(infoText)

        container.addView(
            infoCard,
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
            "👤 অভিযোগকারীর নাম",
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
            "🏠 আপনার ঠিকানা",
            "গ্রাম / পাড়া / ইউনিয়ন / উপজেলা"
        )

        // =====================================================
        // COMPLAINT LOCATION
        // =====================================================

        val locationInput = addInput(
            container,
            "📍 অভিযোগের স্থান",
            "ঘটনাটি যেখানে ঘটেছে"
        )

        // =====================================================
        // COMPLAINT TYPE
        // =====================================================

        val typeLabel =
            createLabel("📂 অভিযোগের ধরন")

        container.addView(typeLabel)

        val typeSpinner = Spinner(this)

        val types = arrayOf(
            "অভিযোগের ধরন নির্বাচন করুন",
            "সামাজিক সমস্যা",
            "রাস্তা / যোগাযোগ",
            "বিদ্যুৎ / পানি / অন্যান্য সেবা",
            "পরিবেশ / ময়লা-আবর্জনা",
            "জনসাধারণের নিরাপত্তা",
            "সংগঠন সংক্রান্ত",
            "অন্যান্য"
        )

        val adapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_dropdown_item,
            types
        )

        typeSpinner.adapter = adapter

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
        // COMPLAINT DETAILS
        // =====================================================

        val detailsLabel =
            createLabel("📝 অভিযোগের বিস্তারিত বিবরণ")

        container.addView(detailsLabel)

        val detailsInput = EditText(this)

        detailsInput.hint =
            "ঘটনাটি কীভাবে ঘটেছে, কখন ঘটেছে এবং প্রয়োজনীয় অন্যান্য তথ্য লিখুন..."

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

        detailsInput.minLines = 7
        detailsInput.maxLines = 12

        detailsInput.background =
            roundedBackground(
                Color.WHITE,
                16
            )

        container.addView(
            detailsInput,
            LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                160.dp()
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
        // ANONYMOUS OPTION
        // =====================================================

        val anonymousCheck = CheckBox(this)

        anonymousCheck.text =
            "🔒 আমার পরিচয় গোপন রাখা হোক"

        anonymousCheck.textSize = 13f

        anonymousCheck.setTextColor(
            Color.rgb(55, 70, 80)
        )

        container.addView(
            anonymousCheck,
            LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply {
                setMargins(
                    0,
                    0,
                    0,
                    8.dp()
                )
            }
        )

        // =====================================================
        // PRIVACY INFORMATION
        // =====================================================

        val privacy = TextView(this)

        privacy.text =
            "🔐 পরিচয় গোপন রাখার অনুরোধ করলে আপনার পরিচয় সাধারণভাবে প্রকাশ করা হবে না। তবে প্রয়োজনীয় আইনগত/নিরাপত্তাজনিত পরিস্থিতিতে দায়িত্বপ্রাপ্ত কর্তৃপক্ষের কাছে তথ্য দিতে হতে পারে।"

        privacy.textSize = 11.5f

        privacy.setTextColor(
            Color.rgb(100, 110, 120)
        )

        privacy.setPadding(
            10.dp(),
            4.dp(),
            10.dp(),
            16.dp()
        )

        privacy.setLineSpacing(
            2f,
            1f
        )

        container.addView(privacy)

        // =====================================================
        // CONFIRMATION
        // =====================================================

        val confirmation =
            CheckBox(this)

        confirmation.text =
            "আমি নিশ্চিত করছি যে আমার দেওয়া তথ্য আমার জানা অনুযায়ী সঠিক।"

        confirmation.textSize = 12.5f

        confirmation.setTextColor(
            Color.rgb(65, 80, 90)
        )

        container.addView(
            confirmation,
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

        submit.text = "📝   অভিযোগ জমা দিন"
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
                    Color.rgb(0, 105, 92)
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

            val location =
                locationInput.text.toString().trim()

            val details =
                detailsInput.text.toString().trim()

            val selectedType =
                typeSpinner.selectedItemPosition

            // =================================================
            // VALIDATION
            // =================================================

            if (name.isEmpty()) {
                nameInput.error = "নাম লিখুন"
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
                    "আপনার ঠিকানা লিখুন"
                addressInput.requestFocus()
                return@setOnClickListener
            }

            if (location.isEmpty()) {
                locationInput.error =
                    "অভিযোগের স্থান লিখুন"
                locationInput.requestFocus()
                return@setOnClickListener
            }

            if (selectedType == 0) {
                Toast.makeText(
                    this,
                    "অভিযোগের ধরন নির্বাচন করুন",
                    Toast.LENGTH_SHORT
                ).show()
                return@setOnClickListener
            }

            if (details.isEmpty()) {
                detailsInput.error =
                    "অভিযোগের বিস্তারিত লিখুন"
                detailsInput.requestFocus()
                return@setOnClickListener
            }

            if (!confirmation.isChecked) {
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
            submit.text = "⏳   অভিযোগ জমা হচ্ছে..."

            val jsonData = JSONObject().apply {
                put("action", "submitSupportReport")
                put("category", "অভিযোগ")
                put("subCategory", types[selectedType])
                put("name", name)
                put("mobile", mobile)
                put("address", address)
                put("location", location)
                put("description", details)
                put("personInfo", "")
                put(
                    "anonymous",
                    if (anonymousCheck.isChecked) "হ্যাঁ" else "না"
                )
                put("attachment", "")
            }

            Thread {
                val result = sendSupportReport(jsonData)

                runOnUiThread {
                    submit.isEnabled = true
                    submit.alpha = 1f
                    submit.text = "📝   অভিযোগ জমা দিন"

                    if (result.success) {
                        val message =
                            if (result.reportId.isNotEmpty()) {
                                "অভিযোগ সফলভাবে জমা হয়েছে।\nরিপোর্ট ID: ${result.reportId}"
                            } else {
                                "অভিযোগ সফলভাবে জমা হয়েছে।"
                            }

                        SupportVisuals.showSuccess(
                            this,
                            "আপনার অভিযোগ আমাদের কাছে গুরুত্বপূর্ণ",
                            "আপনার অভিযোগটি সফলভাবে জমা হয়েছে। বিষয়টি গুরুত্বসহকারে পর্যালোচনা করা হবে।",
                            result.reportId,
                            "complaint"
                        )

                        nameInput.text.clear()
                        mobileInput.text.clear()
                        addressInput.text.clear()
                        locationInput.text.clear()
                        detailsInput.text.clear()
                        typeSpinner.setSelection(0)
                        anonymousCheck.isChecked = false
                        confirmation.isChecked = false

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
            "আমিরপুর প্রগতি যুব সংঘ\nসত্য তথ্য • দায়িত্বশীল অভিযোগ • সুন্দর সমাজ"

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
    // INPUT FIELD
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
                     * Google Sheet-এ অভিযোগ সংরক্ষণ করে ফেলেছে।
                     *
                     * তাই redirect পাওয়ার পর আবার request করা যাবে না।
                     * আবার request করলে একই অভিযোগ দ্বিতীয়বার জমা হতে পারে।
                     *
                     * তাই redirect-কে successful submission হিসেবে ধরা হচ্ছে।
                     */

                    return SubmitResult(
                        success = true,
                        reportId = "",
                        message = "আপনার অভিযোগ সফলভাবে জমা হয়েছে।"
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