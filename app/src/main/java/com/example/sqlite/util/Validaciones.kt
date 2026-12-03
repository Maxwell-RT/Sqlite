package com.example.sqlite.util

object Validaciones {
    private val patenteAntigua = Regex("^[A-Z]{2}[0-9]{4}$")
    private val patenteNueva = Regex("^[BCDFGHJKLPRSTVWXYZ]{4}[0-9]{2}$")
    private val usuario = Regex("^[a-z0-9._]{3,20}$")

    fun normalizarPatente(p: String): String = p.uppercase().filter { it.isLetterOrDigit() }

    fun patenteValida(p: String): Boolean = normalizarPatente(p).let { patenteAntigua.matches(it) || patenteNueva.matches(it) }

    fun usuarioValido(u: String): Boolean = usuario.matches(u.trim().lowercase())

    fun claveValida(c: String): Boolean = c.length >= 4

    fun kmValido(km: Int?, anterior: Int): Boolean = km != null && km >= anterior

    fun consumoValido(kmPorLitro: Double): Boolean = kmPorLitro > 0 && kmPorLitro <= 50
}
