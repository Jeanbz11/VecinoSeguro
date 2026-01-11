package com.example.vecinoseguro; // <--- MANTÉN TU PAQUETE

import android.content.Intent;
import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView; // Importante
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class AlertaAdapter extends RecyclerView.Adapter<AlertaAdapter.AlertaViewHolder> {

    private List<Alerta> listaAlertas;

    public AlertaAdapter(List<Alerta> listaAlertas) {
        this.listaAlertas = listaAlertas;
    }

    @NonNull
    @Override
    public AlertaViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_alerta, parent, false);
        return new AlertaViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull AlertaViewHolder holder, int position) {
        Alerta alerta = listaAlertas.get(position);

        // 1. TEXTOS
        holder.txtTipo.setText(alerta.tipo);
        holder.txtUsuario.setText("De: " + alerta.usuario);

        SimpleDateFormat sdf = new SimpleDateFormat("HH:mm - dd/MM/yyyy", Locale.getDefault());
        String fecha = sdf.format(new Date(alerta.timestamp));
        holder.txtHora.setText(fecha);

        // 2. LÓGICA VISUAL (COLORES E ICONOS)
        // Usamos tus imágenes: @drawable/robo, @drawable/medico, @drawable/incendio
        if (alerta.tipo.contains("ROBO")) {
            holder.txtTipo.setTextColor(0xFFD32F2F); // Rojo
            holder.imgIcono.setImageResource(R.drawable.robo); // <--- CAMBIA IMAGEN
        } else if (alerta.tipo.contains("MÉDICA")) {
            holder.txtTipo.setTextColor(0xFF1E88E5); // Azul
            holder.imgIcono.setImageResource(R.drawable.medico);
        } else if (alerta.tipo.contains("INCENDIO")) {
            holder.txtTipo.setTextColor(0xFFFF6F00); // Naranja
            holder.imgIcono.setImageResource(R.drawable.incendio);
        } else {
            // Por defecto
            holder.imgIcono.setImageResource(android.R.drawable.ic_dialog_alert);
        }

        // 3. CLIC PARA MAPA
        holder.itemView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String mapaUri = "geo:" + alerta.latitud + "," + alerta.longitud + "?q=" + alerta.latitud + "," + alerta.longitud + "(" + alerta.tipo + ")";
                Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(mapaUri));
                intent.setPackage("com.google.android.apps.maps");
                if (intent.resolveActivity(v.getContext().getPackageManager()) != null) {
                    v.getContext().startActivity(intent);
                } else {
                    Intent webIntent = new Intent(Intent.ACTION_VIEW, Uri.parse("http://maps.google.com/?q=" + alerta.latitud + "," + alerta.longitud));
                    v.getContext().startActivity(webIntent);
                }
            }
        });
    }

    @Override
    public int getItemCount() {
        return listaAlertas.size();
    }

    public static class AlertaViewHolder extends RecyclerView.ViewHolder {
        TextView txtTipo, txtUsuario, txtHora;
        ImageView imgIcono; // <--- NUEVO CAMPO

        public AlertaViewHolder(@NonNull View itemView) {
            super(itemView);
            txtTipo = itemView.findViewById(R.id.txtTipoAlerta);
            txtUsuario = itemView.findViewById(R.id.txtUsuarioAlerta);
            txtHora = itemView.findViewById(R.id.txtHoraAlerta);
            imgIcono = itemView.findViewById(R.id.imgIconoAlerta); // <--- VINCULAMOS
        }
    }
}