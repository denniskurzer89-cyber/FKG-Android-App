package com.example.untlcwidget

import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Context
import androidx.work.BackoffPolicy
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.Worker
import androidx.work.WorkerParameters
import java.util.concurrent.TimeUnit

/**
 * Doze-Mode-resistenter Hintergrund-Worker für das UNT-LC-Widget (FKG V20).
 *
 * Da Android das Manifest-Polling (`updatePeriodMillis`) auf >= 30 Minuten begrenzt
 * und Hintergrund-Threads im Doze-Mode pausiert, synchronisiert dieser Worker alle
 * 15 Minuten (das zulässige WorkManager-Minimum) sowie nach System-Neustart / Doze-Wakeup.
 *
 * Weil `UntLcCalculator.compute()` rein geschlossen über `System.currentTimeMillis()`
 * rechnet, entsteht beim Aufwachen aus dem Deep Sleep keinerlei kumulativer Schleifenfehler.
 */
class UntLcUpdateWorker(
    appContext: Context,
    workerParams: WorkerParameters
) : Worker(appContext, workerParams) {

    override fun doWork(): Result {
        val manager = AppWidgetManager.getInstance(applicationContext)
        val component = ComponentName(applicationContext, UntLcWidgetProvider::class.java)
        val widgetIds = manager.getAppWidgetIds(component)

        if (widgetIds.isEmpty()) {
            cancelAll(applicationContext)
            return Result.success()
        }

        for (appWidgetId in widgetIds) {
            UntLcWidgetProvider.updateWidget(applicationContext, manager, appWidgetId)
        }
        return Result.success()
    }

    companion object {
        private const val UNIQUE_PERIODIC_WORK = "unt_lc_periodic_widget_sync"
        private const val UNIQUE_IMMEDIATE_WORK = "unt_lc_immediate_widget_sync"

        /**
         * Plant das periodische 15-Minuten-Update (idempotent via KEEP).
         */
        fun schedulePeriodic(context: Context) {
            val request = PeriodicWorkRequestBuilder<UntLcUpdateWorker>(
                15, TimeUnit.MINUTES
            )
                .setBackoffCriteria(
                    BackoffPolicy.EXPONENTIAL,
                    30, TimeUnit.SECONDS
                )
                .build()

            WorkManager.getInstance(context).enqueueUniquePeriodicWork(
                UNIQUE_PERIODIC_WORK,
                ExistingPeriodicWorkPolicy.KEEP,
                request
            )
        }

        /**
         * Stößt ein einmaliges Sofort-Update über WorkManager an (z. B. nach Reboot oder Zeitsprung).
         */
        fun enqueueImmediate(context: Context) {
            val request = OneTimeWorkRequestBuilder<UntLcUpdateWorker>().build()
            WorkManager.getInstance(context).enqueueUniqueWork(
                UNIQUE_IMMEDIATE_WORK,
                androidx.work.ExistingWorkPolicy.REPLACE,
                request
            )
        }

        /**
         * Stoppt den periodischen Worker, sobald kein UNT-LC-Widget mehr aktiv ist.
         */
        fun cancelAll(context: Context) {
            WorkManager.getInstance(context).cancelUniqueWork(UNIQUE_PERIODIC_WORK)
        }
    }
}
