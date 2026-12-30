package com.example.repackai

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import com.example.repackai.data.preferences.UserPreferencesRepository
import com.example.repackai.data.remote.AiVisionService
import com.example.repackai.data.repository.*
import com.example.repackai.ui.navigation.MainNavGraph
import com.example.repackai.ui.theme.REPACKAITheme
import com.example.repackai.ui.viewmodel.MainViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Setup Repositories & ViewModel
        val userPreferencesRepository = UserPreferencesRepository(applicationContext)
        val aiVisionService = AiVisionService()

        val userRepository = UserRepositoryImpl(userPreferencesRepository)
        val pickupRepository = PickupRepositoryImpl()
        val packageRepository = PackageRepositoryImpl()
        val inspectionRepository = InspectionRepositoryImpl(aiVisionService)
        val analyticsRepository = AnalyticsRepositoryImpl()

        val viewModel = MainViewModel(
            userRepository = userRepository,
            pickupRepository = pickupRepository,
            packageRepository = packageRepository,
            inspectionRepository = inspectionRepository,
            analyticsRepository = analyticsRepository
        )

        setContent {
            REPACKAITheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    MainNavGraph(viewModel = viewModel)
                }
            }
        }
    }
}
