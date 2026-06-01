package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.io.Serializable

@Entity(tableName = "bookings")
data class BookingEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val customerName: String,
    val customerPhone: String,
    val cleaningType: String, // 일반 청소, 이사/입주 청소, 사무실 청소
    val pyung: Int, // 평수 (예: 10평, 24평, 32평 등)
    val date: String, // YYYY-MM-DD
    val endDate: String = "", // YYYY-MM-DD (End of period)
    val time: String, // HH:MM
    val extraWindow: Boolean = false, // 창틀/전문 창 청소
    val extraBalcony: Boolean = false, // 베란다 추가 청소
    val extraGrease: Boolean = false, // 주방 기름때 집중 제거
    val extraDisinfect: Boolean = false, // 피톤치드 살균 소독
    val extraTrash: Boolean = false, // 쓰레기 수거 및 처리
    val notes: String = "", // 요청 사항
    val status: String = "대기중", // 대기중, 예약확정, 청소완료, 취소됨
    val estimatedPrice: Long, // 계산된 금액 (원)
    val timestamp: Long = System.currentTimeMillis()
) : Serializable
