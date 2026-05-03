package com.example.offlinetodo.viewmodel

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.offlinetodo.data.TaskDao
import com.example.offlinetodo.data.TaskEntity
import com.example.offlinetodo.notifications.ReminderScheduler
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class TaskViewModel(
    private val dao: TaskDao,
    context: Context
) : ViewModel() {
    private val scheduler = ReminderScheduler(context)

    var tasks by mutableStateOf(emptyList<TaskEntity>())
        private set

    fun loadTasks() {
        viewModelScope.launch(Dispatchers.IO) {
            tasks = dao.getAll()
        }
    }

    fun saveTask(id: Int?, title: String, dueTime: Long?) {
        if (title.isBlank()) return
        viewModelScope.launch(Dispatchers.IO) {
            if (id == null) {
                dao.insert(TaskEntity(title = title.trim(), dueTime = dueTime))
            } else {
                val current = dao.getById(id) ?: return@launch
                dao.update(current.copy(title = title.trim(), dueTime = dueTime))
            }
            refreshAndReschedule()
        }
    }

    fun toggleComplete(task: TaskEntity) {
        viewModelScope.launch(Dispatchers.IO) {
            dao.update(task.copy(isCompleted = !task.isCompleted))
            refreshAndReschedule()
        }
    }

    fun deleteTask(task: TaskEntity) {
        viewModelScope.launch(Dispatchers.IO) {
            dao.delete(task)
            scheduler.cancel(task.id)
            tasks = dao.getAll()
        }
    }

    fun getTask(id: Int?): TaskEntity? = tasks.firstOrNull { it.id == id }

    private suspend fun refreshAndReschedule() {
        tasks = dao.getAll()
        tasks.forEach { scheduler.schedule(it.id, it.title, it.dueTime.takeIf { _ -> !it.isCompleted }) }
    }
}
