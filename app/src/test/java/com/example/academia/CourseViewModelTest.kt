package com.example.academia.viewmodel

import android.content.Context
import android.net.Uri
import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import com.example.academia.model.CourseModel
import com.example.academia.repository.CourseRepo
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.mockito.kotlin.any
import org.mockito.kotlin.doAnswer
import org.mockito.kotlin.eq
import org.mockito.kotlin.mock
import org.mockito.kotlin.verify

class CourseViewModelTest {

    @get:Rule
    val rule = InstantTaskExecutorRule()

    private val repo: CourseRepo = mock()
    private val viewModel = CourseViewModel(repo)



    @Test
    fun addCourse_success_test() {
        val course = CourseModel(
            courseId = "1",
            subjectName = "Mathematics",
            courseDescription = "Advanced Math course",
            courseImage = "",
            date = "01/01/2025"
        )

        doAnswer { invocation ->
            val callback = invocation.getArgument<(Boolean, String) -> Unit>(1)
            callback(true, "Added successfully")
            null
        }.`when`(repo).addCourse(eq(course), any())

        // Also mock getAllCourses which is called after successful add
        doAnswer { invocation ->
            val callback = invocation.getArgument<(Boolean, String, List<CourseModel>?) -> Unit>(0)
            callback(true, "Fetched successfully", listOf(course))
            null
        }.`when`(repo).getAllCourses(any())

        var successResult = false
        var messageResult = ""

        viewModel.addCourse(course) { success, msg ->
            successResult = success
            messageResult = msg
        }

        assertTrue(successResult)
        assertEquals("Added successfully", messageResult)
        verify(repo).addCourse(eq(course), any())
    }

    @Test
    fun addCourse_failure_test() {
        val course = CourseModel(
            courseId = "1",
            subjectName = "Mathematics",
            courseDescription = "Advanced Math course",
            courseImage = "",
            date = "01/01/2025"
        )

        doAnswer { invocation ->
            val callback = invocation.getArgument<(Boolean, String) -> Unit>(1)
            callback(false, "Failed to add course")
            null
        }.`when`(repo).addCourse(eq(course), any())

        var successResult = true
        var messageResult = ""

        viewModel.addCourse(course) { success, msg ->
            successResult = success
            messageResult = msg
        }

        assertTrue(!successResult)
        assertEquals("Failed to add course", messageResult)
        verify(repo).addCourse(eq(course), any())
    }

    // ── getAllCourses ──────────────────────────────────────────────────────────

    @Test
    fun getAllCourses_success_updates_stateflow_test() {
        val courseList = listOf(
            CourseModel("1", "Mathematics", "Advanced Math", "", "01/01/2025"),
            CourseModel("2", "Physics", "Basic Physics", "", "01/01/2025")
        )

        doAnswer { invocation ->
            val callback = invocation.getArgument<(Boolean, String, List<CourseModel>?) -> Unit>(0)
            callback(true, "Fetched successfully", courseList)
            null
        }.`when`(repo).getAllCourses(any())

        viewModel.getAllCourses()

        assertEquals(courseList, viewModel.courseList.value)
        verify(repo).getAllCourses(any())
    }

    @Test
    fun getAllCourses_failure_sets_empty_list_test() {
        doAnswer { invocation ->
            val callback = invocation.getArgument<(Boolean, String, List<CourseModel>?) -> Unit>(0)
            callback(false, "Error fetching courses", null)
            null
        }.`when`(repo).getAllCourses(any())

        viewModel.getAllCourses()

        assertEquals(emptyList<CourseModel>(), viewModel.courseList.value)
        verify(repo).getAllCourses(any())
    }

    // ── updateCourse ──────────────────────────────────────────────────────────

    @Test
    fun updateCourse_success_updates_stateflow_test() {
        val original = CourseModel("1", "Mathematics", "Old description", "", "01/01/2025")
        val updated = CourseModel("1", "Mathematics", "New description", "", "01/01/2025")

        // Pre-populate the list
        doAnswer { invocation ->
            val callback = invocation.getArgument<(Boolean, String, List<CourseModel>?) -> Unit>(0)
            callback(true, "Fetched successfully", listOf(original))
            null
        }.`when`(repo).getAllCourses(any())
        viewModel.getAllCourses()

        doAnswer { invocation ->
            val callback = invocation.getArgument<(Boolean, String) -> Unit>(2)
            callback(true, "Updated successfully")
            null
        }.`when`(repo).updateCourse(eq("1"), eq(updated), any())

        var successResult = false
        var messageResult = ""

        viewModel.updateCourse("1", updated) { success, msg ->
            successResult = success
            messageResult = msg
        }

        assertTrue(successResult)
        assertEquals("Updated successfully", messageResult)
        assertEquals(updated, viewModel.courseList.value.find { it.courseId == "1" })
        verify(repo).updateCourse(eq("1"), eq(updated), any())
    }

    @Test
    fun updateCourse_failure_test() {
        val course = CourseModel("1", "Mathematics", "Description", "", "01/01/2025")

        doAnswer { invocation ->
            val callback = invocation.getArgument<(Boolean, String) -> Unit>(2)
            callback(false, "Update failed")
            null
        }.`when`(repo).updateCourse(eq("1"), eq(course), any())

        var successResult = true
        var messageResult = ""

        viewModel.updateCourse("1", course) { success, msg ->
            successResult = success
            messageResult = msg
        }

        assertTrue(!successResult)
        assertEquals("Update failed", messageResult)
        verify(repo).updateCourse(eq("1"), eq(course), any())
    }

    // ── deleteCourse ──────────────────────────────────────────────────────────

    @Test
    fun deleteCourse_success_removes_from_stateflow_test() {
        val course = CourseModel("1", "Mathematics", "Description", "", "01/01/2025")

        // Pre-populate the list
        doAnswer { invocation ->
            val callback = invocation.getArgument<(Boolean, String, List<CourseModel>?) -> Unit>(0)
            callback(true, "Fetched successfully", listOf(course))
            null
        }.`when`(repo).getAllCourses(any())
        viewModel.getAllCourses()

        doAnswer { invocation ->
            val callback = invocation.getArgument<(Boolean, String) -> Unit>(1)
            callback(true, "Deleted successfully")
            null
        }.`when`(repo).deleteCourse(eq("1"), any())

        var successResult = false
        var messageResult = ""

        viewModel.deleteCourse("1") { success, msg ->
            successResult = success
            messageResult = msg
        }

        assertTrue(successResult)
        assertEquals("Deleted successfully", messageResult)
        assertTrue(viewModel.courseList.value.none { it.courseId == "1" })
        verify(repo).deleteCourse(eq("1"), any())
    }

    @Test
    fun deleteCourse_failure_test() {
        doAnswer { invocation ->
            val callback = invocation.getArgument<(Boolean, String) -> Unit>(1)
            callback(false, "Delete failed")
            null
        }.`when`(repo).deleteCourse(eq("1"), any())

        var successResult = true
        var messageResult = ""

        viewModel.deleteCourse("1") { success, msg ->
            successResult = success
            messageResult = msg
        }

        assertTrue(!successResult)
        assertEquals("Delete failed", messageResult)
        verify(repo).deleteCourse(eq("1"), any())
    }

    // ── uploadImage ───────────────────────────────────────────────────────────

    @Test
    fun uploadImage_success_returns_url_test() {
        val context: Context = mock()
        val imageUri: Uri = mock()
        val imageUrl = "https://cloudinary.com/course_image.jpg"

        doAnswer { invocation ->
            val callback = invocation.getArgument<(String?) -> Unit>(2)
            callback(imageUrl)
            null
        }.`when`(repo).uploadImage(eq(context), eq(imageUri), any())

        var resultUrl: String? = null

        viewModel.uploadImage(context, imageUri) { url ->
            resultUrl = url
        }

        assertEquals(imageUrl, resultUrl)
        verify(repo).uploadImage(eq(context), eq(imageUri), any())
    }

    @Test
    fun uploadImage_failure_returns_null_test() {
        val context: Context = mock()
        val imageUri: Uri = mock()

        doAnswer { invocation ->
            val callback = invocation.getArgument<(String?) -> Unit>(2)
            callback(null)
            null
        }.`when`(repo).uploadImage(eq(context), eq(imageUri), any())

        var resultUrl: String? = "should_be_null"

        viewModel.uploadImage(context, imageUri) { url ->
            resultUrl = url
        }

        assertNull(resultUrl)
        verify(repo).uploadImage(eq(context), eq(imageUri), any())
    }
}