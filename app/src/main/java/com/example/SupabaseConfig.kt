package com.example

import android.content.Context

object SupabaseConfig {
    private var customUrl: String? = null
    private var customApiKey: String? = null

    fun init(context: Context) {
        val prefs = context.getSharedPreferences("supabase_prefs", Context.MODE_PRIVATE)
        customUrl = prefs.getString("custom_url", null)
        customApiKey = prefs.getString("custom_api_key", null)
    }

    fun saveConfig(context: Context, newUrl: String, newApiKey: String) {
        val prefs = context.getSharedPreferences("supabase_prefs", Context.MODE_PRIVATE)
        prefs.edit()
            .putString("custom_url", newUrl.trim())
            .putString("custom_api_key", newApiKey.trim())
            .apply()
        customUrl = newUrl.trim()
        customApiKey = newApiKey.trim()
    }

    val url: String
        get() = customUrl.takeIf { !it.isNullOrBlank() }
            ?: BuildConfig.SUPABASE_URL.ifBlank { "https://cedclsdnppmfrvhszxll.supabase.co" }

    val apiKey: String
        get() = customApiKey.takeIf { !it.isNullOrBlank() }
            ?: BuildConfig.SUPABASE_KEY.ifBlank { "sb_publishable_g9oZzWBatMnS7p4ffB8eng_dvLRCnzt" }

    val restUrl: String
        get() = "${url.trimEnd('/')}/rest/v1"

    val authUrl: String
        get() = "${url.trimEnd('/')}/auth/v1"

    val storageUrl: String
        get() = "${url.trimEnd('/')}/storage/v1"

    fun getHeaders(): Map<String, String> {
        val key = apiKey
        return mapOf(
            "apikey" to key,
            "Authorization" to "Bearer $key",
            "Content-Type" to "application/json",
            "Prefer" to "return=representation"
        )
    }
}

