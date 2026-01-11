package com.example.vecinoseguro;

import android.content.Intent;
import android.content.SharedPreferences; // <--- Importante para la memoria
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import androidx.appcompat.app.AppCompatActivity;

public class SplashActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        // Esperamos 1.5 segundos para mostrar el logo
        new Handler(Looper.getMainLooper()).postDelayed(new Runnable() {
            @Override
            public void run() {
                // 1. Consultamos la memoria del teléfono
                SharedPreferences prefs = getSharedPreferences("MisPreferencias", MODE_PRIVATE);

                // 2. Preguntamos: ¿Existe un usuario guardado?
                if (prefs.contains("usuario")) {
                    // SÍ EXISTE -> Vamos directo al Principal (sin pedir datos)
                    Intent intent = new Intent(SplashActivity.this, MainActivity.class);
                    startActivity(intent);
                } else {
                    // NO EXISTE -> Vamos al Login para que se registre
                    Intent intent = new Intent(SplashActivity.this, LoginActivity.class);
                    startActivity(intent);
                }

                // 3. Matamos el Splash para que no puedan volver atrás
                finish();
            }
        }, 1500);
    }
}