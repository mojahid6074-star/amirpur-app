package com.amirpurpragati.jubosangha

import android.animation.ObjectAnimator
import android.animation.PropertyValuesHolder
import android.app.Activity
import android.content.Intent
import android.graphics.Outline
import android.os.Bundle
import android.view.View
import android.view.ViewOutlineProvider
import android.view.animation.AccelerateDecelerateInterpolator
import android.view.animation.CycleInterpolator
import android.widget.EditText
import android.widget.CheckBox
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import java.nio.charset.StandardCharsets
import java.util.concurrent.Executors

class CashierActivity : Activity() {

    private lateinit var usernameInput: EditText
    private lateinit var passwordInput: EditText
    private lateinit var loginButton: TextView
    private lateinit var forgotPassword: TextView
    private lateinit var rememberMeCheckBox: CheckBox
    private lateinit var loginCard: View

    private val executor = Executors.newSingleThreadExecutor()

    companion object {
        private const val API_URL = ApiConfig.BASE_URL
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContentView(R.layout.activity_cashier_login)

        // Remember Me: পূর্বের লগইন সেশন থাকলে সরাসরি ড্যাশবোর্ডে প্রবেশ
        val sessionPrefs = getSharedPreferences("cashier_session", MODE_PRIVATE)
        if (sessionPrefs.getBoolean("remembered_login", false)) {
            openDashboard(
                sessionPrefs.getString("cashier_name", "ক্যাশিয়ার") ?: "ক্যাশিয়ার",
                sessionPrefs.getString("cashier_role", "Cashier") ?: "Cashier",
                sessionPrefs.getString("cashier_username", "") ?: ""
            )
            finish()
            return
        }

        usernameInput = findViewById(R.id.usernameInput)
        passwordInput = findViewById(R.id.passwordInput)
        loginButton = findViewById(R.id.loginButton)
        forgotPassword = findViewById(R.id.forgotPassword)
        rememberMeCheckBox = findViewById(R.id.rememberMeCheckBox)
        loginCard = findViewById(R.id.loginCard)

        val cashierPhoto = findViewById<ImageView>(R.id.cashierPhoto)

        // সার্কুলার প্রোফাইল কাট
        cashierPhoto.clipToOutline = true
        cashierPhoto.outlineProvider = object : ViewOutlineProvider() {
            override fun getOutline(view: View, outline: Outline) {
                outline.setOval(0, 0, view.width, view.height)
            }
        }

        cashierPhoto.post {
            cashierPhoto.invalidateOutline()
        }

        // স্ক্রিন ওপেনিং স্কেল ও ফেড-ইন অ্যানিমেশন
        animateEntrance()

        // লগইন বাটন ক্লিক ও বাউন্স অ্যানিমেশন
        loginButton.setOnClickListener { view ->
            playBounceAnimation(view) {
                checkLogin()
            }
        }

        passwordInput.setOnEditorActionListener { _, _, _ ->
            playBounceAnimation(loginButton) {
                checkLogin()
            }
            true
        }

        forgotPassword.setOnClickListener { view ->
            playBounceAnimation(view) {
                Toast.makeText(
                    this,
                    "পাসওয়ার্ড পুনরুদ্ধারের জন্য অ্যাডমিনের সাথে যোগাযোগ করুন।",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }

    // বাটনের স্মুথ বাউন্স অ্যানিমেশন
    private fun playBounceAnimation(view: View, onAnimationEnd: () -> Unit) {
        val scaleX = PropertyValuesHolder.ofFloat(View.SCALE_X, 0.90f, 1.0f)
        val scaleY = PropertyValuesHolder.ofFloat(View.SCALE_Y, 0.90f, 1.0f)

        val animator = ObjectAnimator.ofPropertyValuesHolder(view, scaleX, scaleY).apply {
            duration = 180
            interpolator = AccelerateDecelerateInterpolator()
        }

        animator.start()
        view.postDelayed({
            onAnimationEnd()
        }, 180)
    }

    // ভুল পাসওয়ার্ডের জন্য কার্ড শেক (Shake) অ্যানিমেশন
    private fun playShakeAnimation(view: View) {
        val rotate = ObjectAnimator.ofFloat(view, "translationX", 0f, 25f, -25f, 20f, -20f, 10f, -10f, 0f)
        rotate.duration = 500
        rotate.interpolator = CycleInterpolator(1f)
        rotate.start()
    }

    // স্ক্রিন ওপেনিং স্লাইড অ্যানিমেশন
    private fun animateEntrance() {
        loginCard.alpha = 0f
        loginCard.translationY = 80f

        loginCard.animate()
            .alpha(1f)
            .translationY(0f)
            .setDuration(600)
            .setInterpolator(AccelerateDecelerateInterpolator())
            .start()
    }

    private fun checkLogin() {
        val username = usernameInput.text.toString().trim()
        val password = passwordInput.text.toString()

        if (username.isEmpty()) {
            usernameInput.error = "ইউজারনেম লিখুন"
            usernameInput.requestFocus()
            playShakeAnimation(usernameInput)
            return
        }

        if (password.isEmpty()) {
            passwordInput.error = "পাসওয়ার্ড লিখুন"
            passwordInput.requestFocus()
            playShakeAnimation(passwordInput)
            return
        }

        setLoginLoading(true)

        executor.execute {
            val result = try {
                loginRequest(username, password)
            } catch (e: Exception) {
                JSONObject().apply {
                    put("success", false)
                    put(
                        "message",
                        "❌ Server/API সংযোগে সমস্যা হয়েছে: ${e.message ?: "Unknown error"}"
                    )
                }
            }

            runOnUiThread {
                setLoginLoading(false)

                if (result.optBoolean("success", false)) {

                    val name = result.optString("name", "ক্যাশিয়ার")
                    val role = result.optString("role", "Cashier")

                    Toast.makeText(
                        this,
                        "✅ Login সফল হয়েছে।",
                        Toast.LENGTH_SHORT
                    ).show()

                    // Remember Me চালু থাকলে শুধু সেশন-তথ্য রাখি; পাসওয়ার্ড কখনো সেভ করি না
                    getSharedPreferences("cashier_session", MODE_PRIVATE).edit().apply {
                        if (rememberMeCheckBox.isChecked) {
                            putBoolean("remembered_login", true)
                            putString("cashier_name", name)
                            putString("cashier_role", role)
                            putString("cashier_username", username)
                        } else {
                            clear()
                        }
                        apply()
                    }

                    openDashboard(name, role, username)
                    finish()

                } else {

                    val message = result.optString(
                        "message",
                        "❌ Login ব্যর্থ হয়েছে।"
                    )

                    playShakeAnimation(loginCard)

                    Toast.makeText(
                        this,
                        message,
                        Toast.LENGTH_LONG
                    ).show()
                }
            }
        }
    }


    private fun openDashboard(name: String, role: String, username: String) {
        val intent = Intent(this, CashierDashboardActivity::class.java).apply {
            putExtra("cashierName", name)
            putExtra("cashierRole", role)
            putExtra("username", username)
        }
        startActivity(intent)
    }

    private fun setLoginLoading(loading: Boolean) {
        loginButton.isEnabled = !loading
        loginButton.alpha = if (loading) 0.65f else 1f
        loginButton.text = if (loading) {
            "যাচাই করা হচ্ছে..."
        } else {
            "লগইন"
        }
    }

    private fun loginRequest(
        username: String,
        password: String
    ): JSONObject {

        val encodedUsername = URLEncoder.encode(
            username,
            StandardCharsets.UTF_8.toString()
        )

        val encodedPassword = URLEncoder.encode(
            password,
            StandardCharsets.UTF_8.toString()
        )

        val requestUrl =
            "$API_URL?action=cashierLogin" +
                    "&username=$encodedUsername" +
                    "&password=$encodedPassword"

        val connection =
            URL(requestUrl)
                .openConnection() as HttpURLConnection

        try {
            connection.requestMethod = "GET"
            connection.doInput = true
            connection.useCaches = false
            connection.instanceFollowRedirects = true

            connection.connectTimeout = 20000
            connection.readTimeout = 30000

            connection.setRequestProperty(
                "Accept",
                "application/json"
            )

            connection.setRequestProperty(
                "User-Agent",
                "AmirpurPragatiJuboSangha-Android"
            )

            val responseCode = connection.responseCode

            val stream =
                if (responseCode in 200..299) {
                    connection.inputStream
                } else {
                    connection.errorStream
                }

            val responseText =
                stream?.use { input ->
                    BufferedReader(
                        InputStreamReader(
                            input,
                            StandardCharsets.UTF_8
                        )
                    ).use { reader ->
                        reader.readText()
                    }
                }.orEmpty()

            if (responseText.isBlank()) {
                return JSONObject().apply {
                    put("success", false)
                    put(
                        "message",
                        "❌ Server থেকে কোনো উত্তর পাওয়া যায়নি। HTTP $responseCode"
                    )
                }
            }

            return try {
                JSONObject(responseText.trim())
            } catch (e: Exception) {
                JSONObject().apply {
                    put("success", false)
                    put(
                        "message",
                        "❌ Server JSON পাঠায়নি। HTTP $responseCode"
                    )
                }
            }

        } finally {
            connection.disconnect()
        }
    }

    override fun onDestroy() {
        executor.shutdownNow()
        super.onDestroy()
    }
}