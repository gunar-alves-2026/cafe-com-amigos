package br.edu.ifes.cafecomamigos.recurso

import android.Manifest
import android.annotation.SuppressLint
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import br.edu.ifes.cafecomamigos.MainActivity
import br.edu.ifes.cafecomamigos.R
import br.edu.ifes.cafecomamigos.data.model.Pedido

/**
 * RECURSO DO DISPOSITIVO: notificação local.
 * Avisa o cliente quando o pedido dele fica PRONTO para retirar no balcão.
 */
object NotificacaoPedido {
    private const val CANAL_ID = "pedidos"

    /** Android 8+ exige um "canal" de notificação (o usuário pode configurá-lo nos Ajustes). */
    fun criarCanal(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val canal = NotificationChannel(
                CANAL_ID,
                "Status dos pedidos",
                NotificationManager.IMPORTANCE_HIGH
            ).apply { description = "Avisa quando o pedido está pronto" }
            context.getSystemService(NotificationManager::class.java).createNotificationChannel(canal)
        }
    }

    /** Android 13+ exige permissão do usuário para notificar. */
    fun temPermissao(context: Context): Boolean =
        Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) ==
            PackageManager.PERMISSION_GRANTED

    @SuppressLint("MissingPermission") // a permissão é verificada logo abaixo
    fun mostrarPedidoPronto(context: Context, pedido: Pedido) {
        if (!temPermissao(context)) return

        // Ao tocar na notificação, abre o app
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pendingIntent = PendingIntent.getActivity(
            context, pedido.id, intent, PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        val notificacao = NotificationCompat.Builder(context, CANAL_ID)
            .setSmallIcon(R.drawable.ic_cafe)
            .setContentTitle("Seu pedido #${pedido.id} está pronto! ☕")
            .setContentText("Pode retirar no balcão, ${pedido.cliente}.")
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .build()

        NotificationManagerCompat.from(context).notify(pedido.id, notificacao)
    }
}
