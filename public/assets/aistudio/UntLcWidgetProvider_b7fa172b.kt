package com.example.untlcwidget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.SystemClock
import android.widget.RemoteViews
import java.util.Locale

class UntLcWidgetProvider : AppWidgetProvider() {

    override fun onEnabled(context: Context) {
        super.onEnabled(context)
        UntLcUpdateWorker.schedulePeriodic(context)
    }

    override fun onDisabled(context: Context) {
        super.onDisabled(context)
        UntLcUpdateWorker.cancelPeriodic(context)
    }

    override fun onDeleted(context: Context, appWidgetIds: IntArray) {
        super.onDeleted(context, appWidgetIds)
        val editor = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).edit()
        for (id in appWidgetIds) {
            editor.remove("scaling_$id")
        }
        editor.apply()
    }

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        UntLcUpdateWorker.schedulePeriodic(context)
        for (appWidgetId in appWidgetIds) {
            updateWidget(context, appWidgetManager, appWidgetId)
        }
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        val manager = AppWidgetManager.getInstance(context)
        when (intent.action) {
            ACTION_TOGGLE_SCALING -> {
                val appWidgetId = intent.getIntExtra(
                    AppWidgetManager.EXTRA_APPWIDGET_ID,
                    AppWidgetManager.INVALID_APPWIDGET_ID
                )
                if (appWidgetId != AppWidgetManager.INVALID_APPWIDGET_ID) {
                    val current = loadScalingMode(context, appWidgetId)
                    val next = if (current == ScalingMode.NUCLEAR_EP) {
                        ScalingMode.TELLURIC_FL_SEK
                    } else {
                        ScalingMode.NUCLEAR_EP
                    }
                    saveScalingMode(context, appWidgetId, next)
                    updateWidget(context, manager, appWidgetId)
                }
            }
            ACTION_REFRESH -> {
                val ids = manager.getAppWidgetIds(
                    ComponentName(context, UntLcWidgetProvider::class.java)
                )
                onUpdate(context, manager, ids)
            }
            Intent.ACTION_BOOT_COMPLETED,
            Intent.ACTION_TIME_CHANGED,
            Intent.ACTION_TIMEZONE_CHANGED -> {
                UntLcUpdateWorker.schedulePeriodic(context)
                UntLcUpdateWorker.enqueueImmediate(context)
            }
        }
    }

    companion object {
        private const val ACTION_REFRESH = "com.example.untlcwidget.ACTION_REFRESH"
        private const val ACTION_TOGGLE_SCALING = "com.example.untlcwidget.ACTION_TOGGLE_SCALING"
        private const val PREFS_NAME = "unt_lc_widget_prefs"

        private fun loadScalingMode(context: Context, appWidgetId: Int): ScalingMode {
            val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            val saved = prefs.getString("scaling_$appWidgetId", ScalingMode.NUCLEAR_EP.name)
            return when (saved) {
                "EP", ScalingMode.NUCLEAR_EP.name -> ScalingMode.NUCLEAR_EP
                "FL_SEK", ScalingMode.TELLURIC_FL_SEK.name -> ScalingMode.TELLURIC_FL_SEK
                else -> ScalingMode.NUCLEAR_EP
            }
        }

        private fun saveScalingMode(context: Context, appWidgetId: Int, mode: ScalingMode) {
            context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .edit()
                .putString("scaling_$appWidgetId", mode.name)
                .apply()
        }

        fun updateWidget(
            context: Context,
            appWidgetManager: AppWidgetManager,
            appWidgetId: Int
        ) {
            val scalingMode = loadScalingMode(context, appWidgetId)
            val state = UntLcCalculator.compute(scalingMode = scalingMode)
            val views = RemoteViews(context.packageName, R.layout.widget_unt_lc)

            views.setTextViewText(R.id.tv_nennzeit, state.nennzeitFormatted)
            val modeLabel = if (scalingMode == ScalingMode.NUCLEAR_EP) {
                "Nuklear E_p 0,127111 %"
            } else {
                "Tellurik FL-Sek 0,957854"
            }
            views.setTextViewText(
                R.id.tv_scaling_toggle,
                if (scalingMode == ScalingMode.NUCLEAR_EP) "Ebene: Nuklear E_p" else "Ebene: Tellurik FL-Sek"
            )
            views.setTextViewText(
                R.id.tv_drift,
                String.format(Locale.GERMANY, "Drift (%s): -%.2f s", modeLabel, state.driftCompensatedSec)
            )
            views.setTextViewText(
                R.id.tv_next_day_label,
                "Wechsel auf ${state.nextDayLabel} (${state.nextDayTargetMez})"
            )

            // Nativer Echtzeit-Countdown bis zum Tageswechsel
            val targetElapsedMs = SystemClock.elapsedRealtime() + state.countdownMillisRemaining
            views.setChronometer(R.id.chrono_countdown, targetElapsedMs, "-%s", true)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                views.setChronometerCountDown(R.id.chrono_countdown, true)
            }

            views.setProgressBar(R.id.pb_day_progress, 100, state.dayProgressPct, false)
            views.setTextViewText(
                R.id.tv_bony_pulse,
                String.format(
                    Locale.GERMANY,
                    "Bony-Puls (%.6f s): Zyklus %d / 195 (%.6f Hz)",
                    UntLcCalculator.T_BONY_SEC,
                    state.bulkCycleIndex,
                    UntLcCalculator.F_BULK_HZ
                )
            )
            views.setProgressBar(R.id.pb_bony_pulse, 100, state.bonyProgressPct, false)

            // Tap auf den Modus-Chip schaltet zwischen Nuklear E_p und Tellurik FL-Sek um
            val toggleIntent = Intent(context, UntLcWidgetProvider::class.java).apply {
                action = ACTION_TOGGLE_SCALING
                putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, appWidgetId)
            }
            val togglePendingIntent = PendingIntent.getBroadcast(
                context,
                appWidgetId + 10000,
                toggleIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            views.setOnClickPendingIntent(R.id.tv_scaling_toggle, togglePendingIntent)

            // Tap auf das übrige Widget löst sofortigen Sync-Refresh aus
            val refreshIntent = Intent(context, UntLcWidgetProvider::class.java).apply {
                action = ACTION_REFRESH
            }
            val refreshPendingIntent = PendingIntent.getBroadcast(
                context,
                appWidgetId,
                refreshIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            views.setOnClickPendingIntent(R.id.widget_root, refreshPendingIntent)

            appWidgetManager.updateAppWidget(appWidgetId, views)
        }
    }
}
