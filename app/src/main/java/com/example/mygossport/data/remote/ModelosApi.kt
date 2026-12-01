package com.example.mygossport.data.remote

import com.google.gson.annotations.SerializedName

data class UsuarioApi(
    val id: Int,
    @SerializedName("created_at")
    val creadoEn: Long,
    @SerializedName("nombre_")
    val nombre: String,
    val correo: String
)

data class CrearUsuarioRequest(
    @SerializedName("nombre_")
    val nombre: String,
    val correo: String,
    val contrasena: String
)

data class LoginRequest(
    val correo: String,
    val contrasena: String
)

data class EventoApi(
    val id: Int,
    @SerializedName("created_at")
    val creadoEn: Long,
    val nombre: String,
    val deporte: String,
    val descripcion: String,
    val lugar: String,
    val fecha: String,
    @SerializedName("max_participantes")
    val maxParticipantes: Int,
    @SerializedName("usuario_id")
    val usuarioId: Int
)

data class CrearEventoRequest(
    val nombre: String,
    val deporte: String,
    val descripcion: String,
    val lugar: String,
    val fecha: String,
    @SerializedName("max_participantes")
    val maxParticipantes: Int,
    @SerializedName("usuario_id")
    val usuarioId: Int
)

data class ParticipanteApi(
    val id: Int,
    @SerializedName("created_at")
    val creadoEn: Long,
    @SerializedName("usuario_id")
    val usuarioId: Int,
    @SerializedName("evento_id")
    val eventoId: Int,
    val estado: String
)

data class CrearInscripcionRequest(
    @SerializedName("usuario_id")
    val usuarioId: Int,
    @SerializedName("evento_id")
    val eventoId: Int,
    val estado: String
)

data class MensajeApi(
    val id: Int,
    @SerializedName("created_at")
    val creadoEn: Long,
    @SerializedName("usuario_id")
    val usuarioId: Int,
    @SerializedName("evento_id")
    val eventoId: Int,
    val contenido: String
)