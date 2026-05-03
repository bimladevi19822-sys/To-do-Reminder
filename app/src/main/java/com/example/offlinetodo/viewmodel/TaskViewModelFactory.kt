package com.example.offlinetodo.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.offlinetodo.data.TaskDao

class TaskViewModelFactory(
    private val dao: TaskDao,
    private val context: Context
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return TaskViewModel(dao, context) as T
    }
}
