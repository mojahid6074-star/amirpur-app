package com.amirpurpragati.jubosangha

import android.content.Context

class UpdateManager {

    fun getCurrentVersionCode(context: Context): Long {
        val packageInfo = context.packageManager
            .getPackageInfo(context.packageName, 0)

        return if (android.os.Build.VERSION.SDK_INT >= 28) {
            packageInfo.longVersionCode
        } else {
            @Suppress("DEPRECATION")
            packageInfo.versionCode.toLong()
        }
    }
}