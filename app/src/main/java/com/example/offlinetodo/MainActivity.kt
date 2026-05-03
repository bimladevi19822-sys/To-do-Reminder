package com.example.offlinetodo

import android.Manifest
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import com.example.offlinetodo.data.TaskDatabase
import com.example.offlinetodo.notifications.NotificationHelper
import com.example.offlinetodo.ui.TodoNavHost
import com.example.offlinetodo.ui.theme.OfflineTodoTheme
import com.example.offlinetodo.viewmodel.TaskViewModel
import com.example.offlinetodo.viewmodel.TaskViewModelFactory

class MainActivity : ComponentActivity() {
    private val notificationPermissionRequest =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        NotificationHelper.createChannel(this)
        maybeAskNotificationPermission()

        val dao = TaskDatabase.get(this).taskDao()
        val viewModelFactory = TaskViewModelFactory(dao, applicationContext)

        setContent {
            OfflineTodoTheme {
                val vm: TaskViewModel = remember { viewModelFactory.create(TaskViewModel::class.java) }
                LaunchedEffect(Unit) { vm.loadTasks() }
                TodoNavHost(vm)
            }
        }
    }

    private fun maybeAskNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            notificationPermissionRequest.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }
}
