package com.toolbox.multitool.data.network

import com.squareup.moshi.Json

data class CurrencyResponse(
    @Json(name = "time_last_update_unix") val updatedAt: Long,
    @Json(name = "base_code") val baseCode: String,
    val rates: Map<String, Double>
)
