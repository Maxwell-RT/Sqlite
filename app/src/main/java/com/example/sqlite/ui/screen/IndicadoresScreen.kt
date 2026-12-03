package com.example.sqlite.ui.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.sqlite.data.remote.dto.IndicadorDto
import com.example.sqlite.ui.GerenciaViewModel
import com.example.sqlite.ui.IndicadoresUiState
import com.example.sqlite.util.Fmt
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun IndicadoresScreen(vm: GerenciaViewModel, alVolver: () -> Unit) {
    val estado by vm.indicadores.collectAsState()
    val reporte by vm.reporte.collectAsState()
    val desde by vm.desde.collectAsState()
    val hasta by vm.hasta.collectAsState()

    LaunchedEffect(Unit) { if (estado !is IndicadoresUiState.Listo) vm.cargarIndicadores() }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Indicadores económicos", fontWeight = FontWeight.Bold) },
                navigationIcon = { TextButton(onClick = alVolver) { Text("← Volver") } }
            )
        }
    ) { padding ->
        Column(
            Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState()).padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            when (val e = estado) {
                IndicadoresUiState.Cargando -> IndicadorCarga(texto = "Consultando mindicador.cl...")
                is IndicadoresUiState.Error -> {
                    Text(e.mensaje, color = MaterialTheme.colorScheme.error, fontWeight = FontWeight.Bold)
                    Button(onClick = vm::cargarIndicadores, modifier = Modifier.fillMaxWidth().height(56.dp)) {
                        Text("Reintentar")
                    }
                }
                is IndicadoresUiState.Listo -> {
                    val d = e.indicadores.datos
                    if (e.indicadores.desdeCache) {
                        Text(
                            "Sin conexión: se muestran los últimos valores guardados en el teléfono.",
                            color = MaterialTheme.colorScheme.tertiary,
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                    FilaIndicador("UF", d.uf)
                    FilaIndicador("Dólar observado", d.dolar)
                    FilaIndicador("Euro", d.euro)
                    FilaIndicador("UTM", d.utm)

                    val total = reporte?.total
                    if (total != null) {
                        Card(Modifier.fillMaxWidth()) {
                            Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text("Costo del período $desde a $hasta", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                Text("En pesos: ${Fmt.dinero(total.costo)}")
                                d.uf?.valor?.takeIf { it > 0 }?.let {
                                    Text("En UF: " + String.format(Locale.US, "%.2f UF", total.costo / it))
                                }
                                d.dolar?.valor?.takeIf { it > 0 }?.let {
                                    Text("En dólares: " + String.format(Locale.US, "US$ %.2f", total.costo / it))
                                }
                            }
                        }
                    }
                    OutlinedButton(onClick = vm::cargarIndicadores, modifier = Modifier.fillMaxWidth().height(56.dp)) {
                        Text("Actualizar")
                    }
                    Text(
                        "Fuente: mindicador.cl (API pública, valores del Banco Central de Chile).",
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        }
    }
}

@Composable
private fun FilaIndicador(titulo: String, i: IndicadorDto?) {
    Card(Modifier.fillMaxWidth()) {
        Row(Modifier.fillMaxWidth().padding(14.dp), horizontalArrangement = Arrangement.SpaceBetween) {
            Column(Modifier.weight(1f)) {
                Text(titulo, fontWeight = FontWeight.SemiBold)
                Text(i?.fecha?.take(10) ?: "—", style = MaterialTheme.typography.bodySmall)
            }
            val valor = when {
                i == null -> "—"
                i.valor >= 1000 -> Fmt.dinero(i.valor)
                else -> String.format(Locale.US, "$%.2f", i.valor)
            }
            Text(valor, fontWeight = FontWeight.Bold)
        }
    }
}
