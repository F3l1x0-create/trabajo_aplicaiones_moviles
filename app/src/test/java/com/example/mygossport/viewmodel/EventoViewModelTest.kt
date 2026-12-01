package com.example.mygossport.viewmodel

import com.example.mygossport.data.EventoDao
import com.example.mygossport.data.EventoEntity
import com.example.mygossport.data.remote.CrearEventoRequest
import com.example.mygossport.repository.EventoRepository
import com.google.gson.JsonParser
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.*
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import retrofit2.Response

@OptIn(ExperimentalCoroutinesApi::class)
class EventoViewModelTest {
    private val dispatcher = StandardTestDispatcher()

    @Before
    fun preparar() {
        Dispatchers.setMain(dispatcher)
    }

    @After
    fun limpiar() {
        Dispatchers.resetMain()
    }

    @Test
    fun `agrega un evento exitosamente y actualiza el mensaje`() = runTest {
        println("INICIO: comprobar creacion de evento exitosa.")

        val jsonExito = JsonParser.parseString("""{"id": 99}""")
        val fakeRepo = FakeEventoRepository(crearEventoResponse = Response.success(jsonExito))

        val viewModel = EventoViewModel(fakeRepo, null)

        viewModel.agregarEvento(
            nombre = "Partido Test", deporte = "Fútbol", fecha = "Lunes",
            lugar = "Cancha", maxParticipantes = 10, usuarioIdXano = 1
        )
        advanceUntilIdle()

        assertEquals("Actividad creada correctamente en Xano.", viewModel.mensajeApi.value)
        assertTrue(fakeRepo.eventoInsertado)
        println("CORRECTO: evento creado y guardado.")
    }

    private class FakeEventoRepository(
        private val crearEventoResponse: Response<com.google.gson.JsonElement>? = null
    ) : EventoRepository(FakeEventoDao()) {
        var eventoInsertado = false

        override fun obtenerEventos() = flowOf(emptyList<EventoEntity>())

        override suspend fun crearEventoXano(evento: CrearEventoRequest): Response<com.google.gson.JsonElement> {
            return crearEventoResponse ?: Response.error(500, "".toResponseBody())
        }

        override suspend fun insertarEvento(evento: EventoEntity) {
            eventoInsertado = true
        }
    }

    private class FakeEventoDao : EventoDao {
        override fun obtenerEventos() = flowOf(emptyList<EventoEntity>())
        override suspend fun insertarEvento(evento: EventoEntity) {}
        override suspend fun eliminarEvento(id: Int) {}
        override suspend fun contarPorNombre(nombre: String): Int = 0
        override suspend fun actualizarIdXano(nombre: String, idXano: Int) {}
    }
}