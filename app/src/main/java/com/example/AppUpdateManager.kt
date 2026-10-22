package com.example

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.Settings
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.content.FileProvider
import kotlinx.coroutines.launch
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream
import java.io.InputStream
import java.util.concurrent.TimeUnit

data class AppUpdateConfig(
    val latestVersionCode: Int,
    val minimumSupportedVersionCode: Int,
    val versionName: String,
    val apkUrl: String,
    val releaseNotes: String,
    val isMandatory: Boolean = false,
    val latestVersion: String = versionName,
    val minimumVersion: String = versionName,
    val updateRequired: Boolean = isMandatory,
    val downloadUrl: String = apkUrl
)

object AppUpdateManager {

    private const val GITHUB_VERSION_URL = "https://raw.githubusercontent.com/anilkumargosala123/srivinayakapg/main/version.json"
    private const val SUPABASE_VERSION_URL = "https://cedclsdnppmfrvhszxll.supabase.co/storage/v1/object/public/updates/version.json"
    private const val FALLBACK_APK_URL = "https://cedclsdnppmfrvhszxll.supabase.co/storage/v1/object/public/updates/SriVinayakaPG.apk"

    /**
     * Checks if installed version code is older than target latest version code.
     */
    fun shouldPromptUpdate(config: AppUpdateConfig, currentVersionCode: Int = BuildConfig.VERSION_CODE): Boolean {
        return currentVersionCode < config.latestVersionCode
    }

    /**
     * Checks if the update is strictly mandatory based on minimumSupportedVersionCode.
     */
    fun isMandatoryUpdate(config: AppUpdateConfig, currentVersionCode: Int = BuildConfig.VERSION_CODE): Boolean {
        return currentVersionCode < config.minimumSupportedVersionCode
    }

    /**
     * Parse semver string e.g. "1.5.0" into numeric list [1, 5, 0]
     */
    fun parseVersionParts(version: String): List<Int> {
        return version.replace(Regex("[^0-9.]"), "")
            .split(".")
            .mapNotNull { it.toIntOrNull() }
    }

    /**
     * Returns true if [installedVersion] is strictly older than [targetVersion]
     */
    fun isOlderVersion(installedVersion: String, targetVersion: String): Boolean {
        val installedParts = parseVersionParts(installedVersion)
        val targetParts = parseVersionParts(targetVersion)

        val maxLen = maxOf(installedParts.size, targetParts.size)
        for (i in 0 until maxLen) {
            val v1 = installedParts.getOrElse(i) { 0 }
            val v2 = targetParts.getOrElse(i) { 0 }
            if (v1 < v2) return true
            if (v1 > v2) return false
        }
        return false
    }

    /**
     * Checks remote server for version update config JSON.
     * Tries GitHub releases manifest first, then falls back to Supabase Storage.
     */
    suspend fun checkRemoteUpdateConfig(): AppUpdateConfig? = withContext(Dispatchers.IO) {
        val endpoints = listOf(GITHUB_VERSION_URL, SUPABASE_VERSION_URL)
        val client = OkHttpClient.Builder()
            .connectTimeout(6, TimeUnit.SECONDS)
            .readTimeout(8, TimeUnit.SECONDS)
            .build()

        for (endpoint in endpoints) {
            try {
                val request = Request.Builder()
                    .url(endpoint)
                    .get()
                    .build()

                val response = client.newCall(request).execute()
                if (response.isSuccessful) {
                    val bodyStr = response.body?.string().orEmpty()
                    if (bodyStr.isNotBlank()) {
                        val json = JSONObject(bodyStr)
                        val latestCode = json.optInt("latestVersionCode", json.optInt("latest_version_code", 0))
                        val minCode = json.optInt("minimumSupportedVersionCode", json.optInt("minimum_supported_version_code", 1))
                        val vName = json.optString("versionName", json.optString("latestVersion", "1.7"))
                        val apk = json.optString("apkUrl", json.optString("downloadUrl", FALLBACK_APK_URL))
                        val notes = json.optString("releaseNotes", "Bug fixes, performance improvements & new features.")
                        val curCode = BuildConfig.VERSION_CODE
                        val mandatory = curCode < minCode

                        return@withContext AppUpdateConfig(
                            latestVersionCode = if (latestCode > 0) latestCode else 8,
                            minimumSupportedVersionCode = minCode,
                            versionName = vName,
                            apkUrl = apk,
                            releaseNotes = notes,
                            isMandatory = mandatory,
                            latestVersion = vName,
                            minimumVersion = vName,
                            updateRequired = mandatory || (curCode < latestCode),
                            downloadUrl = apk
                        )
                    }
                }
            } catch (e: Exception) {
                // Try next endpoint
            }
        }
        // Graceful offline fallback
        null
    }

    /**
     * Downloads APK file securely with progress callbacks
     */
    suspend fun downloadApk(
        context: Context,
        downloadUrl: String,
        onProgress: (Int) -> Unit
    ): File? = withContext(Dispatchers.IO) {
        return@withContext try {
            val client = OkHttpClient.Builder()
                .connectTimeout(15, TimeUnit.SECONDS)
                .readTimeout(60, TimeUnit.SECONDS)
                .build()

            val request = Request.Builder()
                .url(downloadUrl)
                .build()

            val response = client.newCall(request).execute()
            if (!response.isSuccessful) return@withContext null

            val body = response.body ?: return@withContext null
            val contentLength = body.contentLength()

            val dir = context.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS) ?: context.cacheDir
            if (!dir.exists()) dir.mkdirs()

            val apkFile = File(dir, "SriVinayakaPG_update.apk")
            if (apkFile.exists()) apkFile.delete()

            var inputStream: InputStream? = null
            var outputStream: FileOutputStream? = null

            try {
                inputStream = body.byteStream()
                outputStream = FileOutputStream(apkFile)

                val data = ByteArray(8192)
                var total: Long = 0
                var count: Int

                while (inputStream.read(data).also { count = it } != -1) {
                    total += count
                    if (contentLength > 0) {
                        val progress = ((total * 100) / contentLength).toInt()
                        withContext(Dispatchers.Main) {
                            onProgress(progress)
                        }
                    }
                    outputStream.write(data, 0, count)
                }
                outputStream.flush()
                withContext(Dispatchers.Main) { onProgress(100) }
                apkFile
            } finally {
                inputStream?.close()
                outputStream?.close()
            }
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    /**
     * Prompts installer or settings permission to install APK file
     */
    fun installApk(context: Context, apkFile: File) {
        if (!apkFile.exists() || apkFile.length() <= 0) {
            Toast.makeText(context, "❌ Downloaded APK file is invalid.", Toast.LENGTH_SHORT).show()
            return
        }

        // Check Unknown App Sources permission on Android 8.0+
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            if (!context.packageManager.canRequestPackageInstalls()) {
                Toast.makeText(context, "Please allow 'Install Unknown Apps' permission to update.", Toast.LENGTH_LONG).show()
                val settingsIntent = Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES).apply {
                    data = Uri.parse("package:${context.packageName}")
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                context.startActivity(settingsIntent)
                return
            }
        }

        try {
            val apkUri: Uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                apkFile
            )

            val installIntent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(apkUri, "application/vnd.android.package-archive")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP)
            }
            context.startActivity(installIntent)
        } catch (e: Exception) {
            e.printStackTrace()
            Toast.makeText(context, "❌ Installation failed: ${e.message}", Toast.LENGTH_LONG).show()
        }
    }
}

@Composable
fun AppUpdateDialog(
    currentVersion: String = BuildConfig.VERSION_NAME,
    currentVersionCode: Int = BuildConfig.VERSION_CODE,
    updateConfig: AppUpdateConfig,
    onDismiss: () -> Unit
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val coroutineScope = rememberCoroutineScope()

    var isDownloading by remember { mutableStateOf(false) }
    var downloadProgress by remember { mutableStateOf(0) }
    var downloadError by remember { mutableStateOf<String?>(null) }

    val isMandatory = updateConfig.isMandatory || currentVersionCode < updateConfig.minimumSupportedVersionCode

    Dialog(
        onDismissRequest = { if (!isMandatory && !isDownloading) onDismiss() },
        properties = DialogProperties(
            dismissOnBackPress = !isMandatory && !isDownloading,
            dismissOnClickOutside = !isMandatory && !isDownloading
        )
    ) {
        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 10.dp),
            modifier = Modifier.padding(16.dp).fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Header Icon
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .clip(CircleShape)
                        .background(if (isMandatory) MaterialTheme.colorScheme.errorContainer else MaterialTheme.colorScheme.primaryContainer),
                    contentAlignment = Alignment.Center
                ) {
                    androidx.compose.foundation.Image(
                        painter = painterResource(id = R.drawable.img_official_logo),
                        contentDescription = "App Logo",
                        modifier = Modifier.size(48.dp)
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = if (isMandatory) "UPDATE REQUIRED" else "UPDATE AVAILABLE",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = if (isMandatory) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
                )

                Text(
                    text = if (isMandatory)
                        "A new version of this app is required to continue."
                    else
                        "A new version of Sri Vinayaka PG is available with new features!",
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(top = 4.dp, bottom = 12.dp)
                )

                // Version Badge Row
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = "Installed: v$currentVersion",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }

                    Text("➔", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)

                    Surface(
                        color = MaterialTheme.colorScheme.primaryContainer,
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = "New: v${updateConfig.versionName}",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Release Notes
                if (updateConfig.releaseNotes.isNotBlank()) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                            .padding(12.dp)
                    ) {
                        Text("What's New:", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        Text(
                            text = updateConfig.releaseNotes,
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(top = 2.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                }

                // Download Progress or Buttons
                if (isDownloading) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        LinearProgressIndicator(
                            progress = { downloadProgress / 100f },
                            modifier = Modifier.fillMaxWidth().height(8.dp).clip(CircleShape),
                            color = MaterialTheme.colorScheme.primary,
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Downloading Update: $downloadProgress%",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                } else {
                    if (downloadError != null) {
                        Text(
                            text = downloadError ?: "Error downloading update.",
                            color = MaterialTheme.colorScheme.error,
                            fontSize = 12.sp,
                            modifier = Modifier.padding(bottom = 8.dp)
                        )
                    }

                    Button(
                        onClick = {
                            isDownloading = true
                            downloadError = null
                            coroutineScope.launch(Dispatchers.Main) {
                                val apkDownloadUrl = updateConfig.apkUrl.ifBlank { updateConfig.downloadUrl }
                                val file = AppUpdateManager.downloadApk(context, apkDownloadUrl) { progress ->
                                    downloadProgress = progress
                                }
                                isDownloading = false
                                if (file != null && file.exists()) {
                                    AppUpdateManager.installApk(context, file)
                                } else {
                                    downloadError = "Download failed. Please check internet connection and tap to retry."
                                }
                            }
                        },
                        modifier = Modifier.fillMaxWidth().height(48.dp),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Icon(Icons.Rounded.Download, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(if (downloadError != null) "Retry Download" else "Update Now", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    }

                    if (!isMandatory) {
                        Spacer(modifier = Modifier.height(8.dp))
                        TextButton(
                            onClick = onDismiss,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Later", color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
        }
    }
}
