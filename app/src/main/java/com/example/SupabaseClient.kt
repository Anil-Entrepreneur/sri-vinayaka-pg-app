package com.example

import android.util.Log
import okhttp3.ConnectionPool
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
 * Shared SupabaseClient manager providing tuned OkHttpClient instances with
 * connection pooling and debug-only payload logging to avoid buffering large
 * response bodies in production builds.
 */
object SupabaseClient {
    private const val TAG = "SupabaseClient"
    private val jsonMediaType = "application/json; charset=utf-8".toMediaType()
    private val sharedConnectionPool = ConnectionPool(5, 5, TimeUnit.MINUTES)

    /**
     * Custom Interceptor to log detailed request/response payloads in DEBUG builds only.
     * In release builds, skips body buffering/cloning to eliminate extra latency and memory churn.
     */
    private class LoggingInterceptor : Interceptor {
        @Throws(IOException::class)
        override fun intercept(chain: Interceptor.Chain): Response {
            val request = chain.request()
            if (!BuildConfig.DEBUG) {
                return chain.proceed(request)
            }

            val startTime = System.currentTimeMillis()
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
            val responseBody = response.body
            val contentLength = responseBody?.contentLength() ?: -1L

            if (response.isSuccessful) {
                Log.d(TAG, "<-- [RESPONSE ${response.code}] ${request.method} ${request.url} (${duration}ms, ${contentLength}B)")
            } else {
                val errorSnippet = try {
                    val source = responseBody?.source()
                    source?.request(4096)
                    source?.buffer?.clone()?.readUtf8()?.take(512) ?: ""
                } catch (e: Exception) {
                    "[Error reading response body: ${e.message}]"
                }
                Log.w(TAG, "<-- [STATUS ${response.code}] ${request.method} ${request.url} (${duration}ms)")
                Log.w(TAG, "    Response Error Body: $errorSnippet")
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
     * Shared OkHttpClient instance for all Supabase REST, Storage, Edge Function, and WebSocket calls.
     */
    val client: OkHttpClient = OkHttpClient.Builder()
        .connectionPool(sharedConnectionPool)
        .retryOnConnectionFailure(true)
        .connectTimeout(10, TimeUnit.SECONDS)
        .readTimeout(12, TimeUnit.SECONDS)
        .writeTimeout(12, TimeUnit.SECONDS)
        .addInterceptor(LoggingInterceptor())
        .build()

    /**
     * Shared download client derived from [client]'s dispatcher/connection pool with longer read timeout
     * and no body-logging overhead for large binary APK downloads.
     */
    val downloadClient: OkHttpClient = OkHttpClient.Builder()
        .connectionPool(sharedConnectionPool)
        .retryOnConnectionFailure(true)
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .writeTimeout(30, TimeUnit.SECONDS)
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
