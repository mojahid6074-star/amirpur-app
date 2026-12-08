package com.amirpurpragati.jubosangha

import android.animation.ObjectAnimator
import android.animation.PropertyValuesHolder
import android.app.Activity
import android.app.AlertDialog
import android.graphics.*
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.view.WindowManager
import android.view.animation.AccelerateDecelerateInterpolator
import android.widget.*
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import java.util.Locale
import kotlin.concurrent.thread

class PaymentActivity : Activity() {

    companion object {
        private const val API_URL = ApiConfig.BASE_URL
        private const val THEME_COLOR = 0xFF004D40.toInt()
        private const val ACCENT_GREEN = 0xFF00796B.toInt()
        private const val RED_DUE_BG = 0xFFFFF1F2.toInt()
        private const val RED_DUE_TEXT = 0xFFD32F2F.toInt()
        private const val GREEN_PAID_BG = 0xFFF0FBF6.toInt()
        private const val GREEN_PAID_TEXT = 0xFF00796B.toInt()
    }

    data class PaymentMember(
        val name: String,
        val mobile: String,
        val due: Double
    )

    private val memberList = ArrayList<PaymentMember>()

    private lateinit var memberPaymentForm: LinearLayout
    private lateinit var supporterPaymentForm: LinearLayout
    private lateinit var memberSpinner: Spinner
    private lateinit var memberMobileText: TextView
    private lateinit var memberDueText: TextView
    private lateinit var memberPaymentMethodSpinner: Spinner
    private lateinit var memberAmountEditText: EditText
    private lateinit var memberTransactionIdEditText: EditText
    private lateinit var memberSenderNumberEditText: EditText

    private lateinit var supporterNameEditText: EditText
    private lateinit var supporterMobileEditText: EditText
    private lateinit var supportTypeSpinner: Spinner
    private lateinit var supporterAmountEditText: EditText
    private lateinit var supporterNoteEditText: EditText
    private lateinit var supporterTransactionIdEditText: EditText
    private lateinit var supporterSenderNumberEditText: EditText

    private lateinit var paymentStatusText: TextView
    private var successDialog: AlertDialog? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_payment)

        bindViews()
        setupPaymentTypes()
        setupButtons()
        setupMemberSelectionListener()
        playPageEntranceAnimation()
    }

    private fun bindViews() {
        memberPaymentForm = findViewById(R.id.memberPaymentForm)
        supporterPaymentForm = findViewById(R.id.supporterPaymentForm)
        memberSpinner = findViewById(R.id.memberSpinner)
        memberMobileText = findViewById(R.id.memberMobileText)
        memberDueText = findViewById(R.id.memberDueText)
        memberPaymentMethodSpinner = findViewById(R.id.memberPaymentMethodSpinner)
        memberAmountEditText = findViewById(R.id.memberAmountEditText)
        memberTransactionIdEditText = findViewById(R.id.memberTransactionIdEditText)
        memberSenderNumberEditText = findViewById(R.id.memberSenderNumberEditText)

        supporterNameEditText = findViewById(R.id.supporterNameEditText)
        supporterMobileEditText = findViewById(R.id.supporterMobileEditText)
        supportTypeSpinner = findViewById(R.id.supportTypeSpinner)
        supporterAmountEditText = findViewById(R.id.supporterAmountEditText)
        supporterNoteEditText = findViewById(R.id.supporterNoteEditText)
        supporterTransactionIdEditText = findViewById(R.id.supporterTransactionIdEditText)
        supporterSenderNumberEditText = findViewById(R.id.supporterSenderNumberEditText)
        paymentStatusText = findViewById(R.id.paymentStatusText)

        applyColorfulFormStyling()
    }

    private fun applyColorfulFormStyling() {
        val inputBg = rounded(0xFFF0FDF4.toInt(), 12, 0xFF86EFAC.toInt())

        listOf(
            memberAmountEditText, memberTransactionIdEditText, memberSenderNumberEditText,
            supporterNameEditText, supporterMobileEditText, supporterAmountEditText,
            supporterNoteEditText, supporterTransactionIdEditText, supporterSenderNumberEditText
        ).forEach { editText ->
            editText.background = inputBg
            editText.setPadding(dp(14), dp(12), dp(14), dp(12))
            editText.setTextColor(0xFF064E3B.toInt())
            editText.textSize = 14f
        }

        // সদস্য নির্বাচন ড্রপডাউনে কালারফুল ব্যাকগ্রাউন্ড
        memberSpinner.background = rounded(0xFFE6F4F1.toInt(), 12, 0xFF00796B.toInt())
        memberPaymentMethodSpinner.background = rounded(0xFFE6F4F1.toInt(), 12, 0xFF00796B.toInt())
        supportTypeSpinner.background = rounded(0xFFE6F4F1.toInt(), 12, 0xFF00796B.toInt())
    }

    private fun playPageEntranceAnimation() {
        memberPaymentForm.alpha = 0f
        memberPaymentForm.translationY = 40f
        memberPaymentForm.animate()
            .alpha(1f)
            .translationY(0f)
            .setDuration(450)
            .setInterpolator(AccelerateDecelerateInterpolator())
            .start()
    }

    private fun playBounceAnimation(view: View, onEnd: () -> Unit) {
        val scaleX = PropertyValuesHolder.ofFloat(View.SCALE_X, 0.92f, 1f)
        val scaleY = PropertyValuesHolder.ofFloat(View.SCALE_Y, 0.92f, 1f)
        ObjectAnimator.ofPropertyValuesHolder(view, scaleX, scaleY).apply {
            duration = 150
            interpolator = AccelerateDecelerateInterpolator()
            start()
        }
        view.postDelayed({ onEnd() }, 150)
    }

    private fun setupButtons() {
        findViewById<ImageButton>(R.id.paymentBackButton).setOnClickListener { finish() }

        findViewById<Button>(R.id.memberPaymentButton).setOnClickListener { view ->
            playBounceAnimation(view) {
                supporterPaymentForm.visibility = View.GONE
                memberPaymentForm.visibility = View.VISIBLE
                paymentStatusText.text = ""
                loadPaymentMembers()
            }
        }

        findViewById<Button>(R.id.supporterPaymentButton).setOnClickListener { view ->
            playBounceAnimation(view) {
                memberPaymentForm.visibility = View.GONE
                supporterPaymentForm.visibility = View.VISIBLE
                paymentStatusText.text = ""
            }
        }

        findViewById<Button>(R.id.memberSubmitButton).setOnClickListener { view ->
            playBounceAnimation(view) { submitMemberPayment() }
        }

        findViewById<Button>(R.id.supporterSubmitButton).setOnClickListener { view ->
            playBounceAnimation(view) { submitSupporterPayment() }
        }
    }

    private fun setupPaymentTypes() {
        val memberTypes = listOf("মাসিক চাঁদা", "বকেয়া চাঁদা", "অতিরিক্ত অনুদান")
        memberPaymentMethodSpinner.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, memberTypes).apply {
            setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        }

        val supportTypes = listOf("সাধারণ অনুদান", "Sponsor", "ক্লাবের ফান্ড", "মানবিক সহায়তা", "অন্যান্য")
        supportTypeSpinner.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, supportTypes).apply {
            setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        }
    }

    private fun loadPaymentMembers() {
        paymentStatusText.text = "⏳ Google Sheet থেকে সদস্যদের তথ্য লোড হচ্ছে..."
        memberSpinner.isEnabled = false

        thread {
            try {
                val url = URL(API_URL + "?action=getPaymentMemberList")
                val connection = url.openConnection() as HttpURLConnection
                connection.requestMethod = "GET"
                connection.connectTimeout = 20000
                connection.readTimeout = 20000

                if (connection.responseCode != HttpURLConnection.HTTP_OK) {
                    throw Exception("Server response: ${connection.responseCode}")
                }

                val response = connection.inputStream.bufferedReader().use { it.readText() }
                connection.disconnect()

                val json = JSONObject(response)
                if (!json.optBoolean("success", false)) {
                    throw Exception(json.optString("message", "Member List পাওয়া যায়নি।"))
                }

                val data = json.optJSONArray("data") ?: JSONArray()
                val loadedMembers = ArrayList<PaymentMember>()

                for (i in 0 until data.length()) {
                    val item = data.optJSONObject(i) ?: continue
                    val name = item.optString("name", "").trim()
                    val mobile = item.optString("mobile", "").trim()
                    val due = item.optDouble("due", 0.0)
                    if (name.isNotEmpty()) {
                        loadedMembers.add(PaymentMember(name, mobile, due))
                    }
                }

                runOnUiThread {
                    memberList.clear()
                    memberList.addAll(loadedMembers)

                    if (memberList.isEmpty()) {
                        memberSpinner.isEnabled = false
                        paymentStatusText.text = "⚠️ কোনো সদস্যের তথ্য পাওয়া যায়নি।"
                        return@runOnUiThread
                    }

                    val names = memberList.map { it.name }
                    memberSpinner.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, names).apply {
                        setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
                    }
                    memberSpinner.isEnabled = true
                    memberSpinner.setSelection(0)
                    showSelectedMember(0)
                    paymentStatusText.text = "✅ ${memberList.size} জন সদস্যের তথ্য পাওয়া গেছে।"
                }
            } catch (e: Exception) {
                runOnUiThread {
                    memberSpinner.isEnabled = false
                    paymentStatusText.text = "❌ সদস্যদের তথ্য লোড করা যায়নি।"
                    Toast.makeText(this, e.message ?: "Error", Toast.LENGTH_LONG).show()
                }
            }
        }
    }

    private fun setupMemberSelectionListener() {
        memberSpinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                showSelectedMember(position)
            }
            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }
    }

    // 🌟 বকেয়া থাকলে লাল মার্ক (Red Highlight) ও না থাকলে সবুজ স্টাইল
    private fun showSelectedMember(position: Int) {
        if (position < 0 || position >= memberList.size) return
        val member = memberList[position]
        memberMobileText.text = "📱 মোবাইল: ${member.mobile}"

        if (member.due > 0) {
            memberDueText.text = "🚨 বর্তমান বকেয়া: ${formatMoney(member.due)}"
            memberDueText.setTextColor(RED_DUE_TEXT)
            memberDueText.background = rounded(RED_DUE_BG, 12, 0xFFF8C8CD.toInt())
            memberDueText.setPadding(dp(12), dp(10), dp(12), dp(10))
            memberAmountEditText.setText(formatAmountForEditText(member.due))
        } else {
            memberDueText.text = "💰 বকেয়া নেই: ৳ ০"
            memberDueText.setTextColor(GREEN_PAID_TEXT)
            memberDueText.background = rounded(GREEN_PAID_BG, 12, 0xFFBDEBD7.toInt())
            memberDueText.setPadding(dp(12), dp(10), dp(12), dp(10))
            memberAmountEditText.setText("")
        }
    }

    private fun submitMemberPayment() {
        if (memberList.isEmpty()) {
            Toast.makeText(this, "আগে একজন সদস্য নির্বাচন করুন।", Toast.LENGTH_SHORT).show()
            return
        }
        val position = memberSpinner.selectedItemPosition
        if (position < 0 || position >= memberList.size) return
        val member = memberList[position]

        val paymentType = memberPaymentMethodSpinner.selectedItem?.toString()?.trim().orEmpty()
        val amount = memberAmountEditText.text.toString().trim().toDoubleOrNull() ?: 0.0
        val transactionId = memberTransactionIdEditText.text.toString().trim()
        val senderNumber = memberSenderNumberEditText.text.toString().trim()

        if (amount <= 0) { Toast.makeText(this, "সঠিক পেমেন্টের পরিমাণ দিন।", Toast.LENGTH_SHORT).show(); return }
        if (transactionId.isEmpty()) { Toast.makeText(this, "bKash Transaction ID দিন।", Toast.LENGTH_SHORT).show(); return }
        if (senderNumber.isEmpty()) { Toast.makeText(this, "যে নম্বর থেকে টাকা পাঠিয়েছেন সেটি দিন।", Toast.LENGTH_SHORT).show(); return }

        submitPaymentToServer("member", member.name, "", member.mobile, paymentType, amount, transactionId, senderNumber, "", true)
    }

    private fun submitSupporterPayment() {
        val name = supporterNameEditText.text.toString().trim()
        val mobile = supporterMobileEditText.text.toString().trim()
        val paymentType = supportTypeSpinner.selectedItem?.toString()?.trim().orEmpty()
        val amount = supporterAmountEditText.text.toString().trim().toDoubleOrNull() ?: 0.0
        val note = supporterNoteEditText.text.toString().trim()
        val transactionId = supporterTransactionIdEditText.text.toString().trim()
        val senderNumber = supporterSenderNumberEditText.text.toString().trim()

        if (name.isEmpty()) { Toast.makeText(this, "আপনার নাম লিখুন।", Toast.LENGTH_SHORT).show(); return }
        if (mobile.isEmpty()) { Toast.makeText(this, "মোবাইল নম্বর লিখুন।", Toast.LENGTH_SHORT).show(); return }
        if (amount <= 0) { Toast.makeText(this, "সঠিক পেমেন্টের পরিমাণ দিন।", Toast.LENGTH_SHORT).show(); return }
        if (transactionId.isEmpty()) { Toast.makeText(this, "bKash Transaction ID দিন।", Toast.LENGTH_SHORT).show(); return }
        if (senderNumber.isEmpty()) { Toast.makeText(this, "যে নম্বর থেকে টাকা পাঠিয়েছেন সেটি দিন।", Toast.LENGTH_SHORT).show(); return }

        submitPaymentToServer("non-member", "", name, mobile, paymentType, amount, transactionId, senderNumber, note, false)
    }

    private fun submitPaymentToServer(
        payerType: String, memberName: String, supporterName: String,
        mobile: String, paymentType: String, amount: Double,
        transactionId: String, senderNumber: String, note: String, isMemberForm: Boolean
    ) {
        val memberButton = findViewById<Button>(R.id.memberSubmitButton)
        val supporterButton = findViewById<Button>(R.id.supporterSubmitButton)

        memberButton.isEnabled = false
        supporterButton.isEnabled = false
        paymentStatusText.text = "⏳ আপনার পেমেন্ট জমা হচ্ছে..."

        thread {
            try {
                val params = StringBuilder().apply {
                    append("?action=submitPayment")
                    append("&payerType=" + encode(payerType))
                    append("&memberName=" + encode(memberName))
                    append("&supporterName=" + encode(supporterName))
                    append("&mobile=" + encode(mobile))
                    append("&paymentType=" + encode(paymentType))
                    append("&amount=" + encode(amount.toString()))
                    append("&transactionId=" + encode(transactionId))
                    append("&senderNumber=" + encode(senderNumber))
                    append("&note=" + encode(note))
                }

                val url = URL(API_URL + params.toString())
                val connection = url.openConnection() as HttpURLConnection
                connection.requestMethod = "GET"
                connection.connectTimeout = 30000
                connection.readTimeout = 30000

                if (connection.responseCode !in 200..399) {
                    throw Exception("Server response: ${connection.responseCode}")
                }

                val response = connection.inputStream.bufferedReader().use { it.readText() }
                connection.disconnect()

                val json = JSONObject(response)
                if (!json.optBoolean("success", false)) {
                    throw Exception(json.optString("message", "পেমেন্ট জমা দেওয়া যায়নি।"))
                }

                val data = json.optJSONObject("data")
                val paymentId = data?.optString("paymentId", "").orEmpty()
                val status = data?.optString("status", "⏳ যাচাইাধীন") ?: "⏳ যাচাইাধীন"

                runOnUiThread {
                    memberButton.isEnabled = true
                    supporterButton.isEnabled = true
                    paymentStatusText.text = "✅ পেমেন্ট সফলভাবে জমা হয়েছে।"

                    clearFormInputs(isMemberForm)
                    showPaymentSuccessDialog(paymentId, status)
                }
            } catch (e: Exception) {
                runOnUiThread {
                    memberButton.isEnabled = true
                    supporterButton.isEnabled = true
                    paymentStatusText.text = "❌ পেমেন্ট জমা দেওয়া যায়নি।"
                    Toast.makeText(this, e.message ?: "Error", Toast.LENGTH_LONG).show()
                }
            }
        }
    }

    private fun clearFormInputs(isMemberForm: Boolean) {
        if (isMemberForm) {
            memberTransactionIdEditText.setText("")
            memberSenderNumberEditText.setText("")
            memberAmountEditText.setText("")
        } else {
            supporterNameEditText.setText("")
            supporterMobileEditText.setText("")
            supporterAmountEditText.setText("")
            supporterNoteEditText.setText("")
            supporterTransactionIdEditText.setText("")
            supporterSenderNumberEditText.setText("")
        }
    }

    private fun showPaymentSuccessDialog(paymentId: String, status: String) {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(36, 32, 36, 32)
            background = GradientDrawable().apply {
                setColor(Color.WHITE)
                cornerRadius = 40f
            }
        }

        val iconBox = TextView(this).apply {
            text = "✓"
            textSize = 36f
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
            background = GradientDrawable().apply {
                setColor(ACCENT_GREEN)
                shape = GradientDrawable.OVAL
            }
        }
        root.addView(iconBox, LinearLayout.LayoutParams(dp(64), dp(64)).apply { gravity = Gravity.CENTER; bottomMargin = 12 })

        val title = TextView(this).apply {
            text = "পেমেন্ট সফলভাবে জমা হয়েছে!"
            textSize = 20f
            setTypeface(null, Typeface.BOLD)
            setTextColor(THEME_COLOR)
            gravity = Gravity.CENTER
        }
        root.addView(title)

        val message = TextView(this).apply {
            text = "আপনার পেমেন্ট তথ্য সফলভাবে গ্রহণ করা হয়েছে।\n\n" +
                    "এটি বর্তমানে ক্যাশিয়ারের তত্ত্বাবধানে রয়েছে। ক্যাশিয়ার খুব শীঘ্রই তথ্যগুলো যাচাই-বাছাই করে অনুমোদন করবেন।"
            textSize = 13.5f
            setTextColor(0xFF4B5563.toInt())
            gravity = Gravity.CENTER
            setPadding(0, 12, 0, 14)
        }
        root.addView(message)

        val idCard = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(14, 12, 14, 12)
            background = GradientDrawable().apply {
                setColor(0xFFF0FDF4.toInt())
                cornerRadius = 20f
                setStroke(dp(1), 0xFFBBF7D0.toInt())
            }
        }

        val idLabel = TextView(this).apply {
            text = "TRANSACTION PAYMENT ID"
            textSize = 11f
            setTextColor(0xFF047857.toInt())
            setTypeface(null, Typeface.BOLD)
        }
        idCard.addView(idLabel)

        val idValue = TextView(this).apply {
            text = paymentId
            textSize = 16f
            setTypeface(null, Typeface.BOLD)
            setTextColor(THEME_COLOR)
        }
        idCard.addView(idValue)

        root.addView(idCard, LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = 10 })

        val statusText = TextView(this).apply {
            text = "⏳ স্ট্যাটাস: $status"
            textSize = 13f
            setTypeface(null, Typeface.BOLD)
            setTextColor(0xFFD97706.toInt())
            gravity = Gravity.CENTER
            setPadding(0, 4, 0, 8)
        }
        root.addView(statusText)

        val button = Button(this).apply {
            text = "ঠিক আছে, বুঝতে পেরেছি"
            textSize = 14f
            setTextColor(Color.WHITE)
            setTypeface(null, Typeface.BOLD)
            background = GradientDrawable().apply {
                setColor(THEME_COLOR)
                cornerRadius = 24f
            }
            setOnClickListener { successDialog?.dismiss() }
        }
        root.addView(button, LinearLayout.LayoutParams(-1, dp(52)).apply { topMargin = 10 })

        successDialog = AlertDialog.Builder(this).setView(root).create()
        successDialog?.window?.setBackgroundDrawableResource(android.R.color.transparent)
        successDialog?.show()
        successDialog?.window?.setLayout((resources.displayMetrics.widthPixels * 0.90).toInt(), WindowManager.LayoutParams.WRAP_CONTENT)
    }

    private fun rounded(color: Int, radius: Int, stroke: Int? = null): GradientDrawable =
        GradientDrawable().apply {
            setColor(color)
            cornerRadius = (radius * resources.displayMetrics.density)
            stroke?.let { setStroke((1.5 * resources.displayMetrics.density).toInt(), it) }
        }

    private fun dp(v: Int): Int = (v * resources.displayMetrics.density).toInt()
    private fun formatMoney(v: Double): String = "৳ " + String.format(Locale.US, "%,.0f", v)
    private fun formatAmountForEditText(v: Double): String = String.format(Locale.US, "%.0f", v)
    private fun encode(s: String): String = URLEncoder.encode(s, "UTF-8")
}