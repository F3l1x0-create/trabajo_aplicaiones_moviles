package com.example.mygossport.repository

import com.example.mygossport.data.EventoDao
import com.example.mygossport.data.EventoEntity
import com.example.mygossport.data.remote.RetrofitClient
import com.example.mygossport.data.remote.EventoApi
import com.example.mygossport.data.remote.CrearEventoRequest
import com.google.gson.JsonElement
import retrofit2.Response

open class EventoRepository(
    private val eventoDao: EventoDao
) {
    open fun obtenerEventos() = eventoDao.obtenerEventos()

    open suspend fun insertarEvento(evento: EventoEntity) {
        eventoDao.insertarEvento(evento)
    }

    open suspend fun eliminarEvento(id: Int) {
        eventoDao.eliminarEvento(id)
    }

    open suspend fun contarPorNombre(nombre: String): Int {
        return eventoDao.contarPorNombre(nombre)
    }

    open suspend fun obtenerEventosXano(): List<EventoApi> {
        return RetrofitClient.api.obtenerEventos()
    }

    open suspend fun crearEventoXano(evento: CrearEventoRequest): Response<JsonElement> {
        return RetrofitClient.api.crearEvento(evento)
    }

    open suspend fun actualizarIdXano(nombre: String, idXano: Int) {
        eventoDao.actualizarIdXano(nombre, idXano)
    }
}