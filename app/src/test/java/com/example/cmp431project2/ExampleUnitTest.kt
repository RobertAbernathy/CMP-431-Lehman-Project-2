package com.example.cmp431project2

import android.content.Context
import androidx.activity.viewModels
import org.junit.Test
import kotlinx.coroutines.test.runTest
import androidx.test.core.app.ApplicationProvider
import com.example.cmp431project2.data.AppDatabase
import com.example.cmp431project2.data.Book
import com.example.cmp431project2.domain.BookRepository
import com.example.cmp431project2.data.BookDao
import org.junit.Assert.*
import org.junit.*
import com.example.cmp431project2.presentation.ItemViewModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import androidx.room.Room
import com.example.cmp431project2.data.InnerItem
import com.example.cmp431project2.domain.BookRepositoryImpl
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlin.getValue
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain


class FakeBookRepository() : BookRepository {
    private val _allBooks : MutableStateFlow<List<Book>> =
        MutableStateFlow(listOf())
    override val allBooks: Flow<List<Book>> = _allBooks
    override suspend fun insert(book: Book) {
        _allBooks.update {
            currentList->currentList.plus(book)
        }
    }

    override suspend fun update(book: Book) {
        _allBooks.value= _allBooks.value.map {
            item ->
            if (item.key == book.key) {
                book
            }
            else{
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

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    @Test
    fun addition_isCorrect() = runTest(testDispatcher) {
        val fakeRepo=FakeBookRepository()
        val viewModel = ItemViewModel(fakeRepo)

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
        Assert.assertTrue(viewModel.dataState.value[0].finishedReading)

        // Test default parameters
        viewModel.addBook(InnerItem(
            title = "Book 2",
            author = listOf("Person A"),
            key = "234"
        ))
        assertEquals("ERROR",
            viewModel.dataState.value[0].coverEditionKey)
        assertFalse(viewModel.dataState.value[0].finishedReading)


        // Test remove
        viewModel.removeBook(viewModel.dataState.value[0])
        assertTrue(viewModel.dataState.value.isEmpty())



    }
}