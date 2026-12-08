package com.amirpurpragati.jubosangha

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.view.animation.AccelerateDecelerateInterpolator
import android.view.animation.OvershootInterpolator
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.Toast
import android.animation.ObjectAnimator
import android.animation.PropertyValuesHolder

/** Support hub redesign. Existing destination Activities and their navigation are preserved. */
class SupportActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_support)

        findViewById<View>(R.id.supportBack).setOnClickListener { finish() }
        findViewById<View>(R.id.supportHome).setOnClickListener {
            val intent = Intent(this, MainActivity::class.java)
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
            startActivity(intent)
            finish()
        }

        bindCard(R.id.supportEmergency, R.id.supportEmergencyIcon, "emergency") {
            startActivity(Intent(this, AssistanceActivity::class.java))
        }
        bindCard(R.id.supportFinance, R.id.supportFinanceIcon, "float") {
            startActivity(Intent(this, FinancialAssistanceActivity::class.java))
        }
        bindCard(R.id.supportComplaint, R.id.supportComplaintIcon, "shake") {
            startActivity(Intent(this, ComplaintActivity::class.java))
        }
        bindCard(R.id.supportDrug, R.id.supportDrugIcon, "rotate") {
            startActivity(Intent(this, DrugReportActivity::class.java))
        }
        bindCard(R.id.supportFeedback, R.id.supportFeedbackIcon, "pulse") {
            startActivity(Intent(this, FeedbackActivity::class.java))
        }
        bindCard(R.id.supportReports, R.id.supportReportsIcon, "slide") {
            startActivity(Intent(this, MyReportsActivity::class.java))
        }
    }

    private fun bindCard(cardId: Int, iconId: Int, animation: String, action: () -> Unit) {
        val card = findViewById<LinearLayout>(cardId)
        val icon = findViewById<ImageView>(iconId)
        startIconAnimation(icon, animation)
        card.setOnClickListener {
            card.animate().cancel()
            card.animate().scaleX(0.96f).scaleY(0.96f).setDuration(90)
                .withEndAction {
                    card.animate().scaleX(1f).scaleY(1f).setDuration(160)
                        .setInterpolator(OvershootInterpolator()).start()
                    try { action() } catch (_: Exception) {
                        Toast.makeText(this, "পেজটি খোলা যাচ্ছে না", Toast.LENGTH_SHORT).show()
                    }
                }.start()
        }
    }

    private fun startIconAnimation(view: View, type: String) {
        val animator = when (type) {
            "emergency" -> ObjectAnimator.ofPropertyValuesHolder(
                view,
                PropertyValuesHolder.ofFloat(View.SCALE_X, 1f, 1.07f, 1f),
                PropertyValuesHolder.ofFloat(View.SCALE_Y, 1f, 1.07f, 1f)
            ).apply { duration = 1050 }
            "float" -> ObjectAnimator.ofFloat(view, View.TRANSLATION_Y, 0f, -7f, 0f).apply { duration = 1900 }
            "shake" -> ObjectAnimator.ofFloat(view, View.ROTATION, 0f, -3f, 3f, 0f).apply { duration = 850 }
            "rotate" -> ObjectAnimator.ofFloat(view, View.ROTATION, -4f, 4f, -4f).apply { duration = 2300 }
            "pulse" -> ObjectAnimator.ofPropertyValuesHolder(
                view,
                PropertyValuesHolder.ofFloat(View.SCALE_X, 1f, 1.05f, 1f),
                PropertyValuesHolder.ofFloat(View.SCALE_Y, 1f, 1.05f, 1f)
            ).apply { duration = 1500 }
            else -> ObjectAnimator.ofFloat(view, View.TRANSLATION_Y, 0f, -5f, 0f).apply { duration = 1600 }
        }
        animator.repeatCount = ObjectAnimator.INFINITE
        animator.repeatMode = ObjectAnimator.RESTART
        animator.interpolator = AccelerateDecelerateInterpolator()
        animator.start()
    }
}
