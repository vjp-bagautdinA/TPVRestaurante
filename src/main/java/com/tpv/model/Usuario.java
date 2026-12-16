package com.tpv.model;

public class Usuario {

    private String uid;
    private String nombre;
    private String apellidos;
    private String email;
    private String telefono;
    private String rol;           // ADMIN, CAMARERO, COCINERO
    private String turno;         // Mañana, Tarde, Noche
    private String zonaAsignada;  // Barra, Sala, Terraza, Cocina, Dirección

    // Constructor vacío obligatorio para Firestore
    public Usuario() {
    }

    public Usuario(String uid, String nombre, String apellidos, String email,
                   String telefono, String rol, String turno, String zonaAsignada) {
        this.uid = uid;
        this.nombre = nombre;
        this.apellidos = apellidos;
        this.email = email;
        this.telefono = telefono;
        this.rol = rol;
        this.turno = turno;
        this.zonaAsignada = zonaAsignada;
    }

    public String getNombreCompleto() {
        String n = nombre != null ? nombre.trim() : "";
        String a = apellidos != null ? apellidos.trim() : "";
        return (n + " " + a).trim();
    }

    public String getUid() { return uid; }
    public void setUid(String uid) { this.uid = uid; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getApellidos() { return apellidos; }
    public void setApellidos(String apellidos) { this.apellidos = apellidos; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getTelefono() { return telefono; }
    public void setTelefono(String telefono) { this.telefono = telefono; }

    public String getRol() { return rol; }
    public void setRol(String rol) { this.rol = rol; }

    public String getTurno() { return turno; }
    public void setTurno(String turno) { this.turno = turno; }

    public String getZonaAsignada() { return zonaAsignada; }
    public void setZonaAsignada(String zonaAsignada) { this.zonaAsignada = zonaAsignada; }
}