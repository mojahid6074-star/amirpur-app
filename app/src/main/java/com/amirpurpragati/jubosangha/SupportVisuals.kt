package com.amirpurpragati.jubosangha

import android.app.Activity
import android.app.Dialog
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.view.View
import android.view.Window
import android.view.animation.AccelerateDecelerateInterpolator
import android.widget.LinearLayout
import android.widget.TextView

/** Shared, dependency-free motion and success UI for the six support pages. */
object SupportVisuals {
    private data class Palette(val a: Int, val b: Int, val accent: Int, val symbol: String)

    private fun palette(style: String): Palette = when (style) {
        "emergency" -> Palette(Color.rgb(255, 111, 75), Color.rgb(211, 45, 67), Color.rgb(221, 64, 69), "✚")
        "finance" -> Palette(Color.rgb(38, 190, 145), Color.rgb(18, 119, 151), Color.rgb(20, 151, 111), "৳")
        "complaint" -> Palette(Color.rgb(120, 92, 220), Color.rgb(65, 85, 183), Color.rgb(93, 83, 194), "✓")
        "drug" -> Palette(Color.rgb(255, 160, 65), Color.rgb(214, 83, 65), Color.rgb(225, 112, 55), "✓")
        "feedback" -> Palette(Color.rgb(43, 190, 177), Color.rgb(40, 119, 190), Color.rgb(32, 151, 151), "★")
        else -> Palette(Color.rgb(66, 130, 210), Color.rgb(87, 90, 190), Color.rgb(65, 111, 190), "✓")
    }

    fun animatePage(view: View, style: String) {
        val p = palette(style)
        view.alpha = 0f
        view.translationY = 22f
        view.animate().alpha(1f).translationY(0f).setDuration(520)
            .setInterpolator(AccelerateDecelerateInterpolator()).start()
        // Different motion signature for each page; lightweight native Android animation.
        when (style) {
            "emergency" -> { view.scaleX = 0.985f; view.scaleY = 0.985f
                view.animate().scaleX(1f).scaleY(1f).setDuration(620).start() }
            "finance" -> { view.rotationX = 4f
                view.animate().rotationX(0f).setDuration(650).start() }
            "complaint" -> { view.rotationY = -4f
                view.animate().rotationY(0f).setDuration(620).start() }
            "drug" -> { view.rotation = 1.5f
                view.animate().rotation(0f).setDuration(580).start() }
            "feedback" -> { view.scaleX = 0.97f; view.scaleY = 0.97f
                view.animate().scaleX(1f).scaleY(1f).setDuration(700).start() }
            else -> Unit
        }
    }

    fun showSuccess(activity: Activity, title: String, message: String, reportId: String, style: String) {
        if (activity.isFinishing) return
        val p = palette(style)
        val dialog = Dialog(activity)
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE)

        val root = LinearLayout(activity).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(dp(activity, 24), dp(activity, 25), dp(activity, 24), dp(activity, 22))
            background = GradientDrawable().apply {
                setColor(Color.WHITE)
                cornerRadius = dp(activity, 28).toFloat()
                setStroke(dp(activity, 1), Color.rgb(235, 240, 245))
            }
        }
        val badge = TextView(activity).apply {
            text = "✓"
            textSize = 43f
            setTextColor(Color.WHITE)
            typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.CENTER
            background = GradientDrawable(GradientDrawable.Orientation.TL_BR, intArrayOf(p.a, p.b)).apply {
                shape = GradientDrawable.OVAL
                setStroke(dp(activity, 5), Color.rgb(239, 247, 250))
            }
        }
        root.addView(badge, LinearLayout.LayoutParams(dp(activity, 104), dp(activity, 104)))
        val heading = TextView(activity).apply {
            text = "সফলভাবে জমা হয়েছে!"
            textSize = 21f
            setTextColor(p.accent)
            typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.CENTER
            setPadding(0, dp(activity, 18), 0, dp(activity, 7))
        }
        root.addView(heading)
        val subheading = TextView(activity).apply {
            text = title
            textSize = 16f
            setTextColor(Color.rgb(42, 55, 70))
            typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.CENTER
        }
        root.addView(subheading)
        val detail = TextView(activity).apply {
            text = message
            textSize = 13.5f
            setTextColor(Color.rgb(102, 112, 122))
            gravity = Gravity.CENTER
            setLineSpacing(dp(activity, 3).toFloat(), 1f)
            setPadding(0, dp(activity, 9), 0, dp(activity, 15))
        }
        root.addView(detail)
        if (reportId.isNotBlank()) {
            val idCard = LinearLayout(activity).apply {
                orientation = LinearLayout.VERTICAL
                gravity = Gravity.CENTER
                setPadding(dp(activity, 13), dp(activity, 10), dp(activity, 13), dp(activity, 10))
                background = GradientDrawable().apply {
                    setColor(Color.rgb(242, 247, 250))
                    cornerRadius = dp(activity, 14).toFloat()
                }
            }
            idCard.addView(TextView(activity).apply {
                text = "আপনার রিপোর্ট ID"
                textSize = 11f
                setTextColor(Color.GRAY)
            })
            idCard.addView(TextView(activity).apply {
                text = reportId
                textSize = 16f
                setTextColor(Color.rgb(45, 60, 75))
                typeface = Typeface.DEFAULT_BOLD
                setPadding(0, dp(activity, 3), 0, 0)
            })
            root.addView(idCard, LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = dp(activity, 16) })
        }
        val button = TextView(activity).apply {
            text = "ঠিক আছে"
            textSize = 15f
            setTextColor(Color.WHITE)
            typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.CENTER
            background = GradientDrawable(GradientDrawable.Orientation.LEFT_RIGHT, intArrayOf(p.a, p.b)).apply {
                cornerRadius = dp(activity, 16).toFloat()
            }
            setPadding(0, dp(activity, 14), 0, dp(activity, 14))
            setOnClickListener { dialog.dismiss() }
        }
        root.addView(button, LinearLayout.LayoutParams(-1, -2))
        dialog.setContentView(root)
        dialog.setCancelable(true)
        dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)
        dialog.show()
        dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)
        dialog.window?.setLayout((activity.resources.displayMetrics.widthPixels * 0.88f).toInt(), -2)
        badge.scaleX = 0.35f
        badge.scaleY = 0.35f
        badge.rotation = -18f
        badge.animate().scaleX(1f).scaleY(1f).rotation(0f).setDuration(650)
            .setInterpolator(AccelerateDecelerateInterpolator()).start()
        heading.alpha = 0f
        heading.translationY = dp(activity, 12).toFloat()
        heading.animate().alpha(1f).translationY(0f).setStartDelay(180).setDuration(420).start()
    }

    private fun dp(activity: Activity, value: Int): Int =
        (value * activity.resources.displayMetrics.density).toInt()
}
