package com.example.cmp431project2.presentation

import com.example.cmp431project2.data.NetworkUiState
import com.example.cmp431project2.data.NetworkClient

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import java.io.IOException
import com.example.cmp431project2.domain.BookRepository
import com.example.cmp431project2.data.Book
import com.example.cmp431project2.data.InnerItem
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.SharingStarted
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.lifecycle.viewmodel.initializer

class ItemViewModel (private val repository: BookRepository) : ViewModel() {
    private val _uiState = MutableStateFlow<NetworkUiState>(NetworkUiState.Idle)
    val uiState: StateFlow<NetworkUiState> = _uiState

    private val _dataState : StateFlow<List<Book>> = repository.allBooks
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )
    val dataState: StateFlow<List<Book>> =_dataState





    fun addBook(inputBook: InnerItem) {
        viewModelScope.launch {
            repository.insert(
                Book(
                    key = inputBook.key,
                    title = inputBook.title,
                    author = inputBook.author[0],
                    coverEditionKey=inputBook.coverEditionKey,
                    finishedReading = false
                )
            )
        }
    }

    fun removeBook(inputBook: Book){
        viewModelScope.launch {
            repository.delete(inputBook)
        }
    }

    fun flipReadBook(inputBook: Book){
        viewModelScope.launch {
            repository.update(
                Book(
                    key = inputBook.key,
                    title = inputBook.title,
                    author = inputBook.author,
                    coverEditionKey=inputBook.coverEditionKey,
                    finishedReading = !inputBook.finishedReading
                )
            )
        }
    }

    fun loadSearch(input: String) {
        viewModelScope.launch {
            _uiState.value = NetworkUiState.Loading
            try {
                val results = NetworkClient.apiService.search(input)
                _uiState.value = NetworkUiState.Success(results)
            } catch (e: IOException) {
                _uiState.value = NetworkUiState.Error("Network failure. " +
                        "Check internet connection.")
            } catch (e: Exception) {
                _uiState.value = NetworkUiState.Error("Unexpected error occurred:" +
                        " ${e.localizedMessage}")
            }
        }
    }

    companion object {
        fun provideFactory(repository: BookRepository): ViewModelProvider.Factory
        = viewModelFactory {
            initializer {
                ItemViewModel(repository)
            }
        }
    }
}
