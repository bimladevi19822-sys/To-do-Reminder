package com.example.offlinetodo.notifications

import android.content.Context
import androidx.work.Data
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import java.util.concurrent.TimeUnit

class ReminderScheduler(private val context: Context) {
    private val workManager = WorkManager.getInstance(context)

    fun schedule(taskId: Int, title: String, dueTime: Long?) {
        cancel(taskId)
        val target = dueTime ?: return
        val delay = (target - System.currentTimeMillis()).coerceAtLeast(0)
        val request = OneTimeWorkRequestBuilder<ReminderWorker>()
            .setInitialDelay(delay, TimeUnit.MILLISECONDS)
            .setInputData(
                Data.Builder()
                    .putInt(ReminderWorker.KEY_TASK_ID, taskId)
                    .putString(ReminderWorker.KEY_TASK_TITLE, title)
                    .build()
            )
            .build()
        workManager.enqueueUniqueWork("reminder_$taskId", ExistingWorkPolicy.REPLACE, request)
    }

    fun cancel(taskId: Int) {
        workManager.cancelUniqueWork("reminder_$taskId")
    }
}
