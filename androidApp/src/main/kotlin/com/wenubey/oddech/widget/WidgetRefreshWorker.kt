package com.wenubey.oddech.widget

import android.content.Context
import androidx.glance.appwidget.updateAll
import androidx.work.Constraints
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.NetworkType
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.wenubey.oddech.core.data.StationRepository
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject
import java.util.concurrent.TimeUnit

/** Hourly: refresh the favourites' index (GIOŚ updates hourly), then redraw the widgets. */
class WidgetRefreshWorker(context: Context, params: WorkerParameters) : CoroutineWorker(context, params), KoinComponent {

    private val stations: StationRepository by inject()

    override suspend fun doWork(): Result {
        val refreshed = stations.refreshFavoriteIndexes()
        OddechWidget().updateAll(applicationContext)
        return if (refreshed.isSuccess) Result.success() else Result.retry()
    }

    companion object {
        private const val NAME = "widget-refresh"

        fun schedule(context: Context) {
            val request = PeriodicWorkRequestBuilder<WidgetRefreshWorker>(1, TimeUnit.HOURS)
                .setConstraints(Constraints.Builder().setRequiredNetworkType(NetworkType.CONNECTED).build())
                .build()
            WorkManager.getInstance(context).enqueueUniquePeriodicWork(NAME, ExistingPeriodicWorkPolicy.KEEP, request)
        }
    }
}
