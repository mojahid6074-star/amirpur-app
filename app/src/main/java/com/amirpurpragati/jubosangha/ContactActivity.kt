package com.amirpurpragati.jubosangha

import android.app.Activity
import android.content.Intent
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.net.Uri
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.view.animation.AccelerateDecelerateInterpolator
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast

class ContactActivity : Activity() {

    private val personalPhone = "01511976074"
    private val personalEmail = "info.mozahidhosen@gmail.com"
    private val clubEmail = "info.amirpurpragatijubosangha@gmail.com"

    private val personalFacebookUrl = "https://www.facebook.com/share/1HFiQ5WD9Y/"
    private val clubFacebookUrl = "https://www.facebook.com/share/1Kwb1gjcZn/"
    private val personalInstagramUrl = "https://www.instagram.com/mozahid.tutul/"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_contact)

        setupNavigation()
        setupImages()
        styleContactPanels()
        styleContactButtons()
        setupContactActions()
        startEntranceAnimations()
    }

    private fun setupNavigation() {
        findViewById<ImageButton>(R.id.contactBackButton).setOnClickListener { finish() }

        findViewById<ImageButton>(R.id.contactHomeButton).setOnClickListener {
            val homeIntent = Intent(this, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
            }
            startActivity(homeIntent)
            finish()
        }
    }

    private fun setupImages() {
        findViewById<ImageView>(R.id.contactPersonImage)
            .setImageResource(R.drawable.tutul001)

        val logoView = findViewById<ImageView>(R.id.contactLogo)
        val logoNames = listOf("logo", "club_logo", "ic_logo", "amirpur_logo")
        for (resourceName in logoNames) {
            val resourceId = resources.getIdentifier(resourceName, "drawable", packageName)
            if (resourceId != 0) {
                logoView.setImageResource(resourceId)
                break
            }
        }
    }

    private fun styleContactPanels() {
        styleCard(R.id.contactProfileCard, "#FFFFFF", "#73E6D0")
        styleCard(R.id.contactOfficialCard, "#FFF7EC", "#FFC98A")
        styleCard(R.id.contactLocationCard, "#F3F0FF", "#C9B8FF")

        val hero = findViewById<View>(R.id.contactOrganizationHero)
        hero.background = GradientDrawable(
            GradientDrawable.Orientation.TL_BR,
            intArrayOf(Color.parseColor("#075B46"), Color.parseColor("#087F8C"), Color.parseColor("#174EA6"))
        ).apply { cornerRadius = dp(26).toFloat() }

        findViewById<TextView>(R.id.contactPersonName).setTextColor(Color.parseColor("#164E63"))
        findViewById<TextView>(R.id.contactPersonRole).setTextColor(Color.parseColor("#087F5B"))
    }

    private fun styleCard(viewId: Int, fillHex: String, strokeHex: String) {
        val panel = findViewById<View>(viewId)
        panel.background = GradientDrawable().apply {
            setColor(Color.parseColor(fillHex))
            cornerRadius = dp(22).toFloat()
            setStroke(dp(1), Color.parseColor(strokeHex))
        }
        panel.elevation = dp(6).toFloat()
    }

    private fun styleContactButtons() {
        styleButton(R.id.contactPersonPhone, "#E1F5E9", "#087443", "#A8DDBB")
        styleButton(R.id.contactPersonWhatsapp, "#DDF8E7", "#128044", "#A7E4BC")
        styleButton(R.id.contactPersonEmail, "#E7F0FF", "#205FC4", "#B8D1FA")
        styleButton(R.id.contactPersonFacebook, "#E8F0FF", "#1769AA", "#BBD1F5")
        styleButton(R.id.contactPersonInstagram, "#FCE7F3", "#A12B75", "#F3B8D7")
        styleButton(R.id.clubFacebook, "#E8F0FF", "#1769AA", "#BBD1F5")
        styleButton(R.id.clubEmail, "#E2F6F0", "#087F5B", "#B4E5D4")
        styleButton(R.id.clubPhone, "#FFF0DD", "#A34D12", "#F2D0A5")
    }

    private fun styleButton(viewId: Int, backgroundHex: String, textHex: String, strokeHex: String) {
        val view = findViewById<TextView>(viewId)
        view.setTextColor(Color.parseColor(textHex))
        view.gravity = Gravity.CENTER_VERTICAL
        view.setPadding(dp(14), dp(13), dp(14), dp(13))
        view.background = GradientDrawable().apply {
            setColor(Color.parseColor(backgroundHex))
            cornerRadius = dp(15).toFloat()
            setStroke(dp(1), Color.parseColor(strokeHex))
        }
        view.isClickable = true
        view.isFocusable = true
        view.elevation = dp(2).toFloat()
    }

    private fun setupContactActions() {
        findViewById<TextView>(R.id.contactPersonPhone).setOnClickListener { dialNumber(personalPhone) }
        findViewById<TextView>(R.id.contactPersonWhatsapp).setOnClickListener { openWhatsApp(personalPhone) }
        findViewById<TextView>(R.id.contactPersonEmail).setOnClickListener {
            composeEmail(personalEmail, "আমিরপুর প্রগতি যুব সংঘ - যোগাযোগ")
        }
        findViewById<TextView>(R.id.contactPersonFacebook).apply {
            text = "f   Facebook প্রোফাইল খুলুন"
            setOnClickListener { openUrl(personalFacebookUrl) }
        }
        findViewById<TextView>(R.id.contactPersonInstagram).apply {
            text = "◎   Instagram প্রোফাইল খুলুন"
            setOnClickListener { openUrl(personalInstagramUrl) }
        }
        findViewById<TextView>(R.id.clubFacebook).setOnClickListener { openUrl(clubFacebookUrl) }
        findViewById<TextView>(R.id.clubEmail).setOnClickListener {
            composeEmail(clubEmail, "আমিরপুর প্রগতি যুব সংঘ")
        }
        findViewById<TextView>(R.id.clubPhone).setOnClickListener { dialNumber(personalPhone) }
    }

    private fun startEntranceAnimations() {
        val views = listOf(
            R.id.contactOrganizationHero,
            R.id.contactProfileCard,
            R.id.contactOfficialCard,
            R.id.contactLocationCard
        )
        views.forEachIndexed { index, id ->
            val view = findViewById<View>(id)
            view.alpha = 0f
            view.translationY = dp(22).toFloat()
            view.animate()
                .alpha(1f)
                .translationY(0f)
                .setStartDelay(index * 100L)
                .setDuration(520L)
                .setInterpolator(AccelerateDecelerateInterpolator())
                .start()
        }
        val logo = findViewById<ImageView>(R.id.contactLogo)
        logo.animate().rotationBy(360f).setDuration(900L)
            .setInterpolator(AccelerateDecelerateInterpolator()).start()
    }

    private fun dialNumber(number: String) {
        launchIntent(Intent(Intent.ACTION_DIAL, Uri.parse("tel:$number")), "ফোন ডায়ালার খোলা যাচ্ছে না")
    }

    private fun openWhatsApp(number: String) {
        val digits = number.filter { it.isDigit() }
        val internationalNumber = if (digits.startsWith("0")) "88$digits" else digits
        openUrl("https://wa.me/$internationalNumber")
    }

    private fun composeEmail(address: String, subject: String) {
        val emailIntent = Intent(Intent.ACTION_SENDTO).apply {
            data = Uri.parse("mailto:$address")
            putExtra(Intent.EXTRA_SUBJECT, subject)
        }
        launchIntent(emailIntent, "ইমেইল অ্যাপ খোলা যাচ্ছে না")
    }

    private fun openUrl(url: String) {
        launchIntent(Intent(Intent.ACTION_VIEW, Uri.parse(url)), "লিংক খোলা যাচ্ছে না")
    }

    private fun launchIntent(intent: Intent, errorMessage: String) {
        try {
            startActivity(intent)
        } catch (_: Exception) {
            Toast.makeText(this, errorMessage, Toast.LENGTH_SHORT).show()
        }
    }

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()
}
