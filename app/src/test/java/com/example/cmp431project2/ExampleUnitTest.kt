package com.example.cmp431project2

import org.junit.Test
import kotlinx.coroutines.test.runTest
import com.example.cmp431project2.data.Book
import com.example.cmp431project2.domain.BookRepository
import org.junit.Assert.*
import org.junit.*
import com.example.cmp431project2.presentation.ItemViewModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import com.example.cmp431project2.data.InnerItem
import com.example.cmp431project2.data.NetworkUiState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestDispatcher
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain


class FakeBookRepository : BookRepository {
    private val _allBooks : MutableStateFlow<List<Book>> =
        MutableStateFlow(listOf())
    override val allBooks: Flow<List<Book>> = _allBooks
    override suspend fun insert(book: Book) {
        _allBooks.value= _allBooks.value.plus(book)

    }

    override suspend fun update(book: Book) {
        _allBooks.value = _allBooks.value.map { item ->
            if (item.key == book.key) {
                book
            } else {
                item
            }
        }

    }

    override suspend fun delete(book: Book) {
        _allBooks.value = _allBooks.value.filter { it.key!=book.key }
    }
}

class ExampleUnitTest {
    private val testDispatcher: TestDispatcher = StandardTestDispatcher()

    @OptIn(ExperimentalCoroutinesApi::class)
    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    @Test
    fun mainTest() = runTest(testDispatcher) {

        val fakeRepo=FakeBookRepository()
        val viewModel = ItemViewModel(fakeRepo)

        // Needed to test dataState because it uses ".stateIn"
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.dataState.collect {}
        }

        // Test initial state
        assertTrue(viewModel.dataState.value.isEmpty())

        // Test regular book
        viewModel.addBook(InnerItem(
            title = "Book 1",
            author = listOf("Person 1", "Person 2"),
            key = "123",
            coverEditionKey = "requires API",
            isAdded = false
        ))
        advanceUntilIdle()
        assertEquals("Book 1",
            viewModel.dataState.value[0].title)
        assertEquals("Person 1",
            viewModel.dataState.value[0].author)
        assertEquals("123",
            viewModel.dataState.value[0].key)
        assertEquals("requires API",
            viewModel.dataState.value[0].coverEditionKey)
        assertFalse(viewModel.dataState.value[0].finishedReading)

        // Test flipRead
        viewModel.flipReadBook(
            Book(
                key = "123",
                title = "Book 1",
                author = "Person 1",
                coverEditionKey = "requires API"
            )
        )
        advanceUntilIdle()
        assertTrue(viewModel.dataState.value[0].finishedReading)

        // Test default parameters
        viewModel.addBook(InnerItem(
            title = "Book 2",
            author = listOf("Person A"),
            key = "234"
        ))
        advanceUntilIdle()
        assertEquals("ERROR",
            viewModel.dataState.value[1].coverEditionKey)
        assertFalse(viewModel.dataState.value[1].finishedReading)


        // Test remove
        viewModel.removeBook(viewModel.dataState.value[0])
        advanceUntilIdle()
        assertEquals(1,viewModel.dataState.value.size)


        // Test default uiState
        assertTrue( viewModel.uiState.value is NetworkUiState.Idle )
    }
}