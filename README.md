# TeqRuta · Documentación técnica

App Android para registrar y controlar los traslados en terreno de los técnicos de **TEQMED SpA**.
El técnico registra el recorrido (incluso sin señal), un **microservicio Spring Boot** calcula el costo oficial, el jefe de servicio valida y Gerencia obtiene reportes de costo.

| | |
|---|---|
| App | Kotlin · Jetpack Compose · Material 3 · Room (SQLite) · MVVM + StateFlow · Navigation Compose · Retrofit |
| Backend | Java 17 · Spring Boot 3.3 · Spring Web · Bean Validation · Spring Data JPA · H2 |
| API externa | [mindicador.cl](https://mindicador.cl) (UF, dólar, euro, UTM) |
| minSdk / targetSdk | 24 (Android 7) / 36 |

Usuarios demo (clave `1234`): `tecnico1`, `tecnico2`, `jefe`, `gerencia`, `admin`.

---

## 1. Arquitectura

```
┌──────────────────────────── App Android ────────────────────────────┐
│  ui/screen (Compose + Material 3)                                   │
│        │  collectAsState()                                          │
│  ui/*ViewModel (StateFlow)  ◄── Navigation Compose (TeqRutaRoot)    │
│        │                                                            │
│  data/*Repository ──────────────► Room: teqruta.db (fuente local)   │
│        │                          SharedPreferences: sesión, caché  │
│        ▼                                                            │
│  data/remote/ServidorCostos                                         │
│     ├─ ServidorRemoto  ── Retrofit ──► Spring Boot :8080            │
│     └─ ServidorSimulado (modo demo sin backend)                     │
│  IndicadoresRepository ── Retrofit ──► https://mindicador.cl/api    │
└─────────────────────────────────────────────────────────────────────┘

┌──────────── backend-spring (teqruta-costos) ────────────┐
│ Controller → Service (CostoService, CatalogoService)     │
│            → CalculadoraCostos (fórmulas puras)          │
│            → JPA Repository → H2 (tabla calculos)        │
└──────────────────────────────────────────────────────────┘
```

**Flujo de un traslado**

1. El técnico inicia el traslado (vehículo, origen, destino, km inicial, ubicación opcional). Se guarda al instante en Room.
2. Registra paradas intermedias y lo finaliza (km final, peajes). Queda `PENDIENTE` de sincronizar.
3. `SyncManager` sincroniza al recuperar señal, cada 5 minutos o cuando el técnico lo pide:
   - `PUT /api/catalogo`: la app publica tarifas, tramos, vehículos y umbral que mantiene el administrador.
   - `POST /api/traslados/calcular`: el servidor calcula distancia oficial (origen → paradas → destino), desviación y costo con la tarifa vigente **a la fecha del traslado**.
4. Si no hay conexión el traslado queda en `ERROR` con el motivo y se reintenta. El `uuid` evita duplicados: si se reenvía, el servidor devuelve el cálculo ya guardado.
5. El jefe valida, observa o rechaza (con comentario y bitácora). Gerencia solo ve traslados validados.

**Uso por perfil**

| Perfil | Qué hace en la app |
|---|---|
| Técnico | Ve sus visitas del día, inicia y finaliza traslados, registra paradas y peajes, sincroniza y revisa su historial |
| Jefe de servicio | Filtra traslados, ve desviaciones y los valida, observa o rechaza con comentario |
| Gerencia / Finanzas | Reporte de costos por período (cliente, contrato, técnico, vehículo), exportación CSV y costo en UF/US$ |
| Administrador | Mantiene usuarios, vehículos, centros, tramos, tarifas con vigencia, visitas, umbral de desviación y revisa la bitácora |

---

## 2. Estructura del proyecto

```
app/src/main/java/com/example/sqlite/
├── MainActivity.kt / TeqRutaApp.kt     # entrada y contenedor de dependencias
├── data/
│   ├── Entities.kt, Daos.kt, AppDatabase.kt   # Room
│   ├── AuthRepository, AdminRepository, TrasladoRepository, IndicadoresRepository
│   ├── ReporteBuilder.kt                      # reporte de Gerencia (lógica pura)
│   ├── SyncManager.kt, SessionStore.kt, DemoData.kt
│   └── remote/
│       ├── api/TeqRutaApi.kt                  # endpoints Spring Boot
│       ├── api/IndicadoresApi.kt              # API externa mindicador.cl
│       ├── dto/Dtos.kt, ApiClient.kt
│       ├── ServidorCostos.kt, ServidorRemoto.kt, ServidorSimulado.kt
├── ui/   TeqRutaRoot.kt (NavHost), *ViewModel.kt, screen/*.kt, theme/
└── util/ Fmt.kt, Validaciones.kt, CalculadoraCostos.kt, LocationHelper.kt
app/src/test/          # pruebas unitarias JUnit (JVM)
app/src/androidTest/   # prueba instrumentada con Room en memoria
backend-spring/        # microservicio Spring Boot (Maven)
keystore/              # llave de firma del APK (.p12)
```

---

## 3. Cómo ejecutar

### 3.1 Backend Spring Boot

Requisitos: JDK 17+ y Maven (o abrir la carpeta `backend-spring` en IntelliJ y ejecutar `TeqRutaCostosApplication`).

```bash
cd backend-spring
mvn spring-boot:run
# Comprobar: http://localhost:8080/api/health  -> {"estado":"OK",...}
```

La base H2 queda en `backend-spring/data/`. Consola: `http://localhost:8080/h2-console` (JDBC URL `jdbc:h2:file:./data/teqruta-costos`, usuario `sa`, sin clave).

### 3.2 App Android

1. Abrir la carpeta raíz en Android Studio y sincronizar Gradle.
2. Configurar la URL del backend en `gradle.properties`:
   - Emulador: `teqruta.apiUrl=http://10.0.2.2:8080/` (valor por defecto).
   - Teléfono físico en la misma Wi-Fi: `teqruta.apiUrl=http://IP_DE_TU_PC:8080/` y agregar esa IP en `app/src/main/res/xml/network_security_config.xml`.
3. Ejecutar la app.

**Modo demo sin backend:** `teqruta.usarServidorRemoto=false` en `gradle.properties`. Los costos se calculan con `ServidorSimulado`, que usa exactamente las mismas fórmulas.

---

## 4. API del microservicio

| Método | Ruta | Descripción | Respuestas |
|---|---|---|---|
| GET | `/api/health` | Estado del servicio | 200 |
| GET | `/api/catalogo` | Catálogo vigente en el servidor | 200 |
| PUT | `/api/catalogo` | La app publica tarifas, tramos, vehículos y umbral | 204, 400 |
| POST | `/api/traslados/calcular` | Calcula (o devuelve el cálculo guardado) de un traslado | 200, 400, 422 |
| GET | `/api/traslados/{uuid}` | Consulta un cálculo | 200, 404 |
| GET | `/api/traslados` | Lista de cálculos (auditoría) | 200 |

Errores siempre como `{"error": "mensaje"}`; la app muestra ese mensaje en el historial del técnico.

Ejemplo `POST /api/traslados/calcular`:

```json
{
  "uuid": "7b0d…", "vehiculoId": 1, "origenId": 1, "destinoId": 2,
  "kmInicio": 1000, "kmFin": 1006, "peajes": 0, "inicioTs": 1780286400000,
  "paradas": [ { "orden": 1, "centroId": 3 } ]
}
```

Respuesta:

```json
{ "uuid": "7b0d…", "distanciaOficial": 8.0, "desviacionPct": 25.0, "desviado": true,
  "costoTotal": 1052.63, "detalle": "…", "calculadoEn": "2026-12-02T15:00:00Z", "reprocesado": false }
```

**Fórmulas** (`CalculadoraCostos` en Java y en Kotlin):

- Distancia oficial = suma de tramos origen → paradas → destino (null si falta un tramo; entonces se usa la declarada).
- Desviación % = |declarada − oficial| / oficial × 100; se marca si supera el umbral configurable.
- Vehículo empresa: `km / consumo(km/L) × precio litro + peajes`.
- Vehículo particular: `km × valor por km + peajes`.

---

## 5. Pruebas

```bash
# App (JVM, no requiere emulador)
./gradlew testDebugUnitTest
# Prueba instrumentada (requiere emulador o teléfono)
./gradlew connectedDebugAndroidTest
# Backend
cd backend-spring && mvn test
```

| Clase | Qué prueba |
|---|---|
| `CalculadoraCostosTest` | Distancia por tramos, desviación, costo empresa/particular, redondeo |
| `ValidacionesTest` | Patentes chilenas, usuario, clave, km, consumo |
| `ReporteBuilderTest` | Filtro de validados por período, agrupaciones, CSV |
| `FmtTest` | SHA-256, fechas, formatos |
| `ApiClientTest` | Retrofit contra MockWebServer: request a Spring Boot, PUT catálogo, errores 422, sin conexión, JSON de mindicador |
| `TrasladoFlujoTest` (androidTest) | Iniciar → finalizar → sincronizar; error sin conexión y reintento; km inválido |
| `CalculadoraCostosTest` (backend) | Fórmulas del servidor |
| `TrasladoControllerTest` (backend) | Endpoints con MockMvc: cálculo, desviación, idempotencia, 400, 404, 422 |

---

## 6. Generar el APK firmado

1. Copiar `keystore.properties.example` como `keystore.properties` (en la raíz) y completar las contraseñas del keystore `keystore/teqruta-release.p12` (alias `apkfirma`).
2. Generar:
   ```bash
   ./gradlew assembleRelease
   ```
   Resultado: `app/build/outputs/apk/release/app-release.apk` (firmado, con R8/minify).
3. Verificar la firma:
   ```bash
   apksigner verify --print-certs app/build/outputs/apk/release/app-release.apk
   ```

Alternativa en Android Studio: *Build → Generate Signed App Bundle / APK → APK*, elegir el mismo `.p12` y alias.
`keystore.properties` está en `.gitignore`: las contraseñas nunca se suben al repositorio.

---

## 7. Seguridad y decisiones de diseño

- **Cálculo en el servidor:** el teléfono no calcula costos; lo hace el microservicio. El modo simulado existe solo para demostraciones.
- **Idempotencia:** cada traslado tiene un `uuid`; el backend guarda el cálculo y no lo repite.
- **Tarifas con vigencia:** nunca se borran; se usa la vigente a la fecha del traslado.
- **Bitácora inmutable:** el DAO solo permite insertar y consultar; cada cálculo queda registrado en la app y en la tabla `calculos` del backend.
- **Red:** HTTPS obligatorio salvo hacia el backend local de desarrollo (`network_security_config.xml`). `allowBackup=false`.
- **Ubicación:** solo con consentimiento y solo al iniciar/finalizar un traslado.
