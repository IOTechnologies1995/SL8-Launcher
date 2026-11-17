package com.example.data

import android.appwidget.AppWidgetHost
import android.appwidget.AppWidgetHostView
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProviderInfo
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import com.example.model.Sl8WidgetEntry

data class AvailableWidgetProvider(
    val componentName: ComponentName,
    val providerInfo: AppWidgetProviderInfo,
    val label: String,
    val appLabel: String,
    val minWidthDp: Int,
    val minHeightDp: Int
)

/**
 * Play-Policy compliant AppWidgetHost wrapper for SL8 home screen widgets.
 * Uses standard user-consent ACTION_APPWIDGET_BIND and ACTION_APPWIDGET_CONFIGURE flows
 * without requesting any privileged permissions.
 */
class Sl8WidgetHelper(context: Context) {

    private val appContext = context.applicationContext
    private val appWidgetManager: AppWidgetManager? = runCatching {
        AppWidgetManager.getInstance(appContext)
    }.getOrNull()
    val appWidgetHost: AppWidgetHost? = runCatching {
        AppWidgetHost(appContext, SL8_HOST_ID)
    }.getOrNull()

    fun safeStartListening() {
        runCatching { appWidgetHost?.startListening() }
    }

    fun safeStopListening() {
        runCatching { appWidgetHost?.stopListening() }
    }

    fun allocateAppWidgetId(): Int {
        return runCatching { appWidgetHost?.allocateAppWidgetId() ?: AppWidgetManager.INVALID_APPWIDGET_ID }
            .getOrDefault(AppWidgetManager.INVALID_APPWIDGET_ID)
    }

    fun deleteAppWidgetId(appWidgetId: Int) {
        if (appWidgetId != AppWidgetManager.INVALID_APPWIDGET_ID) {
            runCatching { appWidgetHost?.deleteAppWidgetId(appWidgetId) }
        }
    }

    fun tryBindWidgetIfAllowed(appWidgetId: Int, provider: ComponentName): Boolean {
        val mgr = appWidgetManager ?: return false
        return runCatching {
            mgr.bindAppWidgetIdIfAllowed(appWidgetId, provider)
        }.getOrDefault(false)
    }

    fun buildBindConsentIntent(appWidgetId: Int, provider: ComponentName): Intent {
        return Intent(AppWidgetManager.ACTION_APPWIDGET_BIND).apply {
            putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, appWidgetId)
            putExtra(AppWidgetManager.EXTRA_APPWIDGET_PROVIDER, provider)
        }
    }

    fun getProviderInfo(appWidgetId: Int): AppWidgetProviderInfo? {
        return runCatching { appWidgetManager?.getAppWidgetInfo(appWidgetId) }.getOrNull()
    }

    fun createHostView(entry: Sl8WidgetEntry): AppWidgetHostView? {
        val host = appWidgetHost ?: return null
        val info = getProviderInfo(entry.appWidgetId) ?: return null
        return runCatching {
            val view = host.createView(appContext, entry.appWidgetId, info)
            view.setAppWidget(entry.appWidgetId, info)
            val widthDp = 320
            val heightDp = entry.heightDp
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                view.updateAppWidgetSize(
                    Bundle(),
                    listOf(android.util.SizeF(widthDp.toFloat(), heightDp.toFloat()))
                )
            } else {
                @Suppress("DEPRECATION")
                view.updateAppWidgetSize(Bundle(), widthDp, heightDp, widthDp, heightDp)
            }
            view
        }.getOrNull()
    }

    fun loadInstalledProviders(): List<AvailableWidgetProvider> {
        val mgr = appWidgetManager ?: return emptyList()
        val pm = appContext.packageManager
        val providers = runCatching { mgr.installedProviders }.getOrDefault(emptyList())
        return providers.mapNotNull { info ->
            val comp = info.provider ?: return@mapNotNull null
            val label = runCatching { info.loadLabel(pm).toString() }.getOrDefault(comp.shortClassName)
            val appLabel = runCatching {
                val appInfo = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    pm.getApplicationInfo(comp.packageName, PackageManager.ApplicationInfoFlags.of(0))
                } else {
                    @Suppress("DEPRECATION")
                    pm.getApplicationInfo(comp.packageName, 0)
                }
                pm.getApplicationLabel(appInfo).toString()
            }.getOrDefault(comp.packageName)

            AvailableWidgetProvider(
                componentName = comp,
                providerInfo = info,
                label = label.ifBlank { comp.shortClassName },
                appLabel = appLabel,
                minWidthDp = info.minWidth.coerceAtLeast(110),
                minHeightDp = info.minHeight.coerceAtLeast(110)
            )
        }.sortedWith(compareBy({ it.appLabel.lowercase() }, { it.label.lowercase() }))
    }

    companion object {
        const val SL8_HOST_ID = 0x534C3801
        const val REQUEST_CONFIGURE_APPWIDGET = 8842
    }
}
