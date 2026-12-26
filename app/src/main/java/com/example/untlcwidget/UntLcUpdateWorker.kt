package com.example.untlcwidget

import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Context
import androidx.work.BackoffPolicy
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.Worker
import androidx.work.WorkerParameters
import java.util.concurrent.TimeUnit

/**
 * Doze-Mode-resistenter Hintergrund-Worker für das UNT-LC-Widget (FKG V20).
 * Da UntLcCalculator.compute() rein geschlossen über die UTC-Referenzzeit rechnet,
 * entsteht beim Aufwachen aus dem Ruhemodus keinerlei kumulativer Schleifenfehler.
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

        fun enqueueImmediate(context: Context) {
            val request = OneTimeWorkRequestBuilder<UntLcUpdateWorker>().build()
            WorkManager.getInstance(context).enqueueUniqueWork(
                UNIQUE_IMMEDIATE_WORK,
                ExistingWorkPolicy.REPLACE,
                request
            )
        }

        fun cancelAll(context: Context) {
            WorkManager.getInstance(context).cancelUniqueWork(UNIQUE_PERIODIC_WORK)
        }
    }
}
