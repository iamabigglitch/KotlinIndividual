package com.example.academia.viewmodel

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import com.example.academia.model.UserModel
import com.example.academia.repository.UserRepo
import com.google.firebase.auth.FirebaseUser
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.mockito.kotlin.any
import org.mockito.kotlin.doAnswer
import org.mockito.kotlin.doReturn
import org.mockito.kotlin.eq
import org.mockito.kotlin.mock
import org.mockito.kotlin.verify

class UserViewModelTest {

    @get:Rule
    val rule = InstantTaskExecutorRule()

    private val repo: UserRepo = mock()
    private val viewModel = UserViewModel(repo)

    // ── login ─────────────────────────────────────────────────────────────────

    @Test
    fun login_success_test() {
        val email = "test@gmail.com"
        val password = "123456"

        doAnswer { invocation ->
            val callback = invocation.getArgument<(Boolean, String) -> Unit>(2)
            callback(true, "Login Successful")
            null
        }.`when`(repo).login(eq(email), eq(password), any())

        var successResult = false
        var messageResult = ""

        viewModel.login(email, password) { success, msg ->
            successResult = success
            messageResult = msg
        }

        assertTrue(successResult)
        assertEquals("Login Successful", messageResult)
        verify(repo).login(eq(email), eq(password), any())
    }

    @Test
    fun login_failure_test() {
        val email = "wrong@gmail.com"
        val password = "wrongpass"

        doAnswer { invocation ->
            val callback = invocation.getArgument<(Boolean, String) -> Unit>(2)
            callback(false, "Invalid credentials")
            null
        }.`when`(repo).login(eq(email), eq(password), any())

        var successResult = true
        var messageResult = ""

        viewModel.login(email, password) { success, msg ->
            successResult = success
            messageResult = msg
        }

        assertTrue(!successResult)
        assertEquals("Invalid credentials", messageResult)
        verify(repo).login(eq(email), eq(password), any())
    }

    // ── register ──────────────────────────────────────────────────────────────

    @Test
    fun register_success_test() {
        val email = "newuser@gmail.com"
        val password = "123456"

        doAnswer { invocation ->
            val callback = invocation.getArgument<(Boolean, String, String) -> Unit>(2)
            callback(true, "Registration Successful", "uid_123")
            null
        }.`when`(repo).register(eq(email), eq(password), any())

        var successResult = false
        var messageResult = ""
        var uidResult = ""

        viewModel.register(email, password) { success, msg, uid ->
            successResult = success
            messageResult = msg
            uidResult = uid
        }

        assertTrue(successResult)
        assertEquals("Registration Successful", messageResult)
        assertEquals("uid_123", uidResult)
        verify(repo).register(eq(email), eq(password), any())
    }

    @Test
    fun register_failure_test() {
        val email = "existing@gmail.com"
        val password = "123456"

        doAnswer { invocation ->
            val callback = invocation.getArgument<(Boolean, String, String) -> Unit>(2)
            callback(false, "Email already in use", "")
            null
        }.`when`(repo).register(eq(email), eq(password), any())

        var successResult = true
        var messageResult = ""

        viewModel.register(email, password) { success, msg, _ ->
            successResult = success
            messageResult = msg
        }

        assertTrue(!successResult)
        assertEquals("Email already in use", messageResult)
        verify(repo).register(eq(email), eq(password), any())
    }

    // ── addUserToDatabase ─────────────────────────────────────────────────────

    @Test
    fun addUserToDatabase_success_test() {
        val userId = "uid_123"
        val user = UserModel(
            userId = userId,
            username = "TestUser",
            email = "test@gmail.com",
            dob = "01/01/2000",
            role = "student"
        )

        doAnswer { invocation ->
            val callback = invocation.getArgument<(Boolean, String) -> Unit>(2)
            callback(true, "User added successfully")
            null
        }.`when`(repo).addUserToDatabase(eq(userId), eq(user), any())

        var successResult = false
        var messageResult = ""

        viewModel.addUserToDatabase(userId, user) { success, msg ->
            successResult = success
            messageResult = msg
        }

        assertTrue(successResult)
        assertEquals("User added successfully", messageResult)
        verify(repo).addUserToDatabase(eq(userId), eq(user), any())
    }

    @Test
    fun addUserToDatabase_failure_test() {
        val userId = "uid_123"
        val user = UserModel(
            userId = userId,
            username = "TestUser",
            email = "test@gmail.com",
            dob = "01/01/2000",
            role = "student"
        )

        doAnswer { invocation ->
            val callback = invocation.getArgument<(Boolean, String) -> Unit>(2)
            callback(false, "Failed to add user")
            null
        }.`when`(repo).addUserToDatabase(eq(userId), eq(user), any())

        var successResult = true
        var messageResult = ""

        viewModel.addUserToDatabase(userId, user) { success, msg ->
            successResult = success
            messageResult = msg
        }

        assertTrue(!successResult)
        assertEquals("Failed to add user", messageResult)
        verify(repo).addUserToDatabase(eq(userId), eq(user), any())
    }

    // ── updateProfile ─────────────────────────────────────────────────────────

    @Test
    fun updateProfile_success_test() {
        val userId = "uid_123"
        val user = UserModel(
            userId = userId,
            username = "UpdatedUser",
            email = "test@gmail.com",
            dob = "01/01/2000",
            role = "student"
        )

        doAnswer { invocation ->
            val callback = invocation.getArgument<(Boolean, String) -> Unit>(2)
            callback(true, "Profile updated successfully")
            null
        }.`when`(repo).updateProfile(eq(userId), eq(user), any())

        var successResult = false
        var messageResult = ""

        viewModel.updateProfile(userId, user) { success, msg ->
            successResult = success
            messageResult = msg
        }

        assertTrue(successResult)
        assertEquals("Profile updated successfully", messageResult)
        verify(repo).updateProfile(eq(userId), eq(user), any())
    }

    @Test
    fun updateProfile_failure_test() {
        val userId = "uid_123"
        val user = UserModel(
            userId = userId,
            username = "UpdatedUser",
            email = "test@gmail.com",
            dob = "01/01/2000",
            role = "student"
        )

        doAnswer { invocation ->
            val callback = invocation.getArgument<(Boolean, String) -> Unit>(2)
            callback(false, "Update failed")
            null
        }.`when`(repo).updateProfile(eq(userId), eq(user), any())

        var successResult = true
        var messageResult = ""

        viewModel.updateProfile(userId, user) { success, msg ->
            successResult = success
            messageResult = msg
        }

        assertTrue(!successResult)
        assertEquals("Update failed", messageResult)
        verify(repo).updateProfile(eq(userId), eq(user), any())
    }

    // ── deleteAccount ─────────────────────────────────────────────────────────

    @Test
    fun deleteAccount_success_test() {
        val userId = "uid_123"

        doAnswer { invocation ->
            val callback = invocation.getArgument<(Boolean, String) -> Unit>(1)
            callback(true, "Account deleted successfully")
            null
        }.`when`(repo).deleteAccount(eq(userId), any())

        var successResult = false
        var messageResult = ""

        viewModel.deleteAccount(userId) { success, msg ->
            successResult = success
            messageResult = msg
        }

        assertTrue(successResult)
        assertEquals("Account deleted successfully", messageResult)
        verify(repo).deleteAccount(eq(userId), any())
    }

    @Test
    fun deleteAccount_failure_test() {
        val userId = "uid_123"

        doAnswer { invocation ->
            val callback = invocation.getArgument<(Boolean, String) -> Unit>(1)
            callback(false, "Delete failed")
            null
        }.`when`(repo).deleteAccount(eq(userId), any())

        var successResult = true
        var messageResult = ""

        viewModel.deleteAccount(userId) { success, msg ->
            successResult = success
            messageResult = msg
        }

        assertTrue(!successResult)
        assertEquals("Delete failed", messageResult)
        verify(repo).deleteAccount(eq(userId), any())
    }

    // ── getUserById ───────────────────────────────────────────────────────────

    @Test
    fun getUserById_success_updates_stateflow_test() {
        val userId = "uid_123"
        val user = UserModel(
            userId = userId,
            username = "TestUser",
            email = "test@gmail.com",
            dob = "01/01/2000",
            role = "student"
        )

        doAnswer { invocation ->
            val callback = invocation.getArgument<(Boolean, String, UserModel?) -> Unit>(1)
            callback(true, "User found", user)
            null
        }.`when`(repo).getUserById(eq(userId), any())

        viewModel.getUserById(userId)

        assertEquals(user, viewModel.user.value)
        verify(repo).getUserById(eq(userId), any())
    }

    @Test
    fun getUserById_failure_sets_null_test() {
        val userId = "uid_999"

        doAnswer { invocation ->
            val callback = invocation.getArgument<(Boolean, String, UserModel?) -> Unit>(1)
            callback(false, "User not found", null)
            null
        }.`when`(repo).getUserById(eq(userId), any())

        viewModel.getUserById(userId)

        assertNull(viewModel.user.value)
        verify(repo).getUserById(eq(userId), any())
    }

    // ── getAllUsers ───────────────────────────────────────────────────────────

    @Test
    fun getAllUsers_success_updates_stateflow_test() {
        val userList = listOf(
            UserModel("uid_1", "User One", "one@gmail.com", "01/01/2000", "student"),
            UserModel("uid_2", "User Two", "two@gmail.com", "02/02/2000", "teacher")
        )

        doAnswer { invocation ->
            val callback = invocation.getArgument<(Boolean, String, List<UserModel>?) -> Unit>(0)
            callback(true, "Users fetched", userList)
            null
        }.`when`(repo).getAllUser(any())

        viewModel.getAllUsers()

        assertEquals(userList, viewModel.allUsers.value)
        verify(repo).getAllUser(any())
    }

    @Test
    fun getAllUsers_failure_sets_empty_list_test() {
        doAnswer { invocation ->
            val callback = invocation.getArgument<(Boolean, String, List<UserModel>?) -> Unit>(0)
            callback(false, "Error fetching users", null)
            null
        }.`when`(repo).getAllUser(any())

        viewModel.getAllUsers()

        assertEquals(emptyList<UserModel>(), viewModel.allUsers.value)
        verify(repo).getAllUser(any())
    }

    // ── getCurrentUser ────────────────────────────────────────────────────────

    @Test
    fun getCurrentUser_returns_firebaseUser_test() {
        val firebaseUser: FirebaseUser = mock()
        doReturn(firebaseUser).`when`(repo).getCurrentUser()

        val result = viewModel.getCurrentUser()

        assertEquals(firebaseUser, result)
        verify(repo).getCurrentUser()
    }

    @Test
    fun getCurrentUser_returns_null_when_not_logged_in_test() {
        doReturn(null).`when`(repo).getCurrentUser()

        val result = viewModel.getCurrentUser()

        assertNull(result)
        verify(repo).getCurrentUser()
    }

    // ── logOut ────────────────────────────────────────────────────────────────

    @Test
    fun logOut_success_clears_user_stateflow_test() {
        doAnswer { invocation ->
            val callback = invocation.getArgument<(Boolean, String, UserModel?) -> Unit>(1)
            callback(true, "User found", UserModel("uid_123", "TestUser", "test@gmail.com", "01/01/2000", "student"))
            null
        }.`when`(repo).getUserById(eq("uid_123"), any())
        viewModel.getUserById("uid_123")

        doAnswer { invocation ->
            val callback = invocation.getArgument<(Boolean, String) -> Unit>(0)
            callback(true, "Logged out successfully")
            null
        }.`when`(repo).logOut(any())

        var successResult = false
        var messageResult = ""

        viewModel.logOut { success, msg ->
            successResult = success
            messageResult = msg
        }

        assertTrue(successResult)
        assertEquals("Logged out successfully", messageResult)
        assertNull(viewModel.user.value)
        verify(repo).logOut(any())
    }

    @Test
    fun logOut_failure_test() {
        doAnswer { invocation ->
            val callback = invocation.getArgument<(Boolean, String) -> Unit>(0)
            callback(false, "Logout failed")
            null
        }.`when`(repo).logOut(any())

        var successResult = true
        var messageResult = ""

        viewModel.logOut { success, msg ->
            successResult = success
            messageResult = msg
        }

        assertTrue(!successResult)
        assertEquals("Logout failed", messageResult)
        verify(repo).logOut(any())
    }
}