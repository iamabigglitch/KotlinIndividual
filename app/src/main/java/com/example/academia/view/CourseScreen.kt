package com.example.academia.view

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import android.widget.Toast
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.sp
import com.example.academia.model.CourseModel
import com.example.academia.ui.theme.AcademiaPrimary
import com.example.academia.utils.SessionManager
import com.example.academia.utils.UserRole
import com.example.academia.viewmodel.CourseViewModel

@Composable
fun CourseScreen(viewModel: CourseViewModel) {
    var showAddCourse by remember { mutableStateOf(false) }
    val context = LocalContext.current
    val role = SessionManager.userRole

    if (showAddCourse) {
        AddCourseScreen(
            viewModel = viewModel,
            onBack = { showAddCourse = false }
        )
        return
    }

    val courseList by viewModel.courseList.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.getAllCourses()
    }

    Scaffold(
        floatingActionButton = {
            // Only teachers can add courses
            if (role == UserRole.TEACHER) {
                FloatingActionButton(
                    onClick = { showAddCourse = true },
                    containerColor = AcademiaPrimary
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = "Add Course",
                        tint = Color.White
                    )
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
                        CourseItem(course = course)
                    }
                }
            }
        }
    }
}

@Composable
fun CourseItem(course: CourseModel) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFD6ECFF))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = course.subjectName,
                style = TextStyle(fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Created: ${course.date}",
                style = TextStyle(fontSize = 12.sp, color = Color.Gray)
            )
        }
    }
}


