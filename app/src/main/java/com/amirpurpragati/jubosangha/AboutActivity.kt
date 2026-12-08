package com.amirpurpragati.jubosangha

import android.app.Activity
import android.graphics.Color
import android.os.Bundle
import android.speech.tts.TextToSpeech
import android.widget.LinearLayout
import android.widget.TextView
import java.util.Locale

class AboutActivity : Activity(), TextToSpeech.OnInitListener {

    private lateinit var aboutScroll: android.widget.ScrollView
    private lateinit var sectionsContainer: LinearLayout
    private lateinit var introText: TextView
    private lateinit var readButton: TextView

    private var textToSpeech: TextToSpeech? = null
    private var speechReady = false
    private var currentButton: TextView? = null

    private val intro = """
আমিরপুর প্রগতি যুব সংঘ একটি সামাজিক, মানবিক ও যুবকল্যাণমূলক সংগঠন। আমাদের মূল উদ্দেশ্য হলো এলাকার যুব সমাজকে একটি সুন্দর, সুস্থ ও গঠনমূলক পরিবেশে ঐক্যবদ্ধ করা এবং সমাজের মানুষের কল্যাণে সম্মিলিতভাবে কাজ করা।

আমরা বিশ্বাস করি, একটি এলাকার উন্নয়ন শুধু রাস্তা-ঘাট বা ভবন দিয়ে হয় না। একটি এলাকার প্রকৃত উন্নয়ন তখনই সম্ভব, যখন সেই এলাকার মানুষ একে অপরের সুখ-দুঃখে পাশে দাঁড়ায়, বিপদে সহযোগিতার হাত বাড়িয়ে দেয় এবং সমাজের ভালো কাজগুলোতে সবাই একসঙ্গে অংশগ্রহণ করে।

এই চিন্তা থেকেই আমিরপুর প্রগতি যুব সংঘের পথচলা।
""".trimIndent()

    private val sections = listOf(
        "কেন এই সংগঠন?" to """
আমাদের সমাজে অনেক মানুষ বিভিন্ন সময় নানা সমস্যার সম্মুখীন হন। কারও আর্থিক সমস্যা, কারও চিকিৎসার প্রয়োজন, কেউ বিপদে পড়েন, আবার অনেক অসহায় মানুষ নিজের সমস্যার কথা কাউকে বলতে পারেন না।

আমাদের সামর্থ্য যতটুকু, আমরা সেই সামর্থ্য অনুযায়ী এলাকার অসহায়, দরিদ্র ও দুঃখী মানুষের পাশে দাঁড়াতে চাই।

আমরা চাই, আমাদের এলাকার কোনো মানুষ বিপদের সময় নিজেকে একা মনে না করেন।

আমাদের সংগঠনের মাধ্যমে ভবিষ্যতে মানুষের প্রয়োজন অনুযায়ী বিভিন্ন ধরনের সামাজিক ও মানবিক সহযোগিতা করার চেষ্টা থাকবে।

অসহায় ও দরিদ্র মানুষের পাশে দাঁড়ানো।
প্রয়োজনের সময়ে আর্থিক বা মানবিক সহযোগিতা।
অসুস্থ ও বিপদগ্রস্ত মানুষের সহযোগিতা।
দুর্যোগ ও জরুরি পরিস্থিতিতে সহায়তা।
স্বেচ্ছাসেবী কার্যক্রম পরিচালনা।
রক্তদাতা ও রক্তের প্রয়োজনের ক্ষেত্রে সহযোগিতা।
দরিদ্র ও সুবিধাবঞ্চিত মানুষের জন্য সহায়তামূলক উদ্যোগ।
সামাজিক সচেতনতা তৈরি।
যুব সমাজকে ভালো ও গঠনমূলক কাজে যুক্ত করা।
খেলাধুলা ও সাংস্কৃতিক কার্যক্রমের পরিবেশ তৈরি।
এলাকার মানুষের মধ্যে পারস্পরিক সহযোগিতা ও ভ্রাতৃত্ববোধ বৃদ্ধি।
""".trimIndent(),

        "কেন আমাদের সদস্য হবেন?" to """
সদস্য হওয়া মানে শুধু একটি সংগঠনের সদস্য হওয়া নয়। সদস্য হওয়া মানে নিজের এলাকার মানুষের জন্য কিছু করার সুযোগ তৈরি করা।

আপনি আমাদের সদস্য হলে আপনার সময়, শ্রম, চিন্তা, দক্ষতা এবং সামর্থ্য দিয়ে সমাজের ভালো কাজে অংশ নিতে পারবেন।

একজন সদস্য হয়তো একা অনেক বড় পরিবর্তন আনতে পারবেন না। কিন্তু অনেক মানুষ যখন একই উদ্দেশ্যে একসঙ্গে কাজ করেন, তখন সেই ছোট ছোট উদ্যোগই একসময় বড় পরিবর্তনের কারণ হতে পারে।

আমরা চাই আমাদের সদস্যরা শুধু সংগঠনের কার্যক্রমে অংশগ্রহণ করবেন না—বরং নিজ নিজ জায়গা থেকে সমাজের একজন দায়িত্বশীল মানুষ হিসেবে ভূমিকা রাখবেন।
""".trimIndent(),

        "কেন আমাদের সহযোগিতা করবেন?" to """
একটি সংগঠন পরিচালনা করতে মানুষের সময়, শ্রম এবং অর্থ—তিনটিই প্রয়োজন।

আপনার দেওয়া একটি ছোট সহযোগিতাও হয়তো কোনো একটি ভালো কাজের অংশ হয়ে যেতে পারে।

কেউ সময় দিয়ে সহযোগিতা করতে পারেন, কেউ শ্রম দিয়ে, কেউ পরামর্শ দিয়ে এবং কেউ তার সামর্থ্য অনুযায়ী আর্থিক সহযোগিতা করতে পারেন।

আপনার সহযোগিতা আমাদের কাছে শুধু অর্থ নয়—এটি একটি ভালো কাজের প্রতি আপনার আস্থার প্রকাশ।

আমরা চাই সংগঠনের আর্থিক কার্যক্রম দায়িত্বশীলতা, স্বচ্ছতা ও জবাবদিহিতার সঙ্গে পরিচালিত হোক এবং সংগঠনের অর্থ সংগঠনের অনুমোদিত কার্যক্রম ও মানুষের কল্যাণে ব্যবহার করা হোক।
""".trimIndent(),

        "আমাদের ভবিষ্যৎ স্বপ্ন" to """
আমাদের আজকের সংগঠন হয়তো ছোট। কিন্তু আমাদের স্বপ্ন ছোট নয়।

আমরা চাই ভবিষ্যতে আমিরপুর প্রগতি যুব সংঘ আরও বড়, শক্তিশালী ও সুসংগঠিত একটি সামাজিক সংগঠনে পরিণত হোক।

যদি ভবিষ্যতে আমাদের সংগঠন আরও বড় হয়, সদস্য সংখ্যা বাড়ে এবং আমাদের আর্থিক ও সাংগঠনিক সক্ষমতা বৃদ্ধি পায়, তাহলে আমরা আমাদের কার্যক্রমকে আরও বিস্তৃত করতে চাই।

আমাদের স্বপ্ন হলো—এলাকার মানুষের প্রয়োজনে একটি নির্ভরযোগ্য সহযোগিতার জায়গা তৈরি করা।

যেখানে একজন দরিদ্র মানুষ তার প্রয়োজনের সময়ে সহযোগিতার আশা করতে পারবেন, একজন অসহায় মানুষ মানবিক সহায়তা পাওয়ার সুযোগ পাবেন এবং বিপদের সময়ে এলাকার মানুষ একে অপরের পাশে দাঁড়াবেন।

আমরা ভবিষ্যতে শুধু সংগঠনের সদস্যদের জন্য নয়, সম্ভব হলে এলাকার সকল শ্রেণি-পেশার মানুষের জন্য মানবিক ও সামাজিক কার্যক্রম বিস্তৃত করতে চাই।
""".trimIndent(),

        "মানুষই আমাদের শক্তি" to """
আমাদের সবচেয়ে বড় শক্তি কোনো ভবন নয়, কোনো অর্থ নয়, কোনো পদ নয়। আমাদের সবচেয়ে বড় শক্তি হলো আমাদের মানুষ।

একজন সদস্যের ভালো চিন্তা, একজন স্বেচ্ছাসেবকের কয়েক ঘণ্টা সময়, একজন শুভাকাঙ্ক্ষীর সহযোগিতা কিংবা একজন মানুষের ছোট একটি অনুদান—সবকিছু মিলেই একটি সংগঠন এগিয়ে যায়।

তাই আমরা চাই আমাদের সংগঠনের সঙ্গে যুক্ত প্রত্যেক মানুষ যেন অনুভব করেন—

এই সংগঠন আমার, এই এলাকার মানুষ আমার, আর মানুষের জন্য কিছু করা আমার দায়িত্ব।
""".trimIndent(),

        "আমাদের এলাকার জন্য" to """
আমরা এমন একটি সমাজ দেখতে চাই যেখানে—

কেউ বিপদে পড়লে মানুষ তার পাশে দাঁড়াবে।
কেউ অসহায় হলে তাকে একা ছেড়ে দেওয়া হবে না।
যুব সমাজ ভালো কাজে এগিয়ে আসবে।
খেলাধুলা ও সামাজিক কর্মকাণ্ডের পরিবেশ তৈরি হবে।
মানুষের মধ্যে পারস্পরিক সহযোগিতা বাড়বে।
এবং আমাদের এলাকা ধীরে ধীরে আরও সুন্দর ও মানবিক হয়ে উঠবে।

এই স্বপ্ন বাস্তবায়ন একদিনে সম্ভব নয়। এর জন্য প্রয়োজন সময়, ধৈর্য, সততা, সংগঠন এবং সবার সম্মিলিত সহযোগিতা।
""".trimIndent(),

        "আমাদের অঙ্গীকার" to """
আমরা হয়তো সব মানুষের সব সমস্যা সমাধান করতে পারব না।

কিন্তু আমরা চেষ্টা করতে পারি।

কেউ সমস্যায় পড়লে তার পাশে দাঁড়ানোর চেষ্টা করতে পারি।
কেউ সাহায্যের প্রয়োজন হলে সামর্থ্য অনুযায়ী সহযোগিতা করতে পারি।
কোনো ভালো উদ্যোগ প্রয়োজন হলে সবাইকে নিয়ে সেটি বাস্তবায়নের চেষ্টা করতে পারি।

কারণ আমরা বিশ্বাস করি—মানুষের জন্য করা ছোট একটি ভালো কাজও কখনো ছোট নয়।

আমিরপুর প্রগতি যুব সংঘ এমন একটি সংগঠন হিসেবে এগিয়ে যেতে চায়, যেখানে যুব সমাজ হবে সমাজের শক্তি, সংগঠন হবে মানুষের সহযোগিতার মাধ্যম এবং মানবিকতা হবে আমাদের কাজের মূল ভিত্তি।
""".trimIndent()
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_about)

        aboutScroll = findViewById(R.id.aboutScroll)
        sectionsContainer = findViewById(R.id.aboutSectionsContainer)
        introText = findViewById(R.id.aboutIntroText)
        readButton = findViewById(R.id.aboutReadButton)

        // XML-এ Back control TextView, তাই এখানেও TextView ব্যবহার করা হয়েছে।
        findViewById<TextView>(R.id.aboutBackButton).setOnClickListener {
            stopSpeaking()
            finish()
        }

        introText.text = intro
        buildSections()

        textToSpeech = TextToSpeech(this, this)

        readButton.setOnClickListener {
            speakAboutUs()
        }
    }

    private fun buildSections() {
        sectionsContainer.removeAllViews()

        sections.forEach { (title, body) ->
            val card = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                setPadding(18.dp(), 18.dp(), 18.dp(), 18.dp())
                background = roundedBackground(Color.WHITE, 18f)
                elevation = 2.dp().toFloat()
            }

            val heading = TextView(this).apply {
                text = "🌿  $title"
                textSize = 19f
                setTextColor(Color.rgb(0, 105, 92))
                setTypeface(null, android.graphics.Typeface.BOLD)
            }

            val content = TextView(this).apply {
                text = body
                textSize = 15f
                setTextColor(Color.rgb(55, 71, 79))
                setLineSpacing(5f, 1f)
                setPadding(0, 12.dp(), 0, 0)
            }

            card.addView(heading)
            card.addView(content)

            sectionsContainer.addView(
                card,
                LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                ).apply {
                    setMargins(0, 0, 0, 14.dp())
                }
            )
        }
    }

    private fun speakAboutUs() {
        if (!speechReady) return

        if (currentButton === readButton && textToSpeech?.isSpeaking == true) {
            stopSpeaking()
            return
        }

        stopSpeaking()
        currentButton = readButton
        readButton.text = "⏹️  শোনা বন্ধ করুন"

        val fullText = buildString {
            append("আমিরপুর প্রগতি যুব সংঘ। ")
            append(intro)

            sections.forEach { (title, body) ->
                append("। ")
                append(title)
                append("। ")
                append(body)
            }

            append("। ঐক্য, সেবা, উন্নয়ন, মানবিকতা। ")
            append("মানুষের জন্য, এলাকার জন্য, ভবিষ্যতের জন্য।")
        }

        textToSpeech?.speak(
            fullText,
            TextToSpeech.QUEUE_FLUSH,
            null,
            "about_us"
        )
    }

    private fun stopSpeaking() {
        textToSpeech?.stop()
        currentButton?.text = "🔊  আমাদের সম্পর্কে শুনুন"
        currentButton = null
    }

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            val result = textToSpeech?.setLanguage(Locale("bn", "BD"))
            speechReady = result != TextToSpeech.LANG_MISSING_DATA &&
                    result != TextToSpeech.LANG_NOT_SUPPORTED
            textToSpeech?.setSpeechRate(0.85f)
            textToSpeech?.setPitch(1.0f)
        } else {
            speechReady = false
        }
    }

    override fun onDestroy() {
        stopSpeaking()
        textToSpeech?.shutdown()
        textToSpeech = null
        super.onDestroy()
    }

    private fun roundedBackground(
        color: Int,
        radius: Float
    ): android.graphics.drawable.GradientDrawable {
        return android.graphics.drawable.GradientDrawable().apply {
            shape = android.graphics.drawable.GradientDrawable.RECTANGLE
            setColor(color)
            cornerRadius = radius * resources.displayMetrics.density
        }
    }

    private fun Int.dp(): Int =
        (this * resources.displayMetrics.density).toInt()
}
