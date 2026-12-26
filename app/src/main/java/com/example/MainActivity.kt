package com.example

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.local.AppDatabase
import com.example.data.local.PreferencesManager
import com.example.data.repository.MarcheRepository
import com.example.ui.SuiviMarchesApp
import com.example.ui.state.MarchesViewModel
import com.example.ui.theme.SuiviMarchesTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.light(Color.WHITE, Color.WHITE)
        )

        val database = AppDatabase.getInstance(applicationContext)
        val preferencesManager = PreferencesManager(applicationContext)
        val repository = MarcheRepository(database.marcheDao(), preferencesManager)

        setContent {
            SuiviMarchesTheme {
                val vm: MarchesViewModel = viewModel(
                    factory = MarchesViewModel.Factory(repository)
                )
                SuiviMarchesApp(viewModel = vm)
            }
        }
    }
}
