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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import coil3.request.ImageRequest
import coil3.request.crossfade
import com.example.academia.model.CourseModel
import com.example.academia.ui.theme.AcademiaPrimary
import com.example.academia.utils.SessionManager
import com.example.academia.utils.UserRole
import com.example.academia.viewmodel.CourseViewModel

@Composable
fun CourseScreen(viewModel: CourseViewModel) {
    val context = LocalContext.current
    val role = SessionManager.userRole

    var showAddCourse by remember { mutableStateOf(false) }
    var courseToEdit by remember { mutableStateOf<CourseModel?>(null) }

    // Navigate to Add screen
    if (showAddCourse) {
        AddCourseScreen(viewModel = viewModel, onBack = { showAddCourse = false })
        return
    }

    // Navigate to Edit screen
    if (courseToEdit != null) {
        AddCourseScreen(
            viewModel = viewModel,
            onBack = { courseToEdit = null },
            existingCourse = courseToEdit
        )
        return
    }

    val courseList by viewModel.courseList.collectAsState()
    var courseToDelete by remember { mutableStateOf<CourseModel?>(null) }

    LaunchedEffect(Unit) {
        viewModel.getAllCourses()
    }

    // Delete Confirmation Dialog
    if (courseToDelete != null) {
        AlertDialog(
            onDismissRequest = { courseToDelete = null },
            title = { Text("Delete Course") },
            text = { Text("Are you sure you want to delete \"${courseToDelete!!.subjectName}\"?") },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.deleteCourse(courseToDelete!!.courseId) { success, msg ->
                            Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                        }
                        courseToDelete = null
                    }
                ) {
                    Text("Delete", color = Color.Red)
                }
            },
            dismissButton = {
                TextButton(onClick = { courseToDelete = null }) {
                    Text("Cancel")
                }
            }
        )
    }

    Scaffold(
        floatingActionButton = {
            if (role == UserRole.TEACHER) {
                FloatingActionButton(
                    onClick = { showAddCourse = true },
                    containerColor = AcademiaPrimary
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Add Course", tint = Color.White)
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
                "Courses",
                style = TextStyle(fontSize = 22.sp, fontWeight = FontWeight.Bold, color = AcademiaPrimary)
            )

            Spacer(modifier = Modifier.height(16.dp))

            if (courseList.isEmpty()) {
                Text("No courses available", color = Color.Gray)
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    items(courseList) { course ->
                        CourseItem(
                            course = course,
                            role = role,
                            onEditClick = { courseToEdit = course },
                            onDeleteClick = { courseToDelete = course }
                        )
                    }
                }
            }
        }
    }
}


@Composable
fun CourseItem(
    course: CourseModel,
    role: UserRole?,
    onEditClick: () -> Unit,
    onDeleteClick: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFD6ECFF))
    ) {
        Column {
            // UPDATED: was imageUrl, now courseImage to match model
            if (course.courseImage.isNotBlank()) {
                AsyncImage(
                    model = ImageRequest.Builder(LocalContext.current)
                        .data(course.courseImage)
                        .crossfade(true)
                        .build(),
                    contentDescription = "Course Image",
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(160.dp)
                        .clip(RoundedCornerShape(topStart = 12.dp, topEnd = 12.dp)),
                    contentScale = ContentScale.Crop
                )
            }

            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = course.subjectName,
                    style = TextStyle(fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                )

                Spacer(modifier = Modifier.height(4.dp))

                if (course.courseDescription.isNotBlank()) {
                    Text(
                        text = course.courseDescription,
                        style = TextStyle(fontSize = 13.sp, color = Color.DarkGray)
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                }

                Text(
                    text = "Created: ${course.date}",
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
}
