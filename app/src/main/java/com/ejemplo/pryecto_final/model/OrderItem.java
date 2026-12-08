package com.ejemplo.pryecto_final.model;

import java.io.Serializable;

/**
 * Modelo de Datos: Elemento dentro de una Orden o Carrito de Compras
 */
public class OrderItem implements Serializable {
    private String menuItemId;
    private String nombre;
    private double precioUnitario;
    private int cantidad;

    public OrderItem() {}

    public OrderItem(String menuItemId, String nombre, double precioUnitario, int cantidad) {
        this.menuItemId = menuItemId;
        this.nombre = nombre;
        this.precioUnitario = precioUnitario;
        this.cantidad = cantidad;
    }

    public double getSubtotal() {
        return precioUnitario * cantidad;
    }

    public String getMenuItemId() { return menuItemId; }
    public void setMenuItemId(String menuItemId) { this.menuItemId = menuItemId; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public double getPrecioUnitario() { return precioUnitario; }
    public void setPrecioUnitario(double precioUnitario) { this.precioUnitario = precioUnitario; }

    public int getCantidad() { return cantidad; }
    public void setCantidad(int cantidad) { this.cantidad = cantidad; }
}
