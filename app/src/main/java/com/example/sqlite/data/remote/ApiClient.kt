package com.example.sqlite.data.remote

import com.example.sqlite.data.remote.dto.ErrorDto
import com.google.gson.Gson
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.HttpException
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.io.IOException
import java.util.concurrent.TimeUnit

object ApiClient {
    private val gson = Gson()

    fun okHttp(registrarTrafico: Boolean): OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(10, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .apply {
            if (registrarTrafico) {
                addInterceptor(HttpLoggingInterceptor().apply { level = HttpLoggingInterceptor.Level.BODY })
            }
        }
        .build()

    fun <T> crear(baseUrl: String, servicio: Class<T>, cliente: OkHttpClient = okHttp(false)): T =
        Retrofit.Builder()
            .baseUrl(if (baseUrl.endsWith("/")) baseUrl else "$baseUrl/")
            .client(cliente)
            .addConverterFactory(GsonConverterFactory.create(gson))
            .build()
            .create(servicio)

    fun mensajeDeError(e: Throwable): String = when (e) {
        is HttpException -> {
            val cuerpo = runCatching { e.response()?.errorBody()?.string() }.getOrNull()
            val error = runCatching { gson.fromJson(cuerpo, ErrorDto::class.java)?.error }.getOrNull()
            error ?: "El servidor respondió con error ${e.code()}"
        }
        is IOException -> "No se pudo conectar con el servidor"
        else -> e.message ?: "Error desconocido"
    }
}
