package com.example.notesapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import android.app.Application // Import Application
import com.example.notesapplication.NoteMDScreen
import com.example.notesapplication.NoteMDViewModel

/*
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            // The NoteMDScreen handles its own MaterialTheme, so we just need a basic wrapper.
            MaterialTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    // Get the Application context for ViewModel factory
                    val application = LocalContext.current.applicationContext as Application
                    val noteMDViewModel: NoteMDViewModel = viewModel(factory = NoteMDViewModel.provideFactory(application))
                    NoteMDScreen(noteMDViewModel)
                }
            }
        }
    }
}*/

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge() // This ensures content goes edge-to-edge for proper WindowInsets behavior
        setContent {
            // --- FIX: Removed the outer MaterialTheme wrapper. ---
            // NoteMDScreen will now be fully responsible for applying the MaterialTheme,
            // preventing conflicts and ensuring custom colors and insets are correctly handled.
            // Surface is also not needed here as NoteMDScreen will handle its own background.

            // Get the Application context for ViewModel factory
            val application = LocalContext.current.applicationContext as Application
            val noteMDViewModel: NoteMDViewModel = viewModel(factory = NoteMDViewModel.provideFactory(application))
            NoteMDScreen(noteMDViewModel)
        }
    }
}