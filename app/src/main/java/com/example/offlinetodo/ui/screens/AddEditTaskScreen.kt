package com.example.offlinetodo.ui.screens

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.offlinetodo.data.TaskEntity
import java.text.DateFormat
import java.util.Calendar
import java.util.Date

@Composable
fun AddEditTaskScreen(
    task: TaskEntity?,
    onSave: (String, Long?) -> Unit,
    onCancel: () -> Unit
) {
    val title = remember(task) { mutableStateOf(task?.title ?: "") }
    val dueTime = remember(task) { mutableLongStateOf(task?.dueTime ?: 0L) }
    val context = LocalContext.current

    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(if (task == null) "Add Task" else "Edit Task")
        OutlinedTextField(
            value = title.value,
            onValueChange = { title.value = it },
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Task title") }
        )

        Button(onClick = {
            val cal = Calendar.getInstance().apply { timeInMillis = if (dueTime.longValue == 0L) System.currentTimeMillis() else dueTime.longValue }
            DatePickerDialog(context, { _, year, month, day ->
                cal.set(year, month, day)
                TimePickerDialog(context, { _, hour, minute ->
                    cal.set(Calendar.HOUR_OF_DAY, hour)
                    cal.set(Calendar.MINUTE, minute)
                    cal.set(Calendar.SECOND, 0)
                    dueTime.longValue = cal.timeInMillis
                }, cal.get(Calendar.HOUR_OF_DAY), cal.get(Calendar.MINUTE), true).show()
            }, cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH)).show()
        }) {
            Text(if (dueTime.longValue == 0L) "Set reminder" else DateFormat.getDateTimeInstance().format(Date(dueTime.longValue)))
        }

        Button(onClick = { onSave(title.value, dueTime.longValue.takeIf { it > 0L }) }, modifier = Modifier.fillMaxWidth()) {
            Text("Save")
        }
        Button(onClick = onCancel, modifier = Modifier.fillMaxWidth()) { Text("Cancel") }
    }
}
