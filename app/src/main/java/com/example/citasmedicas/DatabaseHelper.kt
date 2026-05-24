package com.example.citasmedicas

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

data class Cita(
    val id       : Int    = 0,
    val nombre   : String = "",
    val telefono : String = "",
    val fecha    : String = "",
    val hora     : String = ""
)

class DatabaseHelper(context: Context) :
    SQLiteOpenHelper(context, DB_NAME, null, DB_VERSION) {

    companion object {
        private const val DB_NAME    = "citas_medicas.db"
        private const val DB_VERSION = 1
        private const val TABLE      = "citas"
        private const val COL_ID     = "id"
        private const val COL_NOMBRE = "nombre"
        private const val COL_TEL    = "telefono"
        private const val COL_FECHA  = "fecha"
        private const val COL_HORA   = "hora"
    }

    override fun onCreate(db: SQLiteDatabase?) {
        db?.execSQL("""
            CREATE TABLE $TABLE (
                $COL_ID     INTEGER PRIMARY KEY AUTOINCREMENT,
                $COL_NOMBRE TEXT    NOT NULL,
                $COL_TEL    TEXT    NOT NULL,
                $COL_FECHA  TEXT    NOT NULL,
                $COL_HORA   TEXT    NOT NULL
            )
        """)
    }

    override fun onUpgrade(db: SQLiteDatabase?, o: Int, n: Int) {
        db?.execSQL("DROP TABLE IF EXISTS $TABLE")
        onCreate(db)
    }

    // ── CREATE ────────────────────────────────────────────────────────────────
    fun insertarCita(cita: Cita): Boolean {
        val db = writableDatabase
        return try {
            val v = ContentValues().apply {
                put(COL_NOMBRE, cita.nombre)
                put(COL_TEL,    cita.telefono)
                put(COL_FECHA,  cita.fecha)
                put(COL_HORA,   cita.hora)
            }
            val r = db.insert(TABLE, null, v)
            db.close()
            r != -1L
        } catch (e: Exception) { db.close(); false }
    }

    // ── READ ──────────────────────────────────────────────────────────────────
    fun obtenerCitas(): List<Cita> {
        val db   = readableDatabase
        val list = mutableListOf<Cita>()
        val cur  = db.query(TABLE,
            arrayOf(COL_ID, COL_NOMBRE, COL_TEL, COL_FECHA, COL_HORA),
            null, null, null, null, "$COL_ID DESC")
        if (cur.moveToFirst()) {
            do {
                list.add(Cita(
                    id       = cur.getInt(cur.getColumnIndexOrThrow(COL_ID)),
                    nombre   = cur.getString(cur.getColumnIndexOrThrow(COL_NOMBRE)),
                    telefono = cur.getString(cur.getColumnIndexOrThrow(COL_TEL)),
                    fecha    = cur.getString(cur.getColumnIndexOrThrow(COL_FECHA)),
                    hora     = cur.getString(cur.getColumnIndexOrThrow(COL_HORA))
                ))
            } while (cur.moveToNext())
        }
        cur.close(); db.close()
        return list
    }

    // ── UPDATE ────────────────────────────────────────────────────────────────
    fun actualizarCita(cita: Cita): Boolean {
        val db = writableDatabase
        return try {
            val v = ContentValues().apply {
                put(COL_NOMBRE, cita.nombre)
                put(COL_TEL,    cita.telefono)
                put(COL_FECHA,  cita.fecha)
                put(COL_HORA,   cita.hora)
            }
            val r = db.update(TABLE, v, "$COL_ID=?", arrayOf(cita.id.toString()))
            db.close()
            r > 0
        } catch (e: Exception) { db.close(); false }
    }

    // ── DELETE ────────────────────────────────────────────────────────────────
    fun eliminarCita(id: Int): Boolean {
        val db = writableDatabase
        return try {
            val r = db.delete(TABLE, "$COL_ID=?", arrayOf(id.toString()))
            db.close()
            r > 0
        } catch (e: Exception) { db.close(); false }
    }
}
