package com.example.sqlite.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.sqlite.data.Rol
import com.example.sqlite.data.Usuario
import com.example.sqlite.ui.screen.AdminScreen
import com.example.sqlite.ui.screen.GerenciaScreen
import com.example.sqlite.ui.screen.IndicadorCarga
import com.example.sqlite.ui.screen.IndicadoresScreen
import com.example.sqlite.ui.screen.JefeScreen
import com.example.sqlite.ui.screen.LoginScreen
import com.example.sqlite.ui.screen.TecnicoScreen

object Rutas {
    const val INICIO = "inicio"
    const val LOGIN = "login"
    const val TECNICO = "tecnico"
    const val JEFE = "jefe"
    const val GERENCIA = "gerencia"
    const val INDICADORES = "gerencia/indicadores"
    const val ADMIN = "admin"

    fun deRol(rol: String): String = when (rol) {
        Rol.TECNICO -> TECNICO
        Rol.JEFE -> JEFE
        Rol.GERENCIA -> GERENCIA
        Rol.ADMIN -> ADMIN
        else -> LOGIN
    }

    fun permitida(ruta: String?, rol: String): Boolean =
        ruta == deRol(rol) || (rol == Rol.GERENCIA && ruta == INDICADORES)
}

@Composable
fun TeqRutaRoot(
    auth: AuthViewModel,
    tecnico: TecnicoViewModel,
    jefe: JefeViewModel,
    gerencia: GerenciaViewModel,
    admin: AdminViewModel,
    nav: NavHostController = rememberNavController(),
) {
    val iniciando by auth.iniciando.collectAsState()
    val usuario by auth.usuario.collectAsState()

    LaunchedEffect(iniciando, usuario?.id, usuario?.rol) {
        if (iniciando) return@LaunchedEffect
        val u = usuario
        val actual = nav.currentDestination?.route
        val destino = if (u == null) Rutas.LOGIN else Rutas.deRol(u.rol)
        val yaEsta = if (u == null) actual == Rutas.LOGIN else Rutas.permitida(actual, u.rol)
        if (!yaEsta) {
            nav.navigate(destino) {
                popUpTo(nav.graph.id) { inclusive = true }
                launchSingleTop = true
            }
        }
    }

    val salir: () -> Unit = { auth.salir() }

    NavHost(navController = nav, startDestination = Rutas.INICIO) {
        composable(Rutas.INICIO) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                IndicadorCarga(texto = "Iniciando aplicación...")
            }
        }
        composable(Rutas.LOGIN) { LoginScreen(auth) }
        composable(Rutas.TECNICO) { ConUsuario(usuario) { TecnicoScreen(tecnico, it, salir) } }
        composable(Rutas.JEFE) { ConUsuario(usuario) { JefeScreen(jefe, it, salir) } }
        composable(Rutas.GERENCIA) {
            ConUsuario(usuario) {
                GerenciaScreen(gerencia, it, salir, alVerIndicadores = { nav.navigate(Rutas.INDICADORES) })
            }
        }
        composable(Rutas.INDICADORES) { IndicadoresScreen(gerencia, alVolver = { nav.popBackStack() }) }
        composable(Rutas.ADMIN) { ConUsuario(usuario) { AdminScreen(admin, it, salir) } }
    }
}

@Composable
private fun ConUsuario(usuario: Usuario?, contenido: @Composable (Usuario) -> Unit) {
    if (usuario != null) contenido(usuario)
}
