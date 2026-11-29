package com.example.cmp431project2.data

import android.content.Context
import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "books")
data class Book(
    @PrimaryKey
    val key: String,
    val title: String,
    @ColumnInfo(name = "author_name")
    val author: String,
    val coverEditionKey: String,
    val finishedReading: Boolean = false
)

@Dao
interface BookDao{
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBook(book: Book)

    @Update
    suspend fun updateBook(book: Book): Int // Returns updated row count

    @Delete
    suspend fun deleteBook(book: Book): Int // Returns deleted row count

    @Query("SELECT * FROM books")
    fun getAllBooksFlow(): Flow<List<Book>>
}

@Database(entities = [Book::class], version = 1, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun bookDao(): BookDao
    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null
        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "book_database"
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}