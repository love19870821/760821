package com.toolbox.multitool.data.repository

import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import com.toolbox.multitool.data.db.CurrencyRateDao
import com.toolbox.multitool.data.db.CurrencyRateEntity
import com.toolbox.multitool.data.network.CurrencyApi
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject

class CurrencyRepository @Inject constructor(
    private val api: CurrencyApi,
    private val dao: CurrencyRateDao,
    private val moshi: Moshi
) {
    private val mapAdapter = moshi.adapter<Map<String, Double>>(
        Types.newParameterizedType(Map::class.java, String::class.java, Double::class.javaObjectType)
    )

    suspend fun fetchRates(base: String, forceRefresh: Boolean): CurrencyRateEntity? = withContext(Dispatchers.IO) {
        val cached = dao.getByBase(base)
        val shouldFetch = forceRefresh || cached == null || isStale(cached.updatedAt)
        if (shouldFetch) {
            return@withContext try {
                val response = api.latest(base)
                val entity = CurrencyRateEntity(
                    base = response.baseCode,
                    updatedAt = response.updatedAt * 1000,
                    ratesJson = mapAdapter.toJson(response.rates)
                )
                dao.upsert(entity)
                entity
            } catch (ex: Exception) {
                cached
            }
        }
        cached
    }

    fun parseRates(entity: CurrencyRateEntity?): Map<String, Double> {
        if (entity == null) return emptyMap()
        return mapAdapter.fromJson(entity.ratesJson).orEmpty()
    }

    private fun isStale(updatedAtMillis: Long): Boolean {
        val oneDay = 24 * 60 * 60 * 1000L
        return System.currentTimeMillis() - updatedAtMillis > oneDay
    }
}
