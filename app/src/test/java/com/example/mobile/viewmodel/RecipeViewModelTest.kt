package com.example.trial2.viewmodel

import com.example.trial2.data.RecipeRepository
import com.example.trial2.data.User
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test
import org.mockito.kotlin.any
import org.mockito.kotlin.mock
import org.mockito.kotlin.whenever

@ExperimentalCoroutinesApi
class RecipeViewModelTest {

    private lateinit var viewModel: RecipeViewModel
    private lateinit var repository: RecipeRepository
    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        repository = mock()
        // Tell the mock repository how to handle getRecipes() for any user ID
        whenever(repository.getRecipes(any())).thenReturn(flowOf(emptyList()))
        viewModel = RecipeViewModel(repository)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `login with correct credentials should be successful`() = runTest {
        // Given
        val username = "testuser"
        val passwordHash = "password123"
        val user = User(userId = 1, username = username, passwordHash = passwordHash)
        whenever(repository.getUserByUsername(username)).thenReturn(user)

        // When
        var loginResult = false
        viewModel.login(username, passwordHash) { success ->
            loginResult = success
        }
        testDispatcher.scheduler.advanceUntilIdle() // Ensure all coroutines complete

        // Then
        assertEquals(true, loginResult)
        assertNotNull(viewModel.currentUser.value)
        assertEquals(username, viewModel.currentUser.value?.username)
    }

    @Test
    fun `login with incorrect credentials should fail`() = runTest {
        // Given
        val username = "testuser"
        val correctPasswordHash = "password123"
        val incorrectPasswordHash = "wrongpassword"
        val user = User(userId = 1, username = username, passwordHash = correctPasswordHash)
        whenever(repository.getUserByUsername(username)).thenReturn(user)

        // When
        var loginResult = true
        viewModel.login(username, incorrectPasswordHash) { success ->
            loginResult = success
        }
        testDispatcher.scheduler.advanceUntilIdle()

        // Then
        assertEquals(false, loginResult)
        assertNull(viewModel.currentUser.value)
    }

    @Test
    fun `register with a new username should be successful`() = runTest {
        // Given
        val username = "newuser"
        val passwordHash = "password123"
        val newUser = User(userId = 2, username = username, passwordHash = passwordHash)
        whenever(repository.getUserByUsername(username)).thenReturn(null) // User doesn't exist
            .thenReturn(newUser) // Return the new user after registration

        // When
        var registerResult = false
        viewModel.register(username, passwordHash) { success ->
            registerResult = success
        }
        testDispatcher.scheduler.advanceUntilIdle()

        // Then
        assertEquals(true, registerResult)
    }

    @Test
    fun `register with an existing username should fail`() = runTest {
        // Given
        val username = "existinguser"
        val passwordHash = "password123"
        val existingUser = User(userId = 1, username = username, passwordHash = passwordHash)
        whenever(repository.getUserByUsername(username)).thenReturn(existingUser)

        // When
        var registerResult = true
        viewModel.register(username, passwordHash) { success ->
            registerResult = success
        }
        testDispatcher.scheduler.advanceUntilIdle()

        // Then
        assertEquals(false, registerResult)
    }
}
