package com.example.vecinoseguro;

import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import java.net.HttpURLConnection;
import java.net.URL;

public class LoginActivity extends AppCompatActivity {

    EditText edtNombre, edtDireccion, edtEmail, edtCodigo;
    TextView txtPedirCodigo;
    Button btnIngresar;

    // EL CÓDIGO MAESTRO (Asegúrate que sea el mismo que pusiste en el Script)
    String CODIGO_SECRETO = "VECINO2026";

    // TU URL DE GOOGLE SCRIPT
    String URL_SCRIPT = "https://script.google.com/macros/s/AKfycbwNRG75HdNRhHopPOW6ablJCkpE2Of7spnCUJG2axRJUdRtZkd13SbetibR5Wk8IpfE9A/exec";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        //Sobre nosotros
        TextView btnSobreNosotros = findViewById(R.id.txtSobreNosotros);

        btnSobreNosotros.setOnClickListener(v -> {
            new androidx.appcompat.app.AlertDialog.Builder(this)
                    .setTitle(R.string.titulo_sobre_nosotros)
                    .setMessage(getString(R.string.descripcion_app) + "\n\n" + getString(R.string.objetivo_app))
                    .setPositiveButton("Entendido", (dialog, which) -> dialog.dismiss())
                    .show();
        });

        edtNombre = findViewById(R.id.txtNombreUsuario);
        edtDireccion = findViewById(R.id.edtDireccion);
        edtEmail = findViewById(R.id.edtEmail);
        edtCodigo = findViewById(R.id.edtCodigo);
        txtPedirCodigo = findViewById(R.id.txtPedirCodigo);
        btnIngresar = findViewById(R.id.btnIngresar);

        SharedPreferences prefs = getSharedPreferences("MisPreferencias", MODE_PRIVATE);
        if (prefs.contains("usuario")) {
            startActivity(new Intent(this, MainActivity.class));
            finish();
            return;
        }

        // --- BOTÓN INGRESAR ---
        btnIngresar.setOnClickListener(v -> {
            String nombre = edtNombre.getText().toString().trim();
            String direccion = edtDireccion.getText().toString().trim();
            String codigo = edtCodigo.getText().toString().trim();

            if (nombre.isEmpty() || direccion.isEmpty() || codigo.isEmpty()) {
                Toast.makeText(this, "Completa todos los campos", Toast.LENGTH_SHORT).show();
            } else if (!codigo.equals(CODIGO_SECRETO)) {
                Toast.makeText(this, "⛔ Código Incorrecto", Toast.LENGTH_SHORT).show();
            } else {
                String usuarioFinal = nombre + " | " + direccion;
                prefs.edit().putString("usuario", usuarioFinal).apply();
                startActivity(new Intent(LoginActivity.this, MainActivity.class));
                finish();
            }
        });

        // --- BOTÓN SOLICITAR CÓDIGO AUTOMÁTICO ---
        txtPedirCodigo.setOnClickListener(v -> {
            String nombre = edtNombre.getText().toString().trim();
            String correo = edtEmail.getText().toString().trim();

            if (nombre.isEmpty() || correo.isEmpty()) {
                Toast.makeText(this, "Escribe Nombre y Correo para enviarte el código", Toast.LENGTH_SHORT).show();
                return;
            }

            Toast.makeText(this, "Solicitando código...", Toast.LENGTH_SHORT).show();

            // Ejecutamos la petición en segundo plano
            new Thread(() -> {
                try {
                    // Preparamos la URL con los parámetros
                    String urlFinal = URL_SCRIPT + "?nombre=" + Uri.encode(nombre) + "&correo=" + Uri.encode(correo);

                    URL url = new URL(urlFinal);
                    HttpURLConnection connection = (HttpURLConnection) url.openConnection();
                    connection.setRequestMethod("GET");

                    // Verificamos si Google respondió bien (Código 200 o 302 por redirección)
                    int responseCode = connection.getResponseCode();

                    runOnUiThread(() -> {
                        if (responseCode == 200 || responseCode == 302) {
                            Toast.makeText(LoginActivity.this, "✅ Enviado. Revisa tu correo: " + correo, Toast.LENGTH_LONG).show();
                        } else {
                            Toast.makeText(LoginActivity.this, "❌ Error al enviar. Código: " + responseCode, Toast.LENGTH_SHORT).show();
                        }
                    });

                } catch (Exception e) {
                    runOnUiThread(() -> Toast.makeText(LoginActivity.this, "❌ Error de conexión", Toast.LENGTH_SHORT).show());
                }
            }).start();
        });
    }
}