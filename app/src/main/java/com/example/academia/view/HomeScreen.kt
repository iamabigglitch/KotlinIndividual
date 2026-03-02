package com.example.academia.view

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.academia.viewmodel.CourseViewModel
import com.example.academia.viewmodel.TaskViewModel
import java.text.SimpleDateFormat
import java.util.*

data class StudentEntry(val id: String, val name: String, val grade: String)

@Composable
fun HomeScreen(
    viewModeltask: TaskViewModel,
    viewModelcourse: CourseViewModel
) {
    var showRoutine by remember { mutableStateOf(false) }

    if (showRoutine) {
        RoutineScreen(onBack = { showRoutine = false })
        return
    }

    val courseList by viewModelcourse.courseList.collectAsState()
    val taskList by viewModeltask.taskList.collectAsState()

    LaunchedEffect(Unit) {
        viewModelcourse.getAllCourses()
        viewModeltask.getAllTasks()
    }

    val dateFormat = SimpleDateFormat("EEE, MMM d, yyyy", Locale.getDefault())
    val todayDate = dateFormat.format(Date())

    val students = listOf(
        StudentEntry("STU-001", "Aarav Sharma",   "Grade 10"),
        StudentEntry("STU-002", "Priya Thapa",    "Grade 11"),
        StudentEntry("STU-003", "Rohan Karki",    "Grade 10"),
        StudentEntry("STU-004", "Sneha Adhikari", "Grade 12"),
        StudentEntry("STU-005", "Bikash Rai",     "Grade 11"),
        StudentEntry("STU-006", "Anisha Gurung",  "Grade 10"),
        StudentEntry("STU-007", "Dipesh Tamang",  "Grade 12"),
        StudentEntry("STU-008", "Kritika Poudel", "Grade 11"),
        StudentEntry("STU-009", "Sanjay Basnet",  "Grade 10"),
        StudentEntry("STU-010", "Nisha Shrestha", "Grade 12"),
    )

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Header Box
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.White, RoundedCornerShape(16.dp))
                    .padding(20.dp)
            ) {
                Column {
                    Text(
                        "Hello!",
                        style = TextStyle(
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.Black
                        )
                    )
                    Text(
                        "Today: $todayDate",
                        style = TextStyle(fontSize = 14.sp, color = Color.Gray)
                    )

                    Spacer(modifier = Modifier.height(20.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // Courses count
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .background(Color(0xFFD6ECFF), RoundedCornerShape(12.dp))
                                .padding(16.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = "${courseList.size}",
                                    style = TextStyle(
                                        fontSize = 32.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFF1A73E8)
                                    )
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "Courses",
                                    style = TextStyle(fontSize = 13.sp, color = Color.DarkGray)
                                )
                            }
                        }

                        // Tasks count
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .background(Color(0xFFFFE0E6), RoundedCornerShape(12.dp))
                                .padding(16.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = "${taskList.size}",
                                    style = TextStyle(
                                        fontSize = 32.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFFE8001A)
                                    )
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "Tasks",
                                    style = TextStyle(fontSize = 13.sp, color = Color.DarkGray)
                                )
                            }
                        }
                    }
                }
            }
        }

        // Routine Button
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFFFFF3D6), RoundedCornerShape(12.dp))
                    .clickable { showRoutine = true }
                    .padding(20.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    "📅  View Routine",
                    style = TextStyle(
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color(0xFF7A5800)
                    )
                )
            }
        }

        // Students Table Header
        item {
            Text(
                text = "Enrolled Students",
                style = TextStyle(
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF1A73E8)
                )
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Table
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.White, RoundedCornerShape(12.dp))
                    .border(1.dp, Color(0xFFE0E0E0), RoundedCornerShape(12.dp))
            ) {
                // Table Header Row
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Color(0xFF1A73E8),
                            RoundedCornerShape(topStart = 12.dp, topEnd = 12.dp)
                        )
                        .padding(horizontal = 16.dp, vertical = 12.dp)
                ) {
                    Text(
                        text = "#",
                        style = TextStyle(
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        ),
                        modifier = Modifier.width(36.dp)
                    )
                    Text(
                        text = "Student ID",
                        style = TextStyle(
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        ),
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        text = "Name",
                        style = TextStyle(
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        ),
                        modifier = Modifier.weight(1.5f)
                    )
                    Text(
                        text = "Grade",
                        style = TextStyle(
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        ),
                        modifier = Modifier.weight(1f)
                    )
                }

                // Table Rows
                students.forEachIndexed { index, student ->
                    val bgColor = if (index % 2 == 0) Color(0xFFF5F9FF) else Color.White

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(bgColor)
                            .then(
                                if (index == students.lastIndex)
                                    Modifier.background(
                                        bgColor,
                                        RoundedCornerShape(
                                            bottomStart = 12.dp,
                                            bottomEnd = 12.dp
                                        )
                                    )
                                else Modifier
                            )
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "${index + 1}",
                            style = TextStyle(fontSize = 13.sp, color = Color.Gray),
                            modifier = Modifier.width(36.dp)
                        )
                        Text(
                            text = student.id,
                            style = TextStyle(
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Medium,
                                color = Color(0xFF1A73E8)
                            ),
                            modifier = Modifier.weight(1f)
                        )
                        Text(
                            text = student.name,
                            style = TextStyle(fontSize = 13.sp, color = Color.Black),
                            modifier = Modifier.weight(1.5f)
                        )
                        Text(
                            text = student.grade,
                            style = TextStyle(fontSize = 13.sp, color = Color.DarkGray),
                            modifier = Modifier.weight(1f)
                        )
                    }

                    // Divider between rows
                    if (index < students.lastIndex) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(1.dp)
                                .background(Color(0xFFE0E0E0))
                        )
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(16.dp)) }
    }
}