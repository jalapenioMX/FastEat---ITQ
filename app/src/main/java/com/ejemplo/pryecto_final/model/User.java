package com.ejemplo.pryecto_final.model;

import java.io.Serializable;

/**
 * Modelo de Datos: Usuario del Sistema con Carrera y Tienda Asignada
 */
public class User implements Serializable {

    public static final String ROLE_ESTUDIANTE = "estudiante";
    public static final String ROLE_PERSONAL = "personal";
    public static final String ROLE_ADMIN = "admin";

    private String id;
    private String username;
    private String password;
    private String nombre;
    private String role; // "estudiante", "personal" o "admin"
    private String carrera; // Carrera universitaria del estudiante
    private String tiendaId; // ID de tienda asignada para el personal ("tienda_1", "tienda_2")

    public User() {}

    public User(String id, String username, String password, String nombre, String role, String carrera, String tiendaId) {
        this.id = id;
        this.username = username;
        this.password = password;
        this.nombre = nombre;
        this.role = role;
        this.carrera = carrera != null ? carrera : "Sin Carrera Registrada";
        this.tiendaId = tiendaId != null ? tiendaId : "tienda_1";
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }

    public String getCarrera() { return carrera; }
    public void setCarrera(String carrera) { this.carrera = carrera; }

    public String getTiendaId() { return tiendaId; }
    public void setTiendaId(String tiendaId) { this.tiendaId = tiendaId; }

    public boolean isPersonal() {
        return ROLE_PERSONAL.equalsIgnoreCase(role) || ROLE_ADMIN.equalsIgnoreCase(role);
    }

    public boolean isAdmin() {
        return ROLE_ADMIN.equalsIgnoreCase(role);
    }
}
