
package com.example.mygossport.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.mygossport.data.UsuarioEntity
import com.example.mygossport.data.remote.CrearUsuarioRequest
import com.example.mygossport.data.remote.CrearInscripcionRequest
import com.example.mygossport.repository.UsuarioRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class UsuarioViewModel(
    private val repository: UsuarioRepository
) : ViewModel() {

    private val _mensaje = MutableStateFlow("")
    val mensaje: StateFlow<String> = _mensaje

    private val _usuarioIngresado = MutableStateFlow(false)
    val usuarioIngresado: StateFlow<Boolean> = _usuarioIngresado

    private val _usuarioIdXano = MutableStateFlow(0)
    val usuarioIdXano: StateFlow<Int> = _usuarioIdXano

    private val eventosConInscripcion = mutableSetOf<Int>()
    private val eventosEnProceso = mutableSetOf<Int>()

    fun registrarUsuario(
        nombre: String,
        correo: String,
        contrasena: String
    ) {
        viewModelScope.launch {
            try {
                val usuarioExistente = repository.buscarPorCorreo(correo)

                if (usuarioExistente != null) {
                    _mensaje.value = "Este correo ya está registrado."
                    return@launch
                }

                val respuesta = repository.crearUsuarioXano(
                    CrearUsuarioRequest(
                        nombre = nombre,
                        correo = correo,
                        contrasena = contrasena
                    )
                )

                if (respuesta.isSuccessful) {
                    val idXano = respuesta.body()
                        ?.asJsonObject
                        ?.get("id")
                        ?.asInt ?: 0

                    if (idXano <= 0) {
                        _mensaje.value =
                            "Xano no devolvió un identificador válido."
                        return@launch
                    }

                    repository.insertarUsuario(
                        UsuarioEntity(
                            idXano = idXano,
                            nombre = nombre,
                            correo = correo,
                            contrasena = contrasena
                        )
                    )

                    _usuarioIdXano.value = idXano
                    _mensaje.value = "Registro exitoso."
                } else {
                    _mensaje.value =
                        "No se pudo registrar el usuario en Xano. Código: ${respuesta.code()}"
                }
            } catch (e: Exception) {
                _mensaje.value =
                    "Error al registrar usuario: ${e.message}"
            }
        }
    }

    fun iniciarSesion(correo: String, contrasena: String) {
        viewModelScope.launch {
            try {
                val usuario = repository.buscarPorCorreo(correo)

                if (usuario != null && usuario.contrasena == contrasena) {
                    _usuarioIdXano.value = usuario.idXano
                    _usuarioIngresado.value = true
                    _mensaje.value = "Bienvenido a Mygos Sport."
                } else {
                    _mensaje.value = "Correo o contraseña incorrectos."
                }
            } catch (e: Exception) {
                _mensaje.value = "No se pudo iniciar sesión."
            }
        }
    }

    fun registrarInscripcionXano(
        usuarioIdXano: Int,
        eventoIdXano: Int,
        onResultado: (String) -> Unit
    ) {
        if (usuarioIdXano <= 0 || eventoIdXano <= 0) {
            onResultado("No se pudo registrar la inscripción porque falta un identificador válido.")
            return
        }

        if (eventoIdXano in eventosConInscripcion) {
            onResultado("Tu inscripción para esta actividad ya estaba registrada.")
            return
        }

        if (eventoIdXano in eventosEnProceso) {
            onResultado("Tu inscripción ya se está enviando.")
            return
        }

        eventosEnProceso.add(eventoIdXano)

        viewModelScope.launch {
            try {
                val respuesta = repository.crearInscripcionXano(
                    CrearInscripcionRequest(
                        usuarioId = usuarioIdXano,
                        eventoId = eventoIdXano,
                        estado = "interesado"
                    )
                )

                if (respuesta.isSuccessful) {
                    eventosConInscripcion.add(eventoIdXano)
                    onResultado("La inscripción se guardó correctamente en Xano.")
                } else {
                    onResultado(
                        "No se pudo guardar la inscripción en Xano. Código: ${respuesta.code()}"
                    )
                }
            } catch (e: Exception) {
                onResultado("Error al conectar con Xano para registrar la inscripción.")
            } finally {
                eventosEnProceso.remove(eventoIdXano)
            }
        }
    }

    fun cerrarSesion() {
        _usuarioIngresado.value = false
        _usuarioIdXano.value = 0
        _mensaje.value = ""
        eventosConInscripcion.clear()
        eventosEnProceso.clear()
    }

    fun cerrarMensaje() {
        _mensaje.value = ""
    }
}

class UsuarioViewModelFactory(
    private val repository: UsuarioRepository
) : ViewModelProvider.Factory {

    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(UsuarioViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return UsuarioViewModel(repository) as T
        }

        throw IllegalArgumentException("ViewModel desconocido")
    }
}
