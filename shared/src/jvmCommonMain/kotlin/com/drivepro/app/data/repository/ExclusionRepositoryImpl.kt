package com.drivepro.app.data.repository

import com.drivepro.app.core.common.SafeLog
import com.drivepro.app.core.files.MimeTypes
import com.drivepro.app.data.local.dao.ExclusionDao
import com.drivepro.app.data.local.entity.ExclusionEntity
import com.drivepro.app.data.mapper.toDomain
import com.drivepro.app.domain.model.Exclusion
import com.drivepro.app.domain.model.ExclusionType
import com.drivepro.app.domain.repository.ExclusionRepository
import com.drivepro.app.domain.repository.TransferRepository
import com.drivepro.app.domain.usecase.EvaluateExclusionsUseCase
import com.drivepro.app.domain.usecase.ExclusionCandidate
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import java.util.UUID

@OptIn(ExperimentalCoroutinesApi::class)
class ExclusionRepositoryImpl(
    private val exclusionDao: ExclusionDao,
    private val activeChannel: ActiveChannel,
    private val transferRepository: TransferRepository,
    private val evaluateExclusions: EvaluateExclusionsUseCase
) : ExclusionRepository {

    override fun observeAll(): Flow<List<Exclusion>> =
        activeChannel.observe().flatMapLatest { chatId ->
            exclusionDao.observeAll(chatId).map { list -> list.map { it.toDomain() } }
        }

    override suspend fun ensureDefaults(chatId: Long) {
        if (exclusionDao.countByType(chatId, ExclusionType.HIDDEN) > 0) return

        exclusionDao.upsert(
            ExclusionEntity(
                id = UUID.randomUUID().toString(),
                chatId = chatId,
                type = ExclusionType.HIDDEN,
                value = HIDDEN_PREFIX,
                enabled = true,
                createdAt = System.currentTimeMillis()
            )
        )

        SafeLog.d(TAG, "Seeded the default hidden-file exclusion")
    }

    override suspend fun getEnabled(chatId: Long): List<Exclusion> =
        exclusionDao.enabled(chatId).map { it.toDomain() }

    override suspend fun add(type: ExclusionType, value: String): Exclusion {
        val entity = ExclusionEntity(
            id = UUID.randomUUID().toString(),
            chatId = activeChannel.id(),
            type = type,
            value = value.trim(),
            enabled = true,
            createdAt = System.currentTimeMillis()
        )

        exclusionDao.upsert(entity)
        entity.chatId?.let { cancelExcludedBackups(it) }
        return entity.toDomain()
    }

    override suspend fun setEnabled(id: String, enabled: Boolean) {
        exclusionDao.setEnabled(id, enabled)
        if (enabled) activeChannel.id()?.let { cancelExcludedBackups(it) }
    }

    private suspend fun cancelExcludedBackups(chatId: Long) {
        val exclusions = getEnabled(chatId)

        transferRepository.cancelWaitingBackups(chatId) { path, sizeBytes ->
            val name = path.substringAfterLast('/').substringAfterLast('\\')

            evaluateExclusions(
                ExclusionCandidate(
                    absolutePath = path,
                    sizeBytes = sizeBytes,
                    mimeType = MimeTypes.fromFileName(name),
                    isHidden = name.startsWith('.')
                ),
                exclusions
            )
        }
    }

    override suspend fun remove(id: String) = exclusionDao.delete(id)

    private companion object {
        const val TAG = "ExclusionRepository"
        const val HIDDEN_PREFIX = "."
    }
}
