package com.drivepro.app.domain.repository

import com.drivepro.app.domain.model.Exclusion
import com.drivepro.app.domain.model.ExclusionType
import kotlinx.coroutines.flow.Flow

interface ExclusionRepository {

    fun observeAll(): Flow<List<Exclusion>>

    /** Only adds a rule the drive has none of, so a rule the user removed stays removed. */
    suspend fun ensureDefaults(chatId: Long)

    suspend fun getEnabled(chatId: Long): List<Exclusion>

    suspend fun add(type: ExclusionType, value: String): Exclusion

    suspend fun setEnabled(id: String, enabled: Boolean)

    suspend fun remove(id: String)
}
