package com.example.mygossport.viewmodel

import android.content.Context
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.mygossport.data.UsuarioEntity
import com.example.mygossport.data.remote.CrearUsuarioRequest
import com.example.mygossport.data.remote.CrearInscripcionRequest
import com.example.mygossport.data.remote.LoginRequest
import com.example.mygossport.repository.UsuarioRepository
import com.google.gson.JsonElement
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class UsuarioViewModel(
    private val repository: UsuarioRepository,
    private val context: Context?
) : ViewModel() {

    private val prefs = context?.getSharedPreferences("mygos_sesion", Context.MODE_PRIVATE)

    private val _mensaje = MutableStateFlow("")
    val mensaje: StateFlow<String> = _mensaje

    private val _usuarioIngresado = MutableStateFlow(false)
    val usuarioIngresado: StateFlow<Boolean> = _usuarioIngresado

    private val _usuarioIdXano = MutableStateFlow(0)
    val usuarioIdXano: StateFlow<Int> = _usuarioIdXano

    private val eventosConInscripcion = mutableSetOf<Int>()
    private val eventosEnProceso = mutableSetOf<Int>()

    init {
        val idGuardado = prefs?.getInt("usuario_id", 0) ?: 0
        if (idGuardado > 0) {
            _usuarioIdXano.value = idGuardado
            _usuarioIngresado.value = true
        }
    }

    private fun extraerId(body: JsonElement?): Int {
        if (body == null || !body.isJsonObject) return 0
        val obj = body.asJsonObject
        for (clave in listOf("id", "ID", "id_xano", "user_id")) {
            val v = obj.get(clave)
            if (v != null && v.isJsonPrimitive && v.asJsonPrimitive.isNumber) {
                return v.asInt
            }
        }
        val result = obj.get("result")
        if (result != null && result.isJsonObject) {
            val v = result.asJsonObject.get("id")
            if (v != null && v.isJsonPrimitive && v.asJsonPrimitive.isNumber) {
                return v.asInt
            }
        }
        return 0
    }

    private fun extraerNombre(body: JsonElement?): String {
        if (body == null || !body.isJsonObject) return ""
        val obj = body.asJsonObject
        val n = obj.get("nombre_") ?: obj.get("nombre")
        return if (n != null && n.isJsonPrimitive) n.asString else ""
    }

    fun registrarUsuario(nombre: String, correo: String, contrasena: String) {
        viewModelScope.launch {
            try {
                val usuarioExistente = repository.buscarPorCorreo(correo)
                if (usuarioExistente != null) {
                    _mensaje.value = "Este correo ya está registrado."
                    return@launch
                }

                val respuesta = repository.crearUsuarioXano(
                    CrearUsuarioRequest(nombre = nombre, correo = correo, contrasena = contrasena)
                )

                if (respuesta.isSuccessful) {
                    var idXano = extraerId(respuesta.body())
                    if (idXano <= 0) {
                        try {
                            val remotos = repository.obtenerUsuariosXano()
                            idXano = remotos.firstOrNull { it.correo.equals(correo, ignoreCase = true) }?.id ?: 0
                        } catch (e: Exception) { }
                    }

                    if (idXano <= 0) {
                        _mensaje.value = "Error al obtener el ID del usuario."
                        return@launch
                    }

                    repository.insertarUsuario(
                        UsuarioEntity(idXano = idXano, nombre = nombre, correo = correo, contrasena = contrasena)
                    )
                    _usuarioIdXano.value = idXano
                    _mensaje.value = "Registro exitoso."
                } else {
                    _mensaje.value = "No se pudo registrar. Código: ${respuesta.code()}"
                }
            } catch (e: Exception) {
                _mensaje.value = "Error al registrar: ${e.message}"
            }
        }
    }

    fun iniciarSesion(correo: String, contrasena: String) {
        viewModelScope.launch {
            try {
                val usuarioLocal = repository.buscarPorCorreo(correo)

                if (usuarioLocal != null && usuarioLocal.contrasena == contrasena) {
                    _usuarioIdXano.value = usuarioLocal.idXano
                    _usuarioIngresado.value = true
                    _mensaje.value = "Bienvenido a Mygos Sport."
                    prefs?.edit()?.putInt("usuario_id", usuarioLocal.idXano)?.apply()
                    return@launch
                }

                val respuesta = repository.loginXano(LoginRequest(correo, contrasena))

                if (respuesta.isSuccessful) {
                    var idXano = extraerId(respuesta.body())
                    var nombre = extraerNombre(respuesta.body())

                    if (idXano <= 0) {
                        try {
                            val remotos = repository.obtenerUsuariosXano()
                            val remoto = remotos.firstOrNull { it.correo.equals(correo, ignoreCase = true) }
                            if (remoto != null) {
                                idXano = remoto.id
                                if (nombre.isBlank()) nombre = remoto.nombre
                            }
                        } catch (e: Exception) { }
                    }

                    if (idXano <= 0) {
                        _mensaje.value = "Error al obtener el ID del usuario."
                        return@launch
                    }

                    repository.insertarUsuario(
                        UsuarioEntity(idXano = idXano, nombre = nombre.ifBlank { correo.substringBefore("@") }, correo = correo, contrasena = contrasena)
                    )

                    _usuarioIdXano.value = idXano
                    _usuarioIngresado.value = true
                    _mensaje.value = "Bienvenido a Mygos Sport."
                    prefs?.edit()?.putInt("usuario_id", idXano)?.apply()

                } else {
                    _mensaje.value = "Correo o contraseña incorrectos."
                }
            } catch (e: Exception) {
                val usuarioLocal = try { repository.buscarPorCorreo(correo) } catch (_: Exception) { null }
                if (usuarioLocal != null && usuarioLocal.contrasena == contrasena) {
                    _usuarioIdXano.value = usuarioLocal.idXano
                    _usuarioIngresado.value = true
                    _mensaje.value = "Bienvenido (modo local)."
                    prefs?.edit()?.putInt("usuario_id", usuarioLocal.idXano)?.apply()
                } else {
                    _mensaje.value = "No se pudo iniciar sesión."
                }
            }
        }
    }

    fun registrarInscripcionXano(usuarioIdXano: Int, eventoIdXano: Int, onResultado: (String) -> Unit) {
        if (usuarioIdXano <= 0 || eventoIdXano <= 0) {
            onResultado("Falta un identificador válido.")
            return
        }
        if (eventoIdXano in eventosConInscripcion) {
            onResultado("Ya estabas inscrito.")
            return
        }
        if (eventoIdXano in eventosEnProceso) {
            onResultado("Ya se está enviando.")
            return
        }

        eventosEnProceso.add(eventoIdXano)
        viewModelScope.launch {
            try {
                val respuesta = repository.crearInscripcionXano(
                    CrearInscripcionRequest(usuarioId = usuarioIdXano, eventoId = eventoIdXano, estado = "interesado")
                )
                if (respuesta.isSuccessful) {
                    eventosConInscripcion.add(eventoIdXano)
                    onResultado("Inscripción guardada correctamente.")
                } else {
                    onResultado("Error al guardar. Código: ${respuesta.code()}")
                }
            } catch (e: Exception) {
                onResultado("Error de conexión.")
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
        prefs?.edit()?.clear()?.apply()
    }

    fun cerrarMensaje() {
        _mensaje.value = ""
    }
}

class UsuarioViewModelFactory(
    private val repository: UsuarioRepository,
    private val context: Context?
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(UsuarioViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return UsuarioViewModel(repository, context) as T
        }
        throw IllegalArgumentException("ViewModel desconocido")
    }
}