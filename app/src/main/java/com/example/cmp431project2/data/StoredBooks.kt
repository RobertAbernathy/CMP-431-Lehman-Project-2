package com.example.cmp431project2.data

import androidx.room.*

@Entity(tableName = "book")
data class Book(
    @PrimaryKey(autoGenerate = true)
    val key: String,
    val title: String,
    @ColumnInfo(name = "author_name")
    val author: String,
    @Ignore
    val finishedReading: Boolean = false
)
