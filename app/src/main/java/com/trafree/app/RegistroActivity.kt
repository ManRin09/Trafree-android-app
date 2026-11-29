package com.trafree.app

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.view.inputmethod.EditorInfo
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.activity.SystemBarStyle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class RegistroActivity : AppCompatActivity() {

    private lateinit var dbHelper: DatabaseHelper

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT)
        )
        setContentView(R.layout.activity_registro)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val bars = insets.getInsets(
                WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.ime()
            )
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom)
            insets
        }

        dbHelper = DatabaseHelper(this)

        val inputDocumento = findViewById<EditText>(R.id.inputDocumento)
        val inputNombre = findViewById<EditText>(R.id.inputNombre)
        val inputApellido = findViewById<EditText>(R.id.inputApellido)
        val inputEmail = findViewById<EditText>(R.id.inputEmailRegistro)
        val inputPassword = findViewById<EditText>(R.id.inputPasswordRegistro)
        val btnCrearCuenta = findViewById<Button>(R.id.btnCrearCuenta)
        val btnVolverLogin = findViewById<Button>(R.id.btnVolverLogin)

        val volverALogin = {
            val intent = Intent(this, LoginActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
            }
            startActivity(intent)
            finish()
        }

        val ejecutarRegistro = {
            val documento = inputDocumento.text.toString().trim()
            val nombre = inputNombre.text.toString().trim()
            val apellido = inputApellido.text.toString().trim()
            val email = inputEmail.text.toString().trim()
            val contrasena = inputPassword.text.toString()

            when {
                documento.isEmpty() || nombre.isEmpty() || apellido.isEmpty() ||
                    email.isEmpty() || contrasena.isBlank() -> {
                    Toast.makeText(
                        this,
                        getString(R.string.msg_campos_vacios),
                        Toast.LENGTH_SHORT
                    ).show()
                }
                dbHelper.existeEmail(email) -> {
                    Toast.makeText(
                        this,
                        getString(R.string.msg_email_existente),
                        Toast.LENGTH_SHORT
                    ).show()
                    inputEmail.requestFocus()
                }
                else -> {
                    val registrado = dbHelper.registrarUsuario(
                        documento = documento,
                        nombre = nombre,
                        apellido = apellido,
                        email = email,
                        contrasena = contrasena
                    )
                    if (registrado) {
                        Toast.makeText(
                            this,
                            getString(R.string.msg_registro_exitoso),
                            Toast.LENGTH_SHORT
                        ).show()
                        volverALogin()
                    } else {
                        Toast.makeText(
                            this,
                            getString(R.string.msg_registro_error),
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }
            }
        }

        btnCrearCuenta.setOnClickListener {
            ejecutarRegistro()
        }

        inputPassword.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_DONE) {
                ejecutarRegistro()
                true
            } else {
                false
            }
        }

        btnVolverLogin.setOnClickListener {
            volverALogin()
        }
    }

    override fun onDestroy() {
        if (::dbHelper.isInitialized) {
            dbHelper.close()
        }
        super.onDestroy()
    }
}
