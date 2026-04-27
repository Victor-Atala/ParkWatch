package com.parkwatch.app.websocket

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import android.util.Log
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.parkwatch.app.R
import com.parkwatch.app.domain.repository.IReportRepository
import com.parkwatch.app.ui.MainActivity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import org.json.JSONObject
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response
import okhttp3.WebSocket
import okhttp3.WebSocketListener
import javax.inject.Inject
import javax.inject.Singleton

/**
 * WebSocketManager — gestiona la conexión WebSocket para actualizaciones en tiempo real.
 *
 * Se conecta al servidor cuando el usuario inicia sesión y se desconecta al cerrarla.
 * Los eventos recibidos se delegan al IReportRepository para actualizar Room.
 */
class WebSocketManager(
    private val context: Context,
    private val okHttpClient: OkHttpClient,
    private val reportRepository: IReportRepository
) {
    companion object {
        private const val TAG = "WebSocketManager"
        // Backend local – asegúrate de que el servidor esté corriendo (node server.js)
        private const val WS_URL = "ws://10.34.221.168:3000/ws"
    }

    private var webSocket: WebSocket? = null
    private var isReconnecting = false

    fun connect() {
        if (webSocket != null) return
        val request = Request.Builder().url(WS_URL).build()
        webSocket = okHttpClient.newWebSocket(request, object : WebSocketListener() {
            override fun onOpen(ws: WebSocket, response: Response) {
                Log.d(TAG, "WebSocket conectado")
            }

            override fun onMessage(ws: WebSocket, text: String) {
                Log.d(TAG, "Mensaje recibido: $text")
                CoroutineScope(Dispatchers.IO).launch {
                    try {
                        val json = JSONObject(text)
                        val event = json.optString("event")
                        val data = json.optJSONObject("data")?.toString() ?: ""

                        when (event) {
                            "new_report" -> {
                                reportRepository.handleWebSocketNewReport(data)
                                val title = json.optJSONObject("data")?.optString("title") ?: "Peligro"
                                showNotification(title)
                            }
                            "update_report" -> {
                                reportRepository.handleWebSocketUpdateReport(data)
                            }
                            "delete_report" -> {
                                val id = json.optJSONObject("data")?.optString("_id") ?: ""
                                reportRepository.handleWebSocketDeleteReport(id)
                            }
                        }
                    } catch (e: Exception) {
                        Log.e(TAG, "Error parseando mensaje WebSocket", e)
                    }
                }
            }

            override fun onFailure(ws: WebSocket, t: Throwable, response: Response?) {
                Log.w(TAG, "WebSocket error: ${t.message}")
                webSocket = null
                reconnect()
            }

            override fun onClosed(ws: WebSocket, code: Int, reason: String) {
                Log.d(TAG, "WebSocket cerrado: $reason")
                webSocket = null
            }
        })
    }

    fun disconnect() {
        webSocket?.close(1000, "Sesión cerrada")
        webSocket = null
    }

    private fun reconnect() {
        if (isReconnecting) return
        isReconnecting = true
        CoroutineScope(Dispatchers.IO).launch {
            Log.d(TAG, "Intentando reconectar WebSocket en 5s...")
            kotlinx.coroutines.delay(5000)
            isReconnecting = false
            connect()
        }
    }

    private fun showNotification(reportTitle: String) {
        val channelId = "parkwatch_alerts"
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val name = "Alertas de ParkWatch"
            val descriptionText = "Notificaciones de nuevos peligros en tu zona"
            val importance = NotificationManager.IMPORTANCE_HIGH
            val channel = NotificationChannel(channelId, name, importance).apply {
                description = descriptionText
            }
            val notificationManager: NotificationManager =
                context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.createNotificationChannel(channel)
        }

        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        val pendingIntent: PendingIntent = PendingIntent.getActivity(
            context, 0, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val builder = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(R.mipmap.ic_launcher) // Asegúrate de usar un ícono válido si cambiaste los íconos
            .setContentTitle("Nuevo reporte en tu zona")
            .setContentText(reportTitle)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)

        try {
            NotificationManagerCompat.from(context).notify(System.currentTimeMillis().toInt(), builder.build())
        } catch (e: SecurityException) {
            Log.e(TAG, "No se tiene permiso para mostrar notificaciones", e)
        }
    }
}
