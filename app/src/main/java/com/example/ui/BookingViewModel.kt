package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.BookingEntity
import com.example.data.BookingRepository
import com.example.data.CostConfigEntity
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class BookingViewModel(val repository: BookingRepository) : ViewModel() {

    // --- Search & Filter States ---
    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _statusFilter = MutableStateFlow("전체") // 전체, 대기중, 예약확정, 청소완료, 취소됨
    val statusFilter: StateFlow<String> = _statusFilter.asStateFlow()

    val bookingsState: StateFlow<List<BookingEntity>> = repository.allBookings
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val filteredBookingsState: StateFlow<List<BookingEntity>> = combine(
        bookingsState,
        searchQuery,
        statusFilter
    ) { bookings, search, filter ->
        bookings.filter { booking ->
            val matchQuery = booking.customerName.contains(search, ignoreCase = true) ||
                    booking.customerPhone.contains(search) ||
                    booking.notes.contains(search, ignoreCase = true)
            
            val matchStatus = if (filter == "전체") true else booking.status == filter
            
            matchQuery && matchStatus
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    // --- Pricing Configuration (Persisted in Database) ---
    val costConfigsState: StateFlow<List<CostConfigEntity>> = repository.allCostConfigs
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // Bridge standard mutable flows for settings screen logic & compatibility if needed,
    // but we can also sync edits directly to Room!
    
    // Contact metadata
    val businessName = MutableStateFlow("클린싱크 홈케어 (CleanSync)")
    val businessPhone = MutableStateFlow("1588-9999")
    val businessAddress = MutableStateFlow("서울특별시 강남구 테헤란로 123, 5층")

    // --- Dynamic Calculator Inputs ---
    val calcSelectedCategoryId = MutableStateFlow<Int?>(null)
    val calcPyung = MutableStateFlow(24) // 기본값 24평
    val selectedExtraConfigIds = MutableStateFlow<Set<Int>>(emptySet())
    val calcCleanerCosts = MutableStateFlow<List<Long>>(emptyList())

    fun addCleaner(defaultCost: Long = 100000L) {
        calcCleanerCosts.value = calcCleanerCosts.value + defaultCost
    }

    fun removeCleaner() {
        val current = calcCleanerCosts.value
        if (current.isNotEmpty()) {
            calcCleanerCosts.value = current.dropLast(1)
        }
    }

    fun updateCleanerCost(index: Int, cost: Long) {
        val current = calcCleanerCosts.value.toMutableList()
        if (index in current.indices) {
            current[index] = cost
            calcCleanerCosts.value = current
        }
    }

    // Backwards compatibility flows to prevent build errors in old components if they are resolved directly
    val generalRate = costConfigsState.map { list -> list.firstOrNull { it.name.startsWith("일반") }?.price ?: 11000L }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 11000L)
    val deepRate = costConfigsState.map { list -> list.firstOrNull { it.name.contains("입주") || it.name.contains("이사") }?.price ?: 16000L }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 16000L)
    val officeRate = costConfigsState.map { list -> list.firstOrNull { it.name.contains("사무실") }?.price ?: 13000L }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 13000L)

    val windowPrice = costConfigsState.map { list -> list.firstOrNull { it.name.contains("유리창") }?.price ?: 40000L }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 40000L)
    val balconyPrice = costConfigsState.map { list -> list.firstOrNull { it.name.contains("베란다") }?.price ?: 50000L }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 50000L)
    val greasePrice = costConfigsState.map { list -> list.firstOrNull { it.name.contains("기름때") }?.price ?: 35000L }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 35000L)
    val disinfectPrice = costConfigsState.map { list -> list.firstOrNull { it.name.contains("소독") || it.name.contains("피톤치드") }?.price ?: 30000L }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 30000L)
    val trashPrice = costConfigsState.map { list -> list.firstOrNull { it.name.contains("쓰레기") }?.price ?: 25000L }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 25000L)

    private suspend fun seedDefaultConfigs() {
        val ext1 = repository.insertCostConfig(CostConfigEntity(name = "유리창/창틀 특수 집중 클리닝", price = 40000L, isPerPyung = false, isSystem = true))
        val ext2 = repository.insertCostConfig(CostConfigEntity(name = "베란다 타일 물청소", price = 50000L, isPerPyung = false, isSystem = true))
        val ext3 = repository.insertCostConfig(CostConfigEntity(name = "주방 찌든 후드 & 기름때 박멸", price = 35000L, isPerPyung = false, isSystem = true))
        val ext4 = repository.insertCostConfig(CostConfigEntity(name = "천연 살균 소독 (피톤치드 케어)", price = 30000L, isPerPyung = false, isSystem = true))
        val ext5 = repository.insertCostConfig(CostConfigEntity(name = "대량 방치 쓰레기 수거 및 폐기 처리", price = 25000L, isPerPyung = false, isSystem = true))

        val generalExtras = "$ext2,$ext4"
        val moveExtras = "$ext1,$ext4,$ext5"
        val officeExtras = "$ext3,$ext4"

        repository.insertCostConfig(CostConfigEntity(name = "일반 청소", price = 11000L, isPerPyung = true, isSystem = true, mappedExtraIds = generalExtras))
        repository.insertCostConfig(CostConfigEntity(name = "이사/입주 청소", price = 16000L, isPerPyung = true, isSystem = true, mappedExtraIds = moveExtras))
        repository.insertCostConfig(CostConfigEntity(name = "사무실 청소", price = 13000L, isPerPyung = true, isSystem = true, mappedExtraIds = officeExtras))
    }

    // Prepopulate DB on first view/creation
    init {
        viewModelScope.launch {
            repository.allCostConfigs.first().let { configs ->
                if (configs.isEmpty()) {
                    seedDefaultConfigs()
                }
            }
        }
    }

    // Dynamic Price Calculation output flow
    val currentCalculationState: StateFlow<PriceBreakdown> = combine(
        costConfigsState,
        calcSelectedCategoryId,
        calcPyung,
        selectedExtraConfigIds,
        calcCleanerCosts
    ) { configs, selectedCategoryId, py, selectedExtraIds, cleanerCosts ->
        val categories = configs.filter { it.isPerPyung }
        val activeCategory = configs.firstOrNull { it.id == selectedCategoryId && it.isPerPyung }
            ?: categories.firstOrNull()
            ?: CostConfigEntity(name = "일반 청소", price = 11000L, isPerPyung = true, isSystem = true)

        val ratePerPyung = activeCategory.price
        val basePrice = ratePerPyung * py

        val activeExtraIds = activeCategory.mappedExtraIds?.split(",")?.mapNotNull { it.trim().toIntOrNull() } ?: emptyList()
        val selectedExtras = configs.filter {
            it.id in selectedExtraIds && !it.isPerPyung && it.id in activeExtraIds
        }
        val extraPrice = selectedExtras.sumOf { it.price }

        val cleanerCount = cleanerCosts.size
        val cleanerLaborPrice = cleanerCosts.sum()
        val cleanerLaborRate = if (cleanerCount > 0) cleanerLaborPrice / cleanerCount else 0L

        val sum = basePrice + extraPrice + cleanerLaborPrice
        val vat = (sum * 0.1).toLong() // 10% VAT
        val total = sum + vat

        PriceBreakdown(
            baseRate = ratePerPyung,
            basePrice = basePrice,
            extraPrice = extraPrice,
            cleanerCount = cleanerCount,
            cleanerLaborRate = cleanerLaborRate,
            cleanerLaborPrice = cleanerLaborPrice,
            subtotal = sum,
            vat = vat,
            total = total,
            pyung = py,
            cleaningType = activeCategory.name,
            selectedExtrasNames = selectedExtras.joinToString(", ") { it.name },
            individualCleanerCosts = cleanerCosts
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = PriceBreakdown()
    )

    // --- Statistics Flow (Dynamic computations) ---
    val statisticsState: StateFlow<BookingStats> = bookingsState.map { list ->
        val totalCount = list.size
        val pendingCount = list.count { it.status == "대기중" }
        val confirmedCount = list.count { it.status == "예약확정" }
        val completedCount = list.count { it.status == "청소완료" }
        val cancelledCount = list.count { it.status == "취소됨" }

        // Projected target is Confirmed + Completed prices
        val totalRevenue = list.filter { it.status == "예약확정" || it.status == "청소완료" }
            .sumOf { it.estimatedPrice }

        BookingStats(
            totalBookings = totalCount,
            pendingBookings = pendingCount,
            confirmedBookings = confirmedCount,
            completedBookings = completedCount,
            cancelledBookings = cancelledCount,
            revenueProjection = totalRevenue
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = BookingStats()
    )

    // --- Operations ---
    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun updateStatusFilter(filter: String) {
        _statusFilter.value = filter
    }

    // Dynamic cost operations
    fun addCostConfig(name: String, price: Long, isPerPyung: Boolean, parentCategoryId: Int? = null, mappedExtraIds: String? = null) {
        viewModelScope.launch {
            repository.insertCostConfig(
                CostConfigEntity(
                    name = name,
                    price = price,
                    isPerPyung = isPerPyung,
                    isSystem = false,
                    parentCategoryId = parentCategoryId,
                    mappedExtraIds = mappedExtraIds
                )
            )
        }
    }

    fun updateCostConfig(config: CostConfigEntity) {
        viewModelScope.launch {
            repository.updateCostConfig(config)
        }
    }

    fun deleteCostConfig(config: CostConfigEntity) {
        viewModelScope.launch {
            repository.deleteCostConfig(config)
            // Deselect from active calculator inputs if deleted
            if (config.id in selectedExtraConfigIds.value) {
                selectedExtraConfigIds.value = selectedExtraConfigIds.value - config.id
            }
            if (config.id == calcSelectedCategoryId.value) {
                calcSelectedCategoryId.value = null
            }
        }
    }

    fun resetCostConfigsToDefault() {
        viewModelScope.launch {
            // Delete all current configs
            costConfigsState.value.forEach {
                repository.deleteCostConfig(it)
            }
            // Seed defaults with 1:N mapping relationships
            seedDefaultConfigs()
            selectedExtraConfigIds.value = emptySet()
            calcSelectedCategoryId.value = null
        }
    }

    fun saveBooking(
        name: String,
        phone: String,
        notes: String,
        date: String,
        endDate: String,
        time: String,
        priceBreakdown: PriceBreakdown,
        onSuccess: () -> Unit
    ) {
        viewModelScope.launch {
            // Enrich notes with dynamic optional services selected and cleaner config
            var enrichedNotes = notes
            if (priceBreakdown.selectedExtrasNames.isNotEmpty()) {
                enrichedNotes = "[[선택 추가 서비스: ${priceBreakdown.selectedExtrasNames}]]\n$enrichedNotes"
            }
            if (priceBreakdown.cleanerCount > 0) {
                val details = priceBreakdown.individualCleanerCosts.mapIndexed { idx, cost -> "헬퍼 ${idx + 1}:${cost}원" }.joinToString(", ")
                enrichedNotes = "[[청소 인원: ${priceBreakdown.cleanerCount}명, 인건비: ${priceBreakdown.cleanerLaborPrice}원 ($details)]]\n$enrichedNotes"
            }

            val booking = BookingEntity(
                customerName = name,
                customerPhone = phone,
                cleaningType = priceBreakdown.cleaningType,
                pyung = priceBreakdown.pyung,
                date = date,
                endDate = endDate,
                time = time,
                // Default flags for backwards compatibility or display
                extraWindow = priceBreakdown.selectedExtrasNames.contains("유리창"),
                extraBalcony = priceBreakdown.selectedExtrasNames.contains("베란다"),
                extraGrease = priceBreakdown.selectedExtrasNames.contains("기름때"),
                extraDisinfect = priceBreakdown.selectedExtrasNames.contains("소독") || priceBreakdown.selectedExtrasNames.contains("피톤치드"),
                extraTrash = priceBreakdown.selectedExtrasNames.contains("쓰레기"),
                notes = enrichedNotes,
                status = "대기중",
                estimatedPrice = priceBreakdown.total
            )
            repository.insertBooking(booking)
            onSuccess()
        }
    }

    fun updateBookingStatus(bookingId: Int, newStatus: String) {
        viewModelScope.launch {
            val existing = repository.getBookingById(bookingId)
            if (existing != null) {
                val updated = existing.copy(status = newStatus)
                repository.updateBooking(updated)
            }
        }
    }

    fun updateBookingDetails(booking: BookingEntity) {
        viewModelScope.launch {
            repository.updateBooking(booking)
        }
    }

    fun deleteBooking(bookingId: Int) {
        viewModelScope.launch {
            repository.deleteBookingById(bookingId)
        }
    }

    // Reset current calculation inputs after saving a booking
    fun resetCalculator() {
        calcSelectedCategoryId.value = null
        calcPyung.value = 24
        selectedExtraConfigIds.value = emptySet()
        calcCleanerCosts.value = emptyList()
    }
}

// Helper state classes
data class PriceBreakdown(
    val baseRate: Long = 11000L,
    val basePrice: Long = 0L,
    val extraPrice: Long = 0L,
    val cleanerCount: Int = 0,
    val cleanerLaborRate: Long = 0L,
    val cleanerLaborPrice: Long = 0L,
    val subtotal: Long = 0L,
    val vat: Long = 0L,
    val total: Long = 0L,
    val pyung: Int = 24,
    val cleaningType: String = "일반 청소",
    val selectedExtrasNames: String = "",
    val individualCleanerCosts: List<Long> = emptyList()
)

data class BookingStats(
    val totalBookings: Int = 0,
    val pendingBookings: Int = 0,
    val confirmedBookings: Int = 0,
    val completedBookings: Int = 0,
    val cancelledBookings: Int = 0,
    val revenueProjection: Long = 0L
)

@Suppress("UNCHECKED_CAST")
class BookingViewModelFactory(private val repository: BookingRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(BookingViewModel::class.java)) {
            return BookingViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
