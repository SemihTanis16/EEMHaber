package com.eemhaber.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.eemhaber.app.ui.navigation.EemNavHost
import com.eemhaber.app.ui.state.EemViewModel
import com.eemhaber.app.ui.theme.EemHaberTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val app = application as EemHaberApplication
        setContent {
            val viewModel: EemViewModel = viewModel(
                factory = EemViewModel.Factory(app.repository)
            )
            val themeMode by viewModel.themeMode.collectAsStateWithLifecycle()

            EemHaberTheme(themeMode = themeMode) {
                EemNavHost(viewModel = viewModel)
            }
        }
    }
}
