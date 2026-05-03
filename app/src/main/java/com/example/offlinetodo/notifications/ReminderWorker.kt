package com.example.offlinetodo.notifications

import android.content.Context
import androidx.work.Worker
import androidx.work.WorkerParameters

class ReminderWorker(context: Context, params: WorkerParameters) : Worker(context, params) {
    override fun doWork(): Result {
        val taskId = inputData.getInt(KEY_TASK_ID, -1)
        val title = inputData.getString(KEY_TASK_TITLE) ?: return Result.failure()
        if (taskId == -1) return Result.failure()
        NotificationHelper.show(applicationContext, taskId, title)
        return Result.success()
    }

    companion object {
        const val KEY_TASK_ID = "task_id"
        const val KEY_TASK_TITLE = "task_title"
    }
}
