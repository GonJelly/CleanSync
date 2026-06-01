package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.io.Serializable

@Entity(tableName = "cost_configs")
data class CostConfigEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val price: Long,
    val isPerPyung: Boolean, // true if rate per pyung, false if flat/fixed additional fee
    val isSystem: Boolean = false, // If true, it is one of the initial default items
    val parentCategoryId: Int? = null, // 1:N mapping linking an additional service to a base category
    val mappedExtraIds: String? = null // Comma-separated list of additional service IDs mapped (N:N) to this category
) : Serializable
