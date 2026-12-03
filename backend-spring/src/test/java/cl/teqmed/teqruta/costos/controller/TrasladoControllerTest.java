package cl.teqmed.teqruta.costos.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.time.ZoneId;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class TrasladoControllerTest {
    private static final long JUNIO_2026 =
            LocalDate.of(2026, 6, 1).atStartOfDay(ZoneId.of("America/Santiago")).toInstant().toEpochMilli();

    @Autowired
    private MockMvc mvc;

    private static String traslado(String uuid, long vehiculo, long origen, long destino, int kmIni, int kmFin, int peajes) {
        return """
                {"uuid":"%s","vehiculoId":%d,"origenId":%d,"destinoId":%d,
                 "kmInicio":%d,"kmFin":%d,"peajes":%d,"inicioTs":%d,"paradas":[]}
                """.formatted(uuid, vehiculo, origen, destino, kmIni, kmFin, peajes, JUNIO_2026);
    }

    @Test
    void healthResponde() throws Exception {
        mvc.perform(get("/api/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estado").value("OK"));
    }

    @Test
    void calculaTrasladoConVehiculoEmpresa() throws Exception {
        mvc.perform(post("/api/traslados/calcular").contentType(MediaType.APPLICATION_JSON)
                        .content(traslado("t-empresa", 1, 1, 2, 1000, 1006, 0)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.distanciaOficial").value(6.0))
                .andExpect(jsonPath("$.desviado").value(false))
                .andExpect(jsonPath("$.costoTotal").value(789.47))
                .andExpect(jsonPath("$.reprocesado").value(false));
    }

    @Test
    void marcaDesviacionYUsaTarifaParticular() throws Exception {
        mvc.perform(post("/api/traslados/calcular").contentType(MediaType.APPLICATION_JSON)
                        .content(traslado("t-particular", 2, 1, 4, 500, 525, 1500)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.desviado").value(true))
                .andExpect(jsonPath("$.costoTotal").value(5460.0));
    }

    @Test
    void mismoUuidNoSeRecalcula() throws Exception {
        String body = traslado("t-repetido", 1, 1, 3, 0, 5, 0);
        mvc.perform(post("/api/traslados/calcular").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.reprocesado").value(false));
        mvc.perform(post("/api/traslados/calcular").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.reprocesado").value(true));
        mvc.perform(get("/api/traslados/t-repetido"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.uuid").value("t-repetido"));
    }

    @Test
    void rechazaTrasladoSinUuid() throws Exception {
        mvc.perform(post("/api/traslados/calcular").contentType(MediaType.APPLICATION_JSON)
                        .content(traslado("", 1, 1, 2, 0, 6, 0)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").exists());
    }

    @Test
    void vehiculoInexistenteDevuelve422() throws Exception {
        mvc.perform(post("/api/traslados/calcular").contentType(MediaType.APPLICATION_JSON)
                        .content(traslado("t-sin-vehiculo", 99, 1, 2, 0, 6, 0)))
                .andExpect(status().isUnprocessableEntity());
    }

    @Test
    void uuidInexistenteDevuelve404() throws Exception {
        mvc.perform(get("/api/traslados/no-existe")).andExpect(status().isNotFound());
    }

    @Test
    void catalogoInvalidoDevuelve400() throws Exception {
        mvc.perform(put("/api/catalogo").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"tarifas\":[],\"tramos\":[],\"vehiculos\":[],\"umbralDesviacionPct\":0}"))
                .andExpect(status().isBadRequest());
    }
}
