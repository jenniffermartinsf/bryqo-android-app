package com.jenniffermartinsf.bryqo.core.data.database.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import com.jenniffermartinsf.bryqo.core.data.database.model.UserStateEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface UserStateDao {
    @Query("SELECT * FROM user_state WHERE id = ${UserStateEntity.SINGLE_ROW_ID}")
    fun observe(): Flow<UserStateEntity?>

    @Query("SELECT * FROM user_state WHERE id = ${UserStateEntity.SINGLE_ROW_ID}")
    suspend fun get(): UserStateEntity?

    @Upsert
    suspend fun upsert(entity: UserStateEntity)
}
