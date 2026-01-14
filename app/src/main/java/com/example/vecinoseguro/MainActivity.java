package com.example.vecinoseguro;

import android.Manifest;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class MainActivity extends AppCompatActivity {

    TextView txtEstado;
    View btnPanico, btnMedico, btnIncendio;
    com.google.android.material.floatingactionbutton.FloatingActionButton btnWhatsApp;

    RecyclerView recyclerAlertas;
    AlertaAdapter adaptador;
    List<Alerta> listaAlertas;

    DatabaseReference mDatabase;
    FusedLocationProviderClient fusedLocationClient;

    // --- NUEVAS VARIABLES PARA ANTI-SPAM ---
    private int contadorAlertas = 0;
    private long tiempoPrimerEnvio = 0;
    private final int LIMITE_MAXIMO = 10;
    private final long INTERVALO_RESETEO = 60000; // 1 minuto en milisegundos

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        Intent intentRadio = new Intent(this, ServicioAlertas.class);
        startService(intentRadio);

        // Permisos de Notificación
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.POST_NOTIFICATIONS}, 101);
            }
        }

        txtEstado = findViewById(R.id.txtEstado);
        recyclerAlertas = findViewById(R.id.recyclerAlertas);
        recyclerAlertas.setLayoutManager(new LinearLayoutManager(this));

        listaAlertas = new ArrayList<>();
        adaptador = new AlertaAdapter(listaAlertas);
        recyclerAlertas.setAdapter(adaptador);

        mDatabase = FirebaseDatabase.getInstance().getReference();
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this);

        Button btnPerfil = findViewById(R.id.btnPerfil);
        btnPerfil.setOnClickListener(v -> {
            Intent i = new Intent(MainActivity.this, PerfilActivity.class);
            startActivity(i);
        });

        Button btnSalir = findViewById(R.id.btnCerrarSesion);
        btnSalir.setOnClickListener(v -> {
            SharedPreferences prefs = getSharedPreferences("MisPreferencias", MODE_PRIVATE);
            prefs.edit().clear().apply();
            stopService(new Intent(MainActivity.this, ServicioAlertas.class));
            startActivity(new Intent(MainActivity.this, LoginActivity.class));
            finish();
        });

        btnWhatsApp = findViewById(R.id.btnWhatsApp);
        btnWhatsApp.setOnClickListener(v -> {
            String url = "https://chat.whatsapp.com/FDKRrKcMt6II97BSa2vGHp";
            Intent i = new Intent(Intent.ACTION_VIEW);
            i.setData(Uri.parse(url));
            startActivity(i);
        });

        btnPanico = findViewById(R.id.btnPanico);
        btnMedico = findViewById(R.id.btnMedico);
        btnIncendio = findViewById(R.id.btnIncendio);

        btnPanico.setOnClickListener(v -> validarYObtenerUbicacion("ROBO EN PROCESO"));
        btnMedico.setOnClickListener(v -> validarYObtenerUbicacion("EMERGENCIA MÉDICA"));
        btnIncendio.setOnClickListener(v -> validarYObtenerUbicacion("INCENDIO / FUEGO"));

        mDatabase.child("Alertas").addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                listaAlertas.clear();
                for (DataSnapshot data : snapshot.getChildren()) {
                    Alerta alerta = data.getValue(Alerta.class);
                    listaAlertas.add(alerta);
                }
                Collections.reverse(listaAlertas);
                adaptador.notifyDataSetChanged();
            }
            @Override
            public void onCancelled(@NonNull DatabaseError error) { }
        });
    }


    private void validarYObtenerUbicacion(String tipo) {
        long tiempoActual = System.currentTimeMillis();

        // Si ha pasado más de 1 minuto, reseteamos el contador
        if (tiempoActual - tiempoPrimerEnvio > INTERVALO_RESETEO) {
            contadorAlertas = 0;
            tiempoPrimerEnvio = tiempoActual;
        }

        // Si llegó al límite de 10
        if (contadorAlertas >= LIMITE_MAXIMO) {
            Toast.makeText(this, "⚠️ Límite excedido. Por favor, no juegue con la aplicación.", Toast.LENGTH_LONG).show();
            return; // Bloquea el envío
        }

        // Si pasa la validación, procedemos con la ubicación
        obtenerUbicacionYEnviar(tipo);
    }

    private void obtenerUbicacionYEnviar(String tipo) {
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.ACCESS_FINE_LOCATION}, 100);
            return;
        }
        fusedLocationClient.getLastLocation().addOnSuccessListener(this, location -> {
            if (location != null) enviarAlertaFirebase(tipo, location.getLatitude(), location.getLongitude());
            else enviarAlertaFirebase(tipo, 0.0, 0.0);
        });
    }

    private void enviarAlertaFirebase(String tipo, double lat, double lon) {
        SharedPreferences prefs = getSharedPreferences("MisPreferencias", MODE_PRIVATE);
        String nombreReal = prefs.getString("usuario", "Vecino Anónimo");

        Map<String, Object> alerta = new HashMap<>();
        alerta.put("tipo", tipo);
        alerta.put("usuario", nombreReal);
        alerta.put("latitud", lat);
        alerta.put("longitud", lon);
        alerta.put("timestamp", System.currentTimeMillis());

        mDatabase.child("Alertas").push().setValue(alerta);

        // Aumentamos el contador después de un envío exitoso
        contadorAlertas++;

        Toast.makeText(this, "¡ENVIADO! (" + contadorAlertas + "/" + LIMITE_MAXIMO + ")", Toast.LENGTH_SHORT).show();
    }
}