package com.example.cmp431project2.data
import kotlinx.serialization.Serializable
import kotlinx.serialization.SerialName
import com.jakewharton.retrofit2.converter.kotlinx.serialization.asConverterFactory
import okhttp3.MediaType.Companion.toMediaType
import retrofit2.Retrofit
import retrofit2.http.GET
import retrofit2.http.Path
//import retrofit2.http.Query
import kotlinx.serialization.json.Json
val configuredJson = Json {
    ignoreUnknownKeys = true
    coerceInputValues = true
}


interface ApiService {
    @GET("https://openlibrary.org/search.json?q={input}")
    suspend fun getItem(
        @Path("input") searchInput: String
    ): OuterItem
}

object NetworkClient {
    private val converter = configuredJson.asConverterFactory(
        "application/json".toMediaType()
    )
    private val retrofit = Retrofit.Builder()
        .addConverterFactory(converter)
        .build()
    val apiService: ApiService by lazy {
        retrofit.create(ApiService::class.java)
    }
}

@Serializable
data class InnerItem(
    @SerialName("title")
    val title: String,
    @SerialName("author_name")
    val author: String,
    @SerialName("key")
    val key: String
)

@Serializable
data class OuterItem(
    @SerialName("start")
    val start: Int,
    @SerialName("num_found")
    val numFound: Int,
    @SerialName("docs")
    val docs: List<InnerItem>
)

sealed interface NetworkUiState {
    object Loading : NetworkUiState
    data class Success(val data: OuterItem) : NetworkUiState
    data class Error(val message: String) : NetworkUiState
}