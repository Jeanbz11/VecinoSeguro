package com.example.vecinoseguro;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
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
import com.google.firebase.database.Query; // IMPORTANTE
import com.google.firebase.database.ValueEventListener;

public class ServicioAlertas extends Service {

    DatabaseReference referencia;
    ValueEventListener oyente;
    String miNombreUsuario;

    @Override
    public void onCreate() {
        super.onCreate();
        referencia = FirebaseDatabase.getInstance().getReference("Alertas");
        SharedPreferences prefs = getSharedPreferences("MisDatos", MODE_PRIVATE);
        miNombreUsuario = prefs.getString("nombre", "");
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        if (oyente == null) {
            // SOLUCIÓN: Usamos un Query para pedir solo el ÚLTIMO registro
            Query ultimaAlertaQuery = referencia.limitToLast(1);

            oyente = ultimaAlertaQuery.addValueEventListener(new ValueEventListener() {
                @Override
                public void onDataChange(@NonNull DataSnapshot snapshot) {
                    if (snapshot.exists()) {
                        for (DataSnapshot alertaSnapshot : snapshot.getChildren()) {
                            String autorAlerta = alertaSnapshot.child("usuario").getValue(String.class);
                            String tipoAlerta = alertaSnapshot.child("tipo").getValue(String.class);
                            Long timestamp = alertaSnapshot.child("timestamp").getValue(Long.class);

                            // 1. Filtro de emisor (No sonar si soy yo)
                            if (autorAlerta != null && autorAlerta.equals(miNombreUsuario)) {
                                continue;
                            }

                            // 2. Filtro de Tiempo: Solo notificar si la alerta ocurrió hace menos de 10 segundos
                            // Esto evita que al abrir la app se disparen alertas viejas del historial
                            long ahora = System.currentTimeMillis();
                            if (timestamp != null && (ahora - timestamp) < 10000) {
                                mostrarNotificacion("¡ALERTA VECINAL!", "Emergencia: " + tipoAlerta + " reportada por " + autorAlerta);
                            }
                        }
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
        String canalId = "canal_vecino_final_no_repeat";
        NotificationManager manager = (NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE);
        Uri sonidoDefecto = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel canal = new NotificationChannel(canalId, "Alertas Realtime", NotificationManager.IMPORTANCE_HIGH);
            canal.enableVibration(true);

            AudioAttributes audioAttributes = new AudioAttributes.Builder()
                    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                    .setUsage(AudioAttributes.USAGE_NOTIFICATION)
                    .build();
            canal.setSound(sonidoDefecto, audioAttributes);

            if (manager != null) manager.createNotificationChannel(canal);
        }

        NotificationCompat.Builder builder = new NotificationCompat.Builder(this, canalId)
                .setSmallIcon(android.R.drawable.ic_dialog_alert)
                .setContentTitle(titulo)
                .setContentText(mensaje)
                .setPriority(NotificationCompat.PRIORITY_MAX)
                .setSound(sonidoDefecto)
                .setVibrate(new long[]{0, 500, 200, 500})
                .setAutoCancel(true);

        if (manager != null) {
            manager.notify((int) System.currentTimeMillis(), builder.build());
        }
    }
}