package com.toolbox.multitool.data.network

import retrofit2.http.GET
import retrofit2.http.Path

interface CurrencyApi {
    @GET("v6/latest/{base}")
    suspend fun latest(@Path("base") base: String): CurrencyResponse
}
