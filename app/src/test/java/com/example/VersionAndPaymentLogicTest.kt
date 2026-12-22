package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class VersionAndPaymentLogicTest {

    private val expectedRepoBase = "https://github.com/Anil-Entrepreneur/sri-vinayaka-pg-app"

    @Test
    fun githubRepositoryConfiguration_usesOfficialRepository() {
        assertEquals("Anil-Entrepreneur", AppUpdateManager.GITHUB_OWNER)
        assertEquals("sri-vinayaka-pg-app", AppUpdateManager.GITHUB_REPO)
        assertEquals(
            "https://api.github.com/repos/Anil-Entrepreneur/sri-vinayaka-pg-app",
            AppUpdateManager.GITHUB_REPO_API_URL
        )
        assertEquals(
            "https://api.github.com/repos/Anil-Entrepreneur/sri-vinayaka-pg-app/releases/latest",
            AppUpdateManager.GITHUB_RELEASES_LATEST_URL
        )
        assertEquals(
            "https://raw.githubusercontent.com/Anil-Entrepreneur/sri-vinayaka-pg-app/main/version.json",
            AppUpdateManager.GITHUB_VERSION_URL
        )
        assertFalse(AppUpdateManager.GITHUB_RELEASES_LATEST_URL.contains("anilkumargosala123", ignoreCase = true))
        assertFalse(AppUpdateManager.GITHUB_RELEASES_LATEST_URL.contains("srivinayakapg", ignoreCase = true))
    }

    @Test
    fun parseGitHubReleaseJson_readsTagApkAndBuildCode() {
        val json = """
            {
              "tag_name": "v2.4",
              "name": "Sri Vinayaka PG v2.4 (Build 18)",
              "body": "## What's New\n- Automatic GitHub update check\n- Admin Add Fees page",
              "html_url": "$expectedRepoBase/releases/tag/v2.4",
              "draft": false,
              "prerelease": false,
              "assets": [
                {
                  "name": "helper-tool.apk",
                  "browser_download_url": "$expectedRepoBase/releases/download/v2.4/helper-tool.apk"
                },
                {
                  "name": "student-app.apk",
                  "browser_download_url": "$expectedRepoBase/releases/download/v2.4/student-app.apk"
                },
                {
                  "name": "SriVinayakaPG_v2.4.apk",
                  "browser_download_url": "$expectedRepoBase/releases/download/v2.4/SriVinayakaPG_v2.4.apk"
                }
              ]
            }
        """.trimIndent()

        val cfg = AppUpdateManager.parseGitHubReleaseJson(
            bodyStr = json,
            currentVersionCode = 17,
            currentVersionName = "2.3"
        )
        assertNotNull(cfg)
        assertEquals("2.4", cfg!!.versionName)
        assertEquals(18, cfg.latestVersionCode)
        assertEquals(
            "$expectedRepoBase/releases/download/v2.4/SriVinayakaPG_v2.4.apk",
            cfg.apkUrl
        )
        assertEquals("SriVinayakaPG_v2.4.apk", cfg.apkFileName)
        assertTrue(AppUpdateManager.shouldPromptUpdate(cfg, currentVersionCode = 17, currentVersionName = "2.3"))
        assertFalse(AppUpdateManager.shouldPromptUpdate(cfg, currentVersionCode = 18, currentVersionName = "2.4"))
        assertFalse(AppUpdateManager.shouldPromptUpdate(cfg, currentVersionCode = 19, currentVersionName = "2.5"))
    }

    @Test
    fun inspectGitHubReleaseJson_missingOrUnrelatedOrOutdatedApk_returnsMissingApkAsset() {
        val noAssetsJson = """
            {
              "tag_name": "v2.4",
              "name": "Sri Vinayaka PG v2.4 (Build 18)",
              "html_url": "$expectedRepoBase/releases/tag/v2.4",
              "draft": false,
              "prerelease": false,
              "assets": []
            }
        """.trimIndent()

        val resMissing = AppUpdateManager.inspectGitHubReleaseJson(
            bodyStr = noAssetsJson,
            currentVersionCode = 17,
            currentVersionName = "2.3"
        )
        assertTrue(resMissing is UpdateCheckResult.MissingApkAsset)
        assertNull(
            AppUpdateManager.parseGitHubReleaseJson(
                bodyStr = noAssetsJson,
                currentVersionCode = 17,
                currentVersionName = "2.3"
            )
        )

        val unrelatedApkJson = """
            {
              "tag_name": "v2.4",
              "name": "Sri Vinayaka PG v2.4 (Build 18)",
              "html_url": "$expectedRepoBase/releases/tag/v2.4",
              "draft": false,
              "prerelease": false,
              "assets": [
                {
                  "name": "unrelated-utility.apk",
                  "browser_download_url": "$expectedRepoBase/releases/download/v2.4/unrelated-utility.apk"
                },
                {
                  "name": "SriVinayakaPG_v2.3.apk",
                  "browser_download_url": "$expectedRepoBase/releases/download/v2.3/SriVinayakaPG_v2.3.apk"
                }
              ]
            }
        """.trimIndent()

        val resUnrelated = AppUpdateManager.inspectGitHubReleaseJson(
            bodyStr = unrelatedApkJson,
            currentVersionCode = 17,
            currentVersionName = "2.3"
        )
        assertTrue(resUnrelated is UpdateCheckResult.MissingApkAsset)
    }

    @Test
    fun inspectGitHubReleaseJson_upToDate_returnsUpToDate() {
        val currentJson = """
            {
              "tag_name": "v2.3",
              "name": "Sri Vinayaka PG v2.3 (Build 17)",
              "html_url": "$expectedRepoBase/releases/tag/v2.3",
              "draft": false,
              "prerelease": false,
              "assets": [
                {
                  "name": "SriVinayakaPG_v2.3.apk",
                  "browser_download_url": "$expectedRepoBase/releases/download/v2.3/SriVinayakaPG_v2.3.apk"
                }
              ]
            }
        """.trimIndent()

        val result = AppUpdateManager.inspectGitHubReleaseJson(
            bodyStr = currentJson,
            currentVersionCode = 17,
            currentVersionName = "2.3"
        )
        assertTrue(result is UpdateCheckResult.UpToDate)
    }

    @Test
    fun inspectGitHubReleaseJson_supportsMandatoryAndFutureReleases() {
        val manifest = AppUpdateConfig(
            latestVersionCode = 20,
            minimumSupportedVersionCode = 19,
            versionName = "2.6",
            apkUrl = "",
            releaseNotes = "Required security update",
            apkFileName = "SriVinayakaPG_v2.6.apk"
        )
        val futureJson = """
            {
              "tag_name": "v2.6",
              "name": "Sri Vinayaka PG v2.6",
              "body": "Security fixes",
              "html_url": "$expectedRepoBase/releases/tag/v2.6",
              "draft": false,
              "prerelease": false,
              "assets": [
                {
                  "name": "SriVinayakaPG_v2.6.apk",
                  "browser_download_url": "$expectedRepoBase/releases/download/v2.6/SriVinayakaPG_v2.6.apk"
                }
              ]
            }
        """.trimIndent()

        val mandatoryRes = AppUpdateManager.inspectGitHubReleaseJson(
            bodyStr = futureJson,
            versionManifestOverride = manifest,
            currentVersionCode = 17,
            currentVersionName = "2.3"
        ) as UpdateCheckResult.UpdateAvailable
        assertTrue(mandatoryRes.config.isMandatory)
        assertTrue(AppUpdateManager.isMandatoryUpdate(mandatoryRes.config, currentVersionCode = 18))
        assertFalse(AppUpdateManager.isMandatoryUpdate(mandatoryRes.config, currentVersionCode = 19))

        assertTrue(AppUpdateManager.isOlderVersion("2.3", "2.4"))
        assertTrue(AppUpdateManager.isOlderVersion("2.4", "2.5"))
        assertTrue(AppUpdateManager.isOlderVersion("2.5", "2.6"))
        assertTrue(AppUpdateManager.isOlderVersion("2.9", "2.10"))
        assertFalse(AppUpdateManager.isOlderVersion("2.6", "2.6"))
    }

    @Test
    fun parseGitHubReleaseJson_ignoresDraftAndPrerelease() {
        val draft = """{"tag_name":"v3.0","draft":true,"prerelease":false,"html_url":"$expectedRepoBase"}"""
        val pre = """{"tag_name":"v3.0-beta","draft":false,"prerelease":true,"html_url":"$expectedRepoBase"}"""
        assertNull(AppUpdateManager.parseGitHubReleaseJson(draft))
        assertNull(AppUpdateManager.parseGitHubReleaseJson(pre))
    }

    @Test
    fun parseVersionManifestJson_supportsRepoSchemaAndLegacySchema() {
        val repoJson = """
            {
              "version": "2.4",
              "versionCode": 18,
              "apkFile": "SriVinayakaPG_v2.4.apk",
              "releaseNotes": "Fee management improvements"
            }
        """.trimIndent()
        val cfg1 = AppUpdateManager.parseVersionManifestJson(repoJson, currentVersionCode = 17)
        assertNotNull(cfg1)
        assertEquals("2.4", cfg1!!.versionName)
        assertEquals(18, cfg1.latestVersionCode)
        assertEquals("SriVinayakaPG_v2.4.apk", cfg1.apkFileName)
        assertEquals("", cfg1.apkUrl)

        val legacyJson = """
            {
              "versionName": "2.3",
              "latestVersionCode": 17,
              "apkUrl": "$expectedRepoBase/releases/download/v2.3/SriVinayakaPG_v2.3.apk"
            }
        """.trimIndent()
        val cfg2 = AppUpdateManager.parseVersionManifestJson(legacyJson, currentVersionCode = 17)
        assertNotNull(cfg2)
        assertEquals("2.3", cfg2!!.versionName)
        assertEquals(17, cfg2.latestVersionCode)
        assertFalse(AppUpdateManager.shouldPromptUpdate(cfg2, currentVersionCode = 17, currentVersionName = "2.3"))
    }

    @Test
    fun isTrustedHttpsUrl_andOfficialRepoUrl_validateCorrectly() {
        assertTrue(AppUpdateManager.isTrustedHttpsUrl("$expectedRepoBase/releases/latest"))
        assertTrue(AppUpdateManager.isOfficialRepoUrl("$expectedRepoBase/releases/download/v2.4/SriVinayakaPG_v2.4.apk"))
        assertTrue(AppUpdateManager.isValidApkDownloadUrl("$expectedRepoBase/releases/download/v2.4/SriVinayakaPG_v2.4.apk"))
        assertTrue(AppUpdateManager.isTrustedHttpsUrl("https://objects.githubusercontent.com/some/file.apk"))
        assertFalse(AppUpdateManager.isOfficialRepoUrl("https://github.com/anilkumargosala123/srivinayakapg/releases/latest"))
        assertFalse(AppUpdateManager.isValidApkDownloadUrl("https://github.com/anilkumargosala123/srivinayakapg/releases/download/v2.4/SriVinayakaPG_v2.4.apk"))
        assertFalse(AppUpdateManager.isValidApkDownloadUrl("$expectedRepoBase/releases/latest"))
        assertFalse(AppUpdateManager.isTrustedHttpsUrl("http://github.com/Anil-Entrepreneur/sri-vinayaka-pg-app"))
        assertFalse(AppUpdateManager.isTrustedHttpsUrl("javascript:alert(1)"))
        assertFalse(AppUpdateManager.isTrustedHttpsUrl("https://evil.example.com/app.apk"))
    }

    @Test
    fun parseValidPositiveAmount_rejectsInvalidZeroAndNegative() {
        assertEquals(6000.0, PaymentSyncHelper.parseValidPositiveAmount("6000")!!, 0.001)
        assertEquals(5500.5, PaymentSyncHelper.parseValidPositiveAmount("₹ 5,500.50")!!, 0.001)
        assertNull(PaymentSyncHelper.parseValidPositiveAmount(""))
        assertNull(PaymentSyncHelper.parseValidPositiveAmount("0"))
        assertNull(PaymentSyncHelper.parseValidPositiveAmount("-500"))
        assertNull(PaymentSyncHelper.parseValidPositiveAmount("abc"))
    }

    @Test
    fun extractMonthFromIncomeFields_readsRemarksTagOrDate() {
        assertEquals(
            "December 2026",
            PaymentSyncHelper.extractMonthFromIncomeFields(
                monthField = "",
                remarks = "Admin Fee Entry (Cash) | Month: December 2026 | Hostel: Main",
                dateStr = "21 Dec 2026"
            )
        )
        assertEquals(
            "November 2026",
            PaymentSyncHelper.extractMonthFromIncomeFields(
                monthField = "",
                remarks = "UPI Verified",
                dateStr = "04 Nov 2026"
            )
        )
        assertEquals(
            "September 2026",
            PaymentSyncHelper.extractMonthFromIncomeFields(
                monthField = "",
                remarks = "",
                dateStr = "23 Sep 2026, 02:52 AM"
            )
        )
    }

    @Test
    fun matchesStudentStrict_preventsCrossStudentNameCollision() {
        assertFalse(
            PaymentSyncHelper.matchesStudentStrict(
                targetStudentId = "S101",
                targetStudentName = "Anil Kumar",
                targetStudentPhone = "9876543210",
                recordStudentId = "S113",
                recordStudentName = "Anil Kumar gosala"
            )
        )
        assertTrue(
            PaymentSyncHelper.matchesStudentStrict(
                targetStudentId = "S113",
                targetStudentName = "Anil Kumar gosala",
                targetStudentPhone = "9876543210",
                recordStudentId = "S113",
                recordStudentName = "Anil Kumar"
            )
        )
        assertFalse(
            PaymentSyncHelper.matchesStudentStrict(
                targetStudentId = "S101",
                targetStudentName = "Anil Kumar",
                targetStudentPhone = "9876543210",
                recordStudentId = "",
                recordStudentName = "Anil Kumar gosala",
                recordStudentPhone = "9999999999"
            )
        )
        assertTrue(
            PaymentSyncHelper.matchesStudentStrict(
                targetStudentId = "S101",
                targetStudentName = "Anil Kumar",
                targetStudentPhone = "9876543210",
                recordStudentId = "",
                recordStudentName = "Anil Kumar",
                recordStudentPhone = "+91 9876543210"
            )
        )
    }

    @Test
    fun laterButton_dismissesForCurrentSessionOnly_notPermanently() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val prefs = context.getSharedPreferences("app_update_prefs", Context.MODE_PRIVATE)
        // Seed a legacy permanent dismissal flag to confirm it is cleared automatically.
        prefs.edit().putString("dismissed_release_key", "2.5_19").commit()

        AppUpdateManager.resetSessionDismissal()
        val v25 = AppUpdateConfig(
            latestVersionCode = 19,
            minimumSupportedVersionCode = 1,
            versionName = "2.5",
            apkUrl = "$expectedRepoBase/releases/download/v2.5/SriVinayakaPG_v2.5.apk",
            releaseNotes = "Update"
        )

        // 1. Older installed version shows popup (legacy SharedPreferences flag ignored & cleared).
        assertFalse(AppUpdateManager.wasReleaseDismissed(context, v25))
        assertFalse(prefs.contains("dismissed_release_key"))

        // 2. Clicking Later closes popup for the current session only.
        AppUpdateManager.markReleaseDismissed(context, v25)
        assertTrue(AppUpdateManager.wasReleaseDismissed(context, v25))
        assertFalse(prefs.contains("dismissed_release_key"))

        // 3. Relaunching the app (fresh session memory) shows the popup again.
        AppUpdateManager.resetSessionDismissal()
        assertFalse(AppUpdateManager.wasReleaseDismissed(context, v25))
    }

    @Test
    fun versionCode_isPrimaryComparison() {
        val v25 = AppUpdateConfig(
            latestVersionCode = 19,
            minimumSupportedVersionCode = 1,
            versionName = "2.5",
            apkUrl = "$expectedRepoBase/releases/download/v2.5/SriVinayakaPG_v2.5.apk",
            releaseNotes = "Update"
        )
        // 18 < 19 -> show popup
        assertTrue(AppUpdateManager.shouldPromptUpdate(v25, currentVersionCode = 18, currentVersionName = "2.4"))
        // 19 == 19 -> do not show popup (even if versionName differs)
        assertFalse(AppUpdateManager.shouldPromptUpdate(v25, currentVersionCode = 19, currentVersionName = "2.4"))
        // 20 > 19 -> do not show popup (even if versionName differs)
        assertFalse(AppUpdateManager.shouldPromptUpdate(v25, currentVersionCode = 20, currentVersionName = "2.4"))
    }

    @Test
    fun v25Release_detectedFromV24AndUpToDateForV25() {
        val v25Json = """
            {
              "tag_name": "v2.5",
              "name": "Sri Vinayaka PG v2.5 (Build 19)",
              "body": "Production signing guard and APK verification",
              "html_url": "$expectedRepoBase/releases/tag/v2.5",
              "draft": false,
              "prerelease": false,
              "assets": [
                {
                  "name": "SriVinayakaPG_v2.5.apk",
                  "browser_download_url": "$expectedRepoBase/releases/download/v2.5/SriVinayakaPG_v2.5.apk"
                }
              ]
            }
        """.trimIndent()

        val updateFromV24 = AppUpdateManager.inspectGitHubReleaseJson(
            bodyStr = v25Json,
            currentVersionCode = 18,
            currentVersionName = "2.4"
        )
        assertTrue(updateFromV24 is UpdateCheckResult.UpdateAvailable)
        val cfg = (updateFromV24 as UpdateCheckResult.UpdateAvailable).config
        assertEquals("2.5", cfg.versionName)
        assertEquals(19, cfg.latestVersionCode)
        assertEquals(
            "$expectedRepoBase/releases/download/v2.5/SriVinayakaPG_v2.5.apk",
            cfg.apkUrl
        )

        val currentOnV25 = AppUpdateManager.inspectGitHubReleaseJson(
            bodyStr = v25Json,
            currentVersionCode = 19,
            currentVersionName = "2.5"
        )
        assertTrue(currentOnV25 is UpdateCheckResult.UpToDate)
    }

    @Test
    fun isValidApkHttpResponse_rejectsHtmlAnd404AndAcceptsApk() {
        assertTrue(AppUpdateManager.isValidApkHttpResponse(200, "application/vnd.android.package-archive"))
        assertTrue(AppUpdateManager.isValidApkHttpResponse(200, "application/octet-stream"))
        assertTrue(AppUpdateManager.isValidApkHttpResponse(206, "application/octet-stream", byteArrayOf(0x50, 0x4B)))
        assertFalse(AppUpdateManager.isValidApkHttpResponse(404, "text/plain; charset=utf-8"))
        assertFalse(AppUpdateManager.isValidApkHttpResponse(200, "text/html; charset=utf-8"))
        assertFalse(AppUpdateManager.isValidApkHttpResponse(200, "text/plain"))
        assertFalse(AppUpdateManager.isValidApkHttpResponse(200, "application/json"))
        assertFalse(AppUpdateManager.isValidApkHttpResponse(200, "application/octet-stream", byteArrayOf(0x3C, 0x68))) // "<h"
    }

    @Test
    fun evaluateApkMetadata_acceptsValidProductionSignedApkAndRejectsMismatches() {
        val prodCert = setOf("aabbccddeeff00112233445566778899aabbccddeeff00112233445566778899")
        val otherCert = setOf("1111111111111111111111111111111111111111111111111111111111111111")

        // Valid production-signed upgrade
        val valid = AppUpdateManager.evaluateApkMetadata(
            expectedPackage = "com.aistudio.srivinayakapg.jfkqwe",
            installedVersionCode = 18L,
            installedCerts = prodCert,
            archivePackage = "com.aistudio.srivinayakapg.jfkqwe",
            archiveVersionCode = 19L,
            archiveCerts = prodCert
        )
        assertTrue(valid.first)

        // Wrong package ID rejected
        val wrongPkg = AppUpdateManager.evaluateApkMetadata(
            expectedPackage = "com.aistudio.srivinayakapg.jfkqwe",
            installedVersionCode = 18L,
            installedCerts = prodCert,
            archivePackage = "com.example.otherapp",
            archiveVersionCode = 19L,
            archiveCerts = prodCert
        )
        assertFalse(wrongPkg.first)

        // Downgrade rejected
        val downgrade = AppUpdateManager.evaluateApkMetadata(
            expectedPackage = "com.aistudio.srivinayakapg.jfkqwe",
            installedVersionCode = 19L,
            installedCerts = prodCert,
            archivePackage = "com.aistudio.srivinayakapg.jfkqwe",
            archiveVersionCode = 18L,
            archiveCerts = prodCert
        )
        assertFalse(downgrade.first)

        // Mismatched signing cert rejected
        val badSig = AppUpdateManager.evaluateApkMetadata(
            expectedPackage = "com.aistudio.srivinayakapg.jfkqwe",
            installedVersionCode = 18L,
            installedCerts = prodCert,
            archivePackage = "com.aistudio.srivinayakapg.jfkqwe",
            archiveVersionCode = 19L,
            archiveCerts = otherCert
        )
        assertFalse(badSig.first)
    }

    @Test
    fun verifyDownloadedApk_rejectsMissingAndInvalidFiles() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val missing = java.io.File(context.cacheDir, "does_not_exist.apk")
        assertFalse(AppUpdateManager.verifyDownloadedApk(context, missing).first)

        val fakeHtml = java.io.File(context.cacheDir, "fake_404.apk").apply {
            writeText("<html><body>404 Not Found</body></html>")
        }
        try {
            assertFalse(AppUpdateManager.verifyDownloadedApk(context, fakeHtml).first)
        } finally {
            fakeHtml.delete()
        }
    }

    @Test
    fun checkRemoteUpdateResult_matchesLiveGitHubV25Release() =
        kotlinx.coroutines.runBlocking {
            // Live GitHub repo now has published v2.5 (Build 19) with SriVinayakaPG_v2.5.apk (28.3 MB).
            val fromV24 = AppUpdateManager.checkRemoteUpdateResult(
                currentVersionCode = 18,
                currentVersionName = "2.4"
            )
            assertTrue(fromV24 is UpdateCheckResult.UpdateAvailable)
            val cfg = (fromV24 as UpdateCheckResult.UpdateAvailable).config
            assertEquals("2.5", cfg.versionName)
            assertEquals(19, cfg.latestVersionCode)
            assertEquals(
                "$expectedRepoBase/releases/download/v2.5/SriVinayakaPG_v2.5.apk",
                cfg.apkUrl
            )

            // Current v2.5 and prepared v2.6 must report UpToDate (never a false update prompt).
            val fromV25 = AppUpdateManager.checkRemoteUpdateResult(
                currentVersionCode = 19,
                currentVersionName = "2.5"
            )
            assertTrue(fromV25 is UpdateCheckResult.UpToDate)

            val fromV26 = AppUpdateManager.checkRemoteUpdateResult(
                currentVersionCode = 20,
                currentVersionName = "2.6"
            )
            assertTrue(fromV26 is UpdateCheckResult.UpToDate)
        }

    @Test
    fun v26VersionMatrix_coversAllSevenRequiredScenarios() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        AppUpdateManager.resetSessionDismissal()

        val v26ReleaseJson = """
            {
              "tag_name": "v2.6",
              "name": "Sri Vinayaka PG v2.6 (Build 20)",
              "body": "Supabase performance & freshness improvements",
              "html_url": "$expectedRepoBase/releases/tag/v2.6",
              "draft": false,
              "prerelease": false,
              "assets": [
                {
                  "name": "SriVinayakaPG_v2.6.apk",
                  "browser_download_url": "$expectedRepoBase/releases/download/v2.6/SriVinayakaPG_v2.6.apk"
                }
              ]
            }
        """.trimIndent()

        // Row 1: Installed 2.5 (19) -> Published 2.6 (20) with official APK -> UpdateAvailable
        val r1 = AppUpdateManager.inspectGitHubReleaseJson(v26ReleaseJson, currentVersionCode = 19, currentVersionName = "2.5")
        assertTrue(r1 is UpdateCheckResult.UpdateAvailable)
        val cfg26 = (r1 as UpdateCheckResult.UpdateAvailable).config
        assertEquals("2.6", cfg26.versionName)
        assertEquals(20, cfg26.latestVersionCode)
        assertEquals("$expectedRepoBase/releases/download/v2.6/SriVinayakaPG_v2.6.apk", cfg26.apkUrl)

        // Row 2: Installed 2.5 (19) -> No release (404 / empty) -> never UpdateAvailable
        assertNull(AppUpdateManager.parseGitHubReleaseJson("{}", currentVersionCode = 19, currentVersionName = "2.5"))

        // Row 3: Installed 2.5 (19) -> Published 2.6 (20) WITHOUT APK -> MissingApkAsset
        val v26NoApk = """
            {
              "tag_name": "v2.6",
              "name": "Sri Vinayaka PG v2.6 (Build 20)",
              "html_url": "$expectedRepoBase/releases/tag/v2.6",
              "draft": false,
              "prerelease": false,
              "assets": []
            }
        """.trimIndent()
        val r3 = AppUpdateManager.inspectGitHubReleaseJson(v26NoApk, currentVersionCode = 19, currentVersionName = "2.5")
        assertTrue(r3 is UpdateCheckResult.MissingApkAsset)

        // Row 4: Installed 2.5 (19) -> Published 2.6 (20), click LATER -> hidden this session, shown again on relaunch
        assertFalse(AppUpdateManager.wasReleaseDismissed(context, cfg26))
        AppUpdateManager.markReleaseDismissed(context, cfg26)
        assertTrue(AppUpdateManager.wasReleaseDismissed(context, cfg26))
        AppUpdateManager.resetSessionDismissal()
        assertFalse(AppUpdateManager.wasReleaseDismissed(context, cfg26))

        // Row 5: Installed 2.5 (19) -> UPDATE NOW URL validation & metadata check
        assertTrue(AppUpdateManager.isValidApkDownloadUrl(cfg26.apkUrl))
        val prodCert = setOf("aabbccddeeff00112233445566778899aabbccddeeff00112233445566778899")
        assertTrue(
            AppUpdateManager.evaluateApkMetadata(
                expectedPackage = "com.aistudio.srivinayakapg.jfkqwe",
                installedVersionCode = 19L,
                installedCerts = prodCert,
                archivePackage = "com.aistudio.srivinayakapg.jfkqwe",
                archiveVersionCode = 20L,
                archiveCerts = prodCert
            ).first
        )

        // Row 6: Installed 2.6 (20) -> Published 2.6 (20) -> UpToDate (no prompt)
        val r6 = AppUpdateManager.inspectGitHubReleaseJson(v26ReleaseJson, currentVersionCode = 20, currentVersionName = "2.6")
        assertTrue(r6 is UpdateCheckResult.UpToDate)

        // Row 7: Installed 2.6 (20) -> Published 2.7 (21) with APK -> UpdateAvailable
        val v27ReleaseJson = v26ReleaseJson
            .replace("v2.6", "v2.7")
            .replace("Build 20", "Build 21")
        val r7 = AppUpdateManager.inspectGitHubReleaseJson(v27ReleaseJson, currentVersionCode = 20, currentVersionName = "2.6")
        assertTrue(r7 is UpdateCheckResult.UpdateAvailable)
        val cfg27 = (r7 as UpdateCheckResult.UpdateAvailable).config
        assertEquals("2.7", cfg27.versionName)
        assertEquals(21, cfg27.latestVersionCode)
    }

    @Test
    fun supabaseManager_tracksMissingTablesForSession() {
        SupabaseManager.clearMissingTables()
        assertFalse(SupabaseManager.isTableKnownMissing("grocery_inventory"))
        SupabaseManager.markTableMissing("grocery_inventory")
        assertTrue(SupabaseManager.isTableKnownMissing("grocery_inventory"))
        SupabaseManager.clearMissingTables()
        assertFalse(SupabaseManager.isTableKnownMissing("grocery_inventory"))
    }

    @Test
    fun supabaseRealtimeClient_buildsWssUrlCorrectly() {
        val url = SupabaseRealtimeClient.buildRealtimeWebSocketUrl(
            supabaseUrl = "https://example.supabase.co/",
            apiKey = "test-pub-key"
        )
        assertEquals(
            "wss://example.supabase.co/realtime/v1/websocket?apikey=test-pub-key&vsn=1.0.0",
            url
        )
    }
}
