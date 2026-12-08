package com.example

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.AppDatabase
import com.example.data.RoomSavedClientRepository
import com.example.ui.QuoteCalculatorScreen
import com.example.ui.theme.SoloCleanQuoteTheme
import com.example.viewmodel.QuoteViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT)
        )
        val repository = RoomSavedClientRepository(
            AppDatabase.getInstance(applicationContext).savedClientDao()
        )
        val factory = QuoteViewModel.provideFactory(repository)

        setContent {
            SoloCleanQuoteTheme {
                val quoteViewModel: QuoteViewModel = viewModel(factory = factory)
                QuoteCalculatorScreen(viewModel = quoteViewModel)
            }
        }
    }
}
