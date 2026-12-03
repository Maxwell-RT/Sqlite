package com.example.sqlite

import android.app.Application
import com.example.sqlite.data.AdminRepository
import com.example.sqlite.data.AppDatabase
import com.example.sqlite.data.AuthRepository
import com.example.sqlite.data.DemoData
import com.example.sqlite.data.IndicadoresRepository
import com.example.sqlite.data.SessionStore
import com.example.sqlite.data.SyncManager
import com.example.sqlite.data.TrasladoRepository
import com.example.sqlite.data.remote.ApiClient
import com.example.sqlite.data.remote.ServidorCostos
import com.example.sqlite.data.remote.ServidorRemoto
import com.example.sqlite.data.remote.ServidorSimulado
import com.example.sqlite.data.remote.api.IndicadoresApi
import com.example.sqlite.data.remote.api.TeqRutaApi
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class AppContainer(app: Application) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val http = ApiClient.okHttp(registrarTrafico = BuildConfig.DEBUG)

    val db: AppDatabase = AppDatabase.get(app)
    val session = SessionStore(app)
    val auth = AuthRepository(db, session)
    val admin = AdminRepository(db)

    val teqRutaApi: TeqRutaApi = ApiClient.crear(BuildConfig.API_BASE_URL, TeqRutaApi::class.java, http)
    private val servidor: ServidorCostos =
        if (BuildConfig.USAR_SERVIDOR_REMOTO) ServidorRemoto(db, teqRutaApi) else ServidorSimulado(db)

    val traslados = TrasladoRepository(db, servidor)
    val sync = SyncManager(app, traslados, scope)

    val indicadores = IndicadoresRepository(app, ApiClient.crear(IndicadoresApi.BASE_URL, IndicadoresApi::class.java, http))

    init {
        scope.launch {
            DemoData.cargar(db)
            auth.restaurar()
            sync.iniciar()
        }
    }
}

class TeqRutaApp : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}
