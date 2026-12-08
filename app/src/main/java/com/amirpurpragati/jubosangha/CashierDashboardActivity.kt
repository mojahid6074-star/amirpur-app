package com.amirpurpragati.jubosangha

import android.animation.ObjectAnimator
import android.animation.PropertyValuesHolder
import android.app.Activity
import android.app.AlertDialog
import android.content.Intent
import android.graphics.Color
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.Gravity
import android.view.View
import android.view.animation.AccelerateDecelerateInterpolator
import android.widget.*
import android.widget.FrameLayout
import com.bumptech.glide.Glide
import org.json.JSONArray
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import java.nio.charset.StandardCharsets
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import java.util.concurrent.Executors

class CashierDashboardActivity : Activity() {

    companion object {
        private const val API_URL = ApiConfig.BASE_URL
        private const val BLUE = 0xFF0878E8.toInt()
        private const val DARK = 0xFF163A68.toInt()
        private const val GREEN = 0xFF16A36A.toInt()
        private const val RED = 0xFFF04B55.toInt()
    }

    private val executor = Executors.newSingleThreadExecutor()

    private lateinit var root: FrameLayout
    private lateinit var content: LinearLayout
    private lateinit var title: TextView
    private lateinit var photo: ImageView
    private lateinit var cashierName: TextView
    private lateinit var cashierRole: TextView
    private lateinit var drawer: LinearLayout
    private lateinit var balanceText: TextView
    private lateinit var incomeText: TextView
    private lateinit var expenseText: TextView
    private lateinit var recentBox: LinearLayout
    private lateinit var incomeExpenseChart: FrameLayout
    private lateinit var monthComparisonChart: FrameLayout

    private var name = "মাওলা বক্স"
    private var role = "Cashier"
    private val pendingHandler = Handler(Looper.getMainLooper())
    private val pendingPoll = object : Runnable {
        override fun run() {
            if (findViewById<View>(R.id.dashboardScroll).visibility == View.VISIBLE) updatePendingCount()
            pendingHandler.postDelayed(this, 30_000L)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_cashier)

        name = intent.getStringExtra("cashierName") ?: "মাওলা বক্স"
        role = intent.getStringExtra("cashierRole") ?: "Cashier"

        bind()
        showHome()
    }

    override fun onResume() {
        super.onResume()
        updatePendingCount()
        pendingHandler.removeCallbacks(pendingPoll)
        pendingHandler.postDelayed(pendingPoll, 30_000L)
    }

    override fun onPause() {
        pendingHandler.removeCallbacks(pendingPoll)
        super.onPause()
    }

    private fun updatePendingCount() {
        apiGet("pending", emptyMap()) { response ->
            if (!response.optBoolean("success", false)) return@apiGet
            val count = response.optJSONArray("data")?.length() ?: 0
            val badgeView = findViewById<TextView>(R.id.notificationBadge)
            badgeView.text = if (count > 99) "99+" else count.toString()
            badgeView.visibility = if (count > 0) View.VISIBLE else View.GONE
            findViewById<TextView>(R.id.menuPending)?.text = if (count > 0) "◷   Pending Payments  ($count)" else "◷   Pending Payments"
        }
    }

    private fun bind() {
        root = findViewById(R.id.cashierRoot)
        content = findViewById(R.id.cashierContent)
        title = findViewById(R.id.cashierTitle)
        photo = findViewById(R.id.cashierPhoto)
        cashierName = findViewById(R.id.cashierName)
        cashierRole = findViewById(R.id.cashierRole)
        drawer = findViewById(R.id.drawerPanel)

        val balanceCardView = findViewById<View>(R.id.balanceCard)
        balanceCardView.background = GradientDrawable(
            GradientDrawable.Orientation.TL_BR,
            intArrayOf(0xFFFFD21C.toInt(), 0xFFFF8A00.toInt(), 0xFFFF5A00.toInt())
        ).apply {
            cornerRadius = dp(18).toFloat()
            setStroke(dp(2), 0xFFFFE58A.toInt())
        }

        findViewById<View>(R.id.incomeCard).background = GradientDrawable(
            GradientDrawable.Orientation.TL_BR, intArrayOf(0xFF20D64B.toInt(), 0xFF008A35.toInt())
        ).apply { cornerRadius = dp(16).toFloat(); setStroke(dp(2), 0xFFB7FF9A.toInt()) }
        findViewById<View>(R.id.expenseCard).background = GradientDrawable(
            GradientDrawable.Orientation.TL_BR, intArrayOf(0xFFFF4B4B.toInt(), 0xFFB90022.toInt())
        ).apply { cornerRadius = dp(16).toFloat(); setStroke(dp(2), 0xFFFFB0B0.toInt()) }
        findViewById<View>(R.id.incomeCard).let { card ->
            (card as? LinearLayout)?.let { layout ->
                for (i in 0 until layout.childCount) (layout.getChildAt(i) as? TextView)?.setTextColor(Color.WHITE)
            }
        }
        findViewById<View>(R.id.expenseCard).let { card ->
            (card as? LinearLayout)?.let { layout ->
                for (i in 0 until layout.childCount) (layout.getChildAt(i) as? TextView)?.setTextColor(Color.WHITE)
            }
        }
        findViewById<View>(R.id.incomeExpenseChartCard).background = rounded(0xFFF7E8FF.toInt(), 14, 0xFFD9A5FF.toInt())
        findViewById<View>(R.id.monthComparisonCard).background = rounded(0xFFE8F2FF.toInt(), 14, 0xFF9CC8FF.toInt())

        balanceText = findViewById(R.id.balanceText)
        incomeText = findViewById(R.id.incomeText)
        expenseText = findViewById(R.id.expenseText)
        recentBox = findViewById(R.id.recentBox)
        incomeExpenseChart = findViewById(R.id.incomeExpenseChart)
        monthComparisonChart = findViewById(R.id.monthComparisonChart)

        val clockContainer = findViewById<FrameLayout>(R.id.analogClockContainer)
        clockContainer.addView(AnalogClockView(), FrameLayout.LayoutParams(-1, -1))
        findViewById<TextView>(R.id.clockDateText).text = SimpleDateFormat("EEEE, d MMMM yyyy", Locale("bn", "BD")).format(Calendar.getInstance().time)
        findViewById<View>(R.id.viewAllTransactions).setOnClickListener { showLedger() }
        findViewById<View>(R.id.notificationButton).setOnClickListener { showPending() }

        cashierName.text = name
        cashierRole.text = role
        Glide.with(this).load(R.drawable.mawla_box).circleCrop().into(photo)

        findViewById<View>(R.id.menuButton).setOnClickListener { view ->
            playBounceAnimation(view) { openDrawer() }
        }
        findViewById<View>(R.id.refreshButton).setOnClickListener { view ->
            playBounceAnimation(view) { loadDashboard() }
        }
        findViewById<View>(R.id.drawerCloseArea).setOnClickListener { closeDrawer() }

        setupDrawerClicks()
        styleDrawerMenu()
        playDashboardEntranceAnimation()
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

    private fun playDashboardEntranceAnimation() {
        val balanceCardView = findViewById<View>(R.id.balanceCard)
        balanceCardView.alpha = 0f
        balanceCardView.translationY = 50f
        balanceCardView.animate()
            .alpha(1f)
            .translationY(0f)
            .setDuration(500)
            .setInterpolator(AccelerateDecelerateInterpolator())
            .start()
    }

    private fun animateContentEntry() {
        findViewById<View>(R.id.screenScroll).let { screen ->
            screen.alpha = 0f
            screen.translationY = 40f
            screen.animate()
                .alpha(1f)
                .translationY(0f)
                .setDuration(350)
                .setInterpolator(AccelerateDecelerateInterpolator())
                .start()
        }
    }

    private fun setupDrawerClicks() {
        val menuMap = listOf(
            R.id.menuHome to { showHome() },
            R.id.menuIncome to { showIncome() },
            R.id.menuExpense to { showExpense() },
            R.id.menuSponsor to { showSponsor() },
            R.id.menuLedger to { showLedger() },
            R.id.menuPending to { showPending() },
            R.id.menuReport to { showReport() },
            R.id.menuSettings to { showSettings() },
            R.id.menuLogout to { logout() }
        )

        menuMap.forEach { (id, action) ->
            findViewById<View>(id)?.setOnClickListener { view ->
                playBounceAnimation(view) {
                    closeDrawer()
                    action()
                }
            }
        }
    }

    private fun openDrawer() {
        drawer.visibility = View.VISIBLE
        findViewById<View>(R.id.drawerCloseArea).visibility = View.VISIBLE
        drawer.translationX = -dp(330).toFloat()
        drawer.animate().translationX(0f).setDuration(220).start()
    }

    private fun closeDrawer() {
        drawer.animate().translationX(-dp(330).toFloat()).setDuration(180).withEndAction {
            drawer.visibility = View.GONE
            findViewById<View>(R.id.drawerCloseArea).visibility = View.GONE
        }.start()
    }

    private fun showHome() {
        setHeader("Dashboard", false)
        findViewById<View>(R.id.dashboardScroll).visibility = View.VISIBLE
        findViewById<View>(R.id.screenScroll).visibility = View.GONE
        loadDashboard()
    }

    private fun setHeader(text: String, back: Boolean) {
        title.text = text
        findViewById<View>(R.id.menuButton).visibility = if (back) View.GONE else View.VISIBLE
        findViewById<View>(R.id.backButton).visibility = if (back) View.VISIBLE else View.GONE
        findViewById<View>(R.id.profileClockRow).visibility = if (back) View.GONE else View.VISIBLE
        findViewById<View>(R.id.backButton).setOnClickListener { view ->
            playBounceAnimation(view) { showHome() }
        }
    }

    private fun loadDashboard() {
        apiGet("dashboard", emptyMap()) { r ->
            if (!r.optBoolean("success", false)) {
                toast(r.optString("message", "Failed to load dashboard."))
                return@apiGet
            }
            balanceText.text = money(r.optDouble("balance", 0.0))
            incomeText.text = money(r.optDouble("totalIncome", 0.0))
            expenseText.text = money(r.optDouble("totalExpense", 0.0))
            renderRecent(r.optJSONArray("recentTransactions") ?: JSONArray())
            renderIncomeExpenseChart(r.optDouble("totalIncome", 0.0), r.optDouble("totalExpense", 0.0))
            loadMonthComparison()
        }
    }

    private fun renderIncomeExpenseChart(income: Double, expense: Double) {
        incomeExpenseChart.removeAllViews()
        incomeExpenseChart.addView(DonutChartView(income, expense), FrameLayout.LayoutParams(-1, -1))
    }

    private fun loadMonthComparison() {
        apiGet("ledger", emptyMap()) { response ->
            if (!response.optBoolean("success", false)) {
                monthComparisonChart.removeAllViews()
                monthComparisonChart.addView(small("Monthly data unavailable").apply { gravity = Gravity.CENTER })
                return@apiGet
            }
            val data = response.optJSONArray("data") ?: JSONArray()
            val now = Calendar.getInstance()
            val thisMonth = now.get(Calendar.MONTH)
            val thisYear = now.get(Calendar.YEAR)
            val previous = (now.clone() as Calendar).apply { add(Calendar.MONTH, -1) }
            var currentTotal = 0.0
            var previousTotal = 0.0
            val formats = listOf("dd-MM-yyyy", "yyyy-MM-dd", "dd/MM/yyyy", "MM/dd/yyyy")
            for (i in 0 until data.length()) {
                val item = data.optJSONObject(i) ?: continue
                val rawDate = item.optString("date", "")
                var date: Calendar? = null
                for (pattern in formats) {
                    try {
                        val parsed = SimpleDateFormat(pattern, Locale.US).apply { isLenient = false }.parse(rawDate)
                        if (parsed != null) { date = Calendar.getInstance().apply { time = parsed }; break }
                    } catch (_: Exception) { }
                }
                val amount = item.optDouble("income", 0.0)
                if (date != null) {
                    if (date.get(Calendar.YEAR) == thisYear && date.get(Calendar.MONTH) == thisMonth) currentTotal += amount
                    if (date.get(Calendar.YEAR) == previous.get(Calendar.YEAR) && date.get(Calendar.MONTH) == previous.get(Calendar.MONTH)) previousTotal += amount
                }
            }
            monthComparisonChart.removeAllViews()
            monthComparisonChart.addView(MonthCompareChartView(previousTotal, currentTotal), FrameLayout.LayoutParams(-1, -1))
        }
    }

    private inner class DonutChartView(private val income: Double, private val expense: Double) : View(this@CashierDashboardActivity) {
        private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
        override fun onDraw(canvas: Canvas) {
            super.onDraw(canvas)
            val total = income + expense
            val size = minOf(width, height).toFloat()
            val cx = width * 0.40f
            val cy = height * 0.53f
            val radius = size * 0.34f
            val rect = RectF(cx-radius, cy-radius, cx+radius, cy+radius)
            paint.style = Paint.Style.STROKE
            paint.strokeWidth = radius * 0.30f
            paint.strokeCap = Paint.Cap.BUTT
            paint.color = 0xFFFF354B.toInt()
            canvas.drawArc(rect, -90f, 360f, false, paint)
            if (total > 0) {
                paint.color = 0xFF00C875.toInt()
                canvas.drawArc(rect, -90f, (income / total * 360.0).toFloat(), false, paint)
            }
            paint.style = Paint.Style.FILL
            paint.color = 0xFF123B2C.toInt()
            paint.textAlign = Paint.Align.CENTER
            paint.textSize = radius * 0.48f
            paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            val percent = if (total > 0) (income / total * 100).toInt() else 0
            canvas.drawText("$percent%", cx, cy + paint.textSize * 0.35f, paint)
            paint.textSize = radius * 0.23f
            paint.color = 0xFF64748B.toInt()
            canvas.drawText("Income", cx, cy + radius * 0.42f, paint)
        }
    }

    private inner class MonthCompareChartView(private val previous: Double, private val current: Double) : View(this@CashierDashboardActivity) {
        private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
        override fun onDraw(canvas: Canvas) {
            super.onDraw(canvas)
            val base = height * 0.78f
            val maxValue = maxOf(previous, current, 1.0)
            val maxBar = height * 0.48f
            val barW = width * 0.19f
            val x1 = width * 0.23f
            val x2 = width * 0.64f
            paint.color = 0xFF0878E8.toInt()
            canvas.drawRoundRect(x1, base-(previous/maxValue*maxBar).toFloat(), x1+barW, base, 8f, 8f, paint)
            paint.color = 0xFFFF9800.toInt()
            canvas.drawRoundRect(x2, base-(current/maxValue*maxBar).toFloat(), x2+barW, base, 8f, 8f, paint)
            paint.color = 0xFF263238.toInt(); paint.textAlign = Paint.Align.CENTER
            paint.textSize = 10f * resources.displayMetrics.scaledDensity
            paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            canvas.drawText(shortMoney(previous), x1+barW/2, (base-(previous/maxValue*maxBar).toFloat()-7f).coerceAtLeast(14f), paint)
            canvas.drawText(shortMoney(current), x2+barW/2, (base-(current/maxValue*maxBar).toFloat()-7f).coerceAtLeast(14f), paint)
            paint.textSize = 10f * resources.displayMetrics.scaledDensity
            canvas.drawText("Last Month", x1+barW/2, height-5f, paint)
            canvas.drawText("This Month", x2+barW/2, height-5f, paint)
            if (previous > 0) {
                val change = ((current-previous)/previous*100).toInt()
                paint.color = if (change >= 0) 0xFF16A34A.toInt() else 0xFFDC2626.toInt()
                paint.textSize = 11f * resources.displayMetrics.scaledDensity
                canvas.drawText((if (change >= 0) "↑ " else "↓ ")+"$change%", width*0.50f, height*0.18f, paint)
            }
        }
        private fun shortMoney(v: Double): String = when { v >= 100000 -> "৳${(v/1000).toInt()}k"; v >= 1000 -> "৳${(v/1000).toInt()}k"; else -> "৳${v.toInt()}" }
    }

    private inner class AnalogClockView : View(this@CashierDashboardActivity) {
        private val p = Paint(Paint.ANTI_ALIAS_FLAG)
        override fun onDraw(canvas: Canvas) {
            super.onDraw(canvas)
            val side = minOf(width, height).toFloat()
            val cx = width/2f; val cy = height/2f; val r = side*0.46f
            p.style = Paint.Style.FILL; p.color = Color.WHITE; canvas.drawCircle(cx, cy, r, p)
            p.style = Paint.Style.STROKE; p.strokeWidth = side*0.045f; p.color = 0xFFFFB300.toInt(); canvas.drawCircle(cx, cy, r, p)
            p.strokeWidth = side*0.012f; p.color = 0xFF263238.toInt()
            for (i in 0 until 60) {
                val a = Math.toRadians(i*6.0-90.0)
                val outer = r*0.88f; val inner = if (i%5==0) r*0.75f else r*0.82f
                canvas.drawLine(cx+outer*kotlin.math.cos(a).toFloat(), cy+outer*kotlin.math.sin(a).toFloat(), cx+inner*kotlin.math.cos(a).toFloat(), cy+inner*kotlin.math.sin(a).toFloat(), p)
            }
            p.style = Paint.Style.FILL; p.color = Color.BLACK; p.textAlign = Paint.Align.CENTER; p.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD); p.textSize = side*0.13f
            for (n in 1..12) { val a=Math.toRadians(n*30.0-90.0); canvas.drawText(n.toString(), cx+r*0.65f*kotlin.math.cos(a).toFloat(), cy+r*0.65f*kotlin.math.sin(a).toFloat()+p.textSize*0.34f, p) }
            val c = Calendar.getInstance(); val sec=c.get(Calendar.SECOND); val min=c.get(Calendar.MINUTE)+sec/60f; val hour=(c.get(Calendar.HOUR)%12)+min/60f
            drawHand(canvas,cx,cy,hour/12f*360f, r*0.48f, side*0.055f, 0xFF111827.toInt())
            drawHand(canvas,cx,cy,min/60f*360f, r*0.68f, side*0.035f, 0xFF111827.toInt())
            drawHand(canvas,cx,cy,sec/60f*360f, r*0.78f, side*0.012f, 0xFFFF1744.toInt())
            p.color=0xFFFF1744.toInt(); canvas.drawCircle(cx,cy,side*0.045f,p)
            postInvalidateDelayed(1000)
        }
        private fun drawHand(canvas: Canvas,cx:Float,cy:Float,degrees:Float,length:Float,stroke:Float,color:Int) {
            val a=Math.toRadians(degrees-90.0); p.color=color; p.strokeWidth=stroke; p.strokeCap=Paint.Cap.ROUND; p.style=Paint.Style.STROKE
            canvas.drawLine(cx,cy,cx+length*kotlin.math.cos(a).toFloat(),cy+length*kotlin.math.sin(a).toFloat(),p); p.style=Paint.Style.FILL
        }
    }

    private fun renderRecent(a: JSONArray) {
        recentBox.removeAllViews()
        if (a.length() == 0) {
            recentBox.addView(small("No recent transactions."))
            return
        }
        for (i in 0 until minOf(a.length(), 8)) {
            val o = a.optJSONObject(i) ?: continue
            val income = o.optDouble("income", 0.0) > 0
            val amount = if (income) o.optDouble("income", 0.0) else o.optDouble("expense", 0.0)
            // Each recent transaction gets its own vivid pastel shade while keeping
            // income/expense arrows and their semantic green/red colors unchanged.
            val rowColors = intArrayOf(
                0xFFE4F7FF.toInt(), 0xFFFFF0D9.toInt(), 0xFFF2E7FF.toInt(),
                0xFFE4F8EA.toInt(), 0xFFFFE8ED.toInt(), 0xFFE5EEFF.toInt(),
                0xFFFFF6D9.toInt(), 0xFFE3F7F4.toInt()
            )
            val rowColor = rowColors[i % rowColors.size]
            val card = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
                setPadding(dp(10), dp(8), dp(10), dp(8))
                background = rounded(rowColor, 12, 0x55FFFFFF)
            }
            val icon = TextView(this).apply {
                text = if (income) "↗" else "↘"
                textSize = 18f
                gravity = Gravity.CENTER
                setTextColor(if (income) GREEN else RED)
                background = rounded(if (income) 0xFFC9F4DC.toInt() else 0xFFFFD5DC.toInt(), 50)
            }
            card.addView(icon, LinearLayout.LayoutParams(dp(38), dp(38)))
            val mid = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                setPadding(dp(10), 0, dp(5), 0)
            }
            mid.addView(bold(o.optString("category", "Others")))
            mid.addView(small(o.optString("description", o.optString("date", ""))))
            card.addView(mid, LinearLayout.LayoutParams(0, -2, 1f))
            card.addView(bold(money(amount)).apply { setTextColor(if (income) GREEN else RED) })
            recentBox.addView(card, LinearLayout.LayoutParams(-1, -2).apply {
                setMargins(0, 0, 0, dp(7))
            })
        }
    }

    // সদস্যদের অবজেক্ট ডাটা স্টোর করার ডাটা ক্লাস ও লিস্ট
    data class IncomeMemberItem(val name: String, val due: Double)
    private val incomeMemberList = ArrayList<IncomeMemberItem>()

    private fun showIncome() {
        setHeader("Add Income", true)
        findViewById<View>(R.id.dashboardScroll).visibility = View.GONE
        findViewById<View>(R.id.screenScroll).visibility = View.VISIBLE
        content.removeAllViews()

        val card = formCard()

        // ১. Date Picker Field
        card.addView(fieldTitle("Date"))
        val calendar = Calendar.getInstance()
        val dateFormat = SimpleDateFormat("dd-MM-yyyy", Locale.getDefault())
        val dateInput = input(dateFormat.format(calendar.time))

        dateInput.isFocusable = false
        dateInput.isClickable = true
        dateInput.setOnClickListener {
            android.app.DatePickerDialog(
                this,
                { _, year, month, dayOfMonth ->
                    calendar.set(year, month, dayOfMonth)
                    dateInput.setText(dateFormat.format(calendar.time))
                },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)
            ).show()
        }
        card.addView(dateInput)

        // ২. Income Category Spinner
        card.addView(fieldTitle("Income Category"))
        val categories = listOf("Monthly Subscription", "Due Collection")
        val categorySpinner = categorySpinner(categories, "Monthly Subscription")
        card.addView(categorySpinner, LinearLayout.LayoutParams(-1, dp(50)).apply { setMargins(0, 0, 0, dp(6)) })

        // ৩. Dynamic Member Name Container (Monthly/Due এর জন্য)
        val memberContainer = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            visibility = View.VISIBLE
        }
        memberContainer.addView(fieldTitle("Select Member Name"))
        val memberSpinner = Spinner(this).apply {
            background = rounded(0xFFF7FBFF.toInt(), 12, 0xFF00796B.toInt())
            setPadding(dp(8), 0, dp(8), 0)
        }
        memberContainer.addView(memberSpinner, LinearLayout.LayoutParams(-1, dp(50)).apply { setMargins(0, 0, 0, dp(6)) })
        card.addView(memberContainer)

        // ৪. Custom Name Container (Sponsor/Others এর জন্য)
        val customNameContainer = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            visibility = View.GONE
        }
        customNameContainer.addView(fieldTitle("Payer / Donor Name"))
        val customNameInput = input("")
        customNameContainer.addView(customNameInput)
        card.addView(customNameContainer)

        // ৫. Amount Field
        card.addView(fieldTitle("Amount (৳)"))
        val amountInput = input("")
        amountInput.inputType = android.text.InputType.TYPE_CLASS_NUMBER or android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL
        card.addView(amountInput)

        // ৬. Note Field
        card.addView(fieldTitle("Note (Optional)"))
        val noteInput = input("Income entry")
        card.addView(noteInput)

        // গুগল শিট থেকে মেম্বারদের নাম ও বকেয়া লোড করা
        loadMembersForIncome(memberSpinner, amountInput)

        // ক্যাটাগরি পরিবর্তনের লিসেনার
        categorySpinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                val selected = categories[position]
                if (selected == "Monthly Subscription" || selected == "Due Collection") {
                    memberContainer.visibility = View.VISIBLE
                    customNameContainer.visibility = View.GONE
                    if (memberSpinner.selectedItemPosition >= 0 && memberSpinner.selectedItemPosition < incomeMemberList.size) {
                        val selectedMember = incomeMemberList[memberSpinner.selectedItemPosition]
                        if (selectedMember.due > 0) {
                            amountInput.setText(String.format(Locale.US, "%.0f", selectedMember.due))
                        }
                    }
                } else {
                    memberContainer.visibility = View.GONE
                    customNameContainer.visibility = View.VISIBLE
                }
            }
            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }

        // মেম্বার সিলেক্ট করলে অটোমেটিক তার টাকা বসানো (পরিবর্তনযোগ্য)
        memberSpinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                if (position in incomeMemberList.indices) {
                    val member = incomeMemberList[position]
                    if (member.due > 0) {
                        amountInput.setText(String.format(Locale.US, "%.0f", member.due))
                    } else {
                        amountInput.setText("")
                    }
                }
            }
            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }

        // ৭. Submit Button
        val submitBtn = Button(this).apply {
            text = "Submit Income ✓"
            textSize = 15f
            setTextColor(Color.WHITE)
            setTypeface(null, Typeface.BOLD)
            isAllCaps = false
            background = rounded(0xFF00796B.toInt(), 14, 0xFF004D40.toInt())
            setPadding(0, dp(12), 0, dp(12))
        }
        card.addView(submitBtn, LinearLayout.LayoutParams(-1, dp(54)).apply { setMargins(0, dp(20), 0, dp(0)) })

        content.addView(card)
        animateContentEntry()

        // সাবমিট বাটন ক্লিক লজিক
        submitBtn.setOnClickListener { view ->
            playBounceAnimation(view) {
                val amount = amountInput.text.toString().trim().toDoubleOrNull() ?: 0.0
                if (amount <= 0) {
                    toast("Please enter a valid amount.")
                    return@playBounceAnimation
                }

                val category = categorySpinner.selectedItem?.toString()?.trim().orEmpty()
                val date = dateInput.text.toString().trim()
                val note = noteInput.text.toString().trim()

                val memberName = if (memberContainer.visibility == View.VISIBLE) {
                    if (incomeMemberList.isNotEmpty() && memberSpinner.selectedItemPosition in incomeMemberList.indices) {
                        incomeMemberList[memberSpinner.selectedItemPosition].name
                    } else ""
                } else {
                    customNameInput.text.toString().trim()
                }

                apiGet(
                    "addIncome",
                    mapOf(
                        "category" to category,
                        "memberName" to memberName,
                        "amount" to amount.toString(),
                        "date" to date,
                        "description" to note
                    )
                ) { r ->
                    toast(r.optString("message", "Income added successfully"))
                    if (r.optBoolean("success", false)) showHome()
                }
            }
        }
    }
    private fun showExpense() {
        setHeader("Add Expense", true)
        findViewById<View>(R.id.dashboardScroll).visibility = View.GONE
        findViewById<View>(R.id.screenScroll).visibility = View.VISIBLE
        content.removeAllViews()

        val card = formCard()

        // ১. Date Picker Field (ক্যালেন্ডার সহ)
        card.addView(fieldTitle("তারিখ (Date)"))
        val calendar = Calendar.getInstance()
        val dateFormat = SimpleDateFormat("dd-MM-yyyy", Locale.getDefault())
        val dateInput = input(dateFormat.format(calendar.time))

        dateInput.isFocusable = false
        dateInput.isClickable = true
        dateInput.setOnClickListener {
            android.app.DatePickerDialog(
                this,
                { _, year, month, dayOfMonth ->
                    calendar.set(year, month, dayOfMonth)
                    dateInput.setText(dateFormat.format(calendar.time))
                },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)
            ).show()
        }
        card.addView(dateInput)

        // ২. Expense Category Spinner (বাংলায় সুন্দর ডিজাইন করা ক্যাটাগরি)
        card.addView(fieldTitle("ব্যয়ের খাত (Expense Category)"))
        val categories = listOf("অফিস খরচ", "বিদ্যুৎ বিল", "প্রচারণা", "অনুষ্ঠান", "অন্যান্য")
        val categorySpinner = categorySpinner(categories, "অফিস খরচ")
        card.addView(categorySpinner, LinearLayout.LayoutParams(-1, dp(50)).apply { setMargins(0, 0, 0, dp(6)) })

        // ৩. Amount Field
        card.addView(fieldTitle("পরিমাণ (৳)"))
        val amountInput = input("")
        amountInput.inputType = android.text.InputType.TYPE_CLASS_NUMBER or android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL
        card.addView(amountInput)

        // ৪. Note Field (সম্পূর্ণ খালি রাখা হয়েছে)
        card.addView(fieldTitle("নোট (ঐচ্ছিক)"))
        val noteInput = input("")
        card.addView(noteInput)

        // ৫. Submit Button
        val submitBtn = Button(this).apply {
            text = "ব্যয় জমা দিন ✓"
            textSize = 15f
            setTextColor(Color.WHITE)
            setTypeface(null, Typeface.BOLD)
            isAllCaps = false
            background = rounded(0xFFD32F2F.toInt(), 14, 0xFFB71C1C.toInt())
            setPadding(0, dp(12), 0, dp(12))
        }
        card.addView(submitBtn, LinearLayout.LayoutParams(-1, dp(54)).apply { setMargins(0, dp(20), 0, dp(0)) })

        content.addView(card)
        animateContentEntry()

        // সাবমিট বাটন ক্লিক লজিক
        submitBtn.setOnClickListener { view ->
            playBounceAnimation(view) {
                val amount = amountInput.text.toString().trim().toDoubleOrNull() ?: 0.0
                if (amount <=0) {
                    toast("দয়া করে সঠিক পরিমাণ লিখুন।")
                    return@playBounceAnimation
                }

                val selectedCategory = categorySpinner.selectedItem?.toString()?.trim().orEmpty()
                val date = dateInput.text.toString().trim()
                val note = noteInput.text.toString().trim()

                apiGet(
                    "addExpense",
                    mapOf(
                        "category" to selectedCategory,
                        "description" to note,
                        "amount" to amount.toString(),
                        "date" to date
                    )
                ) { r ->
                    toast(r.optString("message", "ব্যয় সফলভাবে যোগ হয়েছে।"))
                    if (r.optBoolean("success", false)) showHome()
                }
            }
        }
    }
    private fun loadMembersForIncome(spinner: Spinner, amountInput: EditText) {
        executor.execute {
            try {
                val url = URL("$API_URL?action=getCashierIncomeMembers")
                val conn = url.openConnection() as HttpURLConnection
                conn.requestMethod = "GET"
                conn.connectTimeout = 15000
                conn.readTimeout = 15000

                val res = java.io.BufferedReader(java.io.InputStreamReader(conn.inputStream, java.nio.charset.StandardCharsets.UTF_8)).use { it.readText() }
                val json = JSONObject(res)

                runOnUiThread {
                    if (json.optBoolean("success", false)) {
                        val data = json.optJSONArray("data") ?: JSONArray()
                        incomeMemberList.clear()
                        val names = ArrayList<String>()

                        for (i in 0 until data.length()) {
                            val obj = data.optJSONObject(i) ?: continue
                            val name = obj.optString("name", "").trim()
                            val due = obj.optDouble("due", 0.0)
                            if (name.isNotEmpty()) {
                                incomeMemberList.add(IncomeMemberItem(name, due))
                                val dueText = if (due > 0) " (Due: ৳${due.toInt()})" else " (Paid)"
                                names.add(name + dueText)
                            }
                        }

                        if (names.isEmpty()) {
                            names.add("No members found")
                        }

                        val adapter = ArrayAdapter(this@CashierDashboardActivity, android.R.layout.simple_spinner_item, names)
                        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
                        spinner.adapter = adapter

                        if (incomeMemberList.isNotEmpty()) {
                            val firstMember = incomeMemberList[0]
                            if (firstMember.due > 0) {
                                amountInput.setText(String.format(Locale.US, "%.0f", firstMember.due))
                            }
                        }
                    } else {
                        toast(json.optString("message", "Failed to load member list"))
                    }
                }
            } catch (e: Exception) {
                runOnUiThread {
                    toast("Failed to load members: ${e.message}")
                }
            }
        }
    }

    private fun showForm(screenTitle: String, categories: List<String>, categoryDefault: String, noteDefault: String, income: Boolean) {
        setHeader(screenTitle, true)
        findViewById<View>(R.id.dashboardScroll).visibility = View.GONE
        findViewById<View>(R.id.screenScroll).visibility = View.VISIBLE
        content.removeAllViews()

        val card = formCard()
        card.addView(fieldTitle("Date"))
        val date = input(SimpleDateFormat("dd-MM-yyyy", Locale.getDefault()).format(Calendar.getInstance().time))
        card.addView(date)

        card.addView(fieldTitle(if (income) "Income Category" else "Expense Category"))
        val category = categorySpinner(categories, categoryDefault)
        card.addView(category, LinearLayout.LayoutParams(-1, dp(50)).apply { setMargins(0, 0, 0, dp(6)) })

        if (income) {
            card.addView(fieldTitle("Member / Name (Optional)"))
            card.addView(input(""))
        }

        card.addView(fieldTitle("Amount (৳)"))
        val amount = input("")
        amount.inputType = 2
        card.addView(amount)

        card.addView(fieldTitle("Note (Optional)"))
        val note = input(noteDefault)
        card.addView(note)

        val submit = actionButton("Submit")
        card.addView(submit, LinearLayout.LayoutParams(-1, dp(54)).apply { setMargins(0, dp(18), 0, 0) })
        content.addView(card)

        animateContentEntry()

        submit.setOnClickListener { view ->
            playBounceAnimation(view) {
                val n = amount.text.toString().trim().toDoubleOrNull() ?: 0.0
                if (n <= 0) { toast("Please enter a valid amount."); return@playBounceAnimation }
                val selectedCategory = category.selectedItem?.toString()?.trim().orEmpty()
                apiGet(
                    if (income) "addIncome" else "addExpense",
                    mapOf("category" to selectedCategory, "description" to note.text.toString(), "amount" to n.toString(), "date" to date.text.toString())
                ) { r ->
                    toast(r.optString("message", "Success"))
                    if (r.optBoolean("success", false)) showHome()
                }
            }
        }
    }

    private fun showSponsor() {
        setHeader("স্পন্সর / অনুদান", true)
        findViewById<View>(R.id.dashboardScroll).visibility = View.GONE
        findViewById<View>(R.id.screenScroll).visibility = View.VISIBLE
        content.removeAllViews()

        val card = formCard()

        // ১. Date Picker Field (ক্যালেন্ডার পপ-আপ সহ)
        card.addView(fieldTitle("তারিখ (Date)"))
        val calendar = Calendar.getInstance()
        val dateFormat = SimpleDateFormat("dd-MM-yyyy", Locale.getDefault())
        val dateInput = input(dateFormat.format(calendar.time))

        dateInput.isFocusable = false
        dateInput.isClickable = true
        dateInput.setOnClickListener {
            android.app.DatePickerDialog(
                this,
                { _, year, month, dayOfMonth ->
                    calendar.set(year, month, dayOfMonth)
                    dateInput.setText(dateFormat.format(calendar.time))
                },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)
            ).show()
        }
        card.addView(dateInput)

        // ২. Name Field (খালি রাখা হয়েছে)
        card.addView(fieldTitle("নাম (Name)"))
        val nameInput = input("")
        card.addView(nameInput)

        // ৩. Mobile Field (খালি রাখা হয়েছে)
        card.addView(fieldTitle("মোবাইল নম্বর (Mobile)"))
        val mobileInput = input("")
        mobileInput.inputType = android.text.InputType.TYPE_CLASS_PHONE
        card.addView(mobileInput)

        // ৪. Amount Field (খালি রাখা হয়েছে)
        card.addView(fieldTitle("পরিমাণ (৳)"))
        val amountInput = input("")
        amountInput.inputType = android.text.InputType.TYPE_CLASS_NUMBER or android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL
        card.addView(amountInput)

        // ৫. Note Field (খালি রাখা হয়েছে)
        card.addView(fieldTitle("নোট (ঐচ্ছিক)"))
        val noteInput = input("")
        card.addView(noteInput)

        // ৬. Save Button (আকর্ষণীয় ডিজাইন সহ)
        val saveBtn = Button(this).apply {
            text = "সংরক্ষণ করুন ✓"
            textSize = 15f
            setTextColor(Color.WHITE)
            setTypeface(null, Typeface.BOLD)
            isAllCaps = false
            background = rounded(0xFF0878E8.toInt(), 14, 0xFF0056B3.toInt())
            setPadding(0, dp(12), 0, dp(12))
        }
        card.addView(saveBtn, LinearLayout.LayoutParams(-1, dp(54)).apply { setMargins(0, dp(20), 0, dp(0)) })

        content.addView(card)
        animateContentEntry()

        // সেভ বাটন ক্লিক লজিক
        saveBtn.setOnClickListener { view ->
            playBounceAnimation(view) {
                val name = nameInput.text.toString().trim()
                if (name.isEmpty()) {
                    toast("দয়া করে নাম লিখুন।")
                    return@playBounceAnimation
                }

                val amount = amountInput.text.toString().trim().toDoubleOrNull() ?: 0.0
                if (amount <= 0) {
                    toast("দয়া করে সঠিক টাকার পরিমাণ লিখুন।")
                    return@playBounceAnimation
                }

                val date = dateInput.text.toString().trim()
                val mobile = mobileInput.text.toString().trim()
                val note = noteInput.text.toString().trim()

                val descriptionText = if (mobile.isNotEmpty()) "$note (মোবাইল: $mobile)" else note

                apiGet(
                    "addIncome",
                    mapOf(
                        "category" to "Sponsor",
                        "description" to descriptionText,
                        "amount" to amount.toString(),
                        "contributorName" to name,
                        "date" to date
                    )
                ) { r ->
                    toast(r.optString("message", "স্পন্সর / অনুদান সফলভাবে সংরক্ষিত হয়েছে।"))
                    if (r.optBoolean("success", false)) showHome()
                }
            }
        }
    }

    private fun showLedger() {
        setHeader("সম্পূর্ণ লেজার (Ledger)", true)
        findViewById<View>(R.id.dashboardScroll).visibility = View.GONE
        findViewById<View>(R.id.screenScroll).visibility = View.VISIBLE
        content.removeAllViews()

        // ক্যাশিয়ার লেজার ডেটা হোল্ড করার জন্য লিস্ট
        val ledgerItems = ArrayList<JSONObject>()

        // ১. ফিল্টার ট্যাব (All, Income, Expense) তৈরি
        val filterLayout = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            setPadding(0, 0, 0, dp(8))
        }

        val listContainer = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
        }

        // লেজার ডেটা রেন্ডার করার ফাংশন (ফিল্টার সহ)
        fun renderLedgerList(filterType: String) {
            listContainer.removeAllViews()
            val filteredList = ledgerItems.filter { obj ->
                val inc = obj.optDouble("income", 0.0) > 0
                when (filterType) {
                    "Income" -> inc
                    "Expense" -> !inc
                    else -> true
                }
            }

            if (filteredList.isEmpty()) {
                listContainer.addView(small("কোনো তথ্য পাওয়া যায়নি।").apply {
                    setPadding(dp(16), dp(20), dp(16), dp(20))
                    gravity = Gravity.CENTER
                })
                return
            }

            for (o in filteredList) {
                val inc = o.optDouble("income", 0.0) > 0
                val amount = if (inc) o.optDouble("income", 0.0) else o.optDouble("expense", 0.0)
                val row = LinearLayout(this).apply {
                    orientation = LinearLayout.HORIZONTAL
                    gravity = Gravity.CENTER_VERTICAL
                    setPadding(dp(12), dp(10), dp(12), dp(10))
                    background = rounded(Color.WHITE, 12)
                }

                row.addView(small(o.optString("date", "-")), LinearLayout.LayoutParams(dp(95), -2))
                row.addView(small(o.optString("category", "অন্যান্য")), LinearLayout.LayoutParams(0, -2, 1f))
                row.addView(badge(if (inc) "Income" else "Expense", if (inc) GREEN else RED))
                row.addView(bold(money(amount)).apply {
                    gravity = Gravity.END
                    setTextColor(if (inc) GREEN else RED)
                }, LinearLayout.LayoutParams(dp(90), -2))

                listContainer.addView(row, LinearLayout.LayoutParams(-1, -2).apply {
                    setMargins(0, 0, 0, dp(6))
                })
            }
        }

        // ট্যাব বাটনগুলো তৈরি ও ক্লিক লজিক
        val tabs = listOf("All", "Income", "Expense")
        val tabButtons = mutableListOf<TextView>()

        tabs.forEachIndexed { i, s ->
            val isSelected = (i == 0)
            val tabView = tab(s, isSelected).apply {
                gravity = Gravity.CENTER
                setTypeface(null, if (isSelected) Typeface.BOLD else Typeface.NORMAL)
            }

            tabView.setOnClickListener {
                // সব ট্যাবের স্টাইল রিসেট করা
                tabButtons.forEachIndexed { idx, btn ->
                    val selected = (idx == i)
                    btn.background = rounded(if (selected) 0xFF0878E8.toInt() else 0xFFF0F4F8.toInt(), 8)
                    btn.setTextColor(if (selected) Color.WHITE else 0xFF4A5568.toInt())
                    btn.setTypeface(null, if (selected) Typeface.BOLD else Typeface.NORMAL)
                }
                // ফিল্টার অনুযায়ী লিস্ট রেন্ডার করা
                renderLedgerList(s)
            }

            tabButtons.add(tabView)
            filterLayout.addView(tabView, LinearLayout.LayoutParams(0, dp(42), 1f).apply {
                setMargins(dp(3), 0, dp(3), 0)
            })
        }

        content.addView(filterLayout)
        content.addView(listContainer, LinearLayout.LayoutParams(-1, -2).apply { setMargins(0, dp(6), 0, 0) })

        animateContentEntry()

        // সার্ভার থেকে লেজার ডেটা ফেচ করা
        apiGet("ledger", emptyMap()) { r ->
            if (!r.optBoolean("success", false)) {
                toast(r.optString("message", "লেজার লোড করতে ব্যর্থ হয়েছে।"))
                return@apiGet
            }
            val a = r.optJSONArray("data") ?: JSONArray()
            ledgerItems.clear()
            for (i in 0 until a.length()) {
                val o = a.optJSONObject(i)
                if (o != null) ledgerItems.add(o)
            }
            // প্রথমে ডিফল্টভাবে সব দেখাবে
            renderLedgerList("All")
        }
    }

    private fun showPending() {
        setHeader("Pending Payments", true)
        findViewById<View>(R.id.dashboardScroll).visibility = View.GONE
        findViewById<View>(R.id.screenScroll).visibility = View.VISIBLE
        content.removeAllViews()

        val tabs = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        listOf("All", "Monthly", "Due", "Sponsor").forEachIndexed { i, s ->
            tabs.addView(tab(s, i == 0), LinearLayout.LayoutParams(0, dp(42), 1f).apply { setMargins(dp(2), 0, dp(2), 0) })
        }
        content.addView(tabs)
        val list = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        content.addView(list, LinearLayout.LayoutParams(-1, -2).apply { setMargins(0, dp(10), 0, 0) })

        animateContentEntry()

        apiGet("pending", emptyMap()) { r ->
            if (!r.optBoolean("success", false)) { toast(r.optString("message")); return@apiGet }
            val a = r.optJSONArray("data") ?: JSONArray()
            val pendingBadge = findViewById<TextView>(R.id.notificationBadge)
            pendingBadge.text = if (a.length() > 99) "99+" else a.length().toString()
            pendingBadge.visibility = if (a.length() > 0) View.VISIBLE else View.GONE
            for (i in 0 until a.length()) {
                val o = a.optJSONObject(i) ?: continue
                val card = LinearLayout(this).apply {
                    orientation = LinearLayout.VERTICAL
                    setPadding(dp(14), dp(12), dp(14), dp(12))
                    background = rounded(Color.WHITE, 16)
                }

                val top = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL }
                val av = ImageView(this)
                Glide.with(this).load(R.drawable.mawla_box).circleCrop().into(av)
                top.addView(av, LinearLayout.LayoutParams(dp(44), dp(44)))

                val mid = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(dp(10), 0, 0, 0) }

                val nameToShow = o.optString("name").ifEmpty { o.optString("payerName", "Member") }
                mid.addView(bold(nameToShow).apply { textSize = 14f })
                mid.addView(small(o.optString("paymentType", "Monthly") + " • " + o.optString("date", "Today")))
                top.addView(mid, LinearLayout.LayoutParams(0, -2, 1f))
                top.addView(bold(money(o.optDouble("amount", 0.0))).apply { setTextColor(0xFF004D40.toInt()); textSize = 16f })
                card.addView(top)

                val txnBox = LinearLayout(this).apply {
                    orientation = LinearLayout.VERTICAL
                    background = rounded(0xFFF0FDF4.toInt(), 10, 0xFFBBF7D0.toInt())
                    setPadding(dp(10), dp(8), dp(10), dp(8))
                }

                val phoneToShow = o.optString("mobile").ifEmpty { o.optString("senderNumber", "N/A") }
                val txnIdToShow = o.optString("transactionId").ifEmpty { o.optString("txnId", "N/A") }

                val methodText = small("Method: bKash  |  Phone: $phoneToShow")
                val txnIdText = bold("Txn ID: $txnIdToShow").apply {
                    setTextColor(0xFF047857.toInt())
                    textSize = 12f
                }
                txnBox.addView(methodText)
                txnBox.addView(txnIdText)
                card.addView(txnBox, LinearLayout.LayoutParams(-1, -2).apply { setMargins(0, dp(8), 0, dp(8)) })

                val actions = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.END }
                val approve = actionButton("Approve ✓").apply { setBackgroundColor(GREEN) }
                val reject = actionButton("Reject ✗").apply { setBackgroundColor(RED) }

                actions.addView(approve, LinearLayout.LayoutParams(dp(110), dp(44)).apply { setMargins(dp(6), dp(4), 0, 0) })
                actions.addView(reject, LinearLayout.LayoutParams(dp(110), dp(44)).apply { setMargins(dp(6), dp(4), 0, 0) })
                card.addView(actions)

                approve.setOnClickListener { view ->
                    playBounceAnimation(view) { approvePayment(o.optString("paymentId"), true) }
                }
                reject.setOnClickListener { view ->
                    playBounceAnimation(view) { approvePayment(o.optString("paymentId"), false) }
                }
                list.addView(card, LinearLayout.LayoutParams(-1, -2).apply { setMargins(0, 0, 0, dp(10)) })
            }
        }
    }

    private fun approvePayment(id: String, approve: Boolean) {
        AlertDialog.Builder(this)
            .setTitle(if (approve) "Approve Payment" else "Reject Payment")
            .setMessage(if (approve) "Do you want to approve this payment?" else "Do you want to reject this payment?")
            .setNegativeButton("No", null)
            .setPositiveButton("Yes") { _, _ ->
                apiGet(if (approve) "approvePayment" else "rejectPayment", mapOf("paymentId" to id)) { r ->
                    toast(r.optString("message", "Success"))
                    if (r.optBoolean("success", false)) { updatePendingCount(); showPending() }
                }
            }.show()
    }

    private fun showReport() {
        setHeader("আর্থিক রিপোর্ট (Report)", true)
        findViewById<View>(R.id.dashboardScroll).visibility = View.GONE
        findViewById<View>(R.id.screenScroll).visibility = View.VISIBLE
        content.removeAllViews()

        // ১. ফিল্টার কার্ড (মাস এবং ক্যাটাগরি নির্বাচনের জন্য)
        val filterCard = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(16), dp(16), dp(16), dp(16))
            background = rounded(Color.WHITE, 12)
        }

        filterCard.addView(bold("ফিল্টার অপশন (Filter Reports)").apply { setTextColor(0xFF1E293B.toInt()) })

        val monthSpinner = Spinner(this)
        val categorySpinner = Spinner(this)

        val months = arrayOf("সকল মাস (All Months)", "জানুয়ারি", "ফেব্রুয়ারি", "মার্চ", "এপ্রিল", "মে", "জুন", "জুলাই", "আগস্ট", "সেপ্টেম্বর", "অক্টোবর", "নভেম্বর", "ডিসেম্বর")
        val categories = arrayOf("সকল খাত (All Categories)", "স্পন্সর / অনুদান", "মাসিক চাঁদা", "বিদ্যুৎ বিল", "অফিস খরচ", "অন্যান্য")

        monthSpinner.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, months)
        categorySpinner.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, categories)

        val lblMonth = small("মাস নির্বাচন করুন:")
        lblMonth.layoutParams = LinearLayout.LayoutParams(-2, -2).apply { setMargins(0, dp(8), 0, dp(2)) }
        filterCard.addView(lblMonth)
        filterCard.addView(monthSpinner)

        val lblCat = small("খাত বা ক্যাটাগরি নির্বাচন করুন:")
        lblCat.layoutParams = LinearLayout.LayoutParams(-2, -2).apply { setMargins(0, dp(8), 0, dp(2)) }
        filterCard.addView(lblCat)
        filterCard.addView(categorySpinner)

        content.addView(filterCard, LinearLayout.LayoutParams(-1, -2).apply { setMargins(0, 0, 0, dp(12)) })

        // ২. ফিল্টার এবং ডাউনলোড বাটন
        val btnLayout = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
        }

        val btnFilter = Button(this).apply {
            text = "ফিল্টার প্রয়োগ করুন"
            setBackgroundColor(0xFF0878E8.toInt())
            setTextColor(Color.WHITE)
        }

        val btnDownload = Button(this).apply {
            text = "রিপোর্ট ডাউনলোড (PDF)"
            setBackgroundColor(0xFF22C55E.toInt())
            setTextColor(Color.WHITE)
        }

        btnLayout.addView(btnFilter, LinearLayout.LayoutParams(0, -2, 1f).apply { setMargins(0, 0, dp(4), 0) })
        btnLayout.addView(btnDownload, LinearLayout.LayoutParams(0, -2, 1f).apply { setMargins(dp(4), 0, 0, 0) })

        content.addView(btnLayout, LinearLayout.LayoutParams(-1, -2).apply { setMargins(0, 0, 0, dp(12)) })

        // ৩. রিপোর্ট ফলাফল কন্টেইনার (মোবাইল অ্যাপ স্ক্রিনের জন্য)
        val reportResultContainer = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
        }
        content.addView(reportResultContainer)

        val reportItems = ArrayList<JSONObject>()

        // অ্যাপ স্ক্রিনে ডেটা দেখানোর ফাংশন (স্বাক্ষর ছাড়া)
        fun renderReportView(selectedMonth: String, selectedCat: String) {
            reportResultContainer.removeAllViews()

            val filteredList = reportItems.filter { obj ->
                val categoryMatch = (selectedCat == "সকল খাত (All Categories)" || obj.optString("category") == selectedCat || (selectedCat == "স্পন্সর / অনুদান" && obj.optString("category") == "Sponsor"))
                categoryMatch
            }

            val infoCard = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                setPadding(dp(12), dp(10), dp(12), dp(10))
                background = rounded(Color.WHITE, 10)
            }
            infoCard.addView(bold("রিপোর্ট বিবরণ: $selectedMonth | $selectedCat").apply { textSize = 13f })
            infoCard.addView(small("মোট এন্ট্রি: ${filteredList.size} টি"))
            reportResultContainer.addView(infoCard, LinearLayout.LayoutParams(-1, -2).apply { setMargins(0, 0, 0, dp(8)) })

            if (filteredList.isEmpty()) {
                reportResultContainer.addView(small("এই ফিল্টারে কোনো তথ্য পাওয়া যায়নি।").apply {
                    setPadding(dp(16), dp(20), dp(16), dp(20))
                    gravity = Gravity.CENTER
                })
                return
            }

            for (o in filteredList) {
                val inc = o.optDouble("income", 0.0) > 0
                val amount = if (inc) o.optDouble("income", 0.0) else o.optDouble("expense", 0.0)
                val row = LinearLayout(this).apply {
                    orientation = LinearLayout.HORIZONTAL
                    gravity = Gravity.CENTER_VERTICAL
                    setPadding(dp(12), dp(10), dp(12), dp(10))
                    background = rounded(Color.WHITE, 12)
                }

                row.addView(small(o.optString("date", "-")), LinearLayout.LayoutParams(dp(90), -2))
                row.addView(small(o.optString("category", "অন্যান্য")), LinearLayout.LayoutParams(0, -2, 1f))
                row.addView(badge(if (inc) "Income" else "Expense", if (inc) GREEN else RED))
                row.addView(bold(money(amount)).apply {
                    gravity = Gravity.END
                    setTextColor(if (inc) GREEN else RED)
                }, LinearLayout.LayoutParams(dp(85), -2))

                reportResultContainer.addView(row, LinearLayout.LayoutParams(-1, -2).apply {
                    setMargins(0, 0, 0, dp(6))
                })
            }
        }

        // সার্ভার থেকে ডেটা লোড
        apiGet("ledger", emptyMap()) { r ->
            if (!r.optBoolean("success", false)) {
                toast("ডেটা লোড করতে ব্যর্থ হয়েছে।")
                return@apiGet
            }
            val a = r.optJSONArray("data") ?: JSONArray()
            reportItems.clear()
            for (i in 0 until a.length()) {
                val o = a.optJSONObject(i)
                if (o != null) reportItems.add(o)
            }
            renderReportView("সকল মাস (All Months)", "সকল খাত (All Categories)")
        }

        btnFilter.setOnClickListener {
            val selectedMonth = monthSpinner.selectedItem.toString()
            val selectedCat = categorySpinner.selectedItem.toString()
            renderReportView(selectedMonth, selectedCat)
            toast("ফিল্টার প্রয়োগ করা হয়েছে!")
        }

        // পিডিএফ সেভ/ডাউনলোড লজিক (A4 সাইজ ও নিচে ক্যাশিয়ারের স্বাক্ষর সহ)
        btnDownload.setOnClickListener {
            val selectedMonth = monthSpinner.selectedItem.toString()
            val selectedCat = categorySpinner.selectedItem.toString()

            val filteredList = reportItems.filter { obj ->
                (selectedCat == "সকল খাত (All Categories)" || obj.optString("category") == selectedCat || (selectedCat == "স্পন্সর / অনুদান" && obj.optString("category") == "Sponsor"))
            }

            generatePdfA4(selectedMonth, selectedCat, filteredList)
        }

        animateContentEntry()
    }

    // A4 সাইজের PDF জেনারেট ও প্রিন্ট/ডাউনলোড করার সাপোর্টিনগ ফাংশন
    private fun generatePdfA4(month: String, category: String, items: List<JSONObject>) {
        val webView = android.webkit.WebView(this)

        val rowsHtml = StringBuilder()
        var totalInc = 0.0
        var totalExp = 0.0

        for (o in items) {
            val inc = o.optDouble("income", 0.0) > 0
            val amount = if (inc) o.optDouble("income", 0.0) else o.optDouble("expense", 0.0)
            if (inc) totalInc += amount else totalExp += amount

            val typeBadge = if (inc) "<span style='color:green;font-weight:bold;'>Income</span>" else "<span style='color:red;font-weight:bold;'>Expense</span>"
            rowsHtml.append("""
                <tr>
                    <td style="padding: 8px; border-bottom: 1px solid #ddd;">${o.optString("date", "-")}</td>
                    <td style="padding: 8px; border-bottom: 1px solid #ddd;">${o.optString("category", "-")}</td>
                    <td style="padding: 8px; border-bottom: 1px solid #ddd;">$typeBadge</td>
                    <td style="padding: 8px; border-bottom: 1px solid #ddd; text-align: right;">৳ ${String.format(Locale.US, "%,.0f", amount)}</td>
                </tr>
            """.trimIndent())
        }

        val htmlContent = """
            <!DOCTYPE html>
            <html>
            <head>
                <style>
                    @page { size: A4; margin: 20mm; }
                    body { font-family: sans-serif; color: #333; margin: 0; padding: 0; }
                    .header { text-align: center; border-bottom: 2px solid #0878E8; padding-bottom: 10px; margin-bottom: 20px; }
                    .header h2 { margin: 0; color: #163A68; }
                    .header p { margin: 4px 0; color: #666; font-size: 13px; }
                    .info { margin-bottom: 15px; font-size: 13px; background: #f8fafc; padding: 10px; border-radius: 6px; }
                    table { width: 100%; border-collapse: collapse; margin-top: 10px; font-size: 13px; }
                    th { background-color: #0878E8; color: white; padding: 10px; text-align: left; }
                    .footer-sig { margin-top: 60px; float: right; text-align: right; width: 200px; }
                    .sig-line { border-top: 1px dashed #333; margin-bottom: 5px; }
                </style>
            </head>
            <body>
                <div class="header">
                    <h2>আমিরপুর প্রগতি যুব সংঘ</h2>
                    <p>ক্যাশিয়ার ড্যাশবোর্ড - আর্থিক রিপোর্ট (A4)</p>
                </div>
                <div class="info">
                    <strong>মাস:</strong> $month | <strong>খাত:</strong> $category <br>
                    <strong>মোট আয়:</strong> ৳ ${String.format(Locale.US, "%,.0f", totalInc)} | 
                    <strong>মোট ব্যয়:</strong> ৳ ${String.format(Locale.US, "%,.0f", totalExp)}
                </div>
                <table>
                    <thead>
                        <tr>
                            <th>তারিখ</th>
                            <th>ক্যাটাগরি / খাত</th>
                            <th>টাইপ</th>
                            <th style="text-align: right;">পরিমাণ</th>
                        </tr>
                    </thead>
                    <tbody>
                        $rowsHtml
                    </tbody>
                </table>
                <div class="footer-sig">
                    <div class="sig-line"></div>
                    <strong>ক্যাশিয়ারের স্বাক্ষর</strong><br>
                    <small>নাম: $name</small>
                </div>
            </body>
            </html>
        """.trimIndent()

        webView.loadDataWithBaseURL(null, htmlContent, "text/html", "UTF-8", null)
        webView.webViewClient = object : android.webkit.WebViewClient() {
            override fun onPageFinished(view: android.webkit.WebView?, url: String?) {
                val printManager = getSystemService(android.content.Context.PRINT_SERVICE) as android.print.PrintManager
                val printAdapter = webView.createPrintDocumentAdapter("Financial_Report_$month")
                printManager.print("Financial_Report_$month", printAdapter, android.print.PrintAttributes.Builder().build())
            }
        }
    }

    private fun styleDrawerMenu() {
        val items = listOf(
            Triple(R.id.menuHome, 0xFF19D83D.toInt(), R.drawable.ic_menu_home),
            Triple(R.id.menuIncome, 0xFF0878F5.toInt(), R.drawable.ic_menu_income),
            Triple(R.id.menuExpense, 0xFFE91D25.toInt(), R.drawable.ic_menu_expense),
            Triple(R.id.menuSponsor, 0xFF9B00E8.toInt(), R.drawable.ic_menu_sponsor),
            Triple(R.id.menuLedger, 0xFF38B900.toInt(), R.drawable.ic_menu_ledger),
            Triple(R.id.menuPending, 0xFFFF7900.toInt(), 0),
            Triple(R.id.menuReport, 0xFF00AFC1.toInt(), R.drawable.ic_menu_report),
            Triple(R.id.menuSettings, 0xFF174DBA.toInt(), R.drawable.ic_menu_settings)
        )
        val labels = mapOf(
            R.id.menuHome to "Dashboard",
            R.id.menuIncome to "Add Income",
            R.id.menuExpense to "Add Expense",
            R.id.menuSponsor to "Sponsor / Donor",
            R.id.menuLedger to "Complete Ledger",
            R.id.menuPending to "◷   Pending Payments",
            R.id.menuReport to "Financial Report",
            R.id.menuSettings to "Settings"
        )
        items.forEach { (id, color, iconId) ->
            findViewById<TextView>(id)?.apply {
                text = labels[id] ?: text
                background = GradientDrawable(GradientDrawable.Orientation.TL_BR,
                    intArrayOf(color, darken(color))).apply {
                    cornerRadius = dp(14).toFloat()
                    setStroke(dp(2), 0x99FFFFFF.toInt())
                }
                setPadding(dp(14), 0, dp(12), 0)
                setTextColor(Color.WHITE)
                setTypeface(null, Typeface.BOLD)
                textSize = 13.5f
                compoundDrawablePadding = dp(12)
                if (iconId != 0) {
                    val icon = getDrawable(iconId)
                    icon?.setBounds(0, 0, dp(30), dp(30))
                    setCompoundDrawablesRelative(icon, null, null, null)
                }
                elevation = dp(3).toFloat()
                (layoutParams as? LinearLayout.LayoutParams)?.let {
                    it.setMargins(0, 0, 0, dp(7))
                    layoutParams = it
                }
            }
        }
        findViewById<TextView>(R.id.menuLogout)?.apply {
            text = "Logout"
            background = GradientDrawable(GradientDrawable.Orientation.TL_BR,
                intArrayOf(0xFFFF5757.toInt(), 0xFFB90016.toInt())).apply {
                cornerRadius = dp(14).toFloat(); setStroke(dp(2), 0x99FFFFFF.toInt())
            }
            setPadding(dp(14), 0, dp(12), 0)
            setTextColor(Color.WHITE)
            setTypeface(null, Typeface.BOLD)
            textSize = 13.5f
            val icon = getDrawable(R.drawable.ic_menu_logout)
            icon?.setBounds(0, 0, dp(30), dp(30))
            setCompoundDrawablesRelative(icon, null, null, null)
            compoundDrawablePadding = dp(12)
            elevation = dp(3).toFloat()
        }
    }

    private fun darken(color: Int): Int {
        val r = (Color.red(color) * 0.72f).toInt()
        val g = (Color.green(color) * 0.72f).toInt()
        val b = (Color.blue(color) * 0.72f).toInt()
        return Color.rgb(r, g, b)
    }

    private fun categorySpinner(items: List<String>, selected: String): Spinner = Spinner(this).apply {
        background = rounded(0xFFF7FBFF.toInt(), 12, 0xFFBFD8F2.toInt())
        setPadding(dp(8), 0, dp(8), 0)
        val adapter = ArrayAdapter<String>(this@CashierDashboardActivity, android.R.layout.simple_spinner_item, items).apply {
            setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        }
        this.adapter = adapter
        setSelection(items.indexOf(selected).coerceAtLeast(0))
    }

    private fun showSettings() {
        val box = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(dp(10), dp(4), dp(10), dp(4)) }
        val n = input(name)
        box.addView(fieldTitle("Cashier Name")); box.addView(n)
        AlertDialog.Builder(this)
            .setTitle("⚙️ Settings")
            .setView(box)
            .setNegativeButton("Close", null)
            .setPositiveButton("Save") { _, _ ->
                name = n.text.toString().trim().ifEmpty { "মাওলা বক্স" }
                cashierName.text = name
                toast("Settings saved successfully.")
            }.show()
    }

    private fun logout() {
        AlertDialog.Builder(this)
            .setTitle("Logout")
            .setMessage("Are you sure you want to logout?")
            .setNegativeButton("No", null)
            .setPositiveButton("Yes") { _, _ ->
                getSharedPreferences("cashier_session", MODE_PRIVATE)
                    .edit()
                    .clear()
                    .apply()
                startActivity(Intent(this, CashierActivity::class.java))
                finish()
            }.show()
    }

    private fun formCard(): LinearLayout = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        setPadding(dp(14), dp(14), dp(14), dp(14))
        background = rounded(Color.WHITE, 16)
    }

    private fun input(text: String): EditText = EditText(this).apply {
        setText(text)
        setTextColor(DARK)
        textSize = 14f
        setPadding(dp(12), 0, dp(12), 0)
        background = rounded(0xFFF7FBFF.toInt(), 12, 0xFFBFD8F2.toInt())
        layoutParams = LinearLayout.LayoutParams(-1, dp(50)).apply { setMargins(0, 0, 0, dp(6)) }
    }

    private fun fieldTitle(s: String) = bold(s).apply {
        textSize = 12f
        setPadding(0, dp(10), 0, dp(5))
    }

    private fun tab(s: String, active: Boolean) = TextView(this).apply {
        text = s
        textSize = 11f
        gravity = Gravity.CENTER
        setTypeface(null, Typeface.BOLD)
        setTextColor(if (active) Color.WHITE else DARK)
        background = rounded(if (active) BLUE else 0xFFEAF3FC.toInt(), 10)
    }

    private fun actionButton(s: String) = Button(this).apply {
        text = s
        textSize = 14f
        setTextColor(Color.WHITE)
        setTypeface(null, Typeface.BOLD)
        isAllCaps = false
        background = rounded(BLUE, 12)
    }

    private fun badge(s: String, c: Int) = TextView(this).apply {
        text = s
        textSize = 10f
        gravity = Gravity.CENTER
        setTextColor(c)
        setTypeface(null, Typeface.BOLD)
        background = rounded(if (c == GREEN) 0xFFE4F7EF.toInt() else 0xFFFFE9EB.toInt(), 8)
        setPadding(dp(7), dp(4), dp(7), dp(4))
    }

    // --- Helper APIs ---
    private fun apiGet(action: String, params: Map<String, String>, callback: (JSONObject) -> Unit) {
        executor.execute {
            try {
                val sb = StringBuilder("$API_URL?subAction=$action")
                params.forEach { (k, v) -> sb.append("&$k=${URLEncoder.encode(v, "UTF-8")}") }
                val conn = URL(sb.toString()).openConnection() as HttpURLConnection
                conn.requestMethod = "GET"
                conn.connectTimeout = 15000
                conn.readTimeout = 15000
                val res = BufferedReader(InputStreamReader(conn.inputStream, StandardCharsets.UTF_8)).use { it.readText() }
                val json = JSONObject(res)
                runOnUiThread { callback(json) }
            } catch (e: Exception) {
                runOnUiThread { callback(JSONObject().put("success", false).put("message", "Network Error: ${e.message}")) }
            }
        }
    }

    private fun toast(msg: String) {
        Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()
    }

    private fun money(v: Double): String = "৳ " + String.format(Locale.US, "%,.0f", v)

    private fun dp(v: Int): Int = (v * resources.displayMetrics.density).toInt()

    private fun rounded(color: Int, radius: Int, stroke: Int? = null): GradientDrawable =
        GradientDrawable().apply {
            setColor(color)
            cornerRadius = (radius * resources.displayMetrics.density)
            stroke?.let { setStroke((1.5 * resources.displayMetrics.density).toInt(), it) }
        }

    private fun bold(text: String): TextView = TextView(this).apply {
        this.text = text
        setTypeface(null, Typeface.BOLD)
        setTextColor(DARK)
        textSize = 14f
    }

    private fun small(text: String): TextView = TextView(this).apply {
        this.text = text
        setTextColor(0xFF64748B.toInt())
        textSize = 12f
    }
}