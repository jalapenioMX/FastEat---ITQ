package com.ejemplo.pryecto_final.util;

import android.content.Context;
import android.content.Intent;
import android.location.Location;
import android.net.Uri;
import com.ejemplo.pryecto_final.model.CafeteriaLocation;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Módulo de Geofencing y Selección de las 2 Tiendas de Cafetería ITQ
 */
public class GeofenceHelper {

    // Lista de las 2 Tiendas de Cafetería del ITQ
    public static final List<CafeteriaLocation> CAFETERIAS_ITQ = new ArrayList<>();

    static {
        CAFETERIAS_ITQ.add(new CafeteriaLocation(
                "tienda_1",
                "Cafetería Tienda 1 - Campus Centro",
                "Campus Centro",
                20.590012,
                -100.388145,
                3.0
        ));
        CAFETERIAS_ITQ.add(new CafeteriaLocation(
                "tienda_2",
                "Cafetería Tienda 2 - Campus Norte",
                "Campus Norte",
                20.654820,
                -100.404210,
                3.0
        ));
    }

    private static CafeteriaLocation selectedCafeteria = CAFETERIAS_ITQ.get(0);

    public static CafeteriaLocation getSelectedCafeteria() {
        return selectedCafeteria;
    }

    public static void setSelectedCafeteria(CafeteriaLocation cafeteria) {
        if (cafeteria != null) {
            selectedCafeteria = cafeteria;
        }
    }

    public static CafeteriaLocation getCafeteriaById(String tiendaId) {
        for (CafeteriaLocation c : CAFETERIAS_ITQ) {
            if (c.getId().equalsIgnoreCase(tiendaId)) {
                return c;
            }
        }
        return CAFETERIAS_ITQ.get(0);
    }

    /**
     * Calcula la distancia entre la ubicación del usuario y una cafetería seleccionada.
     */
    public static double calculateDistanceKm(double userLat, double userLon, CafeteriaLocation cafeteria) {
        if (cafeteria == null) cafeteria = selectedCafeteria;
        float[] results = new float[1];
        Location.distanceBetween(userLat, userLon, cafeteria.getLatitud(), cafeteria.getLongitud(), results);
        return results[0] / 1000.0;
    }

    public static double calculateDistanceKm(double userLat, double userLon) {
        return calculateDistanceKm(userLat, userLon, selectedCafeteria);
    }

    /**
     * Evalúa si la posición actual está dentro del radio permitido de la cafetería seleccionada.
     */
    public static boolean isWithinRadius(double userLat, double userLon, CafeteriaLocation cafeteria) {
        if (cafeteria == null) cafeteria = selectedCafeteria;
        double distanceKm = calculateDistanceKm(userLat, userLon, cafeteria);
        return distanceKm <= cafeteria.getRadioMaximoKm();
    }

    public static String formatDistance(double distanceKm) {
        if (distanceKm < 1.0) {
            int meters = (int) (distanceKm * 1000);
            return meters + " m de la tienda";
        } else {
            return String.format(Locale.getDefault(), "%.2f km de la tienda", distanceKm);
        }
    }

    /**
     * Abre Google Maps con las indicaciones para llegar a la tienda desde la ubicación del usuario.
     */
    public static void openGoogleMapsNavigation(Context context, double userLat, double userLon, CafeteriaLocation destination) {
        if (destination == null) destination = selectedCafeteria;

        Uri gmmIntentUri = Uri.parse(String.format(
                Locale.US,
                "https://www.google.com/maps/dir/?api=1&origin=%.6f,%.6f&destination=%.6f,%.6f&travelmode=walking",
                userLat, userLon, destination.getLatitud(), destination.getLongitud()
        ));

        Intent mapIntent = new Intent(Intent.ACTION_VIEW, gmmIntentUri);
        mapIntent.setPackage("com.google.android.apps.maps");
        if (mapIntent.resolveActivity(context.getPackageManager()) != null) {
            context.startActivity(mapIntent);
        } else {
            Intent webIntent = new Intent(Intent.ACTION_VIEW, gmmIntentUri);
            context.startActivity(webIntent);
        }
    }
}
