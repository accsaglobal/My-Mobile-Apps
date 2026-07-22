package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.ViewModelProvider
import com.example.ui.QuizApp
import com.example.ui.QuizViewModel
import com.example.ui.theme.MyApplicationTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        
        // Instantiate the QuizViewModel using the standard Android ViewModelProvider
        val viewModel = ViewModelProvider(this)[QuizViewModel::class.java]
        
        setContent {
            MyApplicationTheme {
                QuizApp(viewModel = viewModel)
            }
        }
    }
}
