package com.example.mygossport.data.remote

import com.google.gson.JsonElement
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST

interface MygosApi {

    @GET("obtener_usuarios2")
    suspend fun obtenerUsuarios(): List<UsuarioApi>

    @POST("crear_usuario2")
    suspend fun crearUsuario(
        @Body usuario: CrearUsuarioRequest
    ): Response<JsonElement>

    @POST("login_usuario")
    suspend fun loginUsuario(
        @Body login: LoginRequest
    ): Response<JsonElement>

    @GET("obtener_eventos")
    suspend fun obtenerEventos(): List<EventoApi>

    @POST("crear_eventos")
    suspend fun crearEvento(
        @Body evento: CrearEventoRequest
    ): Response<JsonElement>

    @GET("obtener_participantes")
    suspend fun obtenerParticipantes(): List<ParticipanteApi>

    @POST("crear_inscripciones")
    suspend fun crearInscripcion(
        @Body inscripcion: CrearInscripcionRequest
    ): Response<JsonElement>

    @GET("obtener_mensajes")
    suspend fun obtenerMensajes(): List<MensajeApi>
}