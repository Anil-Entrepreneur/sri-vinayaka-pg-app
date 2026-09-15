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
import java.util.concurrent.TimeUnit

object SupabaseManager {
    private const val TAG = "SupabaseManager"
    private val client = SupabaseClient.client

    @Volatile var lastError: String? = null

    private val jsonMediaType = "application/json; charset=utf-8".toMediaType()

    private fun JSONObject.toSnakeCaseKeys(): JSONObject {
        val newObj = JSONObject()
        val keys = this.keys()
        while (keys.hasNext()) {
            val key = keys.next()
            val value = this.get(key)
            val snakeKey = key.replace(Regex("([a-z])([A-Z])"), "$1_$2").lowercase()
            newObj.put(snakeKey, value)
        }
        return newObj
    }

    suspend fun getTable(tableName: String, queryParams: String = ""): JSONArray = withContext(Dispatchers.IO) {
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
                        if (!bodyStr.contains("PGRST205") && !bodyStr.contains("42703")) {
                            Log.w(TAG, "Notice fetching $tableName: HTTP ${resp.code} $bodyStr")
                        }
                        return@withContext JSONArray()
                    }
                }
            } catch (e: Exception) {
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

        val idVal = snakeJson.optString("id").ifBlank { snakeJson.optString("number") }
        val idCol = if (snakeJson.optString("id").isNotBlank()) "id" else if (snakeJson.optString("number").isNotBlank()) "number" else null
        if (!idCol.isNullOrEmpty() && idVal.isNotBlank()) {
            if (doUpdate(tableName, idCol, idVal, snakeJson)) {
                return@withContext snakeJson
            }
        }
        null
    }

    private fun extractMissingColumn(errorBody: String): String? {
        val patterns = listOf(
            Regex("Could not find the '([^']+)' column", RegexOption.IGNORE_CASE),
            Regex("Could not find column '([^']+)'", RegexOption.IGNORE_CASE),
            Regex("Could not find the ([a-zA-Z0-9_]+) column", RegexOption.IGNORE_CASE),
            Regex("column \"?([a-zA-Z0-9_]+)\"? of relation", RegexOption.IGNORE_CASE),
            Regex("column \"?([a-zA-Z0-9_]+)\"? does not exist", RegexOption.IGNORE_CASE),
            Regex("column '([a-zA-Z0-9_]+)' does not exist", RegexOption.IGNORE_CASE),
            Regex("Field '([^']+)' does not exist", RegexOption.IGNORE_CASE),
            Regex("Unknown column '([^']+)'", RegexOption.IGNORE_CASE),
            Regex("column \"?([a-zA-Z0-9_]+)\"? is specified more than once", RegexOption.IGNORE_CASE)
        )
        for (pattern in patterns) {
            val match = pattern.find(errorBody)
            if (match != null) {
                val col = match.groupValues[1]
                if (col.isNotBlank() && col != "null") return col
            }
        }
        return null
    }

    private fun autoFixJsonForRetry(currentJson: JSONObject, bodyStr: String): Boolean {
        var modified = false

        val missingCol = extractMissingColumn(bodyStr)
        if (missingCol != null && currentJson.has(missingCol)) {
            Log.w(TAG, "Column '$missingCol' not found in schema, stripping and retrying...")
            currentJson.remove(missingCol)
            modified = true
        }

        val invalidValueMatch = Regex("invalid input syntax for [^:]+: \"([^\"]*)\"", RegexOption.IGNORE_CASE).find(bodyStr)
        if (invalidValueMatch != null) {
            val invalidVal = invalidValueMatch.groupValues[1]
            val keysToRemove = mutableListOf<String>()
            val keys = currentJson.keys()
            while (keys.hasNext()) {
                val key = keys.next()
                if (currentJson.optString(key) == invalidVal) {
                    keysToRemove.add(key)
                }
            }
            for (key in keysToRemove) {
                Log.w(TAG, "Stripping field '$key' with invalid value '$invalidVal' and retrying...")
                currentJson.remove(key)
                modified = true
            }
        }

        val nullColMatch = Regex("null value in column \"([^\"]+)\"", RegexOption.IGNORE_CASE).find(bodyStr)
        if (nullColMatch != null) {
            val nullCol = nullColMatch.groupValues[1]
            if (currentJson.has(nullCol)) {
                Log.w(TAG, "Column '$nullCol' cannot be null, stripping key and retrying...")
                currentJson.remove(nullCol)
                modified = true
            } else if (nullCol == "id") {
                val generatedId = currentJson.optString("number").ifBlank { java.util.UUID.randomUUID().toString() }
                currentJson.put("id", generatedId)
                modified = true
            } else if (nullCol == "number") {
                val generatedNum = currentJson.optString("id").ifBlank { "101" }
                currentJson.put("number", generatedNum)
                modified = true
            }
        }

        if (bodyStr.contains("timestamp", ignoreCase = true) ||
            bodyStr.contains("date", ignoreCase = true) ||
            bodyStr.contains("integer", ignoreCase = true) ||
            bodyStr.contains("numeric", ignoreCase = true) ||
            bodyStr.contains("uuid", ignoreCase = true)) {
            val emptyKeysToRemove = mutableListOf<String>()
            val keys = currentJson.keys()
            while (keys.hasNext()) {
                val k = keys.next()
                if (currentJson.optString(k).isBlank() &&
                    (k.contains("date") || k.contains("time") || k.contains("at") || k.contains("id") || k.contains("amount") || k.contains("count"))) {
                    emptyKeysToRemove.add(k)
                }
            }
            for (k in emptyKeysToRemove) {
                Log.w(TAG, "Stripping empty string field '$k' to resolve PostgREST type error...")
                currentJson.remove(k)
                modified = true
            }
        }

        return modified
    }

    private fun doInsert(tableName: String, jsonObject: JSONObject): JSONObject? {
        val currentJson = JSONObject(jsonObject.toString())
        val idVal = currentJson.optString("id").ifBlank { currentJson.optString("number") }
        val idCol = if (currentJson.optString("id").isNotBlank()) "id" else if (currentJson.optString("number").isNotBlank()) "number" else null

        for (attempt in 0..10) {
            try {
                val url = "${SupabaseConfig.restUrl}/$tableName"
                val body = currentJson.toString().toRequestBody(jsonMediaType)
                val requestBuilder = Request.Builder()
                    .url(url)
                    .post(body)
                
                SupabaseConfig.getHeaders().forEach { (k, v) -> requestBuilder.addHeader(k, v) }
                requestBuilder.header("Prefer", "return=representation")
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
                    lastError = "HTTP $statusCode: $bodyStr"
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

                    if (autoFixJsonForRetry(currentJson, bodyStr)) {
                        Log.w(TAG, "Notice inserting into $tableName (retrying auto-fixed payload): HTTP $bodyStr")
                        continue
                    }

                    // If auto-fix didn't modify anything, try update as a final resort before giving up
                    if (!idCol.isNullOrEmpty() && idVal.isNotBlank()) {
                        if (doUpdate(tableName, idCol, idVal, currentJson)) {
                            lastError = null
                            return currentJson
                        }
                    }

                    Log.w(TAG, "Error inserting into $tableName: HTTP $bodyStr")
                    return null
                }
            } catch (e: Exception) {
                lastError = "Exception: ${e.message}"
                if (!idCol.isNullOrEmpty() && idVal.isNotBlank()) {
                    if (doUpdate(tableName, idCol, idVal, currentJson)) {
                        lastError = null
                        return currentJson
                    }
                }
                if (e is java.net.UnknownHostException || e is java.io.IOException) {
                    Log.w(TAG, "Network exception inserting into $tableName: ${e.message}")
                } else {
                    Log.e(TAG, "Exception inserting into $tableName", e)
                }
                return null
            }
        }
        return null
    }

    suspend fun updateRecord(tableName: String, filterColumn: String, filterValue: String, jsonObject: JSONObject): Boolean = withContext(Dispatchers.IO) {
        val snakeColumn = filterColumn.replace(Regex("([a-z])([A-Z])"), "$1_$2").lowercase()
        val snakeJson = jsonObject.toSnakeCaseKeys()
        val success = doUpdate(tableName, snakeColumn, filterValue, snakeJson)
        if (success) return@withContext true

        // Fallback: If update failed (e.g. record does not exist yet), try inserting
        val inserted = doInsert(tableName, snakeJson)
        inserted != null
    }

    private fun doUpdate(tableName: String, filterColumn: String, filterValue: String, jsonObject: JSONObject): Boolean {
        val currentJson = JSONObject(jsonObject.toString())
        for (attempt in 0..10) {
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

                val (isSuccess, bodyStr) = client.newCall(request).execute().use { response ->
                    Pair(response.isSuccessful, response.body?.string() ?: "")
                }

                if (isSuccess) {
                    if (bodyStr.trim() == "[]") {
                        lastError = "No matching record found for $filterColumn=$filterValue"
                        return false
                    }
                    lastError = null
                    return true
                } else {
                    lastError = "HTTP Update Error: $bodyStr"
                    if (autoFixJsonForRetry(currentJson, bodyStr)) {
                        Log.w(TAG, "Notice updating $tableName ($filterColumn=$filterValue) (retrying auto-fixed payload): HTTP $bodyStr")
                        continue
                    }
                    Log.w(TAG, "Error updating $tableName ($filterColumn=$filterValue): HTTP $bodyStr")
                    return false
                }
            } catch (e: Exception) {
                if (e is java.net.UnknownHostException || e is java.io.IOException) {
                    Log.w(TAG, "Network exception updating $tableName: ${e.message}")
                } else {
                    Log.e(TAG, "Exception updating $tableName", e)
                }
                return false
            }
        }
        return false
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
