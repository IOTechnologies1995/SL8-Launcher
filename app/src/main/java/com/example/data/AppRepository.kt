package com.example.data

import android.app.WallpaperManager
import android.content.BroadcastReceiver
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.LauncherApps
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.drawable.AdaptiveIconDrawable
import android.graphics.drawable.Drawable
import android.net.Uri
import android.os.Build
import android.os.Process
import android.os.UserHandle
import android.provider.Settings
import android.util.DisplayMetrics
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import com.example.model.GlyphCategory
import com.example.model.InstalledApp
import com.example.wallpaper.Sl8LockscreenWallpaperService
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.withContext
import kotlin.math.abs
import kotlin.math.max

class AppRepository(private val context: Context) {

    private val packageManager: PackageManager = context.packageManager
    private val launcherApps: LauncherApps? =
        context.getSystemService(Context.LAUNCHER_APPS_SERVICE) as? LauncherApps
    private val selfPackageName: String = context.packageName

    fun observeInstalledApps(): Flow<List<InstalledApp>> = callbackFlow {
        trySend(loadInstalledApps())

        val launcherCallback = object : LauncherApps.Callback() {
            override fun onPackageRemoved(packageName: String?, user: UserHandle?) {
                trySend(loadInstalledApps())
            }

            override fun onPackageAdded(packageName: String?, user: UserHandle?) {
                trySend(loadInstalledApps())
            }

            override fun onPackageChanged(packageName: String?, user: UserHandle?) {
                trySend(loadInstalledApps())
            }

            override fun onPackagesAvailable(
                packageNames: Array<out String>?,
                user: UserHandle?,
                replacing: Boolean
            ) {
                trySend(loadInstalledApps())
            }

            override fun onPackagesUnavailable(
                packageNames: Array<out String>?,
                user: UserHandle?,
                replacing: Boolean
            ) {
                trySend(loadInstalledApps())
            }
        }

        val registeredLauncherCallback = runCatching {
            launcherApps?.registerCallback(launcherCallback)
            launcherApps != null
        }.getOrDefault(false)

        val receiver = object : BroadcastReceiver() {
            override fun onReceive(ctx: Context?, intent: Intent?) {
                trySend(loadInstalledApps())
            }
        }

        val filter = IntentFilter().apply {
            addAction(Intent.ACTION_PACKAGE_ADDED)
            addAction(Intent.ACTION_PACKAGE_REMOVED)
            addAction(Intent.ACTION_PACKAGE_CHANGED)
            addAction(Intent.ACTION_PACKAGE_REPLACED)
            addDataScheme("package")
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            context.registerReceiver(receiver, filter, Context.RECEIVER_NOT_EXPORTED)
        } else {
            @Suppress("DEPRECATION")
            context.registerReceiver(receiver, filter)
        }

        awaitClose {
            if (registeredLauncherCallback) {
                runCatching { launcherApps?.unregisterCallback(launcherCallback) }
            }
            runCatching { context.unregisterReceiver(receiver) }
        }
    }.flowOn(Dispatchers.IO)

    suspend fun getInstalledApps(): List<InstalledApp> = withContext(Dispatchers.IO) {
        loadInstalledApps()
    }

    private fun loadInstalledApps(): List<InstalledApp> {
        val launcherEntries = runCatching {
            launcherApps?.getActivityList(null, Process.myUserHandle()).orEmpty()
        }.getOrDefault(emptyList())

        if (launcherEntries.isNotEmpty()) {
            return launcherEntries
                .asSequence()
                .filter { it.componentName.packageName != selfPackageName }
                .distinctBy { "${it.componentName.packageName}/${it.componentName.className}" }
                .map { info ->
                    val pkg = info.componentName.packageName
                    val act = info.componentName.className
                    val label = info.label?.toString()?.trim().orEmpty()
                        .ifEmpty { pkg.substringAfterLast('.') }
                    val drawable = runCatching {
                        info.getBadgedIcon(DisplayMetrics.DENSITY_XHIGH)
                    }.getOrNull() ?: runCatching {
                        info.getIcon(DisplayMetrics.DENSITY_XHIGH)
                    }.getOrNull()

                    buildInstalledApp(pkg, act, label, drawable)
                }
                .sortedBy { it.label.lowercase() }
                .toList()
        }

        val launcherIntent = Intent(Intent.ACTION_MAIN).apply {
            addCategory(Intent.CATEGORY_LAUNCHER)
        }

        val resolveInfos = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            packageManager.queryIntentActivities(
                launcherIntent,
                PackageManager.ResolveInfoFlags.of(0L)
            )
        } else {
            @Suppress("DEPRECATION")
            packageManager.queryIntentActivities(launcherIntent, 0)
        }

        return resolveInfos
            .asSequence()
            .filter { it.activityInfo != null && it.activityInfo.packageName != selfPackageName }
            .distinctBy { "${it.activityInfo.packageName}/${it.activityInfo.name}" }
            .map { info ->
                val pkg = info.activityInfo.packageName
                val act = info.activityInfo.name
                val label = info.loadLabel(packageManager)?.toString()?.trim().orEmpty()
                    .ifEmpty { pkg.substringAfterLast('.') }
                val drawable = runCatching { info.loadIcon(packageManager) }.getOrNull()
                buildInstalledApp(pkg, act, label, drawable)
            }
            .sortedBy { it.label.lowercase() }
            .toList()
    }

    private fun buildInstalledApp(
        pkg: String,
        act: String,
        label: String,
        drawable: Drawable?
    ): InstalledApp {
        val category = inferGlyphCategory(pkg, label)
        val originalBitmap = drawable?.let { runCatching { renderDrawableToBitmap(it) }.getOrNull() }
        val monochromeBitmap = drawable?.let { runCatching { extractMonochromeSilhouette(it, originalBitmap) }.getOrNull() }
        return InstalledApp(
            packageName = pkg,
            activityName = act,
            label = label,
            glyphCategory = category,
            monochromeBitmap = monochromeBitmap,
            originalBitmap = originalBitmap?.asImageBitmap()
        )
    }

    fun launchApp(app: InstalledApp): Boolean {
        val component = ComponentName(app.packageName, app.activityName)

        // Primary: official LauncherApps API for exact component launch
        val launchedViaService = runCatching {
            val service = launcherApps ?: return@runCatching false
            service.startMainActivity(component, Process.myUserHandle(), null, null)
            true
        }.getOrDefault(false)
        if (launchedViaService) return true

        // Secondary: explicit MAIN/LAUNCHER intent with exact ComponentName
        val launchedViaComponent = runCatching {
            val intent = Intent.makeMainActivity(component).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED)
            }
            context.startActivity(intent)
            true
        }.getOrDefault(false)
        if (launchedViaComponent) return true

        // Fallback: package default launch intent
        return runCatching {
            val fallback = packageManager.getLaunchIntentForPackage(app.packageName)?.apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            if (fallback != null) {
                context.startActivity(fallback)
                true
            } else {
                false
            }
        }.getOrDefault(false)
    }

    fun openAppInfo(packageName: String) {
        runCatching {
            val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                data = Uri.fromParts("package", packageName, null)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        }
    }

    fun openDefaultLauncherSettings() {
        runCatching {
            val intent = Intent(Settings.ACTION_HOME_SETTINGS).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        }.onFailure {
            runCatching {
                val fallback = Intent(Settings.ACTION_SETTINGS).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                context.startActivity(fallback)
            }
        }
    }

    fun isDefaultLauncher(): Boolean {
        val homeIntent = Intent(Intent.ACTION_MAIN).apply {
            addCategory(Intent.CATEGORY_HOME)
        }
        val resolved = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            packageManager.resolveActivity(
                homeIntent,
                PackageManager.ResolveInfoFlags.of(PackageManager.MATCH_DEFAULT_ONLY.toLong())
            )
        } else {
            @Suppress("DEPRECATION")
            packageManager.resolveActivity(homeIntent, PackageManager.MATCH_DEFAULT_ONLY)
        }
        return resolved?.activityInfo?.packageName == selfPackageName
    }

    fun isSl8KeyboardEnabled(): Boolean {
        val imm = context.getSystemService(Context.INPUT_METHOD_SERVICE) as? android.view.inputmethod.InputMethodManager
            ?: return false
        return runCatching {
            imm.enabledInputMethodList.any { it.packageName == selfPackageName }
        }.getOrDefault(false)
    }

    fun isSl8KeyboardDefault(): Boolean {
        val currentDefault = runCatching {
            Settings.Secure.getString(context.contentResolver, Settings.Secure.DEFAULT_INPUT_METHOD)
        }.getOrNull().orEmpty()
        return currentDefault.startsWith("$selfPackageName/")
    }

    fun openInputMethodSettings() {
        runCatching {
            val intent = Intent(Settings.ACTION_INPUT_METHOD_SETTINGS).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        }
    }

    fun showInputMethodPicker() {
        runCatching {
            val imm = context.getSystemService(Context.INPUT_METHOD_SERVICE) as? android.view.inputmethod.InputMethodManager
            imm?.showInputMethodPicker()
        }
    }

    fun isSl8WallpaperActive(): Boolean {
        return runCatching {
            val wm = WallpaperManager.getInstance(context)
            wm.wallpaperInfo?.packageName == selfPackageName
        }.getOrDefault(false)
    }

    fun openLiveWallpaperSetter() {
        val component = ComponentName(context, Sl8LockscreenWallpaperService::class.java)
        runCatching {
            val intent = Intent(WallpaperManager.ACTION_CHANGE_LIVE_WALLPAPER).apply {
                putExtra(WallpaperManager.EXTRA_LIVE_WALLPAPER_COMPONENT, component)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        }.onFailure {
            runCatching {
                val chooser = Intent(WallpaperManager.ACTION_LIVE_WALLPAPER_CHOOSER).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                context.startActivity(chooser)
            }.onFailure {
                runCatching {
                    val displaySettings = Intent(Settings.ACTION_DISPLAY_SETTINGS).apply {
                        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    }
                    context.startActivity(displaySettings)
                }
            }
        }
    }

    fun openSystemSecuritySettings() {
        runCatching {
            val intent = Intent(Settings.ACTION_SECURITY_SETTINGS).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        }.onFailure {
            runCatching {
                val fallback = Intent(Settings.ACTION_SETTINGS).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                context.startActivity(fallback)
            }
        }
    }

    private fun inferGlyphCategory(packageName: String, label: String): GlyphCategory {
        val pkgLower = packageName.lowercase()
        val labelLower = label.lowercase()
        val tokens = (pkgLower.split('.', '_', '-') + labelLower.split(' ', '_', '-'))
            .filter { it.isNotBlank() }
            .toSet()

        return when {
            tokens.hasAny("dialer", "phone", "call", "telecom") &&
                !tokens.hasAny("wallpaper", "headphone", "ringtone") -> GlyphCategory.PHONE

            tokens.hasAny("messaging", "mms", "sms", "messages", "whatsapp", "telegram", "signal") ->
                GlyphCategory.MESSAGES

            tokens.hasAny("chrome", "browser", "firefox", "opera", "brave", "duckduckgo") ->
                GlyphCategory.BROWSER

            tokens.hasAny("camera", "camera2", "opencamera") ->
                GlyphCategory.CAMERA

            pkgLower == "com.android.settings" || labelLower == "settings" ||
                tokens.hasAny("settings") && !tokens.hasAny("google") ->
                GlyphCategory.SETTINGS

            tokens.hasAny("deskclock", "clock", "alarm") ->
                GlyphCategory.CLOCK

            tokens.hasAny("calendar", "agenda") ->
                GlyphCategory.CALENDAR

            tokens.hasAny("calculator", "calculator2", "calc") ->
                GlyphCategory.CALCULATOR

            tokens.hasAny("contacts", "people") ->
                GlyphCategory.CONTACTS

            tokens.hasAny("gallery", "gallery3d", "photos") ->
                GlyphCategory.GALLERY

            tokens.hasAny("spotify", "music", "ytmusic", "youtube", "vlc", "podcast") ->
                GlyphCategory.MEDIA

            tokens.hasAny("maps", "waze", "earth") ->
                GlyphCategory.MAPS

            tokens.hasAny("gmail", "email", "mail", "outlook") ->
                GlyphCategory.MAIL

            tokens.hasAny("documentsui", "files", "drive") ->
                GlyphCategory.FILES

            pkgLower == "com.android.vending" || labelLower.contains("play store") ->
                GlyphCategory.STORE

            tokens.hasAny("keep", "notes", "notion", "obsidian") ->
                GlyphCategory.NOTES

            tokens.hasAny("terminal", "termux", "shell") ->
                GlyphCategory.TERMINAL

            tokens.hasAny("weather", "forecast") ->
                GlyphCategory.WEATHER

            else -> GlyphCategory.CUSTOM_EXTRACTED
        }
    }

    private fun renderDrawableToBitmap(drawable: Drawable, size: Int = 96): Bitmap {
        val bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        drawable.setBounds(0, 0, size, size)
        drawable.draw(canvas)
        return bitmap
    }

    private fun extractMonochromeSilhouette(
        drawable: Drawable,
        renderedFullBitmap: Bitmap?
    ): ImageBitmap? {
        val size = 96

        // 1. Try Android 13+ native monochrome layer first, verifying it isn't empty or solid
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            drawable is AdaptiveIconDrawable &&
            drawable.monochrome != null
        ) {
            val monoBmp = renderDrawableToBitmap(drawable.monochrome!!, size)
            val mask = convertBitmapToAlphaMask(monoBmp, size)
            if (mask != null) return mask.asImageBitmap()
        }

        // 2. Try AdaptiveIconDrawable foreground layer if it renders cleanly with non-empty detail
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O &&
            drawable is AdaptiveIconDrawable &&
            drawable.foreground != null
        ) {
            val fgBmp = renderDrawableToBitmap(drawable.foreground, size)
            val mask = convertBitmapToAlphaMask(fgBmp, size)
            if (mask != null) return mask.asImageBitmap()
        }

        // 3. Extract crisp foreground symbol + subtle badge silhouette from the full rendered icon
        val baseBmp = renderedFullBitmap ?: renderDrawableToBitmap(drawable, size)
        val extracted = convertBitmapToAlphaMask(baseBmp, size)
        if (extracted != null) return extracted.asImageBitmap()

        // 4. Ultimate fallback: luminance-to-alpha preservation of the rendered icon so no icon is ever missing
        return convertToLuminanceFallbackMask(baseBmp, size).asImageBitmap()
    }

    private fun convertBitmapToAlphaMask(source: Bitmap, size: Int): Bitmap? {
        val pixels = IntArray(size * size)
        source.getPixels(pixels, 0, size, 0, 0, size, size)

        var opaqueCount = 0
        for (px in pixels) {
            if (((px ushr 24) and 0xFF) >= 32) opaqueCount++
        }

        val total = size * size
        val coverage = opaqueCount.toFloat() / total.toFloat()
        if (coverage < 0.015f) {
            // Layer rendered empty/blank -> caller should try full drawable
            return null
        }

        // Sample dominant icon badge color around inner perimeter (20% inset) to detect solid badges
        val sampleCoords = listOf(
            size / 5 to size / 5,
            size - size / 5 to size / 5,
            size / 5 to size - size / 5,
            size - size / 5 to size - size / 5,
            size / 2 to size / 6
        )
        val opaqueSamples = sampleCoords.mapNotNull { (x, y) ->
            val px = pixels[y * size + x]
            if (((px ushr 24) and 0xFF) >= 180) px else null
        }

        val outPixels = IntArray(total)

        // Case A: Transparent-background crisp silhouette (coverage <= 62% and corners mostly transparent)
        val cornersTransparent = listOf(
            pixels[2 * size + 2],
            pixels[2 * size + (size - 3)],
            pixels[(size - 3) * size + 2],
            pixels[(size - 3) * size + (size - 3)]
        ).count { ((it ushr 24) and 0xFF) < 32 } >= 3

        if (cornersTransparent && opaqueSamples.size <= 2 && coverage <= 0.62f) {
            var brightMaskCount = 0
            for (i in pixels.indices) {
                val a = (pixels[i] ushr 24) and 0xFF
                if (a >= 32) {
                    outPixels[i] = (a shl 24) or 0x00FFFFFF
                    if (a >= 140) brightMaskCount++
                }
            }
            if (brightMaskCount.toFloat() / total >= 0.015f) {
                return Bitmap.createBitmap(outPixels, size, size, Bitmap.Config.ARGB_8888)
            }
        }

        // Case B: Solid/rounded badge containing an inner icon symbol -> preserve high-contrast symbol
        // at full brightness + soft badge silhouette at 20% opacity so icon shape stays crisp in 1 color!
        val refPx = opaqueSamples.firstOrNull() ?: pixels[(size / 2) * size + (size / 6)]
        val refA = (refPx ushr 24) and 0xFF
        val refR = (refPx ushr 16) and 0xFF
        val refG = (refPx ushr 8) and 0xFF
        val refB = refPx and 0xFF
        val refLum = (0.299f * refR + 0.587f * refG + 0.114f * refB)

        if (refA >= 128) {
            var symbolPixels = 0
            for (i in pixels.indices) {
                val px = pixels[i]
                val a = (px ushr 24) and 0xFF
                if (a < 24) {
                    outPixels[i] = 0
                    continue
                }
                val r = (px ushr 16) and 0xFF
                val g = (px ushr 8) and 0xFF
                val b = px and 0xFF
                val lum = 0.299f * r + 0.587f * g + 0.114f * b
                val colorDiff = max(abs(r - refR), max(abs(g - refG), abs(b - refB)))
                val lumDiff = abs(lum - refLum)
                val contrast = max(colorDiff.toFloat(), lumDiff * 1.15f)

                val outAlpha = when {
                    contrast >= 36f -> {
                        symbolPixels++
                        a
                    }
                    contrast >= 20f -> {
                        val blend = 60 + ((contrast - 20f) / 16f * 195f).toInt()
                        if (blend >= 140) symbolPixels++
                        blend.coerceIn(0, a)
                    }
                    else -> {
                        // Subtle container silhouette (never blank, never solid featureless block)
                        (a * 0.20f).toInt().coerceIn(0, 56)
                    }
                }
                outPixels[i] = (outAlpha shl 24) or 0x00FFFFFF
            }

            if (symbolPixels.toFloat() / total >= 0.015f) {
                return Bitmap.createBitmap(outPixels, size, size, Bitmap.Config.ARGB_8888)
            }
        }

        return null
    }

    private fun convertToLuminanceFallbackMask(source: Bitmap, size: Int): Bitmap {
        val pixels = IntArray(size * size)
        source.getPixels(pixels, 0, size, 0, 0, size, size)
        for (i in pixels.indices) {
            val px = pixels[i]
            val a = (px ushr 24) and 0xFF
            if (a < 24) {
                pixels[i] = 0
                continue
            }
            val r = (px ushr 16) and 0xFF
            val g = (px ushr 8) and 0xFF
            val b = px and 0xFF
            val lum = (0.299f * r + 0.587f * g + 0.114f * b).toInt().coerceIn(64, 255)
            val outA = ((a * lum) / 255).coerceIn(48, a)
            pixels[i] = (outA shl 24) or 0x00FFFFFF
        }
        return Bitmap.createBitmap(pixels, size, size, Bitmap.Config.ARGB_8888)
    }

    private fun Set<String>.hasAny(vararg candidates: String): Boolean {
        return candidates.any { this.contains(it) }
    }
}
