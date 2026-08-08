package com.example

import android.content.Context
import android.content.SharedPreferences
import android.util.Log
import org.json.JSONObject

object SessionManager {
    private const val TAG = "SessionManager"
    private const val PREF_NAME = "sri_vinayaka_pg_session"
    
    private const val KEY_IS_LOGGED_IN = "is_logged_in"
    private const val KEY_USER_ROLE = "user_role"
    private const val KEY_USER_ID = "user_id"
    private const val KEY_USER_NAME = "user_name"
    private const val KEY_USER_PHONE = "user_phone"
    private const val KEY_USER_JSON = "user_json"

    private lateinit var preferences: SharedPreferences

    fun init(context: Context) {
        try {
            preferences = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
            Log.d(TAG, "SessionManager initialized")
        } catch (e: Exception) {
            Log.e(TAG, "Failed to initialize SessionManager", e)
        }
    }

    fun saveUserSession(role: String, id: String, name: String, phone: String, userJsonStr: String) {
        try {
            if (!::preferences.isInitialized) return
            preferences.edit().apply {
                putBoolean(KEY_IS_LOGGED_IN, true)
                putString(KEY_USER_ROLE, role)
                putString(KEY_USER_ID, id)
                putString(KEY_USER_NAME, name)
                putString(KEY_USER_PHONE, phone)
                putString(KEY_USER_JSON, userJsonStr)
                apply()
            }
            Log.d(TAG, "User session saved for $name ($role)")
        } catch (e: Exception) {
            Log.e(TAG, "Failed to save user session", e)
        }
    }

    fun isLoggedIn(): Boolean {
        return try {
            if (::preferences.isInitialized) {
                preferences.getBoolean(KEY_IS_LOGGED_IN, false)
            } else false
        } catch (e: Exception) {
            Log.e(TAG, "Error checking isLoggedIn", e)
            false
        }
    }

    fun getUserRole(): String {
        return try {
            if (::preferences.isInitialized) {
                preferences.getString(KEY_USER_ROLE, "") ?: ""
            } else ""
        } catch (e: Exception) {
            Log.e(TAG, "Error getting user role", e)
            ""
        }
    }

    fun getUserId(): String {
        return try {
            if (::preferences.isInitialized) {
                preferences.getString(KEY_USER_ID, "") ?: ""
            } else ""
        } catch (e: Exception) {
            Log.e(TAG, "Error getting user id", e)
            ""
        }
    }

    fun getUserName(): String {
        return try {
            if (::preferences.isInitialized) {
                preferences.getString(KEY_USER_NAME, "") ?: ""
            } else ""
        } catch (e: Exception) {
            Log.e(TAG, "Error getting user name", e)
            ""
        }
    }

    fun getUserPhone(): String {
        return try {
            if (::preferences.isInitialized) {
                preferences.getString(KEY_USER_PHONE, "") ?: ""
            } else ""
        } catch (e: Exception) {
            Log.e(TAG, "Error getting user phone", e)
            ""
        }
    }

    fun getUserJson(): String {
        return try {
            if (::preferences.isInitialized) {
                preferences.getString(KEY_USER_JSON, "") ?: ""
            } else ""
        } catch (e: Exception) {
            Log.e(TAG, "Error getting user JSON", e)
            ""
        }
    }

    fun clearSession() {
        try {
            if (!::preferences.isInitialized) return
            preferences.edit().apply {
                clear()
                apply()
            }
            Log.d(TAG, "User session cleared")
        } catch (e: Exception) {
            Log.e(TAG, "Failed to clear user session", e)
        }
    }
}
