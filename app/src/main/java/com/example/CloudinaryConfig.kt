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
            ?: "demo_hostel"

    val uploadPreset: String
        get() = customUploadPreset.takeIf { !it.isNullOrBlank() }
            ?: "ml_default"

    val apiKey: String
        get() = customApiKey.orEmpty()

    val apiSecret: String
        get() = customApiSecret.orEmpty()

    /**
     * Uploads an image file directly to Cloudinary via REST API.
     * Supports both unsigned preset uploads and signed uploads.
     */
    suspend fun uploadImageToCloudinary(
        context: Context,
        uri: Uri,
        folder: String = "payment_screenshots",
        publicId: String? = null
    ): SupabaseRepository.StorageUploadResult = withContext(Dispatchers.IO) {
        try {
            val contentResolver = context.contentResolver
            val inputStream = contentResolver.openInputStream(uri)
                ?: return@withContext SupabaseRepository.StorageUploadResult(
                    success = false,
                    errorMessage = "Unable to open the selected image file."
                )

            val bytes = inputStream.use { it.readBytes() }
            if (bytes.isEmpty()) {
                return@withContext SupabaseRepository.StorageUploadResult(
                    success = false,
                    errorMessage = "Selected image file is empty (0 bytes)."
                )
            }

            val maxSizeBytes = 10 * 1024 * 1024 // 10 MB limit
            if (bytes.size > maxSizeBytes) {
                val sizeMb = String.format(java.util.Locale.US, "%.2f", bytes.size / (1024.0 * 1024.0))
                return@withContext SupabaseRepository.StorageUploadResult(
                    success = false,
                    errorMessage = "Image size ($sizeMb MB) exceeds the 10MB limit."
                )
            }

            val rawMimeType = contentResolver.getType(uri) ?: "image/jpeg"
            val mimeType = if (rawMimeType.startsWith("image/")) rawMimeType else "image/jpeg"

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

            val multipartBuilder = MultipartBody.Builder()
                .setType(MultipartBody.FORM)
                .addFormDataPart("file", "image_${System.currentTimeMillis()}.jpg", fileBody)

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

            val client = OkHttpClient()
            val response = client.newCall(request).execute()
            val responseBodyStr = response.body?.string().orEmpty()

            if (response.isSuccessful) {
                val jsonRes = JSONObject(responseBodyStr)
                val secureUrl = jsonRes.optString("secure_url", jsonRes.optString("url", ""))
                val returnedPublicId = jsonRes.optString("public_id", "")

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

    /**
     * Obtains signed upload parameters from the Supabase Edge Function 'cloudinary-sign'
     * and uploads the actual image file directly to Cloudinary.
     */
    suspend fun uploadPaymentScreenshotViaEdgeFunction(
        context: Context,
        uri: Uri,
        studentId: String,
        paymentId: String
    ): SupabaseRepository.StorageUploadResult = withContext(Dispatchers.IO) {
        try {
            val contentResolver = context.contentResolver
            val inputStream = contentResolver.openInputStream(uri)
                ?: return@withContext SupabaseRepository.StorageUploadResult(
                    success = false,
                    errorMessage = "Unable to open selected image file."
                )

            val bytes = inputStream.use { it.readBytes() }
            if (bytes.isEmpty()) {
                return@withContext SupabaseRepository.StorageUploadResult(
                    success = false,
                    errorMessage = "Selected image file is empty (0 bytes)."
                )
            }

            val rawMimeType = contentResolver.getType(uri) ?: "image/jpeg"
            val mimeType = if (rawMimeType.startsWith("image/")) rawMimeType else "image/jpeg"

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

            val client = OkHttpClient()
            val signResponse = client.newCall(signRequest).execute()
            val signResponseBody = signResponse.body?.string().orEmpty()

            if (!signResponse.isSuccessful) {
                val jsonErr = try { JSONObject(signResponseBody).optString("error", "") } catch (_: Exception) { "" }
                val errMsg = if (jsonErr.isNotBlank()) jsonErr else "Edge Function signing failed (HTTP ${signResponse.code})"
                Log.e(TAG, "Edge Function signing error: $errMsg")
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

            val multipartBuilder = MultipartBody.Builder()
                .setType(MultipartBody.FORM)
                .addFormDataPart("file", "screenshot_${System.currentTimeMillis()}.jpg", fileBody)
                .addFormDataPart("api_key", apiKey)
                .addFormDataPart("timestamp", timestamp)
                .addFormDataPart("signature", signature)
                .addFormDataPart("folder", folder)
                .addFormDataPart("public_id", publicId)

            val uploadRequest = Request.Builder()
                .url(uploadUrl)
                .post(multipartBuilder.build())
                .build()

            val uploadResponse = client.newCall(uploadRequest).execute()
            val uploadResponseBody = uploadResponse.body?.string().orEmpty()

            if (uploadResponse.isSuccessful) {
                val jsonUploadRes = JSONObject(uploadResponseBody)
                val secureUrl = jsonUploadRes.optString("secure_url", jsonUploadRes.optString("url", ""))
                val returnedPublicId = jsonUploadRes.optString("public_id", publicId)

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

    private fun generateSignature(params: Map<String, String>, apiSecret: String): String {
        val sortedString = params.entries
            .sortedBy { it.key }
            .joinToString("&") { "${it.key}=${it.value}" } + apiSecret
        val digest = MessageDigest.getInstance("SHA-1")
        val bytes = digest.digest(sortedString.toByteArray(Charsets.UTF_8))
        return bytes.joinToString("") { "%02x".format(it) }
    }
}
