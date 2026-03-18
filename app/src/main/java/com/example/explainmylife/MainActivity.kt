package com.example.explainmylife

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.lifecycle.ViewModelProvider
import com.example.explainmylife.data.repository.ExplainRepository
import com.example.explainmylife.data.services.AiServiceImpl
import com.example.explainmylife.data.services.OcrServiceImpl
import com.example.explainmylife.ui.screens.MainScreen
import com.example.explainmylife.ui.theme.ExplainMyLifeTheme
import com.example.explainmylife.ui.viewmodel.MainViewModel
import com.example.explainmylife.ui.viewmodel.MainViewModelFactory

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Initialize repository and services
        val ocrService = OcrServiceImpl()
        val aiService = AiServiceImpl()
        val repository = ExplainRepository(ocrService, aiService)

        // Create ViewModel with factory
        val viewModel = ViewModelProvider(
            this,
            MainViewModelFactory(repository)
        )[MainViewModel::class.java]

        setContent {
            ExplainMyLifeTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    MainScreen(
                        activity = this,
                        viewModel = viewModel
                    )
                }
            }
        }
    }
}
