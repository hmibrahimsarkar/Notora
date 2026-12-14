package com.example.utils

import android.app.Activity
import android.app.Dialog
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.net.Uri
import android.view.KeyEvent
import android.view.LayoutInflater
import android.view.View
import android.view.Window
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import com.example.BuildConfig
import com.example.R
import com.example.data.pref.AppPrefs
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.net.HttpURLConnection
import java.net.URL

data class AppReleaseInfo(
    val tagName: String,
    val releaseTitle: String,
    val releaseNotes: String,
    val apkDownloadUrl: String,
    val htmlUrl: String
)

object UpdateChecker {

    fun checkForUpdate(activity: Activity, isManualCheck: Boolean = false) {
        val appPrefs = AppPrefs(activity)
        val repo = appPrefs.githubRepo.ifBlank { AppPrefs.DEFAULT_GITHUB_REPO }
        val currentVersion = BuildConfig.VERSION_NAME

        CoroutineScope(Dispatchers.IO).launch {
            try {
                val releaseInfo = fetchLatestRelease(repo)

                withContext(Dispatchers.Main) {
                    if (releaseInfo != null && isNewerVersion(releaseInfo.tagName, currentVersion)) {
                        showForcedUpdateDialog(activity, releaseInfo, currentVersion)
                    } else {
                        if (isManualCheck) {
                            Toast.makeText(
                                activity,
                                "অভিনন্দন! আপনার অ্যাপটি ইতিমধ্যে সর্বশেষ সংস্করণে (v$currentVersion) আপডেট করা আছে।",
                                Toast.LENGTH_LONG
                            ).show()
                        }
                    }
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    if (isManualCheck) {
                        Toast.makeText(
                            activity,
                            "ইন্টারনেট সংযোগ পাওয়া যায়নি বা আপডেট তথ্য লোড করা যায়নি।",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }
            }
        }
    }

    private fun fetchLatestRelease(repo: String): AppReleaseInfo? {
        val urlString = "https://api.github.com/repos/$repo/releases/latest"
        val url = URL(urlString)
        val conn = (url.openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            connectTimeout = 8000
            readTimeout = 8000
            setRequestProperty("Accept", "application/vnd.github.v3+json")
            setRequestProperty("User-Agent", "Notora-Android-App")
        }

        if (conn.responseCode != HttpURLConnection.HTTP_OK) {
            return null
        }

        val reader = BufferedReader(InputStreamReader(conn.inputStream))
        val response = StringBuilder()
        var line: String?
        while (reader.readLine().also { line = it } != null) {
            response.append(line)
        }
        reader.close()

        val json = JSONObject(response.toString())
        val tagName = json.optString("tag_name", "")
        val title = json.optString("name", tagName)
        val body = json.optString("body", "নতুন আপডেট ও উন্নত পারফরম্যান্স।")
        val htmlUrl = json.optString("html_url", "")

        var apkUrl = htmlUrl
        val assetsArray = json.optJSONArray("assets")
        if (assetsArray != null) {
            for (i in 0 until assetsArray.length()) {
                val asset = assetsArray.getJSONObject(i)
                val name = asset.optString("name", "")
                if (name.endsWith(".apk", ignoreCase = true)) {
                    apkUrl = asset.optString("browser_download_url", htmlUrl)
                    break
                }
            }
        }

        return AppReleaseInfo(
            tagName = tagName,
            releaseTitle = title,
            releaseNotes = body,
            apkDownloadUrl = apkUrl,
            htmlUrl = htmlUrl
        )
    }

    fun isNewerVersion(latestTag: String, currentVersion: String): Boolean {
        val cleanLatest = latestTag.trim().removePrefix("v").removePrefix("V")
        val cleanCurrent = currentVersion.trim().removePrefix("v").removePrefix("V")
        if (cleanLatest.isBlank() || cleanLatest == cleanCurrent) return false

        val latestParts = cleanLatest.split(".").mapNotNull { it.toIntOrNull() }
        val currentParts = cleanCurrent.split(".").mapNotNull { it.toIntOrNull() }

        val maxLen = maxOf(latestParts.size, currentParts.size)
        for (i in 0 until maxLen) {
            val l = latestParts.getOrElse(i) { 0 }
            val c = currentParts.getOrElse(i) { 0 }
            if (l > c) return true
            if (l < c) return false
        }
        return false
    }

    private fun showForcedUpdateDialog(activity: Activity, release: AppReleaseInfo, currentVersion: String) {
        if (activity.isFinishing || activity.isDestroyed) return

        val dialog = Dialog(activity)
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE)

        val dialogView = LayoutInflater.from(activity).inflate(R.layout.dialog_forced_update, null)
        dialog.setContentView(dialogView)

        // Make completely uncancelable - cannot be dismissed by touching outside or back button
        dialog.setCancelable(false)
        dialog.setCanceledOnTouchOutside(false)

        dialog.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        dialog.window?.setLayout(
            (activity.resources.displayMetrics.widthPixels * 0.90).toInt(),
            android.view.ViewGroup.LayoutParams.WRAP_CONTENT
        )

        val tvVersionCompare = dialogView.findViewById<TextView>(R.id.tv_version_compare)
        val tvReleaseNotes = dialogView.findViewById<TextView>(R.id.tv_release_notes)
        val btnUpdateNow = dialogView.findViewById<Button>(R.id.btn_update_now)
        val btnExitApp = dialogView.findViewById<Button>(R.id.btn_exit_app)

        val cleanLatest = release.tagName.removePrefix("v")
        val cleanCurrent = currentVersion.removePrefix("v")
        tvVersionCompare.text = "বর্তমান: v$cleanCurrent  ➔  নতুন: v$cleanLatest"
        tvReleaseNotes.text = release.releaseNotes.ifBlank { "নতুন সংস্করণ ও পারফরম্যান্স আপডেট উপলব্ধ।" }

        btnUpdateNow.setOnClickListener {
            try {
                val targetUrl = release.apkDownloadUrl.ifBlank { release.htmlUrl }
                val intent = Intent(Intent.ACTION_VIEW, Uri.parse(targetUrl))
                activity.startActivity(intent)
            } catch (e: Exception) {
                Toast.makeText(activity, "লিংক খুলতে সমস্যা হয়েছে। অনুগ্রহ করে ব্রাউজার চেক করুন।", Toast.LENGTH_SHORT).show()
            }
        }

        btnExitApp.setOnClickListener {
            dialog.dismiss()
            activity.finishAffinity()
        }

        dialog.setOnKeyListener { _, keyCode, _ ->
            if (keyCode == KeyEvent.KEYCODE_BACK) {
                // If user tries to press Back, exit the entire app
                dialog.dismiss()
                activity.finishAffinity()
                true
            } else {
                false
            }
        }

        dialog.show()
    }
}
