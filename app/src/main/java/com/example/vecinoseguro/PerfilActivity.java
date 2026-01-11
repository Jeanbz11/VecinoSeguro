package com.example.vecinoseguro;

import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.bumptech.glide.Glide;

public class PerfilActivity extends AppCompatActivity {

    EditText edtNombre, edtDireccion;
    Button btnGuardar, btnElegirFoto;
    ImageView imgPerfil;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_perfil);

        edtNombre = findViewById(R.id.edtPerfilNombre);
        edtDireccion = findViewById(R.id.edtPerfilDireccion);
        btnGuardar = findViewById(R.id.btnGuardarPerfil);
        btnElegirFoto = findViewById(R.id.btnElegirFoto);
        imgPerfil = findViewById(R.id.imgPerfil);

        SharedPreferences prefs = getSharedPreferences("MisPreferencias", MODE_PRIVATE);

        // 1. CARGAR DATOS DE TEXTO
        String datos = prefs.getString("usuario", "");
        if (datos.contains(" | ")) {
            String[] partes = datos.split(" \\| ");
            edtNombre.setText(partes[0]);
            edtDireccion.setText(partes[1]);
        }

        // 2. CARGAR LA FOTO (Aquí es donde va lo que preguntaste)
        String uriFoto = prefs.getString("foto_perfil", null);
        if (uriFoto != null) {
            Glide.with(this)
                    .load(Uri.parse(uriFoto))
                    .circleCrop()
                    .placeholder(R.drawable.logo_vecino) // Imagen mientras carga
                    .into(imgPerfil);
        }

        // 3. ABRIR GALERÍA
        btnElegirFoto.setOnClickListener(v -> {
            // Intent mejorado para acceso persistente
            Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
            intent.addCategory(Intent.CATEGORY_OPENABLE);
            intent.setType("image/*");
            startActivityForResult(intent, 100);
        });

        // 4. GUARDAR CAMBIOS
        btnGuardar.setOnClickListener(v -> {
            String nom = edtNombre.getText().toString().trim();
            String dir = edtDireccion.getText().toString().trim();

            if (!nom.isEmpty() && !dir.isEmpty()) {
                String nuevoUsuario = nom + " | " + dir;
                prefs.edit().putString("usuario", nuevoUsuario).apply();
                Toast.makeText(this, "Perfil actualizado ✅", Toast.LENGTH_SHORT).show();
                finish();
            } else {
                Toast.makeText(this, "Completa todos los campos", Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == 100 && resultCode == RESULT_OK && data != null) {
            Uri imageUri = data.getData();

            // TRUCO: Pedir permiso permanente para que la foto no se borre al reiniciar el cel
            final int takeFlags = data.getFlags() & Intent.FLAG_GRANT_READ_URI_PERMISSION;
            try {
                getContentResolver().takePersistableUriPermission(imageUri, takeFlags);
            } catch (SecurityException e) {
                e.printStackTrace();
            }

            // Mostrar con Glide
            Glide.with(this).load(imageUri).circleCrop().into(imgPerfil);

            // Guardar en SharedPreferences
            SharedPreferences prefs = getSharedPreferences("MisPreferencias", MODE_PRIVATE);
            prefs.edit().putString("foto_perfil", imageUri.toString()).apply();

            Toast.makeText(this, "Foto actualizada 📸", Toast.LENGTH_SHORT).show();
        }
    }
}