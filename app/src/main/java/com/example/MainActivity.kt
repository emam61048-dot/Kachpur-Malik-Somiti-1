package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.local.SamitiDatabase
import com.example.data.repository.SamitiRepository
import com.example.data.repository.SettingsRepository
import com.example.ui.SamitiApp
import com.example.ui.SamitiViewModel
import com.example.ui.SamitiViewModelFactory
import com.example.ui.theme.SamitiTheme

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()

    val database = SamitiDatabase.getInstance(applicationContext)
    val samitiRepository = SamitiRepository(database)
    val settingsRepository = SettingsRepository(applicationContext)
    val factory = SamitiViewModelFactory(samitiRepository, settingsRepository)

    setContent {
      SamitiTheme {
        val viewModel: SamitiViewModel = viewModel(factory = factory)
        SamitiApp(viewModel = viewModel)
      }
    }
  }
}
