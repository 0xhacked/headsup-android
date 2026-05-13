package com.headsup.workers

import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.content.ContextCompat
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.headsup.data.PostureSettingsRepository
import com.headsup.posture.PostureMonitorService
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import kotlinx.coroutines.flow.first
import java.util.concurrent.TimeUnit

/**
 * Periodic keepalive: if monitoring is supposed to be running but the foreground service
 * has been killed (OEM aggression, low memory), this worker restarts it. WorkManager
 * minimum interval is 15 minutes, so we enqueue three staggered instances at 0/5/10 min
 * offsets — same approach as the original Heads Up app.
 */
@HiltWorker
class PostureKeepaliveWorker @AssistedInject constructor(
    @Assisted appContext: Context,
    @Assisted params: WorkerParameters,
    private val settings: PostureSettingsRepository,
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        val s = settings.settings.first()
        if (s.upRightRunning) {
            val intent = Intent(applicationContext, PostureMonitorService::class.java)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                ContextCompat.startForegroundService(applicationContext, intent)
            } else {
                applicationContext.startService(intent)
            }
        }
        return Result.success()
    }

    companion object {
        private const val TAG_ONE = "heads_up_keepalive_1"
        private const val TAG_TWO = "heads_up_keepalive_2"
        private const val TAG_THREE = "heads_up_keepalive_3"

        fun enqueue(context: Context) {
            val wm = WorkManager.getInstance(context)
            wm.enqueueUniquePeriodicWork(
                TAG_ONE,
                ExistingPeriodicWorkPolicy.UPDATE,
                PeriodicWorkRequestBuilder<PostureKeepaliveWorker>(15, TimeUnit.MINUTES).build(),
            )
            wm.enqueueUniquePeriodicWork(
                TAG_TWO,
                ExistingPeriodicWorkPolicy.UPDATE,
                PeriodicWorkRequestBuilder<PostureKeepaliveWorker>(15, TimeUnit.MINUTES)
                    .setInitialDelay(5, TimeUnit.MINUTES).build(),
            )
            wm.enqueueUniquePeriodicWork(
                TAG_THREE,
                ExistingPeriodicWorkPolicy.UPDATE,
                PeriodicWorkRequestBuilder<PostureKeepaliveWorker>(15, TimeUnit.MINUTES)
                    .setInitialDelay(10, TimeUnit.MINUTES).build(),
            )
        }

        fun cancel(context: Context) {
            val wm = WorkManager.getInstance(context)
            wm.cancelUniqueWork(TAG_ONE)
            wm.cancelUniqueWork(TAG_TWO)
            wm.cancelUniqueWork(TAG_THREE)
        }
    }
}
