package com.example

import android.content.Context
import android.content.Intent
import android.content.pm.PackageInfo
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.Settings
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.content.FileProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream
import java.security.MessageDigest
import java.util.concurrent.TimeUnit

sealed class UpdateCheckResult {
    data class UpdateAvailable(val config: AppUpdateConfig) : UpdateCheckResult()
    data class MissingApkAsset(val versionName: String, val message: String) : UpdateCheckResult()
    data class UpToDate(val latestVersionName: String = "", val latestVersionCode: Int = 0) : UpdateCheckResult()
    data class Unavailable(val reason: String) : UpdateCheckResult()
}

data class AppUpdateConfig(
    val latestVersionCode: Int,
    val minimumSupportedVersionCode: Int,
    val versionName: String,
    val apkUrl: String,
    val releaseNotes: String,
    val releasePageUrl: String = "",
    val isMandatory: Boolean = false,
    val latestVersion: String = versionName,
    val minimumVersion: String = versionName,
    val updateRequired: Boolean = isMandatory,
    val downloadUrl: String = apkUrl,
    val source: String = "github_release",
    val apkFileName: String = ""
)

object AppUpdateManager {

    internal const val GITHUB_OWNER = "Anil-Entrepreneur"
    internal const val GITHUB_REPO = "sri-vinayaka-pg-app"
    internal const val GITHUB_REPO_API_URL =
        "https://api.github.com/repos/$GITHUB_OWNER/$GITHUB_REPO"
    internal const val GITHUB_RELEASES_LATEST_URL =
        "$GITHUB_REPO_API_URL/releases/latest"
    internal const val GITHUB_VERSION_URL =
        "https://raw.githubusercontent.com/$GITHUB_OWNER/$GITHUB_REPO/main/version.json"
    internal const val GITHUB_RELEASES_PAGE_URL =
        "https://github.com/$GITHUB_OWNER/$GITHUB_REPO/releases/latest"
    private const val SUPABASE_VERSION_URL =
        "https://cedclsdnppmfrvhszxll.supabase.co/storage/v1/object/public/updates/version.json"

    private const val PREFS_NAME = "app_update_prefs"
    private const val KEY_DISMISSED_KEY = "dismissed_release_key"

    // Session-only dismissal (never persisted permanently across app restarts).
    @Volatile
    private var dismissedThisSessionKey: String? = null

    private val TRUSTED_HOSTS = setOf(
        "github.com",
        "www.github.com",
        "api.github.com",
        "raw.githubusercontent.com",
        "objects.githubusercontent.com",
        "github-releases.githubusercontent.com",
        "cedclsdnppmfrvhszxll.supabase.co"
    )

    private val httpClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(8, TimeUnit.SECONDS)
            .readTimeout(10, TimeUnit.SECONDS)
            .build()
    }

    /**
     * Validates that an external URL uses HTTPS and points to a trusted release host.
     */
    fun isTrustedHttpsUrl(rawUrl: String): Boolean {
        val trimmed = rawUrl.trim()
        if (trimmed.isBlank()) return false
        return try {
            val uri = java.net.URI(trimmed)
            val scheme = uri.scheme?.lowercase() ?: return false
            val host = uri.host?.lowercase() ?: return false
            scheme == "https" && (TRUSTED_HOSTS.contains(host) || host.endsWith(".githubusercontent.com"))
        } catch (_: Exception) {
            false
        }
    }

    /**
     * Validates that a GitHub URL points strictly to the official Sri Vinayaka PG repository.
     */
    internal fun isOfficialRepoUrl(rawUrl: String): Boolean {
        if (!isTrustedHttpsUrl(rawUrl)) return false
        return try {
            val uri = java.net.URI(rawUrl.trim())
            val host = uri.host?.lowercase() ?: return false
            val path = uri.path?.lowercase() ?: ""
            val expectedSlug = "/$GITHUB_OWNER/$GITHUB_REPO".lowercase()
            when (host) {
                "github.com", "www.github.com", "raw.githubusercontent.com" ->
                    path == expectedSlug || path.startsWith("$expectedSlug/")
                "api.github.com" ->
                    path == "/repos$expectedSlug" || path.startsWith("/repos$expectedSlug/")
                else -> host.endsWith(".githubusercontent.com")
            }
        } catch (_: Exception) {
            false
        }
    }

    /**
     * Verifies a candidate URL looks like an actual HTTPS APK download from a trusted host.
     */
    internal fun isValidApkDownloadUrl(rawUrl: String): Boolean {
        val trimmed = rawUrl.trim()
        if (!isTrustedHttpsUrl(trimmed)) return false
        val path = try {
            java.net.URI(trimmed).path?.lowercase() ?: ""
        } catch (_: Exception) {
            return false
        }
        if (!path.endsWith(".apk")) return false
        val host = try {
            java.net.URI(trimmed).host?.lowercase() ?: ""
        } catch (_: Exception) {
            ""
        }
        return if (host == "github.com" || host == "www.github.com" || host == "api.github.com" || host == "raw.githubusercontent.com") {
            isOfficialRepoUrl(trimmed)
        } else {
            true
        }
    }

    /**
     * Unique key for tracking dismissed update notifications without hardcoding versions.
     */
    fun releaseIdentifier(config: AppUpdateConfig): String {
        val cleanName = config.versionName.trim().removePrefix("v").removePrefix("V")
        return "${cleanName}_${config.latestVersionCode}"
    }

    /**
     * Checks whether the update was dismissed during the current app session only.
     * Clears any legacy permanent dismissal flag saved by older app versions.
     */
    fun wasReleaseDismissed(context: Context, config: AppUpdateConfig): Boolean {
        if (config.isMandatory) return false
        clearLegacyPermanentDismissal(context)
        return dismissedThisSessionKey == releaseIdentifier(config)
    }

    /**
     * Suppresses the popup for the remainder of the current app session only.
     * Closing and reopening the app will check and display the update popup again.
     */
    fun markReleaseDismissed(context: Context, config: AppUpdateConfig) {
        clearLegacyPermanentDismissal(context)
        if (!config.isMandatory) {
            dismissedThisSessionKey = releaseIdentifier(config)
        }
    }

    /**
     * Resets in-memory session dismissal (used on fresh launch/tests).
     */
    internal fun resetSessionDismissal() {
        dismissedThisSessionKey = null
    }

    private fun clearLegacyPermanentDismissal(context: Context) {
        try {
            val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            if (prefs.contains(KEY_DISMISSED_KEY)) {
                prefs.edit().remove(KEY_DISMISSED_KEY).apply()
            }
        } catch (_: Exception) {
            // Non-fatal cleanup
        }
    }

    /**
     * Checks whether the remote release is strictly newer than the installed app version.
     * Uses versionCode as the primary comparison; falls back to semver versionName only when
     * no valid remote versionCode is provided.
     */
    fun shouldPromptUpdate(
        config: AppUpdateConfig,
        currentVersionCode: Int = BuildConfig.VERSION_CODE,
        currentVersionName: String = BuildConfig.VERSION_NAME
    ): Boolean {
        val hasValidCode = config.latestVersionCode > 0
        if (hasValidCode) {
            return currentVersionCode < config.latestVersionCode
        }
        val hasValidName = config.versionName.isNotBlank() && parseVersionParts(config.versionName).isNotEmpty()
        return hasValidName && isOlderVersion(currentVersionName, config.versionName)
    }

    /**
     * Checks if the update is strictly mandatory based on minimumSupportedVersionCode.
     */
    fun isMandatoryUpdate(
        config: AppUpdateConfig,
        currentVersionCode: Int = BuildConfig.VERSION_CODE
    ): Boolean {
        return config.minimumSupportedVersionCode > 1 && currentVersionCode < config.minimumSupportedVersionCode
    }

    /**
     * Parse semver string e.g. "v2.3.1" into numeric list [2, 3, 1].
     */
    fun parseVersionParts(version: String): List<Int> {
        return version.trim()
            .removePrefix("v")
            .removePrefix("V")
            .replace(Regex("[^0-9.]"), "")
            .split(".")
            .filter { it.isNotBlank() }
            .mapNotNull { it.toIntOrNull() }
    }

    /**
     * Returns true if [installedVersion] is strictly older than [targetVersion].
     */
    fun isOlderVersion(installedVersion: String, targetVersion: String): Boolean {
        val installedParts = parseVersionParts(installedVersion)
        val targetParts = parseVersionParts(targetVersion)
        if (installedParts.isEmpty() || targetParts.isEmpty()) return false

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
     * Extracts optional build / versionCode integer from release notes or title text.
     */
    internal fun extractVersionCodeFromText(text: String): Int {
        if (text.isBlank()) return 0
        val patterns = listOf(
            Regex("""version[_\s-]?code\s*[:=]\s*(\d+)""", RegexOption.IGNORE_CASE),
            Regex("""\bbuild\s*[:#]?\s*(\d+)""", RegexOption.IGNORE_CASE)
        )
        for (regex in patterns) {
            val match = regex.find(text)
            val parsed = match?.groupValues?.getOrNull(1)?.toIntOrNull() ?: 0
            if (parsed > 0) return parsed
        }
        return 0
    }

    /**
     * Cleans markdown formatting for concise display in the update dialog.
     */
    internal fun formatReleaseNotes(rawNotes: String): String {
        return rawNotes
            .lines()
            .map { it.trim() }
            .filter { it.isNotBlank() }
            .map { line ->
                line.replace(Regex("^#{1,6}\\s+"), "")
                    .replace(Regex("^[-*]\\s+"), "• ")
            }
            .take(8)
            .joinToString("\n")
            .take(420)
    }

    /**
     * Selects the official Sri Vinayaka PG APK asset from a GitHub release's `assets` array.
     * Rejects unrelated APKs, wrong-repository URLs, and download URLs pointing to older release tags.
     */
    internal fun selectOfficialApkAsset(
        assets: org.json.JSONArray?,
        releaseTag: String,
        releaseVersionName: String,
        preferredApkFile: String = ""
    ): Pair<String, String>? {
        if (assets == null || assets.length() == 0) return null

        val normalizedTag = releaseTag.trim().removePrefix("v").removePrefix("V").lowercase()
        val normalizedVersion = releaseVersionName.trim().removePrefix("v").removePrefix("V").lowercase()
        val normalizedPreferred = preferredApkFile.trim().lowercase()
        val downloadTagRegex = Regex("""/releases/download/([^/]+)/""", RegexOption.IGNORE_CASE)

        var bestPriority = 0
        var bestPair: Pair<String, String>? = null

        for (i in 0 until assets.length()) {
            val asset = assets.optJSONObject(i) ?: continue
            val name = asset.optString("name", "").trim()
            val url = asset.optString("browser_download_url", "").trim()
            val lowerName = name.lowercase()

            if (!lowerName.endsWith(".apk")) continue
            if (!isValidApkDownloadUrl(url)) continue
            if (lowerName.contains("debug") || lowerName.contains("unsigned")) continue

            // Reject asset URLs that reference a different (e.g. outdated) release tag.
            val urlTagMatch = downloadTagRegex.find(url)
            if (urlTagMatch != null && normalizedTag.isNotBlank()) {
                val urlTag = urlTagMatch.groupValues[1].trim().removePrefix("v").removePrefix("V").lowercase()
                if (urlTag != normalizedTag) continue
            }

            val isOfficialBrand = lowerName.contains("srivinayakapg") ||
                lowerName.contains("sri-vinayaka-pg") ||
                lowerName.contains("sri_vinayaka_pg")
            val hasCurrentVersion = normalizedVersion.isNotBlank() && lowerName.contains(normalizedVersion)

            val priority = when {
                normalizedPreferred.isNotBlank() && lowerName == normalizedPreferred -> 5
                isOfficialBrand && hasCurrentVersion -> 4
                isOfficialBrand && !lowerName.contains("latest") -> 3
                isOfficialBrand && lowerName.contains("latest") -> 2
                lowerName == "student-app.apk" -> 1
                else -> 0 // Ignore unrelated APKs
            }

            if (priority > bestPriority) {
                bestPriority = priority
                bestPair = Pair(name, url)
            }
        }

        return bestPair
    }

    /**
     * Checks whether a version manifest matches the given release tag/version.
     */
    private fun versionsMatch(v1: String, v2: String): Boolean {
        val p1 = parseVersionParts(v1)
        val p2 = parseVersionParts(v2)
        if (p1.isEmpty() || p2.isEmpty()) return false
        val maxLen = maxOf(p1.size, p2.size)
        for (i in 0 until maxLen) {
            if (p1.getOrElse(i) { 0 } != p2.getOrElse(i) { 0 }) return false
        }
        return true
    }

    /**
     * Inspects a GitHub Releases API JSON payload (`/releases/latest`) and returns a typed result.
     * Never falls back to an HTML release page or unrelated APK when the official APK asset is missing.
     */
    internal fun inspectGitHubReleaseJson(
        bodyStr: String,
        versionManifestOverride: AppUpdateConfig? = null,
        currentVersionCode: Int = BuildConfig.VERSION_CODE,
        currentVersionName: String = BuildConfig.VERSION_NAME
    ): UpdateCheckResult {
        if (bodyStr.isBlank()) return UpdateCheckResult.Unavailable("Empty GitHub release response.")
        return try {
            val json = JSONObject(bodyStr)
            if (json.optBoolean("draft", false) || json.optBoolean("prerelease", false)) {
                return UpdateCheckResult.Unavailable("Latest release is a draft or prerelease.")
            }

            val rawTag = json.optString("tag_name", "").trim()
            val releaseName = json.optString("name", "").trim()
            val rawBody = json.optString("body", "").trim()
            val htmlUrl = json.optString("html_url", "").trim()

            val parsedTagVersion = rawTag.removePrefix("v").removePrefix("V").trim()
            val usableManifest = versionManifestOverride?.takeIf { manifest ->
                parsedTagVersion.isBlank() ||
                    manifest.versionName.isBlank() ||
                    versionsMatch(manifest.versionName, parsedTagVersion)
            }

            val versionName = parsedTagVersion.takeIf { parseVersionParts(it).isNotEmpty() }
                ?: usableManifest?.versionName?.takeIf { it.isNotBlank() }
                ?: ""

            val extractedCode = usableManifest?.latestVersionCode?.takeIf { it > 0 }
                ?: extractVersionCodeFromText("$releaseName\n$rawBody")

            if (versionName.isBlank() && extractedCode <= 0) {
                return UpdateCheckResult.Unavailable("Latest release is missing valid version metadata.")
            }

            val minCode = usableManifest?.minimumSupportedVersionCode ?: 1
            val mandatory = minCode > 1 && currentVersionCode < minCode
            val displayVersion = versionName.ifBlank { rawTag }
            val notes = formatReleaseNotes(
                rawBody.ifBlank { usableManifest?.releaseNotes.orEmpty() }
            ).ifBlank { "Bug fixes, improvements, and latest updates." }

            val candidateConfig = AppUpdateConfig(
                latestVersionCode = extractedCode,
                minimumSupportedVersionCode = minCode,
                versionName = displayVersion,
                apkUrl = "",
                releasePageUrl = if (isOfficialRepoUrl(htmlUrl)) htmlUrl else GITHUB_RELEASES_PAGE_URL,
                releaseNotes = notes,
                isMandatory = mandatory,
                latestVersion = displayVersion,
                minimumVersion = displayVersion,
                updateRequired = mandatory || (extractedCode > 0 && currentVersionCode < extractedCode),
                downloadUrl = "",
                source = "github_release"
            )

            val isNewer = shouldPromptUpdate(candidateConfig, currentVersionCode, currentVersionName)
            val officialApk = selectOfficialApkAsset(
                assets = json.optJSONArray("assets"),
                releaseTag = rawTag,
                releaseVersionName = displayVersion,
                preferredApkFile = usableManifest?.apkFileName.orEmpty()
            )

            if (!isNewer) {
                return UpdateCheckResult.UpToDate(
                    latestVersionName = displayVersion,
                    latestVersionCode = extractedCode
                )
            }

            if (officialApk == null) {
                return UpdateCheckResult.MissingApkAsset(
                    versionName = displayVersion,
                    message = "Update v$displayVersion is published on GitHub, but no official Sri Vinayaka PG APK asset is attached."
                )
            }

            UpdateCheckResult.UpdateAvailable(
                candidateConfig.copy(
                    apkUrl = officialApk.second,
                    downloadUrl = officialApk.second,
                    apkFileName = officialApk.first
                )
            )
        } catch (_: Exception) {
            UpdateCheckResult.Unavailable("Failed to parse GitHub release metadata.")
        }
    }

    /**
     * Parses a GitHub Releases API JSON payload (`/releases/latest`).
     * Returns null when the latest release is missing an official APK asset, is draft/prerelease, or is invalid.
     */
    internal fun parseGitHubReleaseJson(
        bodyStr: String,
        versionManifestOverride: AppUpdateConfig? = null,
        currentVersionCode: Int = BuildConfig.VERSION_CODE,
        currentVersionName: String = BuildConfig.VERSION_NAME
    ): AppUpdateConfig? {
        return when (
            val result = inspectGitHubReleaseJson(
                bodyStr = bodyStr,
                versionManifestOverride = versionManifestOverride,
                currentVersionCode = currentVersionCode,
                currentVersionName = currentVersionName
            )
        ) {
            is UpdateCheckResult.UpdateAvailable -> result.config
            else -> null
        }
    }

    /**
     * Parses a `version.json` manifest supporting both legacy keys (`latestVersionCode`, `versionName`, `apkUrl`)
     * and repository keys (`version`, `versionCode`, `apkFile`, `releaseNotes`).
     */
    internal fun parseVersionManifestJson(
        bodyStr: String,
        currentVersionCode: Int = BuildConfig.VERSION_CODE
    ): AppUpdateConfig? {
        if (bodyStr.isBlank()) return null
        return try {
            val json = JSONObject(bodyStr)
            val latestCode = when {
                json.optInt("latestVersionCode", 0) > 0 -> json.optInt("latestVersionCode", 0)
                json.optInt("latest_version_code", 0) > 0 -> json.optInt("latest_version_code", 0)
                json.optInt("versionCode", 0) > 0 -> json.optInt("versionCode", 0)
                json.optInt("version_code", 0) > 0 -> json.optInt("version_code", 0)
                else -> 0
            }
            val minCode = json.optInt(
                "minimumSupportedVersionCode",
                json.optInt("minimum_supported_version_code", 1)
            ).coerceAtLeast(1)

            val vName = sequenceOf(
                json.optString("versionName", ""),
                json.optString("latestVersion", ""),
                json.optString("version", "")
            ).map { it.trim().removePrefix("v").removePrefix("V") }
                .firstOrNull { it.isNotBlank() && parseVersionParts(it).isNotEmpty() }
                .orEmpty()

            if (vName.isBlank() && latestCode <= 0) return null

            val apkFileName = json.optString("apkFile", "").trim()

            val directApkUrl = sequenceOf(
                json.optString("apkUrl", ""),
                json.optString("downloadUrl", ""),
                json.optString("releaseUrl", ""),
                json.optString("fallbackApkUrl", "")
            ).map { it.trim() }
                .firstOrNull { isValidApkDownloadUrl(it) }
                .orEmpty()

            val notes = formatReleaseNotes(json.optString("releaseNotes", ""))
                .ifBlank { "Bug fixes, improvements, and latest updates." }
            val mandatory = minCode > 1 && currentVersionCode < minCode

            AppUpdateConfig(
                latestVersionCode = latestCode,
                minimumSupportedVersionCode = minCode,
                versionName = vName,
                apkUrl = directApkUrl,
                releasePageUrl = GITHUB_RELEASES_PAGE_URL,
                releaseNotes = notes,
                isMandatory = mandatory,
                latestVersion = vName,
                minimumVersion = vName,
                updateRequired = mandatory || (latestCode > 0 && currentVersionCode < latestCode),
                downloadUrl = directApkUrl,
                source = "version_manifest",
                apkFileName = apkFileName
            )
        } catch (_: Exception) {
            null
        }
    }

    /**
     * Finds the `version.json` asset download URL from a GitHub release response, if attached.
     */
    private fun findVersionJsonAssetUrl(releaseJsonBody: String): String? {
        return try {
            val assets = JSONObject(releaseJsonBody).optJSONArray("assets") ?: return null
            for (i in 0 until assets.length()) {
                val asset = assets.optJSONObject(i) ?: continue
                val name = asset.optString("name", "")
                val url = asset.optString("browser_download_url", "").trim()
                if (name.equals("version.json", ignoreCase = true) && isOfficialRepoUrl(url)) {
                    return url
                }
            }
            null
        } catch (_: Exception) {
            null
        }
    }

    private fun fetchUrlBody(url: String, isGitHubApi: Boolean = false): String? {
        if (!isTrustedHttpsUrl(url)) return null
        return try {
            val builder = Request.Builder()
                .url(url)
                .header("User-Agent", "SriVinayakaPG-Android/${BuildConfig.VERSION_NAME}")
            if (isGitHubApi) {
                builder.header("Accept", "application/vnd.github+json")
            }
            httpClient.newCall(builder.build()).execute().use { response ->
                if (!response.isSuccessful) return null
                response.body?.string()?.takeIf { it.isNotBlank() }
            }
        } catch (_: Exception) {
            null
        }
    }

    /**
     * Validates an HTTP response represents an actual APK binary download rather than an HTML/text 404 or JSON error.
     */
    internal fun isValidApkHttpResponse(
        httpCode: Int,
        contentType: String?,
        firstTwoBytes: ByteArray? = null
    ): Boolean {
        if (httpCode !in 200..299) return false
        val ct = contentType.orEmpty().lowercase()
        if (ct.contains("text/html") || ct.contains("text/plain") || ct.contains("application/json")) {
            return false
        }
        if (firstTwoBytes != null && firstTwoBytes.size >= 2) {
            // Valid APK files are ZIP archives starting with magic bytes "PK" (0x50, 0x4B).
            return firstTwoBytes[0] == 0x50.toByte() && firstTwoBytes[1] == 0x4B.toByte()
        }
        return true
    }

    /**
     * Verifies the GitHub release APK URL is actually reachable and returns a valid APK (not a 404 page).
     * Uses HEAD first, falling back to a 2-byte Range GET to inspect the APK/ZIP "PK" magic header.
     */
    internal fun verifyRemoteApkUrlReachable(apkUrl: String): Boolean {
        if (!isValidApkDownloadUrl(apkUrl)) return false
        return try {
            val headRequest = Request.Builder()
                .url(apkUrl)
                .head()
                .header("User-Agent", "SriVinayakaPG-Android/${BuildConfig.VERSION_NAME}")
                .build()
            httpClient.newCall(headRequest).execute().use { response ->
                val contentLength = response.header("Content-Length")?.toLongOrNull() ?: -1L
                val ct = response.header("Content-Type")
                if (response.isSuccessful && isValidApkHttpResponse(response.code, ct) && (contentLength < 0 || contentLength > 0)) {
                    return true
                }
                if (response.code == 404 || response.code == 410) {
                    return false
                }
            }

            // Fallback: 2-byte Range GET to verify the endpoint serves a real APK (ZIP "PK" header)
            val rangeRequest = Request.Builder()
                .url(apkUrl)
                .get()
                .header("Range", "bytes=0-1")
                .header("User-Agent", "SriVinayakaPG-Android/${BuildConfig.VERSION_NAME}")
                .build()
            httpClient.newCall(rangeRequest).execute().use { response ->
                val headerBytes = ByteArray(2)
                val read = response.body?.byteStream()?.read(headerBytes) ?: -1
                val sample = if (read >= 2) headerBytes else null
                isValidApkHttpResponse(response.code, response.header("Content-Type"), sample)
            }
        } catch (_: Exception) {
            false
        }
    }

    /**
     * Checks GitHub (`Anil-Entrepreneur/sri-vinayaka-pg-app`) for a published, non-draft, non-prerelease release.
     * Never falls back to `version.json` alone to prompt an update when no published release or reachable APK exists.
     */
    suspend fun checkRemoteUpdateResult(
        currentVersionCode: Int = BuildConfig.VERSION_CODE,
        currentVersionName: String = BuildConfig.VERSION_NAME
    ): UpdateCheckResult = withContext(Dispatchers.IO) {
        val releaseBody = fetchUrlBody(GITHUB_RELEASES_LATEST_URL, isGitHubApi = true)
        if (releaseBody.isNullOrBlank()) {
            return@withContext UpdateCheckResult.Unavailable(
                "No published GitHub release is available yet."
            )
        }

        val versionAssetUrl = findVersionJsonAssetUrl(releaseBody)
        val assetManifest = versionAssetUrl?.let { url ->
            fetchUrlBody(url)?.let { parseVersionManifestJson(it, currentVersionCode) }
        }
        // Only enrich versionCode/minimumSupportedVersionCode from main/version.json if its version matches the release tag.
        val enrichmentManifest = assetManifest ?: fetchUrlBody(GITHUB_VERSION_URL)?.let {
            parseVersionManifestJson(it, currentVersionCode)
        }

        val result = inspectGitHubReleaseJson(
            bodyStr = releaseBody,
            versionManifestOverride = enrichmentManifest,
            currentVersionCode = currentVersionCode,
            currentVersionName = currentVersionName
        )

        if (result is UpdateCheckResult.UpdateAvailable) {
            val isReachable = verifyRemoteApkUrlReachable(result.config.apkUrl)
            if (!isReachable) {
                return@withContext UpdateCheckResult.MissingApkAsset(
                    versionName = result.config.versionName,
                    message = "Update v${result.config.versionName} is not yet published for download. Please try again later."
                )
            }
        }

        result
    }

    /**
     * Convenience wrapper returning [AppUpdateConfig] only when a newer update with a verified APK URL is available.
     */
    suspend fun checkRemoteUpdateConfig(): AppUpdateConfig? {
        return when (val result = checkRemoteUpdateResult()) {
            is UpdateCheckResult.UpdateAvailable -> result.config
            else -> null
        }
    }

    /**
     * Opens the verified official APK download URL from the latest GitHub release in the browser.
     */
    fun openUpdateLink(context: Context, config: AppUpdateConfig): Boolean {
        val target = sequenceOf(config.apkUrl, config.downloadUrl)
            .map { it.trim() }
            .firstOrNull { isValidApkDownloadUrl(it) }
            ?: return false

        return try {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(target)).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
            true
        } catch (e: Exception) {
            Toast.makeText(context, "Unable to open update link: ${e.localizedMessage ?: "No browser found"}", Toast.LENGTH_LONG).show()
            false
        }
    }

    /**
     * Computes SHA-256 hex fingerprints of all signing certificates attached to a [PackageInfo].
     */
    @Suppress("DEPRECATION")
    private fun extractCertSha256Set(packageInfo: PackageInfo): Set<String> {
        val signatures = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            val signingInfo = packageInfo.signingInfo ?: return emptySet()
            if (signingInfo.hasMultipleSigners()) signingInfo.apkContentsSigners
            else signingInfo.signingCertificateHistory
        } else {
            packageInfo.signatures
        } ?: return emptySet()

        val digest = MessageDigest.getInstance("SHA-256")
        return signatures.map { sig ->
            digest.reset()
            digest.digest(sig.toByteArray()).joinToString("") { "%02x".format(it) }
        }.toSet()
    }

    /**
     * Pure validation helper checking package ID, non-downgrade versionCode, and matching signing certificate.
     */
    internal fun evaluateApkMetadata(
        expectedPackage: String,
        installedVersionCode: Long,
        installedCerts: Set<String>,
        archivePackage: String?,
        archiveVersionCode: Long,
        archiveCerts: Set<String>
    ): Pair<Boolean, String> {
        if (archivePackage.isNullOrBlank() || archivePackage != expectedPackage) {
            return Pair(false, "Security check failed: APK package ID does not match this app.")
        }
        if (archiveVersionCode < installedVersionCode) {
            return Pair(false, "Downloaded APK is older than the currently installed version.")
        }
        if (installedCerts.isNotEmpty() && archiveCerts.isNotEmpty() && installedCerts.intersect(archiveCerts).isEmpty()) {
            return Pair(
                false,
                "Update signature does not match the installed app. Cannot install an incompatible APK."
            )
        }
        return Pair(true, "APK verified.")
    }

    /**
     * Verifies that a downloaded APK is a valid archive belonging to this exact app package,
     * is not a downgrade, and matches the installed signing certificate so Android can update
     * in-place while preserving user data (without forcing an uninstall).
     */
    @Suppress("DEPRECATION")
    fun verifyDownloadedApk(context: Context, apkFile: File): Pair<Boolean, String> {
        if (!apkFile.exists() || apkFile.length() <= 0L) {
            return Pair(false, "Downloaded APK file is missing or empty.")
        }
        return try {
            val pm = context.packageManager
            val flags = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                PackageManager.GET_SIGNING_CERTIFICATES
            } else {
                PackageManager.GET_SIGNATURES
            }
            val archiveInfo = pm.getPackageArchiveInfo(apkFile.absolutePath, flags)
                ?: return Pair(false, "Downloaded file is not a valid Android APK package.")

            val installedInfo = pm.getPackageInfo(context.packageName, flags)
            val installedCode = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                installedInfo.longVersionCode
            } else {
                installedInfo.versionCode.toLong()
            }
            val archiveCode = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                archiveInfo.longVersionCode
            } else {
                archiveInfo.versionCode.toLong()
            }

            evaluateApkMetadata(
                expectedPackage = context.packageName,
                installedVersionCode = installedCode,
                installedCerts = extractCertSha256Set(installedInfo),
                archivePackage = archiveInfo.packageName,
                archiveVersionCode = archiveCode,
                archiveCerts = extractCertSha256Set(archiveInfo)
            )
        } catch (e: Exception) {
            Pair(false, "Unable to verify downloaded APK: ${e.localizedMessage ?: "Unknown error"}")
        }
    }

    /**
     * Downloads APK file securely over HTTPS with strict URL, content-type, and package/signature checks.
     */
    suspend fun downloadApk(
        context: Context,
        downloadUrl: String,
        onProgress: (Int) -> Unit
    ): File? = withContext(Dispatchers.IO) {
        if (!isValidApkDownloadUrl(downloadUrl)) return@withContext null
        val dir = context.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS) ?: context.cacheDir
        if (!dir.exists()) dir.mkdirs()
        val tempFile = File(dir, "SriVinayakaPG_update.apk.part")
        val apkFile = File(dir, "SriVinayakaPG_update.apk")

        return@withContext try {
            val client = OkHttpClient.Builder()
                .connectTimeout(15, TimeUnit.SECONDS)
                .readTimeout(60, TimeUnit.SECONDS)
                .build()

            val request = Request.Builder()
                .url(downloadUrl)
                .header("User-Agent", "SriVinayakaPG-Android/${BuildConfig.VERSION_NAME}")
                .build()

            client.newCall(request).execute().use { response ->
                val body = response.body ?: return@withContext null
                val contentType = response.header("Content-Type")
                if (!isValidApkHttpResponse(response.code, contentType)) {
                    return@withContext null
                }

                val contentLength = body.contentLength()
                if (tempFile.exists()) tempFile.delete()

                body.byteStream().use { inputStream ->
                    FileOutputStream(tempFile).use { outputStream ->
                        val data = ByteArray(8192)
                        var total: Long = 0
                        var count: Int

                        while (inputStream.read(data).also { count = it } != -1) {
                            total += count
                            if (contentLength > 0) {
                                val progress = ((total * 100) / contentLength).toInt().coerceIn(0, 100)
                                withContext(Dispatchers.Main) {
                                    onProgress(progress)
                                }
                            }
                            outputStream.write(data, 0, count)
                        }
                        outputStream.flush()
                    }
                }
            }

            val (isValid, reason) = verifyDownloadedApk(context, tempFile)
            if (!isValid) {
                tempFile.delete()
                withContext(Dispatchers.Main) {
                    Toast.makeText(context, reason, Toast.LENGTH_LONG).show()
                }
                return@withContext null
            }

            if (apkFile.exists()) apkFile.delete()
            if (!tempFile.renameTo(apkFile)) {
                tempFile.copyTo(apkFile, overwrite = true)
                tempFile.delete()
            }

            withContext(Dispatchers.Main) { onProgress(100) }
            apkFile
        } catch (_: Exception) {
            if (tempFile.exists()) tempFile.delete()
            null
        }
    }

    /**
     * Prompts the Android system installer for a verified APK file (preserves app data on normal upgrades).
     */
    fun installApk(context: Context, apkFile: File) {
        val (isValid, reason) = verifyDownloadedApk(context, apkFile)
        if (!isValid) {
            Toast.makeText(context, reason, Toast.LENGTH_LONG).show()
            return
        }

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
            Toast.makeText(context, "Installation failed: ${e.message}", Toast.LENGTH_LONG).show()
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
    val isMandatory = updateConfig.isMandatory || AppUpdateManager.isMandatoryUpdate(updateConfig, currentVersionCode)
    val latestLabel = buildString {
        append("v${updateConfig.versionName.ifBlank { "?" }}")
        if (updateConfig.latestVersionCode > 0) {
            append(" (Build ${updateConfig.latestVersionCode})")
        }
    }

    Dialog(
        onDismissRequest = { if (!isMandatory) onDismiss() },
        properties = DialogProperties(
            dismissOnBackPress = !isMandatory,
            dismissOnClickOutside = !isMandatory
        )
    ) {
        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 10.dp),
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth()
                .testTag("app_update_dialog")
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .clip(CircleShape)
                        .background(
                            if (isMandatory) MaterialTheme.colorScheme.errorContainer
                            else MaterialTheme.colorScheme.primaryContainer
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.SystemUpdate,
                        contentDescription = "Update available",
                        tint = if (isMandatory) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(34.dp)
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                Text(
                    text = if (isMandatory) "Update Required" else "Update Available",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = if (isMandatory) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
                    textAlign = TextAlign.Center
                )

                Text(
                    text = if (isMandatory) {
                        "Please update Sri Vinayaka PG to continue using the app."
                    } else {
                        "A newer release of Sri Vinayaka PG is ready to download."
                    },
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(top = 4.dp, bottom = 14.dp)
                )

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text(
                            text = "v$currentVersion ($currentVersionCode)",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }

                    Text(
                        text = "→",
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )

                    Surface(
                        color = MaterialTheme.colorScheme.primaryContainer,
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text(
                            text = latestLabel,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }
                }

                if (updateConfig.releaseNotes.isNotBlank()) {
                    Spacer(modifier = Modifier.height(16.dp))
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 140.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f))
                            .verticalScroll(rememberScrollState())
                            .padding(12.dp)
                    ) {
                        Text(
                            text = "What's New",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = updateConfig.releaseNotes,
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            lineHeight = 17.sp
                        )
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))

                Button(
                    onClick = {
                        val opened = AppUpdateManager.openUpdateLink(context, updateConfig)
                        if (!opened) {
                            Toast.makeText(
                                context,
                                "Download link is unavailable right now. Please try again later.",
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("update_now_button"),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.OpenInNew,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("UPDATE NOW", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                }

                if (!isMandatory) {
                    Spacer(modifier = Modifier.height(6.dp))
                    TextButton(
                        onClick = {
                            AppUpdateManager.markReleaseDismissed(context, updateConfig)
                            onDismiss()
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("update_later_button")
                    ) {
                        Text("LATER", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }
    }
}
