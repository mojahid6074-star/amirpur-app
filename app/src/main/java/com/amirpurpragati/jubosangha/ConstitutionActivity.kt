package com.amirpurpragati.jubosangha

import android.app.Activity
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.speech.tts.TextToSpeech
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.WindowManager
import android.view.animation.AccelerateDecelerateInterpolator
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import java.util.Locale
import kotlin.math.abs

class ConstitutionActivity : Activity(), TextToSpeech.OnInitListener {

    private lateinit var bookHost: FrameLayout
    private lateinit var tts: TextToSpeech

    private var ttsReady = false
    private var isReading = false
    private var pageAnimating = false
    private var currentPage = -1

    private var downX = 0f
    private var downY = 0f

    private var speakButton: TextView? = null
    private var pageCounter: TextView? = null

    private data class Chapter(
        val title: String,
        val subtitle: String,
        val sections: List<Pair<String, String>>
    )

    private val chapters = listOf(

        Chapter("প্রথম অধ্যায়", "পরিচিতি ও সাধারণ বিষয়", listOf(
            "ধারা ১: সংগঠনের নাম" to "এই সংগঠনের নাম “আমিরপুর প্রগতি যুব সংঘ”।",
            "ধারা ২: সংগঠনের ঠিকানা" to "গ্রাম: আমিরপুর। ডাকঘর: বগুলার চক,  উপজেলা: পাইকগাছা। জেলা: খুলনা। বাংলাদেশ।  বর্তমান অবস্থান জননী সুপার মার্কেট ",
            "ধারা ৩: সংগঠনের প্রকৃতি" to "এটি একটি সামাজিক, স্বেচ্ছাসেবী, অরাজনৈতিক ও অলাভজনক সংগঠন হিসেবে পরিচালিত হবে। সংগঠন মানবকল্যাণ, সামাজিক উন্নয়ন ও যুবসমাজের ইতিবাচক কর্মকাণ্ডে কাজ করবে। সংগঠনের কোনো কার্যক্রম ব্যক্তিগত লাভের উদ্দেশ্যে পরিচালিত হবে না।",
            "ধারা ৪: সংগঠনের মূলমন্ত্র" to "সংগঠনের মূলমন্ত্র: ঐক্য • সেবা • উন্নয়ন।",
            "ধারা ৫: সংগঠনের কার্যপরিধি" to "প্রাথমিকভাবে আমিরপুর এলাকায় কার্যক্রম পরিচালিত হবে। প্রয়োজন ও সাধারণ সভার সিদ্ধান্ত অনুযায়ী কার্যপরিধি সম্প্রসারণ করা যাবে।"
        )),

        Chapter("দ্বিতীয় অধ্যায়", "লক্ষ্য ও উদ্দেশ্য", listOf(
            "ধারা ৬: প্রধান লক্ষ্য" to "একটি শিক্ষিত, সচেতন, মানবিক, ঐক্যবদ্ধ ও উন্নত সমাজ গঠনে ভূমিকা রাখা।",
            "ধারা ৭: বিশেষ উদ্দেশ্য" to "১. এলাকার যুবসমাজকে ভালো ও গঠনমূলক কাজে সম্পৃক্ত করা।\n২. শিক্ষার প্রসার ও শিক্ষার্থীদের উৎসাহিত করা।\n৩. দরিদ্র ও অসহায় মানুষের পাশে দাঁড়ানো।\n৪. মাদক, বাল্যবিবাহ, কুসংস্কার ও সামাজিক অপরাধ সম্পর্কে সচেতনতা তৈরি করা।\n৫. খেলাধুলা, সাংস্কৃতিক অনুষ্ঠান ও বিনোদনমূলক কার্যক্রম আয়োজন করা।\n৬. বৃক্ষরোপণ ও পরিবেশ সংরক্ষণে কাজ করা।\n৭. রক্তদানে উৎসাহিত করা এবং জরুরি মানবিক সহায়তা প্রদান করা।\n৮. প্রাকৃতিক দুর্যোগে স্বেচ্ছাসেবী কার্যক্রম পরিচালনা করা।\n৯. ধর্মীয় ও সামাজিক সম্প্রীতি বজায় রাখা।\n১০. এলাকার উন্নয়নমূলক কাজে সহযোগিতা করা।\n১১. যুবকদের নেতৃত্ব, দক্ষতা ও সামাজিক দায়িত্ববোধ বৃদ্ধি করা।\n১২. অসহায় ও সুবিধাবঞ্চিত মানুষের কল্যাণে কাজ করা।"
        )),

        Chapter("তৃতীয় অধ্যায়", "সদস্যপদ", listOf(
            "ধারা ৮: সদস্য হওয়ার যোগ্যতা" to "১. সংগঠনের সদস্য হওয়ার বয়সসীমা ১৫ থেকে ৪০ বছর।\n২. সংগঠনের লক্ষ্য ও উদ্দেশ্যের প্রতি শ্রদ্ধাশীল হতে হবে।\n৩. সৎ, শৃঙ্খলাপরায়ণ ও সহযোগিতামূলক মনোভাব থাকতে হবে।\n৪. গঠনতন্ত্র মেনে চলার অঙ্গীকার করতে হবে।\n৫. নির্ধারিত আবেদন ও অনুমোদন প্রক্রিয়া সম্পন্ন করতে হবে।",
            "ধারা ৯: সদস্যের ধরন" to "১. সাধারণ সদস্য।\n২. প্রতিষ্ঠাতা সদস্য।\n৩. কার্যনির্বাহী সদস্য।\n৪. উপদেষ্টা সদস্য।\n৫. সম্মানিত সদস্য।\n৬. আজীবন সদস্য (প্রযোজ্য হলে)।",
            "ধারা ১০: সদস্যপদ গ্রহণ" to "১. নির্ধারিত আবেদনপত্র পূরণ করতে হবে।\n২. কার্যনির্বাহী কমিটির অনুমোদন নিতে হবে।\n৩. সদস্য ভর্তি ফি নেই।\n৪. সদস্য তালিকায় নাম অন্তর্ভুক্ত করতে হবে।",
            "ধারা ১১: সদস্যদের অধিকার" to "১. সংগঠনের সভায় অংশগ্রহণ করা।\n২. মতামত ও প্রস্তাব উপস্থাপন করা।\n৩. সংগঠনের কার্যক্রম সম্পর্কে জানার অধিকার।\n৪. যোগ্যতা ও নিয়ম অনুযায়ী নির্বাচনে ভোট দেওয়া।\n৫. যোগ্যতা ও নিয়ম অনুযায়ী নির্বাচনে প্রার্থী হওয়া।\n৬. সংগঠনের অনুমোদিত সুযোগ-সুবিধা গ্রহণ করা।",
            "ধারা ১২: সদস্যদের দায়িত্ব" to "১. গঠনতন্ত্র মেনে চলা।\n২. সংগঠনের সুনাম ও শৃঙ্খলা রক্ষা করা।\n৩. নির্ধারিত মাসিক চাঁদা প্রদান করা।\n৪. সভা ও কার্যক্রমে অংশগ্রহণ করা।\n৫. সংগঠনের সম্পদ ও অর্থের সঠিক ব্যবহার নিশ্চিত করতে সহযোগিতা করা।\n৬. অন্য সদস্যদের সঙ্গে সম্মানজনক আচরণ করা।",
            "ধারা ১৩: মাসিক চাঁদা" to "প্রত্যেক সাধারণ সদস্যের মাসিক চাঁদা ৫০ (পঞ্চাশ) টাকা নির্ধারিত থাকবে। সাধারণ সভার সিদ্ধান্ত অনুযায়ী ভবিষ্যতে চাঁদার পরিমাণ পরিবর্তন করা যাবে।",
            "ধারা ১৪: সদস্যপদ স্থগিত বা বাতিল" to "১. গঠনতন্ত্র গুরুতরভাবে লঙ্ঘন করলে।\n২. সংগঠনের অর্থ আত্মসাৎ বা অপব্যবহার করলে।\n৩. সংগঠনের স্বার্থবিরোধী গুরুতর কাজ করলে।\n৪. আত্মপক্ষ সমর্থনের সুযোগ ও ন্যায্য তদন্ত ছাড়া কোনো সদস্যের সদস্যপদ বাতিল করা যাবে না।\n৫. সদস্য নিজে লিখিতভাবে পদত্যাগ করতে পারবেন।"
        )),

        Chapter("চতুর্থ অধ্যায়", "সাংগঠনিক কাঠামো", listOf(
            "ধারা ১৫: সংগঠনের কাঠামো" to "সংগঠন পরিচালনার জন্য থাকবে— ১. সাধারণ পরিষদ। ২. কার্যনির্বাহী কমিটি। ৩. উপদেষ্টা পরিষদ। ৪. প্রয়োজনে বিভিন্ন উপকমিটি।",
            "ধারা ১৬: সাধারণ পরিষদ" to "সকল বৈধ সাধারণ সদস্য নিয়ে সাধারণ পরিষদ গঠিত হবে। সাধারণ পরিষদের কাজ: ১. গুরুত্বপূর্ণ নীতিগত সিদ্ধান্ত গ্রহণ। ২. কার্যনির্বাহী কমিটি নির্বাচন বা অনুমোদন। ৩. বার্ষিক প্রতিবেদন পর্যালোচনা। ৪. আয়-ব্যয়ের হিসাব পর্যালোচনা। ৫. গঠনতন্ত্র সংশোধনের প্রস্তাব বিবেচনা।",
            "ধারা ১৭: কার্যনির্বাহী কমিটি" to "সংগঠনের দৈনন্দিন কার্যক্রম পরিচালনার জন্য ১১ (এগারো) সদস্যবিশিষ্ট কার্যনির্বাহী কমিটি থাকবে। প্রস্তাবিত পদসমূহ: ১. সভাপতি। ২. সহ-সভাপতি। ৩. সাধারণ সম্পাদক। ৪. যুগ্ম সাধারণ সম্পাদক। ৫. সাংগঠনিক সম্পাদক। ৬. সহ-সাংগঠনিক সম্পাদক। ৭. অর্থ সম্পাদক। ৮. দপ্তর সম্পাদক। ৯. প্রচার সম্পাদক। ১০. ক্রীড়া/সাংস্কৃতিক বা সমাজকল্যাণ সম্পাদক (সাধারণ সভার সিদ্ধান্ত অনুযায়ী পদ বণ্টন)। ১১. কার্যনির্বাহী সদস্য। পদবণ্টন ও দায়িত্ব সাধারণ সভায় অনুমোদিত হবে।",
            "ধারা ১৮: উপদেষ্টা পরিষদ" to "সংগঠনের অভিজ্ঞ, সম্মানিত ও সমাজসেবামূলক কাজে আগ্রহী ব্যক্তিদের নিয়ে উপদেষ্টা পরিষদ গঠন করা যাবে। তাঁরা সংগঠনকে পরামর্শ ও দিকনির্দেশনা দেবেন। উপদেষ্টাদের নাম সংগঠনের অনুমোদিত তালিকা অনুযায়ী সংযোজন করা হবে।"
        )),

        Chapter("পঞ্চম অধ্যায়", "পদাধিকারীদের দায়িত্ব", listOf(
            "ধারা ১৯: সভাপতির দায়িত্ব" to "১. সংগঠনের প্রধান হিসেবে দায়িত্ব পালন। ২. সভায় সভাপতিত্ব করা। ৩. সংগঠনের নীতিগত শৃঙ্খলা বজায় রাখা। ৪. গুরুত্বপূর্ণ সিদ্ধান্ত বাস্তবায়নে নেতৃত্ব দেওয়া।",
            "ধারা ২০: সহ-সভাপতির দায়িত্ব" to "সভাপতির অনুপস্থিতিতে তাঁর দায়িত্ব পালন করা এবং সভাপতিকে সহযোগিতা করা।",
            "ধারা ২১: সাধারণ সম্পাদকের দায়িত্ব" to "১. সংগঠনের প্রশাসনিক কার্যক্রম পরিচালনা। ২. সভা আহ্বান ও কার্যবিবরণী সংরক্ষণ। ৩. সিদ্ধান্ত বাস্তবায়ন পর্যবেক্ষণ। ৪. বার্ষিক প্রতিবেদন প্রস্তুত করা।",
            "ধারা ২২: যুগ্ম সাধারণ সম্পাদকের দায়িত্ব" to "সাধারণ সম্পাদককে সহযোগিতা করা এবং তাঁর অনুপস্থিতিতে নির্ধারিত দায়িত্ব পালন করা।",
            "ধারা ২৩: সাংগঠনিক সম্পাদকের দায়িত্ব" to "সদস্য সংগ্রহ, সদস্যদের সঙ্গে যোগাযোগ এবং সংগঠনের সাংগঠনিক কার্যক্রম পরিচালনা করা।",
            "ধারা ২৪: অর্থ সম্পাদকের দায়িত্ব" to "১. সংগঠনের আয়-ব্যয়ের হিসাব সংরক্ষণ। ২. রসিদ ও ভাউচার সংরক্ষণ। ৩. নিয়মিত আর্থিক প্রতিবেদন তৈরি। ৪. অনুমোদিত পদ্ধতিতে অর্থ জমা ও ব্যয় করা।",
            "ধারা ২৫: দপ্তর সম্পাদকের দায়িত্ব" to "সংগঠনের নথিপত্র, সদস্য তালিকা, সভার কার্যবিবরণী ও দাপ্তরিক কাগজপত্র সংরক্ষণ করা।",
            "ধারা ২৬: প্রচার সম্পাদকের দায়িত্ব" to "সংগঠনের অনুমোদিত কার্যক্রম, বিজ্ঞপ্তি ও প্রচারমূলক তথ্য প্রকাশ করা।",
            "ধারা ২৭: অন্যান্য সম্পাদকদের দায়িত্ব" to "নিজ নিজ বিভাগের কার্যক্রম পরিকল্পনা, বাস্তবায়ন ও প্রতিবেদন উপস্থাপন করা।"
        )),

        Chapter("ষষ্ঠ অধ্যায়", "নির্বাচন ও কমিটির মেয়াদ", listOf(
            "ধারা ২৮: কমিটি গঠন" to "সাধারণ পরিষদের সিদ্ধান্ত ও নির্ধারিত নির্বাচন পদ্ধতির মাধ্যমে কার্যনির্বাহী কমিটি গঠন করা হবে।",
            "ধারা ২৯: নির্বাচনের নিয়ম" to "১. নির্বাচন নিরপেক্ষ ও স্বচ্ছ হতে হবে। ২. ভোটার তালিকা আগে প্রকাশ করতে হবে। ৩. যোগ্য সদস্যরা সরাসরি ভোট দিতে পারবেন। ৪. প্রয়োজনে নির্বাচন পরিচালনার জন্য নির্বাচন কমিশন গঠন করা হবে। ৫. নির্বাচনের ফলাফল লিখিতভাবে সংরক্ষণ করতে হবে।",
            "ধারা ৩০: কমিটির মেয়াদ" to "কার্যনির্বাহী কমিটির মেয়াদ ২ (দুই) বছর হবে।",
            "ধারা ৩১: পদ শূন্য হলে" to "কোনো পদ শূন্য হলে কার্যনির্বাহী কমিটি সাময়িক ব্যবস্থা নিতে পারবে এবং পরবর্তী সাধারণ সভায় অনুমোদন নিতে হবে।"
        )),

        Chapter("সপ্তম অধ্যায়", "সভা ও সিদ্ধান্ত", listOf(
            "ধারা ৩২: সাধারণ সভা" to "প্রতি মাসে অন্তত একটি সাধারণ সভা অনুষ্ঠিত হবে। প্রয়োজন অনুযায়ী অতিরিক্ত সভা আহ্বান করা যাবে।",
            "ধারা ৩৩: কার্যনির্বাহী সভা" to "কার্যনির্বাহী কমিটির কাজ পরিচালনার জন্য নিয়মিত সভা অনুষ্ঠিত হবে।",
            "ধারা ৩৪: জরুরি সভা" to "বিশেষ প্রয়োজনে সভাপতি বা সাধারণ সম্পাদক জরুরি সভা আহ্বান করতে পারবেন।",
            "ধারা ৩৫: সভার নোটিশ" to "সভায় আলোচ্য বিষয়, তারিখ, সময় ও স্থান উল্লেখ করে সদস্যদের জানাতে হবে।",
            "ধারা ৩৬: সিদ্ধান্ত গ্রহণ" to "সম্ভব হলে আলোচনার মাধ্যমে ঐকমত্যে সিদ্ধান্ত নেওয়া হবে। ঐকমত্য না হলে নির্ধারিত ভোট পদ্ধতি অনুসরণ করা হবে।",
            "ধারা ৩৭: কার্যবিবরণী" to "প্রত্যেক সভার সিদ্ধান্ত লিখিতভাবে সংরক্ষণ করতে হবে।"
        )),

        Chapter("অষ্টম অধ্যায়", "আর্থিক ব্যবস্থাপনা", listOf(
            "ধারা ৩৮: সংগঠনের আয়ের উৎস" to "১. সদস্যদের মাসিক চাঁদা। ২. অনুমোদিত অনুদান। ৩. শুভাকাঙ্ক্ষীদের স্বেচ্ছা অনুদান। ৪. বৈধ ও অনুমোদিত সামাজিক উদ্যোগ থেকে প্রাপ্ত অর্থ। ৫. অন্যান্য বৈধ উৎস।",
            "ধারা ৩৯: অর্থ সংরক্ষণ" to "সংগঠনের অর্থ অনুমোদিত ব্যাংক বা আর্থিক হিসাবে সংরক্ষণ করা হবে। অর্থ ব্যবহারের জন্য অনুমোদিত স্বাক্ষরকারী নির্ধারণ করতে হবে।",
            "ধারা ৪০: ব্যয়ের নিয়ম" to "১. সংগঠনের উদ্দেশ্য অনুযায়ী অর্থ ব্যয় করতে হবে। ২. প্রতিটি ব্যয়ের প্রমাণ সংরক্ষণ করতে হবে। ৩. অনুমোদন ছাড়া ব্যক্তিগত কাজে সংগঠনের অর্থ ব্যবহার করা যাবে না।",
            "ধারা ৪১: হিসাব নিরীক্ষা" to "প্রতি অর্থবছরে আয়-ব্যয়ের হিসাব পর্যালোচনা বা নিরীক্ষা করতে হবে এবং সাধারণ সভায় উপস্থাপন করতে হবে।",
            "ধারা ৪২: আর্থিক স্বচ্ছতা" to "সদস্যদের জন্য সংগঠনের অনুমোদিত আর্থিক প্রতিবেদন দেখার ব্যবস্থা থাকবে।"
        )),

        Chapter("নবম অধ্যায়", "সংগঠনের কার্যক্রম", listOf(
            "ধারা ৪৩: শিক্ষামূলক কার্যক্রম" to "শিক্ষা সহায়তা, সচেতনতামূলক সভা, শিক্ষার্থীদের উৎসাহ প্রদান ও পাঠচক্র আয়োজন করা।",
            "ধারা ৪৪: ক্রীড়া কার্যক্রম" to "ফুটবল, ক্রিকেট, ব্যাডমিন্টনসহ বিভিন্ন খেলাধুলার আয়োজন করা।",
            "ধারা ৪৫: সাংস্কৃতিক কার্যক্রম" to "সাংস্কৃতিক অনুষ্ঠান, প্রতিযোগিতা ও প্রতিভা বিকাশমূলক কর্মসূচি পরিচালনা করা।",
            "ধারা ৪৬: সমাজসেবামূলক কার্যক্রম" to "দরিদ্রদের সহায়তা, পরিচ্ছন্নতা অভিযান, বৃক্ষরোপণ ও জনসচেতনতামূলক কার্যক্রম পরিচালনা করা।",
            "ধারা ৪৭: দুর্যোগকালীন স্বেচ্ছাসেবা" to "বন্যা, ঘূর্ণিঝড় ও অন্যান্য দুর্যোগে সামর্থ্য অনুযায়ী স্বেচ্ছাসেবী সহায়তা প্রদান করা।",
            "ধারা ৪৮: ধর্মীয় ও সামাজিক সম্প্রীতি" to "ধর্মীয় ও সামাজিক সম্প্রীতি বজায় রেখে অনুমোদিত অনুষ্ঠান, মাহফিল ও মানবিক কার্যক্রম পরিচালনা করা।"
        )),

        Chapter("দশম অধ্যায়", "শৃঙ্খলা ও আচরণবিধি", listOf(
            "ধারা ৪৯: সদস্যদের আচরণ" to "সকল সদস্যকে পরস্পরের প্রতি সম্মান, সহনশীলতা ও সৌজন্য বজায় রাখতে হবে।",
            "ধারা ৫০: নিষিদ্ধ কার্যক্রম" to "১. সংগঠনের নামে ব্যক্তিগত সুবিধা গ্রহণ। ২. অনুমতি ছাড়া সংগঠনের অর্থ ব্যবহার। ৩. সংগঠনের নামে মিথ্যা প্রচার। ৪. সদস্যদের মধ্যে ইচ্ছাকৃত বিশৃঙ্খলা সৃষ্টি। ৫. সংগঠনের সম্পদ নষ্ট বা আত্মসাৎ। ৬. আইনবিরোধী বা সংগঠনের উদ্দেশ্যের পরিপন্থী কাজ।",
            "ধারা ৫১: অভিযোগ ও তদন্ত" to "কোনো সদস্যের বিরুদ্ধে অভিযোগ উঠলে নিরপেক্ষভাবে তদন্ত করতে হবে এবং তাঁকে বক্তব্য দেওয়ার সুযোগ দিতে হবে।",
            "ধারা ৫২: শাস্তিমূলক ব্যবস্থা" to "অভিযোগের গুরুত্ব অনুযায়ী সতর্কীকরণ, সাময়িক স্থগিতাদেশ বা সদস্যপদ বাতিলের সিদ্ধান্ত নেওয়া যেতে পারে। সিদ্ধান্ত গঠনতন্ত্র অনুযায়ী হতে হবে।"
        )),

        Chapter("একাদশ অধ্যায়", "পদত্যাগ ও দায়িত্ব হস্তান্তর", listOf(
            "ধারা ৫৩: পদত্যাগ" to "কোনো পদাধিকারী লিখিতভাবে পদত্যাগ করতে পারবেন।",
            "ধারা ৫৪: দায়িত্ব হস্তান্তর" to "পদত্যাগ বা মেয়াদ শেষ হলে সংগঠনের অর্থ, নথি, সম্পদ ও দায়িত্ব যথাযথভাবে হস্তান্তর করতে হবে।"
        )),

        Chapter("দ্বাদশ অধ্যায়", "গঠনতন্ত্র সংশোধন", listOf(
            "ধারা ৫৫: সংশোধনের প্রস্তাব" to "সংগঠনের প্রয়োজন অনুযায়ী কোনো সদস্য বা কার্যনির্বাহী কমিটি সংশোধনের প্রস্তাব দিতে পারবে।",
            "ধারা ৫৬: সংশোধনের অনুমোদন" to "সাধারণ সভায় নির্ধারিত নোটিশ, আলোচনা ও অনুমোদন পদ্ধতি অনুসরণ করে গঠনতন্ত্র সংশোধন করা যাবে।"
        )),

        Chapter("ত্রয়োদশ অধ্যায়", "সংগঠন বিলুপ্তি", listOf(
            "ধারা ৫৭: বিলুপ্তির সিদ্ধান্ত" to "বিশেষ পরিস্থিতিতে সাধারণ পরিষদের নির্ধারিত সংখ্যাগরিষ্ঠ সিদ্ধান্তে সংগঠন বিলুপ্তির বিষয় বিবেচনা করা যাবে।",
            "ধারা ৫৮: সম্পদ ও দায় নিষ্পত্তি" to "বিলুপ্তির সময় সংগঠনের ঋণ ও দায় নিষ্পত্তি করে অবশিষ্ট সম্পদ কোনো সদস্যের ব্যক্তিগত সম্পত্তি হিসেবে বণ্টন করা যাবে না। প্রযোজ্য আইন ও সাধারণ সভার অনুমোদিত সিদ্ধান্ত অনুসরণ করতে হবে।"
        )),

        Chapter("চতুর্দশ অধ্যায়", "বিবিধ", listOf(
            "ধারা ৫৯: লোগো ও পরিচিতি" to "সংগঠনের অনুমোদিত লোগো, নাম, সিল ও পরিচিতি সংগঠনের সম্পদ হিসেবে বিবেচিত হবে।",
            "ধারা ৬০: নথিপত্র সংরক্ষণ" to "সদস্য নিবন্ধন, সভার কার্যবিবরণী, আর্থিক হিসাব, সিদ্ধান্ত ও অন্যান্য গুরুত্বপূর্ণ নথি সংরক্ষণ করতে হবে।",
            "ধারা ৬১: ডিজিটাল যোগাযোগ" to "সংগঠনের অনুমোদিত অনলাইন গ্রুপ, পেজ বা ডিজিটাল মাধ্যমে প্রকাশিত বিজ্ঞপ্তি ও সিদ্ধান্তের ক্ষেত্রে সংগঠনের নির্ধারিত নিয়ম অনুসরণ করতে হবে।",
            "ধারা ৬২: আইন ও গঠনতন্ত্র" to "সংগঠনের সব কার্যক্রম বাংলাদেশের প্রযোজ্য আইন ও এই গঠনতন্ত্র অনুসারে পরিচালিত হবে।",
            "ধারা ৬৩: চূড়ান্ত ব্যাখ্যা" to "গঠনতন্ত্রের কোনো ধারার ব্যাখ্যা নিয়ে মতবিরোধ হলে সাধারণ পরিষদে আলোচনা করে সিদ্ধান্ত গ্রহণ করা হবে।"
        ))
    )

    private val allSections by lazy {
        chapters.flatMap { chapter ->
            chapter.sections.map { Triple(chapter, it.first, it.second) }
        }
    }

    private data class BookPage(
        val chapter: Chapter,
        val sections: List<Triple<Chapter, String, String>>
    )

    private val bookPages: List<BookPage> by lazy { makePages() }

    private fun makePages(): List<BookPage> {
        val result = mutableListOf<BookPage>()
        var bucket = mutableListOf<Triple<Chapter, String, String>>()
        var weight = 0
        var activeChapter: Chapter? = null

        val target = 920

        for (item in allSections) {
            val itemWeight = item.second.length + item.third.length + 65
            val chapterChanged = activeChapter != null && activeChapter != item.first

            if (bucket.isNotEmpty() &&
                (weight + itemWeight > target || chapterChanged)
            ) {
                result += BookPage(bucket.first().first, bucket.toList())
                bucket = mutableListOf()
                weight = 0
            }

            bucket.add(item)
            weight += itemWeight
            activeChapter = item.first
        }

        if (bucket.isNotEmpty()) {
            result += BookPage(bucket.first().first, bucket.toList())
        }

        return result
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        window.setFlags(
            WindowManager.LayoutParams.FLAG_FULLSCREEN,
            WindowManager.LayoutParams.FLAG_FULLSCREEN
        )

        @Suppress("DEPRECATION")
        window.decorView.systemUiVisibility =
            View.SYSTEM_UI_FLAG_FULLSCREEN or
                    View.SYSTEM_UI_FLAG_HIDE_NAVIGATION or
                    View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY or
                    View.SYSTEM_UI_FLAG_LAYOUT_STABLE

        setContentView(R.layout.activity_constitution)

        bookHost = findViewById(R.id.bookHost)

        tts = TextToSpeech(this, this)

        renderPage()
    }

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            var result = tts.setLanguage(Locale("bn", "BD"))

            if (result == TextToSpeech.LANG_MISSING_DATA ||
                result == TextToSpeech.LANG_NOT_SUPPORTED
            ) {
                result = tts.setLanguage(Locale("bn"))
            }

            ttsReady =
                result != TextToSpeech.LANG_MISSING_DATA &&
                        result != TextToSpeech.LANG_NOT_SUPPORTED

            tts.setSpeechRate(0.86f)
            tts.setPitch(1.0f)
        }
    }

    private fun turnPage(direction: Int) {
        if (pageAnimating) return

        val maxPage = bookPages.size
        val target = (currentPage + direction).coerceIn(-1, maxPage)

        if (target == currentPage) return

        stopReading()
        pageAnimating = true

        val old = bookHost.getChildAt(0) ?: run {
            pageAnimating = false
            return
        }

        val forward = direction > 0

        old.pivotX = if (forward) 0f else old.width.toFloat()
        old.pivotY = old.height * 0.5f
        old.cameraDistance = 18000f * resources.displayMetrics.density

        old.animate()
            .rotationY(if (forward) -165f else 165f)
            .alpha(0.88f)
            .setDuration(360)
            .setInterpolator(AccelerateDecelerateInterpolator())
            .withEndAction {
                currentPage = target
                renderPage()

                val fresh = bookHost.getChildAt(0)

                fresh.pivotX = if (forward) fresh.width.toFloat() else 0f
                fresh.pivotY = fresh.height * 0.5f
                fresh.cameraDistance = 18000f * resources.displayMetrics.density
                fresh.rotationY = if (forward) 165f else -165f
                fresh.alpha = 0.88f

                fresh.animate()
                    .rotationY(0f)
                    .alpha(1f)
                    .setDuration(360)
                    .setInterpolator(AccelerateDecelerateInterpolator())
                    .withEndAction {
                        pageAnimating = false
                    }
                    .start()
            }
            .start()
    }

    private fun renderPage() {
        val outer = FrameLayout(this).apply {
            background = GradientDrawable(
                GradientDrawable.Orientation.LEFT_RIGHT,
                intArrayOf(
                    0xFF67451F.toInt(),
                    0xFFFFD979.toInt(),
                    0xFF765025.toInt()
                )
            ).apply {
                cornerRadius = dp(10).toFloat()
            }

            setPadding(dp(5), dp(5), dp(5), dp(5))
            elevation = dp(5).toFloat()
        }

        val paper = FrameLayout(this).apply {
            background = GradientDrawable(
                GradientDrawable.Orientation.TL_BR,
                if (currentPage == -1) {
                    intArrayOf(
                        0xFFFFF0C2.toInt(),
                        0xFFFFE3D5.toInt(),
                        0xFFE2F5F0.toInt()
                    )
                } else {
                    intArrayOf(
                        0xFFFFF9E9.toInt(),
                        0xFFFFF1D5.toInt(),
                        0xFFFFF9E9.toInt()
                    )
                }
            ).apply {
                cornerRadius = dp(7).toFloat()
                setStroke(dp(2), 0xFFD4A94D.toInt())
            }

            setPadding(dp(13), dp(12), dp(13), dp(12))
        }

        outer.addView(paper, FrameLayout.LayoutParams(-1, -1))

        if (currentPage == -1) {
            buildCover(paper)
        } else if (currentPage == bookPages.size) {
            buildFounderPage(paper)
        } else {
            buildContentPage(paper, bookPages[currentPage])
        }

        bookHost.removeAllViews()
        bookHost.addView(outer, FrameLayout.LayoutParams(-1, -1))
    }

    private fun buildCover(paper: FrameLayout) {
        val scroll = ScrollView(this).apply {
            isFillViewport = true
            overScrollMode = View.OVER_SCROLL_NEVER
            setBackgroundColor(Color.TRANSPARENT)
        }

        val content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            setPadding(dp(13), dp(13), dp(13), dp(58))
        }

        val ribbon = TextView(this).apply {
            text = "✦  সমাজসেবা • ঐক্য • উন্নয়ন  ✦"
            textSize = 14f
            gravity = Gravity.CENTER
            setTextColor(Color.WHITE)
            typeface = Typeface.create("sans-serif-black", Typeface.BOLD)
            background = rounded(0xFF6A2C91.toInt(), 22, 0xFFFFC857.toInt())
            setPadding(dp(15), dp(9), dp(15), dp(9))
        }

        content.addView(
            ribbon,
            LinearLayout.LayoutParams(-1, -2).apply {
                bottomMargin = dp(10)
            }
        )

        val logoId = findLogoResource()

        val logoPanel = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER

            background = GradientDrawable(
                GradientDrawable.Orientation.TL_BR,
                intArrayOf(
                    0xFFFF6B6B.toInt(),
                    0xFFFFA62B.toInt(),
                    0xFF36B5A0.toInt(),
                    0xFF3977D5.toInt()
                )
            ).apply {
                cornerRadius = dp(24).toFloat()
                setStroke(dp(3), 0xFFFFD166.toInt())
            }

            setPadding(dp(12), dp(12), dp(12), dp(12))
        }

        val logo = ImageView(this).apply {
            if (logoId != 0) {
                setImageResource(logoId)
            } else {
                setImageResource(android.R.drawable.ic_menu_gallery)
            }

            scaleType = ImageView.ScaleType.FIT_CENTER
            background = rounded(Color.WHITE, 18, 0xFFFFD166.toInt())
            setPadding(dp(8), dp(8), dp(8), dp(8))
        }

        logoPanel.addView(logo, LinearLayout.LayoutParams(dp(112), dp(112)))

        content.addView(
            logoPanel,
            LinearLayout.LayoutParams(-1, -2).apply {
                bottomMargin = dp(12)
            }
        )

        val name = TextView(this).apply {
            text = "আমিরপুর প্রগতি যুব সংঘ"
            textSize = 25f
            gravity = Gravity.CENTER
            setTextColor(0xFF123D70.toInt())
            typeface = Typeface.create("sans-serif-black", Typeface.BOLD)
            setShadowLayer(dp(2).toFloat(), 1f, 2f, 0x55FFFFFF)
        }

        content.addView(
            name,
            LinearLayout.LayoutParams(-1, -2).apply {
                bottomMargin = dp(5)
            }
        )

        val titleCard = TextView(this).apply {
            text = "গঠনতন্ত্র\nও নিয়মাবলী"
            textSize = 29f
            gravity = Gravity.CENTER
            setTextColor(Color.WHITE)
            typeface = Typeface.create("serif", Typeface.BOLD)
            setLineSpacing(dp(2).toFloat(), 1.05f)

            background = GradientDrawable(
                GradientDrawable.Orientation.LEFT_RIGHT,
                intArrayOf(
                    0xFF174EA6.toInt(),
                    0xFF7B2CBF.toInt(),
                    0xFFD63384.toInt(),
                    0xFFE85D04.toInt()
                )
            ).apply {
                cornerRadius = dp(20).toFloat()
                setStroke(dp(2), 0xFFFFD166.toInt())
            }

            setPadding(dp(10), dp(12), dp(10), dp(12))
        }

        content.addView(
            titleCard,
            LinearLayout.LayoutParams(-1, -2).apply {
                bottomMargin = dp(10)
            }
        )

        val socialCard = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            background = rounded(0xFFFFFFFF.toInt(), 18, 0xFF36A68A.toInt())
            setPadding(dp(9), dp(10), dp(9), dp(10))
        }

        val socialTitle = TextView(this).apply {
            text = "মানুষের পাশে, সমাজের কল্যাণে"
            textSize = 18f
            gravity = Gravity.CENTER
            setTextColor(0xFF087F5B.toInt())
            typeface = Typeface.create("sans-serif", Typeface.BOLD)
        }

        socialCard.addView(
            socialTitle,
            LinearLayout.LayoutParams(-1, -2).apply {
                bottomMargin = dp(8)
            }
        )

        val socialRows = listOf(
            "🤝  মানবিক সহায়তা" to 0xFFFFE2E2.toInt(),
            "🌳  বৃক্ষরোপণ ও পরিবেশ রক্ষা" to 0xFFDDF5E5.toInt(),
            "📚  শিক্ষা ও সচেতনতা" to 0xFFDDEBFF.toInt(),
            "🩸  স্বেচ্ছায় রক্তদান" to 0xFFFFE8C7.toInt(),
            "🧹  পরিচ্ছন্নতা ও সমাজ উন্নয়ন" to 0xFFF0DFFF.toInt()
        )

        socialRows.forEach { (label, tint) ->
            val row = TextView(this).apply {
                text = label
                textSize = 15f
                gravity = Gravity.CENTER
                setTextColor(0xFF26354A.toInt())
                typeface = Typeface.create("sans-serif-medium", Typeface.BOLD)
                background = rounded(tint, 12, 0x22FFFFFF)
                setPadding(dp(7), dp(7), dp(7), dp(7))
            }

            socialCard.addView(
                row,
                LinearLayout.LayoutParams(-1, -2).apply {
                    bottomMargin = dp(5)
                }
            )
        }

        content.addView(
            socialCard,
            LinearLayout.LayoutParams(-1, -2).apply {
                bottomMargin = dp(10)
            }
        )

        val details = TextView(this).apply {
            text = "প্রতিষ্ঠা: ১ এপ্রিল ২০২৪\nপ্রতিষ্ঠাতা: মোঃ মুজাহিদ হোসেন টুটুল"
            textSize = 15f
            gravity = Gravity.CENTER
            setTextColor(0xFF5B2C6F.toInt())
            typeface = Typeface.create("sans-serif", Typeface.BOLD)
            background = rounded(0xFFFFF4D6.toInt(), 15, 0xFFFFB703.toInt())
            setPadding(dp(10), dp(9), dp(10), dp(9))
        }

        content.addView(
            details,
            LinearLayout.LayoutParams(-1, -2).apply {
                bottomMargin = dp(10)
            }
        )

        val motto = TextView(this).apply {
            text = "ঐক্য  •  সেবা  •  উন্নয়ন"
            textSize = 19f
            gravity = Gravity.CENTER
            setTextColor(0xFFB4235A.toInt())
            typeface = Typeface.create("serif", Typeface.BOLD_ITALIC)
        }

        content.addView(
            motto,
            LinearLayout.LayoutParams(-1, -2).apply {
                bottomMargin = dp(8)
            }
        )

        val hint = TextView(this).apply {
            text = "পাতা উল্টাতে বাম দিকে সোয়াইপ করুন  ⇠"
            textSize = 13f
            gravity = Gravity.CENTER
            setTextColor(0xFF244B68.toInt())
            typeface = Typeface.DEFAULT_BOLD
        }

        content.addView(hint, LinearLayout.LayoutParams(-1, -2))

        scroll.addView(content)

        paper.addView(scroll, FrameLayout.LayoutParams(-1, -1))

        addPageChrome(paper, "প্রচ্ছদ", false)
    }


    private fun buildFounderPage(paper: FrameLayout) {

        paper.removeAllViews()

        val ctx = paper.context
        val density = resources.displayMetrics.density
        fun dp(value: Int): Int = (value * density).toInt()

        paper.setBackgroundColor(android.graphics.Color.rgb(250, 247, 235))

        // ক্লাবের লোগো ওয়াটারমার্ক
        val watermarkId = resources.getIdentifier(
            "club_logo", "drawable", packageName
        )

        if (watermarkId != 0) {
            val watermark = android.widget.ImageView(ctx)
            watermark.setImageResource(watermarkId)
            watermark.alpha = 0.07f
            watermark.scaleType =
                android.widget.ImageView.ScaleType.FIT_CENTER

            paper.addView(
                watermark,
                FrameLayout.LayoutParams(
                    dp(260), dp(260),
                    android.view.Gravity.CENTER
                )
            )
        }

        // মূল পেজ
        val scroll = android.widget.ScrollView(ctx)
        scroll.isFillViewport = true

        val content = android.widget.LinearLayout(ctx)
        content.orientation =
            android.widget.LinearLayout.VERTICAL
        content.gravity = android.view.Gravity.CENTER_HORIZONTAL
        content.setPadding(dp(20), dp(16), dp(20), dp(65))

        scroll.addView(content)

        paper.addView(
            scroll,
            FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.MATCH_PARENT
            )
        )

        val green = android.graphics.Color.rgb(20, 92, 49)
        val gold = android.graphics.Color.rgb(190, 145, 35)
        val black = android.graphics.Color.rgb(35, 35, 35)

        fun addText(
            value: String,
            size: Float,
            color: Int,
            bold: Boolean = false,
            gravity: Int = android.view.Gravity.START
        ) {
            val tv = android.widget.TextView(ctx)
            tv.text = value
            tv.textSize = size
            tv.setTextColor(color)
            tv.gravity = gravity
            tv.setLineSpacing(dp(3).toFloat(), 1f)
            tv.typeface = if (bold)
                android.graphics.Typeface.DEFAULT_BOLD
            else
                android.graphics.Typeface.DEFAULT
            content.addView(
                tv,
                android.widget.LinearLayout.LayoutParams(
                    android.view.ViewGroup.LayoutParams.MATCH_PARENT,
                    android.view.ViewGroup.LayoutParams.WRAP_CONTENT
                ).apply {
                    bottomMargin = dp(10)
                }
            )
        }

        // শিরোনাম
        addText(
            "প্রতিষ্ঠাতার পরিচিতি",
            23f, green, true,
            android.view.Gravity.CENTER
        )

        // প্রতিষ্ঠাতার ছবি
        val photoId = resources.getIdentifier(
            "mujahid_tutul", "drawable", packageName
        )

        if (photoId != 0) {
            val photo = android.widget.ImageView(ctx)
            photo.setImageResource(photoId)
            photo.scaleType =
                android.widget.ImageView.ScaleType.CENTER_CROP

            val photoParams =
                android.widget.LinearLayout.LayoutParams(
                    dp(145), dp(165)
                )
            photoParams.gravity = android.view.Gravity.CENTER
            photoParams.bottomMargin = dp(10)

            content.addView(photo, photoParams)
        }

        // প্রতিষ্ঠাতার নাম
        addText(
            "মোঃ মুজাহিদ হোসেন (টুটুল)",
            22f, green, true,
            android.view.Gravity.CENTER
        )

        addText(
            "জন্ম: ১০ নভেম্বর ১৯৯৮ | জন্মস্থান: বগুলার চক, পাইকগাছা, খুলনা",
            13f, black, false,
            android.view.Gravity.CENTER
        )

        addText(
            "জীবনবৃত্তান্ত",
            17f, green, true
        )

        addText(
            "মোঃ মুজাহিদ হোসেন, যিনি টুটুল নামে পরিচিত, " +
                    "একজন সমাজসচেতন ও সৃজনশীল মানুষ। তাঁর পিতার নাম " +
                    "নজরুল গাজী এবং মাতার নাম আসমা বেগম। তাঁর স্থায়ী " +
                    "ঠিকানা বগুলার চক, আমিরপুর, পাইকগাছা, খুলনা। " +
                    "ছোটবেলা থেকেই তিনি এলাকার যুবসমাজের ইতিবাচক " +
                    "পরিবর্তন ও সামাজিক উন্নয়ন নিয়ে চিন্তাভাবনা করে আসছেন।",
            14f, black
        )

        addText(
            "শিক্ষাজীবন",
            17f, green, true
        )

        addText(
            "তিনি বগুলার চক সরকারি প্রাথমিক বিদ্যালয় থেকে " +
                    "পঞ্চম শ্রেণি সম্পন্ন করেন। এরপর বগুলার চক " +
                    "এ.কে.পি.কে.এম.এম. মাধ্যমিক বিদ্যালয় থেকে মাধ্যমিক " +
                    "শিক্ষা সম্পন্ন করেন। উচ্চশিক্ষার জন্য ঢাকায় এসে " +
                    "মোহাম্মদপুর কেন্দ্রীয় কলেজ থেকে উচ্চমাধ্যমিক " +
                    "শিক্ষা সম্পন্ন করেন। বর্তমানে তিনি মোহাম্মদপুর " +
                    "স্টেট ইউনিভার্সিটিতে BSc ডিগ্রিতে অধ্যয়নরত।",
            14f, black
        )

        addText(
            "সামাজিক ও সাংগঠনিক কর্মকাণ্ড",
            17f, green, true
        )

        addText(
            "এলাকার যুবসমাজকে ঐক্যবদ্ধ করে ইতিবাচক ও " +
                    "সমাজকল্যাণমূলক কাজে সম্পৃক্ত করার উদ্দেশ্যে " +
                    "তিনি আমিরপুর প্রগতি যুব সংঘ প্রতিষ্ঠার উদ্যোগ " +
                    "গ্রহণ করেন। এছাড়া তিনি বগুলার চক মাধ্যমিক " +
                    "বিদ্যালয় অ্যালামনাই অ্যাসোসিয়েশনের তথ্য প্রচার " +
                    "ও প্রকাশনা সম্পাদকের দায়িত্ব পালন করছেন।",
            14f, black
        )

        addText(
            "নাট্য ও সাংস্কৃতিক কর্মকাণ্ড",
            17f, green, true
        )

        addText(
            "নাট্য পরিচালনার ক্ষেত্রেও তাঁর আগ্রহ রয়েছে। " +
                    "তাঁর পরিচালনায় নির্মিত উল্লেখযোগ্য নাটকগুলো হলো— " +
                    "‘জুয়ার ফাঁদ’, ‘তবু আমি থাকবো’ এবং " +
                    "‘হারিয়ে ফেলা মানুষটা’। নাটকগুলো Local Legends " +
                    "ইউটিউব চ্যানেলে প্রকাশিত হচ্ছে।",
            14f, black
        )

        addText(
            "ব্যক্তিগত জীবন ও আদর্শ",
            17f, green, true
        )

        addText(
            "ব্যক্তিগত জীবনে তিনি অবিবাহিত। তিনি বিশ্বাস করেন, " +
                    "একটি সুন্দর সমাজ গঠনে শিক্ষিত, সচেতন, ঐক্যবদ্ধ " +
                    "ও দায়িত্বশীল যুবসমাজের ভূমিকা অত্যন্ত গুরুত্বপূর্ণ। " +
                    "সংগঠনের মাধ্যমে এলাকার মানবকল্যাণ, সামাজিক " +
                    "সম্প্রীতি ও সার্বিক উন্নয়নে ভূমিকা রাখাই তাঁর লক্ষ্য।",
            14f, black
        )

        // নিচে ডান পাশে স্বাক্ষর
        val signatureId = resources.getIdentifier(
            "mujahid_signature", "drawable", packageName
        )

        if (signatureId != 0) {
            val signature = android.widget.ImageView(ctx)
            signature.setImageResource(signatureId)
            signature.scaleType =
                android.widget.ImageView.ScaleType.FIT_CENTER

            val signatureParams =
                android.widget.LinearLayout.LayoutParams(
                    dp(135), dp(55)
                )
            signatureParams.gravity = android.view.Gravity.END
            signatureParams.topMargin = dp(10)

            content.addView(signature, signatureParams)
        }

        addText(
            "মোঃ মুজাহিদ হোসেন (টুটুল)\nপ্রতিষ্ঠাতা",
            14f, green, true,
            android.view.Gravity.END
        )

        // পেজের আগের হেডার ও মাইক্রোফোন কন্ট্রোল
        addPageChrome(paper, "প্রতিষ্ঠাতার পরিচিতি", true)
    }

    private fun buildContentPage(paper: FrameLayout, page: BookPage) {
        addPageWatermark(paper)

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(14), dp(12), dp(14), dp(52))
        }

        val top = FrameLayout(this)

        val heading = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
        }

        addCoverText(
            heading,
            page.chapter.title,
            16f,
            0xFF98702E.toInt(),
            true,
            0
        )

        addCoverText(
            heading,
            page.chapter.subtitle,
            21f,
            0xFF14553A.toInt(),
            true,
            3
        )

        top.addView(
            heading,
            FrameLayout.LayoutParams(-1, -2, Gravity.CENTER)
        )

        val mic = TextView(this).apply {
            text = if (isReading) "■" else "\uD83D\uDD0A"
            textSize = 19f
            gravity = Gravity.CENTER
            setTextColor(Color.WHITE)

            background = GradientDrawable(
                GradientDrawable.Orientation.TL_BR,
                intArrayOf(
                    0xFF0A6B43.toInt(),
                    0xFF063C2A.toInt()
                )
            ).apply {
                shape = GradientDrawable.OVAL
                setStroke(dp(2), 0xFFE5C36E.toInt())
            }

            elevation = dp(4).toFloat()

            setOnClickListener {
                if (isReading) {
                    stopReading()
                    renderPage()
                } else {
                    speakCurrentPage()
                }
            }
        }

        top.addView(
            mic,
            FrameLayout.LayoutParams(
                dp(46),
                dp(46),
                Gravity.TOP or Gravity.END
            )
        )

        root.addView(top, LinearLayout.LayoutParams(-1, dp(58)))

        val divider = View(this).apply {
            background = GradientDrawable(
                GradientDrawable.Orientation.LEFT_RIGHT,
                intArrayOf(
                    0x00B78A3C,
                    0xFFD1A64C.toInt(),
                    0x00B78A3C
                )
            )
        }

        root.addView(
            divider,
            LinearLayout.LayoutParams(-1, dp(2)).apply {
                bottomMargin = dp(7)
            }
        )

        val scroll = ScrollView(this).apply {
            isFillViewport = true
            clipToPadding = false
            setPadding(0, 0, 0, dp(3))
            overScrollMode = View.OVER_SCROLL_NEVER
        }

        val textColumn = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
        }

        page.sections.forEachIndexed { index, item ->

            val block = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                setPadding(dp(9), dp(5), dp(9), dp(5))
            }

            val title = TextView(this).apply {
                text = item.second
                textSize = 16f
                setTextColor(0xFF145B40.toInt())
                typeface = Typeface.DEFAULT_BOLD
                gravity = Gravity.START
                includeFontPadding = true
            }

            block.addView(
                title,
                LinearLayout.LayoutParams(-1, -2)
            )

            val body = TextView(this).apply {
                text = item.third
                textSize = 15.2f
                setTextColor(0xFF343A32.toInt())
                gravity = Gravity.START
                textAlignment = View.TEXT_ALIGNMENT_VIEW_START
                setLineSpacing(dp(3).toFloat(), 1.06f)
                includeFontPadding = true
            }

            block.addView(
                body,
                LinearLayout.LayoutParams(-1, -2).apply {
                    topMargin = dp(3)
                }
            )

            textColumn.addView(
                block,
                LinearLayout.LayoutParams(-1, -2)
            )

            if (index != page.sections.lastIndex) {
                val rule = View(this).apply {
                    setBackgroundColor(0x44B68D4B.toInt())
                }

                textColumn.addView(
                    rule,
                    LinearLayout.LayoutParams(-1, dp(1)).apply {
                        topMargin = dp(3)
                        bottomMargin = dp(3)
                    }
                )
            }
        }

        // সংশোধন: এখানে content নয়, textColumn যোগ করতে হবে।
        scroll.addView(textColumn)

        root.addView(
            scroll,
            LinearLayout.LayoutParams(-1, 0, 1f)
        )

        paper.addView(root, -1, -1)

        addPageChrome(
            paper,
            "পৃষ্ঠা ${toBanglaDigits(currentPage + 1)} / ${toBanglaDigits(bookPages.size)}",
            true
        )
    }

    private fun addMicControl(paper: FrameLayout) {
        val mic = TextView(this).apply {
            text = if (isReading) "■" else "\uD83D\uDD0A"
            textSize = 19f
            gravity = Gravity.CENTER
            setTextColor(Color.WHITE)

            background = GradientDrawable(
                GradientDrawable.Orientation.TL_BR,
                intArrayOf(
                    0xFF0A6B43.toInt(),
                    0xFF063C2A.toInt()
                )
            ).apply {
                shape = GradientDrawable.OVAL
                setStroke(dp(2), 0xFFE5C36E.toInt())
            }

            elevation = dp(4).toFloat()

            setOnClickListener {
                if (isReading) {
                    stopReading()
                    renderPage()
                } else {
                    speakCurrentPage()
                }
            }
        }

        paper.addView(
            mic,
            FrameLayout.LayoutParams(
                dp(46),
                dp(46),
                Gravity.TOP or Gravity.END
            ).apply {
                topMargin = dp(8)
                rightMargin = dp(8)
            }
        )
    }

    private fun addPageWatermark(paper: FrameLayout) {
        val logoId = findLogoResource()

        if (logoId != 0) {
            val watermark = ImageView(this).apply {
                setImageResource(logoId)
                imageAlpha = 22
                scaleType = ImageView.ScaleType.FIT_CENTER
            }

            paper.addView(
                watermark,
                FrameLayout.LayoutParams(
                    dp(230),
                    dp(230),
                    Gravity.CENTER
                )
            )
        }
    }

    private fun addPageChrome(
        paper: FrameLayout,
        label: String,
        showMic: Boolean
    ) {
        val footer = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER

            background = GradientDrawable(
                GradientDrawable.Orientation.LEFT_RIGHT,
                intArrayOf(
                    0xFF07512F.toInt(),
                    0xFF0D713D.toInt(),
                    0xFF07512F.toInt()
                )
            ).apply {
                cornerRadius = dp(18).toFloat()
                setStroke(dp(1), 0xFFD9B45C.toInt())
            }

            setPadding(dp(14), dp(5), dp(14), dp(5))
        }

        val count = TextView(this).apply {
            text = label
            textSize = 13f
            setTextColor(0xFFFFF0C5.toInt())
            typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.CENTER
        }

        footer.addView(count)

        val hint = TextView(this).apply {
            text = "   ☝ টানুন ⇠"
            textSize = 12f
            setTextColor(0xFFFFE4A0.toInt())
            gravity = Gravity.CENTER
        }

        footer.addView(hint)

        paper.addView(
            footer,
            FrameLayout.LayoutParams(
                -2,
                dp(35),
                Gravity.BOTTOM or Gravity.CENTER_HORIZONTAL
            ).apply {
                bottomMargin = dp(7)
            }
        )

        if (currentPage >= 0) {
            val back = TextView(this).apply {
                text = "‹"
                textSize = 30f
                gravity = Gravity.CENTER
                setTextColor(0xFF15563A.toInt())
                setOnClickListener {
                    turnPage(-1)
                }
            }

            paper.addView(
                back,
                FrameLayout.LayoutParams(
                    dp(42),
                    dp(42),
                    Gravity.BOTTOM or Gravity.START
                ).apply {
                    bottomMargin = dp(2)
                }
            )
        }
    }

    private fun findLogoResource(): Int {
        val names = mutableListOf(
            "club_logo",
            "logo",
            "clublogo",
            "amirpur_logo",
            "ic_launcher"
        )

        try {
            R.drawable::class.java.fields
                .map { it.name }
                .filter {
                    it.contains("logo", true) ||
                            it.contains("club", true) ||
                            it.contains("emblem", true)
                }
                .forEach {
                    names.add(it)
                }
        } catch (_: Exception) {
        }

        return names.distinct().firstNotNullOfOrNull { name ->
            resources.getIdentifier(
                name,
                "drawable",
                packageName
            ).takeIf { it != 0 }
        } ?: 0
    }

    private fun speakCurrentPage() {
        if (!ttsReady) {
            Toast.makeText(
                this,
                "ফোনে বাংলা Text-to-Speech ভয়েস চালু/ইনস্টল করুন।",
                Toast.LENGTH_LONG
            ).show()
            return
        }

        val spoken = when (currentPage) {
            -1 -> "আমিরপুর প্রগতি যুব সংঘ। গঠনতন্ত্র ও নিয়মাবলী। প্রতিষ্ঠা ১ এপ্রিল ২০২৪।"

            bookPages.size -> "প্রতিষ্ঠাতা মোঃ মুজাহিদ হোসেন টুটুল।"

            else -> bookPages[currentPage].sections.joinToString("। ") {
                "${it.second}। ${it.third}"
            }
        }

        tts.speak(
            spoken,
            TextToSpeech.QUEUE_FLUSH,
            null,
            "constitution-page-$currentPage"
        )

        isReading = true
        renderPage()
    }

    private fun stopReading() {
        if (::tts.isInitialized) {
            tts.stop()
        }

        isReading = false
    }

    private fun addCoverText(
        parent: LinearLayout,
        value: String,
        size: Float,
        color: Int,
        bold: Boolean,
        top: Int
    ) {
        val tv = TextView(this).apply {
            text = value
            textSize = size
            setTextColor(color)
            gravity = Gravity.CENTER

            if (bold) {
                typeface = Typeface.DEFAULT_BOLD
            }

            setLineSpacing(dp(3).toFloat(), 1.08f)
            includeFontPadding = true
        }

        parent.addView(
            tv,
            LinearLayout.LayoutParams(-1, -2).apply {
                topMargin = dp(top)
            }
        )
    }

    private fun rounded(
        color: Int,
        radius: Int,
        stroke: Int
    ): GradientDrawable {
        return GradientDrawable().apply {
            setColor(color)
            cornerRadius = dp(radius).toFloat()
            setStroke(dp(1), stroke)
        }
    }

    private fun dp(value: Int): Int {
        return (value * resources.displayMetrics.density).toInt()
    }

    private fun toBanglaDigits(value: Int): String {
        return value.toString().map {
            if (it in '0'..'9') {
                ('০'.code + (it - '0')).toChar()
            } else {
                it
            }
        }.joinToString("")
    }

    override fun dispatchTouchEvent(ev: MotionEvent): Boolean {
        when (ev.action) {
            MotionEvent.ACTION_DOWN -> {
                downX = ev.x
                downY = ev.y
            }

            MotionEvent.ACTION_UP -> {
                val dx = ev.x - downX
                val dy = ev.y - downY

                if (abs(dx) > dp(55) && abs(dx) > abs(dy) * 1.12f) {
                    turnPage(if (dx < 0) 1 else -1)
                    return true
                }
            }
        }

        return super.dispatchTouchEvent(ev)
    }

    @Suppress("DEPRECATION")
    override fun onBackPressed() {
        if (currentPage > -1) {
            turnPage(-1)
        } else {
            stopReading()
            finish()
        }
    }

    override fun onDestroy() {
        stopReading()

        if (::tts.isInitialized) {
            tts.shutdown()
        }

        super.onDestroy()
    }
}