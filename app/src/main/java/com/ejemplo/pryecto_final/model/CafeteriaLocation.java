package com.ejemplo.pryecto_final.model;

import java.io.Serializable;

/**
 * Modelo de Datos: Ubicación de Cafetería (Campus ITQ / Sucursales)
 */
public class CafeteriaLocation implements Serializable {
    private String id;
    private String nombre;
    private String campus;
    private double latitud;
    private double longitud;
    private double radioMaximoKm;

    public CafeteriaLocation() {}

    public CafeteriaLocation(String id, String nombre, String campus, double latitud, double longitud, double radioMaximoKm) {
        this.id = id;
        this.nombre = nombre;
        this.campus = campus;
        this.latitud = latitud;
        this.longitud = longitud;
        this.radioMaximoKm = radioMaximoKm;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getCampus() { return campus; }
    public void setCampus(String campus) { this.campus = campus; }

    public double getLatitud() { return latitud; }
    public void setLatitud(double latitud) { this.latitud = latitud; }

    public double getLongitud() { return longitud; }
    public void setLongitud(double longitud) { this.longitud = longitud; }

    public double getRadioMaximoKm() { return radioMaximoKm; }
    public void setRadioMaximoKm(double radioMaximoKm) { this.radioMaximoKm = radioMaximoKm; }

    @Override
    public String toString() {
        return nombre + " (" + campus + ")";
    }
}
