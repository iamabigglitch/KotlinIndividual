package com.example.academia.view

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.academia.ui.theme.AcademiaPrimary

data class RoutineItem(
    val day: String,
    val subject: String,
    val time: String
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RoutineScreen(onBack: () -> Unit) {

    // Static routine data — replace with your actual data source if needed
    val routineList = listOf(
        RoutineItem("Sunday",    "Mathematics",        "07:00 AM - 08:00 AM"),
        RoutineItem("Sunday",    "Physics",            "08:00 AM - 09:00 AM"),
        RoutineItem("Monday",    "English",            "07:00 AM - 08:00 AM"),
        RoutineItem("Monday",    "Chemistry",          "08:00 AM - 09:00 AM"),
        RoutineItem("Tuesday",   "Computer Science",   "07:00 AM - 08:00 AM"),
        RoutineItem("Tuesday",   "Mathematics",        "09:00 AM - 10:00 AM"),
        RoutineItem("Wednesday", "Physics",            "07:00 AM - 08:00 AM"),
        RoutineItem("Wednesday", "English",            "08:00 AM - 09:00 AM"),
        RoutineItem("Thursday",  "Chemistry",          "07:00 AM - 08:00 AM"),
        RoutineItem("Thursday",  "Computer Science",   "08:00 AM - 09:00 AM"),
        RoutineItem("Friday",    "Mathematics",        "07:00 AM - 08:00 AM"),
        RoutineItem("Friday",    "Physics",            "09:00 AM - 10:00 AM"),
    )

    // Group by day
    val groupedRoutine = routineList.groupBy { it.day }

    val dayOrder = listOf("Sunday", "Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday")
    val sortedDays = groupedRoutine.keys.sortedBy { dayOrder.indexOf(it) }

    // Highlight today's day
    val todayDay = java.text.SimpleDateFormat("EEEE", java.util.Locale.getDefault())
        .format(java.util.Date())

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "Weekly Routine",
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
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            items(sortedDays) { day ->
                val isToday = day.equals(todayDay, ignoreCase = true)

                Column {
                    // Day header
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = day,
                            style = TextStyle(
                                fontSize = 17.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isToday) AcademiaPrimary else Color.DarkGray
                            )
                        )
                        if (isToday) {
                            Box(
                                modifier = Modifier
                                    .background(AcademiaPrimary, RoundedCornerShape(20.dp))
                                    .padding(horizontal = 8.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    "Today",
                                    style = TextStyle(fontSize = 11.sp, color = Color.White)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    // Classes for that day
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        groupedRoutine[day]?.forEach { item ->
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(10.dp),
                                elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = if (isToday) Color(0xFFE8F4FF) else Color(0xFFF5F5F5)
                                )
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(14.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = item.subject,
                                        style = TextStyle(
                                            fontSize = 15.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = Color.Black
                                        )
                                    )
                                    Text(
                                        text = item.time,
                                        style = TextStyle(fontSize = 12.sp, color = Color.Gray)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}