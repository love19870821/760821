package com.toolbox.multitool.data.db

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "settings")
data class SettingsEntity(
    @PrimaryKey val id: Int = 1,
    val outputFormat: String = "PNG",
    val defaultExportFolder: String = "多功能工具箱",
    val morningTextSize: Float = 32f,
    val morningTextColor: String = "#FFFFFF"
)
