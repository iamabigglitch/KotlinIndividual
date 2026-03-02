package com.example.academia.view

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.academia.ui.theme.AcademiaPrimary

@Composable
fun AboutScreen() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF5F7FA))
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Header Banner
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(AcademiaPrimary)
                .padding(vertical = 40.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                // App Icon Circle
                Box(
                    modifier = Modifier
                        .size(90.dp)
                        .clip(CircleShape)
                        .background(Color.White),
                    contentAlignment = Alignment.Center
                ) {
                    Text("🎓", fontSize = 44.sp)
                }

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "Academia",
                    style = TextStyle(
                        fontSize = 30.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Version 1.0.0",
                    style = TextStyle(fontSize = 13.sp, color = Color.White.copy(alpha = 0.8f))
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // About Description Card
        AboutCard {
            Text(
                text = "About the App",
                style = TextStyle(
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = AcademiaPrimary
                )
            )
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = "Academia is a modern school management system designed to simplify daily academic life for both teachers and students. Manage courses, track tasks, and stay on top of your weekly routine — all in one place.",
                style = TextStyle(
                    fontSize = 14.sp,
                    color = Color.DarkGray,
                    lineHeight = 22.sp,
                    textAlign = TextAlign.Start
                )
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Features Card
        AboutCard {
            Text(
                text = "Features",
                style = TextStyle(
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = AcademiaPrimary
                )
            )
            Spacer(modifier = Modifier.height(12.dp))

            FeatureRow(icon = "📚", title = "Courses", description = "Create and manage subject courses with descriptions and images")
            Spacer(modifier = Modifier.height(12.dp))
            FeatureRow(icon = "✅", title = "Tasks", description = "Assign and track tasks with due dates and descriptions")
            Spacer(modifier = Modifier.height(12.dp))
            FeatureRow(icon = "📅", title = "Routine", description = "View your weekly class schedule organized by day")
            Spacer(modifier = Modifier.height(12.dp))
            FeatureRow(icon = "👤", title = "Role Based Access", description = "Separate experiences for Teachers and Students")
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Built With Card
        AboutCard {
            Text(
                text = "Built With",
                style = TextStyle(
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = AcademiaPrimary
                )
            )
            Spacer(modifier = Modifier.height(12.dp))

            TechRow(icon = "🤖", tech = "Kotlin", detail = "Primary programming language")
            Spacer(modifier = Modifier.height(8.dp))
            TechRow(icon = "🎨", tech = "Jetpack Compose", detail = "Modern Android UI toolkit")
            Spacer(modifier = Modifier.height(8.dp))
            TechRow(icon = "🔥", tech = "Firebase", detail = "Realtime database & authentication")
            Spacer(modifier = Modifier.height(8.dp))
            TechRow(icon = "☁️", tech = "Cloudinary", detail = "Cloud image storage & delivery")
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Contact / Developer Card
        AboutCard {
            Text(
                text = "Developer",
                style = TextStyle(
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = AcademiaPrimary
                )
            )
            Spacer(modifier = Modifier.height(12.dp))

            InfoRow(label = "Developer", value = "Academia Team")
            Spacer(modifier = Modifier.height(8.dp))
            InfoRow(label = "Contact", value = "academia@email.com")
            Spacer(modifier = Modifier.height(8.dp))
            InfoRow(label = "Platform", value = "Android")
            Spacer(modifier = Modifier.height(8.dp))
            InfoRow(label = "Target Audience", value = "Schools & Institutions")
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Footer
        Text(
            text = "© 2025 Academia. All rights reserved.",
            style = TextStyle(
                fontSize = 12.sp,
                color = Color.Gray,
                textAlign = TextAlign.Center
            )
        )

        Spacer(modifier = Modifier.height(24.dp))
    }
}

@Composable
fun AboutCard(content: @Composable ColumnScope.() -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            content = content
        )
    }
}

@Composable
fun FeatureRow(icon: String, title: String, description: String) {
    Row(verticalAlignment = Alignment.Top) {
        Box(
            modifier = Modifier
                .size(42.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(AcademiaPrimary.copy(alpha = 0.1f)),
            contentAlignment = Alignment.Center
        ) {
            Text(icon, fontSize = 20.sp)
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column {
            Text(
                text = title,
                style = TextStyle(fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = Color.Black)
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = description,
                style = TextStyle(fontSize = 13.sp, color = Color.Gray, lineHeight = 18.sp)
            )
        }
    }
}

@Composable
fun TechRow(icon: String, tech: String, detail: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(icon, fontSize = 20.sp)
        Spacer(modifier = Modifier.width(12.dp))
        Text(
            text = tech,
            style = TextStyle(fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = Color.Black),
            modifier = Modifier.width(150.dp)
        )
        Text(
            text = detail,
            style = TextStyle(fontSize = 13.sp, color = Color.Gray)
        )
    }
}

@Composable
fun InfoRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = TextStyle(fontSize = 13.sp, color = Color.Gray)
        )
        Text(
            text = value,
            style = TextStyle(fontSize = 13.sp, fontWeight = FontWeight.Medium, color = Color.Black)
        )
    }
}