package com.toolbox.multitool.data.db

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(
    entities = [CalculatorHistoryEntity::class, SettingsEntity::class, CurrencyRateEntity::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun calculatorHistoryDao(): CalculatorHistoryDao
    abstract fun settingsDao(): SettingsDao
    abstract fun currencyRateDao(): CurrencyRateDao
}
