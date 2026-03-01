package com.example.academia.view

import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.academia.model.TaskModel
import com.example.academia.ui.theme.AcademiaPrimary
import com.example.academia.utils.SessionManager
import com.example.academia.utils.UserRole
import com.example.academia.viewmodel.TaskViewModel

@Composable
fun TaskScreen(viewModel: TaskViewModel) {
    val context = LocalContext.current
    val role = SessionManager.userRole

    var showAddTask by remember { mutableStateOf(false) }
    var taskToEdit by remember { mutableStateOf<TaskModel?>(null) }
    var taskToDelete by remember { mutableStateOf<TaskModel?>(null) }

    val taskList by viewModel.taskList.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.getAllTasks()
    }

    // Navigate to Add screen
    if (showAddTask) {
        AddTaskScreen(
            viewModel = viewModel,
            onBack = { showAddTask = false }
        )
        return
    }

    // Navigate to Edit screen
    if (taskToEdit != null) {
        AddTaskScreen(
            viewModel = viewModel,
            onBack = { taskToEdit = null },
            existingTask = taskToEdit
        )
        return
    }

    // Delete Confirmation Dialog
    if (taskToDelete != null) {
        AlertDialog(
            onDismissRequest = { taskToDelete = null },
            title = { Text("Delete Task") },
            text = { Text("Are you sure you want to delete \"${taskToDelete!!.title}\"?") },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.deleteTask(taskToDelete!!.taskId) { success, msg ->
                            Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                        }
                        taskToDelete = null
                    }
                ) {
                    Text("Delete", color = Color.Red)
                }
            },
            dismissButton = {
                TextButton(onClick = { taskToDelete = null }) {
                    Text("Cancel")
                }
            }
        )
    }

    Scaffold(
        floatingActionButton = {
            if (role == UserRole.TEACHER) {
                FloatingActionButton(
                    onClick = { showAddTask = true },
                    containerColor = AcademiaPrimary
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Add Task", tint = Color.White)
                }
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
        ) {
            Text(
                "Tasks",
                style = TextStyle(
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = AcademiaPrimary
                )
            )

            Spacer(modifier = Modifier.height(16.dp))

            if (taskList.isEmpty()) {
                Text("No tasks available", color = Color.Gray)
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    items(taskList) { task ->
                        TaskItem(
                            task = task,
                            role = role,
                            onEditClick = { taskToEdit = task },
                            onDeleteClick = { taskToDelete = task }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun TaskItem(
    task: TaskModel,
    role: UserRole?,
    onEditClick: () -> Unit,
    onDeleteClick: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFFFE0E6))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {

            Text(
                text = task.title,
                style = TextStyle(fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
            )

            Spacer(modifier = Modifier.height(4.dp))

            if (task.description.isNotBlank()) {
                Text(
                    text = task.description,
                    style = TextStyle(fontSize = 13.sp, color = Color.DarkGray)
                )
                Spacer(modifier = Modifier.height(4.dp))
            }

            Text(
                text = "Due: ${task.dueDate}",
                style = TextStyle(fontSize = 12.sp, color = Color.Gray)
            )

            if (role == UserRole.TEACHER) {
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    OutlinedButton(
                        onClick = onEditClick,
                        shape = RoundedCornerShape(8.dp),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = AcademiaPrimary),
                        modifier = Modifier.height(36.dp)
                    ) {
                        Icon(Icons.Default.Edit, contentDescription = "Edit", modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Edit", fontSize = 13.sp)
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    OutlinedButton(
                        onClick = onDeleteClick,
                        shape = RoundedCornerShape(8.dp),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.Red),
                        modifier = Modifier.height(36.dp)
                    ) {
                        Icon(Icons.Default.Delete, contentDescription = "Delete", modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Delete", fontSize = 13.sp)
                    }
                }
            }
        }
    }
}