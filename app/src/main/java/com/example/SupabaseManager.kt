package com.example

import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.TimeUnit

object SupabaseManager {
    private const val TAG = "SupabaseManager"
    private val client = SupabaseClient.client
    private val missingTables: MutableSet<String> = ConcurrentHashMap.newKeySet()

    @Volatile var lastError: String? = null

    fun isTableKnownMissing(tableName: String): Boolean = missingTables.contains(tableName)

    fun markTableMissing(tableName: String) {
        missingTables.add(tableName)
    }

    fun clearMissingTables() {
        missingTables.clear()
    }

    private val jsonMediaType = "application/json; charset=utf-8".toMediaType()

    private fun JSONObject.toSnakeCaseKeys(): JSONObject {
        val newObj = JSONObject()
        val keys = this.keys()
        while (keys.hasNext()) {
            val key = keys.next()
            val value = this.get(key)
            if (key == "Hostel_Name") {
                newObj.put("Hostel_Name", value)
            } else {
                val snakeKey = key.replace(Regex("([a-z])([A-Z])"), "$1_$2").lowercase()
                newObj.put(snakeKey, value)
            }
        }
        return newObj
    }

    suspend fun getTable(tableName: String, queryParams: String = ""): JSONArray = withContext(Dispatchers.IO) {
        if (missingTables.contains(tableName)) {
            return@withContext JSONArray()
        }
        var attempts = 0
        while (attempts < 2) {
            attempts++
            try {
                val safeQueryParams = queryParams.replace(" ", "%20")
                val url = if (safeQueryParams.isBlank()) {
                    "${SupabaseConfig.restUrl}/$tableName"
                } else {
                    "${SupabaseConfig.restUrl}/$tableName?$safeQueryParams"
                }
                val requestBuilder = Request.Builder()
                    .url(url)
                    .get()

                SupabaseConfig.getHeaders().forEach { (k, v) -> requestBuilder.addHeader(k, v) }
                val request = requestBuilder.build()

                val response = client.newCall(request).execute()
                response.use { resp ->
                    val bodyStr = resp.body?.string() ?: "[]"
                    if (resp.isSuccessful) {
                        return@withContext if (bodyStr.trim().startsWith("[")) {
                            JSONArray(bodyStr)
                        } else if (bodyStr.trim().startsWith("{")) {
                            JSONArray().put(JSONObject(bodyStr))
                        } else {
                            JSONArray()
                        }
                    } else if (resp.code in 500..599) {
                        if (attempts < 2) {
                            delay(400)
                        } else {
                            Log.w(TAG, "Server error fetching $tableName: HTTP ${resp.code}")
                        }
                    } else {
                        if (resp.code == 404 || bodyStr.contains("PGRST205")) {
                            missingTables.add(tableName)
                            Log.i(TAG, "Table '$tableName' not found on Supabase; skipping repeated polling for this session.")
                        } else if (!bodyStr.contains("42703")) {
                            Log.w(TAG, "Notice fetching $tableName: HTTP ${resp.code} $bodyStr")
                        }
                        return@withContext JSONArray()
                    }
                }
            } catch (e: Exception) {
                if (e is kotlinx.coroutines.CancellationException || e.javaClass.name.contains("CancellationException")) {
                    throw e
                }
                if (attempts < 2) {
                    delay(400)
                } else {
                    Log.w(TAG, "Exception fetching $tableName: ${e.message}")
                }
            }
        }
        JSONArray()
    }

    suspend fun insertRecord(tableName: String, jsonObject: JSONObject): JSONObject? = withContext(Dispatchers.IO) {
        val snakeJson = jsonObject.toSnakeCaseKeys()
        val result = doInsert(tableName, snakeJson)
        if (result != null) return@withContext result

        val primaryInsertErr = lastError
        val idVal = snakeJson.optString("id").ifBlank { snakeJson.optString("number") }
        val idCol = if (snakeJson.optString("id").isNotBlank()) "id" else if (snakeJson.optString("number").isNotBlank()) "number" else null
        if (!idCol.isNullOrEmpty() && idVal.isNotBlank()) {
            if (doUpdate(tableName, idCol, idVal, snakeJson)) {
                return@withContext snakeJson
            }
        }
        if (primaryInsertErr != null && (lastError == null || lastError!!.contains("No matching record", ignoreCase = true))) {
            lastError = primaryInsertErr
        }
        null
    }

    suspend fun upsertRecord(tableName: String, filterColumn: String, filterValue: String, jsonObject: JSONObject): Pair<Boolean, String> = withContext(Dispatchers.IO) {
        val snakeColumn = if (filterColumn == "Hostel_Name") "Hostel_Name" else filterColumn.replace(Regex("([a-z])([A-Z])"), "$1_$2").lowercase()
        val snakeJson = jsonObject.toSnakeCaseKeys()
        
        val inserted = doInsert(tableName, snakeJson)
        if (inserted != null) return@withContext Pair(true, "Success")

        val insertErr = lastError

        val updated = doUpdate(tableName, snakeColumn, filterValue, snakeJson)
        if (updated) return@withContext Pair(true, "Success")

        val updateErr = lastError
        val finalErr = if (updateErr != null && !updateErr.contains("No matching record", ignoreCase = true)) {
            updateErr
        } else {
            insertErr ?: updateErr ?: "Failed to save record"
        }
        
        lastError = finalErr
        Pair(false, finalErr)
    }

    private fun doInsert(tableName: String, jsonObject: JSONObject): JSONObject? {
        val currentJson = JSONObject(jsonObject.toString())

        // Safety guard: Ensure notifications table always has non-empty title satisfying PostgreSQL NOT NULL constraint
        if (tableName == "notifications" && currentJson.optString("title").isBlank()) {
            val fallbackTitle = currentJson.optString("type").ifBlank { "Notification" }
            currentJson.put("title", fallbackTitle)
        }

        val idVal = currentJson.optString("id").ifBlank { currentJson.optString("number") }
        val idCol = if (currentJson.optString("id").isNotBlank()) "id" else if (currentJson.optString("number").isNotBlank()) "number" else null

        try {
            val url = "${SupabaseConfig.restUrl}/$tableName"
            val body = currentJson.toString().toRequestBody(jsonMediaType)
            val requestBuilder = Request.Builder()
                .url(url)
                .post(body)
            
            SupabaseConfig.getHeaders().forEach { (k, v) -> requestBuilder.addHeader(k, v) }
            requestBuilder.header("Prefer", "resolution=merge-duplicates,return=representation")
            val request = requestBuilder.build()

            val (isSuccess, bodyStr, statusCode) = client.newCall(request).execute().use { response ->
                Triple(response.isSuccessful, response.body?.string() ?: "{}", response.code)
            }

            if (isSuccess) {
                lastError = null
                return if (bodyStr.trim().startsWith("[")) {
                    val arr = JSONArray(bodyStr)
                    if (arr.length() > 0) arr.getJSONObject(0) else currentJson
                } else if (bodyStr.trim().startsWith("{")) {
                    JSONObject(bodyStr)
                } else {
                    currentJson
                }
            } else {
                lastError = parseSupabaseError(statusCode, bodyStr)
                val isDuplicate = statusCode == 409 ||
                        bodyStr.contains("duplicate key", ignoreCase = true) ||
                        bodyStr.contains("23505") ||
                        bodyStr.contains("already exists", ignoreCase = true) ||
                        bodyStr.contains("PGRST106") ||
                        bodyStr.contains("conflict", ignoreCase = true)

                if (isDuplicate && !idCol.isNullOrEmpty() && idVal.isNotBlank()) {
                    if (doUpdate(tableName, idCol, idVal, currentJson)) {
                        lastError = null
                        return currentJson
                    }
                }

                if (bodyStr.contains("PGRST205") || bodyStr.contains("42703")) {
                    Log.w(TAG, "Notice: table or column in $tableName not found in schema cache (PGRST205)")
                } else {
                    Log.e(TAG, "Error inserting into $tableName: HTTP $statusCode $bodyStr")
                }
                return null
            }
        } catch (e: Exception) {
            lastError = "Exception: ${e.message}"
            if (e is java.net.UnknownHostException || e is java.io.IOException) {
                Log.w(TAG, "Network exception inserting into $tableName: ${e.message}")
            } else {
                Log.e(TAG, "Exception inserting into $tableName", e)
            }
            return null
        }
    }

    private fun parseSupabaseError(statusCode: Int, bodyStr: String): String {
        return try {
            if (bodyStr.trim().startsWith("{")) {
                val obj = JSONObject(bodyStr)
                val code = obj.optString("code", "")
                val msg = obj.optString("message", "")
                val hint = obj.optString("hint", "")
                val details = obj.optString("details", "")
                buildString {
                    append("HTTP $statusCode")
                    if (code.isNotBlank()) append(" [$code]")
                    if (msg.isNotBlank()) append(": $msg")
                    if (details.isNotBlank() && details != "null") append(" | Details: $details")
                    if (hint.isNotBlank() && hint != "null") append(" | Hint: $hint")
                }
            } else {
                "HTTP $statusCode: $bodyStr"
            }
        } catch (e: Exception) {
            "HTTP $statusCode: $bodyStr"
        }
    }

    suspend fun updateRecord(tableName: String, filterColumn: String, filterValue: String, jsonObject: JSONObject): Boolean = withContext(Dispatchers.IO) {
        val snakeColumn = if (filterColumn == "Hostel_Name") "Hostel_Name" else filterColumn.replace(Regex("([a-z])([A-Z])"), "$1_$2").lowercase()
        val snakeJson = jsonObject.toSnakeCaseKeys()
        doUpdate(tableName, snakeColumn, filterValue, snakeJson)
    }

    private fun doUpdate(tableName: String, filterColumn: String, filterValue: String, jsonObject: JSONObject): Boolean {
        val currentJson = JSONObject(jsonObject.toString())
        try {
            val encodedVal = java.net.URLEncoder.encode(filterValue, "UTF-8").replace("+", "%20")
            val url = "${SupabaseConfig.restUrl}/$tableName?$filterColumn=eq.$encodedVal"
            val body = currentJson.toString().toRequestBody(jsonMediaType)
            val requestBuilder = Request.Builder()
                .url(url)
                .patch(body)
            
            SupabaseConfig.getHeaders().forEach { (k, v) -> requestBuilder.addHeader(k, v) }
            requestBuilder.header("Prefer", "return=representation")
            val request = requestBuilder.build()

            val (isSuccess, bodyStr, statusCode) = client.newCall(request).execute().use { response ->
                Triple(response.isSuccessful, response.body?.string() ?: "", response.code)
            }

            if (isSuccess) {
                if (bodyStr.trim() == "[]") {
                    lastError = "No matching record found for $filterColumn=$filterValue"
                    return false
                }
                lastError = null
                return true
            } else {
                lastError = parseSupabaseError(statusCode, bodyStr)
                if (bodyStr.contains("PGRST205") || bodyStr.contains("42703")) {
                    Log.w(TAG, "Notice: table or column in $tableName not found in schema cache (PGRST205)")
                } else {
                    Log.e(TAG, "Error updating $tableName ($filterColumn=$filterValue): HTTP $statusCode $bodyStr")
                }
                return false
            }
        } catch (e: Exception) {
            lastError = "Exception: ${e.message}"
            if (e is java.net.UnknownHostException || e is java.io.IOException) {
                Log.w(TAG, "Network exception updating $tableName: ${e.message}")
            } else {
                Log.e(TAG, "Exception updating $tableName", e)
            }
            return false
        }
    }

    suspend fun deleteRecord(tableName: String, filterColumn: String, filterValue: String): Boolean = withContext(Dispatchers.IO) {
        try {
            val encodedVal = java.net.URLEncoder.encode(filterValue, "UTF-8")
            val url = "${SupabaseConfig.restUrl}/$tableName?$filterColumn=eq.$encodedVal"
            val requestBuilder = Request.Builder()
                .url(url)
                .delete()
            
            SupabaseConfig.getHeaders().forEach { (k, v) -> requestBuilder.addHeader(k, v) }
            val request = requestBuilder.build()

            client.newCall(request).execute().use { response ->
                if (response.isSuccessful) return@withContext true
                // Try snake_case column name if filterColumn was camelCase
                val snakeColumn = filterColumn.replace(Regex("([a-z])([A-Z])"), "$1_$2").lowercase()
                if (snakeColumn != filterColumn) {
                    return@withContext deleteRecord(tableName, snakeColumn, filterValue)
                }
                false
            }
        } catch (e: Exception) {
            if (e is java.net.UnknownHostException || e is java.io.IOException) {
                Log.w(TAG, "Network exception deleting $tableName: ${e.message}")
            } else {
                Log.e(TAG, "Exception deleting $tableName", e)
            }
            false
        }
    }

    fun <T> pollTableFlow(
        pollIntervalMs: Long = 3000L,
        fetcher: suspend () -> T
    ): Flow<T> = flow {
        while (true) {
            try {
                val data = fetcher()
                emit(data)
            } catch (e: Exception) {
                Log.w(TAG, "Poll error: ${e.message}")
            }
            delay(pollIntervalMs)
        }
    }.flowOn(Dispatchers.IO)
}
