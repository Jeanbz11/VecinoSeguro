package com.example.vecinoseguro;
public class Alerta {
    public String tipo;
    public String usuario;
    public double latitud;
    public double longitud;
    public long timestamp;

    public Alerta() {
    }
    public Alerta(String tipo, String usuario, double latitud, double longitud, long timestamp) {
        this.tipo = tipo;
        this.usuario = usuario;
        this.latitud = latitud;
        this.longitud = longitud;
        this.timestamp = timestamp;
    }
}