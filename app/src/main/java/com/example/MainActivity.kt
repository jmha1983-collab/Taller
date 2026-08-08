package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.lifecycle.lifecycleScope
import com.example.data.WorkshopDatabase
import com.example.data.WorkshopRepository
import com.example.ui.WorkshopApp
import com.example.ui.WorkshopViewModel
import com.example.ui.WorkshopViewModelFactory
import com.example.ui.theme.WorkshopProTheme

class MainActivity : ComponentActivity() {

    private val database by lazy { WorkshopDatabase.getDatabase(this, lifecycleScope) }
    private val repository by lazy { WorkshopRepository(database.toolDao(), database.employeeDao(), database.loanDao()) }
    private val viewModel: WorkshopViewModel by viewModels { WorkshopViewModelFactory(repository) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            WorkshopProTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    WorkshopApp(viewModel = viewModel)
                }
            }
        }
    }
}

