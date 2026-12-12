package com.example.cloner

import android.content.Context
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import top.niunaijun.blackbox.BlackBoxCore
import top.niunaijun.blackbox.app.configuration.ClientConfiguration
import java.io.File

/**
 * ALL engine calls live here. BlackBox's API shifts between versions; if the build
 * complains, this is the only file to adjust (check BlackBox/app/.../AppsRepository.kt for current usage).
 */
object CloneEngine {
    const val GOOGLE_PLAY_SERVICES = "com.google.android.gms"
    const val GOOGLE_SERVICES_FRAMEWORK = "com.google.android.gsf"
    const val PLAY_STORE = "com.android.vending"

    fun attach(base: Context) {
        BlackBoxCore.get().doAttachBaseContext(base, object : ClientConfiguration() {
            override fun getHostPackageName(): String = base.packageName
            override fun requestInstallPackage(file: File?, userId: Int): Boolean = false
        })
    }

    fun create() = BlackBoxCore.get().doCreate()

    /** Apps installed on the real device that can be cloned. */
    fun hostApps(ctx: Context): List<ApplicationInfo> =
        ctx.packageManager.getInstalledApplications(0)
            .filter { ctx.packageManager.getLaunchIntentForPackage(it.packageName) != null }
            .filter { it.packageName != ctx.packageName }
            .sortedBy { ctx.packageManager.getApplicationLabel(it).toString().lowercase() }

    fun isCloned(pkg: String, userId: Int): Boolean =
        BlackBoxCore.get().isInstalled(pkg, userId)

    fun clone(pkg: String, userId: Int): Boolean =
        BlackBoxCore.get().installPackageAsUser(pkg, userId).success

    fun launch(pkg: String, userId: Int): Boolean =
        BlackBoxCore.get().launchApk(pkg, userId)

    fun remove(pkg: String, userId: Int) =
        BlackBoxCore.get().uninstallPackageAsUser(pkg, userId)

    /**
     * Google services: clones talk to the device's real GMS. To sign in to Gmail inside a clone,
     * Google Play services + Play Store must exist in the same virtual space, so we clone them first.
     */
    fun enableGoogleServices(ctx: Context, userId: Int): List<String> {
        val missing = mutableListOf<String>()
        for (pkg in listOf(GOOGLE_SERVICES_FRAMEWORK, GOOGLE_PLAY_SERVICES, PLAY_STORE)) {
            val onDevice = try { ctx.packageManager.getPackageInfo(pkg, 0); true }
                           catch (e: PackageManager.NameNotFoundException) { false }
            if (!onDevice) { missing += pkg; continue }
            if (!isCloned(pkg, userId)) clone(pkg, userId)
        }
        return missing
    }
}
