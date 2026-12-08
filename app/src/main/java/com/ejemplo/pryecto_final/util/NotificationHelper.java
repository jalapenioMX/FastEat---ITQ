package com.ejemplo.pryecto_final.util;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.Context;
import android.os.Build;
import androidx.core.app.NotificationCompat;
import com.ejemplo.pryecto_final.R;

/**
 * Módulo de Alertas de Entrega (Firebase Cloud Messaging / Push prioritario)
 *
 * Requisito PRD 4:
 * Push prioritario cuando el pedido pasa a estado "Listo para recoger".
 */
public class NotificationHelper {

    private static final String CHANNEL_ID = "fasteat_delivery_alerts";
    private static final String CHANNEL_NAME = "Alertas de Entrega FastEat";
    private static final int NOTIFICATION_ID = 1001;

    /**
     * Muestra una notificación push de alta prioridad cuando la cocina marca el pedido como "Listo para entregar".
     */
    public static void showOrderReadyNotification(Context context, String orderId) {
        NotificationManager manager = (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);
        if (manager == null) return;

        // Crear canal de notificación para Android 8.0 (API 26+)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                    CHANNEL_ID,
                    CHANNEL_NAME,
                    NotificationManager.IMPORTANCE_HIGH
            );
            channel.setDescription("Notificaciones cuando tu pedido de la cafetería esté listo");
            channel.enableVibration(true);
            manager.createNotificationChannel(channel);
        }

        NotificationCompat.Builder builder = new NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(R.mipmap.ic_launcher)
                .setContentTitle("¡Tu pedido está listo! 🍔☕")
                .setContentText("El pedido #" + orderId.substring(Math.max(0, orderId.length() - 5)) + " ya se encuentra listo para retirar en caja.")
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setAutoCancel(true);

        manager.notify(NOTIFICATION_ID, builder.build());
    }
}
