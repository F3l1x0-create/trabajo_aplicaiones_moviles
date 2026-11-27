
package com.example.mygossport.repository

import com.example.mygossport.data.UsuarioDao
import com.example.mygossport.data.UsuarioEntity
import com.example.mygossport.data.remote.RetrofitClient
import com.example.mygossport.data.remote.UsuarioApi
import com.example.mygossport.data.remote.CrearUsuarioRequest
import com.example.mygossport.data.remote.ParticipanteApi
import com.example.mygossport.data.remote.CrearInscripcionRequest
import com.example.mygossport.data.remote.MensajeApi
import com.google.gson.JsonElement
import retrofit2.Response

class UsuarioRepository(
    private val usuarioDao: UsuarioDao
) {
    suspend fun insertarUsuario(usuario: UsuarioEntity) {
        usuarioDao.insertarUsuario(usuario)
    }

    suspend fun buscarPorCorreo(correo: String): UsuarioEntity? {
        return usuarioDao.buscarPorCorreo(correo)
    }

    suspend fun obtenerUsuariosXano(): List<UsuarioApi> {
        return RetrofitClient.api.obtenerUsuarios()
    }

    suspend fun crearUsuarioXano(usuario: CrearUsuarioRequest): Response<JsonElement> {
        return RetrofitClient.api.crearUsuario(usuario)
    }

    suspend fun obtenerParticipantesXano(): List<ParticipanteApi> {
        return RetrofitClient.api.obtenerParticipantes()
    }

    suspend fun crearInscripcionXano(inscripcion: CrearInscripcionRequest): Response<JsonElement> {
        return RetrofitClient.api.crearInscripcion(inscripcion)
    }

    suspend fun obtenerMensajesXano(): List<MensajeApi> {
        return RetrofitClient.api.obtenerMensajes()
    }
}
