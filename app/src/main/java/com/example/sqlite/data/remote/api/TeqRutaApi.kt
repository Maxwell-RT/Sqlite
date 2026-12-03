package com.example.sqlite.data.remote.api

import com.example.sqlite.data.remote.dto.CalculoResponseDto
import com.example.sqlite.data.remote.dto.CatalogoDto
import com.example.sqlite.data.remote.dto.HealthDto
import com.example.sqlite.data.remote.dto.TrasladoRequestDto
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT

interface TeqRutaApi {
    @GET("api/health")
    suspend fun health(): HealthDto

    @PUT("api/catalogo")
    suspend fun publicarCatalogo(@Body catalogo: CatalogoDto): Response<Unit>

    @POST("api/traslados/calcular")
    suspend fun calcular(@Body traslado: TrasladoRequestDto): CalculoResponseDto
}
