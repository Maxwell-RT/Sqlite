package com.example.sqlite.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.sqlite.data.AdminRepository
import com.example.sqlite.data.Indicadores
import com.example.sqlite.data.IndicadoresRepository
import com.example.sqlite.data.Reporte
import com.example.sqlite.data.TrasladoRepository
import com.example.sqlite.util.Fmt
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface IndicadoresUiState {
    data object Cargando : IndicadoresUiState
    data class Listo(val indicadores: Indicadores) : IndicadoresUiState
    data class Error(val mensaje: String) : IndicadoresUiState
}

class GerenciaViewModel(
    private val repo: TrasladoRepository,
    admin: AdminRepository,
    private val indicadoresRepo: IndicadoresRepository,
) : ViewModel() {
    val desde = MutableStateFlow(Fmt.primerDiaMes())
    val hasta = MutableStateFlow(Fmt.hoy())

    val reporte: StateFlow<Reporte?> =
        combine(repo.todosCerrados(), admin.catalogo, desde, hasta) { lista, cat, d, h ->
            val desdeTs = Fmt.inicioDia(d)
            val hastaTs = Fmt.finDia(h)
            if (desdeTs == null || hastaTs == null || desdeTs > hastaTs) null
            else repo.construirReporte(lista, cat, desdeTs, hastaTs)
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    fun csv(): String? = reporte.value?.aCsv(desde.value, hasta.value)

    private val _indicadores = MutableStateFlow<IndicadoresUiState>(IndicadoresUiState.Cargando)
    val indicadores: StateFlow<IndicadoresUiState> = _indicadores.asStateFlow()

    fun cargarIndicadores() {
        viewModelScope.launch {
            _indicadores.value = IndicadoresUiState.Cargando
            _indicadores.value = try {
                IndicadoresUiState.Listo(indicadoresRepo.obtener())
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                IndicadoresUiState.Error(e.message ?: "No se pudieron obtener los indicadores")
            }
        }
    }
}
