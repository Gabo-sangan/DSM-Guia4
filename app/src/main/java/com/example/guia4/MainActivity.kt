package com.example.guia4

import android.Manifest
import android.app.AlertDialog
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.util.Log
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat

class MainActivity : AppCompatActivity() {

    private val TAG = "Guia4-Permisos"
    private val CODIGO_SOLICITUD_GRABAR = 101

    private lateinit var btnCamera: Button
    private lateinit var btnIniciarGrabacion: Button
    private lateinit var tvEstadoGrabacion: TextView

    // Callback moderno para la simulación de la grabadora (Parte IV)
    private val solicitarPermisoAudio = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { concedido ->
        if (concedido) {
            Log.i(TAG, "Permiso de audio concedido por el usuario")
            habilitarBotonGrabacion(true)
            tvEstadoGrabacion.text = getString(R.string.estado_esperando_permiso)
        } else {
            Log.i(TAG, "Permiso de audio denegado por el usuario")
            tvEstadoGrabacion.text = getString(R.string.estado_permiso_denegado)
            habilitarBotonGrabacion(false)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // ---- Parte 1 y 2: comprobación/solicitud de permiso RECORD_AUDIO (flujo clásico) ----
        configurarPermiso()

        // ---- Parte 3: botón para abrir CamaraActivity ----
        btnCamera = findViewById(R.id.btnCamara)
        btnCamera.setOnClickListener {
            val intent = Intent(this, CamaraActivity::class.java)
            startActivity(intent)
        }

        // ---- Parte 4: controles de la simulación de grabadora ----
        btnIniciarGrabacion = findViewById(R.id.btnIniciarGrabacion)
        tvEstadoGrabacion = findViewById(R.id.tvEstadoGrabacion)

        comprobarPermisoInicial()

        btnIniciarGrabacion.setOnClickListener {
            iniciarGrabacion()
        }
    }

    // 2. Configurar permisos (Parte 2 - flujo con onRequestPermissionsResult)
    private fun configurarPermiso() {
        val estadoPermiso = ContextCompat.checkSelfPermission(
            this,
            Manifest.permission.RECORD_AUDIO
        )

        if (estadoPermiso != PackageManager.PERMISSION_GRANTED) {
            Log.i(TAG, getString(R.string.permiso_audio_denegado))

            val mostrarRequest = ActivityCompat.shouldShowRequestPermissionRationale(
                this,
                Manifest.permission.RECORD_AUDIO
            )

            if (mostrarRequest) {
                val builder = AlertDialog.Builder(this)
                builder.setMessage(getString(R.string.permiso_audio_requerido))
                    .setTitle("Permiso requerido")
                builder.setPositiveButton("OK") { _, _ ->
                    Log.i(TAG, "Seleccionado")
                    solicitudPermiso()
                }
                builder.setNegativeButton("Cancelar", null)
                val dialog = builder.create()
                dialog.show()
            } else {
                solicitudPermiso()
            }
        }
    }

    // 3. Solicitud de permiso (Parte 2)
    private fun solicitudPermiso() {
        ActivityCompat.requestPermissions(
            this,
            arrayOf(Manifest.permission.RECORD_AUDIO),
            CODIGO_SOLICITUD_GRABAR
        )
    }

    // 4. Manejo de respuesta de solicitud de permiso (Parte 2)
    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        when (requestCode) {
            CODIGO_SOLICITUD_GRABAR -> {
                if (grantResults.isEmpty() || grantResults[0] != PackageManager.PERMISSION_GRANTED) {
                    Log.i(TAG, getString(R.string.permiso_audio_denegado_usuario))
                    Toast.makeText(
                        applicationContext,
                        getString(R.string.permiso_audio_denegado_usuario),
                        Toast.LENGTH_SHORT
                    ).show()
                } else {
                    Log.i(TAG, getString(R.string.permiso_audio_concedido_usuario))
                    Toast.makeText(
                        applicationContext,
                        getString(R.string.permiso_audio_concedido_usuario),
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        }
    }

    // ---------------- Parte IV: Simulación de grabadora de audio ----------------

    // 1. Verifica el permiso al arrancar la app
    private fun comprobarPermisoInicial() {
        val permisoConcedido = ContextCompat.checkSelfPermission(
            this,
            Manifest.permission.RECORD_AUDIO
        ) == PackageManager.PERMISSION_GRANTED

        if (permisoConcedido) {
            habilitarBotonGrabacion(true)
            tvEstadoGrabacion.text = getString(R.string.estado_esperando_permiso)
        } else {
            habilitarBotonGrabacion(true) // visible para poder solicitarlo
            solicitarPermisoAudio.launch(Manifest.permission.RECORD_AUDIO)
        }
    }

    // 2. Acción al presionar "Iniciar Grabación"
    private fun iniciarGrabacion() {
        val permisoConcedido = ContextCompat.checkSelfPermission(
            this,
            Manifest.permission.RECORD_AUDIO
        ) == PackageManager.PERMISSION_GRANTED

        if (permisoConcedido) {
            tvEstadoGrabacion.text = getString(R.string.estado_grabando)
            Log.i(TAG, "Grabando audio...")
        } else {
            solicitarPermisoAudio.launch(Manifest.permission.RECORD_AUDIO)
        }
    }

    // 3. Habilita o deshabilita el botón según el permiso
    private fun habilitarBotonGrabacion(habilitado: Boolean) {
        btnIniciarGrabacion.isEnabled = habilitado
    }
}