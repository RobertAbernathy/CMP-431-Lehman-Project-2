package com.example.cmp431project2.data
//import androidx.room.Query
import androidx.room.Ignore
import kotlinx.serialization.Serializable
import kotlinx.serialization.SerialName
import com.jakewharton.retrofit2.converter.kotlinx.serialization.asConverterFactory
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.serialization.EncodeDefault
import kotlinx.serialization.ExperimentalSerializationApi
import okhttp3.MediaType.Companion.toMediaType
import retrofit2.Retrofit
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query
import kotlinx.serialization.json.Json
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update

val configuredJson = Json {
    ignoreUnknownKeys = true
    coerceInputValues = true
}


interface ApiService {
    @GET("search.json")
    suspend fun search(
        @Query("q") searchInput: String
    ): OuterItem
}

object NetworkClient {
    private const val BASE_URL = "https://openlibrary.org/"
    private val converter = configuredJson.asConverterFactory(
        "application/json".toMediaType()
    )
    private val retrofit = Retrofit.Builder()
        .baseUrl(BASE_URL)
        .addConverterFactory(converter)
        .build()
    val apiService: ApiService by lazy {
        retrofit.create(ApiService::class.java)
    }
}

@OptIn(ExperimentalSerializationApi::class)
@Serializable
data class InnerItem(
    @SerialName("title")
    val title: String,
    @SerialName("author_name")
    @EncodeDefault
    val author: List<String> = listOf("(Unknown Author)"),
    @SerialName("key")
    val key: String,
    @EncodeDefault
    @SerialName("cover_edition_key")
    val coverEditionKey: String="ERROR",
    @Ignore
    val isAdded: Boolean = false
)

@Serializable
data class OuterItem(
    @SerialName("docs")
    val docs: List<InnerItem>
)

sealed interface NetworkUiState {
    object Idle : NetworkUiState
    object Loading : NetworkUiState
    data class Success(val data: OuterItem) : NetworkUiState{
        val _holdDocs= MutableStateFlow<List<InnerItem>>(data.docs)
        val holdDocs : StateFlow<List<InnerItem>> = _holdDocs.asStateFlow()
        fun setAdded(inKey:String){
            _holdDocs.update {
                currentList ->
                currentList.map {
                    item ->
                    if (item.key == inKey) {
                        item.copy(isAdded = true)
                    }
                    else{
                        item
                    }
                }
            }
        }
    }
    data class Error(val message: String) : NetworkUiState

}