package com.example.myfirebaseapp.models

data class Persona(
    var id: String = "",
    var nombre: String = "",
    var apellidos: String = "",
    var correo: String = "",
    var contrasena: String = ""
) {
    override fun toString(): String {
        return nombre
    }
}
