package com.amirpurpragati.jubosangha

import android.app.Activity
import android.app.AlertDialog
import android.app.ProgressDialog
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.core.content.FileProvider
import okhttp3.Call
import okhttp3.Callback
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream
import java.io.IOException

object AppUpdater {

    private const val VERSION_JSON_URL =
        "https://raw.githubusercontent.com/mojahid6074-star/amirpur-app/master/version.json"

    private val client = OkHttpClient()

    fun checkForUpdate(activity: Activity) {
        val request = Request.Builder()
            .url(VERSION_JSON_URL)
            .build()

        client.newCall(request).enqueue(object : Callback {
            override fun onFailure(call: Call, e: IOException) {
                // নেটওয়ার্ক না থাকলে বা এরর এলে চুপচাপ থাকবে, অ্যাপ ক্র্যাশ করবে না
            }

            override fun onResponse(call: Call, response: Response) {
                response.use {
                    if (!it.isSuccessful) return
                    val body = it.body?.string() ?: return

                    try {
                        val json = JSONObject(body)
                        val latestVersionCode = json.optInt("latestVersionCode", -1)
                        val latestVersionName = json.optString("latestVersionName", "")
                        val apkUrl = json.optString("apkUrl", "")
                        val message = json.optString(
                            "message",
                            "অ্যাপের নতুন আপডেট (v$latestVersionName) এসেছে। এখনই আপডেট করে নিন।"
                        )

                        val currentVersionCode = getCurrentVersionCode(activity)
                        if (latestVersionCode > currentVersionCode && apkUrl.isNotBlank()) {
                            activity.runOnUiThread {
                                if (!activity.isFinishing && !activity.isDestroyed) {
                                    showUpdateDialog(activity, latestVersionName, message, apkUrl)
                                }
                            }
                        }
                    } catch (_: Exception) {
                    }
                }
            }
        })
    }

    private fun getCurrentVersionCode(activity: Activity): Int {
        val packageInfo = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            activity.packageManager.getPackageInfo(
                activity.packageName,
                android.content.pm.PackageManager.PackageInfoFlags.of(0)
            )
        } else {
            @Suppress("DEPRECATION")
            activity.packageManager.getPackageInfo(activity.packageName, 0)
        }

        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            packageInfo.longVersionCode.toInt()
        } else {
            @Suppress("DEPRECATION")
            packageInfo.versionCode
        }
    }

    private fun showUpdateDialog(
        activity: Activity,
        versionName: String,
        message: String,
        apkUrl: String
    ) {
        AlertDialog.Builder(activity)
            .setTitle("নতুন আপডেট (v$versionName)")
            .setMessage(message)
            .setCancelable(false)
            .setPositiveButton("Update") { _, _ ->
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O &&
                    !activity.packageManager.canRequestPackageInstalls()
                ) {
                    val intent = Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES).apply {
                        data = Uri.parse("package:${activity.packageName}")
                    }
                    activity.startActivity(intent)
                } else {
                    downloadAndInstallApk(activity, apkUrl)
                }
            }
            .setNegativeButton("পরে", null)
            .show()
    }

    private fun downloadAndInstallApk(activity: Activity, apkUrl: String) {
        val progressDialog = ProgressDialog(activity).apply {
            setMessage("আপডেট ডাউনলোড হচ্ছে...")
            setCancelable(false)
            show()
        }

        val request = Request.Builder().url(apkUrl).build()
        client.newCall(request).enqueue(object : Callback {
            override fun onFailure(call: Call, e: IOException) {
                activity.runOnUiThread {
                    progressDialog.dismiss()
                    AlertDialog.Builder(activity)
                        .setTitle("ডাউনলোড ব্যর্থ")
                        .setMessage("আপডেট ফাইল ডাউনলোড করা যায়নি। ইন্টারনেট সংযোগ পরীক্ষা করুন।")
                        .setPositiveButton("ঠিক আছে", null)
                        .show()
                }
            }

            override fun onResponse(call: Call, response: Response) {
                response.use { res ->
                    if (!res.isSuccessful || res.body == null) {
                        onFailure(call, IOException("HTTP ${res.code}"))
                        return
                    }

                    val outputDir = activity.getExternalFilesDir(null)
                    val apkFile = File(outputDir, "app-update.apk")

                    try {
                        res.body!!.byteStream().use { input ->
                            FileOutputStream(apkFile).use { output ->
                                val buffer = ByteArray(8192)
                                var read: Int
                                while (input.read(buffer).also { read = it } != -1) {
                                    output.write(buffer, 0, read)
                                }
                                output.flush()
                            }
                        }

                        activity.runOnUiThread {
                            progressDialog.dismiss()
                            installApk(activity, apkFile)
                        }
                    } catch (e: Exception) {
                        onFailure(call, IOException(e))
                    }
                }
            }
        })
    }

    private fun installApk(activity: Activity, apkFile: File) {
        val apkUri: Uri = FileProvider.getUriForFile(
            activity,
            "${activity.packageName}.provider",
            apkFile
        )

        val intent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(apkUri, "application/vnd.android.package-archive")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }

        activity.startActivity(intent)
    }
}