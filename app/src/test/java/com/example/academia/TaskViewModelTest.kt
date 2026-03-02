package com.example.academia.viewmodel

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import com.example.academia.model.TaskModel
import com.example.academia.repository.TaskRepo
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.mockito.kotlin.any
import org.mockito.kotlin.doAnswer
import org.mockito.kotlin.eq
import org.mockito.kotlin.mock
import org.mockito.kotlin.verify

class TaskViewModelTest {

    @get:Rule
    val rule = InstantTaskExecutorRule()

    private val repo: TaskRepo = mock()
    private val viewModel = TaskViewModel(repo)

    // ── addTask ───────────────────────────────────────────────────────────────

    @Test
    fun addTask_success_test() {
        val task = TaskModel(
            taskId = "1",
            title = "Complete Assignment",
            description = "Finish math homework",
            dueDate = "01/01/2025"
        )

        doAnswer { invocation ->
            val callback = invocation.getArgument<(Boolean, String) -> Unit>(1)
            callback(true, "Added successfully")
            null
        }.`when`(repo).addTask(eq(task), any())

        // Mock getAllTasks called after successful add
        doAnswer { invocation ->
            val callback = invocation.getArgument<(Boolean, String, List<TaskModel>?) -> Unit>(0)
            callback(true, "Fetched successfully", listOf(task))
            null
        }.`when`(repo).getAllTasks(any())

        var successResult = false
        var messageResult = ""

        viewModel.addTask(task) { success, msg ->
            successResult = success
            messageResult = msg
        }

        assertTrue(successResult)
        assertEquals("Added successfully", messageResult)
        verify(repo).addTask(eq(task), any())
    }

    @Test
    fun addTask_failure_test() {
        val task = TaskModel(
            taskId = "1",
            title = "Complete Assignment",
            description = "Finish math homework",
            dueDate = "01/01/2025"
        )

        doAnswer { invocation ->
            val callback = invocation.getArgument<(Boolean, String) -> Unit>(1)
            callback(false, "Failed to add task")
            null
        }.`when`(repo).addTask(eq(task), any())

        var successResult = true
        var messageResult = ""

        viewModel.addTask(task) { success, msg ->
            successResult = success
            messageResult = msg
        }

        assertTrue(!successResult)
        assertEquals("Failed to add task", messageResult)
        verify(repo).addTask(eq(task), any())
    }

    // ── getAllTasks ────────────────────────────────────────────────────────────

    @Test
    fun getAllTasks_success_updates_stateflow_test() {
        val taskList = listOf(
            TaskModel("1", "Assignment", "Math homework", "01/01/2025"),
            TaskModel("2", "Project", "Science project", "02/01/2025")
        )

        doAnswer { invocation ->
            val callback = invocation.getArgument<(Boolean, String, List<TaskModel>?) -> Unit>(0)
            callback(true, "Fetched successfully", taskList)
            null
        }.`when`(repo).getAllTasks(any())

        viewModel.getAllTasks()

        assertEquals(taskList, viewModel.taskList.value)
        verify(repo).getAllTasks(any())
    }

    @Test
    fun getAllTasks_failure_sets_empty_list_test() {
        doAnswer { invocation ->
            val callback = invocation.getArgument<(Boolean, String, List<TaskModel>?) -> Unit>(0)
            callback(false, "Error fetching tasks", null)
            null
        }.`when`(repo).getAllTasks(any())

        viewModel.getAllTasks()

        assertEquals(emptyList<TaskModel>(), viewModel.taskList.value)
        verify(repo).getAllTasks(any())
    }

    // ── updateTask ────────────────────────────────────────────────────────────

    @Test
    fun updateTask_success_updates_stateflow_test() {
        val original = TaskModel("1", "Assignment", "Old description", "01/01/2025")
        val updated = TaskModel("1", "Assignment", "New description", "01/01/2025")

        // Pre-populate the list
        doAnswer { invocation ->
            val callback = invocation.getArgument<(Boolean, String, List<TaskModel>?) -> Unit>(0)
            callback(true, "Fetched successfully", listOf(original))
            null
        }.`when`(repo).getAllTasks(any())
        viewModel.getAllTasks()

        doAnswer { invocation ->
            val callback = invocation.getArgument<(Boolean, String) -> Unit>(2)
            callback(true, "Updated successfully")
            null
        }.`when`(repo).updateTask(eq("1"), eq(updated), any())

        var successResult = false
        var messageResult = ""

        viewModel.updateTask("1", updated) { success, msg ->
            successResult = success
            messageResult = msg
        }

        assertTrue(successResult)
        assertEquals("Updated successfully", messageResult)
        assertEquals(updated, viewModel.taskList.value.find { it.taskId == "1" })
        verify(repo).updateTask(eq("1"), eq(updated), any())
    }

    @Test
    fun updateTask_failure_test() {
        val task = TaskModel("1", "Assignment", "Description", "01/01/2025")

        doAnswer { invocation ->
            val callback = invocation.getArgument<(Boolean, String) -> Unit>(2)
            callback(false, "Update failed")
            null
        }.`when`(repo).updateTask(eq("1"), eq(task), any())

        var successResult = true
        var messageResult = ""

        viewModel.updateTask("1", task) { success, msg ->
            successResult = success
            messageResult = msg
        }

        assertTrue(!successResult)
        assertEquals("Update failed", messageResult)
        verify(repo).updateTask(eq("1"), eq(task), any())
    }

    // ── deleteTask ────────────────────────────────────────────────────────────

    @Test
    fun deleteTask_success_removes_from_stateflow_test() {
        val task = TaskModel("1", "Assignment", "Description", "01/01/2025")

        // Pre-populate the list
        doAnswer { invocation ->
            val callback = invocation.getArgument<(Boolean, String, List<TaskModel>?) -> Unit>(0)
            callback(true, "Fetched successfully", listOf(task))
            null
        }.`when`(repo).getAllTasks(any())
        viewModel.getAllTasks()

        doAnswer { invocation ->
            val callback = invocation.getArgument<(Boolean, String) -> Unit>(1)
            callback(true, "Deleted successfully")
            null
        }.`when`(repo).deleteTask(eq("1"), any())

        var successResult = false
        var messageResult = ""

        viewModel.deleteTask("1") { success, msg ->
            successResult = success
            messageResult = msg
        }

        assertTrue(successResult)
        assertEquals("Deleted successfully", messageResult)
        assertTrue(viewModel.taskList.value.none { it.taskId == "1" })
        verify(repo).deleteTask(eq("1"), any())
    }

    @Test
    fun deleteTask_failure_test() {
        doAnswer { invocation ->
            val callback = invocation.getArgument<(Boolean, String) -> Unit>(1)
            callback(false, "Delete failed")
            null
        }.`when`(repo).deleteTask(eq("1"), any())

        var successResult = true
        var messageResult = ""

        viewModel.deleteTask("1") { success, msg ->
            successResult = success
            messageResult = msg
        }

        assertTrue(!successResult)
        assertEquals("Delete failed", messageResult)
        verify(repo).deleteTask(eq("1"), any())
    }
}