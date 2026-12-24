package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import com.example.data.AppDatabase
import com.example.data.PreferencesRepository
import com.example.data.TransactionRepository
import com.example.ui.DailyKotiTakaApp
import com.example.ui.MainViewModel

class MainActivity : ComponentActivity() {

  private val viewModel: MainViewModel by viewModels {
    val database = AppDatabase.getInstance(applicationContext)
    val transactionRepo = TransactionRepository(database.transactionDao())
    val prefsRepo = PreferencesRepository(applicationContext)
    MainViewModel.Factory(transactionRepo, prefsRepo)
  }

  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge(
      statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
    )
    setContent {
      DailyKotiTakaApp(viewModel = viewModel)
    }
  }
}
