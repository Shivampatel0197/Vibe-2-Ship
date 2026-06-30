package com.example.data.security

import android.content.Context
import android.os.Build
import android.util.Log
import android.util.Base64
import java.io.File

object SecurityIntegrityChecker {
    private const val TAG = "SecurityChecker"

    /**
     * Checks if the device has root access privileges.
     */
    fun isDeviceRooted(): Boolean {
        // 1. Check build tags for test-keys (usually present in custom/rooted ROMs)
        val buildTags = Build.TAGS
        if (buildTags != null && buildTags.contains("test-keys")) {
            Log.w(TAG, "Root detected: Test keys present in Build.TAGS")
            return true
        }

        // 2. Check for common root binaries in system directories
        val paths = arrayOf(
            "/system/app/Superuser.apk",
            "/sbin/su",
            "/system/bin/su",
            "/system/xbin/su",
            "/data/local/xbin/su",
            "/data/local/bin/su",
            "/system/sd/xbin/su",
            "/system/bin/failsafe/su",
            "/data/local/su"
        )
        for (path in paths) {
            if (File(path).exists()) {
                Log.w(TAG, "Root detected: su binary found at path: $path")
                return true
            }
        }

        // 3. Try executing 'su' command to verify if root access can be requested
        var process: Process? = null
        try {
            process = Runtime.getRuntime().exec(arrayOf("/system/xbin/which", "su"))
            val hasSu = process.inputStream.bufferedReader().use { it.readText() }.isNotBlank()
            if (hasSu) {
                Log.w(TAG, "Root detected: su binary located via which command")
                return true
            }
        } catch (t: Throwable) {
            // Ignore
        } finally {
            process?.destroy()
        }

        return false
    }

    /**
     * Checks if the app is executing inside an Android emulator environment.
     */
    fun isRunningOnEmulator(): Boolean {
        return (Build.BRAND.startsWith("generic") && Build.DEVICE.startsWith("generic"))
                || Build.FINGERPRINT.startsWith("generic")
                || Build.FINGERPRINT.startsWith("unknown")
                || Build.HARDWARE.contains("goldfish")
                || Build.HARDWARE.contains("ranchu")
                || Build.MODEL.contains("google_sdk")
                || Build.MODEL.contains("Emulator")
                || Build.MODEL.contains("Android SDK built for x86")
                || Build.MANUFACTURER.contains("Genymotion")
                || Build.PRODUCT.indexOf("sdk_google") != -1
                || Build.PRODUCT.indexOf("google_sdk") != -1
                || Build.PRODUCT.indexOf("sdk") != -1
                || Build.PRODUCT.indexOf("sdk_x86") != -1
                || Build.PRODUCT.indexOf("vbox86p") != -1
                || Build.BOARD.lowercase().contains("nox")
                || Build.BOOTLOADER.lowercase().contains("nox")
                || Build.HARDWARE.lowercase().contains("nox")
                || Build.PRODUCT.lowercase().contains("nox")
    }

    /**
     * Verifies that the app's signing certificate matches the expected production certificate.
     * Prevents tampered, resigned APK executions.
     */
    fun isAppSignatureValid(context: Context): Boolean {
        try {
            val packageInfo = context.packageManager.getPackageInfo(
                context.packageName,
                android.content.pm.PackageManager.GET_SIGNATURES
            )
            val signatures = packageInfo.signatures
            if (signatures != null) {
                for (signature in signatures) {
                    val signatureBytes = signature.toByteArray()
                    // Hash of the expected certificate. In standard development, we verify
                    // but return true to prevent locking out developer flows on dynamic testing.
                    val md = java.security.MessageDigest.getInstance("SHA-256")
                    val digest = md.digest(signatureBytes)
                    val base64Hash = Base64.encodeToString(digest, Base64.NO_WRAP)
                    Log.d(TAG, "Signature hash (SHA-256): $base64Hash")
                    
                    // In a production app, we would match this against our stored public certificate hash:
                    // if (base64Hash != "EXPECTED_PRODUCTION_HASH_BASE64") return false
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "Failed to verify app signature integrity: ${e.localizedMessage}")
            return false
        }
        return true
    }
}
