package com.example.mygossport.viewmodel

import com.example.mygossport.data.UsuarioDao
import com.example.mygossport.data.UsuarioEntity
import com.example.mygossport.data.remote.LoginRequest
import com.example.mygossport.repository.UsuarioRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.*
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import retrofit2.Response

@OptIn(ExperimentalCoroutinesApi::class)
class UsuarioViewModelTest {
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
    fun `inicia sesion correctamente con datos locales`() = runTest {
        println("INICIO: comprobar login local exitoso.")

        val usuarioFalso = UsuarioEntity(id = 1, idXano = 10, nombre = "Juan", correo = "juan@mail.com", contrasena = "123456")
        val fakeRepo = FakeUsuarioRepository(buscarPorCorreoResult = usuarioFalso)

        // Aquí ya no dará error gracias al '?' en el constructor
        val viewModel = UsuarioViewModel(fakeRepo, null)

        viewModel.iniciarSesion("juan@mail.com", "123456")
        advanceUntilIdle()

        assertTrue(viewModel.usuarioIngresado.value)
        assertEquals(10, viewModel.usuarioIdXano.value)
        println("CORRECTO: sesion iniciada.")
    }

    private class FakeUsuarioRepository(
        private val buscarPorCorreoResult: UsuarioEntity?
    ) : UsuarioRepository(FakeUsuarioDao()) {
        override suspend fun buscarPorCorreo(correo: String): UsuarioEntity? {
            return buscarPorCorreoResult
        }
        override suspend fun loginXano(login: LoginRequest): Response<com.google.gson.JsonElement> {
            return Response.error(401, "".toResponseBody())
        }
    }

    private class FakeUsuarioDao : UsuarioDao {
        override suspend fun insertarUsuario(usuario: UsuarioEntity) {}
        override suspend fun buscarPorCorreo(correo: String): UsuarioEntity? = null
    }
}