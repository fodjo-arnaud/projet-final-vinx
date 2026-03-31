package com.example.todoapp

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import com.example.todoapp.data.model.Task
import com.example.todoapp.data.model.TaskStatus
import com.example.todoapp.data.model.TaskType
import com.example.todoapp.data.repository.TaskRepository
import com.example.todoapp.ui.viewmodel.TaskListViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.*
import org.junit.*
import org.junit.runner.RunWith
import org.mockito.Mock
import org.mockito.Mockito.*
import org.mockito.junit.MockitoJUnitRunner
import org.mockito.kotlin.whenever

@ExperimentalCoroutinesApi
@RunWith(MockitoJUnitRunner::class)
class TaskListViewModelTest {

    @get:Rule
    val instantTaskExecutorRule = InstantTaskExecutorRule()

    @Mock
    private lateinit var repository: TaskRepository

    private lateinit var viewModel: TaskListViewModel
    private val testDispatcher = UnconfinedTestDispatcher()

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        viewModel = TaskListViewModel(repository)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `test load tasks`() = runTest {
        val tasks = listOf(
            Task(id = "1", title = "Task 1", description = "Description 1"),
            Task(id = "2", title = "Task 2", description = "Description 2")
        )

        whenever(repository.getAllTasks()).thenReturn(flowOf(tasks))

        // Trigger loading
        viewModel.loadTasks()

        // Verify
        val result = viewModel.tasks.value
        Assert.assertEquals(2, result.size)
        Assert.assertEquals("Task 1", result[0].title)
    }

    @Test
    fun `test delete task`() = runTest {
        val task = Task(id = "1", title = "Task to delete")

        viewModel.deleteTask(task)

        verify(repository, times(1)).deleteTask(task)
    }

    @Test
    fun `test search filter`() = runTest {
        val tasks = listOf(
            Task(id = "1", title = "Shopping", description = "Buy groceries"),
            Task(id = "2", title = "Work", description = "Complete project")
        )
        
        whenever(repository.getAllTasks()).thenReturn(flowOf(tasks))

        // Trigger loading
        viewModel.loadTasks()

        viewModel.updateSearchQuery("shop")

        val filtered = viewModel.getFilteredTasks()
        Assert.assertEquals(1, filtered.size)
        Assert.assertEquals("Shopping", filtered[0].title)
    }
}