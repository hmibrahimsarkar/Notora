package com.example.data.pref

import android.content.Context
import android.content.SharedPreferences
import java.security.MessageDigest

class AppPrefs(context: Context) {

    private val prefs: SharedPreferences =
        context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)

    var isDarkMode: Boolean
        get() = prefs.getBoolean(KEY_DARK_MODE, false)
        set(value) = prefs.edit().putBoolean(KEY_DARK_MODE, value).apply()

    var defaultFont: String
        get() = prefs.getString(KEY_DEFAULT_FONT, "default") ?: "default"
        set(value) = prefs.edit().putString(KEY_DEFAULT_FONT, value).apply()

    var hiddenPasswordHash: String?
        get() = prefs.getString(KEY_HIDDEN_PASSWORD_HASH, null)
        set(value) = prefs.edit().putString(KEY_HIDDEN_PASSWORD_HASH, value).apply()

    var githubRepo: String
        get() = prefs.getString(KEY_GITHUB_REPO, DEFAULT_GITHUB_REPO) ?: DEFAULT_GITHUB_REPO
        set(value) = prefs.edit().putString(KEY_GITHUB_REPO, value).apply()

    fun hasPassword(): Boolean {
        return !hiddenPasswordHash.isNull_orEmpty()
    }

    fun verifyPassword(password: String): Boolean {
        val storedHash = hiddenPasswordHash ?: return false
        return hashPassword(password) == storedHash
    }

    fun savePassword(password: String) {
        hiddenPasswordHash = hashPassword(password)
    }

    companion object {
        private const val PREF_NAME = "kavyalok_prefs"
        private const val KEY_DARK_MODE = "key_dark_mode"
        private const val KEY_DEFAULT_FONT = "key_default_font"
        private const val KEY_HIDDEN_PASSWORD_HASH = "key_hidden_password_hash"
        private const val KEY_GITHUB_REPO = "key_github_repo"
        const val DEFAULT_GITHUB_REPO = "tasibsarkar/Flow_notes"

        fun hashPassword(password: String): String {
            val bytes = password.toByteArray()
            val md = MessageDigest.getInstance("SHA-256")
            val digest = md.digest(bytes)
            return digest.fold("") { str, it -> str + "%02x".format(it) }
        }
    }
}

private fun String?.isNull_orEmpty(): Boolean = this == null || this.isEmpty()
