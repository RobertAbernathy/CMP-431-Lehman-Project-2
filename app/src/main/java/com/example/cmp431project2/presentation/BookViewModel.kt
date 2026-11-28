package com.example.cmp431project2.presentation

import com.example.cmp431project2.data.NetworkUiState
import com.example.cmp431project2.data.NetworkClient

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import java.io.IOException

class ItemViewModel : ViewModel() {
    private val _uiState = MutableStateFlow<NetworkUiState>(NetworkUiState.Loading)
    val uiState: StateFlow<NetworkUiState> = _uiState

    fun loadItems(input: String) {
        viewModelScope.launch {
            _uiState.value = NetworkUiState.Loading
            try {
                val results = NetworkClient.apiService.getItem(input)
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
}
