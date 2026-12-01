package com.example.mygossport

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.material3.MaterialTheme
import androidx.core.content.ContextCompat
import androidx.lifecycle.ViewModelProvider
import com.example.mygossport.data.DatabaseProvider
import com.example.mygossport.repository.EventoRepository
import com.example.mygossport.repository.UsuarioRepository
import com.example.mygossport.ui.MygosApp
import com.example.mygossport.viewmodel.EventoViewModel
import com.example.mygossport.viewmodel.EventoViewModelFactory
import com.example.mygossport.viewmodel.UsuarioViewModel
import com.example.mygossport.viewmodel.UsuarioViewModelFactory

class MainActivity : ComponentActivity() {

    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { _: Boolean -> }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        NotificacionHelper.crearCanalNotificacion(this)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                requestPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }

        val baseDatos = DatabaseProvider.obtenerBaseDatos(this)

        val eventoRepository = EventoRepository(baseDatos.eventoDao())
        val eventoFactory = EventoViewModelFactory(eventoRepository, this)
        val eventoViewModel = ViewModelProvider(this, eventoFactory).get(EventoViewModel::class.java)

        val usuarioRepository = UsuarioRepository(baseDatos.usuarioDao())
        // Le pasamos 'this' (el contexto) a la factory
        val usuarioFactory = UsuarioViewModelFactory(usuarioRepository, this)
        val usuarioViewModel = ViewModelProvider(this, usuarioFactory).get(UsuarioViewModel::class.java)

        setContent {
            MaterialTheme {
                MygosApp(
                    usuarioViewModel = usuarioViewModel,
                    eventoViewModel = eventoViewModel
                )
            }
        }
    }
}