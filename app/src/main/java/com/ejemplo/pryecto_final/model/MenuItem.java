package com.ejemplo.pryecto_final.model;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * Modelo de Datos: Elemento del Menú (menu_items en Firestore)
 */
public class MenuItem implements Serializable {
    private String id;
    private String nombre;
    private String descripcion;
    private double precio;
    private String fotoUrl;
    private boolean disponible;
    private String categoria;
    private List<String> ingredientes;
    private String tiendaId; // "tienda_1" o "tienda_2"

    public MenuItem() {
        this.ingredientes = new ArrayList<>();
        this.tiendaId = "tienda_1";
    }

    public MenuItem(String id, String nombre, String descripcion, double precio, String fotoUrl, boolean disponible, String categoria, List<String> ingredientes) {
        this(id, nombre, descripcion, precio, fotoUrl, disponible, categoria, ingredientes, "tienda_1");
    }

    public MenuItem(String id, String nombre, String descripcion, double precio, String fotoUrl, boolean disponible, String categoria, List<String> ingredientes, String tiendaId) {
        this.id = id;
        this.nombre = nombre;
        this.descripcion = descripcion;
        this.precio = precio;
        this.fotoUrl = fotoUrl;
        this.disponible = disponible;
        this.categoria = categoria;
        this.ingredientes = ingredientes != null ? ingredientes : new ArrayList<>();
        this.tiendaId = tiendaId != null ? tiendaId : "tienda_1";
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }

    public double getPrecio() { return precio; }
    public void setPrecio(double precio) { this.precio = precio; }

    public String getFotoUrl() { return fotoUrl; }
    public void setFotoUrl(String fotoUrl) { this.fotoUrl = fotoUrl; }

    public boolean isDisponible() { return disponible; }
    public void setDisponible(boolean disponible) { this.disponible = disponible; }

    public String getCategoria() { return categoria; }
    public void setCategoria(String categoria) { this.categoria = categoria; }

    public List<String> getIngredientes() { return ingredientes; }
    public void setIngredientes(List<String> ingredientes) { this.ingredientes = ingredientes; }

    public String getTiendaId() { return tiendaId; }
    public void setTiendaId(String tiendaId) { this.tiendaId = tiendaId; }
}
