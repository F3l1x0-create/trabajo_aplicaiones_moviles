
package com.example.mygossport.repository

import com.example.mygossport.data.EventoDao
import com.example.mygossport.data.EventoEntity
import com.example.mygossport.data.remote.RetrofitClient
import com.example.mygossport.data.remote.EventoApi
import com.example.mygossport.data.remote.CrearEventoRequest
import com.google.gson.JsonElement
import retrofit2.Response

class EventoRepository(
    private val eventoDao: EventoDao
) {
    fun obtenerEventos() = eventoDao.obtenerEventos()

    suspend fun insertarEvento(evento: EventoEntity) {
        eventoDao.insertarEvento(evento)
    }

    suspend fun eliminarEvento(id: Int) {
        eventoDao.eliminarEvento(id)
    }

    suspend fun contarPorNombre(nombre: String): Int {
        return eventoDao.contarPorNombre(nombre)
    }

    suspend fun obtenerEventosXano(): List<EventoApi> {
        return RetrofitClient.api.obtenerEventos()
    }

    suspend fun crearEventoXano(evento: CrearEventoRequest): Response<JsonElement> {
        return RetrofitClient.api.crearEvento(evento)
    }
    suspend fun actualizarIdXano(nombre: String, idXano: Int) {
        eventoDao.actualizarIdXano(nombre, idXano)
    }
}
