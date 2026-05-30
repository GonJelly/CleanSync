package com.example.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface CostConfigDao {
    @Query("SELECT * FROM cost_configs ORDER BY id ASC")
    fun getAllCostConfigs(): Flow<List<CostConfigEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCostConfig(config: CostConfigEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCostConfigs(configs: List<CostConfigEntity>)

    @Update
    suspend fun updateCostConfig(config: CostConfigEntity)

    @Delete
    suspend fun deleteCostConfig(config: CostConfigEntity)

    @Query("DELETE FROM cost_configs WHERE id = :id")
    suspend fun deleteCostConfigById(id: Int)
}
