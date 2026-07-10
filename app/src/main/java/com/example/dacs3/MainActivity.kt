package com.example.dacs3

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.dacs3.ui.theme.Dacs3Theme
import com.example.dacs3.ui.screen.AppNavigation

import com.example.dacs3.ui.viewmodel.MoviesViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            Dacs3Theme {
                Surface(
                    color = MaterialTheme.colorScheme.background
                ) {

                    val viewModel: MoviesViewModel = viewModel()

                    LaunchedEffect(Unit) {
                        viewModel.ListMovie()
                        viewModel.InsertMovie()
                    }
                    AppNavigation(movies = viewModel.movies)

                }
            }
        }
    }
}

@Composable
fun Greeting(name: String, modifier: Modifier = Modifier) {
    Text(
        text = "Hello $name!",
        modifier = modifier
    )
}

@Preview(showBackground = true)
@Composable
fun GreetingPreview() {
    Dacs3Theme {
        Greeting("Android")
    }
}