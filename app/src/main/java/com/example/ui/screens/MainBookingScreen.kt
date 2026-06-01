package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.ui.BookingViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainBookingScreen(
    viewModel: BookingViewModel,
    modifier: Modifier = Modifier
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    val context = LocalContext.current

    // Observe DB states and calculations
    val filteredBookings by viewModel.filteredBookingsState.collectAsStateWithLifecycle()
    val rawBookings by viewModel.bookingsState.collectAsStateWithLifecycle()
    val statistics by viewModel.statisticsState.collectAsStateWithLifecycle()
    val calculation by viewModel.currentCalculationState.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val statusFilter by viewModel.statusFilter.collectAsStateWithLifecycle()

    // State for Booking Creation Dialog
    var showBookingDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.ic_cleansync_logo),
                            contentDescription = "CleanSync App Logo",
                            modifier = Modifier.size(34.dp)
                        )
                        Column {
                            Text(
                                text = "클린싱크",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 0.5.sp
                                )
                            )
                            Text(
                                text = "CleanSync Pro",
                                style = MaterialTheme.typography.bodySmall.copy(
                                    color = MaterialTheme.colorScheme.outline,
                                    fontSize = 11.sp
                                )
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surfaceColorAtElevation(1.dp)
                )
            )
        },
        bottomBar = {
            NavigationBar(
                windowInsets = WindowInsets.navigationBars,
                containerColor = MaterialTheme.colorScheme.surfaceColorAtElevation(1.dp)
            ) {
                NavigationBarItem(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    icon = { Icon(Icons.Filled.List, contentDescription = "예약 현황") },
                    label = { Text("예약 현황") }
                )
                NavigationBarItem(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    icon = { Icon(Icons.Filled.Calculate, contentDescription = "비용 계산") },
                    label = { Text("자동 계산기") }
                )
                NavigationBarItem(
                    selected = selectedTab == 2,
                    onClick = { selectedTab = 2 },
                    icon = { Icon(Icons.Filled.Settings, contentDescription = "단가 및 정보") },
                    label = { Text("업체 설정") }
                )
            }
        },
        modifier = modifier.fillMaxSize()
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
        ) {
            when (selectedTab) {
                0 -> BookingDirectoryTab(
                    bookings = filteredBookings,
                    allBookingsCount = rawBookings.size,
                    statistics = statistics,
                    searchQuery = searchQuery,
                    statusFilter = statusFilter,
                    onSearchQueryChanged = { viewModel.updateSearchQuery(it) },
                    onStatusFilterSelected = { viewModel.updateStatusFilter(it) },
                    onUpdateStatus = { id, status -> viewModel.updateBookingStatus(id, status) },
                    onDeleteBooking = { id -> viewModel.deleteBooking(id) }
                )
                1 -> AutoCalculatorTab(
                    calculation = calculation,
                    viewModel = viewModel,
                    onInstantBookClick = { showBookingDialog = true }
                )
                2 -> SettingsTab(viewModel = viewModel)
            }

            // Booking Modal Form Dialog
            if (showBookingDialog) {
                InstantBookingDialog(
                    priceBreakdown = calculation,
                    onDismiss = { showBookingDialog = false },
                    onConfirm = { name, phone, notes, startDate, endDate, time ->
                        viewModel.saveBooking(
                            name = name,
                            phone = phone,
                            notes = notes,
                            date = startDate,
                            endDate = endDate,
                            time = time,
                            priceBreakdown = calculation
                        ) {
                            showBookingDialog = false
                            viewModel.resetCalculator()
                            selectedTab = 0 // Go back to Booking list to see it
                        }
                    }
                )
            }
        }
    }
}
