package com.example.sqlite.data.remote.api

import com.example.sqlite.data.remote.dto.IndicadoresDto
import retrofit2.http.GET

interface IndicadoresApi {
    @GET("api")
    suspend fun indicadores(): IndicadoresDto

    companion object {
        const val BASE_URL = "https://mindicador.cl/"
    }
}
