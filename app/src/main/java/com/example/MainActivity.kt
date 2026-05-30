package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.ui.Modifier
import com.example.data.BookingDatabase
import com.example.data.BookingRepository
import com.example.ui.BookingViewModel
import com.example.ui.BookingViewModelFactory
import com.example.ui.screens.MainBookingScreen
import com.example.ui.theme.MyApplicationTheme

class MainActivity : ComponentActivity() {

    private val database by lazy { BookingDatabase.getDatabase(this) }
    private val repository by lazy { BookingRepository(database.bookingDao(), database.costConfigDao()) }
    
    private val bookingViewModel: BookingViewModel by viewModels {
        BookingViewModelFactory(repository)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Supports full Edge-to-Edge displays
        enableEdgeToEdge()
        
        setContent {
            MyApplicationTheme {
                Scaffold(
                    modifier = Modifier.fillMaxSize()
                ) { innerPadding ->
                    MainBookingScreen(
                        viewModel = bookingViewModel,
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }
}
