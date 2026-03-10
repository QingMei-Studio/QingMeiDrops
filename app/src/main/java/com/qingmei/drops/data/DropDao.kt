package com.qingmei.drops.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface DropDao {
    @Query("SELECT * FROM drops_table ORDER BY id DESC")
    fun getAllDrops(): Flow<List<DropEntity>>

    @Insert
    suspend fun insertDrop(drop: DropEntity)

    // 👉 新增：用于更新（修改或抹去）已有水滴
    @Update
    suspend fun updateDrop(drop: DropEntity)
}