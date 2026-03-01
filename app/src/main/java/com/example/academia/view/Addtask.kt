package com.example.academia.view

import android.app.DatePickerDialog
import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.DateRange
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
import com.example.academia.viewmodel.TaskViewModel
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddTaskScreen(
    viewModel: TaskViewModel,
    onBack: () -> Unit,
    existingTask: TaskModel? = null
) {
    val context = LocalContext.current
    val isEditMode = existingTask != null

    var title by remember { mutableStateOf(existingTask?.title ?: "") }
    var description by remember { mutableStateOf(existingTask?.description ?: "") }
    var dueDate by remember { mutableStateOf(existingTask?.dueDate ?: "") }
    var isLoading by remember { mutableStateOf(false) }

    // DatePickerDialog setup
    val calendar = Calendar.getInstance()
    val datePickerDialog = DatePickerDialog(
        context,
        { _, year, month, dayOfMonth ->
            dueDate = "%02d/%02d/%04d".format(dayOfMonth, month + 1, year)
        },
        calendar.get(Calendar.YEAR),
        calendar.get(Calendar.MONTH),
        calendar.get(Calendar.DAY_OF_MONTH)
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        if (isEditMode) "Update Task" else "Add New Task",
                        style = TextStyle(fontWeight = FontWeight.Bold, fontSize = 20.sp)
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = AcademiaPrimary,
                    titleContentColor = Color.White,
                    navigationIconContentColor = Color.White
                )
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = "Task Details",
                style = TextStyle(
                    fontSize = 18.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = AcademiaPrimary
                )
            )

            // Title Field
            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text("Task Title") },
                placeholder = { Text("e.g. Complete Assignment") },
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = AcademiaPrimary,
                    unfocusedBorderColor = AcademiaPrimary.copy(alpha = 0.5f),
                    focusedLabelColor = AcademiaPrimary,
                    cursorColor = AcademiaPrimary
                )
            )

            // Description Field
            OutlinedTextField(
                value = description,
                onValueChange = { description = it },
                label = { Text("Description") },
                placeholder = { Text("Enter task details") },
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(150.dp),
                maxLines = 5,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = AcademiaPrimary,
                    unfocusedBorderColor = AcademiaPrimary.copy(alpha = 0.5f),
                    focusedLabelColor = AcademiaPrimary,
                    cursorColor = AcademiaPrimary
                )
            )

            // Due Date Field — tapping opens DatePicker
            OutlinedTextField(
                value = dueDate,
                onValueChange = {},
                readOnly = true,
                label = { Text("Due Date") },
                placeholder = { Text("dd/mm/yyyy") },
                trailingIcon = {
                    IconButton(onClick = { datePickerDialog.show() }) {
                        Icon(
                            Icons.Default.DateRange,
                            contentDescription = "Pick Date",
                            tint = AcademiaPrimary
                        )
                    }
                },
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = AcademiaPrimary,
                    unfocusedBorderColor = AcademiaPrimary.copy(alpha = 0.5f),
                    focusedLabelColor = AcademiaPrimary,
                    cursorColor = AcademiaPrimary
                )
            )

            Spacer(modifier = Modifier.height(10.dp))

            // Submit Button
            Button(
                onClick = {
                    if (title.isBlank()) {
                        Toast.makeText(context, "Title cannot be empty", Toast.LENGTH_SHORT).show()
                        return@Button
                    }
                    if (description.isBlank()) {
                        Toast.makeText(context, "Description cannot be empty", Toast.LENGTH_SHORT).show()
                        return@Button
                    }
                    if (dueDate.isBlank()) {
                        Toast.makeText(context, "Please select a due date", Toast.LENGTH_SHORT).show()
                        return@Button
                    }

                    isLoading = true

                    if (isEditMode) {
                        val updatedTask = existingTask!!.copy(
                            title = title.trim(),
                            description = description.trim(),
                            dueDate = dueDate
                        )
                        viewModel.updateTask(existingTask.taskId, updatedTask) { success, msg ->
                            isLoading = false
                            Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                            if (success) onBack()
                        }
                    } else {
                        val task = TaskModel(
                            taskId = UUID.randomUUID().toString(),
                            title = title.trim(),
                            description = description.trim(),
                            dueDate = dueDate
                        )
                        viewModel.addTask(task) { success, msg ->
                            isLoading = false
                            Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                            if (success) onBack()
                        }
                    }
                },
                enabled = !isLoading,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(55.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = AcademiaPrimary,
                    contentColor = Color.White
                ),
                elevation = ButtonDefaults.buttonElevation(defaultElevation = 6.dp)
            ) {
                if (isLoading) {
                    CircularProgressIndicator(color = Color.White, modifier = Modifier.size(24.dp))
                } else {
                    Text(
                        if (isEditMode) "Update Task" else "Add Task",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}