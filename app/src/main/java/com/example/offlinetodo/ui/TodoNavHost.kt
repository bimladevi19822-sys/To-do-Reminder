package com.example.offlinetodo.ui

import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.offlinetodo.ui.screens.AddEditTaskScreen
import com.example.offlinetodo.ui.screens.HomeScreen
import com.example.offlinetodo.ui.screens.SettingsScreen
import com.example.offlinetodo.viewmodel.TaskViewModel

@Composable
fun TodoNavHost(vm: TaskViewModel) {
    val navController = rememberNavController()
    NavHost(navController = navController, startDestination = "home") {
        composable("home") {
            HomeScreen(
                tasks = vm.tasks,
                onToggleComplete = vm::toggleComplete,
                onDelete = vm::deleteTask,
                onAdd = { navController.navigate("edit") },
                onEdit = { navController.navigate("edit/${it.id}") },
                onSettings = { navController.navigate("settings") }
            )
        }
        composable(
            route = "edit/{id}",
            arguments = listOf(navArgument("id") { type = NavType.IntType; defaultValue = -1 })
        ) { backStack ->
            val id = backStack.arguments?.getInt("id")?.takeIf { it != -1 }
            AddEditTaskScreen(
                task = vm.getTask(id),
                onSave = { title, dueTime ->
                    vm.saveTask(id, title, dueTime)
                    navController.popBackStack()
                },
                onCancel = { navController.popBackStack() }
            )
        }
        composable("edit") {
            AddEditTaskScreen(task = null, onSave = { title, dueTime ->
                vm.saveTask(null, title, dueTime)
                navController.popBackStack()
            }, onCancel = { navController.popBackStack() })
        }
        composable("settings") { SettingsScreen(onBack = { navController.popBackStack() }) }
    }
}
