package com.example.cmp431project2.data
import kotlinx.serialization.Serializable
import kotlinx.serialization.SerialName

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


