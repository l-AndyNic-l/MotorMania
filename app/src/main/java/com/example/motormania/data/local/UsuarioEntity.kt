package com.example.motormania.data.local

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "usuarios",
    indices = [Index(value = ["correo"], unique = true)]
)
data class UsuarioEntity (
    val nombre: String,
    val apellido: String,
    val nickname: String,
    val fechaNacimiento: String,

    @PrimaryKey
    val correo: String,
    val clave: String,
    val direccion: String,
    val promociones: String,
    val tipo_usuario: String
)