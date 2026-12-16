package com.example.ui.dev

import android.content.Context
import android.os.Build
import com.example.BuildConfig

/**
 * Strictly restricts developer QA utilities so they NEVER appear in Play Store
 * (release) builds or on physical end-user devices — only in debug builds running
 * on an Android emulator.
 */
object DevEnvironment {

    private const val PLAY_STORE_PACKAGE = "com.android.vending"

    fun isEmulatorDevToolsEnabled(context: Context): Boolean {
        return evaluateAccess(
            isDebugBuild = BuildConfig.DEBUG,
            isPlayStoreInstall = isInstalledFromPlayStore(context),
            isEmulator = isRunningOnEmulator()
        )
    }

    internal fun evaluateAccess(
        isDebugBuild: Boolean,
        isPlayStoreInstall: Boolean,
        isEmulator: Boolean
    ): Boolean = isDebugBuild && !isPlayStoreInstall && isEmulator

    fun isInstalledFromPlayStore(context: Context): Boolean {
        return try {
            val pm = context.packageManager
            val installer = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                pm.getInstallSourceInfo(context.packageName).installingPackageName
            } else {
                @Suppress("DEPRECATION")
                pm.getInstallerPackageName(context.packageName)
            }
            installer == PLAY_STORE_PACKAGE
        } catch (_: Exception) {
            false
        }
    }

    fun isRunningOnEmulator(): Boolean {
        return isEmulatorProperties(
            fingerprint = Build.FINGERPRINT.orEmpty(),
            model = Build.MODEL.orEmpty(),
            manufacturer = Build.MANUFACTURER.orEmpty(),
            brand = Build.BRAND.orEmpty(),
            device = Build.DEVICE.orEmpty(),
            product = Build.PRODUCT.orEmpty(),
            hardware = Build.HARDWARE.orEmpty(),
            board = Build.BOARD.orEmpty()
        )
    }

    internal fun isEmulatorProperties(
        fingerprint: String,
        model: String,
        manufacturer: String,
        brand: String,
        device: String,
        product: String,
        hardware: String,
        board: String
    ): Boolean {
        val fp = fingerprint.lowercase()
        val mod = model.lowercase()
        val mfg = manufacturer.lowercase()
        val br = brand.lowercase()
        val dev = device.lowercase()
        val prod = product.lowercase()
        val hw = hardware.lowercase()
        val brd = board.lowercase()

        return fp.startsWith("generic") ||
            fp.startsWith("unknown") ||
            fp.contains("emulator") ||
            fp.contains("vsoc") ||
            fp == "robolectric" ||
            mod.contains("google_sdk") ||
            mod.contains("emulator") ||
            mod.contains("android sdk built for") ||
            mod.contains("cuttlefish") ||
            mod.contains("sdk_gphone") ||
            mfg.contains("genymotion") ||
            (br.startsWith("generic") && dev.startsWith("generic")) ||
            dev.contains("emu") ||
            dev.contains("vsoc") ||
            dev.startsWith("generic") ||
            prod.contains("sdk") ||
            prod.contains("emulator") ||
            prod.contains("simulator") ||
            prod.contains("vbox") ||
            prod.contains("vsoc") ||
            prod.startsWith("cf_") ||
            hw.contains("goldfish") ||
            hw.contains("ranchu") ||
            hw.contains("cutf") ||
            hw.contains("vbox") ||
            brd.contains("goldfish") ||
            brd.contains("ranchu") ||
            brd.contains("cutf")
    }
}
