package com.example.ui.screens

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.content.Context
import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import com.example.R
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.BookingEntity
import com.example.ui.BookingStats
import com.example.ui.BookingViewModel
import com.example.ui.PriceBreakdown
import java.text.DecimalFormat
import java.util.*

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
                    onConfirm = { name, phone, notes, date, time ->
                        viewModel.saveBooking(name, phone, notes, date, time, calculation) {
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

// ----------------------------------------------------
// TAB 0 : RESERVATION MANAGEMENT & ANALYTICS DASHBOARD
// ----------------------------------------------------
@Composable
fun BookingDirectoryTab(
    bookings: List<BookingEntity>,
    allBookingsCount: Int,
    statistics: BookingStats,
    searchQuery: String,
    statusFilter: String,
    onSearchQueryChanged: (String) -> Unit,
    onStatusFilterSelected: (String) -> Unit,
    onUpdateStatus: (Int, String) -> Unit,
    onDeleteBooking: (Int) -> Unit
) {
    val df = DecimalFormat("#,###")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
    ) {
        Spacer(modifier = Modifier.height(12.dp))

        // --- DASHBOARD FINANCIAL CARDS ---
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.primaryContainer
            ),
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 12.dp)
        ) {
            Column(
                modifier = Modifier.padding(16.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "영업 매출 분석 (확정/완료 대상)",
                        style = MaterialTheme.typography.titleSmall.copy(
                            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f),
                            fontWeight = FontWeight.SemiBold
                        )
                    )
                    Icon(
                        imageVector = Icons.Filled.TrendingUp,
                        contentDescription = "Sales Analysing",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "₩ ${df.format(statistics.revenueProjection)} 원",
                    style = MaterialTheme.typography.headlineMedium.copy(
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        fontWeight = FontWeight.Bold
                    )
                )

                Spacer(modifier = Modifier.height(12.dp))
                Divider(color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.15f))
                Spacer(modifier = Modifier.height(12.dp))

                // Stats sub-row
                Row(
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column {
                        Text(
                            text = "총 예약",
                            style = MaterialTheme.typography.bodySmall.copy(
                                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f)
                            )
                        )
                        Text(
                            text = "${statistics.totalBookings} 건",
                            style = MaterialTheme.typography.bodyLarge.copy(
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        )
                    }
                    Column {
                        Text(
                            text = "대기중",
                            style = MaterialTheme.typography.bodySmall.copy(
                                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f)
                            )
                        )
                        Text(
                            text = "${statistics.pendingBookings} 건",
                            style = MaterialTheme.typography.bodyLarge.copy(
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFFE65100)
                            )
                        )
                    }
                    Column {
                        Text(
                            text = "확정됨",
                            style = MaterialTheme.typography.bodySmall.copy(
                                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f)
                            )
                        )
                        Text(
                            text = "${statistics.confirmedBookings} 건",
                            style = MaterialTheme.typography.bodyLarge.copy(
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        )
                    }
                    Column {
                        Text(
                            text = "완료됨",
                            style = MaterialTheme.typography.bodySmall.copy(
                                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f)
                            )
                        )
                        Text(
                            text = "${statistics.completedBookings} 건",
                            style = MaterialTheme.typography.bodyLarge.copy(
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF1B5E20)
                            )
                        )
                    }
                }
            }
        }

        // --- SEARCH INPUT ---
        OutlinedTextField(
            value = searchQuery,
            onValueChange = onSearchQueryChanged,
            placeholder = { Text("고객명, 연락처, 메모 검색...") },
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 12.dp)
                .testTag("booking_search_input"),
            prefix = {
                Icon(
                    imageVector = Icons.Filled.Search,
                    contentDescription = "Search",
                    modifier = Modifier.padding(end = 4.dp)
                )
            },
            trailingIcon = {
                if (searchQuery.isNotEmpty()) {
                    IconButton(onClick = { onSearchQueryChanged("") }) {
                        Icon(Icons.Filled.Close, contentDescription = "Clear search")
                    }
                }
            },
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = MaterialTheme.colorScheme.primary,
                unfocusedBorderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)
            )
        )

        // --- HORIZONTAL CHIPS STATUS FILTERS ---
        val statusList = listOf("전체", "대기중", "예약확정", "청소완료", "취소됨")
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 12.dp)
        ) {
            items(statusList) { filterItem ->
                val isSelected = statusFilter == filterItem
                val badgeCount = when (filterItem) {
                    "전체" -> allBookingsCount
                    "대기중" -> statistics.pendingBookings
                    "예약확정" -> statistics.confirmedBookings
                    "청소완료" -> statistics.completedBookings
                    "취소됨" -> statistics.cancelledBookings
                    else -> 0
                }

                FilterChip(
                    selected = isSelected,
                    onClick = { onStatusFilterSelected(filterItem) },
                    label = {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(filterItem)
                            Badge(
                                containerColor = if (isSelected) {
                                    MaterialTheme.colorScheme.onPrimary
                                } else {
                                    MaterialTheme.colorScheme.surfaceVariant
                                },
                                contentColor = if (isSelected) {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                }
                            ) {
                                Text(text = "$badgeCount", fontSize = 10.sp)
                            }
                        }
                    },
                    shape = RoundedCornerShape(8.dp)
                )
            }
        }

        // --- BOOKING CARDS LIST ---
        if (bookings.isEmpty()) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.padding(32.dp)
                ) {
                    if (searchQuery.isEmpty() && statusFilter == "전체") {
                        Image(
                            painter = painterResource(id = R.drawable.ic_cleansync_logo),
                            contentDescription = "CleanSync Brand Logo",
                            modifier = Modifier
                                .size(96.dp)
                                .padding(bottom = 8.dp)
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Filled.Info,
                            contentDescription = "Empty bookings",
                            tint = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f),
                            modifier = Modifier.size(56.dp)
                        )
                    }
                    Text(
                        text = if (searchQuery.isNotEmpty() || statusFilter != "전체") {
                            "검색 및 필터 조건에 맞는 예약이 없습니다."
                        } else {
                            "등록된 예약 내역이 존재하지 않습니다.\n자동 계산기 탭에서 예약을 새로 등록해보세요!"
                        },
                        style = MaterialTheme.typography.bodyMedium.copy(
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                            textAlign = TextAlign.Center,
                            lineHeight = 20.sp
                        )
                    )
                }
            }
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                items(bookings, key = { it.id }) { booking ->
                    BookingItemCard(
                        booking = booking,
                        onUpdateStatus = { status -> onUpdateStatus(booking.id, status) },
                        onDelete = { onDeleteBooking(booking.id) }
                    )
                }
                item {
                    Spacer(modifier = Modifier.height(16.dp))
                }
            }
        }
    }
}

@Composable
fun BookingItemCard(
    booking: BookingEntity,
    onUpdateStatus: (String) -> Unit,
    onDelete: () -> Unit
) {
    val df = DecimalFormat("#,###")
    var isExpanded by remember { mutableStateOf(false) }

    // Define colors according to booking statuses
    val (statusLabelColor, statusBgColor) = when (booking.status) {
        "대기중" -> Color(0xFFE65100) to Color(0xFFFFE0B2) // Amber
        "예약확정" -> MaterialTheme.colorScheme.primary to MaterialTheme.colorScheme.primaryContainer // Blue/Teal
        "청소완료" -> Color(0xFF1B5E20) to Color(0xFFC8E6C9) // Green
        "취소됨" -> Color(0xFFC62828) to Color(0xFFFFCDD2) // Red
        else -> MaterialTheme.colorScheme.outline to MaterialTheme.colorScheme.surfaceVariant
    }

    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f),
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clickable { isExpanded = !isExpanded }
            .testTag("booking_item_${booking.id}")
            .animateContentSize()
    ) {
        Column(
            modifier = Modifier.padding(14.dp)
        ) {
            // Header Row: Customer, cleaning category, price
            Row(
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = booking.customerName,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                        )
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(4.dp))
                                .background(statusBgColor)
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = booking.status,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = statusLabelColor
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "${booking.cleaningType} • ${booking.pyung}평",
                        style = MaterialTheme.typography.bodyMedium.copy(
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f)
                        )
                    )
                }

                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = "₩ ${df.format(booking.estimatedPrice)}",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.CalendarMonth,
                            contentDescription = "Date",
                            tint = MaterialTheme.colorScheme.outline,
                            modifier = Modifier.size(12.dp)
                        )
                        Text(
                            text = "${booking.date} ${booking.time}",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.outline
                        )
                    }
                }
            }

            // Expose detailed layout upon tapping card
            if (isExpanded) {
                Spacer(modifier = Modifier.height(12.dp))
                Divider(color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f))
                Spacer(modifier = Modifier.height(10.dp))

                // Customer Phone
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.padding(bottom = 6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Phone,
                        contentDescription = "Contact phone",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "연락처: ${booking.customerPhone}",
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium)
                    )
                }

                // Addons breakdown
                val extrasList = mutableListOf<String>()
                if (booking.extraWindow) extrasList.add("유리창/창틀 특수")
                if (booking.extraBalcony) extrasList.add("베란다 청소")
                if (booking.extraGrease) extrasList.add("기름때 완전박멸")
                if (booking.extraDisinfect) extrasList.add("살균/피톤치드")
                if (booking.extraTrash) extrasList.add("대량 쓰레기 처리")

                Row(
                    verticalAlignment = Alignment.Top,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.padding(bottom = 6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.CleaningServices,
                        contentDescription = "Extras",
                        tint = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "추가 옵션: ${if (extrasList.isEmpty()) "없음" else extrasList.joinToString(", ")}",
                        style = MaterialTheme.typography.bodyMedium.copy(
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    )
                }

                // Customer special request notes
                if (booking.notes.isNotEmpty()) {
                    Row(
                        verticalAlignment = Alignment.Top,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.padding(bottom = 8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Notes,
                            contentDescription = "Notes icon",
                            tint = MaterialTheme.colorScheme.outline,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "요청사항: ${booking.notes}",
                            style = MaterialTheme.typography.bodySmall.copy(
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                fontStyle = androidx.compose.ui.text.font.FontStyle.Italic
                            )
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))
                Divider(color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f))
                Spacer(modifier = Modifier.height(10.dp))

                // Action controls depending on booking status
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    when (booking.status) {
                        "대기중" -> {
                            Button(
                                onClick = { onUpdateStatus("예약확정") },
                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Icon(Icons.Filled.Check, contentDescription = "Confirm", modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("예약 확정", fontSize = 12.sp)
                            }
                            OutlinedButton(
                                onClick = { onUpdateStatus("취소됨") },
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFFC62828)),
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Icon(Icons.Filled.Close, contentDescription = "Cancel", modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("예약 취소", fontSize = 12.sp)
                            }
                        }
                        "예약확정" -> {
                            Button(
                                onClick = { onUpdateStatus("청소완료") },
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1B5E20)),
                                modifier = Modifier.weight(1.5f),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Icon(Icons.Filled.Check, contentDescription = "Complete", modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("청소 완료 처리", fontSize = 12.sp)
                            }
                            OutlinedButton(
                                onClick = { onUpdateStatus("취소됨") },
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFFC62828)),
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text("예약 취소", fontSize = 12.sp)
                            }
                        }
                        "청소완료", "취소됨" -> {
                            // Can delete history completely from local database
                            OutlinedButton(
                                onClick = onDelete,
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Icon(Icons.Filled.Close, contentDescription = "Delete record", modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("예약 내역 삭제 (DB)", fontSize = 12.sp)
                            }
                        }
                    }
                }
            } else {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "상세 보기 및 상태 제어 터치...",
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.outline.copy(alpha = 0.6f)
                )
            }
        }
    }
}


// ----------------------------------------------------
// TAB 1 : AUTO-COST CALCULATOR PANEL
// ----------------------------------------------------
@Composable
fun AutoCalculatorTab(
    calculation: PriceBreakdown,
    viewModel: BookingViewModel,
    onInstantBookClick: () -> Unit
) {
    val df = DecimalFormat("#,###")

    // Dynamic State bindings
    val configs by viewModel.costConfigsState.collectAsStateWithLifecycle()
    val calcPyung by viewModel.calcPyung.collectAsStateWithLifecycle()
    val selectedExtraIds by viewModel.selectedExtraConfigIds.collectAsStateWithLifecycle()
    val selectedCategoryId by viewModel.calcSelectedCategoryId.collectAsStateWithLifecycle()

    val categories = configs.filter { it.isPerPyung }
    val activeCategory = configs.firstOrNull { it.id == selectedCategoryId && it.isPerPyung }
        ?: categories.firstOrNull()

    // Filter to only show common extras or options mapped directly to the active category
    val extraOptions = configs.filter {
        !it.isPerPyung && (it.parentCategoryId == null || it.parentCategoryId == activeCategory?.id)
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // --- CLEANING CATEGORY CHOOSER ---
        item {
            Text(
                text = "1. 청소 분야 선택",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
            )
            Spacer(modifier = Modifier.height(8.dp))

            if (categories.isEmpty()) {
                Text(
                    text = "등록된 청소 분야가 없습니다. 설정에서 등록해주세요.",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.outline,
                    modifier = Modifier.padding(vertical = 8.dp)
                )
            } else {
                categories.chunked(3).forEach { rowItems ->
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
                    ) {
                        rowItems.forEach { cat ->
                            val isSel = activeCategory?.id == cat.id
                            Card(
                                border = if (isSel) CardDefaults.outlinedCardBorder() else null,
                                colors = CardDefaults.cardColors(
                                    containerColor = if (isSel) {
                                        MaterialTheme.colorScheme.primaryContainer
                                    } else {
                                        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
                                    },
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .clickable { viewModel.calcSelectedCategoryId.value = cat.id }
                            ) {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 12.dp, horizontal = 4.dp)
                                ) {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Icon(
                                            imageVector = when {
                                                cat.name.contains("일반") -> Icons.Filled.CleaningServices
                                                cat.name.contains("이사") || cat.name.contains("입주") -> Icons.Filled.Home
                                                cat.name.contains("사무실") || cat.name.contains("매장") -> Icons.Filled.Business
                                                else -> Icons.Filled.Star
                                            },
                                            contentDescription = cat.name,
                                            tint = if (isSel) {
                                                MaterialTheme.colorScheme.primary
                                            } else {
                                                MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                                            },
                                            modifier = Modifier.size(24.dp)
                                        )
                                        Spacer(modifier = Modifier.height(6.dp))
                                        Text(
                                            text = cat.name,
                                            fontSize = 11.sp,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            fontWeight = if (isSel) FontWeight.Bold else FontWeight.Normal,
                                            color = if (isSel) {
                                                MaterialTheme.colorScheme.onPrimaryContainer
                                            } else {
                                                MaterialTheme.colorScheme.onSurfaceVariant
                                            }
                                        )
                                        Text(
                                            text = "₩${df.format(cat.price)}/평",
                                            fontSize = 9.sp,
                                            color = if (isSel) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline
                                        )
                                    }
                                }
                            }
                        }
                        if (rowItems.size < 3) {
                            repeat(3 - rowItems.size) {
                                Box(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }
            }
        }

        // --- PYUNG (FLAT SIZE) SELECTOR ---
        item {
            Text(
                text = "2. 공급면적 설정 (평수)",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
            )
            Spacer(modifier = Modifier.height(4.dp))

            Card(
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.2f)
                ),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "설정 면적",
                            style = MaterialTheme.typography.bodyMedium.copy(color = MaterialTheme.colorScheme.outline)
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            IconButton(
                                onClick = { if (calcPyung > 5) viewModel.calcPyung.value = calcPyung - 1 },
                                modifier = Modifier.size(36.dp)
                            ) {
                                Icon(Icons.Filled.RemoveCircleOutline, contentDescription = "Decrease")
                            }
                            Text(
                                text = "$calcPyung 평",
                                style = MaterialTheme.typography.headlineSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            )
                            IconButton(
                                onClick = { if (calcPyung < 120) viewModel.calcPyung.value = calcPyung + 1 },
                                modifier = Modifier.size(36.dp)
                            ) {
                                Icon(Icons.Filled.AddCircleOutline, contentDescription = "Increase")
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Slider(
                        value = calcPyung.toFloat(),
                        onValueChange = { viewModel.calcPyung.value = it.toInt() },
                        valueRange = 5f..100f,
                        steps = 95,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("5평", fontSize = 11.sp, color = MaterialTheme.colorScheme.outline)
                        Text("50평", fontSize = 11.sp, color = MaterialTheme.colorScheme.outline)
                        Text("100평", fontSize = 11.sp, color = MaterialTheme.colorScheme.outline)
                    }
                }
            }
        }

        // --- EXTRA CHOICE CHECKBOXES ---
        item {
            Text(
                text = "3. 특별 맞춤 추가 옵션",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
            )
            Spacer(modifier = Modifier.height(8.dp))

            if (extraOptions.isEmpty()) {
                Text(
                    text = "등록된 추가 옵션이 없습니다. 설정에서 등록해주세요.",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.outline,
                    modifier = Modifier.padding(vertical = 8.dp)
                )
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    extraOptions.forEach { option ->
                        val isChecked = option.id in selectedExtraIds
                        ExtraRow(
                            label = option.name,
                            fixedPrice = option.price,
                            isChecked = isChecked,
                            onCheckedChange = { checked ->
                                if (checked) {
                                    viewModel.selectedExtraConfigIds.value = selectedExtraIds + option.id
                                } else {
                                    viewModel.selectedExtraConfigIds.value = selectedExtraIds - option.id
                                }
                            },
                            iconElement = when {
                                option.name.contains("유리창") || option.name.contains("창문") -> Icons.Filled.GridOn
                                option.name.contains("베란다") -> Icons.Filled.GridOn
                                option.name.contains("기름때") || option.name.contains("주방") -> Icons.Filled.SoupKitchen
                                option.name.contains("소독") || option.name.contains("피톤치드") -> Icons.Filled.Eco
                                option.name.contains("쓰레기") -> Icons.Filled.Delete
                                else -> Icons.Filled.Add
                            }
                        )
                    }
                }
            }
        }

        // --- RECEIPT STATEMENT (REAL-TIME COMPUTATION BILL) ---
        item {
            Text(
                text = "4. 실시간 견적 명세서",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
            )
            Spacer(modifier = Modifier.height(8.dp))

            Card(
                shape = RoundedCornerShape(16.dp),
                border = CardDefaults.outlinedCardBorder(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface
                ),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(18.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Calculate,
                            contentDescription = "Bill Detail",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "CleanSync ESTIMATED QUOTE",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary,
                            letterSpacing = 1.sp
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    Divider(color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.1f))
                    Spacer(modifier = Modifier.height(12.dp))

                    ReceiptLine(
                        label = "${calculation.cleaningType} 기본금액 (${calculation.pyung}평 × ₩${df.format(calculation.baseRate)})",
                        valueString = "₩ ${df.format(calculation.basePrice)}"
                    )

                    if (calculation.extraPrice > 0) {
                        ReceiptLine(
                            label = "수정/추가 서비스 (${calculation.selectedExtrasNames})",
                            valueString = "₩ ${df.format(calculation.extraPrice)}",
                            isValueAccent = true
                        )
                    } else {
                        ReceiptLine(label = "추가 서비스 미선택", valueString = "₩ 0")
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    Divider(color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.05f))
                    Spacer(modifier = Modifier.height(8.dp))

                    ReceiptLine(
                        label = "공급 가액 합계",
                        valueString = "₩ ${df.format(calculation.subtotal)}",
                        isLabelBold = true
                    )

                    ReceiptLine(
                        label = "부가가치세 (VAT 10%)",
                        valueString = "₩ ${df.format(calculation.vat)}"
                    )

                    Spacer(modifier = Modifier.height(10.dp))
                    Divider(color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.2f))
                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "최종 결제 예정 금액",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                        )
                        Text(
                            text = "₩ ${df.format(calculation.total)}",
                            style = MaterialTheme.typography.headlineSmall.copy(
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            ),
                            modifier = Modifier.testTag("calculator_grand_total")
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Button(
                        onClick = onInstantBookClick,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("calculator_instant_book_button")
                    ) {
                        Icon(Icons.Filled.CalendarMonth, contentDescription = "Create booking")
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "이 견적으로 실시간 예약 진행",
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp
                        )
                    }
                }
            }
        }
        item {
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
fun ExtraRow(
    label: String,
    fixedPrice: Long,
    isChecked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    iconElement: androidx.compose.ui.graphics.vector.ImageVector
) {
    val df = DecimalFormat("#,###")

    Card(
        shape = RoundedCornerShape(10.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isChecked) {
                MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.4f)
            } else {
                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.15f)
            }
        ),
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!isChecked) }
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
        ) {
            Icon(
                imageVector = iconElement,
                contentDescription = label,
                tint = if (isChecked) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.outline,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = label,
                    fontSize = 12.sp,
                    fontWeight = if (isChecked) FontWeight.SemiBold else FontWeight.Normal,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "+ ₩ ${df.format(fixedPrice)} 원",
                    fontSize = 11.sp,
                    color = if (isChecked) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.outline,
                    fontWeight = FontWeight.Medium
                )
            }
            Checkbox(
                checked = isChecked,
                onCheckedChange = null, // Handled by clickable Row
                colors = CheckboxDefaults.colors(checkedColor = MaterialTheme.colorScheme.secondary)
            )
        }
    }
}

@Composable
fun ReceiptLine(
    label: String,
    valueString: String,
    isLabelBold: Boolean = false,
    isValueAccent: Boolean = false
) {
    Row(
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
    ) {
        Text(
            text = label,
            fontSize = 12.sp,
            fontWeight = if (isLabelBold) FontWeight.Bold else FontWeight.Normal,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = valueString,
            fontSize = 12.sp,
            fontWeight = if (isLabelBold || isValueAccent) FontWeight.Bold else FontWeight.Normal,
            color = if (isValueAccent) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurface
        )
    }
}


// ----------------------------------------------------
// DIALOG: NEW BOOKING REGISTRATION CONTROLLER
// ----------------------------------------------------
@Composable
fun InstantBookingDialog(
    priceBreakdown: PriceBreakdown,
    onDismiss: () -> Unit,
    onConfirm: (String, String, String, String, String) -> Unit
) {
    val df = DecimalFormat("#,###")
    val context = LocalContext.current

    var customerName by remember { mutableStateOf("") }
    var customerPhone by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }

    // Date/Time calendar states
    val calendar = Calendar.getInstance()
    var selectedDate by remember {
        mutableStateOf(
            String.format(
                "%d-%02d-%02d",
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH) + 1,
                calendar.get(Calendar.DAY_OF_MONTH)
            )
        )
    }
    var selectedTime by remember { mutableStateOf("10:00") }

    // Date Picker Dialog setup
    val datePickerDialog = DatePickerDialog(
        context,
        { _, year, month, dayOfMonth ->
            selectedDate = String.format("%d-%02d-%02d", year, month + 1, dayOfMonth)
        },
        calendar.get(Calendar.YEAR),
        calendar.get(Calendar.MONTH),
        calendar.get(Calendar.DAY_OF_MONTH)
    )

    // Time Picker Dialog setup
    val timePickerDialog = TimePickerDialog(
        context,
        { _, hourOfDay, minute ->
            selectedTime = String.format("%02d:%02d", hourOfDay, minute)
        },
        10, 0, true
    )

    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp)
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text(
                    text = "새 청소 예약 등록",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                )

                // Summation highlight banner
                Card(
                    shape = RoundedCornerShape(8.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(10.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "${priceBreakdown.cleaningType} • ${priceBreakdown.pyung}평 견적가",
                            style = MaterialTheme.typography.bodySmall.copy(color = MaterialTheme.colorScheme.primary),
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "₩ ${df.format(priceBreakdown.total)} 원",
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontWeight = FontWeight.Black,
                                color = MaterialTheme.colorScheme.primary
                            )
                        )
                    }
                }

                // Customer Name Input
                OutlinedTextField(
                    value = customerName,
                    onValueChange = { customerName = it },
                    label = { Text("고객 성함 *") },
                    singleLine = true,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("booking_dialog_name")
                )

                // Customer Phone Input
                OutlinedTextField(
                    value = customerPhone,
                    onValueChange = { customerPhone = it },
                    label = { Text("고객 연락처 *") },
                    placeholder = { Text("예: 010-1234-5678") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("booking_dialog_phone")
                )

                // Date & Time Picker buttons
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    OutlinedButton(
                        onClick = { datePickerDialog.show() },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Icon(Icons.Filled.CalendarMonth, contentDescription = "Date picker", modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(selectedDate, overflow = TextOverflow.Ellipsis, maxLines = 1, fontSize = 12.sp)
                    }

                    OutlinedButton(
                        onClick = { timePickerDialog.show() },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Icon(Icons.Filled.Schedule, contentDescription = "Time picker", modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(selectedTime, overflow = TextOverflow.Ellipsis, maxLines = 1, fontSize = 12.sp)
                    }
                }

                // Special Notes / Password Input
                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("요청사항 / 출입방법") },
                    placeholder = { Text("예: 현관 비밀번호 1234*, 소독제 넉넉히 도포요청") },
                    minLines = 2,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("booking_dialog_notes")
                )

                Spacer(modifier = Modifier.height(4.dp))

                // Actions Cancel/Confirm
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text("취소")
                    }

                    Button(
                        onClick = {
                            if (customerName.isNotBlank() && customerPhone.isNotBlank()) {
                                onConfirm(customerName, customerPhone, notes, selectedDate, selectedTime)
                            }
                        },
                        enabled = customerName.isNotBlank() && customerPhone.isNotBlank(),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("booking_dialog_confirm_button"),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text("예약 완료 등록")
                    }
                }
            }
        }
    }
}


// ----------------------------------------------------
// TAB 2 : BUSINESS SETTINGS & CONTRACT PRICING CONFIGS
// ----------------------------------------------------
@Composable
fun SettingsTab(viewModel: BookingViewModel) {
    val df = DecimalFormat("#,###")

    val configs by viewModel.costConfigsState.collectAsStateWithLifecycle()
    val bizName by viewModel.businessName.collectAsStateWithLifecycle()
    val bizPhone by viewModel.businessPhone.collectAsStateWithLifecycle()
    val bizAddress by viewModel.businessAddress.collectAsStateWithLifecycle()

    var showAddDialog by remember { mutableStateOf(false) }
    var editingConfig by remember { mutableStateOf<com.example.data.CostConfigEntity?>(null) }

    val categories = configs.filter { it.isPerPyung }
    val extraOptions = configs.filter { !it.isPerPyung }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // --- 1. BUSINESS PROFILE ---
        item {
            Text(
                text = "업체 프로필 관리",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
            )
            Spacer(modifier = Modifier.height(8.dp))

            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.2f)),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedTextField(
                        value = bizName,
                        onValueChange = { viewModel.businessName.value = it },
                        label = { Text("업체명") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = bizPhone,
                        onValueChange = { viewModel.businessPhone.value = it },
                        label = { Text("대표 연락처") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = bizAddress,
                        onValueChange = { viewModel.businessAddress.value = it },
                        label = { Text("업체 주소") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }

        // --- 2. COST SETTING HEADLINE ---
        item {
            Row(
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "청소 분야 및 옵션 단가 설정",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                    )
                    Text(
                        text = "각 항목을 누르면 단가 수정 및 삭제가 가능히며 즉시 계산기에 동적 연동됩니다.",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.outline
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Button(
                    onClick = { showAddDialog = true },
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Icon(Icons.Filled.Add, contentDescription = "Add Item", modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("추가", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        // --- 3. PYUNG BASED RATES ---
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.15f)),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.padding(bottom = 8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Layers,
                            contentDescription = "Pyung Unit",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "기본 대청소 평당 단가 목록",
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }

                    if (categories.isEmpty()) {
                        Text(
                            text = "등록된 평당 단가 항목이 없습니다.",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.outline,
                            modifier = Modifier.padding(vertical = 12.dp)
                        )
                    } else {
                        categories.forEachIndexed { idx, config ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { editingConfig = config }
                                    .padding(vertical = 10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(
                                        text = config.name,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Medium
                                    )
                                    if (config.isSystem) {
                                        Text(
                                            text = "시스템 기본 단가",
                                            fontSize = 9.sp,
                                            color = MaterialTheme.colorScheme.outline
                                        )
                                    }
                                }
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = "₩ ${df.format(config.price)} 원 / 평",
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.secondary
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Icon(
                                        imageVector = Icons.Filled.ChevronRight,
                                        contentDescription = "Edit",
                                        tint = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f),
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                            if (idx < categories.lastIndex) {
                                Divider(color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.05f))
                            }
                        }
                    }
                }
            }
        }

        // --- 4. FLAT COSTS / EXTRA OPTIONS ---
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.15f)),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.padding(bottom = 8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.AddCircle,
                            contentDescription = "Extra option",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "선택형 추가 서비스 고정 비용 목록",
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }

                    if (extraOptions.isEmpty()) {
                        Text(
                            text = "등록된 추가 옵션 항목이 없습니다.",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.outline,
                            modifier = Modifier.padding(vertical = 12.dp)
                        )
                    } else {
                        extraOptions.forEachIndexed { idx, config ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { editingConfig = config }
                                    .padding(vertical = 10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(
                                        text = config.name,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Medium
                                    )
                                    val mappedCategory = categories.firstOrNull { it.id == config.parentCategoryId }?.name
                                    if (mappedCategory != null) {
                                        Text(
                                            text = "연결 청소: $mappedCategory",
                                            fontSize = 10.sp,
                                            color = MaterialTheme.colorScheme.primary,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    } else {
                                        Text(
                                            text = "공통 서비스 (모든 청소 분야)",
                                            fontSize = 10.sp,
                                            color = MaterialTheme.colorScheme.outline
                                        )
                                    }
                                    if (config.isSystem) {
                                        Text(
                                            text = "시스템 추가 서비스",
                                            fontSize = 9.sp,
                                            color = MaterialTheme.colorScheme.outline
                                        )
                                    }
                                }
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = "₩ ${df.format(config.price)} 원",
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.secondary
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Icon(
                                        imageVector = Icons.Filled.ChevronRight,
                                        contentDescription = "Edit",
                                        tint = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f),
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                            if (idx < extraOptions.lastIndex) {
                                Divider(color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.05f))
                            }
                        }
                    }
                }
            }
        }

        // --- 5. INITIALIZE ACTION ---
        item {
            Button(
                onClick = {
                    viewModel.resetCostConfigsToDefault()
                    viewModel.businessName.value = "클린싱크 홈케어 (CleanSync)"
                    viewModel.businessPhone.value = "1588-9999"
                    viewModel.businessAddress.value = "서울특별시 강남구 테헤란로 123, 5층"
                },
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.outline),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Filled.Settings, contentDescription = "Reset Settings", modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("기본 단가 및 설정 초기화")
            }
            Spacer(modifier = Modifier.height(24.dp))
        }
    }

    // Modal adding cost item dialog
    if (showAddDialog) {
        var newName by remember { mutableStateOf("") }
        var newPriceText by remember { mutableStateOf("") }
        var selectPerPyung by remember { mutableStateOf(false) }
        var parentCategoryIdSelection by remember { mutableStateOf<Int?>(null) }

        Dialog(onDismissRequest = { showAddDialog = false }) {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier.fillMaxWidth().padding(16.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "새 단가 및 옵션 추가",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                    )

                    OutlinedTextField(
                        value = newName,
                        onValueChange = { newName = it },
                        label = { Text("항목 이름 *") },
                        placeholder = { Text("예: 침대 피톤치드 세척 등") },
                        singleLine = true,
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = newPriceText,
                        onValueChange = { input -> newPriceText = input.filter { it.isDigit() } },
                        label = { Text("비용 (원) *") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        placeholder = { Text("예: 30000") },
                        singleLine = true,
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Column {
                        Text("단가 계산 방식 *", fontSize = 11.sp, color = MaterialTheme.colorScheme.outline)
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            OutlinedButton(
                                onClick = { selectPerPyung = true },
                                modifier = Modifier
                                    .weight(1f)
                                    .background(
                                        if (selectPerPyung) MaterialTheme.colorScheme.primaryContainer else Color.Transparent,
                                        RoundedCornerShape(8.dp)
                                    ),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text("평당 단가")
                            }
                            OutlinedButton(
                                onClick = { selectPerPyung = false },
                                modifier = Modifier
                                    .weight(1f)
                                    .background(
                                        if (!selectPerPyung) MaterialTheme.colorScheme.primaryContainer else Color.Transparent,
                                        RoundedCornerShape(8.dp)
                                    ),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text("고정 추가비")
                            }
                        }
                    }

                    if (!selectPerPyung) {
                        Column {
                            Text("연결할 기본 청소 분야 (1:N 맵핑)", fontSize = 11.sp, color = MaterialTheme.colorScheme.outline)
                            Spacer(modifier = Modifier.height(6.dp))
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 2.dp)
                            ) {
                                // "공통 적용" Option
                                val isCommon = parentCategoryIdSelection == null
                                Card(
                                    colors = CardDefaults.cardColors(
                                        containerColor = if (isCommon) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.2f)
                                    ),
                                    border = if (isCommon) BorderStroke(1.dp, MaterialTheme.colorScheme.secondary) else null,
                                    modifier = Modifier
                                        .clickable { parentCategoryIdSelection = null }
                                ) {
                                    Text(
                                        text = "공통 적용",
                                        fontSize = 11.sp,
                                        fontWeight = if (isCommon) FontWeight.Bold else FontWeight.Normal,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                    )
                                }

                                categories.forEach { cat ->
                                    val isSelectedCat = parentCategoryIdSelection == cat.id
                                    Card(
                                        colors = CardDefaults.cardColors(
                                            containerColor = if (isSelectedCat) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.2f)
                                        ),
                                        border = if (isSelectedCat) BorderStroke(1.dp, MaterialTheme.colorScheme.primary) else null,
                                        modifier = Modifier
                                            .clickable { parentCategoryIdSelection = cat.id }
                                    ) {
                                        Text(
                                            text = cat.name,
                                            fontSize = 11.sp,
                                            fontWeight = if (isSelectedCat) FontWeight.Bold else FontWeight.Normal,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        OutlinedButton(
                            onClick = { showAddDialog = false },
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("취소")
                        }

                        Button(
                            onClick = {
                                val priceValue = newPriceText.toLongOrNull() ?: 0L
                                if (newName.isNotBlank()) {
                                    viewModel.addCostConfig(
                                        newName,
                                        priceValue,
                                        selectPerPyung,
                                        if (selectPerPyung) null else parentCategoryIdSelection
                                    )
                                    showAddDialog = false
                                }
                            },
                            enabled = newName.isNotBlank() && newPriceText.isNotBlank(),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("추가 등록")
                        }
                    }
                }
            }
        }
    }

    // Modal editing/removing cost item dialog
    if (editingConfig != null) {
        val config = editingConfig!!
        var nameEdit by remember { mutableStateOf(config.name) }
        var priceEditStr by remember { mutableStateOf(config.price.toString()) }
        var parentCategoryIdEditSelection by remember { mutableStateOf<Int?>(config.parentCategoryId) }

        Dialog(onDismissRequest = { editingConfig = null }) {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier.fillMaxWidth().padding(16.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "비용 설정 변경 및 삭제",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                    )

                    OutlinedTextField(
                        value = nameEdit,
                        onValueChange = { nameEdit = it },
                        label = { Text("항목 이름 *") },
                        singleLine = true,
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = priceEditStr,
                        onValueChange = { input -> priceEditStr = input.filter { it.isDigit() } },
                        label = { Text(if (config.isPerPyung) "평당 비용 (원) *" else "고정 추가 비용 (원) *") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    )

                    if (!config.isPerPyung) {
                        Column {
                            Text("연결할 기본 청소 분야 (1:N 맵핑)", fontSize = 11.sp, color = MaterialTheme.colorScheme.outline)
                            Spacer(modifier = Modifier.height(6.dp))
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 2.dp)
                            ) {
                                // "공통 적용" Option
                                val isCommon = parentCategoryIdEditSelection == null
                                Card(
                                    colors = CardDefaults.cardColors(
                                        containerColor = if (isCommon) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.2f)
                                    ),
                                    border = if (isCommon) BorderStroke(1.dp, MaterialTheme.colorScheme.secondary) else null,
                                    modifier = Modifier
                                        .clickable { parentCategoryIdEditSelection = null }
                                ) {
                                    Text(
                                        text = "공통 적용",
                                        fontSize = 11.sp,
                                        fontWeight = if (isCommon) FontWeight.Bold else FontWeight.Normal,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                    )
                                }

                                categories.forEach { cat ->
                                    val isSelectedCat = parentCategoryIdEditSelection == cat.id
                                    Card(
                                        colors = CardDefaults.cardColors(
                                            containerColor = if (isSelectedCat) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.2f)
                                        ),
                                        border = if (isSelectedCat) BorderStroke(1.dp, MaterialTheme.colorScheme.primary) else null,
                                        modifier = Modifier
                                            .clickable { parentCategoryIdEditSelection = cat.id }
                                    ) {
                                        Text(
                                            text = cat.name,
                                            fontSize = 11.sp,
                                            fontWeight = if (isSelectedCat) FontWeight.Bold else FontWeight.Normal,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Button(
                            onClick = {
                                viewModel.deleteCostConfig(config)
                                editingConfig = null
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Filled.Delete, contentDescription = "Delete config item", modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("삭제")
                        }

                        Button(
                            onClick = {
                                val updatedPrice = priceEditStr.toLongOrNull() ?: 0L
                                if (nameEdit.isNotBlank()) {
                                    viewModel.updateCostConfig(
                                        config.copy(
                                            name = nameEdit,
                                            price = updatedPrice,
                                            parentCategoryId = if (config.isPerPyung) null else parentCategoryIdEditSelection
                                        )
                                    )
                                    editingConfig = null
                                }
                            },
                            enabled = nameEdit.isNotBlank() && priceEditStr.isNotBlank(),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("저장 완료")
                        }
                    }

                    OutlinedButton(
                        onClick = { editingConfig = null },
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("닫기 (취소)")
                    }
                }
            }
        }
    }
}
