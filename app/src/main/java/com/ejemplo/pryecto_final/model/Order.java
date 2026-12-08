package com.ejemplo.pryecto_final.model;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * Modelo de Datos: Orden / Comanda en Firestore
 */
public class Order implements Serializable {
    public static final String STATUS_RECIBIDO = "recibido";
    public static final String STATUS_PREPARANDO = "preparando";
    public static final String STATUS_LISTO = "listo";
    public static final String STATUS_ENTREGADO = "entregado";
    public static final String STATUS_CANCELADO = "cancelado";

    private String id;
    private String usuarioId;
    private String carreraUsuario;
    private String tiendaId;
    private List<OrderItem> items;
    private double total;
    private String estatus;
    private long timestamp;
    private double distanciaKm;
    private String notas;

    public Order() {
        this.items = new ArrayList<>();
        this.notas = "";
        this.carreraUsuario = "Sin Carrera";
        this.tiendaId = "tienda_1";
    }

    public Order(String id, String usuarioId, List<OrderItem> items, double total, String estatus, long timestamp, double distanciaKm, String notas) {
        this(id, usuarioId, "Sin Carrera", "tienda_1", items, total, estatus, timestamp, distanciaKm, notas);
    }

    public Order(String id, String usuarioId, String carreraUsuario, String tiendaId, List<OrderItem> items, double total, String estatus, long timestamp, double distanciaKm, String notas) {
        this.id = id;
        this.usuarioId = usuarioId;
        this.carreraUsuario = carreraUsuario != null ? carreraUsuario : "Sin Carrera";
        this.tiendaId = tiendaId != null ? tiendaId : "tienda_1";
        this.items = items != null ? items : new ArrayList<>();
        this.total = total;
        this.estatus = estatus;
        this.timestamp = timestamp;
        this.distanciaKm = distanciaKm;
        this.notas = notas != null ? notas : "";
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getUsuarioId() { return usuarioId; }
    public void setUsuarioId(String usuarioId) { this.usuarioId = usuarioId; }

    public String getCarreraUsuario() { return carreraUsuario; }
    public void setCarreraUsuario(String carreraUsuario) { this.carreraUsuario = carreraUsuario; }

    public String getTiendaId() { return tiendaId; }
    public void setTiendaId(String tiendaId) { this.tiendaId = tiendaId; }

    public List<OrderItem> getItems() { return items; }
    public void setItems(List<OrderItem> items) { this.items = items; }

    public double getTotal() { return total; }
    public void setTotal(double total) { this.total = total; }

    public String getEstatus() { return estatus; }
    public void setEstatus(String estatus) { this.estatus = estatus; }

    public long getTimestamp() { return timestamp; }
    public void setTimestamp(long timestamp) { this.timestamp = timestamp; }

    public double getDistanciaKm() { return distanciaKm; }
    public void setDistanciaKm(double distanciaKm) { this.distanciaKm = distanciaKm; }

    public String getNotas() { return notas; }
    public void setNotas(String notas) { this.notas = notas; }
}
