package com.amirpurpragati.jubosangha

import android.app.Activity
import android.app.AlertDialog
import android.app.DatePickerDialog
import android.content.ContentValues
import android.content.Intent
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Environment
import android.provider.MediaStore
import android.util.Base64
import android.view.View
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.CheckBox
import android.widget.EditText
import android.widget.ImageView
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import org.json.JSONObject
import java.io.BufferedReader
import java.io.ByteArrayOutputStream
import java.io.InputStreamReader
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import java.util.UUID

class MemberApplicationActivity : Activity() {

    private val photoRequestCode = 301
    private var selectedPhotoUri: Uri? = null

    private val scriptUrl =
       ApiConfig.BASE_URL
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_member_application)

        setApplicationDate()
        setupDropdowns()
        setupBirthDate()
        setupPhotoPicker()
        setupSameAddress()
        setupBackButton()
        setupSubmitButton()
    }

    private fun setApplicationDate() {
        val dateField = findViewById<TextView>(R.id.applicationDate)
        val today = SimpleDateFormat("dd-MM-yyyy", Locale.getDefault())
            .format(Calendar.getInstance().time)
        dateField.text = "আবেদনের তারিখ: $today"
    }

    private fun setupDropdowns() {
        setupSpinner(
            R.id.maritalStatus,
            listOf("বৈবাহিক অবস্থা নির্বাচন করুন", "বিবাহিত", "অবিবাহিত", "সিঙ্গেল")
        )
        setupSpinner(
            R.id.religion,
            listOf("ধর্ম নির্বাচন করুন", "ইসলাম", "হিন্দু", "বৌদ্ধ", "খ্রিস্টান", "অন্যান্য")
        )
        setupSpinner(
            R.id.gender,
            listOf("লিঙ্গ নির্বাচন করুন", "পুরুষ", "মহিলা", "অন্যান্য")
        )
        setupSpinner(
            R.id.nationality,
            listOf("জাতীয়তা নির্বাচন করুন", "বাংলাদেশি")
        )
    }

    private fun setupSpinner(id: Int, items: List<String>) {
        val spinner = findViewById<Spinner>(id)
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, items)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinner.adapter = adapter
    }

    private fun setupBirthDate() {
        val field = findViewById<EditText>(R.id.birthDate)
        field.isFocusable = false
        field.isClickable = true

        field.setOnClickListener {
            val calendar = Calendar.getInstance()

            DatePickerDialog(
                this,
                { _, year, month, day ->
                    field.setText(
                        String.format(
                            Locale.getDefault(),
                            "%02d-%02d-%04d",
                            day,
                            month + 1,
                            year
                        )
                    )
                },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)
            ).apply {
                datePicker.maxDate = System.currentTimeMillis()
            }.show()
        }
    }

    private fun setupPhotoPicker() {
        findViewById<View>(R.id.choosePhotoButton).setOnClickListener {
            val intent = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
                addCategory(Intent.CATEGORY_OPENABLE)
                type = "image/*"
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                addFlags(Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION)
            }

            startActivityForResult(intent, photoRequestCode)
        }
    }

    @Suppress("DEPRECATION")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)

        if (requestCode != photoRequestCode || resultCode != RESULT_OK) return

        val uri = data?.data ?: return
        selectedPhotoUri = uri

        try {
            val takeFlags = data.flags and Intent.FLAG_GRANT_READ_URI_PERMISSION
            if (takeFlags != 0) {
                contentResolver.takePersistableUriPermission(uri, takeFlags)
            }
        } catch (_: Exception) {
            // কিছু document provider persistable permission সমর্থন করে না।
        }

        findViewById<ImageView>(R.id.applicantPhoto).setImageURI(uri)
    }

    private fun setupSameAddress() {
        val same = findViewById<CheckBox>(R.id.sameAddressCheck)

        val pairs = listOf(
            R.id.currentVillage to R.id.permanentVillage,
            R.id.currentPostOffice to R.id.permanentPostOffice,
            R.id.currentUpazila to R.id.permanentUpazila,
            R.id.currentDistrict to R.id.permanentDistrict
        )

        same.setOnCheckedChangeListener { _, checked ->
            pairs.forEach { (currentId, permanentId) ->
                val current = findViewById<EditText>(currentId)
                val permanent = findViewById<EditText>(permanentId)

                if (checked) {
                    permanent.setText(current.text.toString())
                    permanent.isEnabled = false
                } else {
                    permanent.isEnabled = true
                }
            }
        }

        pairs.forEach { (currentId, permanentId) ->
            val current = findViewById<EditText>(currentId)
            val permanent = findViewById<EditText>(permanentId)

            current.addTextChangedListener(object : android.text.TextWatcher {
                override fun beforeTextChanged(
                    s: CharSequence?,
                    start: Int,
                    count: Int,
                    after: Int
                ) = Unit

                override fun onTextChanged(
                    s: CharSequence?,
                    start: Int,
                    before: Int,
                    count: Int
                ) {
                    if (same.isChecked) {
                        permanent.setText(s?.toString().orEmpty())
                    }
                }

                override fun afterTextChanged(s: android.text.Editable?) = Unit
            })
        }
    }

    private fun setupBackButton() {
        findViewById<TextView>(R.id.backButton).setOnClickListener {
            finish()
        }
    }

    private fun setupSubmitButton() {
        findViewById<Button>(R.id.submitApplicationButton).setOnClickListener {
            validateApplication()
        }
    }

    private fun validateApplication() {
        val name = findViewById<EditText>(R.id.applicantName)
        val mobile = findViewById<EditText>(R.id.mobileNumber)
        val agreement = findViewById<CheckBox>(R.id.agreementCheck)

        if (name.text.toString().trim().isEmpty()) {
            name.error = "আবেদনকারীর নাম লিখুন"
            name.requestFocus()
            return
        }

        if (mobile.text.toString().trim().isEmpty()) {
            mobile.error = "মোবাইল নম্বর লিখুন"
            mobile.requestFocus()
            return
        }

        if (!agreement.isChecked) {
            Toast.makeText(
                this,
                "আবেদন করার আগে অঙ্গীকারনামায় সম্মত হতে হবে",
                Toast.LENGTH_LONG
            ).show()
            return
        }

        if (!validateSpinner(R.id.maritalStatus, "বৈবাহিক অবস্থা নির্বাচন করুন")) return
        if (!validateSpinner(R.id.religion, "ধর্ম নির্বাচন করুন")) return
        if (!validateSpinner(R.id.gender, "লিঙ্গ নির্বাচন করুন")) return
        if (!validateSpinner(R.id.nationality, "জাতীয়তা নির্বাচন করুন")) return

        AlertDialog.Builder(this)
            .setTitle("আবেদনপত্র যাচাই")
            .setMessage(
                "আপনার দেওয়া তথ্যগুলো ভালোভাবে যাচাই করুন।\n\nআপনি কি আবেদনটি জমা দিতে চান?"
            )
            .setNegativeButton("বাতিল", null)
            .setPositiveButton("নিশ্চিত করুন") { _, _ ->
                submitApplication()
            }
            .show()
    }

    private fun validateSpinner(id: Int, prompt: String): Boolean {
        val spinner = findViewById<Spinner>(id)

        if (spinner.selectedItemPosition == 0) {
            Toast.makeText(this, prompt, Toast.LENGTH_SHORT).show()
            return false
        }

        return true
    }

    private fun text(id: Int): String {
        return findViewById<EditText>(id).text.toString().trim()
    }

    private fun spinnerText(id: Int): String {
        return findViewById<Spinner>(id).selectedItem?.toString().orEmpty().trim()
    }

    private fun submitApplication() {
        val button = findViewById<Button>(R.id.submitApplicationButton)

        button.isEnabled = false
        button.text = "আবেদন জমা হচ্ছে..."

        val payload = JSONObject().apply {
            put("action", "submitMemberApplication")
            put("requestId", UUID.randomUUID().toString())
            put(
                "applicationDate",
                findViewById<TextView>(R.id.applicationDate)
                    .text
                    .toString()
                    .removePrefix("আবেদনের তারিখ: ")
                    .trim()
            )
            put("applicantName", text(R.id.applicantName))
            put("fatherName", text(R.id.fatherName))
            put("motherName", text(R.id.motherName))
            put("nidNumber", text(R.id.nidNumber))
            put("education", text(R.id.education))
            put("maritalStatus", spinnerText(R.id.maritalStatus))
            put("religion", spinnerText(R.id.religion))
            put("birthDate", text(R.id.birthDate))
            put("bloodGroup", text(R.id.bloodGroup))
            put("mobileNumber", text(R.id.mobileNumber))
            put("gender", spinnerText(R.id.gender))
            put("profession", text(R.id.profession))
            put("nationality", spinnerText(R.id.nationality))
            put("currentVillage", text(R.id.currentVillage))
            put("currentPostOffice", text(R.id.currentPostOffice))
            put("currentUpazila", text(R.id.currentUpazila))
            put("currentDistrict", text(R.id.currentDistrict))
            put("permanentVillage", text(R.id.permanentVillage))
            put("permanentPostOffice", text(R.id.permanentPostOffice))
            put("permanentUpazila", text(R.id.permanentUpazila))
            put("permanentDistrict", text(R.id.permanentDistrict))
            put(
                "agreementAccepted",
                findViewById<CheckBox>(R.id.agreementCheck).isChecked
            )
            put("initialDesignation", "সদস্য")
        }

        val photoUri = selectedPhotoUri

        Thread {
            try {
                if (photoUri != null) {
                    val photo = readPhotoForUpload(photoUri)
                    payload.put("photoBase64", photo.base64)
                    payload.put("photoMimeType", photo.mimeType)
                    payload.put("photoFileName", photo.fileName)
                }

                val responseText = postJson(payload)
                val response = parseServerJson(responseText)

                if (!response.optBoolean("success", false)) {
                    throw IllegalStateException(
                        response.optString(
                            "message",
                            "আবেদন জমা দেওয়া যায়নি।"
                        )
                    )
                }

                val applicationId = response.optString("applicationId", "").trim()
                val pdfFileId = response.optString("pdfFileId", "").trim()

                if (pdfFileId.isEmpty()) {
                    throw IllegalStateException(
                        "সার্ভার আবেদন গ্রহণ করেছে, কিন্তু PDF ফাইলের ID পাওয়া যায়নি।"
                    )
                }

                // Code.gs-এর downloadMemberApplicationPdf endpoint JSON + Base64 ফেরত দেয়।
                val pdfBytes = downloadPdfBytes(pdfFileId, applicationId)

                if (pdfBytes.isEmpty()) {
                    throw IllegalStateException("PDF ফাইল খালি পাওয়া গেছে।")
                }

                val savedUri = savePdfToDownloads(
                    pdfBytes,
                    response.optString(
                        "pdfFileName",
                        if (applicationId.isNotEmpty()) {
                            "$applicationId-member-application.pdf"
                        } else {
                            "member-application.pdf"
                        }
                    )
                )

                runOnUiThread {
                    button.isEnabled = true
                    button.text = "আবেদনপত্র যাচাই করুন"
                    showSubmitSuccess(applicationId, savedUri != null)
                }
            } catch (error: Exception) {
                runOnUiThread {
                    button.isEnabled = true
                    button.text = "আবেদনপত্র যাচাই করুন"

                    val message = buildErrorMessage(error)
                    showSubmitError(message)
                }
            }
        }.start()
    }

    private data class PhotoUploadData(
        val base64: String,
        val mimeType: String,
        val fileName: String
    )

    private fun readPhotoForUpload(uri: Uri): PhotoUploadData {
        val mime = (contentResolver.getType(uri) ?: "image/jpeg").lowercase(Locale.US)

        val allowed = setOf(
            "image/jpeg",
            "image/jpg",
            "image/png",
            "image/webp"
        )

        val safeMime = if (mime in allowed) mime else "image/jpeg"

        val originalBytes = contentResolver.openInputStream(uri)?.use {
            it.readBytes()
        } ?: throw IllegalStateException("নির্বাচিত ছবিটি পড়া যায়নি।")

        if (originalBytes.isEmpty()) {
            throw IllegalStateException("নির্বাচিত ছবিটি খালি।")
        }

        if (originalBytes.size > 4 * 1024 * 1024) {
            throw IllegalStateException(
                "ছবিটি ৪ MB-এর চেয়ে বড়। অনুগ্রহ করে ছোট ছবি নির্বাচন করুন।"
            )
        }

        val fileName = getDisplayName(uri)?.trim()?.ifEmpty { null }
            ?: "applicant-photo.jpg"

        return PhotoUploadData(
            base64 = Base64.encodeToString(originalBytes, Base64.NO_WRAP),
            mimeType = safeMime,
            fileName = sanitizeFileName(fileName)
        )
    }

    private fun sanitizeFileName(name: String): String {
        val cleaned = name.replace(Regex("[\\\\/:*?\"<>|]"), "_").trim()
        return if (cleaned.isEmpty()) "applicant-photo.jpg" else cleaned
    }

    private fun getDisplayName(uri: Uri): String? {
        if (uri.scheme != "content") return null

        return try {
            contentResolver.query(
                uri,
                arrayOf("_display_name"),
                null,
                null,
                null
            )?.use { cursor ->
                if (cursor.moveToFirst()) {
                    val index = cursor.getColumnIndex("_display_name")
                    if (index >= 0) cursor.getString(index) else null
                } else {
                    null
                }
            }
        } catch (_: Exception) {
            null
        }
    }

    private fun postJson(payload: JSONObject): String {
        val connection =
            (URL(scriptUrl).openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                connectTimeout = 30_000
                readTimeout = 90_000
                doOutput = true
                doInput = true
                useCaches = false
                instanceFollowRedirects = true
                setRequestProperty(
                    "Content-Type",
                    "application/json; charset=UTF-8"
                )
                setRequestProperty("Accept", "application/json")
            }

        return try {
            connection.outputStream.use { output ->
                output.write(payload.toString().toByteArray(Charsets.UTF_8))
                output.flush()
            }

            val responseCode = connection.responseCode
            val stream =
                if (responseCode in 200..399) {
                    connection.inputStream
                } else {
                    connection.errorStream
                }

            val responseText = stream?.bufferedReader(Charsets.UTF_8)?.use(
                BufferedReader::readText
            ).orEmpty()

            if (responseText.isBlank()) {
                throw IllegalStateException(
                    "সার্ভার কোনো উত্তর দেয়নি। HTTP $responseCode"
                )
            }

            responseText
        } finally {
            connection.disconnect()
        }
    }

    private fun parseServerJson(responseText: String): JSONObject {
        val cleaned = responseText.trim()

        if (cleaned.isEmpty()) {
            throw IllegalStateException("সার্ভারের উত্তর খালি।")
        }

        return try {
            JSONObject(cleaned)
        } catch (e: Exception) {
            // Apps Script/redirect থেকে কখনও HTML error page এলে পরিষ্কার error দেখানো হবে।
            val shortText = cleaned
                .replace(Regex("\\s+"), " ")
                .take(500)

            throw IllegalStateException(
                "সার্ভারের উত্তর JSON নয়। উত্তর: $shortText",
                e
            )
        }
    }

    private fun downloadPdfBytes(
        pdfFileId: String,
        applicationId: String
    ): ByteArray {
        val query = StringBuilder()
            .append("action=")
            .append(urlEncode("downloadMemberApplicationPdf"))
            .append("&fileId=")
            .append(urlEncode(pdfFileId))

        if (applicationId.isNotEmpty()) {
            query.append("&applicationId=")
                .append(urlEncode(applicationId))
        }

        val downloadUrl = "$scriptUrl?$query"

        val connection =
            (URL(downloadUrl).openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = 30_000
                readTimeout = 90_000
                doInput = true
                useCaches = false
                instanceFollowRedirects = true
                setRequestProperty("Accept", "application/json")
            }

        return try {
            val responseCode = connection.responseCode
            val stream =
                if (responseCode in 200..399) {
                    connection.inputStream
                } else {
                    connection.errorStream
                }

            val responseText = stream?.bufferedReader(Charsets.UTF_8)?.use(
                BufferedReader::readText
            ).orEmpty()

            if (responseText.isBlank()) {
                throw IllegalStateException(
                    "PDF সার্ভার কোনো উত্তর দেয়নি। HTTP $responseCode"
                )
            }

            val response = parseServerJson(responseText)

            if (!response.optBoolean("success", false)) {
                throw IllegalStateException(
                    response.optString(
                        "message",
                        "PDF ডাউনলোড করা যায়নি।"
                    )
                )
            }

            val mimeType = response.optString("mimeType", "application/pdf")
            if (!mimeType.equals("application/pdf", ignoreCase = true)) {
                throw IllegalStateException("সার্ভার PDF-এর বদলে অন্য ফাইল পাঠিয়েছে।")
            }

            val pdfBase64 = response.optString("pdfBase64", "").trim()
            if (pdfBase64.isEmpty()) {
                throw IllegalStateException("সার্ভার থেকে PDF Base64 পাওয়া যায়নি।")
            }

            try {
                Base64.decode(pdfBase64, Base64.DEFAULT)
            } catch (e: Exception) {
                throw IllegalStateException("PDF Base64 ডিকোড করা যায়নি।", e)
            }
        } finally {
            connection.disconnect()
        }
    }

    private fun savePdfToDownloads(
        bytes: ByteArray,
        requestedFileName: String
    ): Uri? {
        val fileName = sanitizePdfFileName(requestedFileName)

        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            savePdfUsingMediaStore(bytes, fileName)
        } else {
            savePdfUsingLegacyDownloads(bytes, fileName)
        }
    }

    private fun sanitizePdfFileName(name: String): String {
        var cleaned = name
            .replace(Regex("[\\\\/:*?\"<>|]"), "_")
            .trim()

        if (cleaned.isEmpty()) {
            cleaned = "member-application.pdf"
        }

        if (!cleaned.lowercase(Locale.US).endsWith(".pdf")) {
            cleaned += ".pdf"
        }

        return cleaned
    }

    private fun savePdfUsingMediaStore(
        bytes: ByteArray,
        fileName: String
    ): Uri {
        val resolver = contentResolver

        val values = ContentValues().apply {
            put(MediaStore.Downloads.DISPLAY_NAME, fileName)
            put(MediaStore.Downloads.MIME_TYPE, "application/pdf")
            put(
                MediaStore.Downloads.RELATIVE_PATH,
                Environment.DIRECTORY_DOWNLOADS
            )
            put(MediaStore.Downloads.IS_PENDING, 1)
        }

        val uri = resolver.insert(
            MediaStore.Downloads.EXTERNAL_CONTENT_URI,
            values
        ) ?: throw IllegalStateException(
            "ফোনের Downloads ফোল্ডারে PDF তৈরি করা যায়নি।"
        )

        try {
            resolver.openOutputStream(uri)?.use { output ->
                output.write(bytes)
                output.flush()
            } ?: throw IllegalStateException(
                "PDF ফাইল লেখার জন্য OutputStream পাওয়া যায়নি।"
            )

            val completedValues = ContentValues().apply {
                put(MediaStore.Downloads.IS_PENDING, 0)
            }

            resolver.update(uri, completedValues, null, null)

            return uri
        } catch (e: Exception) {
            try {
                resolver.delete(uri, null, null)
            } catch (_: Exception) {
            }

            throw IllegalStateException(
                "PDF Downloads-এ সংরক্ষণ করা যায়নি।",
                e
            )
        }
    }

    @Suppress("DEPRECATION")
    private fun savePdfUsingLegacyDownloads(
        bytes: ByteArray,
        fileName: String
    ): Uri? {
        val downloadsDirectory =
            Environment.getExternalStoragePublicDirectory(
                Environment.DIRECTORY_DOWNLOADS
            )

        if (!downloadsDirectory.exists() && !downloadsDirectory.mkdirs()) {
            throw IllegalStateException("Downloads ফোল্ডার তৈরি করা যায়নি।")
        }

        var targetFile = java.io.File(downloadsDirectory, fileName)

        if (targetFile.exists()) {
            val base = targetFile.nameWithoutExtension
            var index = 2

            while (targetFile.exists()) {
                targetFile = java.io.File(
                    downloadsDirectory,
                    "$base-$index.pdf"
                )
                index++
            }
        }

        try {
            targetFile.outputStream().use { output ->
                output.write(bytes)
                output.flush()
            }

            return Uri.fromFile(targetFile)
        } catch (e: Exception) {
            throw IllegalStateException(
                "PDF Downloads-এ সংরক্ষণ করা যায়নি।",
                e
            )
        }
    }

    private fun urlEncode(value: String): String {
        return URLEncoder.encode(value, "UTF-8")
    }

    private fun showSubmitSuccess(
        applicationId: String,
        pdfSaved: Boolean
    ) {
        val pdfMessage = if (pdfSaved) {
            "PDF ফাইলটি আপনার ফোনের Downloads ফোল্ডারে সংরক্ষণ করা হয়েছে।"
        } else {
            "PDF ফাইলটি সার্ভারে তৈরি হয়েছে, তবে ফোনে সংরক্ষণ করা যায়নি।"
        }

        AlertDialog.Builder(this)
            .setTitle("আবেদন গ্রহণ করা হয়েছে")
            .setMessage(
                "আপনার আবেদন সফলভাবে জমা হয়েছে।\n\n" +
                        "আবেদন নম্বর: ${if (applicationId.isNotEmpty()) applicationId else "পাওয়া যায়নি"}\n\n" +
                        pdfMessage +
                        "\n\nপরবর্তী নির্দেশনার জন্য ক্লাবের সঙ্গে যোগাযোগ করুন।"
            )
            .setPositiveButton("ঠিক আছে") { _, _ ->
                finish()
            }
            .setCancelable(false)
            .show()
    }

    private fun showSubmitError(message: String) {
        AlertDialog.Builder(this)
            .setTitle("আবেদন জমা হয়নি")
            .setMessage(message)
            .setPositiveButton("ঠিক আছে", null)
            .show()
    }

    private fun buildErrorMessage(error: Exception): String {
        val message = error.message?.trim().orEmpty()

        if (message.isNotEmpty()) {
            return message
        }

        return "সার্ভারের সঙ্গে সংযোগ করা যায়নি। ইন্টারনেট পরীক্ষা করে আবার চেষ্টা করুন।"
    }

    override fun onDestroy() {
        super.onDestroy()
    }
}
