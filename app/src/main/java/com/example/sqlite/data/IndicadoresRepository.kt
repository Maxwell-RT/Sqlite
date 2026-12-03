package com.example.sqlite.data

import android.content.Context
import com.example.sqlite.data.remote.ApiClient
import com.example.sqlite.data.remote.api.IndicadoresApi
import com.example.sqlite.data.remote.dto.IndicadoresDto
import com.google.gson.Gson

data class Indicadores(val datos: IndicadoresDto, val desdeCache: Boolean)

class IndicadoresRepository(context: Context, private val api: IndicadoresApi) {
    private val prefs = context.applicationContext.getSharedPreferences("teqruta_indicadores", Context.MODE_PRIVATE)
    private val gson = Gson()

    suspend fun obtener(): Indicadores {
        return try {
            val datos = api.indicadores()
            prefs.edit().putString(KEY, gson.toJson(datos)).apply()
            Indicadores(datos, desdeCache = false)
        } catch (e: Exception) {
            val guardado = prefs.getString(KEY, null)?.let { runCatching { gson.fromJson(it, IndicadoresDto::class.java) }.getOrNull() }
                ?: throw IllegalStateException("No se pudieron obtener los indicadores: ${ApiClient.mensajeDeError(e)}", e)
            Indicadores(guardado, desdeCache = true)
        }
    }

    private companion object {
        const val KEY = "ultimo"
    }
}
