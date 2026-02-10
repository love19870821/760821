package com.toolbox.multitool.data.repository

import com.toolbox.multitool.data.db.SettingsDao
import com.toolbox.multitool.data.db.SettingsEntity
import javax.inject.Inject

class SettingsRepository @Inject constructor(
    private val dao: SettingsDao
) {
    suspend fun getSettings(): SettingsEntity = dao.getSettings() ?: SettingsEntity()

    suspend fun saveSettings(entity: SettingsEntity) = dao.upsert(entity)
}
