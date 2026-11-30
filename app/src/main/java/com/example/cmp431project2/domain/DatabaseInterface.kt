package com.example.cmp431project2.domain

import androidx.room.*
import com.example.cmp431project2.data.Book
import com.example.cmp431project2.data.BookDao
import com.example.cmp431project2.data.AppDatabase
import kotlinx.coroutines.flow.Flow

interface BookRepository {
    val allBooks: Flow<List<Book>>
    suspend fun insert(book: Book)
    suspend fun update(book: Book)
    suspend fun delete(book: Book)
}
class BookRepositoryImpl(private val bookDao: BookDao) : BookRepository {
    override val allBooks: Flow<List<Book>> = bookDao.getAllBooksFlow()
    override suspend fun insert(book: Book) {
        bookDao.insertBook(book)
    }
    override suspend fun update(book: Book) {
        bookDao.updateBook(book)
    }
    override suspend fun delete(book: Book) {
        bookDao.deleteBook(book)
    }
}