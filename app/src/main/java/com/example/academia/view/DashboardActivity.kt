package com.example.academia.view

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.academia.R
import com.example.academia.repository.CourseRepo
import com.example.academia.repository.CourseRepoImpl
import com.example.academia.repository.TaskRepoImpl
import com.example.academia.repository.UserRepoImpl
import com.example.academia.ui.theme.AcademiaPrimary
import com.example.academia.utils.SessionManager
import com.example.academia.utils.UserRole
import com.example.academia.viewmodel.CourseViewModel
import com.example.academia.viewmodel.CourseViewModelFactory
import com.example.academia.viewmodel.TaskViewModel
import com.example.academia.viewmodel.TaskViewModelFactory
import com.example.academia.viewmodel.UserViewModel
import com.example.academia.viewmodel.UserViewModelFactory

class DashboardActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // TEMP: hardcode role
        SessionManager.userRole = UserRole.TEACHER // or STUDENT

        setContent {
            Dashboard()
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
@Preview

fun Dashboard() {
    var selectedIndex by remember { mutableStateOf(0) }
    val role = SessionManager.userRole
    val context = LocalContext.current
    val userViewModel: UserViewModel = viewModel(
        factory = UserViewModelFactory(UserRepoImpl())
    )
    val courseViewModel: CourseViewModel = viewModel(
        factory = CourseViewModelFactory(CourseRepoImpl())
    )
    val taskViewModel: TaskViewModel=viewModel(
        factory = TaskViewModelFactory(TaskRepoImpl())
    )
    val navItems = listOf(
        NavItem("Home", R.drawable.baseline_home_24),
        NavItem("Course", R.drawable.baseline_menu_book_24),
        NavItem("Task", R.drawable.baseline_add_task_24),
        NavItem("Profile", R.drawable.baseline_account_circle_24)
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Academia") },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = AcademiaPrimary,
                    titleContentColor = Color.White
                )
            )
        },
        floatingActionButton = {
            when (selectedIndex) {
                1 -> if (role == UserRole.TEACHER) {
                    FloatingActionButton(
                        onClick = { /* Open Add Course */ },
                        containerColor = AcademiaPrimary
                    ) {
                        Icon(Icons.Default.Add, contentDescription = "Add Course", tint = Color.White)
                    }
                }
                2 -> if (role == UserRole.TEACHER) {
                    FloatingActionButton(
                        onClick = { /* Open Add Task */ },
                        containerColor = AcademiaPrimary
                    ) {
                        Icon(Icons.Default.Add, contentDescription = "Add Task", tint = Color.White)
                    }
                }
            }
        },
        bottomBar = {
            NavigationBar(containerColor = AcademiaPrimary) {
                navItems.forEachIndexed { index, item ->
                    NavigationBarItem(
                        icon = {
                            Icon(
                                painter = androidx.compose.ui.res.painterResource(item.iconRes),
                                contentDescription = item.label,
                                tint = Color.White
                            )
                        },
                        label = { Text(item.label, color = Color.White) },
                        selected = selectedIndex == index,
                        onClick = { selectedIndex = index }
                    )
                }
            }
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            when (selectedIndex) {
                0 -> HomeScreen(viewModeltask=taskViewModel, viewModelcourse = courseViewModel)
                1 -> CourseScreen(viewModel = courseViewModel)
                2 -> TaskScreen(viewModel=taskViewModel)
                3 -> MyAccountScreen()
            }
        }
    }
}

data class NavItem(val label: String, val iconRes: Int)
