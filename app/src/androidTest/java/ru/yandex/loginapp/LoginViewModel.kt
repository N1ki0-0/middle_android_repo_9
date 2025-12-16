@file:OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)

package ru.yandex.loginapp

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

class LoginViewModelTest {

    private lateinit var viewModel: LoginViewModel
    private val testDispatcher: TestDispatcher = StandardTestDispatcher()

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        viewModel = LoginViewModel()
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun login_emptyFields_setsEmptyFieldsError() = runTest {
        viewModel.login(email = "", password = "")

        testDispatcher.scheduler.runCurrent()

        assertEquals(LoginScreenState.EmptyFieldsError, viewModel.state.value)
    }

    @Test
    fun login_invalidEmail_setsEmailValidationError() = runTest {
        viewModel.login(email = "abrakadabra", password = "123456")

        testDispatcher.scheduler.runCurrent()

        assertEquals(LoginScreenState.EmailValidationError, viewModel.state.value)
    }

    @Test
    fun login_validData_setsLoading() = runTest {
        viewModel.login(email = "test@example.com", password = "123456")

        testDispatcher.scheduler.runCurrent()

        assertEquals(LoginScreenState.Loading, viewModel.state.value)
    }

    @Test
    fun login_validData_setsLoadingThenSuccess() = runTest {
        viewModel.login(email = "test@example.com", password = "123456")

        testDispatcher.scheduler.runCurrent()
        assertEquals(LoginScreenState.Loading, viewModel.state.value)

        testDispatcher.scheduler.advanceTimeBy(3_000)
        testDispatcher.scheduler.runCurrent()

        assertEquals(LoginScreenState.Success, viewModel.state.value)
    }
}