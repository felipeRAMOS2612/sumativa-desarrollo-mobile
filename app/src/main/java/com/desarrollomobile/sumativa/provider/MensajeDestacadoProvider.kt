package com.desarrollomobile.sumativa.provider

import android.content.ContentProvider
import android.content.ContentValues
import android.content.Context
import android.content.UriMatcher
import android.database.Cursor
import android.database.MatrixCursor
import android.net.Uri

/**
 * Content provider que expone el último mensaje que la persona usuaria publicó en el
 * tablero. Es el puente entre la aplicación y el widget de la pantalla de inicio:
 * el widget no conoce Firebase, solo consulta esta URI.
 *
 * El dato se guarda en preferencias locales porque debe seguir disponible aunque el
 * dispositivo esté sin conexión, que es justamente cuando el widget resulta más útil.
 */
class MensajeDestacadoProvider : ContentProvider() {

    private val comparador = UriMatcher(UriMatcher.NO_MATCH).apply {
        addURI(AUTORIDAD, RUTA_MENSAJE, CODIGO_MENSAJE)
    }

    override fun onCreate(): Boolean = true

    override fun query(
        uri: Uri,
        projection: Array<out String>?,
        selection: String?,
        selectionArgs: Array<out String>?,
        sortOrder: String?
    ): Cursor? {
        if (comparador.match(uri) != CODIGO_MENSAJE) return null
        val contexto = context ?: return null

        val cursor = MatrixCursor(arrayOf(COLUMNA_ID, COLUMNA_TEXTO, COLUMNA_ACTUALIZADO))
        val preferencias = preferenciasDe(contexto)
        cursor.addRow(
            arrayOf<Any?>(
                1,
                preferencias.getString(CLAVE_TEXTO, TEXTO_POR_DEFECTO),
                preferencias.getLong(CLAVE_ACTUALIZADO, 0L)
            )
        )
        return cursor
    }

    override fun insert(uri: Uri, values: ContentValues?): Uri? {
        if (comparador.match(uri) != CODIGO_MENSAJE) return null
        val contexto = context ?: return null
        val texto = values?.getAsString(COLUMNA_TEXTO) ?: return null

        guardarMensaje(contexto, texto)
        contexto.contentResolver.notifyChange(uri, null)
        return uri
    }

    override fun update(
        uri: Uri,
        values: ContentValues?,
        selection: String?,
        selectionArgs: Array<out String>?
    ): Int = if (insert(uri, values) != null) 1 else 0

    override fun delete(uri: Uri, selection: String?, selectionArgs: Array<out String>?): Int {
        val contexto = context ?: return 0
        preferenciasDe(contexto).edit().clear().apply()
        contexto.contentResolver.notifyChange(uri, null)
        return 1
    }

    override fun getType(uri: Uri): String? = when (comparador.match(uri)) {
        CODIGO_MENSAJE -> "vnd.android.cursor.item/vnd.$AUTORIDAD.$RUTA_MENSAJE"
        else -> null
    }

    companion object {
        const val AUTORIDAD = "com.desarrollomobile.sumativa.provider"
        const val RUTA_MENSAJE = "mensaje_destacado"

        const val COLUMNA_ID = "_id"
        const val COLUMNA_TEXTO = "texto"
        const val COLUMNA_ACTUALIZADO = "actualizado"

        const val TEXTO_POR_DEFECTO = "Abre la app para publicar un mensaje"

        private const val CODIGO_MENSAJE = 1
        private const val PREFERENCIAS = "mensaje_destacado"
        private const val CLAVE_TEXTO = "texto"
        private const val CLAVE_ACTUALIZADO = "actualizado"

        val URI_MENSAJE: Uri = Uri.parse("content://$AUTORIDAD/$RUTA_MENSAJE")

        private fun preferenciasDe(contexto: Context) =
            contexto.getSharedPreferences(PREFERENCIAS, Context.MODE_PRIVATE)

        /** Guarda el mensaje destacado sin pasar por el resolver, para uso interno. */
        fun guardarMensaje(contexto: Context, texto: String) {
            preferenciasDe(contexto).edit()
                .putString(CLAVE_TEXTO, texto)
                .putLong(CLAVE_ACTUALIZADO, System.currentTimeMillis())
                .apply()
        }

        /** Lee el mensaje destacado a través del content resolver. */
        fun leerMensaje(contexto: Context): String {
            contexto.contentResolver.query(URI_MENSAJE, null, null, null, null)?.use { cursor ->
                if (cursor.moveToFirst()) {
                    val indice = cursor.getColumnIndex(COLUMNA_TEXTO)
                    if (indice >= 0) return cursor.getString(indice) ?: TEXTO_POR_DEFECTO
                }
            }
            return TEXTO_POR_DEFECTO
        }

        /** Publica un mensaje nuevo notificando a los observadores, como el widget. */
        fun publicarMensaje(contexto: Context, texto: String) {
            val valores = ContentValues().apply { put(COLUMNA_TEXTO, texto) }
            contexto.contentResolver.insert(URI_MENSAJE, valores)
        }
    }
}
