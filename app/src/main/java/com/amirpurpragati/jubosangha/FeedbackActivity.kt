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

class FeedbackActivity : Activity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        showFeedbackForm()
    }

    private fun showFeedbackForm() {

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.rgb(243, 247, 251))
        }

        // ================= HEADER =================

        val header = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(20.dp(), 20.dp(), 20.dp(), 20.dp())

            background = GradientDrawable(
                GradientDrawable.Orientation.TL_BR,
                intArrayOf(
                    Color.rgb(20, 95, 70),
                    Color.rgb(35, 135, 95)
                )
            )
        }

        val title = TextView(this).apply {
            text = "💡  পরামর্শ / মতামত"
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
            setPadding(0, 6.dp(), 0, 0)
        }

        header.addView(title)
        header.addView(subtitle)

        root.addView(
            header,
            LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
        )

        // ================= SCROLL =================

        val scrollView = ScrollView(this)

        val content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(16.dp(), 18.dp(), 16.dp(), 25.dp())
        }

        // ================= INTRO CARD =================

        val introCard = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(18.dp(), 18.dp(), 18.dp(), 18.dp())
            background = roundedBackground(
                Color.WHITE,
                18.dp()
            )
        }

        val introTitle = TextView(this).apply {
            text = "🌱 আপনার মতামত আমাদের জন্য গুরুত্বপূর্ণ"
            textSize = 18f
            setTextColor(Color.rgb(20, 95, 70))
            typeface = Typeface.DEFAULT_BOLD
        }

        introCard.addView(introTitle)

        val introText = TextView(this).apply {
            text = "সংগঠনের কার্যক্রম আরও সুন্দর ও কার্যকর করতে আপনার মূল্যবান পরামর্শ, মতামত বা গঠনমূলক সমালোচনা আমাদের জানান।"
            textSize = 14f
            setTextColor(Color.DKGRAY)
            setLineSpacing(4f, 1f)
            setPadding(0, 10.dp(), 0, 0)
        }

        introCard.addView(introText)

        content.addView(
            introCard,
            LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
        )

        // ================= ANONYMOUS =================

        val anonymousCheck = CheckBox(this).apply {
            text = "🔒 আমার পরিচয় গোপন রাখা হোক"
            textSize = 16f
            setTextColor(Color.rgb(45, 45, 45))
            typeface = Typeface.DEFAULT_BOLD
        }

        content.addView(
            anonymousCheck,
            LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply {
                topMargin = 15.dp()
            }
        )

        // ================= NAME =================

        val nameInput = createInput(
            "👤 আপনার নাম",
            "নাম লিখুন"
        )

        content.addView(
            nameInput,
            fieldParams()
        )

        // ================= MOBILE =================

        val mobileInput = createInput(
            "📱 মোবাইল নম্বর",
            "মোবাইল নম্বর লিখুন"
        )

        mobileInput.inputType = InputType.TYPE_CLASS_PHONE

        content.addView(
            mobileInput,
            fieldParams()
        )

        // ================= TYPE =================

        val typeLabel = TextView(this).apply {
            text = "💡 পরামর্শের ধরন"
            textSize = 15f
            setTextColor(Color.rgb(50, 50, 50))
            typeface = Typeface.DEFAULT_BOLD
        }

        content.addView(
            typeLabel,
            LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply {
                topMargin = 14.dp()
                bottomMargin = 6.dp()
            }
        )

        val typeSpinner = Spinner(this)

        val types = arrayOf(
            "সংগঠনের কার্যক্রম",
            "সামাজিক উন্নয়ন",
            "শিক্ষা সংক্রান্ত",
            "স্বাস্থ্য ও চিকিৎসা",
            "যুব সমাজ / খেলাধুলা",
            "এলাকার উন্নয়ন",
            "সদস্য সেবা",
            "অন্যান্য"
        )

        val adapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_item,
            types
        )

        adapter.setDropDownViewResource(
            android.R.layout.simple_spinner_dropdown_item
        )

        typeSpinner.adapter = adapter

        typeSpinner.background = roundedBackground(
            Color.WHITE,
            14.dp()
        )

        content.addView(
            typeSpinner,
            LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                55.dp()
            )
        )

        // ================= MESSAGE =================

        val messageInput = createInput(
            "📝 আপনার পরামর্শ / মতামত",
            "বিস্তারিত লিখুন"
        )

        messageInput.minLines = 7
        messageInput.gravity = Gravity.TOP

        messageInput.inputType =
            InputType.TYPE_CLASS_TEXT or
                    InputType.TYPE_TEXT_FLAG_MULTI_LINE

        content.addView(
            messageInput,
            fieldParams()
        )

        // ================= CONFIRM =================

        val confirmCheck = CheckBox(this).apply {
            text = "☑️ আমি দায়িত্বশীল ও গঠনমূলক মতামত প্রদান করছি।"
            textSize = 14f
            setTextColor(Color.rgb(55, 55, 55))
        }

        content.addView(
            confirmCheck,
            LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply {
                topMargin = 12.dp()
            }
        )

        // ================= SUBMIT =================

        val submitButton = Button(this).apply {

            text = "📤  পরামর্শ / মতামত জমা দিন"
            textSize = 16f
            setTextColor(Color.WHITE)
            typeface = Typeface.DEFAULT_BOLD

            background = roundedBackground(
                Color.rgb(20, 110, 75),
                14.dp()
            )

            setOnClickListener {

                val name = nameInput.text.toString().trim()
                val mobile = mobileInput.text.toString().trim()
                val message = messageInput.text.toString().trim()
                val selectedType = typeSpinner.selectedItem.toString()

                if (name.isEmpty() && !anonymousCheck.isChecked) {
                    nameInput.error = "নাম লিখুন অথবা পরিচয় গোপন রাখার অপশন নির্বাচন করুন"
                    nameInput.requestFocus()
                    return@setOnClickListener
                }

                if (mobile.isEmpty() && !anonymousCheck.isChecked) {
                    mobileInput.error = "মোবাইল নম্বর লিখুন"
                    mobileInput.requestFocus()
                    return@setOnClickListener
                }

                if (message.isEmpty()) {
                    messageInput.error = "আপনার পরামর্শ / মতামত লিখুন"
                    messageInput.requestFocus()
                    return@setOnClickListener
                }

                if (!confirmCheck.isChecked) {
                    Toast.makeText(
                        this@FeedbackActivity,
                        "অনুগ্রহ করে নিশ্চিত করুন",
                        Toast.LENGTH_SHORT
                    ).show()
                    return@setOnClickListener
                }

                // ================= ONLINE SUBMIT =================
                isEnabled = false
                alpha = 0.6f
                text = "⏳   পরামর্শ জমা হচ্ছে..."

                val jsonData = JSONObject().apply {
                    put("action", "submitSupportReport")
                    put("category", "পরামর্শ / মতামত")
                    put("subCategory", selectedType)
                    put("name", name)
                    put("mobile", mobile)
                    put("address", "")
                    put("location", "")
                    put("description", message)
                    put("personInfo", "")
                    put("anonymous", if (anonymousCheck.isChecked) "হ্যাঁ" else "না")
                    put("attachment", "")
                }

                Thread {
                    val result = sendSupportReport(jsonData)

                    runOnUiThread {
                        isEnabled = true
                        alpha = 1f
                        text = "📤  পরামর্শ / মতামত জমা দিন"

                        if (result.success) {
                            val successMessage = if (result.reportId.isNotEmpty()) {
                                "আপনার পরামর্শ সফলভাবে জমা হয়েছে।\nরিপোর্ট ID: ${result.reportId}"
                            } else {
                                "আপনার পরামর্শ সফলভাবে জমা হয়েছে।"
                            }

                            SupportVisuals.showSuccess(
                                this@FeedbackActivity,
                                "আপনার মতামতের জন্য ধন্যবাদ",
                                "আপনার মূল্যবান মতামতের জন্য ধন্যবাদ। সংগঠনের উন্নয়নে আপনার অংশগ্রহণ আমাদের অনুপ্রেরণা।",
                                result.reportId,
                                "feedback"
                            )

                            nameInput.text.clear()
                            mobileInput.text.clear()
                            messageInput.text.clear()
                            anonymousCheck.isChecked = false
                            confirmCheck.isChecked = false
                            typeSpinner.setSelection(0)

                        } else {
                            Toast.makeText(
                                this@FeedbackActivity,
                                "❌ ${result.message}",
                                Toast.LENGTH_LONG
                            ).show()
                        }
                    }
                }.start()
            }
        }

        content.addView(
            submitButton,
            LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                56.dp()
            ).apply {
                topMargin = 18.dp()
            }
        )

        // ================= FOOTER =================

        val footer = TextView(this).apply {
            text = "🤝 আপনার মতামত সংগঠনের উন্নয়নে গুরুত্বপূর্ণ ভূমিকা রাখবে।"
            textSize = 13f
            setTextColor(Color.GRAY)
            gravity = Gravity.CENTER
            setPadding(
                8.dp(),
                18.dp(),
                8.dp(),
                0
            )
        }

        content.addView(footer)

        scrollView.addView(content)

        root.addView(
            scrollView,
            LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                0,
                1f
            )
        )

        setContentView(root)
        SupportVisuals.animatePage(root, "feedback")
    }

    // ================= INPUT =================

    private fun createInput(
        label: String,
        hint: String
    ): EditText {

        return EditText(this).apply {

            this.hint = "$label\n$hint"

            textSize = 15f

            setTextColor(
                Color.rgb(35, 35, 35)
            )

            setHintTextColor(
                Color.GRAY
            )

            setPadding(
                16.dp(),
                12.dp(),
                16.dp(),
                12.dp()
            )

            background = roundedBackground(
                Color.WHITE,
                14.dp()
            )
        }
    }

    // ================= FIELD PARAMS =================

    private fun fieldParams(): LinearLayout.LayoutParams {

        return LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        ).apply {

            topMargin = 12.dp()
        }
    }

    // ================= BACKGROUND =================

    private fun roundedBackground(
        color: Int,
        radius: Int
    ): GradientDrawable {

        return GradientDrawable().apply {

            setColor(color)

            cornerRadius = radius.toFloat()
        }
    }

    // ================= SUPPORT REPORT API =================

    companion object {
        private const val SUPPORT_API_URL =
            "https://script.google.com/macros/s/AKfycbzwyIO1TzpCzqvh18KGUo_d-r9du_WI45SFW2G6J3--reYvCaHaWvoxOtLZv0bJ_3Xzlw/exec"
    }

    private data class SubmitResult(
        val success: Boolean,
        val reportId: String,
        val message: String
    )

    private fun sendSupportReport(jsonData: JSONObject): SubmitResult {
        var currentUrl = SUPPORT_API_URL
        var redirectCount = 0

        try {
            while (redirectCount < 5) {
                val url = URL(currentUrl)
                val connection = url.openConnection() as HttpURLConnection

                val requestMethod = if (redirectCount == 0) "POST" else "GET"
                connection.requestMethod = requestMethod

                connection.setRequestProperty("Content-Type", "application/json; charset=UTF-8")
                connection.setRequestProperty("Accept", "application/json")

                connection.doOutput = true
                connection.doInput = true
                connection.useCaches = false
                connection.instanceFollowRedirects = false

                connection.connectTimeout = 30000
                connection.readTimeout = 30000

                val body = jsonData.toString().toByteArray(Charsets.UTF_8)

                connection.outputStream.use { output ->
                    output.write(body)
                    output.flush()
                }

                val responseCode = connection.responseCode

                if (
                    responseCode == HttpURLConnection.HTTP_MOVED_PERM ||
                    responseCode == HttpURLConnection.HTTP_MOVED_TEMP ||
                    responseCode == HttpURLConnection.HTTP_SEE_OTHER ||
                    responseCode == 307 ||
                    responseCode == 308
                ) {
                    connection.disconnect()
                    return SubmitResult(
                        success = true,
                        reportId = "",
                        message = "আপনার পরামর্শ সফলভাবে জমা হয়েছে।"
                    )
                }

                val inputStream = if (responseCode in 200..299) {
                    connection.inputStream
                } else {
                    connection.errorStream
                }

                val responseText = inputStream?.bufferedReader()?.use { it.readText() } ?: ""
                connection.disconnect()

                if (responseText.isNotBlank()) {
                    try {
                        val response = JSONObject(responseText)
                        val success = response.optBoolean("success", false)
                        val reportId = response.optString("reportId", "")
                        val message = response.optString("message", "সার্ভার থেকে সঠিক উত্তর পাওয়া যায়নি।")

                        return SubmitResult(
                            success = success,
                            reportId = reportId,
                            message = message
                        )
                    } catch (e: Exception) {
                        android.util.Log.e("FEEDBACK_API", "JSON_PARSE_ERROR", e)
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
            android.util.Log.e("FEEDBACK_API", "SUBMIT_ERROR", e)
            return SubmitResult(
                success = false,
                reportId = "",
                message = e.message ?: "ইন্টারনেট বা সার্ভারের সাথে সংযোগ করা যায়নি।"
            )
        }
    }

    // ================= DP =================

    private fun Int.dp(): Int {

        return (
                this *
                        resources.displayMetrics.density
                ).toInt()
    }
}