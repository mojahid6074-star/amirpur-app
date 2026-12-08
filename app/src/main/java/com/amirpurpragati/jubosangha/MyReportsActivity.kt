package com.amirpurpragati.jubosangha

import android.app.Activity
import android.graphics.Color
import android.graphics.Typeface
import android.os.Bundle
import android.text.InputType
import android.view.Gravity
import android.view.ViewGroup
import android.widget.*
import android.graphics.drawable.GradientDrawable

class MyReportsActivity : Activity() {

    private lateinit var reportIdInput: EditText
    private lateinit var resultContainer: LinearLayout

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        showMyReportsPage()
    }

    // =========================================================
    // MAIN PAGE
    // =========================================================

    private fun showMyReportsPage() {

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(
                Color.rgb(243, 247, 251)
            )
        }

        // =====================================================
        // HEADER
        // =====================================================

        val header = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(
                20.dp(),
                20.dp(),
                20.dp(),
                20.dp()
            )

            background = GradientDrawable(
                GradientDrawable.Orientation.TL_BR,
                intArrayOf(
                    Color.rgb(30, 70, 115),
                    Color.rgb(45, 105, 165)
                )
            )
        }

        val title = TextView(this).apply {
            text = "📋  আমার আবেদন / অভিযোগ"
            textSize = 22f
            setTextColor(Color.WHITE)
            typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.CENTER
        }

        val subtitle = TextView(this).apply {
            text = "আবেদনের বর্তমান অবস্থা দেখুন"
            textSize = 14f
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
            setPadding(
                0,
                6.dp(),
                0,
                0
            )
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
                25.dp()
            )
        }

        // =====================================================
        // INFORMATION CARD
        // =====================================================

        val infoCard = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(
                18.dp(),
                18.dp(),
                18.dp(),
                18.dp()
            )

            background = roundedBackground(
                Color.WHITE,
                18.dp()
            )
        }

        val infoTitle = TextView(this).apply {
            text = "🔎 আপনার আবেদন খুঁজুন"
            textSize = 18f
            setTextColor(
                Color.rgb(30, 70, 115)
            )
            typeface = Typeface.DEFAULT_BOLD
        }

        infoCard.addView(infoTitle)

        val infoText = TextView(this).apply {
            text = "আবেদন জমা দেওয়ার পর পাওয়া Report ID এখানে লিখে আপনার আবেদনের বর্তমান অবস্থা দেখতে পারবেন।"
            textSize = 14f
            setTextColor(Color.DKGRAY)
            setLineSpacing(4f, 1f)

            setPadding(
                0,
                10.dp(),
                0,
                0
            )
        }

        infoCard.addView(infoText)

        content.addView(
            infoCard,
            LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
        )

        // =====================================================
        // REPORT ID INPUT
        // =====================================================

        reportIdInput = EditText(this).apply {

            hint = "📋 Report ID\nযেমন: DR-2026-0001"

            textSize = 16f

            setTextColor(
                Color.rgb(35, 35, 35)
            )

            setHintTextColor(Color.GRAY)

            setSingleLine(true)

            inputType =
                InputType.TYPE_CLASS_TEXT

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

        content.addView(
            reportIdInput,
            LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                60.dp()
            ).apply {
                topMargin = 16.dp()
            }
        )

        // =====================================================
        // SEARCH BUTTON
        // =====================================================

        val searchButton = Button(this).apply {

            text = "🔍  আবেদন খুঁজুন"

            textSize = 16f

            setTextColor(Color.WHITE)

            typeface = Typeface.DEFAULT_BOLD

            background = roundedBackground(
                Color.rgb(30, 85, 140),
                14.dp()
            )

            setOnClickListener {

                searchReport()
            }
        }

        content.addView(
            searchButton,
            LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                56.dp()
            ).apply {
                topMargin = 14.dp()
            }
        )

        // =====================================================
        // RESULT CONTAINER
        // =====================================================

        resultContainer = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
        }

        content.addView(
            resultContainer,
            LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply {
                topMargin = 18.dp()
            }
        )

        // =====================================================
        // IMPORTANT NOTE
        // =====================================================

        val noteCard = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(
                16.dp(),
                16.dp(),
                16.dp(),
                16.dp()
            )

            background = roundedBackground(
                Color.rgb(250, 250, 250),
                16.dp()
            )
        }

        val noteText = TextView(this).apply {
            text = "ℹ️ Report ID হারিয়ে গেলে বা আবেদন সম্পর্কে কোনো সমস্যা হলে সংগঠনের দায়িত্বশীল ব্যক্তির সঙ্গে যোগাযোগ করুন।"
            textSize = 13f
            setTextColor(Color.DKGRAY)
            setLineSpacing(4f, 1f)
        }

        noteCard.addView(noteText)

        content.addView(
            noteCard,
            LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply {
                topMargin = 18.dp()
            }
        )

        // =====================================================
        // FOOTER
        // =====================================================

        val footer = TextView(this).apply {
            text = "🤝 আমিরপুর প্রগতি যুব সংঘ"
            textSize = 14f
            setTextColor(Color.GRAY)
            gravity = Gravity.CENTER

            setPadding(
                8.dp(),
                22.dp(),
                8.dp(),
                5.dp()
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
        SupportVisuals.animatePage(root, "reports")
    }

    // =========================================================
    // SEARCH REPORT
    // =========================================================

    private fun searchReport() {

        val reportId =
            reportIdInput.text
                .toString()
                .trim()

        if (reportId.isEmpty()) {

            reportIdInput.error =
                "Report ID লিখুন"

            reportIdInput.requestFocus()

            return
        }

        // পুরোনো ফলাফল মুছে ফেলুন
        resultContainer.removeAllViews()

        // -----------------------------------------------------
        // এখন Backend যুক্ত হয়নি
        // -----------------------------------------------------

        val card = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(
                18.dp(),
                18.dp(),
                18.dp(),
                18.dp()
            )

            background = roundedBackground(
                Color.WHITE,
                18.dp()
            )
        }

        val title = TextView(this).apply {
            text = "📋 আবেদন পাওয়া গেছে"
            textSize = 18f
            setTextColor(
                Color.rgb(30, 90, 130)
            )
            typeface = Typeface.DEFAULT_BOLD
        }

        card.addView(title)

        val idText = TextView(this).apply {
            text = "Report ID: $reportId"
            textSize = 15f
            setTextColor(Color.DKGRAY)
            setPadding(
                0,
                10.dp(),
                0,
                0
            )
        }

        card.addView(idText)

        // Status
        val statusBox = TextView(this).apply {
            text = "🟡  নতুন"
            textSize = 17f
            setTextColor(
                Color.rgb(160, 105, 0)
            )
            typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.CENTER

            setPadding(
                10.dp(),
                14.dp(),
                10.dp(),
                14.dp()
            )

            background = roundedBackground(
                Color.rgb(255, 248, 225),
                12.dp()
            )
        }

        card.addView(
            statusBox,
            LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply {
                topMargin = 15.dp()
            }
        )

        val statusInfo = TextView(this).apply {
            text = "আপনার আবেদন বর্তমানে পর্যালোচনার অপেক্ষায় রয়েছে। Google Sheet backend যুক্ত হওয়ার পর এখানে প্রকৃত আবেদনের তথ্য ও সর্বশেষ Status দেখানো হবে।"

            textSize = 14f

            setTextColor(Color.DKGRAY)

            setLineSpacing(
                4f,
                1f
            )

            setPadding(
                0,
                12.dp(),
                0,
                0
            )
        }

        card.addView(statusInfo)

        resultContainer.addView(
            card,
            LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
        )
    }

    // =====================================================
    // ROUNDED BACKGROUND
    // =====================================================

    private fun roundedBackground(
        color: Int,
        radius: Int
    ): GradientDrawable {

        return GradientDrawable().apply {
            setColor(color)
            cornerRadius = radius.toFloat()
        }
    }

    // =====================================================
    // DP
    // =====================================================

    private fun Int.dp(): Int {

        return (
                this *
                        resources.displayMetrics.density
                ).toInt()
    }
}