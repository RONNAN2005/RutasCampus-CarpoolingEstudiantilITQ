package com.example.carpoolingestudiantilitq.model;

import java.io.Serializable;

public class Solicitud implements Serializable {
    private String id;
    private String viajeId;
    private String pasajeroId;
    private String pasajeroNombre;
    private String puntoAbordaje;
    private String estatus; // "pendiente", "aceptada", "rechazada"
    private long timestamp;

    public Solicitud() {
        // Required empty constructor for Firestore
    }

    public Solicitud(String id, String viajeId, String pasajeroId, String pasajeroNombre, String puntoAbordaje) {
        this.id = id;
        this.viajeId = viajeId;
        this.pasajeroId = pasajeroId;
        this.pasajeroNombre = pasajeroNombre;
        this.puntoAbordaje = puntoAbordaje;
        this.estatus = "pendiente";
        this.timestamp = System.currentTimeMillis();
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getViajeId() {
        return viajeId;
    }

    public void setViajeId(String viajeId) {
        this.viajeId = viajeId;
    }

    public String getPasajeroId() {
        return pasajeroId;
    }

    public void setPasajeroId(String pasajeroId) {
        this.pasajeroId = pasajeroId;
    }

    public String getPasajeroNombre() {
        return pasajeroNombre;
    }

    public void setPasajeroNombre(String pasajeroNombre) {
        this.pasajeroNombre = pasajeroNombre;
    }

    public String getPuntoAbordaje() {
        return puntoAbordaje;
    }

    public void setPuntoAbordaje(String puntoAbordaje) {
        this.puntoAbordaje = puntoAbordaje;
    }

    public String getEstatus() {
        return estatus;
    }

    public void setEstatus(String estatus) {
        this.estatus = estatus;
    }

    public long getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(long timestamp) {
        this.timestamp = timestamp;
    }
}
