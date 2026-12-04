package com.example.cmp431project2

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.cmp431project2.ui.theme.CMP431Project2Theme
import androidx.activity.viewModels
import com.example.cmp431project2.domain.BookRepositoryImpl

import com.example.cmp431project2.presentation.ItemViewModel
import com.example.cmp431project2.presentation.BookSearchScreen
import com.example.cmp431project2.data.AppDatabase

class MainActivity : ComponentActivity() {


    private val viewModel: ItemViewModel by viewModels {
        val database = AppDatabase.getDatabase(applicationContext)
        val repository = BookRepositoryImpl(database.bookDao())
        ItemViewModel.provideFactory(repository)
    }
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            CMP431Project2Theme {
                BookSearchScreen(viewModel)
            }
        }
    }
}

/*@Composable
fun Greeting(name: String, modifier: Modifier = Modifier) {
    Text(
        text = "Hello $name!",
        modifier = modifier
    )
}

@Preview(showBackground = true)
@Composable
fun GreetingPreview() {
    CMP431Project2Theme {
        Greeting("Android")
    }
}*/