package com.example.academia.view

import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import coil3.request.ImageRequest
import coil3.request.crossfade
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
    existingCourse: CourseModel? = null
) {
    var subjectName by remember { mutableStateOf(existingCourse?.subjectName ?: "") }
    var courseDescription by remember { mutableStateOf(existingCourse?.courseDescription ?: "") }
    var selectedImageUri by remember { mutableStateOf<Uri?>(null) }
    // UPDATED: was imageUrl, now courseImage to match model
    var courseImage by remember { mutableStateOf(existingCourse?.courseImage ?: "") }
    var isLoading by remember { mutableStateOf(false) }
    var isUploadingImage by remember { mutableStateOf(false) }
    val context = LocalContext.current
    val isEditMode = existingCourse != null

    val imagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            selectedImageUri = uri
            isUploadingImage = true
            viewModel.uploadImage(context, uri) { uploadedUrl ->
                isUploadingImage = false
                if (uploadedUrl != null) {
                    courseImage = uploadedUrl
                    Toast.makeText(context, "Image uploaded successfully", Toast.LENGTH_SHORT).show()
                } else {
                    Toast.makeText(context, "Image upload failed, try again", Toast.LENGTH_SHORT).show()
                    selectedImageUri = null
                }
            }
        }
    }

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
                .padding(20.dp)
                .verticalScroll(rememberScrollState()),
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

            // Image Picker Box
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .border(
                        width = 2.dp,
                        color = AcademiaPrimary.copy(alpha = 0.5f),
                        shape = RoundedCornerShape(12.dp)
                    )
                    .background(Color(0xFFF0F4FF))
                    .clickable(enabled = !isUploadingImage) {
                        imagePickerLauncher.launch("image/*")
                    },
                contentAlignment = Alignment.Center
            ) {
                when {
                    isUploadingImage -> {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            CircularProgressIndicator(color = AcademiaPrimary)
                            Spacer(modifier = Modifier.height(8.dp))
                            Text("Uploading image...", color = Color.Gray, fontSize = 13.sp)
                        }
                    }
                    // UPDATED: was existingImageUrl, now courseImage
                    courseImage.isNotBlank() -> {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .clip(RoundedCornerShape(12.dp))
                        ) {
                            AsyncImage(
                                model = ImageRequest.Builder(context)
                                    .data(courseImage)
                                    .crossfade(true)
                                    .build(),
                                contentDescription = "Course Image",
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Crop
                            )
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(Color.Black.copy(alpha = 0.25f)),
                                contentAlignment = Alignment.BottomCenter
                            ) {
                                Text(
                                    "Tap to change image",
                                    color = Color.White,
                                    fontSize = 12.sp,
                                    modifier = Modifier.padding(bottom = 10.dp)
                                )
                            }
                        }
                    }
                    else -> {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("📷", fontSize = 36.sp)
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                "Tap to add course image",
                                color = AcademiaPrimary,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Medium,
                                textAlign = TextAlign.Center
                            )
                            Text("(Optional)", color = Color.Gray, fontSize = 12.sp)
                        }
                    }
                }
            }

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
                    if (isUploadingImage) {
                        Toast.makeText(context, "Please wait for image to finish uploading", Toast.LENGTH_SHORT).show()
                        return@Button
                    }

                    isLoading = true
                    val date = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(Date())

                    if (isEditMode) {
                        // UPDATED: was imageUrl = existingImageUrl, now courseImage = courseImage
                        val updatedCourse = existingCourse!!.copy(
                            subjectName = subjectName.trim(),
                            courseDescription = courseDescription.trim(),
                            courseImage = courseImage
                        )
                        viewModel.updateCourse(existingCourse.courseId, updatedCourse) { success, msg ->
                            isLoading = false
                            Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                            if (success) onBack()
                        }
                    } else {
                        // UPDATED: was imageUrl = existingImageUrl, now courseImage = courseImage
                        val course = CourseModel(
                            courseId = UUID.randomUUID().toString(),
                            subjectName = subjectName.trim(),
                            courseDescription = courseDescription.trim(),
                            courseImage = courseImage,
                            date = date
                        )
                        viewModel.addCourse(course) { success, msg ->
                            isLoading = false
                            Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                            if (success) onBack()
                        }
                    }
                },
                enabled = !isLoading && !isUploadingImage,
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

            Spacer(modifier = Modifier.height(20.dp))
        }
    }
}