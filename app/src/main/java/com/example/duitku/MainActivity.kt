package com.example.duitku

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.duitku.ui.navigation.DuitKuNavHost
import com.example.duitku.ui.theme.DuitKuTheme
import com.example.duitku.ui.viewmodel.SessionViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val authRepository = (application as DuitKuApplication).authRepository

        setContent {
            DuitKuTheme {
                val sessionViewModel: SessionViewModel = viewModel(
                    factory = SessionViewModel.factory(authRepository)
                )
                val sessionState by sessionViewModel.uiState.collectAsStateWithLifecycle()

                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    DuitKuNavHost(
                        sessionState = sessionState,
                        sessionExpiredEvent = sessionViewModel.sessionExpiredEvent,
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }
}
