package com.drivepro.app.data.mapper

import com.drivepro.app.data.local.entity.ExclusionEntity
import com.drivepro.app.domain.model.Exclusion

fun ExclusionEntity.toDomain(): Exclusion = Exclusion(
    id = id,
    type = type,
    value = value,
    enabled = enabled,
    createdAt = createdAt
)
