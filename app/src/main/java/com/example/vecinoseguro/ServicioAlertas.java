package com.example.vecinoseguro;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.media.AudioAttributes;
import android.media.RingtoneManager;
import android.net.Uri;
import android.os.Build;
import android.os.IBinder;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.app.NotificationCompat;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

public class ServicioAlertas extends Service {

    DatabaseReference referencia;
    ValueEventListener oyente;

    @Override
    public void onCreate() {
        super.onCreate();
        // Conectamos a la base de datos
        referencia = FirebaseDatabase.getInstance().getReference("Alertas");
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        if (oyente == null) {
            oyente = referencia.addValueEventListener(new ValueEventListener() {
                @Override
                public void onDataChange(@NonNull DataSnapshot snapshot) {
                    // Solo notificamos si hay datos
                    if (snapshot.exists()) {
                        // TRUCO: Notificamos con un ID único basado en la hora
                        // para que siempre suene como nueva
                        mostrarNotificacion("¡ALERTA VECINAL!", "Se ha reportado una emergencia.");
                    }
                }

                @Override
                public void onCancelled(@NonNull DatabaseError error) {}
            });
        }
        return START_STICKY;
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        if (referencia != null && oyente != null) {
            referencia.removeEventListener(oyente);
        }
    }

    @Nullable
    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }

    private void mostrarNotificacion(String titulo, String mensaje) {
        // CAMBIAMOS EL NOMBRE DEL CANAL PARA FORZAR EL "POP-UP"
        String canalId = "canal_vecino_v3_urgente";
        NotificationManager manager = (NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE);
        Uri sonido = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel canal = new NotificationChannel(canalId, "Alertas Urgentes", NotificationManager.IMPORTANCE_HIGH);

            // Configuración agresiva para que suene sí o sí
            canal.setDescription("Notificaciones de emergencia");
            canal.enableVibration(true);
            canal.setVibrationPattern(new long[]{0, 500, 200, 500}); // VIBRACIÓN: Brrr... Brrr...

            AudioAttributes audioAttributes = new AudioAttributes.Builder()
                    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                    .setUsage(AudioAttributes.USAGE_NOTIFICATION)
                    .build();
            canal.setSound(sonido, audioAttributes);

            manager.createNotificationChannel(canal);
        }

        NotificationCompat.Builder builder = new NotificationCompat.Builder(this, canalId)
                .setSmallIcon(android.R.drawable.ic_dialog_alert)
                .setContentTitle(titulo)
                .setContentText(mensaje)
                .setSound(sonido)
                .setVibrate(new long[]{0, 500, 200, 500}) // Vibración también aquí por si acaso
                .setPriority(NotificationCompat.PRIORITY_MAX) // PRIORIDAD MÁXIMA
                .setDefaults(NotificationCompat.DEFAULT_ALL)
                .setAutoCancel(true);

        // AQUÍ ESTABA EL ERROR: Usamos la hora actual como ID para que sea único
        int idUnico = (int) System.currentTimeMillis();
        manager.notify(idUnico, builder.build());
    }
}