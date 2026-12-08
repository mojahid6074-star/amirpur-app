package com.amirpurpragati.jubosangha

import android.app.Activity
import android.content.Intent
import android.graphics.Color
import android.graphics.Outline
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.net.Uri
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.view.ViewOutlineProvider
import android.widget.GridLayout
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
class CommitteeActivity : Activity() {

    data class Member(
        val name: String,
        val role: String,
        val phone: String,
        val whatsapp: String,
        val facebook: String?,
        val photo: String?
    )

    private val committeeMembers = listOf(

        Member(
            "আসমাতুল্লাহ আল গালিব",
            "সহ-সভাপতি",
            "01962323061",
            "8801962323061",
            "https://www.facebook.com/asmatullah.gazi.2024",
            "asmatullah_galib"
        ),

        Member(
            "গাজী এম শাকুরুজ্জামান",
            "সাধারণ সম্পাদক",
            "01996681201",
            "8801996681201",
            "https://www.facebook.com/share/19rRnDwATL/",
            "gazi_shakruzzaman"
        ),

        Member(
            "হাফেজ মোঃ সাইদুল ইসলাম",
            "যুগ্ম সাধারণ সম্পাদক",
            "01760710488",
            "8801760710488",
            "https://www.facebook.com/moh.sa.idula.isalama.281835",
            "saidul_islam"
        ),

        Member(
            "সাইফুল্লাহ গাজী",
            "সহঃ যুগ্ম সাধারণ সম্পাদক",
            "01318493932",
            "8801318493932",
            "https://www.facebook.com/100011416099196/",
            "saifullah_gazi"
        ),

        Member(
            "মাওলা বক্স",
            "ক্যাশিয়ার",
            "01944965581",
            "8801944965581",
            "https://www.facebook.com/share/19NufS6fKv/",
            "mawla_box"
        ),

        Member(
            "হাফেজ মোঃ রাফিউজ্জামান রাজা",
            "দপ্তর সম্পাদক",
            "01949249378",
            "8801949249378",
            "https://www.facebook.com/profile.php?id=61578339996953",
            "rafiuzzaman_raja"
        ),

        Member(
            "মুজাহিদ হোসেন টুটুল",
            "তথ্য ও প্রচার সম্পাদক",
            "01511976074",
            "8801511976074",
            "https://www.facebook.com/share/1HFiQ5WD9Y/",
            "mujahid_tutul"
        ),

        Member(
            "মাওলানা হেলাল হোসেন",
            "সমাজকল্যাণ সম্পাদক",
            "01952076891",
            "8801952076891",
            "https://www.facebook.com/share/1DTJ48Kkjk/",
            "helal_hossain"
        ),

        Member(
            "হাফেজ মাওলানা মুফতি আব্দুল্লাহ গাজী",
            "ধর্ম বিষয়ক সম্পাদক",
            "01819765201",
            "8801819765201",
            "https://www.facebook.com/md.abdullah.605492",
            "abdullah_gazi"
        ),

        Member(
            "হাফেজ মাওলানা মুফতি রইছুল ইসলাম রাসেল",
            "সহকারী ধর্ম বিষয়ক সম্পাদক",
            "01986241148",
            "8801986241148",
            "https://www.facebook.com/roisul.islam.993548",
            "raisul_islam_rasel"
        ),

        Member(
            "মোঃ সোহেল মোল্লা",
            "ক্রীড়া সম্পাদক",
            "01916687815",
            "8801916687815",
            "https://www.facebook.com/mdsohelmollah.01916687815",
            "sohel_mollah"
        )
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContentView(R.layout.activity_committee)

        setupBackground()
        setupLogo()
        setupButtons()

        createPresident()
        createCommitteeMembers()
        createFooter()
    }

    // ============================================================
    // BACKGROUND
    // ============================================================

    private fun setupBackground() {

        val root =
            findViewById<LinearLayout>(R.id.rootLayout)

        root.background =
            GradientDrawable(
                GradientDrawable.Orientation.TL_BR,
                intArrayOf(
                    Color.rgb(243, 248, 246),
                    Color.rgb(232, 242, 238),
                    Color.rgb(247, 245, 237)
                )
            )

        val header =
            findViewById<LinearLayout>(R.id.headerArea)

        header.background =
            GradientDrawable(
                GradientDrawable.Orientation.TL_BR,
                intArrayOf(
                    Color.rgb(7, 59, 53),
                    Color.rgb(8, 127, 114),
                    Color.rgb(17, 91, 83)
                )
            )
    }

    // ============================================================
    // LOGO
    // ============================================================

    private fun setupLogo() {

        val logo =
            findViewById<ImageView>(R.id.clubLogo)

        val logoId =
            resources.getIdentifier(
                "club_logo",
                "drawable",
                packageName
            )

        if (logoId != 0) {

            logo.setImageResource(logoId)

        } else {

            logo.setImageResource(
                android.R.drawable.ic_menu_gallery
            )

            logo.setColorFilter(
                Color.rgb(0, 105, 92)
            )
        }

        logo.background =
            GradientDrawable().apply {

                shape =
                    GradientDrawable.OVAL

                setColor(Color.WHITE)

                setStroke(
                    3.dp(),
                    Color.WHITE
                )
            }
    }

    // ============================================================
    // PRESIDENT
    // ============================================================

    private fun createPresident() {
        val container = findViewById<LinearLayout>(R.id.presidentContainer)
        val card = FrameLayout(this).apply {
            // Height is measured from the front face; back face fills the same card.
            cameraDistance = 12000f * resources.displayMetrics.density
            background = GradientDrawable(
                GradientDrawable.Orientation.TL_BR,
                intArrayOf(Color.rgb(0, 82, 57), Color.rgb(0, 132, 82), Color.rgb(4, 74, 65))
            ).apply {
                cornerRadius = 22.dp().toFloat()
                setStroke(2.dp(), Color.rgb(244, 199, 75))
            }
            elevation = 9.dp().toFloat()
            clipToOutline = true
        }

        val front = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(12.dp(), 9.dp(), 12.dp(), 9.dp())
        }
        val photo = createPhoto("alamgir_hossain", 112)
        front.addView(photo, LinearLayout.LayoutParams(112.dp(), 112.dp()))

        val info = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(12.dp(), 0, 0, 0)
        }
        front.addView(info, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1f))
        info.addView(createRole("♛  সভাপতি  ♛", "#FFD54F", Color.rgb(82, 55, 0), 13))

        val name = TextView(this).apply {
            text = "আলমগীর হোসেন"
            textSize = 19f
            setTextColor(Color.WHITE)
            setTypeface(null, Typeface.BOLD)
            setPadding(0, 5.dp(), 0, 3.dp())
        }
        info.addView(name)

        val phone = TextView(this).apply {
            text = "☎ 01733740553"
            textSize = 13f
            setTextColor(Color.rgb(255, 235, 180))
            setTypeface(null, Typeface.BOLD)
        }
        info.addView(phone)

        val contact = TextView(this).apply {
            text = "✦  যোগাযোগ  ›"
            textSize = 12f
            gravity = Gravity.CENTER
            setTextColor(Color.rgb(75, 48, 0))
            setTypeface(null, Typeface.BOLD)
            setPadding(15.dp(), 7.dp(), 15.dp(), 7.dp())
            background = GradientDrawable(
                GradientDrawable.Orientation.LEFT_RIGHT,
                intArrayOf(Color.rgb(255, 230, 125), Color.rgb(255, 190, 35))
            ).apply {
                cornerRadius = 30.dp().toFloat()
                setStroke(1.dp(), Color.WHITE)
            }
            elevation = 4.dp().toFloat()
        }
        info.addView(contact, LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply { topMargin = 8.dp() })

        val back = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            rotationY = 0f
            rotationX = 180f
            visibility = View.GONE
            setPadding(12.dp(), 12.dp(), 12.dp(), 12.dp())
            background = GradientDrawable(
                GradientDrawable.Orientation.TL_BR,
                intArrayOf(Color.rgb(0, 65, 47), Color.rgb(0, 132, 83), Color.rgb(7, 73, 63))
            ).apply {
                cornerRadius = 22.dp().toFloat()
                setStroke(2.dp(), Color.rgb(255, 211, 83))
            }
        }
        back.addView(TextView(this).apply {
            text = "আলমগীর হোসেন • সভাপতি"
            textSize = 17f
            gravity = Gravity.CENTER
            setTextColor(Color.WHITE)
            setTypeface(null, Typeface.BOLD)
            setPadding(0, 0, 0, 12.dp())
        })
        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
        }
        back.addView(row, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 48.dp()))

        fun presidentAction(label: String, color: String, action: () -> Unit) = TextView(this).apply {
            text = label
            textSize = 11f
            gravity = Gravity.CENTER
            setTextColor(Color.WHITE)
            setTypeface(null, Typeface.BOLD)
            background = GradientDrawable().apply {
                cornerRadius = 13.dp().toFloat()
                setColor(Color.parseColor(color))
                setStroke(1.dp(), Color.WHITE)
            }
            elevation = 4.dp().toFloat()
            setOnClickListener { action() }
        }
        row.addView(presidentAction("☎ কল করুন", "#16A34A") { makeCall("01733740553") }, LinearLayout.LayoutParams(0, 42.dp(), 1f).apply { setMargins(4.dp(), 0, 4.dp(), 0) })
        row.addView(presidentAction("WhatsApp", "#0DAB75") { openLink("https://wa.me/8801733740553") }, LinearLayout.LayoutParams(0, 42.dp(), 1f).apply { setMargins(4.dp(), 0, 4.dp(), 0) })
        row.addView(presidentAction("Facebook", "#1877F2") { openLink("https://www.facebook.com/share/1FavXXBoDT/") }, LinearLayout.LayoutParams(0, 42.dp(), 1f).apply { setMargins(4.dp(), 0, 4.dp(), 0) })
        back.addView(TextView(this).apply {
            text = "↩  ফিরে যান"
            textSize = 10f
            gravity = Gravity.CENTER
            setTextColor(Color.rgb(255, 231, 167))
            setTypeface(null, Typeface.BOLD)
            setPadding(0, 8.dp(), 0, 0)
            setOnClickListener { flipCard(front, back, false, 1, 1f) }
        })

        card.addView(front, FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT))
        card.addView(back, FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT))
        contact.setOnClickListener { flipCard(front, back, true, 1, 1f) }
        front.setOnClickListener { flipCard(front, back, true, 1, 1f) }

        // Fixed, balanced height keeps front/back faces identical without the old empty bottom gap.
        container.addView(card, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 148.dp()).apply {
            setMargins(0, 4.dp(), 0, 8.dp())
        })
    }

    // ============================================================
    // COMMITTEE MEMBERS
    // ============================================================

    private fun createCommitteeMembers() {
        val grid = findViewById<GridLayout>(R.id.committeeGrid)
        // One full-width card per row: no squeezed names or clipped Bengali text.
        grid.columnCount = 1
        grid.useDefaultMargins = false

        committeeMembers.forEachIndexed { index, member ->
            val card = createMemberCard(member, index)
            val params = GridLayout.LayoutParams().apply {
                width = GridLayout.LayoutParams.MATCH_PARENT
                height = GridLayout.LayoutParams.WRAP_CONTENT
                columnSpec = GridLayout.spec(0)
                setMargins(8.dp(), 7.dp(), 8.dp(), 7.dp())
            }
            grid.addView(card, params)
        }
    }

    // ============================================================
    // MEMBER CARD — SINGLE COLUMN PREMIUM FLIP CARD
    // ============================================================

    private fun createMemberCard(member: Member, index: Int): FrameLayout {
        // Alternate the rotation axis and direction for a varied, controlled 3D effect.
        val flipAxis = if (index % 4 == 1 || index % 4 == 3) 1 else 0 // 0 = Y, 1 = X
        val flipDirection = if (index % 4 == 0 || index % 4 == 3) 1f else -1f

        val palettes = listOf(
            intArrayOf(Color.rgb(232, 255, 248), Color.rgb(205, 245, 229)),
            intArrayOf(Color.rgb(245, 238, 255), Color.rgb(226, 211, 250)),
            intArrayOf(Color.rgb(255, 248, 226), Color.rgb(255, 231, 184)),
            intArrayOf(Color.rgb(231, 245, 255), Color.rgb(205, 229, 255)),
            intArrayOf(Color.rgb(255, 235, 242), Color.rgb(255, 211, 226)),
            intArrayOf(Color.rgb(237, 255, 231), Color.rgb(213, 244, 198))
        )
        val palette = palettes[index % palettes.size]

        val card = FrameLayout(this).apply {
            cameraDistance = 14000f * resources.displayMetrics.density
            background = GradientDrawable(
                GradientDrawable.Orientation.TL_BR,
                intArrayOf(Color.WHITE, palette[0])
            ).apply {
                cornerRadius = 22.dp().toFloat()
                setStroke(2.dp(), Color.rgb(205, 166, 55))
            }
            elevation = 7.dp().toFloat()
            clipToOutline = true
        }

        // Front face
        val front = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(12.dp(), 13.dp(), 12.dp(), 13.dp())
            background = GradientDrawable(
                GradientDrawable.Orientation.TL_BR,
                intArrayOf(Color.WHITE, palette[0], palette[1])
            ).apply {
                cornerRadius = 22.dp().toFloat()
                setStroke(1.dp(), Color.rgb(218, 183, 83))
            }
        }

        val photo = createPhoto(member.photo, 88)
        front.addView(photo, LinearLayout.LayoutParams(88.dp(), 88.dp()))

        val info = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(13.dp(), 0, 0, 0)
        }
        front.addView(info, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))

        val roleColor = when (index % 6) {
            0 -> "#087F5B"
            1 -> "#6A1B9A"
            2 -> "#B76A00"
            3 -> "#1456A0"
            4 -> "#B4235A"
            else -> "#287A2D"
        }
        val role = createRole(member.role, roleColor, Color.WHITE, 11)
        role.gravity = Gravity.CENTER
        (role.layoutParams as? LinearLayout.LayoutParams)?.gravity = Gravity.START
        info.addView(role)

        val name = TextView(this).apply {
            text = member.name
            textSize = 16f
            gravity = Gravity.CENTER_VERTICAL
            setTextColor(Color.rgb(20, 55, 43))
            setTypeface(null, Typeface.BOLD)
            maxLines = 3
            setLineSpacing(1.5f, 1.0f)
            includeFontPadding = true
            setPadding(0, 5.dp(), 0, 3.dp())
        }
        info.addView(name, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT))

        val phone = TextView(this).apply {
            text = "☎  ${member.phone}"
            textSize = 13f
            gravity = Gravity.CENTER_VERTICAL
            setTextColor(Color.rgb(55, 76, 68))
            setTypeface(null, Typeface.BOLD)
            setPadding(0, 1.dp(), 0, 7.dp())
        }
        info.addView(phone)

        val contact = TextView(this).apply {
            text = "✦  যোগাযোগ করুন  ›"
            textSize = 13f
            gravity = Gravity.CENTER
            setTextColor(Color.WHITE)
            setTypeface(null, Typeface.BOLD)
            setPadding(17.dp(), 9.dp(), 17.dp(), 9.dp())
            background = GradientDrawable(
                GradientDrawable.Orientation.LEFT_RIGHT,
                intArrayOf(Color.rgb(0, 91, 63), Color.rgb(0, 145, 96))
            ).apply {
                cornerRadius = 30.dp().toFloat()
                setStroke(1.dp(), Color.rgb(255, 215, 100))
            }
            elevation = 4.dp().toFloat()
            isClickable = true
            isFocusable = true
        }
        info.addView(contact, LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT))

        // Back face with clearly labelled, full-size actions
        val back = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(13.dp(), 14.dp(), 13.dp(), 12.dp())
            rotationY = if (flipAxis == 0) 180f else 0f
            rotationX = if (flipAxis == 1) 180f else 0f
            visibility = View.GONE
            background = GradientDrawable(
                GradientDrawable.Orientation.TL_BR,
                intArrayOf(Color.rgb(0, 69, 49), Color.rgb(0, 133, 87), Color.rgb(7, 72, 63))
            ).apply {
                cornerRadius = 22.dp().toFloat()
                setStroke(2.dp(), Color.rgb(255, 207, 76))
            }
        }

        back.addView(TextView(this).apply {
            text = member.name
            textSize = 16f
            gravity = Gravity.CENTER
            setTextColor(Color.WHITE)
            setTypeface(null, Typeface.BOLD)
            maxLines = 2
            setPadding(3.dp(), 0, 3.dp(), 10.dp())
        }, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT))

        val actionRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
        }
        back.addView(actionRow, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 52.dp()))

        fun actionButton(label: String, color: String, action: () -> Unit): TextView = TextView(this).apply {
            text = label
            textSize = 12f
            gravity = Gravity.CENTER
            setTextColor(Color.WHITE)
            setTypeface(null, Typeface.BOLD)
            setPadding(5.dp(), 7.dp(), 5.dp(), 7.dp())
            background = GradientDrawable().apply {
                cornerRadius = 13.dp().toFloat()
                setColor(Color.parseColor(color))
                setStroke(1.dp(), Color.argb(210, 255, 255, 255))
            }
            elevation = 4.dp().toFloat()
            isClickable = true
            isFocusable = true
            setOnClickListener { action() }
        }

        actionRow.addView(actionButton("☎\nকল করুন", "#16A34A") { makeCall(member.phone) }, LinearLayout.LayoutParams(0, 48.dp(), 1f).apply { setMargins(4.dp(), 0, 4.dp(), 0) })
        actionRow.addView(actionButton("WhatsApp", "#0DAB75") { openLink("https://wa.me/${member.whatsapp}") }, LinearLayout.LayoutParams(0, 48.dp(), 1f).apply { setMargins(4.dp(), 0, 4.dp(), 0) })
        if (member.facebook != null) {
            actionRow.addView(actionButton("Facebook", "#1877F2") { openLink(member.facebook) }, LinearLayout.LayoutParams(0, 48.dp(), 1f).apply { setMargins(4.dp(), 0, 4.dp(), 0) })
        } else {
            actionRow.addView(actionButton("Facebook", "#64748B") { }, LinearLayout.LayoutParams(0, 48.dp(), 1f).apply { setMargins(4.dp(), 0, 4.dp(), 0) })
        }

        back.addView(TextView(this).apply {
            text = "↩  ফিরে যান"
            textSize = 12f
            gravity = Gravity.CENTER
            setTextColor(Color.rgb(255, 232, 165))
            setTypeface(null, Typeface.BOLD)
            setPadding(0, 9.dp(), 0, 0)
            setOnClickListener { flipCard(front, back, false, flipAxis, flipDirection) }
        }, LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT))

        card.addView(front, FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT))
        card.addView(back, FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT))
        contact.setOnClickListener { flipCard(front, back, true, flipAxis, flipDirection) }

        return card
    }

    private fun flipCard(
        front: View,
        back: View,
        showBack: Boolean,
        axis: Int = 0,
        direction: Float = 1f
    ) {
        val outgoing = if (showBack) front else back
        val incoming = if (showBack) back else front
        if (outgoing.visibility != View.VISIBLE) return

        outgoing.animate().cancel()
        incoming.animate().cancel()

        val turn = (if (showBack) 1f else -1f) * direction * 90f
        val startIncoming = -turn
        outgoing.animate().setDuration(190)
            .apply {
                if (axis == 1) rotationX(turn) else rotationY(turn)
            }
            .withEndAction {
                outgoing.visibility = View.GONE
                incoming.visibility = View.VISIBLE
                if (axis == 1) {
                    incoming.rotationY = 0f
                    incoming.rotationX = startIncoming
                    incoming.animate().rotationX(0f).setDuration(230).start()
                } else {
                    incoming.rotationX = 0f
                    incoming.rotationY = startIncoming
                    incoming.animate().rotationY(0f).setDuration(230).start()
                }
            }
            .start()
    }

    // ============================================================
    // PHOTO
    // ============================================================

    private fun createPhoto(
        fileName: String?,
        size: Int
    ): ImageView {

        val image =
            ImageView(this)

        image.scaleType =
            ImageView.ScaleType.CENTER_CROP

        image.background =
            GradientDrawable().apply {

                shape =
                    GradientDrawable.OVAL

                setColor(
                    Color.WHITE
                )

                setStroke(
                    3.dp(),
                    Color.rgb(
                        90,
                        210,
                        190
                    )
                )
            }

        image.clipToOutline =
            true

        image.outlineProvider =
            object : ViewOutlineProvider() {

                override fun getOutline(
                    view: View,
                    outline: Outline
                ) {

                    outline.setOval(
                        0,
                        0,
                        view.width,
                        view.height
                    )
                }
            }

        if (fileName != null) {

            val resourceId =
                resources.getIdentifier(
                    fileName,
                    "drawable",
                    packageName
                )

            if (resourceId != 0) {

                image.setImageResource(
                    resourceId
                )

            } else {

                setPhotoPlaceholder(
                    image
                )
            }

        } else {

            setPhotoPlaceholder(
                image
            )
        }

        image.elevation =
            5.dp().toFloat()

        return image
    }

    // ============================================================
    // PLACEHOLDER
    // ============================================================

    private fun setPhotoPlaceholder(
        image: ImageView
    ) {

        image.setImageResource(
            android.R.drawable.ic_menu_myplaces
        )

        image.setColorFilter(
            Color.rgb(
                100,
                125,
                125
            )
        )

        image.background =
            GradientDrawable().apply {

                shape =
                    GradientDrawable.OVAL

                setColor(
                    Color.rgb(
                        235,
                        246,
                        244
                    )
                )

                setStroke(
                    3.dp(),
                    Color.rgb(
                        170,
                        220,
                        210
                    )
                )
            }

        image.setPadding(
            12.dp(),
            12.dp(),
            12.dp(),
            12.dp()
        )
    }

    // ============================================================
    // ROLE BADGE
    // ============================================================

    private fun createRole(
        text: String,
        backgroundColor: String,
        textColor: Int,
        textSize: Int
    ): TextView {

        val role =
            TextView(this)

        role.text =
            text

        role.textSize =
            textSize.toFloat()

        role.gravity =
            Gravity.CENTER

        role.setTypeface(
            null,
            Typeface.BOLD
        )

        role.setTextColor(
            textColor
        )

        role.setPadding(
            7.dp(),
            3.dp(),
            7.dp(),
            3.dp()
        )

        role.background =
            GradientDrawable().apply {

                cornerRadius =
                    50.dp().toFloat()

                setColor(
                    Color.parseColor(
                        backgroundColor
                    )
                )
            }

        val params =
            LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )

        params.gravity =
            Gravity.CENTER_HORIZONTAL

        params.topMargin =
            3.dp()

        params.bottomMargin =
            3.dp()

        role.layoutParams =
            params

        return role
    }

    // ============================================================
    // PRESIDENT BIG BUTTON
    // ============================================================

    private fun createPresidentButton(
        text: String,
        color: String
    ): TextView {

        val button =
            TextView(this)

        button.text =
            text

        button.gravity =
            Gravity.CENTER

        button.textSize =
            12f

        button.setTextColor(
            Color.WHITE
        )

        button.setTypeface(
            null,
            Typeface.BOLD
        )

        button.maxLines =
            1

        button.setPadding(
            3.dp(),
            0,
            3.dp(),
            0
        )

        button.background =
            GradientDrawable().apply {

                shape =
                    GradientDrawable.RECTANGLE

                cornerRadius =
                    14.dp().toFloat()

                setColor(
                    Color.parseColor(
                        color
                    )
                )
            }

        button.elevation =
            4.dp().toFloat()

        return button
    }

    // ============================================================
    // SMALL ROUND BUTTON
    // ============================================================

    private fun createCircleButton(
        text: String,
        color: String
    ): TextView {

        val button =
            TextView(this)

        button.text =
            text

        button.gravity =
            Gravity.CENTER

        button.textSize =
            18f

        button.setTextColor(
            Color.WHITE
        )

        button.setTypeface(
            null,
            Typeface.BOLD
        )

        button.background =
            GradientDrawable().apply {

                shape =
                    GradientDrawable.OVAL

                setColor(
                    Color.parseColor(
                        color
                    )
                )
            }

        button.elevation =
            3.dp().toFloat()

        return button
    }

    // ============================================================
    // BUTTON PARAMETER
    // ============================================================

    private fun buttonParams(
        weight: Float,
        marginEnd: Int
    ): LinearLayout.LayoutParams {

        return LinearLayout.LayoutParams(
            0,
            44.dp(),
            weight
        ).apply {

            this.marginEnd =
                marginEnd.dp()
        }
    }

    // ============================================================
    // FOOTER
    // ============================================================

    private fun createFooter() {

        val root =
            findViewById<LinearLayout>(
                R.id.rootLayout
            )

        val footer =
            LinearLayout(this)

        footer.orientation =
            LinearLayout.VERTICAL

        footer.gravity =
            Gravity.CENTER

        footer.setPadding(
            18.dp(),
            22.dp(),
            18.dp(),
            22.dp()
        )

        // FOOTER BACKGROUND

        footer.background =
            GradientDrawable(
                GradientDrawable.Orientation.TL_BR,
                intArrayOf(
                    Color.rgb(0, 65, 45),
                    Color.rgb(0, 112, 70),
                    Color.rgb(8, 76, 62)
                )
            ).apply {

                cornerRadius =
                    24.dp().toFloat()
            }

        footer.elevation =
            8.dp().toFloat()

        // DECORATIVE TOP LINE

        val line =
            View(this)

        line.background =
            GradientDrawable().apply {

                shape =
                    GradientDrawable.RECTANGLE

                cornerRadius =
                    10.dp().toFloat()

                setColor(
                    Color.rgb(
                        255,
                        215,
                        64
                    )
                )
            }

        footer.addView(
            line,
            LinearLayout.LayoutParams(
                55.dp(),
                4.dp()
            ).apply {

                bottomMargin =
                    12.dp()
            }
        )

        // CLUB NAME

        val clubName =
            TextView(this)

        clubName.text =
            "🌿  আমিরপুর প্রগতি যুব সংঘ"

        clubName.textSize =
            18f

        clubName.gravity =
            Gravity.CENTER

        clubName.setTextColor(
            Color.WHITE
        )

        clubName.setTypeface(
            null,
            Typeface.BOLD
        )

        footer.addView(
            clubName
        )

        // COMMUNITY TEXT

        val community =
            TextView(this)

        community.text =
            "ঐক্য • সেবা • উন্নয়ন • মানবিকতা"

        community.textSize =
            12f

        community.gravity =
            Gravity.CENTER

        community.setTextColor(
            Color.rgb(
                215,
                245,
                242
            )
        )

        community.setPadding(
            0,
            5.dp(),
            0,
            7.dp()
        )

        footer.addView(
            community
        )

        // MOTTO

        val motto =
            TextView(this)

        motto.text =
            "“সংগঠন কাজ চায়, ব্যক্তি না”"

        motto.textSize =
            13f

        motto.gravity =
            Gravity.CENTER

        motto.setTextColor(
            Color.rgb(
                255,
                230,
                150
            )
        )

        motto.setTypeface(
            null,
            Typeface.BOLD
        )

        footer.addView(
            motto
        )

        // COMMITTEE TERM

        val term =
            TextView(this)

        term.text =
            "বর্তমান কমিটি • ২০২৬ – ২০২৮"

        term.textSize =
            11f

        term.gravity =
            Gravity.CENTER

        term.setTextColor(
            Color.rgb(
                220,
                240,
                245
            )
        )

        term.setPadding(
            0,
            7.dp(),
            0,
            2.dp()
        )

        footer.addView(
            term
        )

        // COPYRIGHT

        val copyright =
            TextView(this)

        copyright.text =
            "© ২০২৬ আমিরপুর প্রগতি যুব সংঘ • সর্বস্বত্ব সংরক্ষিত"

        copyright.textSize =
            9.5f

        copyright.gravity =
            Gravity.CENTER

        copyright.setTextColor(
            Color.rgb(
                190,
                220,
                225
            )
        )

        copyright.setPadding(
            0,
            3.dp(),
            0,
            0
        )

        footer.addView(
            copyright
        )

        // ADD FOOTER

        root.addView(
            footer,
            LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply {

                setMargins(
                    10.dp(),
                    18.dp(),
                    10.dp(),
                    12.dp()
                )
            }
        )
    }

    // ============================================================
    // CALL
    // ============================================================

    private fun makeCall(
        phone: String
    ) {

        try {

            val intent =
                Intent(
                    Intent.ACTION_DIAL,
                    Uri.parse(
                        "tel:$phone"
                    )
                )

            startActivity(intent)

        } catch (e: Exception) {

            Toast.makeText(
                this,
                "কল করা যাচ্ছে না",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    // ============================================================
    // OPEN FACEBOOK / WHATSAPP
    // ============================================================

    private fun openLink(
        url: String
    ) {

        try {

            val intent =
                Intent(
                    Intent.ACTION_VIEW,
                    Uri.parse(url)
                )

            startActivity(intent)

        } catch (e: Exception) {

            Toast.makeText(
                this,
                "লিংক খোলা যাচ্ছে না",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    // ============================================================
    // TOP BUTTONS
    // ============================================================

    private fun setupButtons() {

        findViewById<TextView>(
            R.id.btnBack
        ).setOnClickListener {

            finish()
        }

        findViewById<TextView>(
            R.id.btnBackBottom
        ).setOnClickListener {

            finish()
        }

        findViewById<TextView>(
            R.id.btnHome
        ).setOnClickListener {

            val intent =
                Intent(
                    this,
                    MainActivity::class.java
                )

            intent.flags =
                Intent.FLAG_ACTIVITY_CLEAR_TOP

            startActivity(intent)
        }

        findViewById<TextView>(
            R.id.btnMenu
        ).setOnClickListener {

            Toast.makeText(
                this,
                "আমিরপুর প্রগতি যুব সংঘ",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    // ============================================================
    // DP
    // ============================================================

    private fun Int.dp(): Int {

        return (
                this *
                        resources.displayMetrics.density
                ).toInt()
    }
}
