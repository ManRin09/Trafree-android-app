package com.trafree.app

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

class DatabaseHelper(context: Context) :
    SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    override fun onCreate(db: SQLiteDatabase) {
        val createUsuariosTable = """
            CREATE TABLE $TABLE_USUARIOS (
                $COL_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COL_DOCUMENTO TEXT NOT NULL,
                $COL_NOMBRE TEXT NOT NULL,
                $COL_APELLIDO TEXT NOT NULL,
                $COL_EMAIL TEXT NOT NULL UNIQUE COLLATE NOCASE,
                $COL_CONTRASENA TEXT NOT NULL
            )
        """.trimIndent()
        db.execSQL(createUsuariosTable)
        precargarUsuarioDemo(db)
    }

    override fun onOpen(db: SQLiteDatabase) {
        super.onOpen(db)
        if (!db.isReadOnly) {
            precargarUsuarioDemo(db)
        }
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS $TABLE_USUARIOS")
        onCreate(db)
    }

    private fun precargarUsuarioDemo(db: SQLiteDatabase) {
        val cursor = db.rawQuery(
            "SELECT 1 FROM $TABLE_USUARIOS WHERE LOWER($COL_EMAIL) = LOWER(?) LIMIT 1",
            arrayOf(DEMO_EMAIL)
        )
        val existe = cursor.use { it.moveToFirst() }
        if (!existe) {
            val values = ContentValues().apply {
                put(COL_DOCUMENTO, DEMO_DOCUMENTO)
                put(COL_NOMBRE, DEMO_NOMBRE)
                put(COL_APELLIDO, DEMO_APELLIDO)
                put(COL_EMAIL, DEMO_EMAIL)
                put(COL_CONTRASENA, DEMO_CONTRASENA)
            }
            db.insertWithOnConflict(TABLE_USUARIOS, null, values, SQLiteDatabase.CONFLICT_IGNORE)
        }
    }

    /**
     * Valida las credenciales y devuelve el nombre del usuario si coinciden, o null en caso contrario.
     */
    fun autenticarUsuario(email: String, contrasena: String): String? {
        val db = readableDatabase
        val cursor = db.rawQuery(
            "SELECT $COL_NOMBRE FROM $TABLE_USUARIOS WHERE LOWER($COL_EMAIL) = LOWER(?) AND $COL_CONTRASENA = ? LIMIT 1",
            arrayOf(email.trim(), contrasena)
        )
        return cursor.use {
            if (it.moveToFirst()) {
                it.getString(it.getColumnIndexOrThrow(COL_NOMBRE))
            } else {
                null
            }
        }
    }

    /**
     * Verifica si ya existe un usuario registrado con el correo electrónico indicado.
     */
    fun existeEmail(email: String): Boolean {
        val db = readableDatabase
        val cursor = db.rawQuery(
            "SELECT 1 FROM $TABLE_USUARIOS WHERE LOWER($COL_EMAIL) = LOWER(?) LIMIT 1",
            arrayOf(email.trim())
        )
        return cursor.use { it.moveToFirst() }
    }

    /**
     * Inserta un nuevo usuario en la tabla usuarios.
     */
    fun registrarUsuario(
        documento: String,
        nombre: String,
        apellido: String,
        email: String,
        contrasena: String
    ): Boolean {
        val db = writableDatabase
        val values = ContentValues().apply {
            put(COL_DOCUMENTO, documento.trim())
            put(COL_NOMBRE, nombre.trim())
            put(COL_APELLIDO, apellido.trim())
            put(COL_EMAIL, email.trim().lowercase())
            put(COL_CONTRASENA, contrasena)
        }
        val resultado = db.insert(TABLE_USUARIOS, null, values)
        return resultado != -1L
    }

    companion object {
        private const val DATABASE_NAME = "trafree.db"
        private const val DATABASE_VERSION = 1

        const val TABLE_USUARIOS = "usuarios"
        const val COL_ID = "id"
        const val COL_DOCUMENTO = "documento"
        const val COL_NOMBRE = "nombre"
        const val COL_APELLIDO = "apellido"
        const val COL_EMAIL = "email"
        const val COL_CONTRASENA = "contrasena"

        const val DEMO_DOCUMENTO = "1000000000"
        const val DEMO_NOMBRE = "Usuario Demo"
        const val DEMO_APELLIDO = "Trafree"
        const val DEMO_EMAIL = "usuario@trafree.com"
        const val DEMO_CONTRASENA = "123456"
    }
}
