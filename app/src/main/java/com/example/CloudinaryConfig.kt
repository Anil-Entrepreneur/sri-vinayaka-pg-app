package com.example

import android.content.Context
import android.net.Uri
import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import java.security.MessageDigest

object CloudinaryConfig {
    private const val TAG = "CloudinaryConfig"
    private const val PREFS_NAME = "cloudinary_prefs"

    private var customCloudName: String? = null
    private var customUploadPreset: String? = null
    private var customApiKey: String? = null
    private var customApiSecret: String? = null

    fun init(context: Context) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        customCloudName = prefs.getString("cloud_name", null)
        customUploadPreset = prefs.getString("upload_preset", null)
        customApiKey = prefs.getString("api_key", null)
        customApiSecret = prefs.getString("api_secret", null)
    }

    fun saveConfig(
        context: Context,
        cloudName: String,
        uploadPreset: String,
        apiKey: String = "",
        apiSecret: String = ""
    ) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit()
            .putString("cloud_name", cloudName.trim())
            .putString("upload_preset", uploadPreset.trim())
            .putString("api_key", apiKey.trim())
            .putString("api_secret", apiSecret.trim())
            .apply()
        customCloudName = cloudName.trim()
        customUploadPreset = uploadPreset.trim()
        customApiKey = apiKey.trim()
        customApiSecret = apiSecret.trim()
    }

    val cloudName: String
        get() = customCloudName.takeIf { !it.isNullOrBlank() }
            ?: "rtqmntby"

    val uploadPreset: String
        get() = customUploadPreset.takeIf { !it.isNullOrBlank() }
            ?: "cloudinary-sign"

    val apiKey: String
        get() = customApiKey.orEmpty()

    val apiSecret: String
        get() = customApiSecret.orEmpty()

    data class ImageBytesResult(
        val bytes: ByteArray,
        val mimeType: String
    )

    private val httpClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(30, java.util.concurrent.TimeUnit.SECONDS)
            .readTimeout(30, java.util.concurrent.TimeUnit.SECONDS)
            .writeTimeout(30, java.util.concurrent.TimeUnit.SECONDS)
            .build()
    }


    fun getImageBytesAndMime(context: Context, uriStr: String): ImageBytesResult? {
        val cleanStr = uriStr.trim()
        if (cleanStr.isBlank()) return null

        // 1. Handle data: URIs and Base64 strings with data header
        if (cleanStr.startsWith("data:", ignoreCase = true) || cleanStr.contains(";base64,", ignoreCase = true)) {
            val mime = when {
                cleanStr.startsWith("data:image/png", ignoreCase = true) -> "image/png"
                cleanStr.startsWith("data:image/webp", ignoreCase = true) -> "image/webp"
                cleanStr.startsWith("data:image/gif", ignoreCase = true) -> "image/gif"
                else -> "image/jpeg"
            }
            val rawBase64 = when {
                cleanStr.contains(";base64,") -> cleanStr.substringAfter(";base64,")
                cleanStr.contains(",") -> cleanStr.substringAfter(",")
                else -> cleanStr
            }.trim().replace("\n", "").replace("\r", "").replace(" ", "")

            val bytes = try {
                android.util.Base64.decode(rawBase64, android.util.Base64.DEFAULT)
            } catch (_: Exception) {
                try {
                    android.util.Base64.decode(rawBase64, android.util.Base64.NO_WRAP)
                } catch (_: Exception) {
                    try {
                        android.util.Base64.decode(rawBase64, android.util.Base64.URL_SAFE)
                    } catch (_: Exception) {
                        null
                    }
                }
            }
            if (bytes != null && bytes.isNotEmpty()) {
                return ImageBytesResult(bytes, mime)
            }
            return null
        }

        // 2. Handle raw Base64 string without data header
        if (!cleanStr.startsWith("content://", ignoreCase = true) &&
            !cleanStr.startsWith("file://", ignoreCase = true) &&
            !cleanStr.startsWith("http://", ignoreCase = true) &&
            !cleanStr.startsWith("https://", ignoreCase = true) &&
            !cleanStr.startsWith("android.resource://", ignoreCase = true) &&
            cleanStr.length > 50
        ) {
            val rawBase64 = cleanStr.replace("\n", "").replace("\r", "").replace(" ", "")
            val bytes = try {
                android.util.Base64.decode(rawBase64, android.util.Base64.DEFAULT)
            } catch (_: Exception) {
                try {
                    android.util.Base64.decode(rawBase64, android.util.Base64.NO_WRAP)
                } catch (_: Exception) {
                    try {
                        android.util.Base64.decode(rawBase64, android.util.Base64.URL_SAFE)
                    } catch (_: Exception) {
                        null
                    }
                }
            }
            if (bytes != null && bytes.isNotEmpty()) {
                return ImageBytesResult(bytes, "image/jpeg")
            }
            return null
        }

        // 3. Handle content:// or file:// or android.resource:// URI
        return try {
            val uri = Uri.parse(cleanStr)
            val scheme = uri.scheme?.lowercase()
            if (scheme == "data" || scheme == "http" || scheme == "https") {
                return null
            }

            val contentResolver = context.contentResolver
            val inputStream = try {
                contentResolver.openInputStream(uri)
                    ?: if (scheme == "file" && uri.path != null) java.io.FileInputStream(java.io.File(uri.path!!)) else null
            } catch (e: Exception) {
                Log.w(TAG, "[IMAGE_TEST] Unable to open input stream for URI: $cleanStr (${e.message})")
                null
            }

            val bytes = inputStream?.use { it.readBytes() }
            if (bytes != null && bytes.isNotEmpty()) {
                val rawMime = try { contentResolver.getType(uri) } catch (_: Exception) { null } ?: "image/jpeg"
                val mime = if (rawMime.startsWith("image/")) rawMime else "image/jpeg"

                // Measure width and height without decoding pixels
                val options = android.graphics.BitmapFactory.Options().apply { inJustDecodeBounds = true }
                try {
                    context.contentResolver.openInputStream(uri)?.use { stream ->
                        android.graphics.BitmapFactory.decodeStream(stream, null, options)
                    }
                } catch (_: Exception) {}

                val width = options.outWidth
                val height = options.outHeight

                Log.d(TAG, "[IMAGE_TEST] selectedUri=$cleanStr mimeType=$mime originalSize=${bytes.size} width=$width height=$height")
                ImageBytesResult(bytes, mime)
            } else {
                Log.e(TAG, "[IMAGE_TEST] ANDROID IMAGE READ: FAIL - zero bytes read from URI: $cleanStr")
                null
            }
        } catch (e: Exception) {
            Log.w(TAG, "[IMAGE_TEST] Error resolving image bytes from URI string: $cleanStr (${e.message})")
            null
        }
    }

    /**
     * Uploads an image file directly to Cloudinary via REST API.
     * Supports both unsigned preset uploads and signed uploads.
     */
    suspend fun uploadImageToCloudinary(
        context: Context,
        uriStr: String,
        folder: String = "cloudinary-sign",
        publicId: String? = null
    ): SupabaseRepository.StorageUploadResult = withContext(Dispatchers.IO) {
        try {
            if (uriStr.isBlank()) {
                return@withContext SupabaseRepository.StorageUploadResult(
                    success = false,
                    errorMessage = "Image URI string is empty."
                )
            }

            if (uriStr.startsWith("http://") || uriStr.startsWith("https://")) {
                return@withContext SupabaseRepository.StorageUploadResult(
                    success = true,
                    publicUrl = uriStr,
                    filePath = uriStr
                )
            }

            val imgRes = getImageBytesAndMime(context, uriStr)
                ?: return@withContext SupabaseRepository.StorageUploadResult(
                    success = false,
                    errorMessage = "Unable to read image bytes from provided image picker or data."
                )

            val bytes = imgRes.bytes
            val mimeType = imgRes.mimeType

            val maxSizeBytes = 10 * 1024 * 1024 // 10 MB limit
            if (bytes.size > maxSizeBytes) {
                val sizeMb = String.format(java.util.Locale.US, "%.2f", bytes.size / (1024.0 * 1024.0))
                return@withContext SupabaseRepository.StorageUploadResult(
                    success = false,
                    errorMessage = "Image size ($sizeMb MB) exceeds the 10MB limit."
                )
            }

            val currentCloudName = cloudName
            val currentPreset = uploadPreset
            val currentApiKey = apiKey
            val currentApiSecret = apiSecret

            val uploadEndpoint = "https://api.cloudinary.com/v1_1/$currentCloudName/image/upload"

            val mediaType = mimeType.toMediaTypeOrNull() ?: "image/jpeg".toMediaType()
            val fileBody = bytes.toRequestBody(mediaType)

            val timestamp = (System.currentTimeMillis() / 1000).toString()
            val cleanFolder = folder.trim('/').replace(" ", "_")
            val cleanPublicId = publicId?.trim()?.replace(" ", "_")

            val ext = if (mimeType.contains("png", ignoreCase = true)) "png" else if (mimeType.contains("webp", ignoreCase = true)) "webp" else "jpg"
            val fileName = "screenshot_${System.currentTimeMillis()}.$ext"

            val multipartBuilder = MultipartBody.Builder()
                .setType(MultipartBody.FORM)
                .addFormDataPart("file", fileName, fileBody)

            if (cleanFolder.isNotBlank()) {
                multipartBuilder.addFormDataPart("folder", cleanFolder)
            }

            if (!cleanPublicId.isNullOrBlank()) {
                multipartBuilder.addFormDataPart("public_id", cleanPublicId)
            }

            // Signed vs Unsigned Cloudinary upload
            if (currentApiKey.isNotBlank() && currentApiSecret.isNotBlank()) {
                val paramsToSign = mutableMapOf<String, String>()
                paramsToSign["timestamp"] = timestamp
                if (cleanFolder.isNotBlank()) paramsToSign["folder"] = cleanFolder
                if (!cleanPublicId.isNullOrBlank()) paramsToSign["public_id"] = cleanPublicId

                val signature = generateSignature(paramsToSign, currentApiSecret)

                multipartBuilder.addFormDataPart("api_key", currentApiKey)
                multipartBuilder.addFormDataPart("timestamp", timestamp)
                multipartBuilder.addFormDataPart("signature", signature)
            } else {
                multipartBuilder.addFormDataPart("upload_preset", currentPreset.ifBlank { "ml_default" })
            }

            val request = Request.Builder()
                .url(uploadEndpoint)
                .post(multipartBuilder.build())
                .build()

            Log.d(TAG, "[IMAGE_TEST] cloudinaryUploadStarted=true endpoint=$uploadEndpoint")
            val client = httpClient
            val response = client.newCall(request).execute()
            val responseBodyStr = response.body?.string().orEmpty()

            Log.d(TAG, "[IMAGE_TEST] cloudinaryStatus=${response.code}")

            if (response.isSuccessful) {
                val jsonRes = JSONObject(responseBodyStr)
                val secureUrl = jsonRes.optString("secure_url", jsonRes.optString("url", ""))
                val returnedPublicId = jsonRes.optString("public_id", "")
                val returnedBytes = jsonRes.optLong("bytes", 0L)
                val returnedWidth = jsonRes.optInt("width", 0)
                val returnedHeight = jsonRes.optInt("height", 0)

                Log.d(TAG, "[IMAGE_TEST] cloudinaryBytes=$returnedBytes")
                Log.d(TAG, "[IMAGE_TEST] cloudinaryWidth=$returnedWidth")
                Log.d(TAG, "[IMAGE_TEST] cloudinaryHeight=$returnedHeight")
                Log.d(TAG, "[IMAGE_TEST] secureUrlReceived=${secureUrl.isNotBlank()}")

                if (returnedBytes <= 0 || returnedWidth <= 0 || returnedHeight <= 0 || secureUrl.isBlank()) {
                    Log.e(TAG, "[IMAGE_TEST] CLOUDINARY IMAGE STORAGE: FAIL - Cloudinary returned zero bytes or zero dimensions.")
                    return@withContext SupabaseRepository.StorageUploadResult(
                        success = false,
                        errorMessage = "Cloudinary upload failed: Stored image bytes or dimensions are 0."
                    )
                }

                Log.d(TAG, "Successfully uploaded image to Cloudinary: $secureUrl")
                return@withContext SupabaseRepository.StorageUploadResult(
                    success = true,
                    publicUrl = secureUrl,
                    filePath = returnedPublicId
                )
            } else {
                Log.e(TAG, "Cloudinary upload error (HTTP ${response.code}): $responseBodyStr")
                val jsonErr = try {
                    JSONObject(responseBodyStr).optJSONObject("error")?.optString("message", "")
                } catch (_: Exception) {
                    null
                }
                val errMsg = if (!jsonErr.isNullOrBlank()) {
                    "Cloudinary upload failed: $jsonErr"
                } else {
                    "Cloudinary upload failed (HTTP ${response.code}). Please verify Cloud Name & Upload Preset."
                }
                return@withContext SupabaseRepository.StorageUploadResult(
                    success = false,
                    errorMessage = errMsg
                )
            }
        } catch (e: Exception) {
            Log.e(TAG, "Exception during Cloudinary upload", e)
            return@withContext SupabaseRepository.StorageUploadResult(
                success = false,
                errorMessage = "Cloudinary upload failed: ${e.localizedMessage ?: e.message}"
            )
        }
    }

    suspend fun uploadImageToCloudinary(
        context: Context,
        uri: Uri,
        folder: String = "payment_screenshots",
        publicId: String? = null
    ): SupabaseRepository.StorageUploadResult = uploadImageToCloudinary(
        context = context,
        uriStr = uri.toString(),
        folder = folder,
        publicId = publicId
    )

    /**
     * Obtains signed upload parameters from the Supabase Edge Function 'cloudinary-sign'
     * and uploads the actual image file directly to Cloudinary.
     */
    suspend fun uploadPaymentScreenshotViaEdgeFunction(
        context: Context,
        uriStr: String,
        studentId: String,
        paymentId: String
    ): SupabaseRepository.StorageUploadResult = withContext(Dispatchers.IO) {
        try {
            if (uriStr.isBlank()) {
                return@withContext SupabaseRepository.StorageUploadResult(
                    success = false,
                    errorMessage = "Image URI string is empty."
                )
            }

            if (uriStr.startsWith("http://") || uriStr.startsWith("https://")) {
                return@withContext SupabaseRepository.StorageUploadResult(
                    success = true,
                    publicUrl = uriStr,
                    filePath = uriStr
                )
            }

            val imgRes = getImageBytesAndMime(context, uriStr)
                ?: return@withContext SupabaseRepository.StorageUploadResult(
                    success = false,
                    errorMessage = "Unable to read image bytes from provided image picker or data."
                )

            val bytes = imgRes.bytes
            val mimeType = imgRes.mimeType

            val maxSizeBytes = 10 * 1024 * 1024 // 10 MB limit
            if (bytes.size > maxSizeBytes) {
                val sizeMb = String.format(java.util.Locale.US, "%.2f", bytes.size / (1024.0 * 1024.0))
                return@withContext SupabaseRepository.StorageUploadResult(
                    success = false,
                    errorMessage = "Image size ($sizeMb MB) exceeds the 10MB limit."
                )
            }

            // 1. Call Supabase Edge Function 'cloudinary-sign'
            val edgeFunctionUrl = "https://cedclsdnppmfrvhszxll.supabase.co/functions/v1/cloudinary-sign"
            val reqPayload = JSONObject().apply {
                put("student_id", studentId)
                put("payment_id", paymentId)
            }

            val mediaTypeJson = "application/json; charset=utf-8".toMediaType()
            val jsonRequestBody = reqPayload.toString().toRequestBody(mediaTypeJson)

            val signRequest = Request.Builder()
                .url(edgeFunctionUrl)
                .post(jsonRequestBody)
                .addHeader("apikey", SupabaseConfig.apiKey)
                .addHeader("Authorization", "Bearer ${SupabaseConfig.apiKey}")
                .addHeader("Content-Type", "application/json")
                .build()

            val client = httpClient
            val signResponse = client.newCall(signRequest).execute()
            val signResponseBody = signResponse.body?.string().orEmpty()

            if (!signResponse.isSuccessful) {
                val jsonErr = try { JSONObject(signResponseBody).optString("error", "") } catch (_: Exception) { "" }
                val errMsg = if (jsonErr.isNotBlank()) jsonErr else "Edge Function signing failed (HTTP ${signResponse.code})"
                Log.e(TAG, "Edge Function signing error: $errMsg. Attempting direct Cloudinary upload fallback...")

                val fallbackRes = uploadImageToCloudinary(
                    context = context,
                    uriStr = uriStr,
                    folder = "cloudinary-sign"
                )
                if (fallbackRes.success) {
                    return@withContext fallbackRes
                }

                return@withContext SupabaseRepository.StorageUploadResult(
                    success = false,
                    errorMessage = errMsg
                )
            }

            val jsonSignRes = JSONObject(signResponseBody)
            val cloudName = jsonSignRes.optString("cloud_name", "")
            val apiKey = jsonSignRes.optString("api_key", "")
            val timestamp = jsonSignRes.optString("timestamp", "")
            val signature = jsonSignRes.optString("signature", "")
            val folder = jsonSignRes.optString("folder", "")
            val publicId = jsonSignRes.optString("public_id", "")
            val uploadUrl = jsonSignRes.optString("upload_url", "https://api.cloudinary.com/v1_1/$cloudName/image/upload")

            if (signature.isBlank() || uploadUrl.isBlank()) {
                return@withContext SupabaseRepository.StorageUploadResult(
                    success = false,
                    errorMessage = "Invalid signing response from Edge Function."
                )
            }

            // 2. Upload actual image file directly to Cloudinary
            val imageMediaType = mimeType.toMediaTypeOrNull() ?: "image/jpeg".toMediaType()
            val fileBody = bytes.toRequestBody(imageMediaType)

            val ext = if (mimeType.contains("png", ignoreCase = true)) "png" else if (mimeType.contains("webp", ignoreCase = true)) "webp" else "jpg"
            val fileName = "screenshot_${System.currentTimeMillis()}.$ext"

            val multipartBuilder = MultipartBody.Builder()
                .setType(MultipartBody.FORM)
                .addFormDataPart("file", fileName, fileBody)
                .addFormDataPart("api_key", apiKey)
                .addFormDataPart("timestamp", timestamp)
                .addFormDataPart("signature", signature)
                .addFormDataPart("folder", folder.ifBlank { "cloudinary-sign" })
                .addFormDataPart("public_id", publicId)

            val uploadRequest = Request.Builder()
                .url(uploadUrl)
                .post(multipartBuilder.build())
                .build()

            Log.d(TAG, "[IMAGE_TEST] cloudinaryUploadStarted=true endpoint=$uploadUrl (EdgeFunction Signed)")
            val uploadResponse = client.newCall(uploadRequest).execute()
            val uploadResponseBody = uploadResponse.body?.string().orEmpty()

            Log.d(TAG, "[IMAGE_TEST] cloudinaryStatus=${uploadResponse.code}")

            if (uploadResponse.isSuccessful) {
                val jsonUploadRes = JSONObject(uploadResponseBody)
                val secureUrl = jsonUploadRes.optString("secure_url", jsonUploadRes.optString("url", ""))
                val returnedPublicId = jsonUploadRes.optString("public_id", publicId)
                val returnedBytes = jsonUploadRes.optLong("bytes", 0L)
                val returnedWidth = jsonUploadRes.optInt("width", 0)
                val returnedHeight = jsonUploadRes.optInt("height", 0)

                Log.d(TAG, "[IMAGE_TEST] cloudinaryBytes=$returnedBytes")
                Log.d(TAG, "[IMAGE_TEST] cloudinaryWidth=$returnedWidth")
                Log.d(TAG, "[IMAGE_TEST] cloudinaryHeight=$returnedHeight")
                Log.d(TAG, "[IMAGE_TEST] secureUrlReceived=${secureUrl.isNotBlank()}")

                if (returnedBytes <= 0 || returnedWidth <= 0 || returnedHeight <= 0 || secureUrl.isBlank()) {
                    Log.e(TAG, "[IMAGE_TEST] CLOUDINARY IMAGE STORAGE: FAIL - Cloudinary returned zero bytes or zero dimensions.")
                    return@withContext SupabaseRepository.StorageUploadResult(
                        success = false,
                        errorMessage = "Cloudinary upload failed: Stored image bytes or dimensions are 0."
                    )
                }

                Log.d(TAG, "Successfully uploaded payment screenshot to Cloudinary via Edge Function signature: $secureUrl")
                return@withContext SupabaseRepository.StorageUploadResult(
                    success = true,
                    publicUrl = secureUrl,
                    filePath = returnedPublicId
                )
            } else {
                val jsonErr = try {
                    JSONObject(uploadResponseBody).optJSONObject("error")?.optString("message", "")
                } catch (_: Exception) { null }
                val errMsg = if (!jsonErr.isNullOrBlank()) {
                    "Cloudinary direct upload failed: $jsonErr"
                } else {
                    "Cloudinary direct upload failed (HTTP ${uploadResponse.code})."
                }
                Log.e(TAG, "Cloudinary direct upload error: $errMsg")
                return@withContext SupabaseRepository.StorageUploadResult(
                    success = false,
                    errorMessage = errMsg
                )
            }
        } catch (e: Exception) {
            Log.e(TAG, "Exception during payment screenshot upload flow", e)
            return@withContext SupabaseRepository.StorageUploadResult(
                success = false,
                errorMessage = "Upload failed: ${e.localizedMessage ?: e.message}"
            )
        }
    }

    suspend fun uploadPaymentScreenshotViaEdgeFunction(
        context: Context,
        uri: Uri,
        studentId: String,
        paymentId: String
    ): SupabaseRepository.StorageUploadResult = uploadPaymentScreenshotViaEdgeFunction(
        context = context,
        uriStr = uri.toString(),
        studentId = studentId,
        paymentId = paymentId
    )

    private fun generateSignature(params: Map<String, String>, apiSecret: String): String {
        val sortedString = params.entries
            .sortedBy { it.key }
            .joinToString("&") { "${it.key}=${it.value}" } + apiSecret
        val digest = MessageDigest.getInstance("SHA-1")
        val bytes = digest.digest(sortedString.toByteArray(Charsets.UTF_8))
        return bytes.joinToString("") { "%02x".format(it) }
    }
}
