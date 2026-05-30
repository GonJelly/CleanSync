package com.example.data

import kotlinx.coroutines.flow.Flow

class BookingRepository(
    private val bookingDao: BookingDao,
    private val costConfigDao: CostConfigDao
) {
    val allBookings: Flow<List<BookingEntity>> = bookingDao.getAllBookings()

    // --- Cost Configs ---
    val allCostConfigs: Flow<List<CostConfigEntity>> = costConfigDao.getAllCostConfigs()

    suspend fun insertCostConfig(config: CostConfigEntity): Long {
        return costConfigDao.insertCostConfig(config)
    }

    suspend fun insertCostConfigs(configs: List<CostConfigEntity>) {
        costConfigDao.insertCostConfigs(configs)
    }

    suspend fun updateCostConfig(config: CostConfigEntity) {
        costConfigDao.updateCostConfig(config)
    }

    suspend fun deleteCostConfig(config: CostConfigEntity) {
        costConfigDao.deleteCostConfig(config)
    }

    suspend fun deleteCostConfigById(id: Int) {
        costConfigDao.deleteCostConfigById(id)
    }

    // --- Bookings ---
    suspend fun getBookingById(id: Int): BookingEntity? {
        return bookingDao.getBookingById(id)
    }

    suspend fun insertBooking(booking: BookingEntity): Long {
        return bookingDao.insertBooking(booking)
    }

    suspend fun updateBooking(booking: BookingEntity) {
        bookingDao.updateBooking(booking)
    }

    suspend fun deleteBooking(booking: BookingEntity) {
        bookingDao.deleteBooking(booking)
    }

    suspend fun deleteBookingById(id: Int) {
        bookingDao.deleteBookingById(id)
    }
}
