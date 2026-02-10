package com.toolbox.multitool.data.db

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "currency_rates")
data class CurrencyRateEntity(
    @PrimaryKey val base: String,
    val updatedAt: Long,
    val ratesJson: String
)
