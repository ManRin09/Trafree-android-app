package com.trafree.app

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.view.inputmethod.EditorInfo
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.activity.SystemBarStyle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class LoginActivity : AppCompatActivity() {

    private lateinit var dbHelper: DatabaseHelper

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT)
        )
        setContentView(R.layout.activity_login)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val bars = insets.getInsets(
                WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.ime()
            )
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom)
            insets
        }

        dbHelper = DatabaseHelper(this)
        // Inicializa la base de datos y garantiza que el usuario demo esté precargado
        dbHelper.readableDatabase

        val inputEmail = findViewById<EditText>(R.id.inputEmail)
        val inputPassword = findViewById<EditText>(R.id.inputPassword)
        val btnIniciarSesion = findViewById<Button>(R.id.btnIniciarSesion)
        val tvIrRegistro = findViewById<TextView>(R.id.tvIrRegistro)

        val ejecutarLogin = {
            val email = inputEmail.text.toString().trim()
            val contrasena = inputPassword.text.toString()

            if (email.isEmpty() || contrasena.isBlank()) {
                Toast.makeText(
                    this,
                    getString(R.string.msg_campos_vacios),
                    Toast.LENGTH_SHORT
                ).show()
                if (email.isEmpty()) {
                    inputEmail.requestFocus()
                } else {
                    inputPassword.requestFocus()
                }
            } else {
                val nombreUsuario = dbHelper.autenticarUsuario(email, contrasena)
                if (nombreUsuario != null) {
                    Toast.makeText(
                        this,
                        getString(R.string.msg_bienvenida, nombreUsuario),
                        Toast.LENGTH_SHORT
                    ).show()
                    val intent = Intent(this, HomeActivity::class.java).apply {
                        putExtra(HomeActivity.EXTRA_NOMBRE_USUARIO, nombreUsuario)
                    }
                    startActivity(intent)
                    finish()
                } else {
                    Toast.makeText(
                        this,
                        getString(R.string.msg_credenciales_invalidas),
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        }

        btnIniciarSesion.setOnClickListener {
            ejecutarLogin()
        }

        inputPassword.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_DONE) {
                ejecutarLogin()
                true
            } else {
                false
            }
        }

        tvIrRegistro.setOnClickListener {
            val intent = Intent(this, RegistroActivity::class.java)
            startActivity(intent)
        }
    }

    override fun onDestroy() {
        if (::dbHelper.isInitialized) {
            dbHelper.close()
        }
        super.onDestroy()
    }
}
