package com.example.carpoolingestudiantilitq.model;

import com.google.firebase.firestore.GeoPoint;
import com.google.firebase.firestore.PropertyName;

import java.io.Serializable;

public class Viaje implements Serializable {
    private String id;
    private String conductorId;
    private String conductorNombre;
    private String origenNombre;
    private String destinoNombre;
    private double origenLat;
    private double origenLng;
    private double destinoLat;
    private double destinoLng;
    private double latitudActual;
    private double longitudActual;
    private String horaSalida;
    private int asientosTotales;
    private int asientosDisponibles;
    private String estatus; // "programado", "en_curso", "completado", "cancelado"
    private long timestamp;

    public Viaje() {
        // Constructor vacío requerido por Firestore
    }

    public Viaje(String id, String conductorId, String conductorNombre, String origenNombre,
                 String destinoNombre, double origenLat, double origenLng, double destinoLat,
                 double destinoLng, String horaSalida, int asientosTotales, int asientosDisponibles) {
        this.id = id;
        this.conductorId = conductorId;
        this.conductorNombre = conductorNombre;
        this.origenNombre = origenNombre;
        this.destinoNombre = destinoNombre;
        this.origenLat = origenLat;
        this.origenLng = origenLng;
        this.destinoLat = destinoLat;
        this.destinoLng = destinoLng;
        this.latitudActual = origenLat;
        this.longitudActual = origenLng;
        this.horaSalida = horaSalida;
        this.asientosTotales = asientosTotales;
        this.asientosDisponibles = asientosDisponibles;
        this.estatus = "programado";
        this.timestamp = System.currentTimeMillis();
    }

    @PropertyName("origen_coords")
    public GeoPoint getOrigenCoords() {
        return new GeoPoint(origenLat, origenLng);
    }

    @PropertyName("origen_coords")
    public void setOrigenCoords(GeoPoint geoPoint) {
        if (geoPoint != null) {
            this.origenLat = geoPoint.getLatitude();
            this.origenLng = geoPoint.getLongitude();
        }
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getConductorId() { return conductorId; }
    public void setConductorId(String conductorId) { this.conductorId = conductorId; }

    public String getConductorNombre() { return conductorNombre; }
    public void setConductorNombre(String conductorNombre) { this.conductorNombre = conductorNombre; }

    public String getOrigenNombre() { return origenNombre; }
    public void setOrigenNombre(String origenNombre) { this.origenNombre = origenNombre; }

    public String getDestinoNombre() { return destinoNombre; }
    public void setDestinoNombre(String destinoNombre) { this.destinoNombre = destinoNombre; }

    public double getOrigenLat() { return origenLat; }
    public void setOrigenLat(double origenLat) { this.origenLat = origenLat; }

    public double getOrigenLng() { return origenLng; }
    public void setOrigenLng(double origenLng) { this.origenLng = origenLng; }

    public double getDestinoLat() { return destinoLat; }
    public void setDestinoLat(double destinoLat) { this.destinoLat = destinoLat; }

    public double getDestinoLng() { return destinoLng; }
    public void setDestinoLng(double destinoLng) { this.destinoLng = destinoLng; }

    public double getLatitudActual() { return latitudActual; }
    public void setLatitudActual(double latitudActual) { this.latitudActual = latitudActual; }

    public double getLongitudActual() { return longitudActual; }
    public void setLongitudActual(double longitudActual) { this.longitudActual = longitudActual; }

    public String getHoraSalida() { return horaSalida; }
    public void setHoraSalida(String horaSalida) { this.horaSalida = horaSalida; }

    public int getAsientosTotales() { return asientosTotales; }
    public void setAsientosTotales(int asientosTotales) { this.asientosTotales = asientosTotales; }

    public int getAsientosDisponibles() { return asientosDisponibles; }
    public void setAsientosDisponibles(int asientosDisponibles) { this.asientosDisponibles = asientosDisponibles; }

    public String getEstatus() { return estatus; }
    public void setEstatus(String estatus) { this.estatus = estatus; }

    public long getTimestamp() { return timestamp; }
    public void setTimestamp(long timestamp) { this.timestamp = timestamp; }
}