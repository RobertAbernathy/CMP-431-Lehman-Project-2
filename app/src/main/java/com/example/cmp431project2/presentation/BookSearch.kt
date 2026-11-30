package com.example.cmp431project2.presentation

import androidx.compose.runtime.Composable
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Modifier
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.getValue
import androidx.compose.material3.Text
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Card
import androidx.compose.material3.FilledIconButton
import androidx.compose.foundation.layout.Box
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.CardDefaults
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.cmp431project2.data.NetworkUiState
import com.example.cmp431project2.data.NetworkClient
import androidx.compose.material3.TextField
import androidx.compose.material3.Button
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.FilledIconButton
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import coil.compose.AsyncImage
import com.example.cmp431project2.R
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.lifecycle.compose.collectAsStateWithLifecycle

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BookSearchScreen(viewModel: ItemViewModel){
    val uiState by viewModel.uiState.collectAsState()
    val dataState by viewModel.dataState.collectAsState()
    var textInput by remember { mutableStateOf("") }
    var isMainScreen by rememberSaveable { mutableStateOf(true) }

    if(isMainScreen) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = {
                        Text("Search Screen",
                            modifier = Modifier.fillMaxWidth(),
                            textAlign = TextAlign.Center
                        )
                    },
                    navigationIcon={
                        FilledIconButton(
                            modifier = Modifier.size(100.dp)
                                .padding(8.dp),
                            onClick = {
                                isMainScreen=false
                            })
                        {
                            Text("Library")
                        }
                    }
                )
            }
        ) { innerPadding ->
            Column(
                modifier = Modifier.padding(innerPadding).padding(16.dp)
                    .fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                TextField(value = textInput, onValueChange = { textInput = it })
                Button(onClick = {
                    if (textInput.isNotBlank()) {
                        if (textInput != "") {
                            viewModel.loadSearch(textInput)
                            textInput = ""
                        }
                    }
                }) {
                    Text("Search")
                }
                Card(

                ) {
                    when (val state = uiState) {
                        is NetworkUiState.Idle -> {
                            Text(
                                textAlign = TextAlign.Center,
                                text = "Please input a search query\n" +
                                        "and press the Search button."
                            )
                        }

                        is NetworkUiState.Loading -> {
                            CircularProgressIndicator()
                        }

                        is NetworkUiState.Error -> {
                            Text(text = state.message, color = MaterialTheme.colorScheme.error)
                        }

                        is NetworkUiState.Success -> {
                            val docs by state.holdDocs.collectAsStateWithLifecycle()
                            if (docs.isEmpty()) {
                                Text(
                                    "Nothing came up, sorry.",
                                    textAlign = TextAlign.Center
                                )
                            } else {

                                LazyColumn(
                                    state = rememberLazyListState(),
                                    modifier = Modifier.fillMaxSize(),
                                    verticalArrangement = Arrangement.spacedBy(12.dp),
                                    horizontalAlignment = Alignment
                                        .CenterHorizontally
                                )
                                {
                                    items(
                                        items = docs,
                                        key = { it.key }
                                    ) {
                                        Card(
                                            colors = CardDefaults.cardColors(
                                                containerColor = Color.LightGray,
                                            )
                                        ) {
                                            Column(
                                                modifier = Modifier.fillMaxWidth()

                                            ) {
                                                Card(
                                                    colors = CardDefaults.cardColors(
                                                        containerColor = Color.Cyan,
                                                    ),
                                                    modifier = Modifier
                                                        .padding(4.dp)
                                                        .fillMaxWidth()

                                                ) {
                                                    Text(
                                                        it.title,
                                                        textAlign = TextAlign.Center
                                                    )
                                                }
                                                Card(
                                                    colors = CardDefaults.cardColors(
                                                        containerColor = Color.Cyan,
                                                    ),
                                                    modifier = Modifier
                                                        .padding(4.dp)
                                                        .fillMaxWidth()
                                                ) {
                                                    Text(
                                                        it.author[0],
                                                        textAlign = TextAlign.Center
                                                    )
                                                }
                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    horizontalArrangement = Arrangement.SpaceEvenly,
                                                    verticalAlignment = Alignment
                                                        .CenterVertically
                                                ) {

                                                    if (it.coverEditionKey != "ERROR") {
                                                        AsyncImage(
                                                            model = "https://covers.openlibrary" +
                                                                    ".org/b/olid/"
                                                                    + it.coverEditionKey
                                                                    + "-M.jpg",
                                                            contentDescription = "Cover of" +
                                                                    " the book",
                                                            modifier = Modifier.height(200.dp),
                                                            placeholder =
                                                                painterResource(
                                                                    R.drawable
                                                                        .loading_spinner
                                                                ),
                                                            error =
                                                                painterResource(
                                                                    R.drawable
                                                                        .fallback_error_image
                                                                )
                                                        )
                                                    }
                                                    if (!it.isAdded) {
                                                        FilledIconButton(
                                                            modifier = Modifier
                                                                .padding(8.dp).width(110.dp)
                                                                .height(110.dp),
                                                            onClick = {
                                                                viewModel.addBook(it)
                                                                state.setAdded(it.key)
                                                            }
                                                        )
                                                        {
                                                            Text(
                                                                "Add to library",
                                                                textAlign = TextAlign.Center
                                                            )
                                                        }
                                                    } else {
                                                        Card(
                                                            modifier = Modifier
                                                                .padding(8.dp).width(110.dp)
                                                                .height(110.dp)
                                                        ) {
                                                            Text(
                                                                "In your library",
                                                                modifier = Modifier.fillMaxSize()
                                                                    .wrapContentHeight(),
                                                                textAlign = TextAlign.Center
                                                            )
                                                        }
                                                    }


                                                }
                                            }
                                        }
                                    }
                                }
                            }

                        }
                    }
                }
            }
        }
    }


    else {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = {
                        Text("Library Screen",
                            modifier = Modifier.fillMaxWidth(),
                            textAlign = TextAlign.Center
                        )
                    },
                    navigationIcon={
                        FilledIconButton(
                            modifier = Modifier.size(100.dp)
                                .padding(8.dp),
                            onClick = {
                                isMainScreen=true
                            })
                        {
                            Text("Search\nScreen")
                        }
                    }
                )
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier.padding(innerPadding)
            )
            {
                if (dataState.isEmpty()) {
                    Card(
                        modifier = Modifier
                            .padding(8.dp).fillMaxWidth()
                            .height(110.dp)
                    ) {
                        Text(
                            "Your Library is Empty",
                            modifier = Modifier.fillMaxSize()
                                .wrapContentHeight(),
                            textAlign = TextAlign.Center
                        )
                    }
                }
                LazyColumn(
                    state = rememberLazyListState(),
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    horizontalAlignment = Alignment
                        .CenterHorizontally
                )
                {
                    items(
                        items = dataState,
                        key = { it.key }
                    ) {
                        item ->

                        Card(
                            colors = CardDefaults.cardColors(
                                containerColor = Color.LightGray,
                            )
                        ) {
                            Column(
                                modifier = Modifier.fillMaxWidth()

                            ) {
                                Card(
                                    colors = CardDefaults.cardColors(
                                        containerColor = Color.Cyan,
                                    ),
                                    modifier = Modifier
                                        .padding(4.dp)
                                        .fillMaxWidth()

                                ) {
                                    Text(
                                        item.title,
                                        textAlign = TextAlign.Center
                                    )
                                }
                                Card(
                                    colors = CardDefaults.cardColors(
                                        containerColor = Color.Cyan,
                                    ),
                                    modifier = Modifier
                                        .padding(4.dp)
                                        .fillMaxWidth()
                                ) {
                                    Text(
                                        item.author,
                                        textAlign = TextAlign.Center
                                    )
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceEvenly,
                                    verticalAlignment = Alignment
                                        .CenterVertically
                                ) {

                                    if (item.coverEditionKey != "ERROR") {
                                        AsyncImage(
                                            model = "https://covers.openlibrary.org/b/olid/"
                                                    + item.coverEditionKey + "-M.jpg",
                                            contentDescription = "Cover of the book",
                                            modifier = Modifier.height(200.dp),
                                            placeholder =
                                                painterResource(
                                                    R.drawable
                                                        .loading_spinner
                                                ),
                                            error =
                                                painterResource(
                                                    R.drawable
                                                        .fallback_error_image
                                                )
                                        )
                                    }

                                    Column(
                                        modifier = Modifier.fillMaxHeight(),
                                        verticalArrangement = Arrangement.SpaceEvenly,
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        if(item.finishedReading){
                                            Text("Finished Reading",
                                                textAlign = TextAlign.Center,
                                                modifier = Modifier.width(150.dp)
                                            )
                                        }
                                        else{
                                            Text("Still Reading",
                                                textAlign = TextAlign.Center,
                                                modifier = Modifier.width(150.dp)
                                            )
                                        }

                                        Switch(
                                            checked = item.finishedReading,
                                            onCheckedChange = {
                                                viewModel.flipReadBook(item)
                                            }
                                        )


                                        FilledIconButton(
                                            modifier = Modifier
                                                .padding(8.dp).width(110.dp)
                                                .height(110.dp),
                                            onClick = {
                                                viewModel.removeBook(item)
                                            }
                                        )
                                        {
                                            Text(
                                                "Remove from Library",
                                                textAlign = TextAlign.Center
                                            )
                                        }





                                    }


                                }
                            }
                        }

                    }

                }
            }
        }

    }
}