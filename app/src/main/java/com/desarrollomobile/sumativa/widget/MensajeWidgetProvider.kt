package com.desarrollomobile.sumativa.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import com.desarrollomobile.sumativa.MainActivity
import com.desarrollomobile.sumativa.R
import com.desarrollomobile.sumativa.provider.MensajeDestacadoProvider

/**
 * Widget de la pantalla de inicio que muestra el último mensaje publicado. Permite
 * que la persona usuaria enseñe su mensaje sin desbloquear ni abrir la aplicación,
 * que es el escenario más frecuente en una interacción rápida de la vida cotidiana.
 */
class MensajeWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        appWidgetIds.forEach { identificador ->
            val vistas = RemoteViews(context.packageName, R.layout.widget_mensaje)
            vistas.setTextViewText(
                R.id.widget_texto_mensaje,
                MensajeDestacadoProvider.leerMensaje(context)
            )
            vistas.setOnClickPendingIntent(R.id.widget_contenedor, intentDeApertura(context))
            appWidgetManager.updateAppWidget(identificador, vistas)
        }
    }

    private fun intentDeApertura(context: Context): PendingIntent =
        PendingIntent.getActivity(
            context,
            0,
            Intent(context, MainActivity::class.java),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

    companion object {
        /** Fuerza el refresco del widget tras publicar un mensaje nuevo en la app. */
        fun refrescar(context: Context) {
            val administrador = AppWidgetManager.getInstance(context)
            val identificadores = administrador.getAppWidgetIds(
                ComponentName(context, MensajeWidgetProvider::class.java)
            )
            if (identificadores.isEmpty()) return

            val actualizacion = Intent(context, MensajeWidgetProvider::class.java).apply {
                action = AppWidgetManager.ACTION_APPWIDGET_UPDATE
                putExtra(AppWidgetManager.EXTRA_APPWIDGET_IDS, identificadores)
            }
            context.sendBroadcast(actualizacion)
        }
    }
}
