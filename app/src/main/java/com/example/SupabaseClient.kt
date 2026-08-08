package com.example

import android.util.Log
import okhttp3.Interceptor
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import okhttp3.Response
import okio.Buffer
import java.io.IOException
import java.util.concurrent.TimeUnit

/**
 * SupabaseClient manager class that provides an OkHttpClient instance
 * with detailed logging for all API requests and responses to help diagnose
 * data persistence and UI display issues.
 */
object SupabaseClient {
    private const val TAG = "SupabaseClient"
    private val jsonMediaType = "application/json; charset=utf-8".toMediaType()

    /**
     * Custom Interceptor to log detailed information for every Supabase HTTP call:
     * - Request URL, Method, Headers, Request Body
     * - Response Status Code, Execution Time, Response Headers, Response Body
     * - Error diagnostics for HTTP 4xx/5xx responses
     */
    private class LoggingInterceptor : Interceptor {
        @Throws(IOException::class)
        override fun intercept(chain: Interceptor.Chain): Response {
            val request = chain.request()
            val startTime = System.currentTimeMillis()

            // 1. Log Request
            val requestBodyString = request.body?.let { body ->
                try {
                    val buffer = Buffer()
                    body.writeTo(buffer)
                    buffer.readUtf8()
                } catch (e: Exception) {
                    "[Error reading body: ${e.message}]"
                }
            } ?: ""

            Log.d(TAG, "--> [REQUEST] ${request.method} ${request.url}")
            request.headers.forEach { (name, value) ->
                // Mask sensitive authorization key slightly if needed, or print full for debug
                if (name.equals("apikey", ignoreCase = true) || name.equals("Authorization", ignoreCase = true)) {
                    val masked = if (value.length > 15) "${value.take(10)}...${value.takeLast(4)}" else value
                    Log.d(TAG, "    Header $name: $masked")
                } else {
                    Log.d(TAG, "    Header $name: $value")
                }
            }
            if (requestBodyString.isNotBlank()) {
                Log.d(TAG, "    Body: $requestBodyString")
            }

            // 2. Execute Call
            val response: Response
            try {
                response = chain.proceed(request)
            } catch (e: Exception) {
                val duration = System.currentTimeMillis() - startTime
                if (e is java.net.UnknownHostException) {
                    Log.w(TAG, "<-- [NETWORK UNREACHABLE] ${request.method} ${request.url} failed (${duration}ms): Unable to resolve hostname")
                } else {
                    Log.w(TAG, "<-- [FAILURE] ${request.method} ${request.url} failed (${duration}ms): ${e.message}")
                }
                throw e
            }

            val duration = System.currentTimeMillis() - startTime

            // 3. Peek/Extract Response Body without consuming stream
            val responseBody = response.body
            val responseBodyString = try {
                val source = responseBody?.source()
                source?.request(Long.MAX_VALUE) // Buffer the entire body
                val buffer = source?.buffer
                buffer?.clone()?.readUtf8() ?: ""
            } catch (e: Exception) {
                "[Error reading response body: ${e.message}]"
            }

            // 4. Log Response Details
            if (response.isSuccessful) {
                Log.d(TAG, "<-- [RESPONSE ${response.code}] ${request.method} ${request.url} (${duration}ms)")
                if (responseBodyString.isNotBlank()) {
                    Log.d(TAG, "    Response Body: $responseBodyString")
                }
            } else {
                Log.w(TAG, "<-- [STATUS ${response.code}] ${request.method} ${request.url} (${duration}ms)")
                Log.w(TAG, "    Response Headers: ${response.headers}")
                Log.w(TAG, "    Response Error Body: $responseBodyString")

                // Diagnostic guidance based on common Supabase / PostgREST status codes
                when (response.code) {
                    401 -> Log.w(TAG, "    DIAGNOSTIC [401 Unauthorized]: Check Supabase API Key or Auth Token.")
                    403 -> Log.w(TAG, "    DIAGNOSTIC [403 Forbidden]: Row Level Security (RLS) policy may be blocking access/insertion.")
                    404 -> Log.w(TAG, "    DIAGNOSTIC [404 Not Found]: Table does not exist in Supabase REST endpoint.")
                    409 -> Log.w(TAG, "    DIAGNOSTIC [409 Conflict]: Primary key or unique constraint violation.")
                    400, 422 -> Log.w(TAG, "    DIAGNOSTIC [400/422 Bad Request/Unprocessable]: Schema mismatch or invalid column/data type.")
                    500, 502, 503, 504 -> Log.w(TAG, "    DIAGNOSTIC [5xx Server Error]: Supabase service or database internal error.")
                }
            }

            return response
        }
    }

    /**
     * Shared OkHttpClient instance configured with detailed LoggingInterceptor.
     */
    val client: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .writeTimeout(15, TimeUnit.SECONDS)
        .addInterceptor(LoggingInterceptor())
        .build()

    /**
     * Helper to execute GET request with detailed logging
     * @return Pair(statusCode, responseBody)
     */
    fun executeGet(url: String, headers: Map<String, String> = emptyMap()): Pair<Int, String> {
        val requestBuilder = Request.Builder().url(url).get()
        headers.forEach { (k, v) -> requestBuilder.addHeader(k, v) }
        return execute(requestBuilder.build())
    }

    /**
     * Helper to execute POST request with detailed logging
     * @return Pair(statusCode, responseBody)
     */
    fun executePost(url: String, bodyJson: String, headers: Map<String, String> = emptyMap()): Pair<Int, String> {
        val requestBody = bodyJson.toRequestBody(jsonMediaType)
        val requestBuilder = Request.Builder().url(url).post(requestBody)
        headers.forEach { (k, v) -> requestBuilder.addHeader(k, v) }
        return execute(requestBuilder.build())
    }

    /**
     * Helper to execute PATCH request with detailed logging
     * @return Pair(statusCode, responseBody)
     */
    fun executePatch(url: String, bodyJson: String, headers: Map<String, String> = emptyMap()): Pair<Int, String> {
        val requestBody = bodyJson.toRequestBody(jsonMediaType)
        val requestBuilder = Request.Builder().url(url).patch(requestBody)
        headers.forEach { (k, v) -> requestBuilder.addHeader(k, v) }
        return execute(requestBuilder.build())
    }

    /**
     * Helper to execute DELETE request with detailed logging
     * @return Pair(statusCode, responseBody)
     */
    fun executeDelete(url: String, headers: Map<String, String> = emptyMap()): Pair<Int, String> {
        val requestBuilder = Request.Builder().url(url).delete()
        headers.forEach { (k, v) -> requestBuilder.addHeader(k, v) }
        return execute(requestBuilder.build())
    }

    /**
     * Execute a built OkHttp Request using the logged client and return Pair(code, body)
     */
    fun execute(request: Request): Pair<Int, String> {
        return try {
            client.newCall(request).execute().use { response ->
                val bodyStr = response.body?.string() ?: ""
                Pair(response.code, bodyStr)
            }
        } catch (e: Exception) {
            if (e is java.net.UnknownHostException || e is java.io.IOException) {
                Log.w(TAG, "Network request exception to ${request.url}: ${e.message}")
            } else {
                Log.e(TAG, "Exception executing request to ${request.url}: ${e.message}", e)
            }
            Pair(-1, e.message ?: "Unknown Exception")
        }
    }
}
