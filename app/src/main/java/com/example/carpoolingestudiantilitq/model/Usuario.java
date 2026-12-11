package com.example.carpoolingestudiantilitq.model;

import java.io.Serializable;

public class Usuario implements Serializable {
    private String uid;
    private String nombre;
    private String correo;
    private String rol; // "conductor", "pasajero", "ambos"
    private String telefono;
    private String vehiculoInfo; // e.g., "Nissan Versa Azul - UKJ-12-34"
    private long fechaRegistro;

    public Usuario() {
        // Required empty constructor for Firestore
    }

    public Usuario(String uid, String nombre, String correo, String rol, String telefono, String vehiculoInfo, long fechaRegistro) {
        this.uid = uid;
        this.nombre = nombre;
        this.correo = correo;
        this.rol = rol;
        this.telefono = telefono;
        this.vehiculoInfo = vehiculoInfo;
        this.fechaRegistro = fechaRegistro;
    }

    public String getUid() {
        return uid;
    }

    public void setUid(String uid) {
        this.uid = uid;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getCorreo() {
        return correo;
    }

    public void setCorreo(String correo) {
        this.correo = correo;
    }

    public String getRol() {
        return rol;
    }

    public void setRol(String rol) {
        this.rol = rol;
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        this.telefono = telefono;
    }

    public String getVehiculoInfo() {
        return vehiculoInfo;
    }

    public void setVehiculoInfo(String vehiculoInfo) {
        this.vehiculoInfo = vehiculoInfo;
    }

    public long getFechaRegistro() {
        return fechaRegistro;
    }

    public void setFechaRegistro(long fechaRegistro) {
        this.fechaRegistro = fechaRegistro;
    }

    public boolean isConductor() {
        return "conductor".equalsIgnoreCase(rol) || "ambos".equalsIgnoreCase(rol);
    }
}
