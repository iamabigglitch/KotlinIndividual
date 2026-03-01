package com.example.academia.view

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.academia.model.CourseModel
import com.example.academia.ui.theme.AcademiaPrimary
import com.example.academia.viewmodel.CourseViewModel
import java.text.SimpleDateFormat
import java.util.*




@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddCourseScreen(
    viewModel: CourseViewModel,
    onBack: () -> Unit,
    existingCourse: CourseModel? = null  // if not null, we're in edit mode
) {
    var subjectName by remember { mutableStateOf(existingCourse?.subjectName ?: "") }
    var courseDescription by remember { mutableStateOf(existingCourse?.courseDescription ?: "") }
    var isLoading by remember { mutableStateOf(false) }
    val context = LocalContext.current

    val isEditMode = existingCourse != null

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        if (isEditMode) "Update Course" else "Add New Course",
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
                text = "Course Details",
                style = TextStyle(
                    fontSize = 18.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = AcademiaPrimary
                )
            )

            // Subject Name Field
            OutlinedTextField(
                value = subjectName,
                onValueChange = { subjectName = it },
                label = { Text("Subject Name") },
                placeholder = { Text("e.g. Mathematics, Physics") },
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

            // Course Description Field
            OutlinedTextField(
                value = courseDescription,
                onValueChange = { courseDescription = it },
                label = { Text("Course Description") },
                placeholder = { Text("Enter a brief description of the course") },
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

            Spacer(modifier = Modifier.height(10.dp))

            Button(
                onClick = {
                    if (subjectName.isBlank()) {
                        Toast.makeText(context, "Subject name cannot be empty", Toast.LENGTH_SHORT).show()
                        return@Button
                    }
                    if (courseDescription.isBlank()) {
                        Toast.makeText(context, "Course description cannot be empty", Toast.LENGTH_SHORT).show()
                        return@Button
                    }

                    isLoading = true
                    val date = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(Date())

                    if (isEditMode) {
                        // Update existing course
                        val updatedCourse = existingCourse!!.copy(
                            subjectName = subjectName.trim(),
                            courseDescription = courseDescription.trim()
                        )
                        viewModel.updateCourse(existingCourse.courseId, updatedCourse) { success, msg ->
                            isLoading = false
                            Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                            if (success) onBack()
                        }
                    } else {
                        // Add new course
                        val course = CourseModel(
                            courseId = UUID.randomUUID().toString(),
                            subjectName = subjectName.trim(),
                            courseDescription = courseDescription.trim(),
                            date = date
                        )
                        viewModel.addCourse(course) { success, msg ->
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
                        if (isEditMode) "Update Course" else "Add Course",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}