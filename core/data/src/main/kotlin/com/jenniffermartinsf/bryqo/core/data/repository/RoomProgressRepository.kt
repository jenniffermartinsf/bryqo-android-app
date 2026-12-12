package com.jenniffermartinsf.bryqo.core.data.repository

import com.jenniffermartinsf.bryqo.core.data.database.dao.UserStateDao
import com.jenniffermartinsf.bryqo.core.data.database.model.toDomain
import com.jenniffermartinsf.bryqo.core.data.database.model.toEntity
import com.jenniffermartinsf.bryqo.domain.model.UserState
import com.jenniffermartinsf.bryqo.domain.repository.ProgressRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class RoomProgressRepository @Inject constructor(
    private val dao: UserStateDao,
) : ProgressRepository {
    private val mutex = Mutex()

    override val userState: Flow<UserState> = dao.observe()
        .map { it?.toDomain() ?: UserState() }
        .distinctUntilChanged()

    override suspend fun update(transform: (UserState) -> UserState): UserState = mutex.withLock {
        val current = dao.get()?.toDomain() ?: UserState()
        val updated = transform(current)
        if (updated != current) dao.upsert(updated.toEntity())
        updated
    }
}
