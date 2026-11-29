package com.trafree.app

import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.view.View
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputMethodManager
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.activity.SystemBarStyle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class HomeActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT)
        )
        setContentView(R.layout.activity_home)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val bars = insets.getInsets(
                WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.ime()
            )
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom)
            insets
        }

        val tvSaludo = findViewById<TextView>(R.id.tvSaludo)
        val inputRecogida = findViewById<EditText>(R.id.inputRecogida)
        val inputDestino = findViewById<EditText>(R.id.inputDestino)
        val btnSolicitarViaje = findViewById<Button>(R.id.btnSolicitarViaje)
        val btnCerrarSesion = findViewById<Button>(R.id.btnCerrarSesion)
        val cardEstadoViaje = findViewById<LinearLayout>(R.id.cardEstadoViaje)
        val tvDetalleRuta = findViewById<TextView>(R.id.tvDetalleRuta)

        val nombreUsuario = intent.getStringExtra(EXTRA_NOMBRE_USUARIO)
            ?.trim()
            ?.takeIf { it.isNotEmpty() }
            ?: DatabaseHelper.DEMO_NOMBRE

        tvSaludo.text = getString(R.string.home_saludo, nombreUsuario)

        val solicitarViaje = {
            val recogida = inputRecogida.text.toString().trim()
            val destino = inputDestino.text.toString().trim()

            if (recogida.isEmpty() || destino.isEmpty()) {
                Toast.makeText(
                    this,
                    getString(R.string.msg_campos_viaje_vacios),
                    Toast.LENGTH_SHORT
                ).show()
                if (recogida.isEmpty()) {
                    inputRecogida.requestFocus()
                } else {
                    inputDestino.requestFocus()
                }
            } else {
                ocultarTeclado()
                cardEstadoViaje.visibility = View.VISIBLE
                tvDetalleRuta.text = getString(R.string.home_estado_ruta, recogida, destino)
                Toast.makeText(
                    this,
                    getString(R.string.msg_buscando_conductor, destino),
                    Toast.LENGTH_LONG
                ).show()
            }
        }

        btnSolicitarViaje.setOnClickListener {
            solicitarViaje()
        }

        inputDestino.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_DONE) {
                solicitarViaje()
                true
            } else {
                false
            }
        }

        btnCerrarSesion.setOnClickListener {
            Toast.makeText(
                this,
                getString(R.string.msg_sesion_cerrada),
                Toast.LENGTH_SHORT
            ).show()
            val intentLogin = Intent(this, LoginActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            }
            startActivity(intentLogin)
            finish()
        }
    }

    private fun ocultarTeclado() {
        val currentView = currentFocus ?: return
        val imm = getSystemService(Context.INPUT_METHOD_SERVICE) as? InputMethodManager
        imm?.hideSoftInputFromWindow(currentView.windowToken, 0)
        currentView.clearFocus()
    }

    companion object {
        const val EXTRA_NOMBRE_USUARIO = "extra_nombre_usuario"
    }
}
