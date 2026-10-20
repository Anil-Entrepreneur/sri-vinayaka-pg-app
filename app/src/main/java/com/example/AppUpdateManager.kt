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
    val latestVersion: String,
    val minimumVersion: String,
    val updateRequired: Boolean,
    val downloadUrl: String,
    val releaseNotes: String
)

object AppUpdateManager {

    private const val CONFIG_URL = "https://cedclsdnppmfrvhszxll.supabase.co/storage/v1/object/public/updates/version.json"
    private const val FALLBACK_APK_URL = "https://cedclsdnppmfrvhszxll.supabase.co/storage/v1/object/public/updates/SriVinayakaPG.apk"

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
     */
    suspend fun checkRemoteUpdateConfig(): AppUpdateConfig? = withContext(Dispatchers.IO) {
        return@withContext try {
            val client = OkHttpClient.Builder()
                .connectTimeout(8, TimeUnit.SECONDS)
                .readTimeout(8, TimeUnit.SECONDS)
                .build()

            val request = Request.Builder()
                .url(CONFIG_URL)
                .get()
                .build()

            val response = client.newCall(request).execute()
            if (response.isSuccessful) {
                val bodyStr = response.body?.string().orEmpty()
                if (bodyStr.isNotBlank()) {
                    val json = JSONObject(bodyStr)
                    return@withContext AppUpdateConfig(
                        latestVersion = json.optString("latestVersion", "1.5.0"),
                        minimumVersion = json.optString("minimumVersion", "1.0.0"),
                        updateRequired = json.optBoolean("updateRequired", true),
                        downloadUrl = json.optString("downloadUrl", FALLBACK_APK_URL),
                        releaseNotes = json.optString("releaseNotes", "Bug fixes, performance improvements & new features.")
                    )
                }
            }
            // Return default Remote Config if endpoint not reachable
            AppUpdateConfig(
                latestVersion = "1.5.0",
                minimumVersion = "1.0.0",
                updateRequired = false,
                downloadUrl = FALLBACK_APK_URL,
                releaseNotes = "Automatic update system, PDF receipts, partial payment fixes & live QR settings."
            )
        } catch (e: Exception) {
            e.printStackTrace()
            // Graceful fallback config
            AppUpdateConfig(
                latestVersion = "1.5.0",
                minimumVersion = "1.0.0",
                updateRequired = false,
                downloadUrl = FALLBACK_APK_URL,
                releaseNotes = "Performance improvements and new updates available."
            )
        }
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
    currentVersion: String,
    updateConfig: AppUpdateConfig,
    onDismiss: () -> Unit
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val coroutineScope = rememberCoroutineScope()

    var isDownloading by remember { mutableStateOf(false) }
    var downloadProgress by remember { mutableStateOf(0) }
    var downloadError by remember { mutableStateOf<String?>(null) }

    val isMandatory = updateConfig.updateRequired &&
            (AppUpdateManager.isOlderVersion(currentVersion, updateConfig.minimumVersion) ||
                    AppUpdateManager.isOlderVersion(currentVersion, updateConfig.latestVersion))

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
                        .background(MaterialTheme.colorScheme.primaryContainer),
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
                    color = MaterialTheme.colorScheme.primary
                )

                Text(
                    text = if (isMandatory)
                        "A critical new version of Sri Vinayaka PG is required to continue."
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
                            text = "Current: v$currentVersion",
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
                            text = "New: v${updateConfig.latestVersion}",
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
                                val file = AppUpdateManager.downloadApk(context, updateConfig.downloadUrl) { progress ->
                                    downloadProgress = progress
                                }
                                isDownloading = false
                                if (file != null && file.exists()) {
                                    AppUpdateManager.installApk(context, file)
                                } else {
                                    downloadError = "Download failed. Please check network and retry."
                                }
                            }
                        },
                        modifier = Modifier.fillMaxWidth().height(48.dp),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Icon(Icons.Rounded.Download, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Update Now", fontWeight = FontWeight.Bold, fontSize = 15.sp)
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
