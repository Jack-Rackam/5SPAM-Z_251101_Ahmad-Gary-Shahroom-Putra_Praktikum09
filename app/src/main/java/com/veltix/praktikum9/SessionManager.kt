package com.veltix.praktikum9

import android.content.Context
import android.content.SharedPreferences

// Sesi member disimpan di SharedPreferences, bukan di SQLite.
class SessionManager(context: Context) {

    private val prefs: SharedPreferences =
        context.getSharedPreferences(FILE_NAME, Context.MODE_PRIVATE)

    fun save(token: String, name: String, email: String, memberId: String) {
        prefs.edit()
            .putString(KEY_TOKEN, token)
            .putString(KEY_NAME, name)
            .putString(KEY_EMAIL, email)
            .putString(KEY_MEMBER_ID, memberId)
            .apply()
    }

    fun token(): String? = prefs.getString(KEY_TOKEN, null)

    fun name(): String = prefs.getString(KEY_NAME, "").orEmpty()

    fun email(): String = prefs.getString(KEY_EMAIL, "").orEmpty()

    fun memberId(): String = prefs.getString(KEY_MEMBER_ID, "").orEmpty()

    fun isLoggedIn(): Boolean = !token().isNullOrBlank()

    // Password tidak pernah disimpan; yang dihapus hanya salinan sesi.
    fun clear() {
        prefs.edit().clear().apply()
    }

    companion object {
        private const val FILE_NAME = "member_session"
        private const val KEY_TOKEN = "access_token"
        private const val KEY_NAME = "name"
        private const val KEY_EMAIL = "email"
        private const val KEY_MEMBER_ID = "member_id"
    }
}