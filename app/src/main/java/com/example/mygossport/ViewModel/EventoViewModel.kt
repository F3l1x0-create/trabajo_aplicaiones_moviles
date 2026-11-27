
package com.example.mygossport.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.mygossport.data.EventoEntity
import com.example.mygossport.data.remote.CrearEventoRequest
import com.example.mygossport.repository.EventoRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.stateIn

class EventoViewModel(
    private val repository: EventoRepository
) : ViewModel() {

    val eventos = repository.obtenerEventos().stateIn(
        scope = viewModelScope,
        started = kotlinx.coroutines.flow.SharingStarted.Eagerly,
        initialValue = emptyList()
    )

    private val _mensajeApi = MutableStateFlow("")
    val mensajeApi: StateFlow<String> = _mensajeApi

    private val cargaInicial = viewModelScope.launch {
        cargarActividadesDeEjemplo()
    }

    private suspend fun cargarActividadesDeEjemplo() {
        val actividades = listOf(
            EventoEntity(
                nombre = "Fútbol 7 recreativo",
                deporte = "Fútbol",
                fecha = "Sábado 16:00",
                lugar = "Cancha deportiva",
                maxParticipantes = 14
            ),
            EventoEntity(
                nombre = "Fútbol amistoso",
                deporte = "Fútbol",
                fecha = "Domingo 11:00",
                lugar = "Complejo deportivo",
                maxParticipantes = 14
            ),
            EventoEntity(
                nombre = "Básquetbol mixto",
                deporte = "Básquetbol",
                fecha = "Sábado 17:00",
                lugar = "Gimnasio municipal",
                maxParticipantes = 10
            ),
            EventoEntity(
                nombre = "Entrenamiento grupal",
                deporte = "Básquetbol",
                fecha = "Domingo 10:00",
                lugar = "Cancha techada",
                maxParticipantes = 12
            ),
            EventoEntity(
                nombre = "Vóleibol mixto",
                deporte = "Vóleibol",
                fecha = "Sábado 15:00",
                lugar = "Centro deportivo",
                maxParticipantes = 12
            ),
            EventoEntity(
                nombre = "Encuentro recreativo",
                deporte = "Vóleibol",
                fecha = "Domingo 16:00",
                lugar = "Gimnasio municipal",
                maxParticipantes = 10
            )
        )

        actividades.forEach { actividad ->
            if (repository.contarPorNombre(actividad.nombre) == 0) {
                repository.insertarEvento(actividad)
            }
        }
    }

    fun sincronizarEventosXano(usuarioIdXano: Int) {
        if (usuarioIdXano <= 0) {
            _mensajeApi.value = "No se encontró un usuario válido para sincronizar las actividades."
            return
        }

        viewModelScope.launch {
            cargaInicial.join()

            try {
                val eventosXano = repository.obtenerEventosXano()
                val eventosLocales = repository.obtenerEventos().first()

                eventosLocales.forEach { eventoLocal ->
                    val eventoExistente = eventosXano.firstOrNull {
                        it.nombre.equals(eventoLocal.nombre, ignoreCase = true)
                    }

                    if (eventoExistente != null) {
                        if (eventoLocal.idXano != eventoExistente.id) {
                            repository.actualizarIdXano(
                                nombre = eventoLocal.nombre,
                                idXano = eventoExistente.id
                            )
                        }
                    } else if (eventoLocal.idXano <= 0) {
                        val respuesta = repository.crearEventoXano(
                            CrearEventoRequest(
                                nombre = eventoLocal.nombre,
                                deporte = eventoLocal.deporte,
                                descripcion = "Actividad deportiva de Mygos Sport",
                                lugar = eventoLocal.lugar,
                                fecha = eventoLocal.fecha,
                                maxParticipantes = eventoLocal.maxParticipantes,
                                usuarioId = usuarioIdXano
                            )
                        )

                        if (respuesta.isSuccessful) {
                            var nuevoId = respuesta.body()
                                ?.asJsonObject
                                ?.get("id")
                                ?.asInt ?: 0

                            if (nuevoId <= 0) {
                                val eventosActualizados =
                                    repository.obtenerEventosXano()

                                nuevoId = eventosActualizados.firstOrNull {
                                    it.nombre.equals(
                                        eventoLocal.nombre,
                                        ignoreCase = true
                                    )
                                }?.id ?: 0
                            }

                            if (nuevoId > 0) {
                                repository.actualizarIdXano(
                                    nombre = eventoLocal.nombre,
                                    idXano = nuevoId
                                )
                            } else {
                                _mensajeApi.value =
                                    "No se pudo obtener el identificador de ${eventoLocal.nombre}."
                            }
                        } else {
                            _mensajeApi.value =
                                "No se pudo sincronizar ${eventoLocal.nombre}. Código: ${respuesta.code()}"
                        }
                    }
                }

                if (_mensajeApi.value.isBlank()) {
                    _mensajeApi.value =
                        "Las actividades se sincronizaron correctamente con Xano."
                }
            } catch (e: Exception) {
                _mensajeApi.value =
                    "No se pudieron sincronizar las actividades con Xano."
            }
        }
    }

    fun agregarEvento(
        nombre: String,
        deporte: String,
        fecha: String,
        lugar: String,
        maxParticipantes: Int,
        usuarioIdXano: Int? = null
    ) {
        viewModelScope.launch {
            try {
                if (usuarioIdXano == null || usuarioIdXano <= 0) {
                    _mensajeApi.value =
                        "No se encontró el usuario para crear el evento."
                    return@launch
                }

                val respuesta = repository.crearEventoXano(
                    CrearEventoRequest(
                        nombre = nombre,
                        deporte = deporte,
                        descripcion = "Actividad deportiva creada en Mygos Sport",
                        lugar = lugar,
                        fecha = fecha,
                        maxParticipantes = maxParticipantes,
                        usuarioId = usuarioIdXano
                    )
                )

                if (respuesta.isSuccessful) {
                    var idXano = respuesta.body()
                        ?.asJsonObject
                        ?.get("id")
                        ?.asInt ?: 0

                    if (idXano <= 0) {
                        val eventosActualizados =
                            repository.obtenerEventosXano()

                        idXano = eventosActualizados.firstOrNull {
                            it.nombre.equals(nombre, ignoreCase = true)
                        }?.id ?: 0
                    }

                    repository.insertarEvento(
                        EventoEntity(
                            idXano = idXano,
                            nombre = nombre,
                            deporte = deporte,
                            fecha = fecha,
                            lugar = lugar,
                            maxParticipantes = maxParticipantes
                        )
                    )

                    _mensajeApi.value =
                        "Actividad creada correctamente en Xano."
                } else {
                    _mensajeApi.value =
                        "No se pudo crear la actividad. Código: ${respuesta.code()}"
                }
            } catch (e: Exception) {
                _mensajeApi.value =
                    "Error al conectar con Xano: ${e.message}"
            }
        }
    }

    fun eliminarEvento(id: Int) {
        viewModelScope.launch {
            repository.eliminarEvento(id)
        }
    }

    fun cerrarMensajeApi() {
        _mensajeApi.value = ""
    }
}

class EventoViewModelFactory(
    private val repository: EventoRepository
) : ViewModelProvider.Factory {

    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(EventoViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return EventoViewModel(repository) as T
        }

        throw IllegalArgumentException("ViewModel desconocido")
    }
}
